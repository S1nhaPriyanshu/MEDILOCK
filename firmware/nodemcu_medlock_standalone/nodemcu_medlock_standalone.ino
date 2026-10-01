/*
 * ==============================================================================
 * MEDILOCK — Standalone Smart Pill Box Controller Firmware (ESP-12E / ESP8266)
 * Developed by Team Alpha (Priyanshu Sinha, Raghwan Anwid, Rudrax Bhatt, Ankit Kumar)
 * 
 * Verified Soldered NodeMCU ESP-12E Pin Mapping:
 * - OLED SDA:         NodeMCU D2 (GPIO 4)  | VCC: 3V3 | GND: GND
 * - RTC DS3231 SDA:   NodeMCU D2 (GPIO 4)  | VCC: 3V3 | GND: GND
 * - OLED SCL:         NodeMCU D1 (GPIO 5)  | VCC: 3V3 | GND: GND
 * - RTC DS3231 SCL:   NodeMCU D1 (GPIO 5)  | VCC: 3V3 | GND: GND
 * - Buzzer Signal:    NodeMCU D0 (GPIO 16) | GND: GND (Silent on boot, alert only)
 * - Section 1 LED (+):NodeMCU D5 (GPIO 14) through 220 ohm resistor | Short leg: GND
 * - Section 2 LED (+):NodeMCU D6 (GPIO 12) through 220 ohm resistor | Short leg: GND
 * - Section 3 LED (+):NodeMCU D7 (GPIO 13) through 220 ohm resistor | Short leg: GND
 * - Section 4 LED (+):NodeMCU D8 (GPIO 15) through 220 ohm resistor | Short leg: GND
 * 
 * Key Features & Fixes:
 * - Buzzer Silencing on Boot: D0 explicitly forced LOW at boot; only pulses during active alerts.
 * - Strict 1-to-1 Box LED Isolation: Activating Section 2 strictly forces Sections 1, 3, 4 OFF.
 * - DS3231 RTC Battery Loss Function: Detects coin-cell power loss, preserves time, flags sync.
 * - Dual-Compatibility REST API + Web Dashboard on Port 80 (Phone App & Browser).
 * - Automatic Wi-Fi AP: "SmartPillBox" (Password: "PillBox123", IP: 192.168.4.1).
 * ==============================================================================
 */

#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>
#include <ESP8266mDNS.h>
#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
#include <RTClib.h>
#include <EEPROM.h>
#include <ArduinoJson.h>

// --- Hardware Pin Definitions (Verified Soldered NodeMCU ESP-12E) ---
#define PIN_I2C_SDA      4   // NodeMCU D2 -> OLED SDA & RTC DS3231 SDA
#define PIN_I2C_SCL      5   // NodeMCU D1 -> OLED SCL & RTC DS3231 SCL
#define PIN_BUZZER       16  // NodeMCU D0 -> Active Buzzer Signal (GND to GND)
#define PIN_LED_BOX1     14  // NodeMCU D5 -> Section 1 LED (220 ohm to anode, cathode to GND)
#define PIN_LED_BOX2     12  // NodeMCU D6 -> Section 2 LED (220 ohm to anode, cathode to GND)
#define PIN_LED_BOX3     13  // NodeMCU D7 -> Section 3 LED (220 ohm to anode, cathode to GND)
#define PIN_LED_BOX4     15  // NodeMCU D8 -> Section 4 LED (220 ohm to anode, cathode to GND)

// Set to true if buzzer sounds on HIGH, false if active-low module (PNP transistor)
#define BUZZER_ACTIVE_HIGH true

// --- OLED Display Configuration ---
#define SCREEN_WIDTH     128
#define SCREEN_HEIGHT    64
#define OLED_RESET       -1
#define OLED_I2C_ADDRESS 0x3C
Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, OLED_RESET);

// --- Real-Time Clock & Power Loss Tracking ---
RTC_DS3231 rtc;
bool rtcAvailable = false;
bool rtcLostPowerDetected = false;
unsigned long syncedEpoch = 0;
unsigned long syncedMillis = 0;
bool timeIsSynced = false;

// --- Wi-Fi & Web Server Configuration ---
const char* AP_SSID = "SmartPillBox";
const char* AP_PASS = "PillBox123";
ESP8266WebServer server(80);

// --- EEPROM Settings for Pairing ---
#define EEPROM_SIZE        64
#define EEPROM_MAGIC_BYTE  0x5A
#define EEPROM_MAGIC_ADDR  0
#define EEPROM_TOKEN_ADDR  1
#define MAX_TOKEN_LEN      32
char pairedToken[MAX_TOKEN_LEN + 1] = "PillBox123";
bool isDevicePaired = false;

