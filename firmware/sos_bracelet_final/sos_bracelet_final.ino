/*
 * ============================================================================
 *  SOS Bracelet - Finale Firmware: Fallerkennung + alle Komponenten + BLE
 *  Board: Seeed Studio XIAO nRF52840 Sense
 * ============================================================================
 *  Funktionen:
 *   - Fallerkennung (identische Logik/Schwellen wie der Testcode:
 *     Impact / Freifall+Impact, Fenster-Neustart, Reglosigkeit Accel+Gyro)
 *   - Manueller SOS: kurzer Tastendruck startet den Alarm-Countdown
 *   - Abbruch: Taster 3 s halten (im Countdown und nach gesendetem Alarm)
 *     oder automatisch beim Aufstehen (nur bei Sturz-Ausloesung)
 *   - Voralarm-Feedback im Countdown: Buzzer piept, LED blinkt,
 *     Vibration pulsiert (falls Motor vorhanden, s. ENABLE_VIBRATION)
 *   - BLE-Verbindung zur App ueber Nordic UART Service (NUS)
 *
 *  BLE-Schnittstelle: Nordic UART Service, Textzeilen mit '\n'.
 *  Das vollstaendige Protokoll (UUIDs, alle Nachrichten, Verhaltensregeln)
 *  steht in BLE_PROTOKOLL.md im Sketch-Ordner -> fuer die App-Entwicklung.
 *
 *  Verdrahtung:
 *    LED (extern):  A0 -> Vorwiderstand ~220 Ohm -> LED -> GND
 *    Piezo-Buzzer:  A1 (passive Scheibe, wird mit tone() angesteuert)
 *    Vibration:     A2 (NUR echter Motor mit Treiber! s. ENABLE_VIBRATION)
 *    Taster:        D3 gegen GND (interner Pull-up)
 *
 *  Arduino IDE: Core "Seeed nRF52 Boards" (nicht mbed), Board
 *  "Seeed XIAO nRF52840 Sense", Bibliothek "Seeed Arduino LSM6DS3".
 *  Serial Monitor: 115200 Baud. 'r' senden = Reset nach Alarm (Testhilfe).
 * ============================================================================
 */

#include "LSM6DS3.h"
#include "Wire.h"
#include <bluefruit.h>
#include <math.h>
#include <string.h>

// ========================== Verdrahtung / Ausgaben ==========================
const uint8_t PIN_LED_EXT = A0;   // externe LED, HIGH = an
const uint8_t PIN_BUZZER  = A1;   // passive Piezo-Scheibe -> tone()
const uint8_t PIN_VIB     = A2;   // Vibrationsmotor (optional, s.u.)
const uint8_t PIN_BUTTON  = D3;   // Taster gegen GND, interner Pull-up

// ACHTUNG: Nur auf true setzen, wenn an PIN_VIB ein ECHTER Vibrationsmotor
// mit Treiberstufe haengt. Das blaue Klopfsensor-Modul kann nicht vibrieren
// und darf nicht an einem als OUTPUT geschalteten Pin angeschlossen sein!
const bool ENABLE_VIBRATION = false;

const unsigned int BUZZER_FREQ_HZ = 2700;   // nahe Resonanz der Piezo-Scheibe

// Onboard-LEDs sind active-low: LOW = an.
const int STATUS_LED_PIN = LED_BUILTIN;     // rot: Countdown/Alarm-Status
// LED_BLUE zeigt den BLE-Verbindungsstatus (an = App verbunden).

// ====================================================================
// FALLERKENNUNGS-PARAMETER (identisch zum verifizierten Testcode)
// ====================================================================
const float FALL_THRESHOLD_G = 6.0f;            // Aufprall-Schwelle in g (eigenstaendig)
const float FREEFALL_IMPACT_THRESHOLD_G = 1.5f; // reduzierte Schwelle NACH freiem Fall
const float INACTIVITY_VARIANCE_G = 0.06f;      // Mittel |a-1g| darunter = reglos
const float INACTIVITY_GYRO_DPS = 30.0f;        // Mittel Gyro darunter = reglos
const unsigned long MONITOR_WINDOW_MS = 2500;   // Beobachtungsfenster nach Aufprall
const unsigned long VARIANCE_SKIP_MS = 500;     // Aufprall-Nachschwingen ueberspringen

