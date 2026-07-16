package com.example.sdme;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelUuid;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.companion.AssociationRequest;
import android.companion.BluetoothLeDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.IntentSender;
import java.util.regex.Pattern;
import android.telephony.PhoneStateListener;
import android.telephony.SmsManager;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.ComponentActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.widget.ImageView;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;

import android.view.ContextThemeWrapper;
import android.view.MotionEvent;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import android.graphics.drawable.StateListDrawable;
import android.content.res.ColorStateList;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class MainActivity extends ComponentActivity {
    private static final int REQ_PERMISSIONS = 42;
    private static final int REQ_SELECT_DEVICE = 43;
    private static final String PREFS = "sdme_settings";
    private static final String KEY_PERSON = "person_name";
    private static final String KEY_DOB = "date_of_birth";
    private static final String KEY_GENDER = "gender";
    private static final String KEY_ALLERGIES = "allergies_json";
    private static final String KEY_MEDICATIONS = "medications_json";
    private static final String KEY_CUSTOM_CONDITION = "custom_condition";
    private static final String KEY_CUSTOM_CONDITIONS = "custom_conditions_json";
    private static final String KEY_IMPLANTS_PRESENT = "implants_present";
    private static final String KEY_CUSTOM_IMPLANT = "custom_implant";
    private static final String KEY_NOTES = "additional_notes";
    private static final String KEY_CONTACTS = "contacts_json";
    private static final String KEY_HISTORY = "alarm_history_json";
    private static final String FIELD_ALARM_ID = "alarm_id";
    private static final String KEY_FIRST_RUN_SETUP_DONE = "first_run_setup_done";
    private static final String KEY_FIRST_RUN_WELCOME_SEEN = "first_run_welcome_seen";
    private static final String KEY_BRACELET_ADDRESS = "bracelet_address";
    private static final String KEY_BRACELET_NAME = "bracelet_name";
    private static final String STATE_CURRENT_PAGE = "state_current_page";
    private static final String STATE_BACK_STACK = "state_back_stack";
    private static final String STATE_PATIENT_EDIT_MODE = "state_patient_edit_mode";
    private static final String STATE_FOCUS_SECTION = "state_focus_section";
    private static final String PAGE_FIRST_RUN_WELCOME = "first_run_welcome";
    private static final String PAGE_FIRST_RUN_MEDICAL = "first_run_medical";
    private static final String PAGE_FIRST_RUN_CONTACTS = "first_run_contacts";
    private static final String PAGE_FIRST_RUN_BRACELET = "first_run_bracelet";
    private static final String PAGE_SETUP_SUCCESS = "setup_success";
    private static final String PAGE_BRACELET = "bracelet";
    private static final String PAGE_HISTORY = "history";
    private static final String PAGE_SETTINGS = "settings";
    private static final String PAGE_MEDICAL_PROFILE = "medical_profile";
    private static final String PAGE_CONTACTS = "contacts";
    private static final String PAGE_ALARM_TESTING = "alarm_testing";
    private static final String PAGE_RESET = "reset";
    private static final UUID UART_SERVICE_UUID = UUID.fromString("6e400001-b5a3-f393-e0a9-e50e24dcca9e");
    private static final UUID CCC_DESCRIPTOR = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");
    private static final String ACTION_SMS_SENT = "com.example.sdme.SMS_SENT";
    private static final int COLOR_BACKGROUND = 0xFFFFFFFF;
    private static final int COLOR_SURFACE = 0xFFF5F7FA;
    private static final int COLOR_CARD = 0xFFFFFFFF;
    private static final int COLOR_TEXT = 0xFF111827;
    private static final int COLOR_MUTED = 0xFF475467;
    private static final int COLOR_BORDER = 0xFFD0D5DD;
    private static final int COLOR_PRIMARY = 0xFF0F766E;
    private static final int COLOR_DANGER = 0xFFB42318;
    private static final int COLOR_WARNING = 0xFFEAAA08;
    private static final int COLOR_SUCCESS = 0xFF027A48;
    private static final long MIN_REACHED_CALL_MS = 20_000L;

    private final List<EmergencyContact> contacts = new ArrayList<>();
    private final Map<String, BluetoothDevice> scannedDevices = new LinkedHashMap<>();
    private final Map<String, Boolean> devicesWithUart = new LinkedHashMap<>();

    private SharedPreferences prefs;
    private ScrollView scrollView;
    private LinearLayout pageContainer;
    private FrameLayout overlayContainer;
    private BottomNavigationView bottomNavigation;
    private LinearLayout contactList;
    private LinearLayout allergyList;
    private LinearLayout customConditionList;
    private LinearLayout medicationList;
    private LinearLayout implantDetailsContainer;
    private LinearLayout emergencyDashboard;
    private TextView emergencyCurrentStatus;
    private Button retryNowButton;
    private TextView braceletText;
    private EditText personNameInput;
    private EditText dateOfBirthInput;
    private Spinner genderSpinner;
    private Spinner implantsPresentSpinner;
    private EditText customImplantInput;
    private EditText additionalNotesInput;
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothLeScanner scanner;
    private BluetoothGatt gatt;
    private TelephonyManager telephonyManager;
    private PhoneStateListener phoneStateListener;
    private boolean callWasActive;
    private long callActiveSinceMs;
    private int pendingCallIndex = -1;
    private boolean isReorderMode = false;
    private boolean isPatientEditMode = false;
    private String focusSection = null;
    private int batteryLevel = -1;
    private JSONObject currentEmergencyResults;
    private final Handler retryHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingNextCallRunnable;
    private boolean isEmergencyActive = false;
    private boolean isFirstRunSetupActive = false;
    private int countdownSeconds = 0;
    private int braceletCountdownSeconds = 0;
    private int retryDotFrame = 0;
    private boolean retrySecondTick = false;
    private int smsExpectedParts = 0;
    private int smsCompletedParts = 0;
    private int smsFailedParts = 0;
    private String currentPageKey = null;
    private boolean isRestoringPage = false;
    private final ArrayList<String> pageBackStack = new ArrayList<>();

    private final Runnable retryRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isEmergencyActive) return;
            
            if (countdownSeconds > 0) {
                retryDotFrame = (retryDotFrame + 1) % 4;
                if (retrySecondTick) countdownSeconds--;
                retrySecondTick = !retrySecondTick;
                retryHandler.postDelayed(this, 500);
            } else {
                retryDotFrame = 0;
                retrySecondTick = false;
                autoRetryFailedSteps();
            }
        }
    };

    private final BroadcastReceiver serviceReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (BraceletService.ACTION_STATUS_UPDATE.equals(action)) {
                String msg = intent.getStringExtra(BraceletService.EXTRA_MESSAGE);
                updateBraceletStatusUi(msg);
                if (msg != null) {
                    setStatus(msg);
                    if ("CANCELLED".equals(msg)) {
                        finishEmergencyUi();
                    }
                }
            } else if (BraceletService.ACTION_BATTERY_UPDATE.equals(action)) {
                batteryLevel = intent.getIntExtra(BraceletService.EXTRA_BATTERY, -1);
                updateBatteryUi();
            } else if (BraceletService.ACTION_ALARM_RECEIVED.equals(action)) {
                handleBraceletAlarmIntent(intent);
            } else if (ACTION_SMS_SENT.equals(action)) {
                handleSmsSentResult(getResultCode());
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        loadContacts();
        setupBluetooth();
        restoreNavigationState(savedInstanceState);
        buildUi();
        setupEmergencyBackHandling();
        registerPhoneStateListener();
        
        IntentFilter filter = new IntentFilter();
        filter.addAction(BraceletService.ACTION_STATUS_UPDATE);
        filter.addAction(BraceletService.ACTION_BATTERY_UPDATE);
        filter.addAction(BraceletService.ACTION_ALARM_RECEIVED);
        filter.addAction(ACTION_SMS_SENT);
        ContextCompat.registerReceiver(this, serviceReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
        
        connectSavedBracelet();
        handleBraceletAlarmIntent(getIntent());
    }

    private void restoreNavigationState(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            return;
        }

        currentPageKey = savedInstanceState.getString(STATE_CURRENT_PAGE);
        ArrayList<String> restoredStack = savedInstanceState.getStringArrayList(STATE_BACK_STACK);
        if (restoredStack != null) {
            pageBackStack.clear();
            pageBackStack.addAll(restoredStack);
        }
        isPatientEditMode = savedInstanceState.getBoolean(STATE_PATIENT_EDIT_MODE, isPatientEditMode);
        focusSection = savedInstanceState.getString(STATE_FOCUS_SECTION);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_CURRENT_PAGE, currentPageKey);
        outState.putStringArrayList(STATE_BACK_STACK, new ArrayList<>(pageBackStack));
        outState.putBoolean(STATE_PATIENT_EDIT_MODE, isPatientEditMode);
        outState.putString(STATE_FOCUS_SECTION, focusSection);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAlarmTestingPageIfVisible();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleBraceletAlarmIntent(intent);
    }

    private void startBraceletService() {
        if (!canStartBraceletService()) {
            return;
        }
        Intent intent = new Intent(this, BraceletService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
    }

    @Override
    protected void onDestroy() {
        stopBleScan();
        try {
            unregisterReceiver(serviceReceiver);
        } catch (Exception ignored) {}
        if (telephonyManager != null && phoneStateListener != null) {
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
        }
        super.onDestroy();
    }

    private void buildUi() {
        FrameLayout root = findViewById(R.id.main);
        root.setBackgroundColor(COLOR_BACKGROUND);
        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setPadding(dp(18), dp(16), dp(18), 0); // Bottom padding handled by nav
        shell.setBackgroundColor(COLOR_BACKGROUND);

        // Content Area: ScrollView + Fixed Overlay
        FrameLayout mainContentArea = new FrameLayout(this);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        shell.addView(mainContentArea, contentParams);

        scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);
        pageContainer = new LinearLayout(this);
        pageContainer.setOrientation(LinearLayout.VERTICAL);
        pageContainer.setPadding(0, dp(10), 0, dp(80)); // Padding for floating buttons
        scrollView.addView(pageContainer);
        mainContentArea.addView(scrollView);

        overlayContainer = new FrameLayout(this);
        mainContentArea.addView(overlayContainer, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        root.addView(shell);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            shell.setPadding(dp(18), top + dp(12), dp(18), 0);
            return insets;
        });

        bottomNavigation = (BottomNavigationView) createBottomNavigation();
        shell.addView(bottomNavigation);

        if (currentPageKey != null) {
            showPageByKey(currentPageKey);
        } else if (!prefs.getBoolean(KEY_FIRST_RUN_SETUP_DONE, false)) {
            if (!prefs.getBoolean(KEY_FIRST_RUN_WELCOME_SEEN, false)) {
                showFirstRunWelcomePage();
            } else if (!hasBasicProfile()) {
                showFirstRunMedicalProfilePage();
            } else if (contacts.isEmpty()) {
                showFirstRunContactsPage();
            } else {
                showFirstRunBraceletSetupPage();
            }
        } else {
            showBraceletPage();
        }
    }

    private void trackPage(String pageKey) {
        if (pageKey == null) {
            return;
        }
        if (isRestoringPage) {
            currentPageKey = pageKey;
            updateBottomNavigationSelection(pageKey);
            return;
        }
        if (pageKey.equals(currentPageKey)) {
            updateBottomNavigationSelection(pageKey);
            return;
        }
        if (currentPageKey != null) {
            pageBackStack.add(currentPageKey);
        }
        currentPageKey = pageKey;
        updateBottomNavigationSelection(pageKey);
    }

    private void showPageByKey(String pageKey) {
        if (pageKey == null) {
            showBraceletPage();
            return;
        }

        isRestoringPage = true;
        try {
            switch (pageKey) {
                case PAGE_FIRST_RUN_WELCOME:
                    showFirstRunWelcomePage();
                    break;
                case PAGE_FIRST_RUN_MEDICAL:
                    showFirstRunMedicalProfilePage();
                    break;
                case PAGE_FIRST_RUN_CONTACTS:
                    showFirstRunContactsPage();
                    break;
                case PAGE_FIRST_RUN_BRACELET:
                    showFirstRunBraceletSetupPage();
                    break;
                case PAGE_SETUP_SUCCESS:
                    showFirstRunSetupSuccessPage();
                    break;
                case PAGE_HISTORY:
                    showHistoryPage();
                    break;
                case PAGE_SETTINGS:
                    showSettingsPage();
                    break;
                case PAGE_MEDICAL_PROFILE:
                    showPatientMedicalPage();
                    break;
                case PAGE_CONTACTS:
                    showContactsPage();
                    break;
                case PAGE_ALARM_TESTING:
                    showAlarmTestingPage();
                    break;
                case PAGE_RESET:
                    showResetPage();
                    break;
                case PAGE_BRACELET:
                default:
                    showBraceletPage();
                    break;
            }
        } finally {
            isRestoringPage = false;
        }
    }

    private boolean goBackToPreviousPage() {
        if (pageBackStack.isEmpty()) {
            return false;
        }

        String previousPage = pageBackStack.remove(pageBackStack.size() - 1);
        showPageByKey(previousPage);
        return true;
    }

    private void updateBottomNavigationSelection(String pageKey) {
        if (bottomNavigation == null) {
            return;
        }

        int itemId = bottomNavigationItemForPage(pageKey);
        if (itemId != 0 && bottomNavigation.getMenu().findItem(itemId) != null) {
            bottomNavigation.getMenu().findItem(itemId).setChecked(true);
        }
    }

    private int bottomNavigationItemForPage(String pageKey) {
        if (PAGE_BRACELET.equals(pageKey)) {
            return 4;
        }
        if (PAGE_HISTORY.equals(pageKey)) {
            return 5;
        }
        if (PAGE_SETTINGS.equals(pageKey)
                || PAGE_MEDICAL_PROFILE.equals(pageKey)
                || PAGE_CONTACTS.equals(pageKey)
                || PAGE_ALARM_TESTING.equals(pageKey)
                || PAGE_RESET.equals(pageKey)) {
            return 6;
        }
        return 0;
    }

    private boolean hasBasicProfile() {
        return !prefs.getString(KEY_PERSON, "").trim().isEmpty();
    }

    private String animatedRetryDots() {
        if (retryDotFrame == 0) return "";
        if (retryDotFrame == 1) return ".";
        if (retryDotFrame == 2) return "..";
        return "...";
    }

    private void showFirstRunWelcomePage() {
        trackPage(PAGE_FIRST_RUN_WELCOME);
        isFirstRunSetupActive = true;
        isPatientEditMode = false;
        setBottomNavigationVisible(false);
        clearPage();

        pageContainer.addView(title("Welcome to SDME"));
        pageContainer.addView(note("SDME helps share your medical info and alert contacts during an emergency."));

        LinearLayout stepsCard = new LinearLayout(this);
        stepsCard.setOrientation(LinearLayout.VERTICAL);
        stepsCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        stepsCard.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 14));

        stepsCard.addView(welcomeStep("1. Add medical information"));
        stepsCard.addView(welcomeStep("2. Add emergency contacts"));
        stepsCard.addView(welcomeStep("3. Link your bracelet or skip it for now"));

        LinearLayout.LayoutParams cardParams = matchWrap();
        cardParams.setMargins(0, dp(8), 0, dp(14));
        pageContainer.addView(stepsCard, cardParams);

        pageContainer.addView(note("Your data stays on this device."));

        Button startBtn = button("Start setup", v -> {
            prefs.edit().putBoolean(KEY_FIRST_RUN_WELCOME_SEEN, true).apply();
            showFirstRunMedicalProfilePage();
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.gravity = Gravity.BOTTOM;
        lp.setMargins(dp(16), 0, dp(16), dp(16));
        if (overlayContainer != null) overlayContainer.addView(startBtn, lp);
    }

    private TextView welcomeStep(String text) {
        TextView step = new TextView(this);
        step.setText(text);
        step.setTextSize(16);
        step.setTypeface(Typeface.DEFAULT_BOLD);
        step.setTextColor(COLOR_TEXT);
        step.setPadding(0, dp(8), 0, dp(8));
        return step;
    }

    private void showFirstRunMedicalProfilePage() {
        trackPage(PAGE_FIRST_RUN_MEDICAL);
        isFirstRunSetupActive = true;
        isPatientEditMode = true;
        setBottomNavigationVisible(false);
        clearPage();
        pageContainer.addView(title("Medical Profile"));
        pageContainer.addView(note("Please fill in the patient information first. It will be included in emergency messages."));
        renderPatientEditMode();

        Button continueBtn = button("Continue to Emergency Contacts", v -> {
            savePatientMedicalInfo();
            showFirstRunContactsPage();
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.gravity = Gravity.BOTTOM;
        lp.setMargins(dp(16), 0, dp(16), dp(16));
        if (overlayContainer != null) overlayContainer.addView(continueBtn, lp);
    }

    private void showFirstRunContactsPage() {
        trackPage(PAGE_FIRST_RUN_CONTACTS);
        isFirstRunSetupActive = true;
        isPatientEditMode = false;
        setBottomNavigationVisible(false);
        clearPage();
        pageContainer.addView(title("Emergency Contacts"));
        pageContainer.addView(note("Add at least one emergency contact. Contacts are called in the order listed here."));

        Button addBtn = button("Add contact", v -> showContactDialog(null, -1));
        pageContainer.addView(addBtn);

        contactList = new LinearLayout(this);
        contactList.setOrientation(LinearLayout.VERTICAL);
        pageContainer.addView(contactList);
        renderContacts();

        Button continueBtn = button("Continue to Bracelet Setup", v -> {
            if (contacts.isEmpty()) {
                toast("Please add at least one emergency contact.");
                return;
            }
            showFirstRunBraceletSetupPage();
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.gravity = Gravity.BOTTOM;
        lp.setMargins(dp(16), 0, dp(16), dp(16));
        if (overlayContainer != null) overlayContainer.addView(continueBtn, lp);
    }

    private void showFirstRunBraceletSetupPage() {
        trackPage(PAGE_FIRST_RUN_BRACELET);
        isFirstRunSetupActive = true;
        isPatientEditMode = false;
        setBottomNavigationVisible(false);
        clearPage();
        pageContainer.addView(title("Bracelet Setup"));
        pageContainer.addView(note("Link the SDME bracelet now if it is nearby. You can also finish setup and link it later from Settings."));
        addBraceletSetupCard();

        Button finishBtn = button("Finish setup", v -> {
            prefs.edit().putBoolean(KEY_FIRST_RUN_SETUP_DONE, true).apply();
            isFirstRunSetupActive = false;
            showFirstRunSetupSuccessPage();
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        lp.gravity = Gravity.BOTTOM;
        lp.setMargins(dp(16), 0, dp(16), dp(16));
        if (overlayContainer != null) overlayContainer.addView(finishBtn, lp);
    }

    private void showFirstRunSetupSuccessPage() {
        trackPage(PAGE_SETUP_SUCCESS);
        setBottomNavigationVisible(false);
        clearPage();
        pageContainer.addView(title("Setup successful"));
        pageContainer.addView(note("Your setup is complete. We recommend testing the alarm flow now. You can also do this later under Settings -> Alarm Testing."));

        Button testNowBtn = button("Test out now", v -> {
            setBottomNavigationVisible(true);
            showAlarmTestingPage();
        });
        pageContainer.addView(testNowBtn);

        Button testLaterBtn = button("Test out later", v -> {
            showBraceletPage();
        });
        pageContainer.addView(testLaterBtn);
    }

    private void setBottomNavigationVisible(boolean visible) {
        if (bottomNavigation != null) {
            bottomNavigation.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    private void setupEmergencyBackHandling() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isEmergencyLocked()) {
                    toast("Back navigation is disabled during an active emergency.");
                    return;
                }

                if (goBackToPreviousPage()) {
                    return;
                }

                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });
    }

    private boolean isEmergencyLocked() {
        boolean emergencyViewVisible = overlayContainer != null
                && overlayContainer.getVisibility() == View.VISIBLE
                && emergencyDashboard != null
                && emergencyDashboard.getParent() != null;
        return isEmergencyActive || pendingCallIndex >= 0 || emergencyViewVisible;
    }

    private void clearEmergencyOverlay() {
        if (overlayContainer != null) {
            overlayContainer.setVisibility(View.GONE);
            overlayContainer.removeAllViews();
        }
        emergencyDashboard = null;
        emergencyCurrentStatus = null;
        retryNowButton = null;
    }

    private void finishEmergencyUi() {
        isEmergencyActive = false;
        pendingCallIndex = -1;
        callWasActive = false;
        callActiveSinceMs = 0L;
        retryHandler.removeCallbacks(retryRunnable);
        cancelPendingNextCall();
        clearEmergencyOverlay();
        setBottomNavigationVisible(true);
    }

    private void stopEmergencyChain() {
        sendBraceletCommand("CANCEL");
        finishEmergencyUi();
        toast("Emergency chain stopped by user.");
        try {
            if (currentEmergencyResults != null) {
                currentEmergencyResults.put("final_status", "Stopped by user");
                saveAlarmToHistory(currentEmergencyResults.optString("type"));
            }
        } catch (JSONException ignored) {}
        showEmergencyResolutionDialog();
    }

    private void cancelPendingNextCall() {
        if (pendingNextCallRunnable != null) {
            retryHandler.removeCallbacks(pendingNextCallRunnable);
            pendingNextCallRunnable = null;
        }
    }

    private void saveAlarmToHistory(String type) {
        String historyJson = prefs.getString(KEY_HISTORY, "[]");
        try {
            JSONArray array = new JSONArray(historyJson);
            JSONObject event = currentEmergencyResults != null ? currentEmergencyResults : new JSONObject();
            if (currentEmergencyResults == null) {
                event.put("type", type);
                event.put("timestamp", System.currentTimeMillis());
            }
            ensureAlarmId(event);
            event.put("updated_at", System.currentTimeMillis());
            event.put("call_summary", buildCallSummary(event));

            JSONArray newArray = new JSONArray();
            boolean updatedExistingEvent = false;
            newArray.put(event);
            for (int i = 0; i < array.length(); i++) {
                JSONObject existing = array.optJSONObject(i);
                if (!updatedExistingEvent && existing != null && isSameAlarmEvent(event, existing)) {
                    updatedExistingEvent = true;
                    continue;
                }
                newArray.put(array.get(i));
            }
            
            // Limit history to last 50 events
            if (newArray.length() > 50) {
                JSONArray limitedArray = new JSONArray();
                for (int i = 0; i < 50; i++) {
                    limitedArray.put(newArray.get(i));
                }
                newArray = limitedArray;
            }
            
            prefs.edit().putString(KEY_HISTORY, newArray.toString()).apply();
        } catch (JSONException ignored) {}
    }

    private void ensureAlarmId(JSONObject event) throws JSONException {
        if (!event.has(FIELD_ALARM_ID) || event.optString(FIELD_ALARM_ID).isEmpty()) {
            String type = event.optString("type", "Alarm");
            long timestamp = event.optLong("timestamp", System.currentTimeMillis());
            event.put(FIELD_ALARM_ID, type + "-" + timestamp);
        }
    }

    private boolean isSameAlarmEvent(JSONObject event, JSONObject existing) {
        String alarmId = event.optString(FIELD_ALARM_ID, "");
        String existingAlarmId = existing.optString(FIELD_ALARM_ID, "");
        if (!alarmId.isEmpty() && alarmId.equals(existingAlarmId)) {
            return true;
        }
        return event.optLong("timestamp", -1) == existing.optLong("timestamp", -2)
                && event.optString("type", "").equals(existing.optString("type", ""));
    }

    private String buildCallSummary(JSONObject event) {
        JSONArray calls = event.optJSONArray("calls");
        if (calls == null || calls.length() == 0) {
            return "No calls attempted.";
        }

        int reached = 0;
        int repeatAttempts = 0;
        String lastCallName = "";
        String lastCallStatus = "";
        Map<String, Integer> attemptsByContact = new LinkedHashMap<>();

        for (int i = 0; i < calls.length(); i++) {
            JSONObject call = calls.optJSONObject(i);
            if (call == null) {
                continue;
            }

            String name = call.optString("name", "Unknown");
            String status = call.optString("status", "Unknown");
            int previousAttempts = attemptsByContact.containsKey(name) ? attemptsByContact.get(name) : 0;
            attemptsByContact.put(name, previousAttempts + 1);
            if (previousAttempts > 0) {
                repeatAttempts++;
            }
            if (status.contains("Reached")) {
                reached++;
            }
            lastCallName = name;
            lastCallStatus = status;
        }

        String attemptsText = calls.length() == 1 ? "1 call attempt" : calls.length() + " call attempts";
        String reachedText = reached == 1 ? "1 reached" : reached + " reached";
        String repeatText = repeatAttempts == 1 ? "1 repeat" : repeatAttempts + " repeats";
        String summary = attemptsText + ", " + reachedText + ", " + repeatText;

        if (!lastCallName.isEmpty()) {
            summary += ". Last: " + lastCallName + " - " + lastCallStatus;
        }
        return summary;
    }

    private View createBottomNavigation() {
        Context themedContext = new ContextThemeWrapper(this, com.google.android.material.R.style.Theme_Material3_Light_NoActionBar);
        BottomNavigationView nav = new BottomNavigationView(themedContext);
        nav.setBackgroundColor(COLOR_CARD);
        nav.setElevation(dp(8));
        nav.setLabelVisibilityMode(BottomNavigationView.LABEL_VISIBILITY_LABELED);
        
        nav.getMenu().add(0, 4, 0, "Bracelet").setIcon(R.drawable.bluetooth);
        nav.getMenu().add(0, 5, 1, "History").setIcon(R.drawable.rotate_ccw);
        nav.getMenu().add(0, 6, 2, "Settings").setIcon(R.drawable.settings);

        // Styling
        int[][] states = new int[][] {
            new int[] { android.R.attr.state_checked },
            new int[] { -android.R.attr.state_checked }
        };
        int[] colors = new int[] { COLOR_PRIMARY, COLOR_MUTED };
        nav.setItemIconTintList(new ColorStateList(states, colors));
        nav.setItemTextColor(new ColorStateList(states, colors));

        nav.setOnItemSelectedListener(item -> {
            if (isFirstRunSetupActive) {
                toast("Please complete the first setup first.");
                return false;
            }
            if (isEmergencyLocked()) {
                toast("Navigation is disabled during an active emergency.");
                return false;
            }
            isPatientEditMode = false;
            int id = item.getItemId();
            if (id == 4) showBraceletPage();
            else if (id == 5) showHistoryPage();
            else if (id == 6) showSettingsPage();
            return true;
        });

        return nav;
    }

    private void clearPage() {
        pageContainer.removeAllViews();
        if (overlayContainer != null) {
            overlayContainer.removeAllViews();
            overlayContainer.setVisibility(View.VISIBLE);
        }
        personNameInput = null;
        dateOfBirthInput = null;
        genderSpinner = null;
        implantsPresentSpinner = null;
        customConditionList = null;
        customImplantInput = null;
        additionalNotesInput = null;
        contactList = null;
        allergyList = null;
        medicationList = null;
        implantDetailsContainer = null;
        braceletText = null;
    }

    private void showPatientMedicalPage() {
        trackPage(PAGE_MEDICAL_PROFILE);
        if (!isFirstRunSetupActive) setBottomNavigationVisible(true);
        clearPage();

        if (!isPatientEditMode) {
            pageContainer.addView(title("Medical Data"));
            
            Button editBtn = button("Edit", v -> {
                isPatientEditMode = true;
                showPatientMedicalPage();
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(110), dp(48));
            lp.gravity = Gravity.BOTTOM | Gravity.END;
            lp.setMargins(0, 0, dp(16), dp(16));
            if (overlayContainer != null) overlayContainer.addView(editBtn, lp);

            renderPatientDisplayMode();
        } else {
            pageContainer.addView(title("Medical Data"));

            Button doneBtn = button("Done", v -> {
                isPatientEditMode = false;
                showPatientMedicalPage();
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(120), dp(48));
            lp.gravity = Gravity.BOTTOM | Gravity.END;
            lp.setMargins(0, 0, dp(16), dp(16));
            if (overlayContainer != null) overlayContainer.addView(doneBtn, lp);

            renderPatientEditMode();
        }
    }

    private void renderPatientDisplayMode() {
        String name = prefs.getString(KEY_PERSON, "");
        String dob = prefs.getString(KEY_DOB, "");
        String gender = prefs.getString(KEY_GENDER, "");
        String notes = prefs.getString(KEY_NOTES, "");

        if (!name.isEmpty() || !dob.isEmpty() || (!gender.isEmpty() && !gender.equals("Select..."))) {
            pageContainer.addView(largeSection("Personal Information"));
            if (!name.isEmpty()) pageContainer.addView(displayItem("Name", name, v -> startEdit("personal")));
            if (!dob.isEmpty()) pageContainer.addView(displayItem("Date of Birth", dob, v -> startEdit("personal")));
            if (!gender.isEmpty() && !gender.equals("Select..."))
                pageContainer.addView(displayItem("Gender", gender, v -> startEdit("personal")));
        }

        List<Allergy> allergies = loadAllergies();
        if (!allergies.isEmpty()) {
            pageContainer.addView(largeSection("Allergies"));
            for (Allergy a : allergies) {
                String detail = a.severity;
                if (!a.reaction.isEmpty()) detail += " • " + a.reaction;
                pageContainer.addView(displayItem(a.name, detail, v -> startEdit("allergies")));
            }
        }

        List<String> activeConditions = new ArrayList<>();
        for (String cond : conditionOptions()) {
            if (prefs.getBoolean("condition_" + cond, false)) activeConditions.add(cond);
        }
        activeConditions.addAll(loadCustomConditions());
        if (!activeConditions.isEmpty()) {
            pageContainer.addView(largeSection("Conditions"));
            for (String c : activeConditions) {
                pageContainer.addView(displayItem("• " + c, null, v -> startEdit("conditions")));
            }
        }

        List<Medication> medications = loadMedications();
        if (!medications.isEmpty()) {
            pageContainer.addView(largeSection("Medications"));
            for (Medication m : medications) {
                pageContainer.addView(displayItem(m.name, medicationDetails(m), v -> startEdit("medications")));
            }
        }

        String implants = prefs.getString(KEY_IMPLANTS_PRESENT, "");
        if ("Yes".equals(implants)) {
            pageContainer.addView(largeSection("Implants"));
            List<String> activeImplants = new ArrayList<>();
            for (String imp : implantOptions()) {
                if (prefs.getBoolean("implant_" + imp, false)) activeImplants.add(imp);
            }
            List<String> customImplants = loadStringList("custom_implants_json");
            for (String ci : customImplants) {
                if (prefs.getBoolean("implant_" + ci, true)) activeImplants.add(ci);
            }

            for (String i : activeImplants) {
                pageContainer.addView(displayItem(i, null, v -> startEdit("implants")));
            }
        }

        if (!notes.isEmpty()) {
            pageContainer.addView(largeSection("Additional Notes"));
            pageContainer.addView(displayItem(notes, null, v -> startEdit("notes")));
        }
    }

    private void startEdit(String section) {
        isPatientEditMode = true;
        focusSection = section;
        showPatientMedicalPage();
    }

    private void scrollToSection(View view) {
        if (view != null && scrollView != null) {
            view.post(() -> scrollView.smoothScrollTo(0, view.getTop()));
        }
    }

    private View displayItem(String primary, String secondary, View.OnClickListener onClick) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(0, dp(14), 0, dp(14));
        layout.setOnClickListener(onClick);

        boolean isLabelPair = primary.equals("Name") || primary.equals("Date of Birth") || primary.equals("Gender");

        if (isLabelPair) {
            TextView tvLabel = new TextView(this);
            tvLabel.setText(primary);
            tvLabel.setTextSize(13);
            tvLabel.setTextColor(COLOR_MUTED);
            tvLabel.setTypeface(Typeface.DEFAULT_BOLD);
            layout.addView(tvLabel);

            TextView tvValue = new TextView(this);
            tvValue.setText(secondary);
            tvValue.setTextSize(18);
            tvValue.setTextColor(COLOR_TEXT);
            layout.addView(tvValue);
        } else if (secondary == null) {
            // Single value item (like bulleted condition or full notes)
            TextView tvValue = new TextView(this);
            tvValue.setText(primary);
            tvValue.setTextSize(18);
            tvValue.setTextColor(COLOR_TEXT);
            layout.addView(tvValue);
        } else {
            // Muted label + Large value (like Medication Name + Dose)
            TextView tvPrimary = new TextView(this);
            tvPrimary.setText(primary);
            tvPrimary.setTextSize(14);
            tvPrimary.setTextColor(COLOR_MUTED);
            tvPrimary.setTypeface(Typeface.DEFAULT_BOLD);
            layout.addView(tvPrimary);

            TextView tvSecondary = new TextView(this);
            tvSecondary.setText(secondary);
            tvSecondary.setTextSize(18);
            tvSecondary.setTextColor(COLOR_TEXT);
            layout.addView(tvSecondary);
        }

        return layout;
    }

    private void renderPatientEditMode() {
        View personalHeader = section("Personal Information");
        pageContainer.addView(personalHeader);
        if ("personal".equals(focusSection)) scrollToSection(personalHeader);

        personNameInput = input("Patient name");
        personNameInput.setText(prefs.getString(KEY_PERSON, ""));
        personNameInput.setSingleLine(true);
        personNameInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        bindTextAutoSave(personNameInput, KEY_PERSON);
        pageContainer.addView(personNameInput);

        dateOfBirthInput = input("Date of birth");
        dateOfBirthInput.setText(prefs.getString(KEY_DOB, ""));
        dateOfBirthInput.setFocusable(false);
        dateOfBirthInput.setOnClickListener(v -> showDatePicker());
        pageContainer.addView(dateOfBirthInput);
        pageContainer.addView(label("Gender"));
        genderSpinner = spinner(genderOptions(), prefs.getString(KEY_GENDER, ""));
        bindSpinnerAutoSave(genderSpinner, KEY_GENDER);
        pageContainer.addView(genderSpinner);
        addMedicalFields();

        View notesHeader = section("Additional Notes");
        pageContainer.addView(notesHeader);
        if ("notes".equals(focusSection)) scrollToSection(notesHeader);

        additionalNotesInput = input("Additional notes");
        additionalNotesInput.setMinLines(4);
        additionalNotesInput.setGravity(Gravity.TOP);
        additionalNotesInput.setText(prefs.getString(KEY_NOTES, ""));
        bindTextAutoSave(additionalNotesInput, KEY_NOTES);
        pageContainer.addView(additionalNotesInput);

        // Spacer to ensure nothing is hidden by keyboard
        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(1, dp(400)));
        pageContainer.addView(spacer);

        focusSection = null;
    }

    private void showContactsPage() {
        trackPage(PAGE_CONTACTS);
        if (!isFirstRunSetupActive) setBottomNavigationVisible(true);
        clearPage();
        pageContainer.addView(title("Emergency Contacts"));
        
        TextView info = new TextView(this);
        info.setText("Contacts will be called in the order listed below.");
        info.setTextSize(13);
        info.setTextColor(COLOR_MUTED);
        info.setPadding(dp(2), 0, 0, dp(12));
        pageContainer.addView(info);

        Button addBtn = button("Add contact", v -> {
            if (!isReorderMode) showContactDialog(null, -1);
        });
        if (isReorderMode) {
            addBtn.setBackground(rounded(COLOR_SURFACE, COLOR_BORDER, 12));
            addBtn.setTextColor(COLOR_MUTED);
            addBtn.setAlpha(0.6f);
        }

        String reorderText = isReorderMode ? "Done" : "Reorder";
        Button reorderBtn = button(reorderText, v -> {
            isReorderMode = !isReorderMode;
            showContactsPage();
        });
        if (isReorderMode) {
            reorderBtn.setBackground(rounded(COLOR_PRIMARY, COLOR_PRIMARY, 12));
            reorderBtn.setTextColor(Color.WHITE);
        }

        if (contacts.size() >= 2 || isReorderMode) {
            pageContainer.addView(row(addBtn, reorderBtn));
        } else {
            pageContainer.addView(addBtn);
        }
        contactList = new LinearLayout(this);
        contactList.setOrientation(LinearLayout.VERTICAL);
        pageContainer.addView(contactList);
        renderContacts();
    }

    private void showMedicalPage() {
        clearPage();
        addMedicalFields();
    }

    private void addMedicalFields() {
        // Renamed to be consistent
        View allergyHeader = section("Allergies");
        pageContainer.addView(allergyHeader);
        if ("allergies".equals(focusSection)) scrollToSection(allergyHeader);

        allergyList = new LinearLayout(this);
        allergyList.setOrientation(LinearLayout.VERTICAL);
        pageContainer.addView(allergyList);
        renderAllergies();
        pageContainer.addView(button("Add allergy", v -> showAllergyDialog(null, -1)));

        View conditionHeader = section("Conditions");
        pageContainer.addView(conditionHeader);
        if ("conditions".equals(focusSection)) scrollToSection(conditionHeader);

        for (String condition : conditionOptions()) {
            pageContainer.addView(checkBox(condition, "condition_" + condition));
        }
        customConditionList = new LinearLayout(this);
        customConditionList.setOrientation(LinearLayout.VERTICAL);
        pageContainer.addView(customConditionList);
        renderCustomConditions();
        pageContainer.addView(button("Add condition", v -> showConditionDialog("", -1)));

        View medicationHeader = section("Medications");
        pageContainer.addView(medicationHeader);
        if ("medications".equals(focusSection)) scrollToSection(medicationHeader);

        medicationList = new LinearLayout(this);
        medicationList.setOrientation(LinearLayout.VERTICAL);
        pageContainer.addView(medicationList);
        renderMedications();
        pageContainer.addView(button("Add medication", v -> showMedicationDialog(null, -1)));

        View implantHeader = section("Implants");
        pageContainer.addView(implantHeader);
        if ("implants".equals(focusSection)) scrollToSection(implantHeader);

        View implantsHeader = label("Implants present?");
        pageContainer.addView(implantsHeader);
        implantsPresentSpinner = spinner(new String[]{"No", "Yes"}, prefs.getString(KEY_IMPLANTS_PRESENT, ""));
        bindSpinnerAutoSave(implantsPresentSpinner, KEY_IMPLANTS_PRESENT);
        pageContainer.addView(implantsPresentSpinner);

        implantDetailsContainer = new LinearLayout(this);
        implantDetailsContainer.setOrientation(LinearLayout.VERTICAL);
        for (String implant : implantOptions()) {
            implantDetailsContainer.addView(checkBox(implant, "implant_" + implant));
        }
        pageContainer.addView(implantDetailsContainer);

        LinearLayout customImplantList = new LinearLayout(this);
        customImplantList.setOrientation(LinearLayout.VERTICAL);
        pageContainer.addView(customImplantList);
        renderCustomImplants(customImplantList);

        pageContainer.addView(button("Add implant", v -> showImplantDialog(customImplantList)));

        updateImplantDetailsVisibility();
        implantsPresentSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                prefs.edit().putString(KEY_IMPLANTS_PRESENT, parent.getItemAtPosition(position).toString()).apply();
                updateImplantDetailsVisibility();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                updateImplantDetailsVisibility();
            }
        });
    }

    private void renderCustomImplants(LinearLayout container) {
        container.removeAllViews();
        List<String> implants = loadStringList("custom_implants_json");
        for (int i = 0; i < implants.size(); i++) {
            final int index = i;
            String imp = implants.get(i);
            String key = "implant_" + imp;

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(4), dp(4), dp(12), dp(4));
            item.setLayoutParams(matchWrap());
            item.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 12));

            CheckBox cb = new CheckBox(this);
            cb.setText(imp);
            cb.setTextSize(16);
            cb.setTextColor(COLOR_TEXT);
            cb.setChecked(prefs.getBoolean(key, true));
            cb.setOnCheckedChangeListener((bv, isChecked) -> prefs.edit().putBoolean(key, isChecked).apply());

            item.addView(cb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            item.addView(smallButton("Edit", v -> showImplantDialog(container, imp, index)));
            item.addView(smallButton("Delete", v -> {
                implants.remove(index);
                saveStringList("custom_implants_json", implants);
                renderCustomImplants(container);
            }));
            container.addView(item);
        }
    }

    private void showImplantDialog(LinearLayout container) {
        showImplantDialog(container, "", -1);
    }

    private void showImplantDialog(LinearLayout container, String existing, int index) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18), dp(10), dp(18), dp(4));
        EditText input = input("Implant name");
        input.setText(existing);
        form.addView(input);
        new AlertDialog.Builder(this)
                .setTitle(index >= 0 ? "Edit implant" : "Add implant")
                .setView(form)
                .setPositiveButton("Save", (d, w) -> {
                    String val = input.getText().toString().trim();
                    if (val.isEmpty()) return;
                    List<String> list = loadStringList("custom_implants_json");
                    if (index >= 0) list.set(index, val);
                    else {
                        list.add(val);
                        prefs.edit().putBoolean("implant_" + val, true).apply();
                    }
                    saveStringList("custom_implants_json", list);
                    renderCustomImplants(container);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showHistoryPage() {
        trackPage(PAGE_HISTORY);
        setBottomNavigationVisible(true);
        clearPage();
        pageContainer.addView(title("Alarm History"));

        String historyJson = prefs.getString(KEY_HISTORY, "[]");
        try {
            JSONArray array = new JSONArray(historyJson);
            if (array.length() == 0) {
                pageContainer.addView(note("No alarms recorded yet. Your safety history will appear here."));
                return;
            }

            for (int i = 0; i < array.length(); i++) {
                JSONObject event = array.getJSONObject(i);
                String type = event.optString("type", "Unknown");
                long ts = event.optLong("timestamp", 0);
                
                String dateStr = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date(ts));
                String timeStr = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date(ts));

                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setPadding(dp(16), dp(12), dp(16), dp(12));
                card.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 14));
                LinearLayout.LayoutParams lp = matchWrap();
                lp.setMargins(0, dp(4), 0, dp(4));
                card.setLayoutParams(lp);
                card.setOnClickListener(v -> showAlarmDetailsDialog(event));

                // Icon based on type
                TextView icon = new TextView(this);
                icon.setText(type.equalsIgnoreCase("Fall") ? "⚠" : "🚨");
                icon.setTextSize(24);
                icon.setPadding(0, 0, dp(16), 0);
                card.addView(icon);

                LinearLayout info = new LinearLayout(this);
                info.setOrientation(LinearLayout.VERTICAL);
                
                TextView title = new TextView(this);
                title.setText(type.toUpperCase(Locale.ROOT) + " Alarm");
                title.setTextSize(16);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                title.setTextColor(COLOR_DANGER);
                info.addView(title);

                TextView subtitle = new TextView(this);
                subtitle.setText(dateStr + " • " + timeStr);
                subtitle.setTextSize(14);
                subtitle.setTextColor(COLOR_MUTED);
                info.addView(subtitle);

                TextView summary = new TextView(this);
                summary.setText(buildCallSummary(event));
                summary.setTextSize(14);
                summary.setTextColor(COLOR_MUTED);
                summary.setPadding(0, dp(4), 0, 0);
                info.addView(summary);

                card.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                
                pageContainer.addView(card);
            }

            Button clearBtn = button("Clear History", v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Clear history?")
                        .setMessage("This will permanently delete all recorded alarms.")
                        .setPositiveButton("Clear", (d, w) -> {
                            prefs.edit().remove(KEY_HISTORY).apply();
                            showHistoryPage();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
            LinearLayout.LayoutParams btnLp = matchWrap();
            btnLp.setMargins(0, dp(24), 0, 0);
            pageContainer.addView(clearBtn, btnLp);

        } catch (JSONException e) {
            pageContainer.addView(note("Error loading history."));
        }
    }

    private void showAlarmDetailsDialog(JSONObject event) {
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(10), dp(18), dp(18));

        try {
            String type = event.optString("type", "Alarm");
            long ts = event.optLong("timestamp", 0);
            String time = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(new Date(ts));

            content.addView(label("Time"));
            content.addView(displayValue(time));

            content.addView(label("Location Status"));
            String locStatus = event.optString("location_status", "N/A");
            if (event.has("location_lat")) {
                locStatus += " (" + event.optDouble("location_lat") + ", " + event.optDouble("location_lng") + ")";
            }
            content.addView(displayValue(locStatus));

            content.addView(label("SMS Status"));
            content.addView(displayValue(event.optString("sms_status", "N/A")));

            content.addView(label("Summary"));
            content.addView(displayValue(buildCallSummary(event)));

            content.addView(label("Call Log"));
            JSONArray calls = event.optJSONArray("calls");
            if (calls == null || calls.length() == 0) {
                content.addView(displayValue("No calls attempted."));
            } else {
                for (int i = 0; i < calls.length(); i++) {
                    JSONObject call = calls.getJSONObject(i);
                    String callInfo = (i + 1) + ". " + call.optString("name") + ": " + call.optString("status");
                    content.addView(displayValue(callInfo));
                }
            }

            content.addView(label("Final Status"));
            content.addView(displayValue(event.optString("final_status", "Unknown")));

        } catch (JSONException e) {
            content.addView(displayValue("Error loading details."));
        }

        new AlertDialog.Builder(this)
                .setTitle("Alarm Details")
                .setView(content)
                .setPositiveButton("Close", null)
                .show();
    }

    private TextView displayValue(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(16);
        tv.setTextColor(COLOR_TEXT);
        tv.setPadding(dp(4), 0, 0, dp(8));
        return tv;
    }

    private TextView braceletStatusBadge;
    private TextView braceletDeviceStatusText;
    private CircularProgressIndicator batteryCircle;
    private TextView batteryPercentText;
    private TextView batteryQualityText;
    private TextView batteryDaysText;

    private void showBraceletPage() {
        trackPage(PAGE_BRACELET);
        setBottomNavigationVisible(true);
        clearPage();
        
        // Header Row with Settings Icon
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(16));
        
        TextView title = new TextView(this);
        title.setText("Bracelet");
        title.setTextSize(26);
        title.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        title.setTextColor(COLOR_TEXT);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        
        pageContainer.addView(header);
        
        addBraceletSetupCard();
    }

    private void addBraceletSetupCard() {
        String address = prefs.getString(KEY_BRACELET_ADDRESS, "");
        String name = prefs.getString(KEY_BRACELET_NAME, "SDME Bracelet");

        if (address.isEmpty()) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(20), dp(20), dp(20), dp(20));
            card.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 20));
            
            braceletText = new TextView(this);
            braceletText.setText("No device linked");
            braceletText.setTextSize(18);
            braceletText.setTypeface(Typeface.DEFAULT_BOLD);
            braceletText.setTextColor(COLOR_MUTED);
            card.addView(braceletText);

            TextView hint = new TextView(this);
            hint.setText("Link your SDME bracelet to enable automatic emergency alerts.");
            hint.setTextSize(14);
            hint.setTextColor(COLOR_MUTED);
            hint.setPadding(0, dp(8), 0, dp(16));
            card.addView(hint);

            card.addView(button("Link device", v -> startBleScan()));
            pageContainer.addView(card);
        } else {
            // 1. Device Info Card (Top)
            LinearLayout deviceCard = new LinearLayout(this);
            deviceCard.setOrientation(LinearLayout.HORIZONTAL);
            deviceCard.setPadding(dp(20), dp(24), dp(20), dp(24));
            deviceCard.setBackground(rounded(0xFFF8F9FF, Color.TRANSPARENT, 24));
            deviceCard.setGravity(Gravity.CENTER_VERTICAL);
            
            // Bracelet Image
            ImageView deviceImg = new ImageView(this);
            int resId = getResources().getIdentifier("bracelet_image2", "drawable", getPackageName());
            if (resId != 0) {
                deviceImg.setImageResource(resId);
            }
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(dp(100), dp(100));
            deviceCard.addView(deviceImg, imgLp);
            
            LinearLayout deviceDetails = new LinearLayout(this);
            deviceDetails.setOrientation(LinearLayout.VERTICAL);
            deviceDetails.setPadding(dp(20), 0, 0, 0);
            
            LinearLayout.LayoutParams detailsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            deviceCard.addView(deviceDetails, detailsLp);

            TextView deviceNameText = new TextView(this);
            deviceNameText.setText("SOS-Bracelet");
            deviceNameText.setTextSize(24);
            deviceNameText.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
            deviceNameText.setTextColor(0xFF1E293B);
            
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            deviceDetails.addView(deviceNameText, nameLp);
            
            braceletDeviceStatusText = new TextView(this);
            braceletDeviceStatusText.setText("Checking status...");
            braceletDeviceStatusText.setTextSize(15);
            braceletDeviceStatusText.setTextColor(COLOR_MUTED);
            deviceDetails.addView(braceletDeviceStatusText);
            
            // Online/Offline/Connecting Badge
            braceletStatusBadge = new TextView(this);
            braceletStatusBadge.setText("● Offline");
            braceletStatusBadge.setTextSize(13);
            braceletStatusBadge.setTypeface(Typeface.DEFAULT_BOLD);
            braceletStatusBadge.setTextColor(COLOR_DANGER);
            braceletStatusBadge.setBackground(rounded(0xFFFFEBEB, Color.TRANSPARENT, 12));
            braceletStatusBadge.setPadding(dp(10), dp(4), dp(10), dp(4));
            LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            badgeLp.setMargins(0, dp(12), 0, 0);
            deviceDetails.addView(braceletStatusBadge, badgeLp);
            
            deviceCard.addView(deviceDetails);
            pageContainer.addView(deviceCard);
            
            // Spacer
            View s1 = new View(this);
            pageContainer.addView(s1, new LinearLayout.LayoutParams(1, dp(16)));

            // 2. Battery Status Card
            LinearLayout batCard = new LinearLayout(this);
            batCard.setOrientation(LinearLayout.VERTICAL);
            batCard.setPadding(dp(20), dp(20), dp(20), dp(20));
            batCard.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 24));
            
            LinearLayout batTitleRow = new LinearLayout(this);
            batTitleRow.setOrientation(LinearLayout.HORIZONTAL);
            batTitleRow.setGravity(Gravity.CENTER_VERTICAL);
            
            FrameLayout batIconCircle = new FrameLayout(this);
            batIconCircle.setBackground(rounded(0xFFF3F0FF, Color.TRANSPARENT, 24));
            TextView bIcon = new TextView(this);
            bIcon.setCompoundDrawablesWithIntrinsicBounds(R.drawable.battery_icon, 0, 0, 0);
            bIcon.setCompoundDrawableTintList(ColorStateList.valueOf(0xFF6366F1));
            FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(dp(20), dp(20));
            bLp.gravity = Gravity.CENTER;
            batIconCircle.addView(bIcon, bLp);
            batTitleRow.addView(batIconCircle, new LinearLayout.LayoutParams(dp(40), dp(40)));

            TextView batTitle = new TextView(this);
            batTitle.setText("Battery Status");
            batTitle.setTextSize(17);
            batTitle.setTypeface(Typeface.DEFAULT_BOLD);
            batTitle.setTextColor(0xFF1E293B);
            batTitle.setPadding(dp(12), 0, 0, 0);
            batTitleRow.addView(batTitle);
            batCard.addView(batTitleRow);

            LinearLayout mainBatRow = new LinearLayout(this);
            mainBatRow.setOrientation(LinearLayout.HORIZONTAL);
            mainBatRow.setGravity(Gravity.CENTER_VERTICAL);
            mainBatRow.setPadding(0, dp(16), 0, 0);

            // Container size adjusted to ensure circular indicator is not clipped
            // The indicatorSize is dp(100), we give the container slightly more space (dp(110))
            // and ensure gravity is centered.
            FrameLayout batContainer = new FrameLayout(this);
            batteryCircle = new CircularProgressIndicator(this);
            batteryCircle.setTrackThickness(dp(8));
            batteryCircle.setIndicatorSize(dp(100));
            batteryCircle.setTrackColor(0xFFF3F4F6);
            batteryCircle.setTrackCornerRadius(dp(4));

            batteryPercentText = new TextView(this);
            batteryPercentText.setTextSize(24);
            batteryPercentText.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
            batteryPercentText.setTextColor(0xFF1E293B);
            batteryPercentText.setGravity(Gravity.CENTER);

            batContainer.addView(batteryCircle);
            batContainer.addView(batteryPercentText, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            
            LinearLayout.LayoutParams containerLp = new LinearLayout.LayoutParams(dp(110), dp(110));
            mainBatRow.addView(batContainer, containerLp);

            LinearLayout batTextWrap = new LinearLayout(this);
            batTextWrap.setOrientation(LinearLayout.VERTICAL);
            batTextWrap.setPadding(dp(20), 0, 0, 0);

            batteryQualityText = new TextView(this);
            batteryQualityText.setTextSize(18);
            batteryQualityText.setTypeface(Typeface.DEFAULT_BOLD);
            batTextWrap.addView(batteryQualityText);

            TextView estRemTitle = new TextView(this);
            estRemTitle.setText("Estimated remaining");
            estRemTitle.setTextSize(14);
            estRemTitle.setTextColor(COLOR_MUTED);
            estRemTitle.setPadding(0, dp(6), 0, dp(2));
            batTextWrap.addView(estRemTitle);

            batteryDaysText = new TextView(this);
            batteryDaysText.setTextSize(22);
            batteryDaysText.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
            batteryDaysText.setTextColor(0xFF1E293B);
            batTextWrap.addView(batteryDaysText);

            mainBatRow.addView(batTextWrap);
            batCard.addView(mainBatRow);
            pageContainer.addView(batCard);
            
            updateBatteryUi();
            refreshBraceletText();

            // 3. Change Device Button (Modern List Item Style)
            LinearLayout changeBtn = new LinearLayout(this);
            changeBtn.setOrientation(LinearLayout.HORIZONTAL);
            changeBtn.setPadding(dp(20), dp(16), dp(20), dp(16));
            changeBtn.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 20));
            changeBtn.setGravity(Gravity.CENTER_VERTICAL);
            changeBtn.setClickable(true);
            changeBtn.setFocusable(true);
            
            LinearLayout.LayoutParams changeLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            changeLp.setMargins(0, dp(16), 0, dp(16));
            changeBtn.setLayoutParams(changeLp);
            
            TextView changeIcon = new TextView(this);
            changeIcon.setCompoundDrawablesWithIntrinsicBounds(R.drawable.rotate_ccw, 0, 0, 0);
            changeIcon.setCompoundDrawableTintList(ColorStateList.valueOf(0xFF6366F1));
            changeBtn.addView(changeIcon, new LinearLayout.LayoutParams(dp(24), dp(24)));
            
            TextView changeText = new TextView(this);
            changeText.setText("Change Device");
            changeText.setTextSize(16);
            changeText.setTypeface(Typeface.DEFAULT_BOLD);
            changeText.setTextColor(0xFF6366F1);
            changeText.setPadding(dp(16), 0, 0, 0);
            changeBtn.addView(changeText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            
            TextView chevron = new TextView(this);
            chevron.setCompoundDrawablesWithIntrinsicBounds(R.drawable.chevron_right, 0, 0, 0);
            chevron.setCompoundDrawableTintList(ColorStateList.valueOf(0xFF6366F1));
            changeBtn.addView(chevron, new LinearLayout.LayoutParams(dp(24), dp(24)));
            
            changeBtn.setOnClickListener(v -> startBleScan());
            pageContainer.addView(changeBtn);
            
            refreshBraceletText();
        }
    }

    private void showAlarmTestingPage() {
        trackPage(PAGE_ALARM_TESTING);
        setBottomNavigationVisible(true);
        clearPage();
        pageContainer.addView(title("Alarm Testing"));
        addEmergencyReadinessCard();
        pageContainer.addView(row(
                button("SOS", v -> simulateRealisticAlarm("SOS")),
                button("Fall", v -> simulateRealisticAlarm("FALL"))
        ));
        pageContainer.addView(button("Show SMS preview", v -> showSmsPreview()));
    }

    private void simulateRealisticAlarm(String type) {
        // 1. Show the red cancellation page (Countdown)
        simulateBraceletMessage("STATE:COUNTDOWN_" + type.toUpperCase());
        
        // 2. Start a 10s timer. If not cancelled, trigger the sharp alarm
        retryHandler.postDelayed(() -> {
            // Only trigger if the countdown overlay is still visible
            // We check if the emergency UI is not already active and if the overlay is visible
            if (!isEmergencyActive && overlayContainer != null && overlayContainer.getVisibility() == View.VISIBLE) {
                simulateBraceletMessage("ALARM:" + type.toUpperCase());
            }
        }, 10000);
    }

    private void addEmergencyReadinessCard() {
        if (isEmergencyReadinessComplete()) {
            return;
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 14));

        TextView heading = new TextView(this);
        heading.setText("Emergency readiness");
        heading.setTextSize(18);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setTextColor(COLOR_TEXT);
        heading.setPadding(0, 0, 0, dp(8));
        card.addView(heading);

        addReadinessRow(card, "SMS", hasPermission(Manifest.permission.SEND_SMS), "Can send emergency messages");
        addReadinessRow(card, "Calls", hasPermission(Manifest.permission.CALL_PHONE), "Can start the call chain");
        addReadinessRow(card, "Location", hasLocationPermission(), "Can include your position");
        addReadinessRow(card, "Call state", hasPermission(Manifest.permission.READ_PHONE_STATE), "Can detect short calls");
        addReadinessRow(card, "Bluetooth", hasBluetoothPermissions(), "Can link and listen to bracelet alarms");
        addReadinessRow(card, "Notifications", hasNotificationPermission(), "Bracelet service can stay visible");
        addReadinessRow(card, "Bracelet", hasSavedBracelet(), "Can monitor your linked bracelet");
        addReadinessRow(card, "Full-screen alarm", hasFullScreenAlarmAccess(), "Can show urgent bracelet alarms");

        TextView batteryNote = new TextView(this);
        batteryNote.setText("Some phones may pause background monitoring unless battery optimization allows SDME.");
        batteryNote.setTextSize(13);
        batteryNote.setTextColor(COLOR_MUTED);
        batteryNote.setPadding(0, dp(8), 0, 0);
        card.addView(batteryNote);

        if (hasMissingReadinessPermissions()) {
            Button fixBtn = button("Fix permissions", v -> requestMissingReadinessPermissions());
            LinearLayout.LayoutParams fixParams = matchWrap();
            fixParams.setMargins(0, dp(12), 0, 0);
            card.addView(fixBtn, fixParams);
        }

        LinearLayout.LayoutParams cardParams = matchWrap();
        cardParams.setMargins(0, 0, 0, dp(16));
        pageContainer.addView(card, cardParams);
    }

    private void addReadinessRow(LinearLayout parent, String labelText, boolean ready, String detailText) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        TextView status = new TextView(this);
        status.setText(ready ? "Ready" : "Needs setup");
        status.setTextSize(13);
        status.setTypeface(Typeface.DEFAULT_BOLD);
        status.setTextColor(ready ? COLOR_SUCCESS : COLOR_WARNING);
        status.setGravity(Gravity.CENTER);
        status.setBackground(rounded(ready ? 0xFFE6F4EA : 0xFFFFF4E5, ready ? COLOR_SUCCESS : COLOR_WARNING, 10));
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(dp(96), dp(34));
        statusParams.setMargins(0, 0, dp(12), 0);
        row.addView(status, statusParams);

        LinearLayout textWrap = new LinearLayout(this);
        textWrap.setOrientation(LinearLayout.VERTICAL);

        TextView label = new TextView(this);
        label.setText(labelText);
        label.setTextSize(15);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(COLOR_TEXT);
        textWrap.addView(label);

        TextView detail = new TextView(this);
        detail.setText(detailText);
        detail.setTextSize(13);
        detail.setTextColor(COLOR_MUTED);
        textWrap.addView(detail);

        row.addView(textWrap, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(row, matchWrap());
    }

    private boolean isEmergencyReadinessComplete() {
        return hasPermission(Manifest.permission.SEND_SMS)
                && hasPermission(Manifest.permission.CALL_PHONE)
                && hasLocationPermission()
                && hasPermission(Manifest.permission.READ_PHONE_STATE)
                && hasBluetoothPermissions()
                && hasNotificationPermission()
                && hasSavedBracelet()
                && hasFullScreenAlarmAccess();
    }

    private void showSettingsPage() {
        trackPage(PAGE_SETTINGS);
        setBottomNavigationVisible(true);
        clearPage();
        pageContainer.addView(title("Settings"));
        pageContainer.addView(settingsItem(
                "Medical Profile",
                "Patient information, allergies, conditions, medication, implants, and notes.",
                R.drawable.file_text,
                v -> showPatientMedicalPage()
        ));
        pageContainer.addView(settingsItem(
                "Emergency Contacts",
                "People who receive SMS messages and calls during an alarm.",
                R.drawable.users,
                v -> showContactsPage()
        ));
        pageContainer.addView(settingsItem(
                "Bracelet Setup",
                "Link, change, or check the saved bracelet connection.",
                R.drawable.bluetooth,
                v -> showBraceletPage()
        ));
        pageContainer.addView(settingsItem(
                "Alarm Testing",
                "Run SOS and fall simulations or preview the emergency SMS.",
                R.drawable.wrench,
                v -> showAlarmTestingPage()
        ));
        pageContainer.addView(settingsItem(
                "Reset",
                "Review what will be cleared before resetting app data.",
                R.drawable.rotate_ccw,
                v -> showResetPage()
        ));
    }

    private void showResetPage() {
        trackPage(PAGE_RESET);
        setBottomNavigationVisible(true);
        clearPage();
        pageContainer.addView(title("Reset"));

        pageContainer.addView(note(
                "Reset will permanently remove:\n\n"
                        + "- Medical profile\n"
                        + "- Emergency contacts\n"
                        + "- Bracelet setup\n"
                        + "- Alarm History\n"
                        + "- Saved app preferences\n\n"
                        + "You cannot undo this action."
        ));

        Button resetBtn = button("Reset app data", v -> confirmResetAllData());
        LinearLayout.LayoutParams resetLp = matchWrap();
        resetLp.setMargins(0, dp(24), 0, 0);
        pageContainer.addView(resetBtn, resetLp);

        pageContainer.addView(button("Back to Settings", v -> showSettingsPage()));
    }

    private View settingsItem(String title, String description, int iconRes, View.OnClickListener onClick) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(4), dp(16), dp(4), dp(16));
        item.setOnClickListener(onClick);

        TextView icon = new TextView(this);
        icon.setCompoundDrawablesWithIntrinsicBounds(iconRes, 0, 0, 0);
        icon.setCompoundDrawableTintList(ColorStateList.valueOf(COLOR_PRIMARY));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        iconLp.setMargins(0, 0, dp(12), 0);
        item.addView(icon, iconLp);

        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(17);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(COLOR_TEXT);
        copy.addView(titleView);

        TextView descriptionView = new TextView(this);
        descriptionView.setText(description);
        descriptionView.setTextSize(14);
        descriptionView.setTextColor(COLOR_MUTED);
        descriptionView.setPadding(0, dp(3), 0, 0);
        copy.addView(descriptionView);

        item.addView(copy, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chevron = new TextView(this);
        chevron.setCompoundDrawablesWithIntrinsicBounds(R.drawable.chevron_right, 0, 0, 0);
        chevron.setCompoundDrawableTintList(ColorStateList.valueOf(COLOR_MUTED));
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(dp(24), dp(24));
        chevronLp.setMargins(dp(8), 0, 0, 0);
        item.addView(chevron, chevronLp);

        return item;
    }

    private TextView title(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(30);
        view.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        view.setTextColor(COLOR_TEXT);
        view.setPadding(0, 0, 0, dp(12));
        return view;
    }

    private TextView largeSection(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(20);
        view.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        view.setTextColor(COLOR_TEXT);
        view.setPadding(0, dp(32), 0, dp(8));
        return view;
    }

    private TextView section(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(18);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(COLOR_TEXT);
        view.setPadding(0, dp(20), 0, dp(8));
        return view;
    }

    private TextView note(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(15);
        view.setTextColor(COLOR_MUTED);
        view.setPadding(dp(12), dp(10), dp(12), dp(10));
        view.setBackground(rounded(COLOR_SURFACE, COLOR_BORDER, 14));
        view.setLayoutParams(matchWrap());
        return view;
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(14);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(COLOR_MUTED);
        view.setPadding(dp(2), dp(12), dp(2), dp(4));
        return view;
    }

    private EditText input(String hint) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setTextSize(16);
        editText.setTextColor(COLOR_TEXT);
        editText.setHintTextColor(0xFF98A2B3);
        editText.setPadding(dp(14), dp(12), dp(14), dp(12));
        editText.setSingleLine(false);
        editText.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 12));
        editText.setLayoutParams(matchWrap());
        return editText;
    }

    private Spinner spinner(String[] options, String selected) {
        List<String> list = new ArrayList<>();
        int initialSelectedIndex = -1;
        for (int i = 0; i < options.length; i++) {
            list.add(options[i]);
            if (options[i].equals(selected)) initialSelectedIndex = i;
        }

        final int finalSelectedIndex = initialSelectedIndex;
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, list) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                styleSpinnerText(tv);
                return tv;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                styleSpinnerText(tv);
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        Spinner spinner = new Spinner(this);
        spinner.setAdapter(adapter);
        spinner.setPadding(dp(10), dp(8), dp(10), dp(8));
        spinner.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 12));
        spinner.setLayoutParams(matchWrap());

        if (finalSelectedIndex >= 0) {
            spinner.setSelection(finalSelectedIndex);
        } else {
            adapter.insert("Select...", 0);
            spinner.setSelection(0);
        }
        return spinner;
    }

    private void styleSpinnerText(TextView textView) {
        String text = textView.getText().toString();
        if (text.equals("Select...")) {
            textView.setTextColor(0xFF98A2B3);
        } else {
            textView.setTextColor(COLOR_TEXT);
        }
        textView.setTextSize(16);
        textView.setPadding(dp(4), dp(2), dp(4), dp(2));
    }

    private void bindTextAutoSave(EditText editText, String key) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                prefs.edit().putString(key, s.toString().trim()).apply();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void bindSpinnerAutoSave(Spinner spinner, String key) {
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                prefs.edit().putString(key, parent.getItemAtPosition(position).toString()).apply();
                if (spinner == implantsPresentSpinner) {
                    updateImplantDetailsVisibility();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private Button button(String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(text);
        button.setTextSize(14);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setTextColor(Color.WHITE);
        button.setMinHeight(dp(48));
        button.setPadding(dp(16), dp(8), dp(16), dp(8));
        
        int color = isDangerButton(text) ? COLOR_DANGER : COLOR_PRIMARY;
        if (text.contains("Reset")) color = COLOR_WARNING;
        if (text.contains("false alarm")) color = COLOR_WARNING;

        if (isSecondaryButton(text) && !text.contains("Reset")) {
            button.setTextColor(COLOR_TEXT);
            button.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 12));
        } else {
            button.setBackground(rounded(color, color, 12));
        }
        
        // SOS/FALL specific styling: Red box with triangle_alert (handled in getIconResForButton)
        if (text.equals("SOS") || text.equals("Fall") || text.equals("FALL")) {
            button.setBackground(rounded(COLOR_DANGER, COLOR_DANGER, 12));
            button.setTextColor(Color.WHITE);
        }

        // Add icon to the left if applicable
        int iconRes = getIconResForButton(text);
        if (iconRes != 0) {
            button.setCompoundDrawablesWithIntrinsicBounds(iconRes, 0, 0, 0);
            button.setCompoundDrawablePadding(dp(8));
            // Tint icon to match text color
            button.setCompoundDrawableTintList(ColorStateList.valueOf(button.getTextColors().getDefaultColor()));
        }

        button.setOnClickListener(listener);
        button.setLayoutParams(matchWrap());
        return button;
    }

    private int getIconResForButton(String text) {
        if (text.startsWith("Add ")) return R.drawable.plus;
        if (text.equals("Done") || text.equals("Done reordering") || text.equals("Help was reached")) return R.drawable.check;
        if (text.equals("Edit")) return R.drawable.pencil;
        if (text.contains("Reset") || text.equals("Try calling again")) return R.drawable.rotate_ccw;
        if (text.equals("SOS") || text.equals("Fall") || text.equals("FALL") || text.equals("Mark as false alarm")) return R.drawable.triangle_alert;
        if (text.contains("Scan BLE")) return R.drawable.bluetooth;
        if (text.equals("Reorder")) return R.drawable.arrow_down_up;
        return 0;
    }

    private Button smallButton(String text, View.OnClickListener listener) {
        Button btn = new Button(this);
        btn.setAllCaps(false);
        
        int iconRes = getIconRes(text);
        if (iconRes != 0) {
            btn.setText(""); // No text, only icon
            btn.setBackgroundResource(iconRes);
        } else {
            btn.setText(text);
        }

        int iconSize = 32;
        if (text.contains("Delete")) iconSize = 24; // 25% smaller than 32

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(iconSize), dp(iconSize));
        params.setMargins(dp(6), 0, dp(6), 0);
        btn.setLayoutParams(params);
        btn.setPadding(dp(4), dp(4), dp(4), dp(4));
        btn.setMinHeight(0);
        btn.setMinWidth(0);
        
        if (isDangerButton(text)) {
            btn.getBackground().setTint(COLOR_DANGER);
        } else {
            btn.getBackground().setTint(COLOR_MUTED);
        }

        btn.setOnClickListener(listener);
        return btn;
    }

    private int getIconRes(String text) {
        if (text.contains("Edit")) return R.drawable.pencil;
        if (text.contains("Delete")) return R.drawable.trash;
        if (text.contains("Move up")) return R.drawable.chevron_up;
        if (text.contains("Move down")) return R.drawable.chevron_down;
        return 0;
    }

    private CheckBox checkBox(String text, String key) {
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(text);
        checkBox.setTextSize(16);
        checkBox.setTextColor(COLOR_TEXT);
        checkBox.setPadding(dp(10), dp(8), dp(10), dp(8));
        checkBox.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 12));
        checkBox.setChecked(prefs.getBoolean(key, false));
        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> prefs.edit().putBoolean(key, isChecked).apply());
        checkBox.setLayoutParams(matchWrap());
        return checkBox;
    }

    private LinearLayout row(View left, View right) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.addView(left, weightWrap());
        row.addView(right, weightWrap());
        return row;
    }

    private GradientDrawable rounded(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setCornerRadius(dp(radiusDp));
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private boolean isDangerButton(String text) {
        return text.contains("SOS")
                || text.contains("fall")
                || text.contains("FALL")
                || text.contains("Delete")
                || text.equals("Stop emergency");
    }

    private boolean isSecondaryButton(String text) {
        return text.equals("Patient")
                || text.equals("Contacts")
                || text.equals("Debug")
                || text.contains("Edit")
                || text.contains("Move up")
                || text.contains("Move down")
                || text.contains("preview")
                || text.contains("Connect")
                || text.contains("BLE")
                || text.startsWith("Back")
                || text.equals("Help was reached")
                || text.equals("Mark as false alarm")
                || text.toLowerCase(Locale.ROOT).contains("reorder");
    }

    private LinearLayout.LayoutParams matchWrap() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(4), 0, dp(4));
        return params;
    }

    private LinearLayout.LayoutParams weightWrap() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(dp(3), dp(4), dp(3), dp(4));
        return params;
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        String saved = prefs.getString(KEY_DOB, "");
        if (!saved.isEmpty()) {
            try {
                Date date = new SimpleDateFormat("dd.MM.yyyy", Locale.GERMANY).parse(saved);
                if (date != null) {
                    calendar.setTime(date);
                }
            } catch (Exception ignored) {
            }
        }
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String value = String.format(Locale.GERMANY, "%02d.%02d.%04d", dayOfMonth, month + 1, year);
                    dateOfBirthInput.setText(value);
                    prefs.edit().putString(KEY_DOB, value).apply();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void savePatientInfo() {
        boolean changed = false;
        SharedPreferences.Editor editor = prefs.edit();
        if (personNameInput != null) {
            editor.putString(KEY_PERSON, personNameInput.getText().toString().trim());
            changed = true;
        }
        if (dateOfBirthInput != null) {
            editor.putString(KEY_DOB, dateOfBirthInput.getText().toString().trim());
            changed = true;
        }
        if (genderSpinner != null) {
            editor.putString(KEY_GENDER, genderSpinner.getSelectedItem().toString());
            changed = true;
        }
        editor.apply();
        if (changed) {
        }
    }

    private void savePatientMedicalInfo() {
        savePatientInfo();
        saveMedicalInfo();
        saveAdditionalNotes();
    }

    private void saveMedicalInfo() {
        boolean changed = false;
        SharedPreferences.Editor editor = prefs.edit();
        if (implantsPresentSpinner != null) {
            editor.putString(KEY_IMPLANTS_PRESENT, implantsPresentSpinner.getSelectedItem().toString());
            changed = true;
        }
        if (customImplantInput != null) {
            editor.putString(KEY_CUSTOM_IMPLANT, customImplantInput.getText().toString().trim());
            changed = true;
        }
        editor.apply();
        if (changed) {
        }
    }

    private void updateImplantDetailsVisibility() {
        if (implantDetailsContainer == null || implantsPresentSpinner == null) {
            return;
        }
        Object selected = implantsPresentSpinner.getSelectedItem();
        boolean hasImplants = selected != null && "Yes".equals(selected.toString());
        implantDetailsContainer.setVisibility(hasImplants ? View.VISIBLE : View.GONE);
    }

    private void saveAdditionalNotes() {
        if (additionalNotesInput != null) {
            prefs.edit().putString(KEY_NOTES, additionalNotesInput.getText().toString().trim()).apply();
        }
    }

    private String[] conditionOptions() {
        return new String[]{
                "Diabetes",
                "Heart disease",
                "High blood pressure",
                "Epilepsy",
                "Asthma",
                "Dementia"
        };
    }

    private String[] genderOptions() {
        return new String[]{
                "Prefer not to say",
                "Female",
                "Male",
                "Non-binary"
        };
    }

    private String[] implantOptions() {
        return new String[]{
                "Pacemaker",
                "Defibrillator",
                "Joint replacement",
                "Stent",
                "Cochlear implant"
        };
    }

    private void renderContacts() {
        if (contactList == null) {
            return;
        }
        contactList.removeAllViews();
        if (contacts.isEmpty()) {
            contactList.addView(note("No contacts saved yet. Start here by adding your first contact to stay protected."));
            return;
        }
        for (int i = 0; i < contacts.size(); i++) {
            EmergencyContact contact = contacts.get(i);
            final int index = i;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams cardParams = matchWrap();
            cardParams.setMargins(0, dp(6), 0, dp(6));
            card.setLayoutParams(cardParams);
            card.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 14));

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView name = new TextView(this);
            name.setText((i + 1) + ". " + contact.name);
            name.setTextSize(16);
            name.setTextColor(COLOR_TEXT);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            info.addView(name);

            if (!contact.relation.isEmpty()) {
                TextView rel = new TextView(this);
                rel.setText(contact.relation);
                rel.setTextSize(14);
                rel.setTextColor(COLOR_MUTED);
                info.addView(rel);
            }

            TextView phone = new TextView(this);
            phone.setText(contact.phone);
            phone.setTextSize(14);
            phone.setTextColor(COLOR_MUTED);
            info.addView(phone);

            card.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (isReorderMode) {
                if (i > 0) card.addView(smallButton("Move up", v -> moveContact(index, -1)));
                if (i < contacts.size() - 1) card.addView(smallButton("Move down", v -> moveContact(index, 1)));
            } else {
                card.addView(smallButton("Edit", v -> showContactDialog(contact, index)));
                card.addView(smallButton("Delete", v -> deleteContact(index)));
            }
            contactList.addView(card);
        }
    }

    private void renderAllergies() {
        if (allergyList == null) {
            return;
        }
        allergyList.removeAllViews();
        List<Allergy> allergies = loadAllergies();
        if (allergies.isEmpty()) {
            allergyList.addView(note("No allergies entered. Listing your allergies can save your life in an emergency."));
            return;
        }
        for (int i = 0; i < allergies.size(); i++) {
            final int index = i;
            Allergy allergy = allergies.get(i);
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(12), dp(10), dp(12), dp(10));
            item.setLayoutParams(matchWrap());
            item.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 14));

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView name = new TextView(this);
            name.setText(allergy.name);
            name.setTextSize(16);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setTextColor(COLOR_TEXT);
            info.addView(name);

            if (!allergy.severity.equals("Unknown") || !allergy.reaction.isEmpty()) {
                TextView details = new TextView(this);
                String sev = allergy.severity.equals("Unknown") ? "" : allergy.severity;
                String reac = allergy.reaction.isEmpty() ? "" : (sev.isEmpty() ? "" : " • ") + allergy.reaction;
                details.setText(sev + reac);
                details.setTextSize(14);
                details.setTextColor(COLOR_MUTED);
                info.addView(details);
            }
            item.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            item.addView(smallButton("Edit", v -> showAllergyDialog(allergies.get(index), index)));
            item.addView(smallButton("Delete", v -> {
                final Allergy removed = allergies.remove(index);
                saveAllergies(allergies);
                renderAllergies();
                Snackbar.make(findViewById(R.id.main), "Allergy deleted", Snackbar.LENGTH_LONG)
                        .setAction("Undo", view -> {
                            List<Allergy> curr = loadAllergies();
                            curr.add(index, removed);
                            saveAllergies(curr);
                            renderAllergies();
                        }).show();
            }));
            allergyList.addView(item);
        }
    }

    private void renderCustomConditions() {
        if (customConditionList == null) {
            return;
        }
        customConditionList.removeAllViews();
        List<String> conditions = loadCustomConditions();
        if (conditions.isEmpty()) {
            return;
        }
        for (int i = 0; i < conditions.size(); i++) {
            final int index = i;
            String condition = conditions.get(i);
            String key = "condition_" + condition;

            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(4), dp(4), dp(12), dp(4));
            item.setLayoutParams(matchWrap());
            item.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 12));

            CheckBox cb = new CheckBox(this);
            cb.setText(condition);
            cb.setTextSize(16);
            cb.setTextColor(COLOR_TEXT);
            cb.setChecked(prefs.getBoolean(key, true)); // Default to true if not set
            cb.setOnCheckedChangeListener((buttonView, isChecked) -> prefs.edit().putBoolean(key, isChecked).apply());

            item.addView(cb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            item.addView(smallButton("Edit", v -> showConditionDialog(conditions.get(index), index)));
            item.addView(smallButton("Delete", v -> {
                conditions.remove(index);
                saveStringList(KEY_CUSTOM_CONDITIONS, conditions);
                renderCustomConditions();
            }));
            customConditionList.addView(item);
        }
    }

    private void showConditionDialog(String existing, int index) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18), dp(10), dp(18), dp(4));
        TextView helper = note("Add a diagnosis, relevant condition, or care note that is not covered by the checklist.");
        EditText condition = input("Condition name");
        condition.setSingleLine(true);
        condition.setText(existing == null ? "" : existing);
        form.addView(helper);
        form.addView(label("Condition"));
        form.addView(condition);

        new AlertDialog.Builder(this)
                .setTitle(index >= 0 ? "Edit condition" : "Add condition")
                .setView(form)
                .setPositiveButton("Save", (dialog, which) -> {
                    String value = condition.getText().toString().trim();
                    if (value.isEmpty()) {
                        toast("Please enter a condition.");
                        return;
                    }
                    List<String> conditions = loadCustomConditions();
                    if (index >= 0) {
                        conditions.set(index, value);
                    } else {
                        conditions.add(value);
                        prefs.edit().putBoolean("condition_" + value, true).apply();
                    }
                    saveStringList(KEY_CUSTOM_CONDITIONS, conditions);
                    renderCustomConditions();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAllergyDialog(Allergy existing, int index) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18), dp(10), dp(18), dp(4));
        EditText name = input("e.g. Penicillin, peanuts, latex");
        EditText reaction = input("e.g. rash, swelling, breathing difficulty");
        reaction.setMinLines(2);
        reaction.setGravity(Gravity.TOP);
        Spinner severity = spinner(new String[]{"Mild", "Moderate", "Severe"}, existing == null ? "" : existing.severity);
        EditText notes = input("Optional notes");
        notes.setMinLines(2);
        notes.setGravity(Gravity.TOP);

        if (existing != null) {
            name.setText(existing.name);
            reaction.setText(existing.reaction);
            notes.setText(existing.notes);
        }
        form.addView(label("Allergy"));
        form.addView(name);
        form.addView(label("Reaction"));
        form.addView(reaction);
        form.addView(label("Severity"));
        form.addView(severity);

        View div = new View(this);
        div.setBackgroundColor(COLOR_BORDER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        p.setMargins(0, dp(20), 0, dp(8));
        form.addView(div, p);

        form.addView(label("Other notes"));
        form.addView(notes);

        new AlertDialog.Builder(this)
                .setTitle(index >= 0 ? "Edit allergy" : "Add allergy")
                .setView(form)
                .setPositiveButton("Save", (dialog, which) -> {
                    String allergyName = name.getText().toString().trim();
                    if (allergyName.isEmpty()) {
                        toast("Please enter an allergy name.");
                        return;
                    }
                    List<Allergy> allergies = loadAllergies();
                    Allergy updated = new Allergy(
                            allergyName,
                            reaction.getText().toString().trim(),
                            severity.getSelectedItem().toString(),
                            notes.getText().toString().trim()
                    );
                    if (index >= 0) {
                        allergies.set(index, updated);
                    } else {
                        allergies.add(updated);
                    }
                    saveAllergies(allergies);
                    renderAllergies();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void renderMedications() {
        if (medicationList == null) {
            return;
        }
        medicationList.removeAllViews();
        List<Medication> medications = loadMedications();
        if (medications.isEmpty()) {
            medicationList.addView(note("No medications entered. Keeping track of your medicine is crucial."));
            return;
        }
        for (int i = 0; i < medications.size(); i++) {
            Medication medication = medications.get(i);
            final int index = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.HORIZONTAL);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(12), dp(10), dp(12), dp(10));
            item.setLayoutParams(matchWrap());
            item.setBackground(rounded(COLOR_CARD, COLOR_BORDER, 14));

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);

            TextView name = new TextView(this);
            name.setText(medication.name);
            name.setTextSize(16);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setTextColor(COLOR_TEXT);
            info.addView(name);

            String detailText = medicationDetails(medication);
            if (!detailText.isEmpty()) {
                TextView details = new TextView(this);
                details.setText(detailText);
                details.setTextSize(14);
                details.setTextColor(COLOR_MUTED);
                info.addView(details);
            }

            item.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            item.addView(smallButton("Edit", v -> showMedicationDialog(medication, index)));
            item.addView(smallButton("Delete", v -> {
                final Medication removed = medications.remove(index);
                saveMedications(medications);
                renderMedications();
                Snackbar.make(findViewById(R.id.main), "Medication deleted", Snackbar.LENGTH_LONG)
                        .setAction("Undo", view -> {
                            List<Medication> curr = loadMedications();
                            curr.add(index, removed);
                            saveMedications(curr);
                            renderMedications();
                        }).show();
            }));
            medicationList.addView(item);
        }
    }

    private void showMedicationDialog(Medication existing, int index) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18), dp(12), dp(18), dp(4));
        EditText name = input("Name");
        EditText dose = input("Dose");

        LinearLayout freqRow = new LinearLayout(this);
        freqRow.setOrientation(LinearLayout.HORIZONTAL);
        freqRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText count = input("Count");
        count.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        count.setLayoutParams(countParams);

        TextView labelX = new TextView(this);
        labelX.setText(" x ");
        labelX.setTextColor(COLOR_TEXT);
        labelX.setPadding(dp(4), 0, dp(4), 0);

        String[] rhythms = {"daily", "weekly", "monthly"};
        String existingRhythm = "";
        if (existing != null) {
            name.setText(existing.name);
            dose.setText(existing.dose);
            // Try to parse "X x Y"
            try {
                String[] parts = existing.frequency.split(" x ");
                if (parts.length == 2) {
                    count.setText(parts[0]);
                    existingRhythm = parts[1];
                }
            } catch (Exception ignored) {}
        }

        Spinner rhythm = spinner(rhythms, existingRhythm);
        LinearLayout.LayoutParams rhythmParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f);
        rhythm.setLayoutParams(rhythmParams);

        freqRow.addView(count);
        freqRow.addView(labelX);
        freqRow.addView(rhythm);

        form.addView(label("Medication Name"));
        form.addView(name);
        form.addView(label("Dose"));
        form.addView(dose);
        form.addView(label("Frequency"));
        form.addView(freqRow);

        new AlertDialog.Builder(this)
                .setTitle(index >= 0 ? "Edit medication" : "Add medication")
                .setView(form)
                .setPositiveButton("Save", (dialog, which) -> {
                    String medName = name.getText().toString().trim();
                    if (medName.isEmpty()) {
                        toast("Please enter a medication name.");
                        return;
                    }
                    String cVal = count.getText().toString().trim();
                    Object selectedRhythm = rhythm.getSelectedItem();
                    String rVal = selectedRhythm == null ? "" : selectedRhythm.toString();
                    String frequency = "";
                    if (!cVal.isEmpty() && !rVal.equals("Select...")) {
                        frequency = cVal + " x " + rVal;
                    } else if (!cVal.isEmpty() || !rVal.equals("Select...")) {
                        toast("Add both frequency fields or leave both empty.");
                        return;
                    }

                    List<Medication> medications = loadMedications();
                    Medication updated = new Medication(
                            medName,
                            dose.getText().toString().trim(),
                            frequency
                    );
                    if (index >= 0) {
                        medications.set(index, updated);
                    } else {
                        medications.add(updated);
                    }
                    saveMedications(medications);
                    renderMedications();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String medicationDetails(Medication medication) {
        List<String> details = new ArrayList<>();
        if (medication.dose != null && !medication.dose.trim().isEmpty()) {
            details.add(medication.dose.trim());
        }
        if (medication.frequency != null && !medication.frequency.trim().isEmpty()) {
            details.add(medication.frequency.trim());
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < details.size(); i++) {
            if (i > 0) builder.append(" • ");
            builder.append(details.get(i));
        }
        return builder.toString();
    }

    private void showContactDialog(EmergencyContact existing, int index) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16), dp(8), dp(16), 0);
        
        EditText name = input("Name");
        EditText phone = input("Phone number");
        EditText relation = input("Relation");
        phone.setInputType(InputType.TYPE_CLASS_PHONE);
        
        TextView errorText = new TextView(this);
        errorText.setTextColor(COLOR_DANGER);
        errorText.setTextSize(12);
        errorText.setPadding(dp(4), 0, 0, dp(8));
        errorText.setVisibility(View.GONE);

        if (existing != null) {
            name.setText(existing.name);
            phone.setText(existing.phone);
            relation.setText(existing.relation);
        }
        
        form.addView(label("Name"));
        form.addView(name);
        form.addView(label("Relation"));
        form.addView(relation);
        form.addView(label("Phone number"));
        form.addView(phone);
        form.addView(errorText);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add contact" : "Edit contact")
                .setView(form)
                .setPositiveButton("Save", null) // Set listener later to prevent auto-close
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button saveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            saveBtn.setOnClickListener(v -> {
                String contactName = name.getText().toString().trim();
                String contactPhone = phone.getText().toString().trim();
                String contactRelation = relation.getText().toString().trim();

                if (contactName.isEmpty() || contactPhone.isEmpty()) {
                    errorText.setText("Please enter a name and phone number.");
                    errorText.setVisibility(View.VISIBLE);
                    return;
                }

                if (!isValidPhoneNumber(contactPhone)) {
                    errorText.setText("Invalid phone number format.");
                    errorText.setVisibility(View.VISIBLE);
                    phone.setBackground(rounded(COLOR_CARD, COLOR_DANGER, 12));
                    return;
                }

                // Success
                EmergencyContact updated = new EmergencyContact(contactName, contactPhone, contactRelation);
                if (index >= 0) {
                    contacts.set(index, updated);
                } else {
                    contacts.add(updated);
                }
                saveContacts();
                if (isFirstRunSetupActive) {
                    showFirstRunContactsPage();
                } else {
                    showContactsPage(); // Refresh to show Reorder button immediately
                }
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.isEmpty()) return false;
        PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
        try {
            // We try parsing with a default region (Germany as fallback if no + is present)
            // but libphonenumber handles international + correctly.
            Phonenumber.PhoneNumber numberProto = phoneUtil.parse(phone, "DE");
            return phoneUtil.isValidNumber(numberProto);
        } catch (Exception e) {
            return false;
        }
    }

    private void deleteContact(int index) {
        final EmergencyContact removed = contacts.remove(index);
        saveContacts();
        if (isFirstRunSetupActive) {
            showFirstRunContactsPage();
        } else {
            showContactsPage(); // Refresh immediately
        }

        Snackbar.make(findViewById(R.id.main), "Contact deleted", Snackbar.LENGTH_LONG)
                .setAction("Undo", view -> {
                    contacts.add(index, removed);
                    saveContacts();
                    if (isFirstRunSetupActive) {
                        showFirstRunContactsPage();
                    } else {
                        showContactsPage();
                    }
                }).show();
    }

    private void moveContact(int index, int direction) {
        int target = index + direction;
        if (target < 0 || target >= contacts.size()) {
            return;
        }
        EmergencyContact contact = contacts.remove(index);
        contacts.add(target, contact);
        saveContacts();
        renderContacts();
    }

    private void savePersonName() {
        if (personNameInput != null) {
            prefs.edit().putString(KEY_PERSON, personNameInput.getText().toString().trim()).apply();
        }
    }

    private void confirmAlarm(String alarmType) {
        savePatientInfo();
        saveMedicalInfo();
        saveAdditionalNotes();
        if (contacts.isEmpty()) {
            toast("Please add at least one emergency contact first.");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Confirm alarm")
                .setMessage("Alarm type: " + alarmType + "\n\nAfter confirmation, SMS messages will be sent and the first contact will be called.")
                .setPositiveButton("Trigger alarm", (dialog, which) -> startConfirmedAlarm(alarmType))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void handleBraceletAlarmIntent(Intent intent) {
        if (intent == null) {
            return;
        }

        boolean fromBracelet = intent.getBooleanExtra(BraceletService.EXTRA_FROM_BRACELET, false);
        String alarmType = intent.getStringExtra(BraceletService.EXTRA_ALARM_TYPE);
        String message = intent.getStringExtra(BraceletService.EXTRA_MESSAGE);

        if (alarmType != null && alarmType.contains("Countdown")) {
            showBraceletCountdownUI(alarmType.contains("Fall") ? "Fall" : "Manual SOS");
            return;
        }

        if (alarmType == null && message != null) {
            String normalized = message.toUpperCase(Locale.ROOT);
            if (normalized.contains("COUNTDOWN")) {
                showBraceletCountdownUI(normalized.contains("FALL") ? "Fall" : "Manual SOS");
                return;
            } else if (normalized.contains("FALL")) {
                alarmType = "Fall";
            } else if (normalized.contains("SOS")) {
                alarmType = "SOS";
            }
        }

        if (!fromBracelet && alarmType == null) {
            return;
        }
        if (alarmType == null) {
            alarmType = "SOS";
        }

        intent.removeExtra(BraceletService.EXTRA_FROM_BRACELET);
        intent.removeExtra(BraceletService.EXTRA_ALARM_TYPE);
        intent.removeExtra(BraceletService.EXTRA_MESSAGE);

        startBraceletAlarm(alarmType);
    }

    private void sendBraceletCommand(String command) {
        Intent intent = new Intent(this, BraceletService.class);
        intent.setAction(BraceletService.ACTION_SEND_COMMAND);
        intent.putExtra(BraceletService.EXTRA_COMMAND, command);
        startService(intent);
    }

    private void showBraceletCountdownUI(String type) {
        if (isEmergencyActive) return;
        
        braceletCountdownSeconds = 10;
        prepareWindowForUrgentAlarm();
        setBottomNavigationVisible(false); // Hide navigation bar
        overlayContainer.setVisibility(View.VISIBLE);
        overlayContainer.removeAllViews();
        
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.WHITE); 
        layout.setPadding(dp(32), dp(32), dp(32), dp(32));
        layout.setClickable(true);
        layout.setFocusable(true);
        
        // Vibration
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(new long[]{0, 500, 200}, 0));
            } else {
                vibrator.vibrate(new long[]{0, 500, 200}, 0);
            }
        }
        
        TextView icon = new TextView(this);
        icon.setText(type.equals("Fall") ? "⚠" : "🚨");
        icon.setTextSize(80);
        icon.setPadding(0, 0, 0, dp(12));
        icon.setGravity(Gravity.CENTER);
        layout.addView(icon);
        
        TextView title = new TextView(this);
        title.setText(type.equals("Fall") ? "FALL DETECTED!" : "SOS TRIGGERED!");
        title.setTextSize(32);
        title.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        title.setTextColor(COLOR_DANGER);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView countdownText = new TextView(this);
        countdownText.setText("10");
        countdownText.setTextSize(72);
        countdownText.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        countdownText.setTextColor(COLOR_DANGER);
        countdownText.setGravity(Gravity.CENTER);
        countdownText.setPadding(0, dp(16), 0, dp(16));
        layout.addView(countdownText);
        
        TextView msg = new TextView(this);
        msg.setText("The alarm will be sent to your emergency contacts.");
        msg.setTextSize(18);
        msg.setTextColor(COLOR_MUTED);
        msg.setPadding(0, 0, 0, dp(40));
        msg.setGravity(Gravity.CENTER);
        layout.addView(msg);

        // Countdown Timer Logic
        Runnable countdownRunnable = new Runnable() {
            @Override
            public void run() {
                if (overlayContainer.getVisibility() != View.VISIBLE || isEmergencyActive) return;
                braceletCountdownSeconds--;
                if (braceletCountdownSeconds >= 0) {
                    countdownText.setText(String.valueOf(braceletCountdownSeconds));
                    retryHandler.postDelayed(this, 1000);
                }
            }
        };
        retryHandler.postDelayed(countdownRunnable, 1000);
        
        Button cancelBtn = new Button(this);
        cancelBtn.setText("I AM OKAY (CANCEL)");
        cancelBtn.setTextSize(18);
        cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
        cancelBtn.setAllCaps(true);
        cancelBtn.setPadding(dp(24), dp(16), dp(24), dp(16));
        cancelBtn.setBackground(rounded(COLOR_SUCCESS, COLOR_SUCCESS, 16));
        cancelBtn.setTextColor(Color.WHITE);
        cancelBtn.setOnClickListener(v -> {
            if (vibrator != null) vibrator.cancel();
            retryHandler.removeCallbacks(countdownRunnable);
            sendBraceletCommand("CANCEL");
            clearEmergencyOverlay();
            setBottomNavigationVisible(true);
        });
        
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        layout.addView(cancelBtn, btnLp);
        
        overlayContainer.addView(layout, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 
                ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void startBraceletAlarm(String alarmType) {
        if (isEmergencyActive) {
            return;
        }

        savePatientInfo();
        saveMedicalInfo();
        saveAdditionalNotes();

        if (contacts.isEmpty()) {
            showAlarmTestingPage();
            toast("Bracelet alarm received, but no emergency contact is set up.");
            return;
        }

        if (!hasAllRequiredAlarmPermissions()) {
            showAlarmTestingPage();
            requestMissingAlarmPermissions();
            toast("Bracelet alarm received. Please allow emergency permissions.");
            return;
        }

        prepareWindowForUrgentAlarm();
        startConfirmedAlarm(alarmType);
    }

    private void prepareWindowForUrgentAlarm() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
    }

    private void startConfirmedAlarm(String alarmType) {
        if (!hasAllRequiredAlarmPermissions()) {
            requestMissingAlarmPermissions();
            toast("Please allow the required permissions and start the alarm again.");
            return;
        }

        // Stop vibration when alarm is actually triggered
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            vibrator.cancel();
        }
        
        cancelPendingNextCall();
        isEmergencyActive = true;
        
        // Use existing results if this is a manual retry from popup
        boolean isResumed = currentEmergencyResults != null && alarmType.equals(currentEmergencyResults.optString("type"));
        
        if (!isResumed) {
            currentEmergencyResults = new JSONObject();
            try {
                currentEmergencyResults.put("type", alarmType);
                currentEmergencyResults.put("timestamp", System.currentTimeMillis());
                currentEmergencyResults.put("location_status", "Waiting...");
                currentEmergencyResults.put("sms_status", "Waiting...");
                currentEmergencyResults.put("calls", new JSONArray());
            } catch (JSONException ignored) {}
        }

        showEmergencyDashboard(alarmType);
        
        // 1. LOCATION & SMS
        if (isResumed && "Success".equals(currentEmergencyResults.optString("location_status"))) {
            updateDashboardStep("Location", "Location previously acquired", true);
            updateDashboardStep("SMS", "SMS previously sent", true);
            
            updateDashboardStep("Call_0", "1. " + contacts.get(0).name + ": Starting in 10s...", false);
            retryHandler.postDelayed(() -> {
                if (isEmergencyActive) callContact(0);
            }, 10000);
        } else {
            updateDashboardStep("Location", "Getting location...", false);
            getCurrentLocation(location -> {
                if (!isEmergencyActive) {
                    return;
                }
                try {
                    if (location != null) {
                        currentEmergencyResults.put("location_status", "Success");
                        currentEmergencyResults.put("location_lat", location.getLatitude());
                        currentEmergencyResults.put("location_lng", location.getLongitude());
                        updateDashboardStep("Location", "Location acquired (GPS)", true);
                    } else {
                        currentEmergencyResults.put("location_status", "Failed");
                        updateDashboardStep("Location", "Location Failed (GPS Timeout)", true);
                    }
                } catch (JSONException ignored) {}

                updateDashboardStep("SMS", "Sending emergency SMS...", false);
                String message = buildSms(alarmType, location);
                sendSmsToContacts(message);
                
                try {
                    currentEmergencyResults.put("sms_status", "Sending to " + contacts.size() + " contacts");
                } catch (JSONException ignored) {}

                updateDashboardStep("Call_0", "1. " + contacts.get(0).name + ": Starting in 10s...", false);
                retryHandler.postDelayed(() -> {
                    if (isEmergencyActive) callContact(0);
                }, 10000);
            });
        }

        cancelPendingNextCall();
        retryHandler.removeCallbacks(retryRunnable);
    }

    private void showEmergencyDashboard(String type) {
        if (overlayContainer == null) return;
        setBottomNavigationVisible(false);
        overlayContainer.removeAllViews();
        overlayContainer.setVisibility(View.VISIBLE);
        emergencyDashboard = new LinearLayout(this);
        emergencyDashboard.setOrientation(LinearLayout.VERTICAL);
        emergencyDashboard.setPadding(dp(24), dp(32), dp(24), dp(24));
        emergencyDashboard.setBackgroundColor(COLOR_CARD);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lp.gravity = Gravity.CENTER;
        lp.setMargins(0, 0, 0, 0);
        overlayContainer.addView(emergencyDashboard, lp);

        TextView title = new TextView(this);
        title.setText("Emergency active");
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(COLOR_DANGER);
        title.setPadding(0, 0, 0, dp(4));
        emergencyDashboard.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(type + " alarm");
        subtitle.setTextSize(17);
        subtitle.setTextColor(COLOR_MUTED);
        subtitle.setPadding(0, 0, 0, dp(24));
        emergencyDashboard.addView(subtitle);

        emergencyCurrentStatus = new TextView(this);
        emergencyCurrentStatus.setText("Preparing emergency flow...");
        emergencyCurrentStatus.setTextSize(22);
        emergencyCurrentStatus.setTypeface(Typeface.DEFAULT_BOLD);
        emergencyCurrentStatus.setTextColor(COLOR_TEXT);
        emergencyCurrentStatus.setPadding(0, 0, 0, dp(20));
        emergencyDashboard.addView(emergencyCurrentStatus);

        LinearLayout steps = new LinearLayout(this);
        steps.setOrientation(LinearLayout.VERTICAL);
        steps.setId(View.generateViewId());
        steps.setTag("EmergencySteps");
        emergencyDashboard.addView(steps, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Pre-add steps in correct order for transparency
        updateDashboardStep("Location", "Location: Waiting...", false);
        updateDashboardStep("SMS", "SMS: Waiting...", false);
        for (int i = 0; i < contacts.size(); i++) {
            updateDashboardStep("Call_" + i, (i + 1) + ". " + contacts.get(i).name + ": Waiting...", false);
        }

        retryNowButton = button("Retry now", v -> retryEmergencyNow());
        retryNowButton.setVisibility(View.GONE);
        emergencyDashboard.addView(retryNowButton, matchWrap());

        Button cancelBtn = new Button(this);
        cancelBtn.setText("Stop emergency");
        cancelBtn.setBackground(rounded(COLOR_DANGER, COLOR_DANGER, 12));
        cancelBtn.setTextColor(Color.WHITE);
        cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
        cancelBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
        cancelBtn.setOnClickListener(v -> stopEmergencyChain());
        emergencyDashboard.addView(cancelBtn, matchWrap());
    }

    private void triggerFalseAlarm() {
        sendBraceletCommand("CANCEL");
        finishEmergencyUi();
        
        String person = prefs.getString(KEY_PERSON, "Unknown");
        String msg = "🚨 FALSE ALARM 🚨\nPlease ignore the previous alert from " + person + ". Everything is okay.";
        sendSmsToContacts(msg);
        toast("False alarm notification sent to all contacts.");

        try {
            if (currentEmergencyResults != null) {
                currentEmergencyResults.put("final_status", "False Alarm");
                saveAlarmToHistory(currentEmergencyResults.optString("type"));
            }
        } catch (JSONException ignored) {}
    }

    private void updateDashboardStep(String tag, String text, boolean completed) {
        runOnUiThread(() -> {
            if (emergencyDashboard == null) return;
            LinearLayout steps = (LinearLayout) emergencyDashboard.findViewWithTag("EmergencySteps");
            if (steps == null) return;
            View existing = steps.findViewWithTag(tag);

            if (tag.equals("Countdown") && completed && existing != null) {
                steps.removeView(existing);
                if (retryNowButton != null) {
                    retryNowButton.setVisibility(View.GONE);
                }
                return;
            }

            boolean isPending = text.contains("Waiting...");
            boolean isFailed = text.contains("Failed") || text.contains("Too short");
            boolean isCountdown = tag.equals("Countdown");
            boolean isActive = !completed && !isPending;
            updateEmergencyCurrentStatus(tag, text, completed, isPending, isFailed);

            if (existing == null) {
                LinearLayout stepRow = new LinearLayout(this);
                stepRow.setTag(tag);
                stepRow.setOrientation(LinearLayout.HORIZONTAL);
                stepRow.setGravity(Gravity.CENTER_VERTICAL);
                stepRow.setPadding(0, dp(6), 0, dp(6));
                
                FrameLayout indicator = new FrameLayout(this);
                TextView icon = new TextView(this);
                indicator.addView(icon, new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));

                CircularProgressIndicator progress = new CircularProgressIndicator(this);
                progress.setTag("progress");
                progress.setIndeterminate(true);
                progress.setIndicatorSize(dp(18));
                progress.setTrackThickness(dp(2));
                progress.setIndicatorColor(COLOR_PRIMARY);
                progress.setTrackColor(Color.TRANSPARENT);
                progress.setVisibility(View.GONE);
                indicator.addView(progress, new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));

                LinearLayout.LayoutParams indicatorParams = new LinearLayout.LayoutParams(dp(24), dp(24));
                indicatorParams.setMargins(0, 0, dp(12), 0);
                stepRow.addView(indicator, indicatorParams);
                
                TextView label = new TextView(this);
                label.setTextSize(16);
                stepRow.addView(label);
                
                steps.addView(stepRow);
                existing = stepRow;
            }

            LinearLayout row = (LinearLayout) existing;
            FrameLayout indicator = (FrameLayout) row.getChildAt(0);
            TextView icon = (TextView) indicator.getChildAt(0);
            CircularProgressIndicator progress = (CircularProgressIndicator) indicator.findViewWithTag("progress");
            TextView label = (TextView) row.getChildAt(1);
            
            label.setText(text);
            
            // Icon assignment
            int iconRes = R.drawable.circle_dashed;
            if (completed) iconRes = R.drawable.circle_check_big;
            if (isFailed) iconRes = R.drawable.circle_x;
            if (isCountdown) iconRes = R.drawable.rotate_ccw;
            
            icon.setBackgroundResource(iconRes);
            icon.setVisibility(isActive && !isCountdown ? View.GONE : View.VISIBLE);
            progress.setVisibility(isActive && !isCountdown ? View.VISIBLE : View.GONE);
            if (isCountdown && retryNowButton != null) {
                retryNowButton.setVisibility(completed ? View.GONE : View.VISIBLE);
            }
            
            // Color and Alpha
            if (isPending) {
                label.setTextColor(COLOR_MUTED);
                label.setTypeface(Typeface.DEFAULT);
                icon.setAlpha(0.4f);
                icon.getBackground().setTint(COLOR_MUTED);
            } else if (completed) {
                label.setTextColor(COLOR_TEXT);
                label.setTypeface(Typeface.DEFAULT);
                icon.setAlpha(1.0f);
                icon.getBackground().setTint(isFailed ? COLOR_DANGER : COLOR_PRIMARY);
                if (text.contains("reached")) label.setTextColor(COLOR_PRIMARY);
            } else {
                // Active/Running
                label.setTextColor(COLOR_TEXT);
                label.setTypeface(Typeface.DEFAULT_BOLD);
                icon.setAlpha(1.0f);
                icon.getBackground().setTint(COLOR_PRIMARY);
                progress.setIndicatorColor(COLOR_PRIMARY);
                if (isCountdown) {
                    label.setTextColor(COLOR_MUTED);
                    label.setTypeface(Typeface.DEFAULT);
                    progress.setIndicatorColor(COLOR_MUTED);
                }
            }
        });
    }

    private void updateEmergencyCurrentStatus(String tag, String text, boolean completed, boolean isPending, boolean isFailed) {
        if (emergencyCurrentStatus == null || completed || isPending) {
            return;
        }

        String status = text;
        if ("Location".equals(tag)) {
            status = isFailed ? "Continuing without location." : "Getting location...";
        } else if ("SMS".equals(tag)) {
            status = "Sending emergency SMS...";
        } else if ("Countdown".equals(tag)) {
            status = text;
        } else if (tag.startsWith("Call_")) {
            status = text.replace(": Calling...", "");
            int dotIndex = status.indexOf(". ");
            if (dotIndex >= 0 && dotIndex + 2 < status.length()) {
                status = status.substring(dotIndex + 2);
            }
            status = "Calling " + status + "...";
        }

        emergencyCurrentStatus.setText(status);
        emergencyCurrentStatus.setTextColor(isFailed ? COLOR_WARNING : COLOR_TEXT);
    }

    private void retryEmergencyNow() {
        if (!isEmergencyActive) {
            return;
        }
        retryHandler.removeCallbacks(retryRunnable);
        countdownSeconds = 0;
        retryDotFrame = 0;
        retrySecondTick = false;
        if (retryNowButton != null) {
            retryNowButton.setVisibility(View.GONE);
        }
        updateDashboardStep("Countdown", "", true);
        autoRetryFailedSteps();
    }

    private void autoRetryFailedSteps() {
        if (!isEmergencyActive || currentEmergencyResults == null) return;
        String alarmType = currentEmergencyResults.optString("type", "Alarm");

        // 1. Retry Location if failed
        if ("Failed".equals(currentEmergencyResults.optString("location_status"))) {
            getCurrentLocation(location -> {
                if (location != null && isEmergencyActive) {
                    try {
                        currentEmergencyResults.put("location_status", "Success");
                        currentEmergencyResults.put("location_lat", location.getLatitude());
                        currentEmergencyResults.put("location_lng", location.getLongitude());
                        updateDashboardStep("Location", "Location acquired (GPS Auto-Retry)", true);
                        
                        // Resend SMS to all because location was missing before
                        String message = buildSms(alarmType, location);
                        sendSmsToContacts(message);
                        currentEmergencyResults.put("sms_status", "Sending retry with location");
                        updateDashboardStep("SMS", "Sending SMS retry with location...", false);
                    } catch (JSONException ignored) {}
                }
            });
        }

        // 2. Retry Calls if none reached and no call active
        boolean anyCallReached = false;
        try {
            JSONArray calls = currentEmergencyResults.optJSONArray("calls");
            if (calls != null) {
                for (int i = 0; i < calls.length(); i++) {
                    if (calls.getJSONObject(i).optString("status").contains("Reached")) {
                        anyCallReached = true;
                        break;
                    }
                }
            }
            
            if (!anyCallReached && pendingCallIndex == -1 && isEmergencyActive) {
                callContact(0);
            }
        } catch (JSONException ignored) {}
    }

    private void showSmsPreview() {
        savePatientInfo();
        saveMedicalInfo();
        saveAdditionalNotes();
        String preview = buildSms("SOS", null);
        new AlertDialog.Builder(this)
                .setTitle("SMS preview")
                .setMessage(preview)
                .setPositiveButton("OK", null)
                .show();
    }

    private void simulateBraceletMessage(String message) {
        // Broadcast a simulated alarm for the BraceletService to pick up (or just handle locally)
        Intent intent = new Intent(BraceletService.ACTION_ALARM_RECEIVED);
        intent.setPackage(getPackageName());
        intent.putExtra(BraceletService.EXTRA_MESSAGE, message.toUpperCase(Locale.ROOT));
        sendBroadcast(intent);
    }

    private void confirmResetAllData() {
        new AlertDialog.Builder(this)
                .setTitle("Reset app data?")
                .setMessage("This will remove all saved app data, including Alarm History. This action cannot be undone.")
                .setPositiveButton("Reset", (dialog, which) -> resetAllData())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void resetAllData() {
        contacts.clear();
        pendingCallIndex = -1;
        callWasActive = false;
        callActiveSinceMs = 0L;
        currentEmergencyResults = null;
        isEmergencyActive = false;
        retryHandler.removeCallbacks(retryRunnable);
        if (gatt != null) {
            try {
                if (hasBluetoothConnectPermission()) {
                    gatt.close();
                }
            } catch (SecurityException ignored) {
            } finally {
                gatt = null;
            }
        }
        prefs.edit().clear().apply();
        setStatus("All app data has been reset.");
        showResetPage();
    }

    private String buildSms(String alarmType, Location location) {
        String person = prefs.getString(KEY_PERSON, "").trim();
        if (person.isEmpty()) person = "Unknown";
        String time = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.GERMANY).format(new Date());
        String locationLine = "Location: not available";
        if (location != null) {
            locationLine = "Location: https://maps.google.com/?q=" + location.getLatitude() + "," + location.getLongitude();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("🚨 SDME ALARM 🚨\n");
        sb.append("Person: ").append(person).append("\n");
        sb.append("Type: ").append(alarmType).append("\n");
        sb.append("Time: ").append(time).append("\n");
        sb.append(locationLine).append("\n");

        // Medical Data
        StringBuilder medical = new StringBuilder();
        
        // Allergies
        List<Allergy> allergies = loadAllergies();
        if (!allergies.isEmpty()) {
            medical.append("\nAllergies: ");
            for (int i = 0; i < allergies.size(); i++) {
                medical.append(allergies.get(i).name);
                if (i < allergies.size() - 1) medical.append(", ");
            }
        }

        // Conditions
        List<String> conds = new ArrayList<>();
        for (String c : conditionOptions()) {
            if (prefs.getBoolean("condition_" + c, false)) conds.add(c);
        }
        conds.addAll(loadCustomConditions());
        if (!conds.isEmpty()) {
            medical.append("\nConditions: ").append(String.join(", ", conds));
        }

        // Medications
        List<Medication> meds = loadMedications();
        if (!meds.isEmpty()) {
            medical.append("\nMedication: ");
            for (int i = 0; i < meds.size(); i++) {
                medical.append(meds.get(i).name).append(" (").append(meds.get(i).dose).append(")");
                if (i < meds.size() - 1) medical.append(", ");
            }
        }

        // Implants
        if ("Yes".equals(prefs.getString(KEY_IMPLANTS_PRESENT, ""))) {
            List<String> imps = new ArrayList<>();
            for (String i : implantOptions()) {
                if (prefs.getBoolean("implant_" + i, false)) imps.add(i);
            }
            imps.addAll(loadStringList("custom_implants_json"));
            if (!imps.isEmpty()) medical.append("\nImplants: ").append(String.join(", ", imps));
        }

        String notes = prefs.getString(KEY_NOTES, "").trim();
        if (!notes.isEmpty()) medical.append("\nNotes: ").append(notes);

        if (medical.length() > 0) {
            sb.append("\n--- MEDICAL INFO ---").append(medical).append("\n");
        }

        // Other Contacts
        if (contacts.size() > 1) {
            sb.append("\n--- NOTIFIED CONTACTS ---");
            for (EmergencyContact c : contacts) {
                sb.append("\n").append(c.name).append(": ").append(c.phone);
            }
        }

        return sb.toString();
    }

    private void sendSmsToContacts(String message) {
        SmsManager smsManager = SmsManager.getDefault();
        smsExpectedParts = 0;
        smsCompletedParts = 0;
        smsFailedParts = 0;
        for (EmergencyContact contact : contacts) {
            ArrayList<String> parts = smsManager.divideMessage(message);
            ArrayList<PendingIntent> sentIntents = new ArrayList<>();
            for (int i = 0; i < parts.size(); i++) {
                Intent sentIntent = new Intent(ACTION_SMS_SENT);
                sentIntent.setPackage(getPackageName());
                sentIntent.putExtra("contact", contact.name);
                sentIntent.putExtra("part", i);
                int requestCode = (int) (System.currentTimeMillis() % Integer.MAX_VALUE) + smsExpectedParts;
                sentIntents.add(PendingIntent.getBroadcast(
                        this,
                        requestCode,
                        sentIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                ));
                smsExpectedParts++;
            }
            try {
                smsManager.sendMultipartTextMessage(contact.phone, null, parts, sentIntents, null);
            } catch (RuntimeException ex) {
                smsFailedParts += Math.max(1, parts.size());
                smsCompletedParts += Math.max(1, parts.size());
            }
        }
        if (smsExpectedParts == 0) {
            updateSmsSendStatus();
        } else if (smsCompletedParts >= smsExpectedParts) {
            updateSmsSendStatus();
        }
    }

    private void handleSmsSentResult(int resultCode) {
        if (smsExpectedParts <= 0) {
            return;
        }
        smsCompletedParts++;
        if (resultCode != Activity.RESULT_OK) {
            smsFailedParts++;
        }
        if (smsCompletedParts >= smsExpectedParts) {
            updateSmsSendStatus();
        }
    }

    private void updateSmsSendStatus() {
        String status;
        boolean success = smsFailedParts == 0;
        if (smsExpectedParts == 0) {
            status = "No SMS parts sent.";
        } else if (success) {
            status = "SMS sent to " + contacts.size() + " contacts";
        } else {
            status = "SMS failed for " + smsFailedParts + " of " + smsExpectedParts + " parts";
        }

        try {
            if (currentEmergencyResults != null) {
                currentEmergencyResults.put("sms_status", status);
            }
        } catch (JSONException ignored) {}

        updateDashboardStep("SMS", status, true);
    }

    private void callContact(int index) {
        if (!isEmergencyActive) {
            return;
        }
        if (index < 0 || index >= contacts.size()) {
            finishEmergencyChain("All contacts called, but none reached.");
            return;
        }
        if (!hasPermission(Manifest.permission.CALL_PHONE)) {
            requestMissingAlarmPermissions();
            pendingCallIndex = index;
            markCurrentCallFailed("Call permission missing");
            return;
        }
        pendingCallIndex = index;
        EmergencyContact contact = contacts.get(index);
        
        try {
            if (currentEmergencyResults != null) {
                JSONArray calls = currentEmergencyResults.getJSONArray("calls");
                JSONObject call = new JSONObject();
                call.put("name", contact.name);
                call.put("status", "Calling...");
                calls.put(call);
            }
        } catch (JSONException ignored) {}

        updateDashboardStep("Call_" + index, (index + 1) + ". " + contact.name + ": Calling...", false);
        Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(contact.phone)));
        callWasActive = false;
        callActiveSinceMs = 0L;
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException ex) {
            markCurrentCallFailed("Call failed");
        }
    }

    private void markCurrentCallFailed(String status) {
        int failedIndex = pendingCallIndex;
        if (failedIndex < 0 || failedIndex >= contacts.size()) {
            finishEmergencyChain(status);
            return;
        }

        try {
            if (currentEmergencyResults != null) {
                JSONArray calls = currentEmergencyResults.getJSONArray("calls");
                JSONObject call;
                if (calls.length() == 0) {
                    call = new JSONObject();
                    call.put("name", contacts.get(failedIndex).name);
                    calls.put(call);
                } else {
                    call = calls.getJSONObject(calls.length() - 1);
                }
                call.put("status", status);
                call.put("duration_ms", 0L);
            }
        } catch (JSONException ignored) {}

        updateDashboardStep("Call_" + failedIndex, (failedIndex + 1) + ". " + contacts.get(failedIndex).name + ": " + status, true);
        if (failedIndex >= contacts.size() - 1) {
            finishEmergencyChain("All contacts called, but none reached.");
        } else {
            callNextContactAutomatically(0L);
        }
    }

    private void handleAlarmCallEnded(long activeDurationMs) {
        String status;
        boolean reached = activeDurationMs >= MIN_REACHED_CALL_MS;
        if (reached) {
            status = "Reached (" + (activeDurationMs / 1000) + "s)";
            isEmergencyActive = false; // STOP AUTO-RETRY LOOP
        } else {
            status = "Too short (" + (activeDurationMs / 1000) + "s)";
        }

        try {
            if (currentEmergencyResults != null) {
                JSONArray calls = currentEmergencyResults.getJSONArray("calls");
                JSONObject call = calls.getJSONObject(calls.length() - 1);
                call.put("status", status);
                call.put("duration_ms", activeDurationMs);
            }
        } catch (JSONException ignored) {}

        if (reached) {
            updateDashboardStep("Call_" + pendingCallIndex, (pendingCallIndex + 1) + ". " + contacts.get(pendingCallIndex).name + ": " + status, true);
            finishEmergencyChain("Contact reached. Chain stopped.");
            return;
        }

        updateDashboardStep("Call_" + pendingCallIndex, (pendingCallIndex + 1) + ". " + contacts.get(pendingCallIndex).name + ": " + status, true);
        
        // Check if this was the LAST contact
        if (pendingCallIndex >= contacts.size() - 1) {
            finishEmergencyChain("All contacts called, but none reached.");
        } else {
            callNextContactAutomatically(activeDurationMs);
        }
    }

    private void finishEmergencyChain(String status) {
        pendingCallIndex = -1;
        
        try {
            if (currentEmergencyResults != null) {
                currentEmergencyResults.put("final_status", status);
                saveAlarmToHistory(currentEmergencyResults.optString("type"));
            }
        } catch (JSONException ignored) {}
        
        // Check if there are failures
        boolean anyCallReached = false;
        try {
            if (currentEmergencyResults != null) {
                JSONArray calls = currentEmergencyResults.optJSONArray("calls");
                if (calls != null) {
                    for (int i = 0; i < calls.length(); i++) {
                        String callStatus = calls.getJSONObject(i).optString("status");
                        if (callStatus.contains("Reached")) anyCallReached = true;
                    }
                }
            }
        } catch (JSONException ignored) {}

        if (isEmergencyActive && !anyCallReached) {
            // Start 40s visual countdown before auto-retry
            countdownSeconds = 40;
            retryDotFrame = 0;
            retrySecondTick = false;
            retryHandler.post(retryRunnable);
        }

        if (overlayContainer != null) {
            overlayContainer.postDelayed(() -> {
                if (!isEmergencyActive && pendingCallIndex == -1 && emergencyDashboard != null) {
                    finishEmergencyUi();
                    showEmergencyResolutionDialog();
                }
            }, 8000);
        }
    }

    private void showEmergencyResolutionDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24), dp(24), dp(24), dp(24));
        layout.setBackgroundColor(COLOR_CARD);

        TextView title = new TextView(this);
        title.setText("Emergency ended");
        title.setTextSize(24);
        title.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        title.setTextColor(COLOR_TEXT);
        title.setPadding(0, 0, 0, dp(8));
        layout.addView(title);

        TextView message = new TextView(this);
        message.setText("What happened? Select an option to save the status.");
        message.setTextSize(16);
        message.setTextColor(COLOR_MUTED);
        message.setPadding(0, 0, 0, dp(24));
        layout.addView(message);

        Button helpReachedBtn = button("Help was reached", v -> {});
        Button falseAlarmBtn = button("Mark as false alarm", v -> {});
        Button retryBtn = button("Try calling again", v -> {});

        // Style retry as danger button manually as it's the primary action for failure
        retryBtn.setBackground(rounded(COLOR_DANGER, COLOR_DANGER, 12));
        retryBtn.setTextColor(Color.WHITE);

        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_NoActionBar)
                .setView(layout)
                .setCancelable(false)
                .create();

        helpReachedBtn.setOnClickListener(v -> {
            dialog.dismiss();
            finishEmergencyUi();
            sendSmsToContacts("🚨 UPDATE 🚨\nHelp has arrived. Everything is under control.");
            toast("Notification sent to all contacts.");
        });
        retryBtn.setOnClickListener(v -> {
            dialog.dismiss();
            if (currentEmergencyResults != null) {
                String type = currentEmergencyResults.optString("type", "Alarm");
                clearEmergencyOverlay();
                setBottomNavigationVisible(true);
                startConfirmedAlarm(type);
            }
        });
        falseAlarmBtn.setOnClickListener(v -> {
            dialog.dismiss();
            triggerFalseAlarm();
        });

        LinearLayout.LayoutParams p = matchWrap();
        p.setMargins(0, 0, 0, dp(12));
        
        layout.addView(helpReachedBtn, p);
        layout.addView(falseAlarmBtn, p);
        layout.addView(retryBtn, matchWrap());

        dialog.show();
    }

    private void callNextContactAutomatically(long activeDurationMs) {
        int next = pendingCallIndex + 1;
        if (next >= contacts.size()) {
            // Already handled in handleAlarmCallEnded, but safety check
            return;
        }
        setStatus("Short call ended. Next call in 10s...");
        cancelPendingNextCall();
        pendingNextCallRunnable = () -> {
            pendingNextCallRunnable = null;
            if (isEmergencyActive && pendingCallIndex >= 0) {
                callContact(next);
            }
        };
        retryHandler.postDelayed(pendingNextCallRunnable, 10000);
    }

    @SuppressLint("MissingPermission")
    private void getCurrentLocation(LocationReady callback) {
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (locationManager == null || !hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            callback.onLocationReady(null);
            return;
        }

        Location best = null;
        for (String provider : locationManager.getProviders(true)) {
            Location location = locationManager.getLastKnownLocation(provider);
            if (location != null && (best == null || location.getTime() > best.getTime())) {
                best = location;
            }
        }
        if (best != null && System.currentTimeMillis() - best.getTime() < 120_000) {
            callback.onLocationReady(best);
            return;
        }

        final Location fallbackLocation = best;
        final boolean[] callbackDelivered = {false};
        final LocationListener[] listenerHolder = new LocationListener[1];
        Runnable timeout = () -> {
            if (callbackDelivered[0]) {
                return;
            }
            callbackDelivered[0] = true;
            if (listenerHolder[0] != null) {
                try {
                    locationManager.removeUpdates(listenerHolder[0]);
                } catch (RuntimeException ignored) {}
            }
            callback.onLocationReady(fallbackLocation);
        };

        LocationListener listener = location -> {
            if (callbackDelivered[0]) {
                return;
            }
            callbackDelivered[0] = true;
            retryHandler.removeCallbacks(timeout);
            try {
                locationManager.removeUpdates(listenerHolder[0]);
            } catch (RuntimeException ignored) {}
            callback.onLocationReady(location);
        };
        listenerHolder[0] = listener;
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, listener, Looper.getMainLooper());
                retryHandler.postDelayed(timeout, 8000);
            } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestSingleUpdate(LocationManager.NETWORK_PROVIDER, listener, Looper.getMainLooper());
                retryHandler.postDelayed(timeout, 8000);
            } else {
                callback.onLocationReady(best);
            }
        } catch (RuntimeException ex) {
            retryHandler.removeCallbacks(timeout);
            callback.onLocationReady(best);
        }
    }

    private void setupBluetooth() {
        BluetoothManager manager = (BluetoothManager) getSystemService(BLUETOOTH_SERVICE);
        bluetoothAdapter = manager == null ? null : manager.getAdapter();
        scanner = bluetoothAdapter == null ? null : bluetoothAdapter.getBluetoothLeScanner();
    }

    @SuppressLint("MissingPermission")
    private void startBleScan() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            toast("Bluetooth is not enabled.");
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CompanionDeviceManager deviceManager = getSystemService(CompanionDeviceManager.class);
            if (deviceManager != null) {
                BluetoothLeDeviceFilter deviceFilter = new BluetoothLeDeviceFilter.Builder()
                        .setNamePattern(Pattern.compile(".*", Pattern.CASE_INSENSITIVE))
                        .build();

                AssociationRequest pairingRequest = new AssociationRequest.Builder()
                        .addDeviceFilter(deviceFilter)
                        .setSingleDevice(false)
                        .build();

                setStatus("Opening device picker...");
                deviceManager.associate(pairingRequest, new CompanionDeviceManager.Callback() {
                    @Override
                    public void onDeviceFound(IntentSender chooserLauncher) {
                        try {
                            startIntentSenderForResult(chooserLauncher, REQ_SELECT_DEVICE, null, 0, 0, 0);
                        } catch (IntentSender.SendIntentException e) {
                            runOnUiThread(() -> fallbackToManualScan());
                        }
                    }

                    @Override
                    public void onFailure(CharSequence error) {
                        runOnUiThread(() -> fallbackToManualScan());
                    }
                }, null);
                return;
            }
        }
        fallbackToManualScan();
    }

    @SuppressLint("MissingPermission")
    private void fallbackToManualScan() {
        if (!hasBluetoothScanPermission()) {
            requestMissingBluetoothPermissions();
            toast("Please allow Bluetooth permissions.");
            return;
        }
        scanner = bluetoothAdapter.getBluetoothLeScanner();
        if (scanner == null) {
            toast("BLE scanner is not available.");
            return;
        }
        scannedDevices.clear();
        devicesWithUart.clear();
        try {
            scanner.startScan(scanCallback);
        } catch (SecurityException ex) {
            toast("Bluetooth permission is missing.");
            return;
        }
        setStatus("BLE scan running...");
        if (braceletText != null) {
            braceletText.setText("Searching for BLE devices...");
            braceletText.postDelayed(() -> {
                stopBleScan();
                showScannedDevices();
            }, 8000);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SELECT_DEVICE && resultCode == Activity.RESULT_OK && data != null) {
            Object deviceObj = data.getParcelableExtra(CompanionDeviceManager.EXTRA_DEVICE);
            if (deviceObj instanceof BluetoothDevice) {
                BluetoothDevice device = (BluetoothDevice) deviceObj;
                saveBracelet(device);
            } else if (deviceObj instanceof android.bluetooth.le.ScanResult) {
                android.bluetooth.le.ScanResult result = (android.bluetooth.le.ScanResult) deviceObj;
                saveBracelet(result.getDevice());
            }
        }
    }

    @SuppressLint("MissingPermission")
    private void stopBleScan() {
        if (scanner != null && hasBluetoothScanPermission()) {
            try {
                scanner.stopScan(scanCallback);
            } catch (RuntimeException ignored) {
            }
        }
    }

    private final ScanCallback scanCallback = new ScanCallback() {
        @Override
        public void onScanResult(int callbackType, ScanResult result) {
            BluetoothDevice device = result.getDevice();
            if (device == null || !hasBluetoothConnectPermission()) {
                return;
            }
            String address = device.getAddress();
            if (address != null && !scannedDevices.containsKey(address)) {
                scannedDevices.put(address, device);
                
                boolean hasUart = false;
                if (result.getScanRecord() != null && result.getScanRecord().getServiceUuids() != null) {
                    for (ParcelUuid uuid : result.getScanRecord().getServiceUuids()) {
                        if (uuid.getUuid().equals(UART_SERVICE_UUID)) {
                            hasUart = true;
                            break;
                        }
                    }
                }
                devicesWithUart.put(address, hasUart);
                
                refreshBraceletText();
            }
        }
    };

    private void showScannedDevices() {
        if (scannedDevices.isEmpty()) {
            if (braceletText != null) {
                braceletText.setText("No BLE devices found.");
            }
            return;
        }
        List<BluetoothDevice> devices = new ArrayList<>(scannedDevices.values());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        for (BluetoothDevice device : devices) {
            String label = deviceLabel(device);
            if (Boolean.TRUE.equals(devicesWithUart.get(device.getAddress()))) {
                label += " (SDME Bracelet)";
            }
            adapter.add(label);
        }
        new AlertDialog.Builder(this)
                .setTitle("Select bracelet")
                .setAdapter(adapter, (dialog, which) -> saveBracelet(devices.get(which)))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveBracelet(BluetoothDevice device) {
        if (!hasBluetoothConnectPermission()) {
            requestMissingBluetoothPermissions();
            return;
        }
        prefs.edit()
                .putString(KEY_BRACELET_ADDRESS, device.getAddress())
                .putString(KEY_BRACELET_NAME, safeDeviceName(device))
                .apply();
        refreshBraceletText();
        connectSavedBracelet();
        if (isFirstRunSetupActive) {
            showFirstRunBraceletSetupPage();
        } else {
            showBraceletPage();
        }
    }

    private void connectSavedBracelet() {
        startBraceletService();
    }

    private void updateBatteryUi() {
        if (batteryCircle == null || batteryPercentText == null || batteryQualityText == null || batteryDaysText == null) {
            return;
        }

        int level = batteryLevel >= 0 ? batteryLevel : 82; // Fallback to 82% if unknown
        batteryCircle.setProgress(level);
        batteryPercentText.setText(level + "%");

        String quality;
        int color;
        if (level > 60) {
            quality = "Good";
            color = COLOR_SUCCESS;
        } else if (level > 20) {
            quality = "Fair";
            color = COLOR_WARNING;
        } else {
            quality = "Low";
            color = COLOR_DANGER;
        }

        batteryQualityText.setText(quality);
        batteryQualityText.setTextColor(color);
        batteryCircle.setIndicatorColor(color);

        // Estimation logic: Assume 5 days full capacity (20% per day)
        // This can be adjusted once the specific capacity is known.
        int estDays = Math.max(1, level / 20);
        batteryDaysText.setText(estDays + (estDays == 1 ? " day" : " days"));
    }

    private void updateBraceletStatusUi(String rawStatus) {
        if (braceletStatusBadge == null || braceletDeviceStatusText == null) return;
        if (rawStatus == null) return;

        String displayStatus = "Offline";
        String desc = "Device is not connected";
        int badgeColor = COLOR_DANGER;
        int badgeBg = 0xFFFFEBEB;

        if (rawStatus.contains("connected") || rawStatus.contains("ready")) {
            displayStatus = "Online";
            desc = "Device is active";
            badgeColor = COLOR_SUCCESS;
            badgeBg = 0xFFE6F4EA;
        } else if (rawStatus.contains("Connecting") || rawStatus.contains("Searching") || rawStatus.contains("Enabling")) {
            displayStatus = "Connecting";
            desc = "Connecting...";
            badgeColor = COLOR_WARNING;
            badgeBg = 0xFFFFF9E6;
        }

        braceletStatusBadge.setText("● " + displayStatus);
        braceletStatusBadge.setTextColor(badgeColor);
        braceletStatusBadge.setBackground(rounded(badgeBg, Color.TRANSPARENT, 12));
        braceletDeviceStatusText.setText(desc);
    }

    private void refreshBraceletText() {
        if (braceletStatusBadge == null || braceletDeviceStatusText == null) {
            return;
        }

        String address = prefs.getString(KEY_BRACELET_ADDRESS, "");
        if (address.isEmpty()) {
            braceletDeviceStatusText.setText("No device linked");
            braceletStatusBadge.setText("● Offline");
            braceletStatusBadge.setTextColor(COLOR_DANGER);
            braceletStatusBadge.setBackground(rounded(0xFFFFEBEB, Color.TRANSPARENT, 12));
            return;
        }

        // Real logic will be handled by BroadcastReceiver, 
        // but here we set initial/fallback state.
        // We'll use a member variable or shared preferences to store current status if needed.
        // For now, let's keep it consistent.
    }

    private String deviceLabel(BluetoothDevice device) {
        return safeDeviceName(device) + "\n" + device.getAddress();
    }

    @SuppressLint("MissingPermission")
    private String safeDeviceName(BluetoothDevice device) {
        if (!hasBluetoothConnectPermission()) {
            return "BLE device";
        }
        String name;
        try {
            name = device.getName();
        } catch (SecurityException ex) {
            return "BLE device";
        }
        return name == null || name.trim().isEmpty() ? "BLE device" : name;
    }

    private void registerPhoneStateListener() {
        telephonyManager = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
        if (telephonyManager == null) {
            return;
        }
        phoneStateListener = new PhoneStateListener() {
            @Override
            public void onCallStateChanged(int state, String phoneNumber) {
                if (state == TelephonyManager.CALL_STATE_OFFHOOK && pendingCallIndex >= 0 && !callWasActive) {
                    callWasActive = true;
                    callActiveSinceMs = System.currentTimeMillis();
                } else if (state == TelephonyManager.CALL_STATE_IDLE && callWasActive && pendingCallIndex >= 0) {
                    long activeDurationMs = callActiveSinceMs == 0L ? 0L : System.currentTimeMillis() - callActiveSinceMs;
                    callWasActive = false;
                    callActiveSinceMs = 0L;
                    handleAlarmCallEnded(activeDurationMs);
                }
            }
        };
        if (hasPermission(Manifest.permission.READ_PHONE_STATE)) {
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE);
        }
    }

    private boolean hasAllRequiredAlarmPermissions() {
        for (String permission : requiredAlarmPermissions()) {
            if (!hasPermission(permission)) {
                return false;
            }
        }
        return true;
    }

    private void requestMissingAlarmPermissions() {
        List<String> missing = new ArrayList<>();
        for (String permission : requiredAlarmPermissions()) {
            if (!hasPermission(permission)) {
                missing.add(permission);
            }
        }
        if (!missing.isEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toArray(new String[0]), REQ_PERMISSIONS);
        }
    }

    private void requestMissingBluetoothPermissions() {
        List<String> missing = new ArrayList<>();
        for (String permission : requiredBluetoothPermissions()) {
            if (!hasPermission(permission)) {
                missing.add(permission);
            }
        }
        if (!missing.isEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toArray(new String[0]), REQ_PERMISSIONS);
        }
    }

    private void requestMissingNotificationPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !hasPermission(Manifest.permission.POST_NOTIFICATIONS)) {
            ActivityCompat.requestPermissions(this, new String[] { Manifest.permission.POST_NOTIFICATIONS }, REQ_PERMISSIONS);
        }
    }

    private void requestMissingReadinessPermissions() {
        List<String> missing = new ArrayList<>();
        addMissingPermissions(missing, requiredAlarmPermissions());
        addMissingPermissions(missing, requiredBluetoothPermissions());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !hasPermission(Manifest.permission.POST_NOTIFICATIONS)) {
            missing.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (!missing.isEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toArray(new String[0]), REQ_PERMISSIONS);
        } else {
            refreshAlarmTestingPageIfVisible();
        }
    }

    private boolean hasMissingReadinessPermissions() {
        for (String permission : requiredAlarmPermissions()) {
            if (!hasPermission(permission)) {
                return true;
            }
        }
        for (String permission : requiredBluetoothPermissions()) {
            if (!hasPermission(permission)) {
                return true;
            }
        }
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && !hasPermission(Manifest.permission.POST_NOTIFICATIONS);
    }

    private void addMissingPermissions(List<String> missing, List<String> permissions) {
        for (String permission : permissions) {
            if (!hasPermission(permission) && !missing.contains(permission)) {
                missing.add(permission);
            }
        }
    }

    private List<String> requiredAlarmPermissions() {
        List<String> permissions = new ArrayList<>();
        permissions.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        permissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
        permissions.add(Manifest.permission.SEND_SMS);
        permissions.add(Manifest.permission.CALL_PHONE);
        permissions.add(Manifest.permission.READ_PHONE_STATE);
        return permissions;
    }

    private List<String> requiredBluetoothPermissions() {
        List<String> permissions = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_SCAN);
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT);
        }
        return permissions;
    }

    private boolean hasPermission(String permission) {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasBluetoothScanPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || hasPermission(Manifest.permission.BLUETOOTH_SCAN);
    }

    private boolean hasBluetoothConnectPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || hasPermission(Manifest.permission.BLUETOOTH_CONNECT);
    }

    private boolean canStartBraceletService() {
        String address = prefs == null ? "" : prefs.getString(KEY_BRACELET_ADDRESS, "");
        return !address.isEmpty() && hasBluetoothConnectPermission();
    }

    private boolean hasSavedBracelet() {
        return prefs != null && !prefs.getString(KEY_BRACELET_ADDRESS, "").isEmpty();
    }

    private boolean hasLocationPermission() {
        return hasPermission(Manifest.permission.ACCESS_FINE_LOCATION);
    }

    private boolean hasBluetoothPermissions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return true;
        }
        return hasPermission(Manifest.permission.BLUETOOTH_SCAN)
                && hasPermission(Manifest.permission.BLUETOOTH_CONNECT);
    }

    private boolean hasNotificationPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || hasPermission(Manifest.permission.POST_NOTIFICATIONS);
    }

    private boolean hasFullScreenAlarmAccess() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return true;
        }
        NotificationManager notificationManager = getSystemService(NotificationManager.class);
        return notificationManager != null && notificationManager.canUseFullScreenIntent();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMISSIONS) {
            registerPhoneStateListener();
            connectSavedBracelet();
            refreshAlarmTestingPageIfVisible();
        }
    }

    private void refreshAlarmTestingPageIfVisible() {
        if (PAGE_ALARM_TESTING.equals(currentPageKey)
                && pageContainer != null
                && !isEmergencyLocked()) {
            showAlarmTestingPage();
        }
    }

    private void loadContacts() {
        contacts.clear();
        String json = prefs.getString(KEY_CONTACTS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                contacts.add(new EmergencyContact(
                        item.optString("name"),
                        item.optString("phone"),
                        item.optString("relation", "")
                ));
            }
        } catch (JSONException ignored) {
        }
    }

    private void saveContacts() {
        JSONArray array = new JSONArray();
        for (EmergencyContact contact : contacts) {
            JSONObject item = new JSONObject();
            try {
                item.put("name", contact.name);
                item.put("phone", contact.phone);
                item.put("relation", contact.relation);
                array.put(item);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_CONTACTS, array.toString()).apply();
    }

    private List<String> loadStringList(String key) {
        List<String> values = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(key, "[]"));
            for (int i = 0; i < array.length(); i++) {
                String value = array.optString(i, "").trim();
                if (!value.isEmpty()) {
                    values.add(value);
                }
            }
        } catch (JSONException ignored) {
        }
        return values;
    }

    private List<String> loadCustomConditions() {
        List<String> values = loadStringList(KEY_CUSTOM_CONDITIONS);
        String oldValue = prefs.getString(KEY_CUSTOM_CONDITION, "").trim();
        if (!oldValue.isEmpty() && !values.contains(oldValue)) {
            values.add(oldValue);
        }
        return values;
    }

    private void saveStringList(String key, List<String> values) {
        JSONArray array = new JSONArray();
        for (String value : values) {
            array.put(value);
        }
        prefs.edit().putString(key, array.toString()).apply();
    }

    private List<Allergy> loadAllergies() {
        List<Allergy> allergies = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY_ALLERGIES, "[]"));
            for (int i = 0; i < array.length(); i++) {
                Object raw = array.get(i);
                if (raw instanceof JSONObject) {
                    JSONObject item = (JSONObject) raw;
                    allergies.add(new Allergy(
                            item.optString("name", ""),
                            item.optString("reaction", ""),
                            item.optString("severity", "Unknown"),
                            item.optString("notes", "")
                    ));
                } else {
                    String value = String.valueOf(raw).trim();
                    if (!value.isEmpty()) {
                        allergies.add(new Allergy(value, "", "Unknown", ""));
                    }
                }
            }
        } catch (JSONException ignored) {
        }
        return allergies;
    }

    private void saveAllergies(List<Allergy> allergies) {
        JSONArray array = new JSONArray();
        for (Allergy allergy : allergies) {
            JSONObject item = new JSONObject();
            try {
                item.put("name", allergy.name);
                item.put("reaction", allergy.reaction);
                item.put("severity", allergy.severity);
                item.put("notes", allergy.notes);
                array.put(item);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_ALLERGIES, array.toString()).apply();
    }

    private List<Medication> loadMedications() {
        List<Medication> medications = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY_MEDICATIONS, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                medications.add(new Medication(
                        item.optString("name", ""),
                        item.optString("dose", ""),
                        item.optString("frequency", item.optString("schedule", ""))
                ));
            }
        } catch (JSONException ignored) {
        }
        return medications;
    }

    private void saveMedications(List<Medication> medications) {
        JSONArray array = new JSONArray();
        for (Medication medication : medications) {
            JSONObject item = new JSONObject();
            try {
                item.put("name", medication.name);
                item.put("dose", medication.dose);
                item.put("frequency", medication.frequency);
                array.put(item);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_MEDICATIONS, array.toString()).apply();
    }

    private void setStatus(String text) {
        toast(text);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private interface LocationReady {
        void onLocationReady(Location location);
    }

    private static class EmergencyContact {
        final String name;
        final String phone;
        final String relation;

        EmergencyContact(String name, String phone, String relation) {
            this.name = name;
            this.phone = phone;
            this.relation = relation == null ? "" : relation;
        }
    }

    private static class Allergy {
        final String name;
        final String reaction;
        final String severity;
        final String notes;

        Allergy(String name, String reaction, String severity, String notes) {
            this.name = name;
            this.reaction = reaction;
            this.severity = severity == null || severity.isEmpty() ? "Unknown" : severity;
            this.notes = notes;
        }
    }

    private static class Medication {
        final String name;
        final String dose;
        final String frequency;

        Medication(String name, String dose, String frequency) {
            this.name = name;
            this.dose = dose;
            this.frequency = frequency;
        }
    }
}