// --- Alert State Machine ---
bool alertActive = false;
int activeCompartment = 0;
String activeMedicine = "";
String activeDosage = "";
unsigned long lastBlinkTime = 0;
bool blinkState = false;
unsigned long lastDisplayUpdate = 0;
unsigned long lastRtcCheck = 0;
// Alert auto-timeout and latch variables (Prevents infinite buzzing and rapid re-triggers)
unsigned long alertStartTime = 0;
const unsigned long ALERT_MAX_DURATION_MS = 60000; // 60 seconds auto-silence timeout
int lastTriggeredMinute = -1;

String customNoticeText = "";
unsigned long customNoticeUntil = 0;

// --- Scheduled Medicine Alarms (Stored locally on ESP) ---
struct DoseAlarm {
  bool enabled;
  uint8_t hour;
  uint8_t minute;
  int compartment;
  char medicine[20];
  char dosage[12];
};
DoseAlarm alarms[4] = {
  {false, 9, 0, 1, "Morning Med", "1 Tab"},
  {false, 14, 0, 2, "Noon Med", "1 Tab"},
  {false, 19, 0, 3, "Evening Med", "1 Tab"},
  {false, 21, 0, 4, "Night Med", "1 Tab"}
};

// Function prototypes
void setupHardwarePins();
void initDisplayAndRtc();
void initEeprom();
void setupWiFiAndServer();
void updateOledDashboard();
void handleAlertPulse();
void checkScheduledDoses();
void setBuzzer(bool on);
void setCompartmentLed(int comp, bool state);
void turnOffAllLeds();

// REST Handlers
void handleRootWebpage();
void handleApiPair();
void handleApiStatus();
void handleApiAlertTrigger();
void handleApiAlertStop();
void handleApiReminder();
void handleApiRtcSync();
void handleApiTestLed();
void handleApiBuzz();
void handleApiDisplay();

void setup() {
  Serial.begin(115200);
  Serial.println("\n\n========================================");
  Serial.println("  MEDILOCK Smart Pill Box Booting...   ");
  Serial.println("========================================");

  setupHardwarePins();

  // --- I2C Bus Scan (diagnose OLED/RTC connectivity) ---
  Serial.println("[I2C] Scanning bus for devices...");
  int deviceCount = 0;
  for (byte addr = 1; addr < 127; addr++) {
    Wire.beginTransmission(addr);
    if (Wire.endTransmission() == 0) {
      Serial.printf("[I2C] Device found at 0x%02X", addr);
      if (addr == 0x3C || addr == 0x3D) Serial.print(" (SSD1306 OLED)");
      if (addr == 0x68) Serial.print(" (DS3231 RTC)");
      Serial.println();
      deviceCount++;
    }
  }
  Serial.printf("[I2C] Scan complete: %d device(s) found.\n", deviceCount);

  initDisplayAndRtc();
  initEeprom();

  // --- Boot LED Self-Test: Light each LED sequentially ---
  Serial.println("[BOOT] LED self-test: cycling Box 1→2→3→4...");
  for (int box = 1; box <= 4; box++) {
    setCompartmentLed(box, true);
    delay(250);
    turnOffAllLeds();
    delay(50);
  }
  Serial.println("[BOOT] LED self-test complete.");

  setupWiFiAndServer();

  Serial.println("[BOOT] System initialization complete. Ready for app sync.");
}

void loop() {
  server.handleClient();
  MDNS.update();

  // Run non-blocking alert audio/visual pulsing if active
  if (alertActive) {
    handleAlertPulse();
  }

  // Periodic RTC Schedule Check (Every 1 second)
  if (millis() - lastRtcCheck > 1000) {
    lastRtcCheck = millis();
    checkScheduledDoses();
  }

  // Update OLED display periodically (Every 500ms)
  if (millis() - lastDisplayUpdate > 500) {
    lastDisplayUpdate = millis();
    updateOledDashboard();
  }

  yield(); // Keep ESP8266 Wi-Fi background task alive and prevent overheating
}

// -----------------------------------------------------------------------------
// Hardware Setup
// -----------------------------------------------------------------------------
void setBuzzer(bool on) {
  if (BUZZER_ACTIVE_HIGH) {
    digitalWrite(PIN_BUZZER, on ? HIGH : LOW);
  } else {
    digitalWrite(PIN_BUZZER, on ? LOW : HIGH);
  }
}