const unsigned long SENSOR_INTERVAL_MS = 10;    // ca. 100 Hz Abtastung

const float FREEFALL_THRESHOLD_G = 0.4f;        // nahe 0 g = freier Fall
const unsigned long FREEFALL_WINDOW_MS = 1200;  // Aufprall muss so schnell folgen

// Auto-Abbruch im Countdown ueber 1-s-Block-Mittelwerte.
const float STANDUP_MOVEMENT_G = 0.10f;
const float STANDUP_GYRO_DPS = 30.0f;
const unsigned long STANDUP_BLOCK_MS = 1000;

const unsigned long CANCEL_WINDOW_MS = 10000;   // Countdown-Dauer

// Taster
const unsigned long BUTTON_DEBOUNCE_MS = 50;    // kuerzere Druecker ignorieren
const unsigned long CANCEL_HOLD_MS = 3000;      // 3 s halten = Abbruch

// Gyro-Kalibrierung beim Start. Board dabei still halten!
const unsigned int GYRO_CALIBRATION_SAMPLES = 100;
const unsigned long GYRO_CALIBRATION_DELAY_MS = 10;

// ====================================================================
// ZUSTANDSAUTOMAT
// ====================================================================
enum class State {
  MONITORING,            // normale Ueberwachung
  VERIFYING_INACTIVITY,  // Impact erkannt, pruefe Reglosigkeit
  ALARM_COUNTDOWN,       // Voralarm laeuft, kann abgebrochen werden
  ALARM_SENT             // Alarm an App uebertragen, App fuehrt Notfallkette aus
};

struct ImuSample {
  float accelMagnitudeG;
  float gyroMagnitudeDps;
};

LSM6DS3 myIMU(I2C_MODE, 0x6A);    // Onboard-IMU

State state = State::MONITORING;
bool countdownTriggeredByFall = false;   // Auto-Abbruch nur bei Sturz-Ausloesung
bool lastAlarmWasFall = false;

unsigned long stateStartedAt = 0;
unsigned long lastSensorReadAt = 0;

bool freefallDetected = false;
unsigned long freefallAt = 0;

// Mittelwert-Akkumulatoren fuer Reglosigkeits-Check (Accel UND Gyro).
float varianceSum = 0.0f;
float gyroSum = 0.0f;
unsigned int varianceSamples = 0;

// Block-Akkumulatoren fuer Bewegungs-Check im Countdown.
unsigned long standupBlockStart = 0;
float standupAccSum = 0.0f;
float standupGyroSum = 0.0f;
unsigned int standupSamples = 0;

// Gyro-Bias aus Start-Kalibrierung.
float gyroBiasX = 0.0f, gyroBiasY = 0.0f, gyroBiasZ = 0.0f;

// Voralarm-Feedback (nicht blockierend).
unsigned long lastWarningToggleAt = 0;
bool warningPhaseOn = false;

// Taster-Zustand.
bool buttonWasPressed = false;
unsigned long buttonPressedAt = 0;
bool buttonHoldHandled = false;

// ====================================================================
// BLE (Nordic UART Service)
// ====================================================================
BLEDis  bledis;
BLEUart bleuart;
volatile bool appConnected = false;

char bleRxBuf[32];
uint8_t bleRxLen = 0;

void sendToApp(const char *msg) {
  Serial.print("[BLE->App] ");
  Serial.println(msg);
  if (appConnected) {
    bleuart.print(msg);
    bleuart.print("\n");
  } else {
    Serial.println("[BLE] Nicht verbunden - Nachricht wird beim Verbinden per STATE nachgeliefert.");
  }
}

