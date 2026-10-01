# MEDLOCK — Automated Testing Strategy & Verification Guide

> **Official Testing Blueprint** implementing Google Android Skills `testing/testing-setup` and Google Android Architecture Samples `testing` principles.

---

## 1. Testing Philosophy & Test Pyramid

MEDLOCK employs a disciplined test pyramid tailored for critical healthcare applications:
- **70% Unit Tests**: Pure JVM testing of Use Cases, ViewModels, Model Mappings, Repositories (via `FakeMedicationRepository`), and ESP8266 serialization.
- **20% Integration & Security Tests**: Algorithmic WCAG 2.2 AAA color contrast math, Intent Security package locking, and AlarmManager scheduling logic.
- **10% End-to-End System Tests**: Comprehensive multi-step user flows validating data persistence, state transitions, and cloud sync.

---

## 2. Test Suites Overview

| Test Class | Scope | What it Validates |
| :--- | :--- | :--- |
| [`ViewModelTests.kt`](../app/src/test/java/com/medlock/ui/viewmodel/ViewModelTests.kt) | Presentation / UI Logic | Unidirectional Data Flow, `UiState` transitions, asynchronous event handling, and input validation across all feature ViewModels. |
| [`IntentSecurityTest.kt`](../app/src/test/java/com/medlock/security/IntentSecurityTest.kt) | Security & IPC | Explicit package targeting (`setPackage`), non-exported broadcast receivers, and `PendingIntent.FLAG_IMMUTABLE` enforcement. |
| [`AccessibilityContrastTest.kt`](../app/src/test/java/com/medlock/ui/AccessibilityContrastTest.kt) | Design & Accessibility | Algorithmic verification that all theme color pairs exceed WCAG 2.2 AAA standard (≥ 7.0:1 contrast ratio). |
| [`ScheduleMedicineUseCaseTest.kt`](../app/src/test/java/com/medlock/domain/usecase/ScheduleMedicineUseCaseTest.kt) | Domain Logic | Compartment assignment (1..4), empty parameter rejection, schedule persistence. |
| [`AcknowledgeDoseUseCaseTest.kt`](../app/src/test/java/com/medlock/domain/usecase/AcknowledgeDoseUseCaseTest.kt) | Domain Logic | Dose status transitions (`PENDING` -> `TAKEN`), hardware buzzer cutoff command, Room DB & Cloud sync. |
| [`GenerateWeeklyReportUseCaseTest.kt`](../app/src/test/java/com/medlock/domain/usecase/GenerateWeeklyReportUseCaseTest.kt) | Analytics | Adherence percentage math, streaks, per-medicine compliance ratios. |
| [`SendCaregiverAlertUseCaseTest.kt`](../app/src/test/java/com/medlock/domain/usecase/SendCaregiverAlertUseCaseTest.kt) | Alert System | Triggering caregiver alerts when a dose is unacknowledged beyond the timeout. |
| [`MedicationRepositoryTest.kt`](../app/src/test/java/com/medlock/data/repository/MedicationRepositoryTest.kt) | Data Layer | Offline-first caching policy, Room write then remote sync. |
| [`ESP8266CommunicationServiceTest.kt`](../app/src/test/java/com/medlock/data/remote/ESP8266CommunicationServiceTest.kt) | Hardware Protocol | Command string formatting (`CMD:TRIGGER:...`), ACK response parsing, error retries. |
| [`FullSystemFlowTest.kt`](../app/src/test/java/com/medlock/e2e/FullSystemFlowTest.kt) | E2E Integration | Full pipeline: Schedule -> Alarm -> ESP8266 Trigger -> Button Press -> DB Log -> Cloud Sync -> Caregiver Verification. |

---

## 3. Test Doubles: The Fake Repository Pattern

Following Google Android Architecture Samples, testing avoids slow, fragile device emulators for core logic by utilizing [`FakeMedicationRepository`](../app/src/test/java/com/medlock/data/repository/FakeMedicationRepository.kt).

### Advantages:
1. **Blazing Fast**: Runs in milliseconds on local JVM without spinning up an emulator.
2. **Zero Network Flakiness**: In-memory state flows simulate network and database behavior deterministically.
3. **Simulated Hardware Errors**: Allows testing hardware offline states and failed network connections with a single boolean flag: `fakeRepository.isHardwareOnline = false`.

---

## 4. Running the Tests

### CLI Execution
Run the full test suite using Gradle with OpenJDK 21 LTS:
```bash
JAVA_HOME=/home/priyanshu/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/java/java-runtime-delta \
./gradlew testDebugUnitTest --info
```

### Android Studio Execution
1. Open the project in Android Studio.
2. Right-click `app/src/test/java` and select **Run 'Tests in 'medlock''**.
3. View the test results in the Android Studio Run / Test Results tool window.
