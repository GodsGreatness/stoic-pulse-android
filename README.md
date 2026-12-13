# StoicPulse — Philosophy Quotes, Reflection Vault & Secure Auth (Android)

[![Android CI — Build, Test & APK Artifact](https://github.com/GodsGreatness/stoic-pulse-android/actions/workflows/ci.yml/badge.svg)](https://github.com/GodsGreatness/stoic-pulse-android/actions/workflows/ci.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room SQLite](https://img.shields.io/badge/Room-SQLite%202.7-3DDC84?logo=android&logoColor=white)
![WorkManager](https://img.shields.io/badge/WorkManager-Scheduled%20Reminders-orange)

**StoicPulse** is a modern **Kotlin + Jetpack Compose + Material 3** Android application that unifies an editorial classical philosophy quote reader with multi-user local authentication, a persistent Room SQLite reflection vault, and reboot-safe WorkManager daily notifications.

---

## Key Features

- **Secure Multi-User Local Authentication**:
  - Register/Sign In backed by **Room SQLite** and **PBKDF2WithHmacSHA256** password hashing (120,000 iterations, random 16-byte salts, constant-time hash comparison).
  - Pre-seeded **1-Tap Demo Scholar Account** (`demo@stoicpulse.app` / `stoic123`) so reviewers can explore immediately.
- **Daily Philosophy Feed (`FeedScreen`)**:
  - **Daily Spotlight Card** styled with `Playfair Display` editorial serif typography.
  - **45 Deduplicated Classical & Modern Quotes** spanning *Stoicism*, *Classical Greek*, *Eastern Wisdom*, *Strategy*, and *Existential & Poetic*.
  - Real-time search, category `FilterChip` filtering, deterministic shuffle/reset, and Android system share sheets.
  - Author custom personal quotes directly into your collection.
- **Personal Reflection Vault (`FavoritesScreen`)**:
  - Per-user bookmarked quotes with inline personal journal reflections stored relationally via composite primary keys `(userId, quoteId)`.
- **Reboot-Safe Daily Reminders (`WorkManager`)**:
  - Configurable reminder hour (`7 AM`, `8 AM`, `12 PM`, `8 PM`) via `WorkManagerReminderScheduler` + Android 13+ `POST_NOTIFICATIONS` permission flow and an instant test notification trigger.

---

## Architecture & Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin 2.1 (`jvmTarget = 17`) |
| **UI & Typography** | Jetpack Compose BOM `2025.05.00`, Material 3, Playfair Display font |
| **Architecture** | Unidirectional Data Flow **MVVM** (`StateFlow`, `collectAsStateWithLifecycle`, manual DI `AppContainer`) |
| **Persistence** | **Room SQLite** (`users`, `quotes`, `user_favorites` with FKs + KSP) & `SharedPreferencesSessionStore` |
| **Security** | **PBKDF2WithHmacSHA256** salted hashing (`PasswordHasher`) + pure-Kotlin `AuthValidator` |
| **Background Jobs** | **Android WorkManager** (`DailyQuoteWorker`, `NotificationCompat.BigTextStyle`) |
| **Testing & CI** | JUnit 4, `kotlinx-coroutines-test`, Android Lint, GitHub Actions APK artifact pipeline |

See [docs/architecture.md](docs/architecture.md) for Mermaid diagrams covering the MVVM layers, Room ER schema, and evolution from the original Java prototypes (`Okapp` & `ExamApp`).

---

## Quick Start & Build Commands

### Build & Run Tests Locally
Make sure you have JDK 17+ and Android SDK (`compileSdk = 35`) configured via `ANDROID_HOME` or `local.properties`:

```bash
# Run all JVM unit tests
./gradlew testDebugUnitTest --stacktrace

# Run Android Lint checks
./gradlew lintDebug

# Build installable Debug APK (outputs to app/build/outputs/apk/debug/app-debug.apk)
./gradlew assembleDebug
```

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

### Download Pre-Built APK from CI
Every push to `main` runs GitHub Actions (`.github/workflows/ci.yml`), verifies unit tests and lint, and uploads `StoicPulse-debug-apk` as a downloadable build artifact. Tagging a release (`git tag v1.0.0 && git push --tags`) automatically publishes APKs to **GitHub Releases**.

---

## License

MIT License — see [LICENSE](LICENSE).
