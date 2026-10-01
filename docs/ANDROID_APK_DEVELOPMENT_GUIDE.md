# Complete Android APK Development Lifecycle Guide: From Architecture to Post-Installation Runtime

> **Authoritative Technical Blueprint** covering the full lifecycle of an Android application: Requirements, Architecture, Implementation, Build Pipeline, Optimization, Signing, Distribution, and Device Runtime Mechanics (including Doze Mode, Alarm Scheduling, Process Death, and ART Execution).

---

## 1. Executive Summary & Lifecycle Stages

Developing a resilient Android application—especially in medical and IoT domains like **MEDLOCK**—requires understanding not just how to write Kotlin code, but how Android compiles, signs, packages, installs, and runs code under strict operating system constraints.

```mermaid
flowchart TD
    A["1. Architecture & Design\n(Clean Arch, UDF, WCAG AAA)"] --> B["2. Implementation\n(Compose, Coroutines, Network, Alarms)"]
    B --> C["3. Verification & Testing\n(Unit, Robolectric, Intent Security)"]
    C --> D["4. Compilation & Build\n(kotlinc, D8, AAPT2, R8)"]
    D --> E["5. Packaging & Signing\n(zipflinger, zipalign, apksigner v2/v3)"]
    E --> F["6. Distribution\n(Sideloading, ADB, Play Store AAB)"]
    F --> G["7. Device Installation & ART\n(PMS, Sandbox UID, AOT/JIT PGO)"]
    G --> H["8. Runtime Execution\n(Zygote Fork, Lifecycle, Process Death)"]
    H --> I["9. Background & Alarms\n(Doze Mode, AlarmManager, Notifications)"]
```

---

## 2. Phase 1: Architecture & Design Standards

### 2.1 Clean Architecture & Unidirectional Data Flow (UDF)
Modern Android development divides responsibilities into three distinct layers:
1. **Data Layer**: Repositories, Data Sources (Room DB, SharedPreferences, Network HTTP APIs).
2. **Domain Layer**: Use Cases / Interactors containing business rules (e.g., dose validation, scheduling conflict detection).
3. **Presentation / UI Layer**: ViewModels and Jetpack Compose screens.

```mermaid
graph LR
    subgraph UI Layer
        Screen[Composable UI] -->|User Actions| VM[ViewModel]
        VM -->|Immutable UiState| Screen
    end
    subgraph Domain Layer
        VM -->|Execute| UC[Use Cases]
    end
    subgraph Data Layer
        UC --> Repo[Repository]
        Repo --> Local[(Local Storage / DB)]
        Repo --> Remote[HTTP / IoT Device API]
    end
```

### 2.2 System Edge-to-Edge Design
- All modern Android apps must extend edge-to-edge behind system bars (status bar and navigation bar).
- **Core APIs**:
  - `enableEdgeToEdge()` in `MainActivity.onCreate()`.
  - Disable navigation bar contrast scrim on API 29+: `window.isNavigationBarContrastEnforced = false`.
  - Insets Consumption: Screens must consume `WindowInsets.safeDrawing`, `WindowInsets.systemBars`, or `WindowInsets.ime` using `Scaffold(contentWindowInsets = ...)` and `Modifier.consumeWindowInsets(innerPadding)`.

### 2.3 Android Intent Security
- **Explicit Package Targeting**: Any intent broadcast within the app must have an explicit package target (`intent.setPackage(context.packageName)`) or explicit component class (`Intent(context, ReminderReceiver::class.java)`).
- **Non-Exported Receivers**: Broadcast receivers handling internal alarms or data sync must specify `android:exported="false"` in `AndroidManifest.xml` to prevent external malicious injection.
- **PendingIntent Immutability**: All `PendingIntent` declarations must include `PendingIntent.FLAG_IMMUTABLE` (or `FLAG_MUTABLE` if explicitly required by Android framework callbacks).

### 2.4 WCAG 2.2 AAA Accessibility for Healthcare / Seniors
- **Touch Targets**: Minimum 48dp x 48dp; for elderly users, 64dp x 64dp with 8dp+ separation.
- **Color Contrast**: 7.0:1 contrast ratio minimum for all body text and critical UI elements.
- **Typography**: Scalable up to 200% font scaling without text clipping; minimum 18sp body text.

