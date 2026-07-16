package com.example.sdme;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public class BraceletService extends Service {
    private static final String CHANNEL_ID = "bracelet_service_channel";
    private static final String ALARM_CHANNEL_ID = "bracelet_alarm_channel";
    private static final int NOTIF_ID = 1001;
    private static final int ALARM_NOTIF_ID = 1002;
    private static final String PREFS = "sdme_settings";
    private static final String KEY_BRACELET_ADDRESS = "bracelet_address";
    
    public static final String ACTION_STATUS_UPDATE = "com.example.sdme.STATUS_UPDATE";
    public static final String ACTION_BATTERY_UPDATE = "com.example.sdme.BATTERY_UPDATE";
    public static final String ACTION_ALARM_RECEIVED = "com.example.sdme.ALARM_RECEIVED";
    public static final String EXTRA_MESSAGE = "message";
    public static final String EXTRA_BATTERY = "battery";
    public static final String EXTRA_ALARM_TYPE = "alarm_type";
    public static final String EXTRA_FROM_BRACELET = "from_bracelet";

    private static final UUID BATTERY_SERVICE_UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb");
    private static final UUID BATTERY_LEVEL_UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb");
    private static final UUID CCC_DESCRIPTOR = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    // Nordic UART Service (NUS)
    private static final UUID UART_SERVICE_UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e");
    private static final UUID UART_RX_CHAR_UUID = UUID.fromString("6e400002-b5a3-f393-e0a9-e50e24dcca9e"); // App writes to MCU
    private static final UUID UART_TX_CHAR_UUID = UUID.fromString("6e400003-b5a3-f393-e0a9-e50e24dcca9e"); // MCU notifies App

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothGatt bluetoothGatt;
    private final IBinder binder = new LocalBinder();
    private String deviceAddress;
    private int batteryLevel = -1;
    private final Handler reconnectHandler = new Handler(Looper.getMainLooper());
    private final Handler batteryHandler = new Handler(Looper.getMainLooper());
    private boolean isConnecting = false;
    private boolean isCacheRefreshed = false;

    private final Runnable batteryRequestRunnable = new Runnable() {
        @Override
        public void run() {
        if (bluetoothGatt != null && !isConnecting && hasBluetoothConnectPermission()) {
            readBattery(bluetoothGatt);
        }
            batteryHandler.postDelayed(this, 300000); // Every 5 minutes
        }
    };

    public class LocalBinder extends Binder {
        BraceletService getService() {
            return BraceletService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        BluetoothManager manager = (BluetoothManager) getSystemService(Context.BLUETOOTH_SERVICE);
        bluetoothAdapter = manager == null ? null : manager.getAdapter();
    }

    public static final String ACTION_SEND_COMMAND = "com.example.sdme.SEND_COMMAND";
    public static final String EXTRA_COMMAND = "command";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_SEND_COMMAND.equals(intent.getAction())) {
            String command = intent.getStringExtra(EXTRA_COMMAND);
            if (command != null) {
                sendCommand(command);
            }
            return START_STICKY;
        }

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        deviceAddress = prefs.getString(KEY_BRACELET_ADDRESS, "");

        if (deviceAddress.isEmpty()) {
            broadcastUpdate(ACTION_STATUS_UPDATE, "No bracelet saved");
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        if (!hasBluetoothConnectPermission()) {
            broadcastUpdate(ACTION_STATUS_UPDATE, "Bluetooth permission missing");
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        try {
            startForeground(NOTIF_ID, createNotification("Connecting to bracelet..."));
        } catch (RuntimeException ex) {
            broadcastUpdate(ACTION_STATUS_UPDATE, "Bracelet monitoring blocked");
            stopSelf(startId);
            return START_NOT_STICKY;
        }
        
        connect();
        
        batteryHandler.removeCallbacks(batteryRequestRunnable);
        batteryHandler.postDelayed(batteryRequestRunnable, 60000); // Start periodic requests
        
        return START_STICKY;
    }

    @SuppressLint("MissingPermission")
    public void connect() {
        if (bluetoothAdapter == null || deviceAddress == null || deviceAddress.isEmpty()) return;
        if (!hasBluetoothConnectPermission()) return;
        if (isConnecting) return;

        isConnecting = true;
        try {
            BluetoothDevice device = bluetoothAdapter.getRemoteDevice(deviceAddress);
            closeGatt();
            bluetoothGatt = device.connectGatt(this, false, gattCallback);
        } catch (IllegalArgumentException | SecurityException ex) {
            isConnecting = false;
            broadcastUpdate(ACTION_STATUS_UPDATE, "Bracelet connection failed");
            updateNotification("Bracelet connection failed");
        }
    }

    private final BluetoothGattCallback gattCallback = new BluetoothGattCallback() {
        @Override
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                isConnecting = false;
                closeGatt();
                reconnectHandler.postDelayed(() -> connect(), 2000);
                return;
            }

            if (newState == BluetoothProfile.STATE_CONNECTED) {
                isConnecting = false;
                broadcastUpdate(ACTION_STATUS_UPDATE, "Bracelet connected");
                updateNotification("Bracelet connected");
                
                // Request higher MTU for better data transfer, then discover services
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (hasBluetoothConnectPermission() && gatt != null) {
                        try {
                            if (!gatt.requestMtu(517)) {
                                gatt.discoverServices();
                            }
                        } catch (SecurityException ignored) {
                            gatt.discoverServices();
                        }
                    }
                }, 600);
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                broadcastUpdate(ACTION_STATUS_UPDATE, "Bracelet disconnected");
                updateNotification("Bracelet disconnected. Reconnecting...");
                batteryLevel = -1;
                broadcastUpdate(ACTION_BATTERY_UPDATE, -1);
                reconnectHandler.removeCallbacksAndMessages(null);
                reconnectHandler.postDelayed(() -> connect(), 5000);
            }
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                setupNotifications(gatt);
                readBattery(gatt);
            }
        }

        @Override
        public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
            if (hasBluetoothConnectPermission() && gatt != null) {
                try {
                    gatt.discoverServices();
                } catch (SecurityException ignored) {}
            }
        }

        @Override
        public void onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS && descriptor.getCharacteristic().getUuid().equals(UART_TX_CHAR_UUID)) {
                broadcastUpdate(ACTION_STATUS_UPDATE, "Bracelet interface ready");
                
                // Now that UART is ready, we can also try battery
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (hasBluetoothConnectPermission() && bluetoothGatt != null) {
                        BluetoothGattService batteryService = bluetoothGatt.getService(BATTERY_SERVICE_UUID);
                        if (batteryService != null) {
                            BluetoothGattCharacteristic batteryChar = batteryService.getCharacteristic(BATTERY_LEVEL_UUID);
                            if (batteryChar != null) enableNotification(bluetoothGatt, batteryChar);
                        }
                    }
                }, 500);
            }
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            handleMessage(characteristic.getValue());
        }

        @Override
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            if (status == BluetoothGatt.GATT_SUCCESS && BATTERY_LEVEL_UUID.equals(characteristic.getUuid())) {
                batteryLevel = characteristic.getIntValue(BluetoothGattCharacteristic.FORMAT_UINT8, 0);
                broadcastUpdate(ACTION_BATTERY_UPDATE, batteryLevel);
            }
        }
    };

    @SuppressLint("MissingPermission")
    private void setupNotifications(BluetoothGatt gatt) {
        if (!hasBluetoothConnectPermission()) return;
        
        StringBuilder debug = new StringBuilder("Services: ");
        boolean foundUart = false;
        for (BluetoothGattService service : gatt.getServices()) {
            String uuid = service.getUuid().toString().substring(0, 8);
            debug.append(uuid).append(" ");
            
            if (service.getUuid().equals(UART_SERVICE_UUID)) {
                BluetoothGattCharacteristic txChar = service.getCharacteristic(UART_TX_CHAR_UUID);
                if (txChar != null) {
                    broadcastUpdate(ACTION_STATUS_UPDATE, "Enabling UART...");
                    enableNotification(gatt, txChar);
                    foundUart = true;
                }
            }
        }
        
        if (!foundUart) {
            if (!isCacheRefreshed) {
                isCacheRefreshed = true;
                broadcastUpdate(ACTION_STATUS_UPDATE, "UART missing, refreshing cache...");
                refreshDeviceCache(gatt);
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (hasBluetoothConnectPermission() && gatt != null) {
                        try {
                            gatt.discoverServices();
                        } catch (SecurityException ignored) {}
                    }
                }, 1500);
            } else {
                broadcastUpdate(ACTION_STATUS_UPDATE, "No UART. " + debug.toString());
            }
        } else {
            isCacheRefreshed = false;
        }
    }

    private void refreshDeviceCache(BluetoothGatt gatt) {
        try {
            java.lang.reflect.Method refresh = gatt.getClass().getMethod("refresh");
            if (refresh != null) {
                refresh.invoke(gatt);
            }
        } catch (Exception ignored) {}
    }

    @SuppressLint("MissingPermission")
    private void enableNotification(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (!hasBluetoothConnectPermission()) return;
        gatt.setCharacteristicNotification(characteristic, true);
        BluetoothGattDescriptor descriptor = characteristic.getDescriptor(CCC_DESCRIPTOR);
        if (descriptor != null) {
            descriptor.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
            gatt.writeDescriptor(descriptor);
        }
    }

    @SuppressLint("MissingPermission")
    private void readBattery(BluetoothGatt gatt) {
        if (!hasBluetoothConnectPermission()) return;
        BluetoothGattService batteryService = gatt.getService(BATTERY_SERVICE_UUID);
        if (batteryService != null) {
            BluetoothGattCharacteristic batteryChar = batteryService.getCharacteristic(BATTERY_LEVEL_UUID);
            if (batteryChar != null) {
                try {
                    gatt.readCharacteristic(batteryChar);
                } catch (SecurityException ignored) {}
            }
        }
    }

    private final StringBuilder messageBuffer = new StringBuilder();

    private void handleMessage(byte[] value) {
        if (value == null) return;
        String received = new String(value, StandardCharsets.UTF_8);
        messageBuffer.append(received);

        int newlineIndex;
        while ((newlineIndex = messageBuffer.indexOf("\n")) != -1) {
            String line = messageBuffer.substring(0, newlineIndex).trim().toUpperCase(Locale.ROOT);
            messageBuffer.delete(0, newlineIndex + 1);

            if (line.isEmpty()) continue;

            if (line.startsWith("ALARM:")) {
                String type = line.substring(6);
                String alarmLabel = type.equals("FALL") ? "Fall" : "Manual SOS";
                broadcastAlarm(line, alarmLabel);
            } else if (line.startsWith("STATE:")) {
                String state = line.substring(6);
                broadcastUpdate(ACTION_STATUS_UPDATE, "Bracelet: " + state);
                if (state.startsWith("COUNTDOWN")) {
                    broadcastAlarm(line, "Countdown: " + (state.contains("FALL") ? "Fall" : "Manual"));
                }
            } else if (line.startsWith("CANCEL:")) {
                broadcastUpdate(ACTION_STATUS_UPDATE, "Alarm cancelled (" + line.substring(7) + ")");
                // Maybe broadcast an action to dismiss alarm UI
                Intent intent = new Intent(ACTION_STATUS_UPDATE);
                intent.setPackage(getPackageName());
                intent.putExtra(EXTRA_MESSAGE, "CANCELLED");
                sendBroadcast(intent);
            } else if (line.equals("PONG")) {
                broadcastUpdate(ACTION_STATUS_UPDATE, "Bracelet alive (PONG)");
            }
        }
    }

    private void broadcastAlarm(String rawMsg, String label) {
        Intent intent = new Intent(ACTION_ALARM_RECEIVED);
        intent.setPackage(getPackageName());
        intent.putExtra(EXTRA_MESSAGE, rawMsg);
        intent.putExtra(EXTRA_ALARM_TYPE, label);
        intent.putExtra(EXTRA_FROM_BRACELET, true);
        sendBroadcast(intent);
        showAlarmNotification(label);
    }

    private void broadcastUpdate(String action, String message) {
        Intent intent = new Intent(action);
        intent.setPackage(getPackageName());
        intent.putExtra(EXTRA_MESSAGE, message);
        sendBroadcast(intent);
    }

    private void broadcastUpdate(String action, int battery) {
        Intent intent = new Intent(action);
        intent.setPackage(getPackageName());
        intent.putExtra(EXTRA_BATTERY, battery);
        sendBroadcast(intent);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Bracelet Service", NotificationManager.IMPORTANCE_LOW);
            NotificationChannel alarmChannel = new NotificationChannel(ALARM_CHANNEL_ID, "Bracelet Alarms", NotificationManager.IMPORTANCE_HIGH);
            alarmChannel.setDescription("Urgent SDME bracelet alarm alerts");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.createNotificationChannel(channel);
                nm.createNotificationChannel(alarmChannel);
            }
        }
    }

    private Notification createNotification(String text) {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("SDME Bracelet Service")
                .setContentText(text)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentIntent(pi)
                .setOngoing(true)
                .build();
    }

    private void updateNotification(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(NOTIF_ID, createNotification(text));
    }

    private void showAlarmNotification(String alarmType) {
        Intent alarmIntent = new Intent(this, MainActivity.class);
        alarmIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        alarmIntent.putExtra(EXTRA_ALARM_TYPE, alarmType);
        alarmIntent.putExtra(EXTRA_FROM_BRACELET, true);

        PendingIntent alarmPendingIntent = PendingIntent.getActivity(
                this,
                ALARM_NOTIF_ID,
                alarmIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification notification = new NotificationCompat.Builder(this, ALARM_CHANNEL_ID)
                .setContentTitle("SDME " + alarmType + " alarm")
                .setContentText("Bracelet alarm received. Opening emergency mode.")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setContentIntent(alarmPendingIntent)
                .setFullScreenIntent(alarmPendingIntent, true)
                .setAutoCancel(true)
                .build();

        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            nm.notify(ALARM_NOTIF_ID, notification);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onDestroy() {
        closeGatt();
        reconnectHandler.removeCallbacksAndMessages(null);
        batteryHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private boolean hasBluetoothConnectPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                || ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    private void closeGatt() {
        if (bluetoothGatt == null) {
            return;
        }
        try {
            if (hasBluetoothConnectPermission()) {
                bluetoothGatt.close();
            }
        } catch (SecurityException ignored) {
        } finally {
            bluetoothGatt = null;
        }
    }
    
    @SuppressLint("MissingPermission")
    public void sendCommand(String cmd) {
        if (bluetoothGatt == null || !hasBluetoothConnectPermission()) return;
        BluetoothGattService service = bluetoothGatt.getService(UART_SERVICE_UUID);
        if (service != null) {
            BluetoothGattCharacteristic rxChar = service.getCharacteristic(UART_RX_CHAR_UUID);
            if (rxChar != null) {
                String fullCmd = cmd + "\n";
                rxChar.setValue(fullCmd.getBytes(StandardCharsets.UTF_8));
                try {
                    bluetoothGatt.writeCharacteristic(rxChar);
                } catch (SecurityException ignored) {}
            }
        }
    }

    public int getBatteryLevel() {
        return batteryLevel;
    }
}
