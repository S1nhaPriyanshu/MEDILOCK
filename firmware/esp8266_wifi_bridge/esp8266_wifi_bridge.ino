/*
 * MEDI-LOCK SMART PILL BOX — ESP8266 WI-FI BRIDGE FIRMWARE
 * Developed by Team Alpha (Tula's University, CSE 3rd Year)
 *
 * Responsibilities:
 * - Creates SoftAP "MEDLOCK_BOX_AP" or connects to local Home Wi-Fi
 * - Runs HTTP REST server for Android app communication
 * - Bridges commands over Hardware/Software Serial to Arduino Uno
 * - Pushes dose events to Firebase / Cloud backend
 */

#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>
#include <ArduinoJson.h>

const char* AP_SSID = "MEDLOCK_BOX_AP";
const char* AP_PASS = "ALPHA2026";

ESP8266WebServer server(80);

void setup() {
  Serial.begin(115200);

  // Setup Wi-Fi SoftAP mode
  WiFi.mode(WIFI_AP_STA);
  WiFi.softAP(AP_SSID, AP_PASS);

  // Configure REST API Endpoints
  server.on("/api/pair", HTTP_POST, handlePair);
  server.on("/api/alert/trigger", HTTP_POST, handleAlertTrigger);
  server.on("/api/alert/stop", HTTP_POST, handleAlertStop);
  server.on("/api/rtc/sync", HTTP_POST, handleRtcSync);

  server.begin();
}

void loop() {
  server.handleClient();

  // Listen for Arduino Uno events (e.g. "EVENT:DOSE_TAKEN:2")
  if (Serial.available() > 0) {
    String msg = Serial.readStringUntil('\n');
    msg.trim();
    if (msg.startsWith("EVENT:DOSE_TAKEN:")) {
      int comp = msg.substring(17).toInt();
      // Forward acknowledgment to cloud or broadcast
      pushEventToCloud(comp);
    }
  }
}

void handlePair() {
  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    StaticJsonDocument<256> doc;
    deserializeJson(doc, body);
    const char* token = doc["token"];

    if (token != nullptr && strlen(token) >= 6) {
      server.send(200, "application/json", "{\"status\":\"PAIRED_OK\"}");
      return;
    }
  }
  server.send(400, "application/json", "{\"status\":\"ERROR\",\"message\":\"Invalid token\"}");
}

void handleAlertTrigger() {
  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    StaticJsonDocument<256> doc;
    deserializeJson(doc, body);

    int comp = doc["compartment"] | 1;
    const char* med = doc["medicine"] | "Medicine";
    const char* dosage = doc["dosage"] | "";

    // Forward command to Arduino Uno
    Serial.println("ALERT:START:" + String(comp) + ":" + String(med) + ":" + String(dosage));

    server.send(200, "application/json", "{\"status\":\"ALERT_ACTIVE\"}");
  } else {
    server.send(400, "application/json", "{\"error\":\"Missing body\"}");
  }
}

void handleAlertStop() {
  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    StaticJsonDocument<128> doc;
    deserializeJson(doc, body);
    int comp = doc["compartment"] | 1;

    // Send stop command to Arduino Uno
    Serial.println("ALERT:STOP:" + String(comp));

    server.send(200, "application/json", "{\"status\":\"ALERT_STOPPED\"}");
  } else {
    server.send(400, "application/json", "{\"error\":\"Missing body\"}");
  }
}

void handleRtcSync() {
  if (server.hasArg("plain")) {
    String body = server.arg("plain");
    StaticJsonDocument<128> doc;
    deserializeJson(doc, body);
    long epoch = doc["epoch"] | 0;

    Serial.println("RTC:SYNC:" + String(epoch));
    server.send(200, "application/json", "{\"status\":\"RTC_SYNCED\"}");
  }
}

void pushEventToCloud(int compartment) {
  // In production, performs HTTPS POST to Firebase Firestore REST API
  // https://firestore.googleapis.com/v1/projects/.../documents/adherence_logs
}