// Aktuellen Zustand melden - auch als "Nachlieferung" nach Verbindungsaufbau,
// damit ein Alarm nicht verloren geht, der ohne Verbindung ausgeloest wurde.
void sendCurrentState() {
  switch (state) {
    case State::MONITORING:
    case State::VERIFYING_INACTIVITY:
      sendToApp("STATE:MONITORING");
      break;
    case State::ALARM_COUNTDOWN:
      sendToApp(countdownTriggeredByFall ? "STATE:COUNTDOWN_FALL"
                                         : "STATE:COUNTDOWN_MANUAL");
      break;
    case State::ALARM_SENT:
      sendToApp(lastAlarmWasFall ? "ALARM:FALL" : "ALARM:MANUAL");
      break;
  }
}

void bleConnectCallback(uint16_t conn_handle) {
  (void)conn_handle;
  appConnected = true;
  Serial.println("[BLE] App verbunden. Sende Initial-Status...");
  sendCurrentState();
}

void bleDisconnectCallback(uint16_t conn_handle, uint8_t reason) {
  (void)conn_handle;
  (void)reason;
  appConnected = false;
  Serial.println("[BLE] App getrennt. Advertising laeuft wieder.");
}

void setupBle() {
  Bluefruit.autoConnLed(false);            // LEDs verwalten wir selbst
  Bluefruit.begin();
  Bluefruit.setTxPower(4);
  Bluefruit.setName("SOS-Bracelet");
  Bluefruit.Periph.setConnectCallback(bleConnectCallback);
  Bluefruit.Periph.setDisconnectCallback(bleDisconnectCallback);

  bledis.setManufacturer("Group B10");
  bledis.setModel("SOS Bracelet Prototype");
  bledis.begin();

  bleuart.begin();                         // Nordic UART Service

  Bluefruit.Advertising.addFlags(BLE_GAP_ADV_FLAGS_LE_ONLY_GENERAL_DISC_MODE);
  Bluefruit.Advertising.addTxPower();
  Bluefruit.Advertising.addService(bleuart);
  Bluefruit.ScanResponse.addName();
  Bluefruit.Advertising.restartOnDisconnect(true);
  Bluefruit.Advertising.setInterval(32, 244);   // schnell -> stromsparend
  Bluefruit.Advertising.setFastTimeout(30);
  Bluefruit.Advertising.start(0);               // 0 = dauerhaft

  Serial.println("[BLE] Advertising als 'SOS-Bracelet' (Nordic UART Service).");
}

// ====================================================================
// AUSGABEN: LED / BUZZER / VIBRATION
// ====================================================================
void setStatusLed(bool on) {
  digitalWrite(STATUS_LED_PIN, on ? LOW : HIGH);   // active-low
}

void setVibration(bool on) {
  if (ENABLE_VIBRATION) digitalWrite(PIN_VIB, on ? HIGH : LOW);
}

void stopWarningOutputs() {
  noTone(PIN_BUZZER);
  digitalWrite(PIN_LED_EXT, LOW);
  setVibration(false);
  setStatusLed(false);
  warningPhaseOn = false;
}

// Voralarm: Buzzer + LED + Vibration im 500-ms-Takt, nicht blockierend.
void updateWarningOutputs() {
  if (state != State::ALARM_COUNTDOWN) return;

  if (millis() - lastWarningToggleAt >= 500) {
    lastWarningToggleAt = millis();
    warningPhaseOn = !warningPhaseOn;

    digitalWrite(PIN_LED_EXT, warningPhaseOn ? HIGH : LOW);
    setStatusLed(warningPhaseOn);
    setVibration(warningPhaseOn);
    if (warningPhaseOn) {
      tone(PIN_BUZZER, BUZZER_FREQ_HZ);
    } else {
      noTone(PIN_BUZZER);
    }
  }
}

// Kurze Bestaetigungs-Toene (blockierend, nur wenige 100 ms).
void confirmationBeeps(uint8_t count) {
  for (uint8_t i = 0; i < count; i++) {
    tone(PIN_BUZZER, BUZZER_FREQ_HZ);
    setVibration(true);
    delay(120);
    noTone(PIN_BUZZER);
    setVibration(false);
    delay(120);
  }
}