---

## 3. Phase 2: Core Engineering & Implementation

### 3.1 Network Communication with Local IoT Devices
- **Cleartext HTTP**: Android 9 (API 28+) blocks unencrypted HTTP traffic by default. Local hardware prototypes (e.g., ESP8266 or laptop servers on `192.168.1.100`) do not have signed SSL certificates.
  - Fix: Enable `android:usesCleartextTraffic="true"` in `<application>` or configure a specific `network_security_config.xml`.
- **Background Dispatchers**: Network operations (`HttpURLConnection`, OkHttp, Ktor) must run strictly on `Dispatchers.IO` using Kotlin Coroutines to prevent `NetworkOnMainThreadException` and UI freezing (ANR).

### 3.2 Exact Alarms & Background Scheduling
- **AlarmManager vs WorkManager**:
  - **WorkManager**: Best for deferrable, guaranteed background work (e.g., uploading adherence reports to Firestore when Wi-Fi connects). Subject to OS batching and Doze restrictions.
  - **AlarmManager**: Required for exact-time medicine reminders that must fire at a specific second regardless of device sleep state.
- **Exact Alarm APIs**:
  - `setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)`: Wakes the CPU from Doze mode to deliver the alarm.
  - `setInexactRepeating(...)`: Used for recurring daily alarms when exact second-precision is not mandatory.
- **Permissions**:
  - `android.permission.SCHEDULE_EXACT_ALARM`: Required on Android 12+ (API 31+).
  - `android.permission.USE_EXACT_ALARM`: Granted automatically for alarm and calendar apps on Android 13+ (API 33+).
  - `android.permission.POST_NOTIFICATIONS`: Required on Android 13+ (API 33+) to show notifications.

---

## 4. Phase 3: The Android Build Pipeline (Under the Hood)

When `./gradlew assembleDebug` or `./gradlew assembleRelease` is executed, Gradle orchestrates multiple specialized compilers:

```mermaid
flowchart TD
    subgraph Source Code
        K[Kotlin Source .kt]
        J[Java Source .java]
        R[Resources .xml, drawables]
        M[AndroidManifest.xml]
    end

    subgraph Compilers
        K -->|kotlinc| C[Bytecode .class]
        J -->|javac| C
        R -->|AAPT2 compile| F[.flat files]
        F -->|AAPT2 link| ARSC[resources.arsc + R.java]
        ARSC --> C
        M --> ARSC
    end

    subgraph Dexing & Shrinking
        C -->|D8 / R8| DEX[classes.dex]
    end

    subgraph Packaging
        DEX --> ZIP[zipflinger]
        ARSC --> ZIP
        ZIP --> UAPK[Unsigned / Unaligned APK]
    end

    subgraph Alignment & Signing
        UAPK -->|zipalign| AAPK[Aligned APK]
        AAPK -->|apksigner v2/v3| FAPK[Final Signed APK]
    end
```

### 4.1 AAPT2 (Android Asset Packaging Tool 2)
1. **Compile Step**: Converts individual resource files (`res/layout/`, `res/drawable/`, `res/values/`) into binary `.flat` files.
2. **Link Step**: Merges all `.flat` files, processes `AndroidManifest.xml`, generates the `resources.arsc` binary resource table, and generates `R.java` constants.

### 4.2 Kotlin Compiler (`kotlinc`) & D8 / R8
1. **`kotlinc`**: Compiles `.kt` files into JVM `.class` bytecode.
2. **D8 (Dexer)**: Desugars Java 8+ features (lambdas, method references) and translates Java bytecode into Dalvik Executable (`classes.dex`) format understood by ART.
3. **R8 (Shrinker & Optimizer)**: Replaces ProGuard in modern builds. Performs:
   - **Tree Shaking**: Strips unused classes, methods, and fields.
   - **Optimization**: Inlines functions, removes dead code paths.
   - **Obfuscation**: Renames remaining classes and methods to short symbols (`a`, `b.c()`).