void setupHardwarePins() {
  // CRITICAL HARDWARE FIX: Pre-write LOW before setting OUTPUT to eliminate boot floating/glitch pulse on GPIO16
  digitalWrite(PIN_BUZZER, LOW);
  pinMode(PIN_BUZZER, OUTPUT);
  setBuzzer(false); // GUARANTEED SILENT AT BOOT!

  pinMode(PIN_LED_BOX1, OUTPUT);
  pinMode(PIN_LED_BOX2, OUTPUT);
  pinMode(PIN_LED_BOX3, OUTPUT);
  pinMode(PIN_LED_BOX4, OUTPUT);
  turnOffAllLeds(); // All LEDs OFF at boot

  // Initialize I2C Bus on GPIO 4 (SDA) and GPIO 5 (SCL)
  Wire.begin(PIN_I2C_SDA, PIN_I2C_SCL);
  Wire.setClock(100000); // 100kHz I2C — reliable for SSD1306 + DS3231 on same bus
  Serial.printf("[I2C] Bus initialized: SDA=GPIO%d, SCL=GPIO%d @ 100kHz\n", PIN_I2C_SDA, PIN_I2C_SCL);
}

void initDisplayAndRtc() {
  // Initialize OLED Display
  if (!display.begin(SSD1306_SWITCHCAPVCC, OLED_I2C_ADDRESS)) {
    Serial.println("[WARN] SSD1306 OLED initialization failed at 0x3C!");
  } else {
    Serial.println("[OK] SSD1306 OLED Initialized.");
    display.clearDisplay();
    display.setTextColor(SSD1306_WHITE);
    display.setTextSize(1);
    display.setCursor(18, 12);
    display.println("MEDILOCK SYSTEM");
    display.setCursor(24, 30);
    display.println("Team Alpha");
    display.setCursor(12, 46);
    display.println("Starting Wi-Fi...");
    display.display();
  }

  // Initialize DS3231 RTC with Power Loss Check
  if (!rtc.begin()) {
    Serial.println("[WARN] DS3231 RTC not detected!");
    rtcAvailable = false;
    rtcLostPowerDetected = true;
  } else {
    Serial.println("[OK] DS3231 RTC Initialized.");
    rtcAvailable = true;

    // Power Loss Detection: Check if coin battery kept oscillator running
    if (rtc.lostPower()) {
      Serial.println("[RTC ERROR] RTC lost battery power! Time needs phone sync.");
      rtcLostPowerDetected = true;
      // Set compile-time as safe fallback
      rtc.adjust(DateTime(F(__DATE__), F(__TIME__)));
    } else {
      DateTime now = rtc.now();
      Serial.printf("[RTC OK] Coin-cell preserved time: %04d-%02d-%02d %02d:%02d:%02d\n",
        now.year(), now.month(), now.day(), now.hour(), now.minute(), now.second());
      rtcLostPowerDetected = false;
    }
  }
}

void initEeprom() {
  EEPROM.begin(EEPROM_SIZE);
  if (EEPROM.read(EEPROM_MAGIC_ADDR) == EEPROM_MAGIC_BYTE) {
    for (int i = 0; i < MAX_TOKEN_LEN; i++) {
      pairedToken[i] = EEPROM.read(EEPROM_TOKEN_ADDR + i);
    }
    pairedToken[MAX_TOKEN_LEN] = '\0';
    isDevicePaired = true;
    Serial.println("[OK] Loaded paired token from EEPROM: " + String(pairedToken));
  } else {
    Serial.println("[INFO] No paired token found in EEPROM. Defaulting to PillBox123.");
    strcpy(pairedToken, "PillBox123");
    isDevicePaired = false;
  }
}

