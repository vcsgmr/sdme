package com.example.sdme;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.content.ContextCompat;

public class BootReceiver extends BroadcastReceiver {
    private static final String PREFS = "sdme_settings";
    private static final String KEY_FIRST_RUN_SETUP_DONE = "first_run_setup_done";
    private static final String KEY_BRACELET_ADDRESS = "bracelet_address";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean setupDone = prefs.getBoolean(KEY_FIRST_RUN_SETUP_DONE, false);
        boolean hasBracelet = !prefs.getString(KEY_BRACELET_ADDRESS, "").isEmpty();
        if (!setupDone || !hasBracelet || !hasBluetoothConnectPermission(context)) {
            return;
        }

        Intent serviceIntent = new Intent(context, BraceletService.class);
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent);
            } else {
                context.startService(serviceIntent);
            }
        } catch (RuntimeException ignored) {
        }
    }

    private boolean hasBluetoothConnectPermission(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                || ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
                == PackageManager.PERMISSION_GRANTED;
    }
}
