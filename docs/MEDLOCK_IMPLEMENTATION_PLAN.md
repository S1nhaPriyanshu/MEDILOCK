# MEDLOCK — Detailed Implementation Plan

## 1. System Overview (IoT + Software)
MEDLOCK is a smart IoT pill box with embedded hardware (ESP8266 Wi-Fi, Arduino Uno, DS3231 RTC, LEDs, buzzer, LCD, compartment buttons) and an Android companion app (MEDLOCK App). The app communicates securely with the box via Wi-Fi through Firebase / cloud backend.

## 2. Architecture (3 Layers — Matches PPT Diagram)
```
UI Layer (Activities / Fragments / Compose Screens)
  → ViewModel / Presenter
Business Logic Layer (UseCases / Domain)
  → Repository Interface
Data Layer (Repository Impl + Room Local + Firebase Remote)
  → ESP8266 / Wi-Fi Secure Channel
```

## 3. Core Features & Implementation

### 3.1 Hardware Integration (Secure Wi-Fi)
- ESP8266 connects to local Wi-Fi / MQTT / Firebase
- Secure pairing: app scans box SSID, sends pairing token via HTTPS
- Encrypted payload: dose acknowledgement, missed flags, RTC sync
- Command from app → ESP8266: trigger LED + buzzer + LCD message for specific compartment

### 3.2 User Authentication + Authorization
- Firebase Auth: Email/Password + Google + Phone
- Role-based: Patient (primary) vs Caregiver (linked account)
- BiometricPrompt (fingerprint / face) for quick unlock
- PIN fallback (4-digit, large numeric keypad for elderly)
- Role selection at login (visual cards with icons)

### 3.3 Reminders + Alerts
- AlarmManager (exact time) for dose reminders — required for medication timing
- WorkManager for background sync with Firebase / ESP8266
- Notification channel: IMPORTANCE_HIGH (heads-up + sound + vibration)
- Lock screen visibility: full detail (medicine + compartment + dosage)
- Distinct sound: not default phone tone — unique alarm tone

### 3.4 Elderly-Friendly UI (From UI_UX_RESEARCH_RESOURCES.md)
- Touch targets: 64dp+ (not just 48dp)
- Font: 18sp body / 24sp headings / 48sp large report numbers
- Contrast: 7:1 ratio (navy #1E293B on warm white #F9F7F2)
- Layout: single-column, bottom navigation (max 3), 2-step actions
- Buttons: full-width 72dp height, rounded 12-16dp, teal (#0D9488) primary / gray secondary
- Icons beside all labels; TalkBack content descriptions everywhere
- No hidden actions in hamburger menus — everything visible

### 3.5 Set Dosage & Time (Configuration)
- Add medicine: name + dosage amount + compartment number
- Schedule: time of day + frequency (once / twice / custom)
- Alarm: exact time + repeat days
- Visual confirmation: screen shows medicine image/icon + compartment number + dosage amount

### 3.6 Tell Exactly Which Pill to Take
- Notification text: "Take [Medicine Name] [Dose] — Compartment [N]"
- App screen at reminder time: large pill image/icon + name + dosage + compartment + countdown timer
- LCD on hardware mirrors same info: medicine name + compartment
- Acknowledgement: user presses compartment button → app logs + shows green check + sound

### 3.7 Tracking Pills
- Compartment tracking: each compartment has a medicine assigned
- Dose log: timestamp + acknowledged (boolean) + missed (boolean) + compartment + medicine ref
- Offline-first: Room DB stores logs locally; sync to Firestore when online
- Real-time: ESP8266 pushes acknowledgment to Firebase → app updates instantly

### 3.8 Weekly Report
- Card-based layout (one card per medicine)
- Visual progress bars + percentages (48sp+ numbers)
- Columns: Medicine | Dose Time | Taken / Total | % Adherence
- Color: green (taken), amber (#EAB308, missed — not red — less alarming)
- Simple 3-column table; no complex charts

### 3.9 Sound + Light at Schedule Time
- Hardware: ESP8266 receives command from app/cloud → triggers Arduino → LED + buzzer
- App can also trigger remotely if user is away from box (caregiver / remote control)
- Acknowledgement: button press stops buzzer/LED; logs event

## 4. Technical Stack
- Language: Kotlin (primary), Java compatibility
- UI: Jetpack Compose (recommended for rapid elderly-UI iteration) OR XML with Material 3
- Architecture: MVVM + Clean Architecture (UI / Domain / Data)
- Local DB: Room (DoseEntity, MedicineEntity, ScheduleEntity, LogEntity, PatientProfile)
- Remote DB: Firebase Firestore (patients, medicines, schedules, adherence_logs)
- Auth: Firebase Authentication
- Messaging: Firebase Cloud Messaging (FCM) for caregiver alerts
- Background: WorkManager (sync), AlarmManager (exact reminders)
- Security: HTTPS + Firebase Auth + encrypted payload + PIN/biometric

## 5. File / Module Structure
```
app/src/main/java/com/medlock/
  ui/
    screens/ — DoseReminderScreen, MedicineSetupScreen, WeeklyReportScreen, AuthScreen, CaregiverScreen
    components/ — LargeButton, PillCard, DoseAcknowledgmentButton, ReportCard
  domain/
    model/ — Medicine, DoseSchedule, AdherenceLog, PatientProfile
    usecase/ — ScheduleMedicineUseCase, AcknowledgeDoseUseCase, GenerateWeeklyReportUseCase, SendCaregiverAlertUseCase
  data/
    local/ — Room entities, AppDatabase, LocalDataSource
    remote/ — FirestoreService, FCMService, ESP8266CommunicationService
    repository/ — MedicationRepositoryImpl
  di/ — Hilt / Koin modules

app/src/test/ — Unit tests (UseCases, Repository with MockK)
app/src/androidTest/ — Espresso UI, Accessibility (TalkBack), Integration (Firebase emulator), EndToEnd
```

## 6. Testing Plan (Full Suite — As Requested)
- Unit Tests: JUnit + MockK — UseCases (schedule, acknowledge, report); Repository (mock Firebase + Room)
- UI / Instrumented: Espresso — elderly UX flows (large button press, 2-step acknowledgment), navigation, report display
- Integration: Firebase emulator — sync, auth, FCM alert flow
- Accessibility: TalkBack navigation, content descriptions, focus order, 200% font scale
- E2E / Full Flow: Dose scheduled → ESP8266 triggers LED/buzzer → user presses button → Firebase log → app updates → caregiver gets FCM alert → weekly report updates

## 7. Security & Connectivity
- Wi-Fi pairing: encrypted handshake (secure token exchange via HTTPS)
- Data in transit: TLS 1.3
- Auth: Firebase Auth with email verification + role claims
- Local storage: Room DB encrypted at rest if needed (Android Keystore)
- PIN / Biometric: protected by Android KeyStore / BiometricPrompt
- Caregiver access: linked account with limited read/alert permissions (not full medicine control)

## 8. Implementation Phases
Phase 1: Project setup + Auth + Firebase config + basic Room entities
Phase 2: Medicine setup UI + scheduling + AlarmManager reminders
Phase 3: ESP8266 integration + secure Wi-Fi pairing + acknowledgment flow
Phase 4: Weekly report + caregiver dashboard + analytics
Phase 5: Elderly UX polish + accessibility testing + full test suite
Phase 6: E2E validation + deployment

---
Reference: PPT_MEDI_LOCK.pptx (slides 1–9), UI_UX_RESEARCH_RESOURCES.md, ARCHITECTURE diagram (UI / Business Logic / Data)