// -----------------------------------------------------------------------------
// Wi-Fi & WebServer Setup
// -----------------------------------------------------------------------------
void setupWiFiAndServer() {
  WiFi.mode(WIFI_AP_STA);
  WiFi.softAP(AP_SSID, AP_PASS);

  IPAddress myIP = WiFi.softAPIP();
  Serial.print("[WIFI] SoftAP Active: ");
  Serial.print(AP_SSID);
  Serial.print(" | IP: ");
  Serial.println(myIP);

  // Setup mDNS responder (http://medlock-box.local)
  if (MDNS.begin("medlock-box")) {
    Serial.println("[MDNS] Responder started: http://medlock-box.local");
    MDNS.addService("http", "tcp", 80);
  }

  // Web Dashboard & Browser Endpoints
  server.on("/", HTTP_GET, handleRootWebpage);
  server.on("/api/state", HTTP_GET, handleApiStatus);
  server.on("/api/buzz", HTTP_POST, handleApiBuzz);
  server.on("/api/time", HTTP_POST, handleApiRtcSync);
  server.on("/sync", HTTP_GET, handleApiRtcSync);
  server.on("/api/stop", HTTP_POST, handleApiAlertStop);
  server.on("/stopalarm", HTTP_GET, handleApiAlertStop);

  // App REST Endpoints
  server.on("/api/pair", HTTP_POST, handleApiPair);
  server.on("/api/status", HTTP_GET, handleApiStatus);
  server.on("/status", HTTP_GET, handleApiStatus);
  server.on("/api/alert/trigger", HTTP_POST, handleApiAlertTrigger);
  server.on("/api/reminder", HTTP_POST, handleApiReminder);
  server.on("/reminder", HTTP_POST, handleApiReminder);
  server.on("/api/alert/stop", HTTP_POST, handleApiAlertStop);
  server.on("/stop-alarm", HTTP_POST, handleApiAlertStop);
  server.on("/api/rtc/sync", HTTP_POST, handleApiRtcSync);
  server.on("/api/time/sync", HTTP_POST, handleApiRtcSync);
  server.on("/sync-time", HTTP_POST, handleApiRtcSync);
  server.on("/api/test/led", HTTP_POST, handleApiTestLed);
  server.on("/test-led", HTTP_POST, handleApiTestLed);
  server.on("/display", HTTP_POST, handleApiDisplay);

  server.begin();
  Serial.println("[HTTP] REST Server listening on port 80.");
}

// -----------------------------------------------------------------------------
// REST API Handlers
// -----------------------------------------------------------------------------
void handleRootWebpage() {
  static const char html[] PROGMEM = "<!doctype html><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
    "<style>body{font:17px Arial;background:#101b17;color:#e9f6ef;padding:18px}.card{background:#1c2d26;padding:15px;border-radius:12px;margin:12px 0}button,input,select{font:inherit;padding:10px;margin:4px;border-radius:8px;border:0}button{background:#84e8bb;color:#003824;font-weight:bold}</style>"
    "<h2>MEDILOCK Smart Pill Box</h2>"
    "<div class=\"card\"><b id=\"clock\">Loading...</b><br><button onclick=\"post('/api/time',{epoch:Math.floor(Date.now()/1000)})\">SYNC TIME FROM PHONE</button><button onclick=\"post('/api/buzz',{})\">TEST BUZZER</button></div>"
    "<div class=\"card\">Compartment <select id=\"section\"><option value=\"1\">Box 1 (D5)</option><option value=\"2\">Box 2 (D6)</option><option value=\"3\">Box 3 (D7)</option><option value=\"4\">Box 4 (D8)</option></select><button onclick=\"post('/api/test/led',{compartment:section.value})\">TEST COMPARTMENT LED</button><button onclick=\"post('/api/alert/trigger',{compartment:section.value,medicine:'Test Dose',dosage:'1 Tab'})\">TRIGGER ALERT</button><button onclick=\"post('/api/stop',{})\">STOP ALARM</button></div>"
    "<div class=\"card\"><p>Wi-Fi: <b>SmartPillBox</b> | IP: <b>192.168.4.1</b></p><p>RTC Clock: <span id=\"rtcStatus\">Checking...</span></p></div>"
    "<script>async function post(u,d){await fetch(u,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(d)});load()}"
    "async function load(){let x=await (await fetch('/api/status')).json();document.getElementById('clock').textContent=x.rtc_time+(x.alert_active?' - ALARM BOX '+x.active_box:'');document.getElementById('rtcStatus').textContent=x.rtc_power_loss?'SYNC NEEDED':'OK (Battery Backed)';}"
    "load();setInterval(load,1000)</script>";
  server.send(200, "text/html", html);
}

void handleApiPair() {
  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    StaticJsonDocument<256> doc;
    DeserializationError error = deserializeJson(doc, body);
    if (!error) {
      const char* token = doc["token"];
      if (token != nullptr && strlen(token) >= 6) {
        strncpy(pairedToken, token, MAX_TOKEN_LEN);
        pairedToken[MAX_TOKEN_LEN] = '\0';

        EEPROM.write(EEPROM_MAGIC_ADDR, EEPROM_MAGIC_BYTE);
        for (int i = 0; i < MAX_TOKEN_LEN; i++) {
          EEPROM.write(EEPROM_TOKEN_ADDR + i, pairedToken[i]);
        }
        EEPROM.commit();
        isDevicePaired = true;

        Serial.println("[PAIR] Device paired with token: " + String(pairedToken));
        server.send(200, "application/json", "{\"status\":\"PAIRED_OK\",\"box\":\"MEDILOCK_BOX_01\"}");
        return;
      }
    }
  }
  server.send(400, "application/json", "{\"status\":\"ERROR\",\"message\":\"Invalid pairing payload\"}");
}