// ====================================================================
// IMU
// ====================================================================
ImuSample readImu() {
  ImuSample s;

  const float ax = myIMU.readFloatAccelX();
  const float ay = myIMU.readFloatAccelY();
  const float az = myIMU.readFloatAccelZ();

  const float gx = myIMU.readFloatGyroX() - gyroBiasX;
  const float gy = myIMU.readFloatGyroY() - gyroBiasY;
  const float gz = myIMU.readFloatGyroZ() - gyroBiasZ;

  s.accelMagnitudeG = sqrt(ax * ax + ay * ay + az * az);
  s.gyroMagnitudeDps = sqrt(gx * gx + gy * gy + gz * gz);
  return s;
}

void calibrateGyroBias() {
  Serial.println("[CAL] Board still halten. Kalibriere Gyro-Bias...");

  float sumX = 0.0f, sumY = 0.0f, sumZ = 0.0f;
  for (unsigned int i = 0; i < GYRO_CALIBRATION_SAMPLES; i++) {
    sumX += myIMU.readFloatGyroX();
    sumY += myIMU.readFloatGyroY();
    sumZ += myIMU.readFloatGyroZ();
    delay(GYRO_CALIBRATION_DELAY_MS);
  }

  gyroBiasX = sumX / GYRO_CALIBRATION_SAMPLES;
  gyroBiasY = sumY / GYRO_CALIBRATION_SAMPLES;
  gyroBiasZ = sumZ / GYRO_CALIBRATION_SAMPLES;

  Serial.print("[CAL] Gyro-Bias dps: x=");
  Serial.print(gyroBiasX, 2);
  Serial.print(", y=");
  Serial.print(gyroBiasY, 2);
  Serial.print(", z=");
  Serial.println(gyroBiasZ, 2);
}

// ====================================================================
// ZUSTANDSWECHSEL
// ====================================================================
void startAlarmCountdown(bool triggeredByFall, const char *reason) {
  state = State::ALARM_COUNTDOWN;
  countdownTriggeredByFall = triggeredByFall;
  stateStartedAt = millis();
  standupBlockStart = millis();
  standupAccSum = 0.0f;
  standupGyroSum = 0.0f;
  standupSamples = 0;
  lastWarningToggleAt = 0;                  // Feedback sofort starten

  Serial.print("[ALARM] Countdown gestartet (10 s). Grund: ");
  Serial.println(reason);
  Serial.println("[ALARM] Abbruch: Taster 3 s halten"
                 " / App-Befehl CANCEL"
                 " / Aufstehen (nur bei Sturz).");

  sendToApp(triggeredByFall ? "STATE:COUNTDOWN_FALL" : "STATE:COUNTDOWN_MANUAL");
}

void cancelAlarm(const char *by) {
  Serial.print("[ALARM] Abgebrochen durch: ");
  Serial.println(by);

  if (strcmp(by, "movement") == 0)      sendToApp("CANCEL:MOVEMENT");
  else if (strcmp(by, "app") == 0)      sendToApp("CANCEL:APP");
  else                                  sendToApp("CANCEL:BUTTON");

  stopWarningOutputs();
  confirmationBeeps(1);                 // kurzes Feedback: Abbruch angenommen

  state = State::MONITORING;
  stateStartedAt = millis();
  freefallDetected = false;
  sendToApp("STATE:MONITORING");
}

void alarmCountdownExpired() {
  state = State::ALARM_SENT;
  lastAlarmWasFall = countdownTriggeredByFall;
  stateStartedAt = millis();
  stopWarningOutputs();

  Serial.println("[EMERGENCY] Countdown abgelaufen -> Alarm an App.");
  sendToApp(lastAlarmWasFall ? "ALARM:FALL" : "ALARM:MANUAL");

  confirmationBeeps(3);                 // deutliches Signal: Alarm ist raus
  digitalWrite(PIN_LED_EXT, HIGH);      // LED dauerhaft an bis Reset
  setStatusLed(true);
}

