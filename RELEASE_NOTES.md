# Humdam (ہمدم) v4.2.0 — Phase 3 Production Release Notes

**Package ID:** `com.humdam.app`  
**Version Code:** `6` | **Version Name:** `4.2.0`  
**Android Compatibility:** Android 8.0+ (`minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`)  
**Offline Guarantee:** Zero `INTERNET` permission, zero telemetry, zero remote servers.

---

## Highlights in v4.2.0

1. **Safer Offline Backup Merge & Restore**:
   - Restoring with **Merge with Existing** now accurately preserves and deduplicates Exercise Logs, Micro Wins, Daily Habits, and Quote Favorites/Read state without resetting your Weekly Report or streak data, and prevents duplicate primary Trusted Contacts.
2. **Bilingual Urdu (RTL) & Accessibility Polish**:
   - Auto-mirrored previous/next calendar, timeline, and week navigation arrows in Urdu RTL mode.
   - 48dp minimum touch targets across timeline action icons and dismissible status banners.
   - Scrollable dialogs and bottom sheets so inputs and buttons never clip on smaller devices or at `1.30x` font magnification.
3. **Cleaner Voice Storage Lifecycle**:
   - Navigating away from Diary or Smart Voice Diary mid-draft automatically discards orphaned unsaved `.m4a` temporary recordings while keeping all saved recordings safely archived.
4. **Release Build & CI Readiness**:
   - Updated ProGuard keep rules (`app/proguard-rules.pro`) for Room/Gson/WorkManager compatibility.
   - Updated GitHub Actions CI workflow (`.github/workflows/build-apk.yml`) to test, lint, and output Debug APK, Release APK, and Release AAB packages.
5. **AMOLED Dark Mode (`#000000`), Layout Polish & Legal/Features Hub**:
   - Upgraded Dark Mode across every Android screen, dialog, sheet, and Web preview to Pure AMOLED Black (`#000000`) with obsidian glass surfaces (`#0D0B12`) and Purple accents (`#493052` / `#B9A5D6` / `#A8C9B5`) while preserving Light Mode (`#F7F4F8`), fixed TopBar `"Humdam"`/`"ہمدم"` clipping and bilingual CTA alignment, added `LtrIsolated` numeric isolation, preserved **Muhammad Aliyaan Umar** attribution + dynamic `App Version`, and added **Terms & Conditions**, **Privacy Policy**, and **App Features** pages linked permanently in Settings.
6. **Clean Source Archive**:
   - Packaged in `Humdam_Complete_Project.zip` with all build scripts, assets, fonts, tests, and documentation (excluding caches, secrets, and local artifacts).

---

## Verification Notice

- Static code, asset, manifest, Kotlin syntax/balance, XML validity, TypeScript compilation, and ZIP integrity checks passed cleanly.
- Native Android Gradle APK/AAB compilation (`./gradlew assembleRelease` / `bundleRelease`), JVM unit test execution, and physical device installation should be run in Android Studio (JDK 17 + Android SDK 35) or via the bundled GitHub Actions workflow.