void handleApiStatus() {
  StaticJsonDocument<384> doc;
  doc["status"] = "ONLINE";
  doc["device"] = "MEDILOCK Box";
  doc["connected"] = true;
  doc["paired"] = isDevicePaired;
  doc["alert_active"] = alertActive;
  doc["active_box"] = activeCompartment;
  doc["rtc_power_loss"] = rtcLostPowerDetected;

  if (rtcAvailable) {
    DateTime now = rtc.now();
    char buf[20];
    snprintf(buf, sizeof(buf), "%04d-%02d-%02d %02d:%02d:%02d", now.year(), now.month(), now.day(), now.hour(), now.minute(), now.second());
    doc["rtc_time"] = buf;
    doc["time"] = buf;
    doc["epoch"] = now.unixtime();
  } else {
    doc["rtc_time"] = "UNAVAILABLE";
    doc["time"] = "12:00:00";
    doc["epoch"] = 0;
  }

  JsonArray alarmArr = doc.createNestedArray("alarms");
  for (int i = 0; i < 4; i++) {
    JsonObject a = alarmArr.createNestedObject();
    a["enabled"] = alarms[i].enabled;
    char tbuf[8];
    snprintf(tbuf, sizeof(tbuf), "%02d:%02d", alarms[i].hour, alarms[i].minute);
    a["time"] = tbuf;
    a["compartment"] = alarms[i].compartment;
  }

  String response;
  serializeJson(doc, response);
  server.send(200, "application/json", response);
}

void handleApiAlertTrigger() {
  int comp = 1;
  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    Serial.println("[ALERT] Raw JSON body: " + body);
    StaticJsonDocument<256> doc;
    DeserializationError err = deserializeJson(doc, body);
    if (err) {
      Serial.printf("[ALERT] JSON parse error: %s\n", err.c_str());
    }

    // CRITICAL: ArduinoJson v7 breaks chained | operator with JsonVariant operands.
    // Must use explicit .isNull() checks and .as<int>() extraction.
    if (!doc["compartment"].isNull()) {
      comp = doc["compartment"].as<int>();
    } else if (!doc["section"].isNull()) {
      comp = doc["section"].as<int>();
    } else if (!doc["box_id"].isNull()) {
      comp = doc["box_id"].as<int>();
    }

    const char* med = doc["medicine"];
    activeMedicine = (med != nullptr) ? String(med) : "Medicine";
    const char* dos = doc["dosage"];
    activeDosage = (dos != nullptr) ? String(dos) : "1 Dose";
  }

  if (comp < 1 || comp > 4) comp = 1; // Safety clamp
  activeCompartment = comp;
  alertActive = true;
  alertStartTime = millis();

  Serial.printf("[ALERT] Triggered for Box %d: %s (%s)\n", comp, activeMedicine.c_str(), activeDosage.c_str());
  server.send(200, "application/json", "{\"status\":\"ALERT_ACTIVE\",\"compartment\":" + String(comp) + "}");
}

void handleApiAlertStop() {
  alertActive = false;
  activeCompartment = 0;
  setBuzzer(false); // Turn off buzzer immediately
  turnOffAllLeds(); // Turn off all LEDs

  Serial.println("[ALERT] Alert stopped / Pill taken.");
  server.send(200, "application/json", "{\"status\":\"ALERT_STOPPED\"}");
}

