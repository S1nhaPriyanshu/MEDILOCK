# MEDLOCK Hardware Firmware & Circuit Architecture

Developed by **Team Alpha** (Tula's University, CSE 3rd Year)
- **Raghwan Anwid** & **Rudrax Bhatt**: Hardware Engineering & Wiring
- **Priyanshu Sinha**: Software Architecture & Serial Protocols
- **Ankit Kumar**: Design & Enclosure Planning

---

## 1. Hardware Bill of Materials (BOM)
| Component | Function | Interface / Pin |
|---|---|---|
| **Arduino Uno R3** | Master Microcontroller | Main Logic |
| **ESP8266 (ESP-01 / NodeMCU)** | Wi-Fi Bridge & Cloud REST API | Hardware Serial TX/RX (115200 baud) |
| **DS3231 RTC Module** | Accurate Offline Real-Time Clock | I2C (SDA -> A4, SCL -> A5) |
| **16x2 I2C LCD Display** | Medication name & dosage display | I2C (Address `0x27`) |
| **Compartment LEDs (4x)** | Visual indicator per pill compartment | Digital Pins D2, D3, D4, D5 (via 220Ω resistors) |
| **Pushbuttons (4x)** | Physical dose acknowledgment switches | Digital Pins D6, D7, D8, D9 (Internal Pull-Up) |
| **Piezo Buzzer (5V)** | Audible dose alert | Digital Pin D10 |
| **Power Supply** | 5V 2A DC Adapter / Battery | 5V Rail & Common Ground |

---

## 2. Serial Communication Protocol (ESP8266 <-> Arduino Uno)
- **Baud Rate**: `115200 bps`
- **Command Set**:
  - `ALERT:START:<comp>:<medicine>:<dosage>`: Activates compartment LED, begins pulsed buzzer alert, and writes medicine instructions to 16x2 LCD.
  - `ALERT:STOP:<comp>`: Turns off buzzer and compartment LED.
  - `RTC:SYNC:<epoch_seconds>`: Sets DS3231 hardware clock to epoch timestamp.
  - `EVENT:DOSE_TAKEN:<comp>`: Sent by Arduino to ESP8266 when patient presses the tactile button.

---

## 3. Uploading Firmware
1. Open `firmware/arduino_medlock_controller/arduino_medlock_controller.ino` in Arduino IDE.
2. Select Board: **Arduino Uno** -> Port -> Upload.
3. Open `firmware/esp8266_wifi_bridge/esp8266_wifi_bridge.ino`.
4. Select Board: **Generic ESP8266 Module** (or NodeMCU 1.0) -> Upload.
