# MEDILOCK — Smart IoT Pill Box & Mobile Healthcare Ecosystem

[![CI](https://github.com/S1nhaPriyanshu/MEDILOCK/actions/workflows/ci.yml/badge.svg)](https://github.com/S1nhaPriyanshu/MEDILOCK/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-c5a059?style=flat-square&logo=kotlin&logoColor=16130f)
![Platform](https://img.shields.io/badge/Platform-Android_%2B_ESP8266_%2B_Arduino-7a1f1f?style=flat-square)
![License: MIT](https://img.shields.io/badge/License-MIT-7d8f69?style=flat-square)

<div align="center">
  <img src="Logo/logo2-clean.png" alt="MEDILOCK Logo" width="220"/>
  <p><b>Smart Medication. Timely Reminders. Better Adherence.</b></p>
  <p>An integrated IoT physical smart pill box, local ESP8266 REST controller, and native Android companion application designed with strict <b>WCAG 2.2 AAA accessibility</b> for elderly care.</p>
</div>

---

## 👥 Team Alpha (CSE 3rd Year, Tula's University)
- **Priyanshu Sinha**: Software Engineering (Android Architecture, Cloud Sync & REST Protocols)
- **Raghwan Anwid**: Hardware Engineering & Wiring
- **Rudrax Bhatt**: Hardware Engineering & Sensors
- **Ankit Kumar**: Design & Enclosure Planning

---

## 🌟 Key Features

### 1. 📱 Native Android Companion App (`com.medlock`)
- **Elderly-Friendly UI (WCAG 2.2 AAA)**: Minimum 64dp touch targets, high-contrast palette (Navy `#1E293B` on Warm White `#F9F7F2` with 13.66:1 contrast ratio, Deep Medical Teal `#115E59` action buttons with 7.58:1 contrast).
- **Exact Dose Scheduling**: Powered by `AlarmManager.setExactAndAllowWhileIdle(RTC_WAKEUP, ...)` and Android `NotificationChannel` with `IMPORTANCE_HIGH` heads-up alerts.
- **Physical Box Mapping**: 4-compartment visualization showing pill name, dose amount, and physical box location (`Box #1` to `Box #4`).
- **One-Touch Find Pill / Light Up Box**: Remotely flashes the physical compartment LED and sounds a gentle alert so elderly patients can easily find their medication.
- **Local-First Architecture:** Local storage via **Room Database** and `SharedPreferences`, paired with a `FirestoreSyncService` scaffold for future caregiver cloud sync (currently operates in local/offline prototype mode alongside demo PIN/biometric UI).
- **Dynamic Adherence Analytics**: Visual compliance graphs, streaks, and per-medicine weekly reports.

### 2. ⚡ Embedded IoT Firmware (NodeMCU & Arduino Uno)
- **Standalone NodeMCU (ESP-12E)**: All-in-one controller hosting an internal Wi-Fi SoftAP (`SmartPillBox`, IP `192.168.4.1`), mDNS (`http://medlock-box.local`), and REST API on port `80`.
- **Dual-Architecture Mode**: Supports either Standalone NodeMCU or a 2-chip bridge (Arduino Uno main controller + ESP8266 Wi-Fi bridge).
- **Offline RTC Clock Engine**: Battery-backed DS3231 Real-Time Clock with automated power-loss detection and phone epoch sync.
- **Strict 1-to-1 LED Isolation**: Activating one box strictly turns off all other LEDs to eliminate patient confusion.
- **Hardware-Clamped Buzzer Stability**: Pre-drives pin LOW before setting output mode and implements a 60-second auto-silence timeout to prevent power sag resets or infinite alarms.

### 3. 🛠️ 3D-Printable Motorized Servo Latch System (`cad/`)
- **100% Screw-Less & Tool-Less**: Snap-fit cantilever clips and direct-spline press-fit hubs engineered specifically for standard 9g SG90/MG90S micro-servos.
- **No-Drill Acrylic Box Mount**: Integrated 2.2mm U-channel clips directly over the internal divider wall of any standard transparent acrylic pill box.
- **Push-to-Close Geometry**: 40° lead-in beveled ramp allows pushing the lid closed by hand even while locked at 0°.

---

## 🏗️ Repository Architecture

```
MEDILOCK/
├── app/                                # Android Jetpack Compose application
│   ├── src/main/java/com/medlock/
│   │   ├── data/                       # Repositories, Room DAOs, Firestore & HTTP Services
│   │   ├── domain/                     # Pure Kotlin business models & UseCases
│   │   ├── service/                    # AlarmManager receivers, NotificationHelper, WorkManager
│   │   ├── ui/                         # Compose screens, ViewModels, WCAG AAA theme tokens
│   │   └── util/                       # Coroutines & Async state wrappers
│   └── src/test/java/com/medlock/      # Unit, integration, WCAG AAA math, and E2E test suites
├── firmware/                           # Microcontroller source code
│   ├── nodemcu_medlock_standalone/     # Production Standalone NodeMCU (ESP8266) firmware
│   ├── arduino_medlock_controller/     # Arduino Uno controller (for 2-chip architecture)
│   ├── esp8266_wifi_bridge/            # ESP8266 serial bridge firmware
│   └── backups/working_master_nodemcu/ # Verified binary releases & rollback scripts
├── cad/                                # 3D CAD files, STL models & assembly documentation
│   ├── medilock_servo_latch_arm.stl    # Direct-spline rotating latch arm
│   ├── medilock_lid_catch_plate.stl    # Lid catch strike plate (tape/glue mount)
│   ├── medilock_sg90_divider_mount.stl # Screw-less divider wall clip mount
│   ├── medilock_servo_mount.scad       # Parametric OpenSCAD bracket script
│   ├── medilock_full_custom_enclosure.scad # Complete 4-compartment custom chassis CAD
│   └── SERVO_LATCH_PRINT_AND_ASSEMBLY_GUIDE.md # 3D printing & assembly manual
├── docs/                               # Comprehensive project documentation
│   ├── MEDLOCK_IMPLEMENTATION_PLAN.md  # System architecture & feature specification
│   ├── UI_UX_RESEARCH_RESOURCES.md     # Elderly UI/UX guidelines & WCAG AAA contrast rules
│   ├── MEDILOCK_Presentation_Summary.md# Team presentation slides & hardware BOM
│   ├── IMPLEMENTATION_STATUS.md        # Technical completion audit & validation log
│   ├── ANDROID_APK_DEVELOPMENT_GUIDE.md# End-to-end Android build & signing handbook
│   ├── FINAL_BUILD_REPORT.md           # APK build report & release verification
│   └── testing.md                      # Testing pyramid & automated test documentation
├── scripts/
│   └── verify_medlock_system.py        # Automated test suite (63/63 checks passed)
└── Logo/
    └── logo2-clean.png                 # High-resolution project logo
```

---

## 🚀 Getting Started

### 1. Android Companion App
#### Prerequisites:
- Android Studio Ladybug / Iguana or later
- JDK 17 or JDK 21 LTS
- Android device running Android 8.0+ (API 26+)

#### Build & Run:
```bash
# Clone the repository
git clone https://github.com/S1nhaPriyanshu/MEDILOCK.git
cd MEDILOCK

# Build debug APK (or set MEDILOCK_KEYSTORE_PATH / PASSWORD / ALIAS env vars for signed release)
./gradlew assembleDebug

# Run automated JVM unit tests
./gradlew testDebugUnitTest
```
The compiled APK will be generated at:
`app/build/outputs/apk/debug/app-debug.apk`

---

### 2. Standalone NodeMCU Firmware
#### Hardware Pin Mapping (ESP-12E NodeMCU):
| Function | NodeMCU Pin | GPIO | Wiring Details |
| :--- | :--- | :--- | :--- |
| **OLED SDA & RTC SDA** | `D2` | GPIO 4 | Connected to I2C Data bus |
| **OLED SCL & RTC SCL** | `D1` | GPIO 5 | Connected to I2C Clock bus |
| **Audible Buzzer** | `D0` | GPIO 16 | Signal to Active Buzzer (+), (-) to GND |
| **Box 1 LED** | `D5` | GPIO 14 | Anode through 220Ω resistor, Cathode to GND |
| **Box 2 LED** | `D6` | GPIO 12 | Anode through 220Ω resistor, Cathode to GND |
| **Box 3 LED** | `D7` | GPIO 13 | Anode through 220Ω resistor, Cathode to GND |
| **Box 4 LED** | `D8` | GPIO 15 | Anode through 220Ω resistor, Cathode to GND |
| **Servo Motor (Optional)**| `D3` | GPIO 0 | PWM Signal (Red to `VIN` 5V, Brown to `GND`) |

#### Flashing via Arduino IDE or CLI:
1. Open `firmware/nodemcu_medlock_standalone/nodemcu_medlock_standalone.ino`.
2. Board: **NodeMCU 1.0 (ESP-12E Module)**.
3. Flash Size: **4MB (FS:2MB OTA:~1019KB)**.
4. Upload Speed: **115200** (or 57600 for high-noise cables).
5. Click **Upload**.

Alternatively, flash the pre-compiled verified binary directly with `esptool`:
```bash
python3 -m esptool --port /dev/ttyUSB0 --baud 115200 write-flash -fm dio -fs 4MB 0x0 firmware/backups/working_master_nodemcu/nodemcu_master_working_latest.bin
```

---

### 3. REST API Specification (NodeMCU Port 80)

| Endpoint | Method | Payload / Parameters | Description |
| :--- | :--- | :--- | :--- |
| `/api/state` | `GET` | *None* | Returns current RTC clock, sync status, and alert state. |
| `/api/time` | `POST` | `{"epoch": 1727289600}` | Synchronizes the DS3231 RTC clock from the phone. |
| `/api/alert/trigger` | `POST` | `{"compartment": 2, "medicine": "Lisinopril", "dosage": "1 Tab"}` | Activates target box LED, pulses buzzer, and updates OLED. |
| `/api/alert/stop` | `POST` | *None* | Silences buzzer, turns off all box LEDs, and clears alert. |
| `/api/test/led` | `POST` | `{"compartment": 1}` | Turns on target box LED exclusively for testing. |
| `/api/buzz` | `POST` | *None* | Short audible chirp test. |

---

## 🧪 System Verification & Quality Assurance

Run the automated verification suite from the project root:
```bash
python3 scripts/verify_medlock_system.py
```
This tests:
1. Complete project file structure (63 files verified).
2. Algorithmic WCAG 2.2 AAA color contrast math across all color tokens.
3. Domain business logic & compartment bounds checking `[1..4]`.
4. Serial and HTTP hardware communication protocols.
5. End-to-end user lifecycle flow (Schedule $\rightarrow$ Alert $\rightarrow$ Hardware Trigger $\rightarrow$ Dose Acknowledged $\rightarrow$ Report Update).

---

## 🛠️ Modifying & Extending MEDILOCK

### Adding a New Sensor (e.g. IR Pill Detection or Capacitive Touch):
1. In `firmware/nodemcu_medlock_standalone/nodemcu_medlock_standalone.ino`:
   - Declare the sensor pin in `setupHardwarePins()`.
   - In `loop()`, evaluate the digital pin state during `if (alertActive)`.
   - Trigger `handleApiAlertStop()` automatically when the sensor detects hand removal.
2. In the Android App:
   - Define new hardware event fields in `com.medlock.model.DeviceStatus`.
   - Update `com.medlock.data.remote.ESP8266CommunicationService` to consume the new telemetry.

### Modifying 3D CAD Enclosures:
- Edit `cad/medilock_servo_mount.scad` or `cad/medilock_full_custom_enclosure.scad` using [OpenSCAD](https://openscad.org/).
- Or re-run `python3 cad/generate_latch_stl.py` with custom clearance variables to generate updated `.stl` files automatically.

---

## 📄 License
This project is open-source under the [MIT License](LICENSE).