// Configures alarm schedule on the smart pill box when user saves a reminder in app
void handleApiReminder() {
  if (!server.hasArg("plain")) {
    server.send(400, "application/json", "{\"status\":\"ERROR\",\"message\":\"No body\"}");
    return;
  }

  String body = server.arg("plain");
  Serial.println("[REMINDER] Received reminder config: " + body);
  StaticJsonDocument<384> doc;
  DeserializationError err = deserializeJson(doc, body);
  if (err) {
    Serial.printf("[REMINDER] JSON parse error: %s\n", err.c_str());
    server.send(400, "application/json", "{\"status\":\"ERROR\",\"message\":\"JSON parse error\"}");
    return;
  }

  int comp = 1;
  if (!doc["compartment"].isNull()) {
    comp = doc["compartment"].as<int>();
  } else if (!doc["section"].isNull()) {
    comp = doc["section"].as<int>();
  }
  if (comp < 1 || comp > 4) comp = 1;

  String medStr = doc["medicine"].isNull() ? "Medicine" : doc["medicine"].as<String>();
  String dosStr = doc["dosage"].isNull() ? "1 Dose" : doc["dosage"].as<String>();
  String timeStr = doc["time"].isNull() ? "" : doc["time"].as<String>();

  int parsedHour = 9;
  int parsedMinute = 0;
  if (timeStr.length() >= 4) {
    int colonIdx = timeStr.indexOf(':');
    if (colonIdx > 0) {
      parsedHour = timeStr.substring(0, colonIdx).toInt();
      parsedMinute = timeStr.substring(colonIdx + 1).toInt();
    }
  }

  int idx = comp - 1;
  alarms[idx].enabled = true;
  alarms[idx].hour = parsedHour;
  alarms[idx].minute = parsedMinute;
  alarms[idx].compartment = comp;
  strncpy(alarms[idx].medicine, medStr.c_str(), sizeof(alarms[idx].medicine) - 1);
  alarms[idx].medicine[sizeof(alarms[idx].medicine) - 1] = '\0';
  strncpy(alarms[idx].dosage, dosStr.c_str(), sizeof(alarms[idx].dosage) - 1);
  alarms[idx].dosage[sizeof(alarms[idx].dosage) - 1] = '\0';

  Serial.printf("[REMINDER] Set Box %d alarm at %02d:%02d: %s (%s)\n",
                comp, parsedHour, parsedMinute, alarms[idx].medicine, alarms[idx].dosage);

  server.send(200, "application/json", "{\"status\":\"REMINDER_SAVED\",\"compartment\":" + String(comp) + ",\"time\":\"" + timeStr + "\"}");
}

void handleApiRtcSync() {
  long epoch = 0;
  int parsedHour = -1, parsedMin = -1, parsedSec = -1;
  int parsedYear = 2026, parsedMonth = 9, parsedDay = 25;

  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    Serial.println("[RTC] Raw JSON body: " + body);
    StaticJsonDocument<384> doc;
    DeserializationError err = deserializeJson(doc, body);
    if (!err) {
      if (!doc["epoch"].isNull()) {
        epoch = doc["epoch"].as<long>();
      }
      if (!doc["datetime"].isNull()) {
        String dt = doc["datetime"].as<String>();
        // Format: "YYYY-MM-DD HH:MM:SS"
        if (dt.length() >= 19) {
          parsedYear = dt.substring(0, 4).toInt();
          parsedMonth = dt.substring(5, 7).toInt();
          parsedDay = dt.substring(8, 10).toInt();
          parsedHour = dt.substring(11, 13).toInt();
          parsedMin = dt.substring(14, 16).toInt();
          parsedSec = dt.substring(17, 19).toInt();
        }
      }
    }
    Serial.printf("[RTC] Parsed epoch: %ld, datetime: %02d:%02d:%02d\n", epoch, parsedHour, parsedMin, parsedSec);
  }
  if (epoch == 0 && server.hasArg("epoch")) {
    epoch = server.arg("epoch").toInt();
    Serial.printf("[RTC] Epoch from query param: %ld\n", epoch);
  }

  if (epoch > 1700000000 || parsedHour >= 0) {
    if (epoch > 1700000000) {
      syncedEpoch = epoch;
      syncedMillis = millis();
    }
    timeIsSynced = true;
    rtcLostPowerDetected = false;

    if (rtcAvailable) {
      if (parsedHour >= 0 && parsedYear >= 2024) {
        rtc.adjust(DateTime(parsedYear, parsedMonth, parsedDay, parsedHour, parsedMin, parsedSec));
      } else if (epoch > 1700000000) {
        rtc.adjust(DateTime((uint32_t)epoch));
      }
      DateTime now = rtc.now();
      Serial.printf("[RTC] Hardware RTC synced: %04d-%02d-%02d %02d:%02d:%02d\n",
                    now.year(), now.month(), now.day(), now.hour(), now.minute(), now.second());
    } else {
      Serial.printf("[RTC] Software Clock synced to epoch %ld\n", epoch);
    }

    // Dismiss any temporary notices and immediately refresh OLED
    customNoticeText = "";
    customNoticeUntil = 0;
    updateOledDashboard();

    server.send(200, "application/json", "{\"status\":\"RTC_SYNCED\",\"epoch\":" + String(epoch) + "}");
    return;
  }
  Serial.printf("[RTC] FAILED — invalid epoch: %ld\n", epoch);
  server.send(400, "application/json", "{\"status\":\"ERROR\",\"message\":\"Invalid epoch\"}");
}