### 4.3 Packaging (`zipflinger`)
- Packages `classes.dex`, `resources.arsc`, `AndroidManifest.xml`, compiled drawables, and native `.so` libraries into a single ZIP archive named `.apk`.

---

## 5. Phase 4: Alignment & Cryptographic Signing

An unaligned or unsigned APK cannot be installed on any production Android device.

### 5.1 Zipalign (Memory Alignment)
- `zipalign` ensures that all uncompressed data in the APK (such as image assets and raw resources) starts on a memory boundary aligned to 4 bytes (32-bit) or 16 KB (for Android 15+ 16 KB page size support).
- **Why**: Allows the Linux kernel on the device to access assets via zero-copy `mmap()`, eliminating memory allocations and drastically reducing app startup time and RAM consumption.
- Command:
  ```bash
  zipalign -v -p 4 app-release-unsigned.apk app-release-aligned.apk
  ```

### 5.2 Android APK Signature Schemes
Android uses a multi-generation cryptographic signature scheme:
- **v1 (JAR Signing)**: Signs each file individually and stores checksums in `META-INF/MANIFEST.MF`. Vulnerable to APK metadata tampering.
- **v2 (APK Signing Block)**: Introduced in Android 7.0. Hashes the entire ZIP archive content (excluding the signature block itself). Fast verification during installation.
- **v3 (Key Rotation)**: Introduced in Android 9.0. Adds a cryptographic lineage proof allowing apps to update their signing keys without breaking existing user installations.
- **v4 (Streaming Signatures)**: Introduced in Android 11. Enables fast streaming installation via `fs-verity`.

Signing command:
```bash
apksigner sign \
  --ks medlock-release.jks \
  --ks-key-alias medlock \
  --ks-pass pass:YOUR_PASSWORD \
  --key-pass pass:YOUR_PASSWORD \
  --out app-release-signed.apk \
  app-release-aligned.apk
```

Verification command:
```bash
apksigner verify --verbose app-release-signed.apk
```

---

## 6. Phase 5: Distribution & Delivery to the User

| Channel | Format | Delivery Mechanism | Use Case |
| :--- | :--- | :--- | :--- |
| **Direct Sideloading** | `.apk` | `adb install -r app.apk` or direct file download. Requires user to enable "Install unknown apps". | Internal testing, hardware prototyping, air-gapped devices. |
| **Firebase App Distribution** | `.apk` or `.aab` | Over-the-Air (OTA) download via tester app. | Closed QA, stakeholder testing. |
| **Google Play Store** | `.aab` (Android App Bundle) | Dynamic Delivery via Play Store. Google generates device-optimized APK splits (screen density, ABI, language). | Global production release. |

---

## 7. Phase 6: Post-Installation Device Runtime Mechanics

Understanding how Android runs the APK after installation is vital for building reliable apps that never fail or miss medication alarms.

### 7.1 Installation & Sandboxing (Package Manager Service)
1. The **Package Manager Service (PMS)** extracts the APK metadata.
2. It verifies the cryptographic signature with `apksigner` rules.
3. It assigns a unique **Linux User ID (UID)** (e.g., `u0_a182`) to the app.
4. It creates a private, isolated sandboxed directory:
   `/data/data/com.medlock/` (or `/data/user/0/com.medlock/`).
   No other application on the phone can read or write to this directory.

### 7.2 Android Runtime (ART) Compilation: AOT, JIT & PGO
- **Dalvik (Legacy)**: Used Just-in-Time (JIT) compilation only; apps were slow to start.
- **ART (Modern)**: Uses a hybrid compilation model:
  1. **JIT (Just-in-Time)**: Immediately runs the dex bytecode and compiles hot methods to machine code in memory.
  2. **AOT (Ahead-of-Time)**: During device idle and charging, the `dex2oat` daemon compiles frequently executed code to native `.oat` / `.elf` machine code.
  3. **Baseline Profiles (PGO)**: Modern apps include baseline profiles (`androidx.profileinstaller`). On first install, the most critical startup paths (Compose layouts, ViewModel initialization) are pre-compiled to native code, reducing cold start times by 30–40%.