void resetToMonitoring(const char *reason) {
  Serial.print("[RESET] Zurueck zur Ueberwachung (");
  Serial.print(reason);
  Serial.println(").");

  state = State::MONITORING;
  stateStartedAt = millis();
  freefallDetected = false;
  stopWarningOutputs();
  sendToApp("STATE:MONITORING");
}

// ====================================================================
// TASTER: kurzer Druck = manueller SOS, 3 s halten = Abbruch/Reset
// ====================================================================
void onButtonShortPress() {
  if (state == State::MONITORING || state == State::VERIFYING_INACTIVITY) {
    startAlarmCountdown(false, "Manueller SOS (Taster)");
  }
  // Im Countdown/Alarm bricht nur HALTEN ab - kurzer Druck bewusst wirkungslos,
  // damit versehentliches Antippen einen echten Alarm nicht stoppt.
}

void onButtonHold() {
  if (state == State::ALARM_COUNTDOWN) {
    cancelAlarm("button");
  } else if (state == State::ALARM_SENT) {
    sendToApp("CANCEL:BUTTON");         // App kann Kontakte informieren
    resetToMonitoring("Taster 3 s gehalten");
  }
}

void updateButton() {
  const bool pressed = (digitalRead(PIN_BUTTON) == LOW);

  if (pressed && !buttonWasPressed) {          // Flanke: gedrueckt
    buttonWasPressed = true;
    buttonPressedAt = millis();
    buttonHoldHandled = false;
  }

  if (pressed && buttonWasPressed && !buttonHoldHandled &&
      millis() - buttonPressedAt >= CANCEL_HOLD_MS) {
    buttonHoldHandled = true;                  // 3 s gehalten
    onButtonHold();
  }

  if (!pressed && buttonWasPressed) {          // Flanke: losgelassen
    buttonWasPressed = false;
    const unsigned long held = millis() - buttonPressedAt;
    if (!buttonHoldHandled && held >= BUTTON_DEBOUNCE_MS && held < CANCEL_HOLD_MS) {
      onButtonShortPress();
    }
  }
}

// ====================================================================
// APP-BEFEHLE (BLE) + SERIELLE TESTBEFEHLE
// ====================================================================
void handleAppCommand(const char *cmd) {
  Serial.print("[App->BLE] ");
  Serial.println(cmd);

  if (strcmp(cmd, "CANCEL") == 0) {
    if (state == State::ALARM_COUNTDOWN) {
      cancelAlarm("app");
    } else if (state == State::ALARM_SENT) {
      sendToApp("CANCEL:APP");
      resetToMonitoring("App-Befehl CANCEL");
    }
  } else if (strcmp(cmd, "RESET") == 0) {
    resetToMonitoring("App-Befehl RESET");
  } else if (strcmp(cmd, "PING") == 0) {
    sendToApp("PONG");
  } else if (strcmp(cmd, "READY") == 0) {
    Serial.println("[BLE] App meldet READY. Sende aktuellen Status...");
    sendCurrentState();
  }
}

void pollBleRx() {
  while (bleuart.available()) {
    const char c = (char)bleuart.read();
    if (c == '\n' || c == '\r') {
      if (bleRxLen > 0) {
        bleRxBuf[bleRxLen] = '\0';
        handleAppCommand(bleRxBuf);
        bleRxLen = 0;
      }
    } else if (bleRxLen < sizeof(bleRxBuf) - 1) {
      bleRxBuf[bleRxLen++] = c;
    }
  }
}

void handleSerialCommands() {
  while (Serial.available() > 0) {
    const char c = Serial.read();
    if (c == 'r' || c == 'R') {                // Testhilfe wie im Testcode
      resetToMonitoring("Serial 'r'");
    }
  }
}

