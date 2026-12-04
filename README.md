# ہمدم (Humdam) — v4.2.0 Offline Smart Companion & Accessibility App

Humdam (**ہمدم**) is a **100% offline** Android personal care, daily smart check-in, adaptive exercise, mood & timeline wellness tracker, voice diary, and time-capsule application designed for persons with disabilities (**Visual Care**, **Hearing & Speech**, **Physical Comfort**, and **Wheelchair & Seated**), built in **Kotlin** with **Jetpack Compose**, **Material 3**, and a **Liquid Glass** UI design system.

---

## Key Architecture & Privacy Guarantees

- **AMOLED Dark Mode & Plum/Lavender/Mint Glassmorphism**: Unified frosted Liquid Glass UI palette built around Deep Plum (`#493052`), Soft Lavender (`#B9A5D6`), and Sage Mint (`#A8C9B5`) with Pure AMOLED Black (`#000000` / `#0D0B12` / `#F5F0F7`) Dark Mode and preserved Light (`#F7F4F8` / `#302538`) contrast across every screen, modal, Quick Actions sheet, and navigation pill.
- **Zero Internet Dependency**: `AndroidManifest.xml` declares zero `INTERNET`, `CALL_PHONE`, `SEND_SMS`, or `ACCESS_*_LOCATION` permissions (`allowBackup="false"`, `supportsRtl="true"`). No Firebase, analytics SDKs, remote APIs, or ads.
- **Complete Bilingual & RTL Support**: English (`LTR`) and Urdu (`RTL`) across all primary tabs and Phase 2 wellness modules using bundled open-source **Noto Naskh Arabic** (`SIL OFL 1.1`) for clean Urdu glyph shaping and balanced line spacing.
- **Offline Room Persistence (`humdam_self_care.db`, v5)**:
  - Non-destructive migrations `MIGRATION_1_2`, `MIGRATION_2_3`, `MIGRATION_3_4`, and `MIGRATION_4_5` preserve existing user records safely.
  - 10 Room tables covering Diary & Voice Notes, Future Time Capsules, Daily Micro Wins, Exercise Logs, Quote Progress, Daily Habits, Check-In Conversation History, Mood Tracker Entries, Custom Timeline Events, and Trusted Contacts.
  - **Backup & Restore (v7)**: Export and import portable offline JSON backups (plus embedded `.m4a` voice files) with safe merge deduplication (`mergeWithExisting = true`) and full backward compatibility for v4–v6 backups.
- **Phase 2 Offline Wellness Modules** (Non-medical self-care tools):
  - **Mood Tracker**: 6 daily mood states (`Happy`, `Calm`, `Normal`, `Sad`, `Stressed`, `Tired`), optional personal notes, date/time selector, monthly color-coded calendar, 7/30-day trends, edit/delete.
  - **Daily Timeline**: Unified chronological view combining Diary Entries, Voice Notes, Mood Check-Ins, Exercise Completions, Smart Check-Ins, and Custom/Important Events with date navigation.
  - **Smart Voice Diary**: On-device `.m4a` voice recording (`MediaRecorder`) with pause/resume, playback progress bar, rename/edit/delete, optional manual local transcript note (never uploaded externally), and automatic cleanup of unsaved temp audio drafts.
  - **Weekly Progress Report**: 12-week selector, factual metrics from stored local data (mood averages, diary/voice counts, exercises, water/meals, check-ins), and local PDF export via `PdfDocument`.
  - **Trusted Contacts**: Local personal support directory + public emergency numbers, dialer/SMS app handoff via `ACTION_DIAL`/`ACTION_SENDTO`, and single-primary contact normalization.
- **Security & Notifications**:
  - Salted SHA-256 PIN verification (`PinSecurityHelper.kt`), offline Security Question & 8-character Recovery Key, Android `BiometricPrompt`, and WorkManager offline reminders with Quiet Hours and Quick Reply actions (`HumdamNotificationWorker` / `HumdamNotificationReceiver`).

---

## Project Structure

