/*
 * MEDI-LOCK SMART PILL BOX — ARDUINO UNO CONTROLLER FIRMWARE
 * Developed by Team Alpha (Tula's University, CSE 3rd Year)
 *
 * Hardware Components:
 * - Arduino Uno (Main Controller)
 * - DS3231 RTC (Real-Time Clock via I2C SDA/SCL)
 * - 16x2 I2C LCD Display (Address 0x27)
 * - 4 Compartment LEDs (Pins D2, D3, D4, D5)
 * - 4 Pushbuttons (Pins D6, D7, D8, D9 with internal pull-up)
 * - Piezo Buzzer (Pin D10)
 * - ESP8266 Wi-Fi Module (Serial TX/RX at 115200 baud)
 */

#include <Wire.h>
#include <LiquidCrystal_I2C.h>
#include <RTClib.h>

// --- Pin Definitions ---
const int LED_PINS[4]    = {2, 3, 4, 5};   // Compartments 1, 2, 3, 4
const int BUTTON_PINS[4] = {6, 7, 8, 9};   // Pushbuttons 1, 2, 3, 4
const int BUZZER_PIN     = 10;             // Piezo Buzzer

// --- Peripherals ---
LiquidCrystal_I2C lcd(0x27, 16, 2);
RTC_DS3231 rtc;

// --- State Variables ---
bool activeAlert = false;
int activeCompartment = 0; // 1-4, or 0 if idle
unsigned long lastBuzzerToggle = 0;
bool buzzerState = false;
unsigned long lastDebounceTime[4] = {0, 0, 0, 0};
int lastButtonState[4] = {HIGH, HIGH, HIGH, HIGH};

void setup() {
  Serial.begin(115200);
  Wire.begin();

  // Initialize LCD
  lcd.init();
  lcd.backlight();
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("MEDLOCK v1.0");
  lcd.setCursor(0, 1);
  lcd.print("Team Alpha CSE");

  // Initialize Pins
  for (int i = 0; i < 4; i++) {
    pinMode(LED_PINS[i], OUTPUT);
    digitalWrite(LED_PINS[i], LOW);
    pinMode(BUTTON_PINS[i], INPUT_PULLUP);
  }
  pinMode(BUZZER_PIN, OUTPUT);
  digitalWrite(BUZZER_PIN, LOW);

  // Initialize DS3231 RTC
  if (!rtc.begin()) {
    lcd.setCursor(0, 1);
    lcd.print("RTC Error!");
  } else {
    if (rtc.lostPower()) {
      rtc.adjust(DateTime(F(__DATE__), F(__TIME__)));
    }
  }

  delay(1500);
  showIdleScreen();
}

void loop() {
  // 1. Process incoming commands from ESP8266 / Android App
  if (Serial.available() > 0) {
    String cmd = Serial.readStringUntil('\n');
    cmd.trim();
    handleIncomingCommand(cmd);
  }

  // 2. Poll tactile pushbuttons for dose acknowledgment
  checkButtons();

  // 3. Modulate buzzer tone during active alert
  if (activeAlert) {
    unsigned long currentMillis = millis();
    if (currentMillis - lastBuzzerToggle >= 350) {
      lastBuzzerToggle = currentMillis;
      buzzerState = !buzzerState;
      digitalWrite(BUZZER_PIN, buzzerState ? HIGH : LOW);
    }
  }
}

void handleIncomingCommand(String cmd) {
  // Format: "ALERT:START:<comp>:<medName>:<dosage>"
  if (cmd.startsWith("ALERT:START:")) {
    int firstColon = cmd.indexOf(':', 12);
    int secondColon = cmd.indexOf(':', firstColon + 1);

    int comp = cmd.substring(12, firstColon).toInt();
    String medName = cmd.substring(firstColon + 1, secondColon);
    String dosage = cmd.substring(secondColon + 1);

    triggerDoseAlert(comp, medName, dosage);
  }
  // Format: "ALERT:STOP:<comp>"
  else if (cmd.startsWith("ALERT:STOP:")) {
    int comp = cmd.substring(11).toInt();
    stopDoseAlert(comp);
  }
  // Format: "RTC:SYNC:<epoch>"
  else if (cmd.startsWith("RTC:SYNC:")) {
    long epoch = cmd.substring(9).toInt();
    rtc.adjust(DateTime(epoch));
    Serial.println("ACK:RTC_SYNCED");
  }
}

void triggerDoseAlert(int comp, String medName, String dosage) {
  if (comp < 1 || comp > 4) return;

  activeAlert = true;
  activeCompartment = comp;

  // Turn on designated compartment LED
  digitalWrite(LED_PINS[comp - 1], HIGH);

  // Update LCD
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("BOX " + String(comp) + ": " + medName.substring(0, 10));
  lcd.setCursor(0, 1);
  lcd.print("TAKE " + dosage.substring(0, 11));

  Serial.println("ACK:ALERT_STARTED:" + String(comp));
}

void stopDoseAlert(int comp) {
  activeAlert = false;
  activeCompartment = 0;

  digitalWrite(BUZZER_PIN, LOW);
  for (int i = 0; i < 4; i++) {
    digitalWrite(LED_PINS[i], LOW);
  }

  showIdleScreen();
  Serial.println("ACK:ALERT_STOPPED:" + String(comp));
}

void checkButtons() {
  for (int i = 0; i < 4; i++) {
    int reading = digitalRead(BUTTON_PINS[i]);
    if (reading != lastButtonState[i]) {
      lastDebounceTime[i] = millis();
    }

    if ((millis() - lastDebounceTime[i]) > 50) {
      // Button is active LOW (pressed)
      if (reading == LOW && activeAlert && activeCompartment == (i + 1)) {
        // Physical acknowledgment confirmed
        acknowledgeDose(i + 1);
      }
    }
    lastButtonState[i] = reading;
  }
}

void acknowledgeDose(int comp) {
  stopDoseAlert(comp);

  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("DOSE ACKNOWLEDGED");
  lcd.setCursor(0, 1);
  lcd.print("THANK YOU!  :)");

  // Send event upstream to ESP8266
  Serial.println("EVENT:DOSE_TAKEN:" + String(comp));

  // Quick success chirp
  digitalWrite(BUZZER_PIN, HIGH);
  delay(150);
  digitalWrite(BUZZER_PIN, LOW);
  delay(100);
  digitalWrite(BUZZER_PIN, HIGH);
  delay(150);
  digitalWrite(BUZZER_PIN, LOW);

  delay(2000);
  showIdleScreen();
}

void showIdleScreen() {
  DateTime now = rtc.now();
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("MEDLOCK READY");

  char timeBuffer[16];
  snprintf(timeBuffer, sizeof(timeBuffer), "%02d:%02d:%02d", now.hour(), now.minute(), now.second());
  lcd.setCursor(0, 1);
  lcd.print("Time: ");
  lcd.print(timeBuffer);
}