// ====================================================================
// FALLERKENNUNG (Logik unveraendert aus dem verifizierten Testcode)
// ====================================================================
void readAndEvaluateSensor() {
  const ImuSample s = readImu();

  const bool strongImpact = s.accelMagnitudeG >= FALL_THRESHOLD_G;

  // Freifall-Merker - auch waehrend eines laufenden Pruef-Fensters aktiv,
  // damit ein echter Sturz mitten im Fenster nicht verschluckt wird.
  if (s.accelMagnitudeG <= FREEFALL_THRESHOLD_G) {
    if (!freefallDetected) {
      Serial.println("[FALL CHECK] Freier Fall erkannt. Warte auf Aufprall...");
    }
    freefallDetected = true;
    freefallAt = millis();
  }

  if (freefallDetected && millis() - freefallAt > FREEFALL_WINDOW_MS) {
    freefallDetected = false;
  }

  // Nach freiem Fall reicht ein moderater Aufprall (weiche Landung).
  const bool impactAfterFreefall =
    freefallDetected &&
    (s.accelMagnitudeG >= FREEFALL_IMPACT_THRESHOLD_G) &&
    (millis() - freefallAt <= FREEFALL_WINDOW_MS);

  if (state == State::MONITORING && (impactAfterFreefall || strongImpact)) {
    freefallDetected = false;
    state = State::VERIFYING_INACTIVITY;
    stateStartedAt = millis();
    varianceSum = 0.0f;
    gyroSum = 0.0f;
    varianceSamples = 0;

    Serial.print("[FALL CHECK] Impact erkannt: a=");
    Serial.print(s.accelMagnitudeG, 2);
    Serial.print(" g, gyro=");
    Serial.print(s.gyroMagnitudeDps, 1);
    Serial.println(" dps. Pruefe 2.5 s Reglosigkeit...");
    return;
  }

  // Fix aus Test 4: Neuer Impact WAEHREND des Pruef-Fensters startet das
  // Fenster neu - sonst verschluckt ein Gesten-Fenster einen echten Sturz.
  if (state == State::VERIFYING_INACTIVITY && (impactAfterFreefall || strongImpact)) {
    freefallDetected = false;
    stateStartedAt = millis();
    varianceSum = 0.0f;
    gyroSum = 0.0f;
    varianceSamples = 0;

    Serial.print("[FALL CHECK] Neuer Impact im Pruef-Fenster (a=");
    Serial.print(s.accelMagnitudeG, 2);
    Serial.println(" g). Fenster neu gestartet.");
  }

  // Reglosigkeits-Check nach dem Aufprall.
  if (state == State::VERIFYING_INACTIVITY) {
    // Erste 500 ms (Aufprall + Nachschwingen) nicht mitteln.
    if (millis() - stateStartedAt >= VARIANCE_SKIP_MS) {
      varianceSum += fabs(s.accelMagnitudeG - 1.0f);
      gyroSum += s.gyroMagnitudeDps;
      varianceSamples++;
    }

    if (millis() - stateStartedAt >= MONITOR_WINDOW_MS) {
      const float averageVariance =
        (varianceSamples > 0) ? (varianceSum / varianceSamples) : 0.0f;
      const float averageGyro =
        (varianceSamples > 0) ? (gyroSum / varianceSamples) : 0.0f;

      Serial.print("[FALL CHECK] Mittel |a-1g| = ");
      Serial.print(averageVariance, 3);
      Serial.print(" g, Mittel Gyro = ");
      Serial.print(averageGyro, 1);
      Serial.println(" dps.");

      // BEIDE Kriterien noetig: Accel-Mittel kann Gehen nicht von Liegen
      // unterscheiden (Test 6), der Gyro schon.
      if (averageVariance < INACTIVITY_VARIANCE_G && averageGyro < INACTIVITY_GYRO_DPS) {
        startAlarmCountdown(true, "Impact/Freifall + anhaltende Reglosigkeit");
      } else {
        Serial.println("[FALL CHECK] Zu viel Bewegung. Sturz verworfen.");
        state = State::MONITORING;
      }
    }
  }
}