```text
Humdam/
├── .github/workflows/build-apk.yml               # GitHub Actions CI: unit tests, lintDebug, Debug APK, Release APK, Release AAB
├── README.md                                     # Architecture, features & build guide
├── CHANGELOG.md                                  # Phase 1–3 version history
├── RELEASE_NOTES.md                              # Humdam v4.2.0 Phase 3 release notes
├── THIRD_PARTY_FONT_LICENSE.txt                  # SIL OFL 1.1 license for Noto Naskh Arabic
├── build.gradle.kts                              # Root Gradle build (AGP 8.7.2, Kotlin 2.0.21, Compose, KSP)
├── settings.gradle.kts                           # Module resolution (:app)
├── gradle.properties                             # JVM & AndroidX build settings
├── gradlew / gradlew.bat                         # Gradle wrapper scripts
├── gradle/wrapper/gradle-wrapper.properties      # Gradle 8.9 distribution config
└── app/
    ├── build.gradle.kts                          # App module (versionCode 6, versionName "4.2.0", minSdk 26, compile/targetSdk 35)
    ├── proguard-rules.pro                        # R8 keep rules for Room entities, Gson backups/assets & WorkManager workers
    └── src/
        ├── test/java/com/humdam/app/
        │   ├── Phase2AnalyticsTest.kt            # Mood trend, timeline merge, weekly report & contact validation tests
        │   ├── PinSecurityHelperTest.kt          # Salted PIN hashing, verification & legacy migration tests
        │   ├── QuietHoursHelperTest.kt           # Quiet hours & schedule helper tests
        │   └── SmartConversationEngineTest.kt    # Offline check-in prompt/reply continuity tests
        └── main/
            ├── AndroidManifest.xml
            ├── assets/
            │   ├── licenses/NotoNaskhArabic_OFL.txt
            │   ├── motivational_quotes_100.json  # 100 EN/UR motivational quotes + Humdam reflections
            │   ├── quotes_365.json               # 365-day deterministic quote schedule
            │   └── exercises_by_disability.json  # 16 adaptive EN/UR exercises with cues & safety notes
            └── java/com/humdam/app/
                ├── MainActivity.kt               # Edge-to-edge host, PIN/Biometric gate, Liquid Glass top/bottom bars, Quick Actions
                ├── data/HumdamDatabase.kt        # Room DB v5 (migrations 1->5), DataStore, offline JSON Backup/Restore v7
                ├── util/                         # DeviceTimeManager, PinSecurityHelper, Phase2Analytics, Conversation Engine, Workers
                └── ui/
                    ├── theme/LiquidGlassComponents.kt
                    └── screens/                  # Onboarding, Home, Exercise, Diary, FutureLetters, Settings, History & 5 Phase 2 screens
```

---

## Build Requirements & Releases

| Requirement | Version |
| :--- | :--- |
| **App Version** | `4.2.0` (`versionCode = 6`) |
| **Language & UI** | Kotlin `2.0.21`, Jetpack Compose BOM `2024.11.00`, Material 3 |
| **Java / JDK** | **JDK 17** (Temurin / OpenJDK 17) |
| **Gradle / AGP** | **Gradle `8.9`**, **AGP `8.7.2`**, KSP `2.0.21-1.0.28` |
| **Android SDK** | `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26` |

### Local Build & Verification in Android Studio

1. Extract `Humdam_Complete_Project.zip` into a clean directory (no spaces/non-ASCII path issues).
2. Open the folder in **Android Studio Ladybug (or newer)** with **JDK 17**.
3. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. Run Android Lint & build Debug/Release APK and App Bundle:
   ```bash
   ./gradlew :app:lintDebug :app:assembleDebug :app:assembleRelease :app:bundleRelease
   ```
   *(If `gradle/wrapper/gradle-wrapper.jar` is not present locally, Android Studio syncs Gradle 8.9 automatically or run `gradle wrapper` / use system Gradle 8.9.)*

### GitHub Actions Automated APK & AAB Build

Push the extracted Android project to GitHub (`main` or `master` branch) and open **Actions → Build Humdam v4.2 Offline Android APK & AAB** (also supports `workflow_dispatch`). Artifacts uploaded automatically:
- `humdam-v4.2-debug-apk` (`app-debug.apk`)
- `humdam-v4.2-release-apk` (`app-release-unsigned.apk`)
- `humdam-v4.2-release-aab` (`app-release.aab` unsigned for local signing / Play Console)

---

## About Hamdam

- **App**: Humdam (ہمدم) — Personal Care & Daily Companion
- **Creator**: Muhammad Aliyaan Umar (محمد عالیان عمر)
- **App Version**: Read dynamically from installed app metadata (`PackageManager` on Android)
