# MEDI-LOCK: Smart Medication. Timely Reminders. Better Adherence.
## Smart-Pill Box by Team Alpha

**Team Alpha Members (CSE 3rd Year, Tula's University):**
- **Raghwan Anwid**: Hardware Engineering
- **Ankit Kumar**: Design & Planning
- **Rudrax Bhatt**: Hardware Engineering
- **Priyanshu Sinha**: Software Engineering (Android App & Cloud Architecture)

---

### Slide 1: Title & Vision
- **Project**: MEDI-LOCK Smart Pill Box
- **Motto**: Smart Medication. Timely Reminders. Better Adherence.

### Slide 2: The Problem
- Patients, elderly individuals, and chronic disease patients taking multiple medications often forget doses or take them at the wrong times.
- Traditional pill organizers only provide passive storage with zero active reminders or adherence tracking.
- Standalone smartphone alarm notifications are frequently dismissed or ignored because the physical medication is not coupled with the alert.
- Family members and caregivers have no visibility into whether a scheduled dose was taken, delayed, or completely missed.

### Slide 3: The Solution — MEDILOCK
- MEDILOCK is a smart physical pill box that merges local hardware alerts with IoT cloud connectivity.
- **At the Scheduled Dose Time**:
  1. The exact compartment lights up via a dedicated LED.
  2. An audible buzzer emits an alert tone.
  3. A 16x2 I2C LCD displays the specific medicine name, dosage, and compartment number.
  4. The user physically opens and presses the compartment button to acknowledge the dose.
  5. The ESP8266 Wi-Fi module connects to the cloud backend (Firebase / Medi-Sync) to record the dose and sync state.
  6. Unacknowledged or missed doses are automatically flagged and escalated to the caregiver.

### Slide 4: Technical Approach & Architecture Flow
```
SOFTWARE / USER (MEDLOCK Android App)
       ↓
ESP8266 WI-FI MODULE (Cloud sync & HTTPS pairing)
       ↓
ARDUINO UNO — MAIN CONTROLLER
       ↕
DS3231 RTC → ACCURATE TIME & OFFLINE SCHEDULING
       ↓
DOSE MANAGEMENT (Schedule evaluation)
       ↓
LED + BUZZER + 16x2 LCD (Audio-visual cues)
       ↓
USER PRESSES COMPARTMENT BUTTON (Physical acknowledgment)
       ↓
DOSE ACKNOWLEDGED / MISSED
       ↓
ESP8266 → PHONE NOTIFICATION / FIRESTORE LOG
```

### Slide 5: Hardware Components
1. **ESP8266**: Wi-Fi microchip for cloud and local app communication.
2. **Arduino Uno**: Central microcontroller managing sensors, buttons, LCD, and alerts.
3. **DS3231 RTC Module**: Battery-backed I2C Real-Time Clock ensuring precise timekeeping even during power outages.
4. **16x2 I2C LCD Display**: Clear character display for medication instructions.
5. **Compartment LEDs**: Targeted visual indicators for compartments 1 through 4.
6. **Piezo Buzzer**: Audible reminder alarm.
7. **Tactile Pushbuttons**: Individual acknowledgment switches per compartment.
8. **Connecting Wires & Enclosure**: Secure wiring and pill partition chassis.

### Slide 6: Software Components
- **Android Studio**: Native Android companion app (MEDLOCK) written in Kotlin with Jetpack Compose.
- **Firebase**:
  - Authentication (Patient & Caregiver accounts)
  - Cloud Firestore (Real-time dose logs & medication schedules)
  - Firebase Cloud Messaging (FCM alerts for missed doses)
- **Arduino IDE**: Embedded C++ firmware for the Arduino Uno and ESP8266 modules.

### Slide 7: What's Special?
- Physical-digital synchronization: Hardware enforces adherence rather than relying solely on mobile screen taps.
- Elderly-centric design: High contrast, 64dp+ touch targets, 72dp buttons, simplified 2-step navigation, and TalkBack support.
- Caregiver peace of mind: Real-time visibility and instant alerts if a dose is skipped.

### Slide 8: Future Roadmap (MediLock 2.0)
- 📱 Dedicated cross-platform Android & iOS applications.
- 👨‍👩‍👧 Comprehensive Caregiver Dashboard with remote controls.
- 📊 Advanced medication adherence analytics and streak tracking.
- 🔐 Biometric and large-keypad PIN compartment locking.
- ⚖️ Medicine weight/load-cell sensors for automatic pill count detection.
- 🚪 Automatic motorized compartment latching.
- 🔔 Escalating tiered alerts (SMS/voice call fallback) for missed doses.
- 🔋 Li-ion battery backup with low-battery cloud alerts.
- ☁️ Encrypted cloud-based longitudinal medication history.
- 🤖 AI-driven adherence pattern analysis and predictive nudges.
- 🩺 Integrated health-monitoring vitals (pulse oximeter / temperature).

### Slide 9: Conclusion
- Designed and built by Team Alpha, CSE 3rd Year, Tula's University.