void handleApiTestLed() {
  int comp = 1;
  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    Serial.println("[TEST] Raw JSON body: " + body);
    StaticJsonDocument<256> doc;
    DeserializationError err = deserializeJson(doc, body);
    if (err) {
      Serial.printf("[TEST] JSON parse error: %s\n", err.c_str());
    }

    // CRITICAL: ArduinoJson v7 — explicit extraction, no chained | operator
    if (!doc["compartment"].isNull()) {
      comp = doc["compartment"].as<int>();
    } else if (!doc["box_id"].isNull()) {
      comp = doc["box_id"].as<int>();
    } else if (!doc["section"].isNull()) {
      comp = doc["section"].as<int>();
    }
  }
  if (server.hasArg("compartment")) {
    comp = server.arg("compartment").toInt();
  }

  if (comp < 1 || comp > 4) comp = 1; // Safety clamp
  Serial.printf("[TEST] Testing Box %d LED ONLY (GPIO pin: %d)\n", comp,
    comp == 1 ? PIN_LED_BOX1 : comp == 2 ? PIN_LED_BOX2 : comp == 3 ? PIN_LED_BOX3 : PIN_LED_BOX4);
  setCompartmentLed(comp, true);  // Turns ON ONLY this box LED, forces others OFF
  setBuzzer(true); delay(150); setBuzzer(false); // Short friendly test beep
  delay(1500);
  turnOffAllLeds();

  server.send(200, "application/json", "{\"status\":\"TEST_COMPLETE\",\"compartment\":" + String(comp) + "}");
}

void handleApiBuzz() {
  Serial.println("[TEST] Buzzer Chirp Test");
  setBuzzer(true);
  delay(200);
  setBuzzer(false);
  server.send(200, "application/json", "{\"status\":\"BUZZER_TEST_OK\"}");
}

void handleApiDisplay() {
  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    StaticJsonDocument<128> doc;
    deserializeJson(doc, body);
    const char* txt = doc["text"] | "Notice";
    customNoticeText = String(txt);
    customNoticeUntil = millis() + 4000; // Display notice for 4 seconds then auto-restore dashboard
    updateOledDashboard();
  }
  server.send(200, "application/json", "{\"status\":\"DISPLAY_UPDATED\"}");
}

// -----------------------------------------------------------------------------
// Hardware Actuation Helpers (Strict 1-to-1 Box Mapping)
// -----------------------------------------------------------------------------
void setCompartmentLed(int comp, bool state) {
  // CRITICAL FIX: Turn off ALL LEDs first to guarantee only the target box turns on!
  turnOffAllLeds();
  if (!state) return;

  Serial.printf("[LED] Setting Box %d (comp=%d) to ON\n", comp, comp);
  switch (comp) {
    case 1: digitalWrite(PIN_LED_BOX1, HIGH); Serial.printf("[LED] GPIO%d (D5) -> HIGH\n", PIN_LED_BOX1); break;
    case 2: digitalWrite(PIN_LED_BOX2, HIGH); Serial.printf("[LED] GPIO%d (D6) -> HIGH\n", PIN_LED_BOX2); break;
    case 3: digitalWrite(PIN_LED_BOX3, HIGH); Serial.printf("[LED] GPIO%d (D7) -> HIGH\n", PIN_LED_BOX3); break;
    case 4: digitalWrite(PIN_LED_BOX4, HIGH); Serial.printf("[LED] GPIO%d (D8) -> HIGH\n", PIN_LED_BOX4); break;
    default: Serial.printf("[LED] ERROR: Invalid comp=%d, no LED set!\n", comp); break;
  }
}

void turnOffAllLeds() {
  digitalWrite(PIN_LED_BOX1, LOW);
  digitalWrite(PIN_LED_BOX2, LOW);
  digitalWrite(PIN_LED_BOX3, LOW);
  digitalWrite(PIN_LED_BOX4, LOW);
}

