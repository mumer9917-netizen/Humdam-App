# Changelog

## [4.2.4] - Minimalist Product Redesign & Layout Fixes
### Changed
- **Unified Minimalist Light & Dark System (Web & Android)**: Replaced decorative gradients, glows, backdrop blurs, and multi-palette swatches with neutral Light (`#F4F5F8` / `#FFFFFF`) and Dark (`#0F1117` / `#181B22`) surfaces paired with a single slate accent (`#1E293B`), crisp `1dp`/`1px` hairline borders, nested corner radii (`16dp` outer / `8dp` inner), and `24dp` section spacing.
- **Line Icons & Actionable Statuses Only**: Standardized line icons (`Lucide` `1.75px` on Web, crisp Material icons on Android) and removed decorative/non-actionable pill badges and sparkle icons.
- **Flat Card Hierarchy & State-Driven Motion**: Flattened nested cards into single bordered containers separated by `1dp`/`1px` dividers or borderless inset blocks, and replaced all looping animations with state-triggered `150–220ms` ease-out transitions.
- **Layout & Overlap Fixes**: Fixed `DiaryScreen` `"Save Privately"` text wrapping next to `"Record Voice"`, expanded `HomeScreen` bottom navigation/FAB clearance (`navClearance = 196.dp`), and unified Web & Android visual parity.

## [4.2.0] - Phase 3 Final Audit, Optimization & Production Release
### Fixed
- **Offline Backup Merge Integrity (`HumdamDatabase.kt`)**: Fixed `importOfflineBackupJson(..., mergeWithExisting = true)` skipping `microWins` and `exerciseLogs`; added deduplicated merge for `microWins`, `exerciseLogs`, `quoteProgress`, and `dailyHabits`, plus single-primary normalization for merged `trustedContacts`.
- **RTL Navigation & Text Formatting**: Replaced directional `ChevronLeft` / `ChevronRight` icons in `MoodTrackerScreen`, `DailyTimelineScreen`, and `WeeklyReportScreen` with `Icons.AutoMirrored.Rounded.KeyboardArrowLeft` / `KeyboardArrowRight`, and replaced `→` in Weekly Report range text with RTL-safe `–`.
- **Small Screen & Large Font (`1.30x`) Dialog Scrolling**: Added `.verticalScroll(rememberScrollState())` to `PinRecoveryDialog`, `Restore Backup Preview` dialog, `Quick Action` bottom sheet (`MainActivity`), Mood edit dialog (`MoodTrackerScreen`), Timeline event dialog (`DailyTimelineScreen`), Voice note edit dialog (`SmartVoiceDiaryScreen`), and Trusted Contact editor dialog (`TrustedContactScreen`).
- **Accessibility Touch Targets**: Raised interactive icon buttons in `DailyTimelineScreen` (`32.dp` -> `48.dp`) and `LiquidGlassStatusBanner` (`40.dp` -> `48.dp`) to meet Material 48dp minimum touch targets.
- **Audio Temp-File Leak Prevention**: Updated `SmartVoiceDiaryScreen` and `DiaryScreen` `DisposableEffect` cleanup via `rememberUpdatedState` to delete unsaved `.m4a` draft files if the user leaves the screen without saving.
- **Worker & Compiler Cleanup**: Removed identical redundant `if/else` branch in `HumdamNotificationWorker.kt` and unused `@OptIn(ExperimentalLayoutApi::class)` annotations on `WeeklyReportScreen.kt` and `TrustedContactScreen.kt`.

### Changed
- **Pure AMOLED Dark Mode (`#000000`) & Glassmorphism Overhaul**: Replaced the legacy blue theme and slate dark surfaces with Pure AMOLED Black (`#000000`) main canvas, obsidian dark cards/dialogs/bottom-sheets (`#0D0B12` / `#16131F` / `#0E0C14`), Deep Plum (`#493052`), Soft Lavender (`#B9A5D6`), and Sage Mint (`#A8C9B5`) accents, while preserving Light Mode (`#F7F4F8` / `#302538`).
- **Dark Mode Contrast & Typography Fixes**: Resolved black/low-contrast text and icon issues on Dark Mode cards, dialogs, tabs, and onboarding screens using explicit `#F5F0F7` / `#CBC2D6` dark tokens and `#302538` / `#5C4F66` light tokens.
- **Header, Splash, CTA & RTL/LTR Layout Polish**: Fixed TopBar `"Humdam"` / `"ہمدم"` clipping on narrow screens, added Splash title, stacked wide action CTAs cleanly below headers on Onboarding/Diary/Time Capsule/Trusted Contacts, isolated numeric countdowns/dates/phones/versions with `LtrIsolated` (`dir="ltr"`), and eliminated FAB/floating bottom-navigation overlap via `navClearance`.
- **International Terms, Privacy Policy & Features Pages**: Added `LegalAndFeaturesScreen.kt` (Android) and `LegalFeaturesView.tsx` (Web) linked permanently from Settings, detailing non-medical companion terms, zero-internet `AndroidManifest.xml` privacy transparency (GDPR & CCPA aligned), and verified offline features.
- **Quick Actions & About Hamdam**: Redesigned the floating Quick Actions modal sheet with AMOLED obsidian glass tiles and maintained the clean **About Hamdam** card displaying creator **Muhammad Aliyaan Umar** and dynamically loaded `App Version`.
- Strengthened `app/proguard-rules.pro` for Room, Gson backup models, and WorkManager worker classes.
- Expanded `.github/workflows/build-apk.yml` to run `:app:testDebugUnitTest`, `:app:lintDebug`, `:app:assembleDebug`, `:app:assembleRelease`, and `:app:bundleRelease` (AAB).
- Expanded `Phase2AnalyticsTest.kt` unit tests and updated documentation (`README.md`, `CHANGELOG.md`, `RELEASE_NOTES.md`).

---

## [4.1.0] - Phase 2 Five Offline Wellness Modules & UI/UX Redesign
- Implemented **Mood Tracker**, **Daily Timeline**, **Smart Voice Diary**, **Weekly Progress Report** (including PDF export), and **Trusted Contacts**.
- Upgraded Room DB schema from v4 to v5 (`MIGRATION_4_5`) and backup schema to v7.
- Migrated PIN verification to salted SHA-256 (`PinSecurityHelper`) with offline Security Question + Recovery Key support.
- Completed Phase 1 Liquid Glass visual system overhaul, High Contrast mode, Font Scale control, and Urdu/English RTL polish.