### 7.3 App Process Creation & Lifecycle
1. **Zygote Process Forking**: To minimize memory and launch latency, the Android OS forks new application processes from a pre-warmed template process called **Zygote**, which already has core Android framework classes and resources loaded.
2. **Application Creation**: `Application.onCreate()` is called on the main UI thread.
3. **Activity Launch**: `MainActivity.onCreate()` -> `onStart()` -> `onResume()`.
4. **Jetpack Compose Frame Pipeline**:
   - **Composition**: Translates Composable functions into a UI tree.
   - **Layout**: Measures and places nodes.
   - **Drawing**: Emits canvas drawing operations to hardware-accelerated RenderThread.

```mermaid
sequenceDiagram
    participant OS as Android OS (Zygote)
    participant App as MedlockApp
    participant Act as MainActivity
    participant UI as Compose UI

    OS->>App: Fork process & call Application.onCreate()
    App->>Act: Launch Activity (onCreate)
    Act->>Act: enableEdgeToEdge() & setContent
    Act->>UI: Initial Composition
    UI->>UI: Measure, Layout & Render Frame
    Act->>Act: onStart() -> onResume()
```

### 7.4 Background Execution, Doze Mode & Standby
To preserve battery life, Android implements aggressive power-saving systems:

#### Doze Mode (Deep Sleep)
- When a device is unplugged, stationary, and with the screen off for a period of time, Android enters **Doze Mode**.
- In Doze:
  - Network access is completely suspended.
  - Wake locks are ignored.
  - Standard alarms and coroutines (`delay()`, `Thread.sleep()`) are deferred.
  - Sync adapters and JobScheduler jobs are halted.

#### How MEDLOCK Bypasses Doze for Critical Medicine Reminders
- Standard background timers **will fail** in Doze mode.
- **The Solution**:
  1. Use `AlarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, time, pendingIntent)`.
  2. The OS grants a brief execution window to wake the CPU and fire `ReminderReceiver.onReceive()`.
  3. `ReminderReceiver` has **10 seconds** to complete its work. It immediately creates a `NotificationCompat.Builder` with `NotificationManager.IMPORTANCE_HIGH` and posts the notification.
  4. The heads-up notification sounds and alerts the user even while the phone remains in deep Doze.

### 7.5 Process Death & State Restoration
- When the user navigates away from MEDLOCK to another heavy app (e.g., Camera or 3D Game), the Android **Low Memory Killer (LMK)** may kill MEDLOCK's background process to reclaim RAM.
- When the user returns:
  - The OS recreates the process from scratch.
  - Plain memory variables (`var x = 10`) are lost.
  - Data saved in `ReminderRepository` (SharedPreferences / Room) survives process death.
  - Ephemeral UI state must be saved using `rememberSaveable` or `SavedStateHandle` in the ViewModel.

### 7.6 ANR (Application Not Responding) Prevention
- An **ANR** dialog is triggered if the Main thread is blocked for more than **5 seconds**.
- All Wi-Fi hardware requests (`HttpDeviceApi.status()`, `HttpDeviceApi.display()`) must execute within `withContext(Dispatchers.IO)` so the Main thread remains free to render frames at 60/120 Hz.

---

## 8. Summary Checklist for Release Verification

- [x] **Cleartext Traffic**: Enabled in `AndroidManifest.xml` for local prototype communication (`192.168.1.100`).
- [x] **Permissions**: `INTERNET`, `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`.
- [x] **Security**: All broadcast receivers set to `exported="false"`, `FLAG_IMMUTABLE` on all `PendingIntent`s.
- [x] **Edge-to-Edge**: `enableEdgeToEdge()` called, insets consumed cleanly via `Scaffold`.
- [x] **WCAG 2.2 AAA**: 64dp+ touch targets, 7:1+ contrast ratio, semantic descriptions for screen readers.
- [x] **Exact Alarms**: `AlarmManager.setExactAndAllowWhileIdle` verified to fire across Doze mode.
- [x] **Testing**: Pure JVM Unit Tests + Robolectric Integration Tests passing.
- [x] **Packaging**: Zipalign 4-byte alignment + `apksigner` v2/v3 signature scheme.