void handleAlertPulse() {
  unsigned long now = millis();

  // Automatic silence timeout: prevent infinite alarming/buzzing if device is left unattended
  if (now - alertStartTime > ALERT_MAX_DURATION_MS) {
    alertActive = false;
    activeCompartment = 0;
    setBuzzer(false);
    turnOffAllLeds();
    Serial.println("[ALERT] Auto-silence timeout reached (60s). Alert stopped.");
    return;
  }

  if (now - lastBlinkTime > 400) {
    lastBlinkTime = now;
    blinkState = !blinkState;

    // Pulse buzzer and ONLY the active compartment's LED
    setBuzzer(blinkState);
    setCompartmentLed(activeCompartment, blinkState);
  }
}

// Evaluates current clock against schedules to ring automatically on time
void checkScheduledDoses() {
  if (alertActive) return;

  int curHour = -1;
  int curMin = -1;
  int curSec = 0;

  if (rtcAvailable) {
    DateTime now = rtc.now();
    curHour = now.hour();
    curMin = now.minute();
    curSec = now.second();
  } else if (timeIsSynced) {
    unsigned long currentEpoch = syncedEpoch + ((millis() - syncedMillis) / 1000);
    curHour = (currentEpoch % 86400L) / 3600;
    curMin = (currentEpoch % 3600) / 60;
    curSec = currentEpoch % 60;
  }

  if (curHour < 0) return;

  // Reset minute latch when the minute changes
  if (curMin != lastTriggeredMinute) {
    // Minute has rolled over, ready for next scheduled event
  }

  for (int i = 0; i < 4; i++) {
    // Only trigger if enabled, time matches, within first 5 seconds of the minute, and not already triggered this minute
    if (alarms[i].enabled && curHour == alarms[i].hour && curMin == alarms[i].minute && curSec <= 5 && curMin != lastTriggeredMinute) {
      lastTriggeredMinute = curMin;
      activeCompartment = alarms[i].compartment;
      activeMedicine = String(alarms[i].medicine);
      activeDosage = String(alarms[i].dosage);
      alertActive = true;
      alertStartTime = millis();
      Serial.printf("[AUTO ALARM] Triggered for Box %d at %02d:%02d: %s (%s)\n",
                    activeCompartment, curHour, curMin, activeMedicine.c_str(), activeDosage.c_str());
      break;
    }
  }
}

// -----------------------------------------------------------------------------
// OLED Rendering Engine
// -----------------------------------------------------------------------------
void updateOledDashboard() {
  display.clearDisplay();
  display.setTextColor(SSD1306_WHITE);

  if (alertActive) {
    // High-Contrast Alert Screen
    display.setTextSize(1);
    display.setCursor(0, 0);
    display.print(">>> MEDICATION NOW <<<");

    display.setTextSize(2);
    display.setCursor(0, 14);
    display.printf("BOX #%d", activeCompartment);

    display.setTextSize(1);
    display.setCursor(0, 36);
    display.print(activeMedicine.substring(0, 20));

    display.setCursor(0, 48);
    display.printf("Dose: %s", activeDosage.substring(0, 14).c_str());

  } else if (customNoticeText.length() > 0 && millis() < customNoticeUntil) {
    // Transient Notice Overlay (auto-clears to dashboard after timeout)
    display.setTextSize(1);
    display.setCursor(0, 10);
    display.print("MEDILOCK NOTICE:");
    display.setTextSize(1);
    display.setCursor(0, 28);
    display.print(customNoticeText);
  } else {
    // Standby Dashboard
    display.setTextSize(1);
    display.setCursor(0, 0);
    display.print("MEDILOCK   ");
    display.print((timeIsSynced || !rtcLostPowerDetected) ? "[OK]" : "[SYNC REQ]");

    char timeStr[10] = "12:00:00";
    if (rtcAvailable) {
      DateTime now = rtc.now();
      snprintf(timeStr, sizeof(timeStr), "%02d:%02d:%02d", now.hour(), now.minute(), now.second());
    } else if (timeIsSynced) {
      unsigned long currentEpoch = syncedEpoch + ((millis() - syncedMillis) / 1000);
      int h = (currentEpoch % 86400L) / 3600;
      int m = (currentEpoch % 3600) / 60;
      int s = currentEpoch % 60;
      snprintf(timeStr, sizeof(timeStr), "%02d:%02d:%02d", h, m, s);
    }
    display.setTextSize(2);
    display.setCursor(16, 16);
    display.print(timeStr);

    display.setTextSize(1);
    display.setCursor(0, 40);
    display.print("WiFi: SmartPillBox");
    display.setCursor(0, 52);
    display.print("IP: 192.168.4.1");
  }

  display.display();
}