// Im Countdown: Auto-Abbruch ueber 1-s-Block-Mittelwerte - aber NUR wenn der
// Ausloeser ein Sturz war. Ein manueller SOS darf nicht durch die eigene
// Bewegung beim Druecken abgebrochen werden.
void checkStandUpDuringCountdown() {
  if (!countdownTriggeredByFall) return;

  const ImuSample s = readImu();

  standupAccSum += fabs(s.accelMagnitudeG - 1.0f);
  standupGyroSum += s.gyroMagnitudeDps;
  standupSamples++;

  if (millis() - standupBlockStart >= STANDUP_BLOCK_MS && standupSamples > 0) {
    const float avgAcc = standupAccSum / standupSamples;
    const float avgGyro = standupGyroSum / standupSamples;

    standupBlockStart = millis();
    standupAccSum = 0.0f;
    standupGyroSum = 0.0f;
    standupSamples = 0;

    if (avgAcc >= STANDUP_MOVEMENT_G || avgGyro >= STANDUP_GYRO_DPS) {
      Serial.print("[ALARM] Bewegungs-Block: |a-1g|=");
      Serial.print(avgAcc, 3);
      Serial.print(" g, gyro=");
      Serial.print(avgGyro, 1);
      Serial.println(" dps -> Person ist aufgestanden.");
      cancelAlarm("movement");
    }
  }
}

// ====================================================================
// SETUP / LOOP
// ====================================================================
void setup() {
  pinMode(STATUS_LED_PIN, OUTPUT);
  pinMode(LED_BLUE, OUTPUT);
  digitalWrite(LED_BLUE, HIGH);              // aus (active-low)
  setStatusLed(false);

  pinMode(PIN_LED_EXT, OUTPUT);
  digitalWrite(PIN_LED_EXT, LOW);
  pinMode(PIN_BUZZER, OUTPUT);
  digitalWrite(PIN_BUZZER, LOW);
  if (ENABLE_VIBRATION) {
    pinMode(PIN_VIB, OUTPUT);
    digitalWrite(PIN_VIB, LOW);
  }
  pinMode(PIN_BUTTON, INPUT_PULLUP);

  Serial.begin(115200);
  const unsigned long serialWaitStart = millis();
  while (!Serial && millis() - serialWaitStart < 5000) {
    delay(10);                               // im Akkubetrieb nicht ewig warten
  }

  Serial.println();
  Serial.println("[BOOT] SOS Bracelet - finale Firmware startet...");

#ifdef PIN_LSM6DS3TR_C_POWER
  pinMode(PIN_LSM6DS3TR_C_POWER, OUTPUT);
  digitalWrite(PIN_LSM6DS3TR_C_POWER, HIGH);
  delay(300);
#endif

  if (myIMU.begin() != 0) {
    Serial.println("[BOOT][ERROR] IMU nicht gefunden! Board = XIAO nRF52840 SENSE gewaehlt?");
    while (1) {                              // ohne IMU kein sicherer Betrieb
      setStatusLed(true);
      delay(150);
      setStatusLed(false);
      delay(150);
    }
  }
  Serial.println("[BOOT] LSM6DS3 IMU OK.");

  calibrateGyroBias();
  setupBle();

  Serial.println("[READY] Ueberwachung laeuft.");
  Serial.println("[READY] Kurzer Tastendruck = manueller SOS. 3 s halten = Abbruch.");

  state = State::MONITORING;
  stateStartedAt = millis();
  lastSensorReadAt = millis();
}

void loop() {
  handleSerialCommands();
  pollBleRx();
  updateButton();
  updateWarningOutputs();

  // BLE-Status auf der blauen Onboard-LED: an = App verbunden.
  digitalWrite(LED_BLUE, appConnected ? LOW : HIGH);

  if (millis() - lastSensorReadAt >= SENSOR_INTERVAL_MS) {
    lastSensorReadAt = millis();

    if (state == State::MONITORING || state == State::VERIFYING_INACTIVITY) {
      readAndEvaluateSensor();
    } else if (state == State::ALARM_COUNTDOWN) {
      checkStandUpDuringCountdown();

      if (millis() - stateStartedAt >= CANCEL_WINDOW_MS) {
        alarmCountdownExpired();
      }
    }
  }
}
