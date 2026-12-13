# System Architecture — StoicPulse Android

StoicPulse unifies two earlier prototype Android Studio apps (**Okapp** — classical philosophy quote feed with daily alarms, and **ExamApp** — SQLite user registration/login) into a single **MVVM + Room + Jetpack Compose + WorkManager** architecture.

---

## Layered MVVM Architecture

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Jetpack Compose + Material 3)"]
        AUTH_UI["AuthScreen"]
        FEED_UI["FeedScreen"]
        FAV_UI["FavoritesScreen (Vault)"]
        PROF_UI["ProfileScreen"]
    end

    subgraph VM["ViewModel & Reactive StateFlow Layer"]
        AUTH_VM["AuthViewModel"]
        FEED_VM["FeedViewModel"]
        FAV_VM["FavoritesViewModel"]
        PROF_VM["ProfileViewModel"]
    end

    subgraph DATA["Repository & Security Layer"]
        AUTH_REPO["RoomAuthRepository"]
        QUOTE_REPO["RoomQuoteRepository"]
        HASHER["PasswordHasher (PBKDF2WithHmacSHA256)"]
        VALIDATOR["AuthValidator"]
        PREFS["SharedPreferencesSessionStore"]
    end

    subgraph LOCAL["Persistence & Background Scheduling"]
        ROOM[("Room SQLite (AppDatabase)")]
        WORK["WorkManager (DailyQuoteWorker)"]
        NOTIF["NotificationHelper (BigTextStyle)"]
    end

    AUTH_UI --> AUTH_VM --> AUTH_REPO
    FEED_UI --> FEED_VM --> QUOTE_REPO
    FAV_UI --> FAV_VM --> QUOTE_REPO
    PROF_UI --> PROF_VM --> AUTH_REPO & QUOTE_REPO & WORK

    AUTH_REPO --> HASHER & VALIDATOR & PREFS & ROOM
    QUOTE_REPO --> ROOM
    WORK --> ROOM & NOTIF
```

---

## Room Relational Database Schema

```mermaid
erDiagram
    USERS ||--o{ USER_FAVORITES : saves
    QUOTES ||--o{ USER_FAVORITES : bookmarked_in
    USERS ||--o{ QUOTES : authors_custom

    USERS {
        long id PK
        string username
        string email UK
        string phone
        string passwordHash
        string passwordSalt
        long createdAt
    }

    QUOTES {
        long id PK
        string text
        string author
        string category
        boolean isCustom
        long createdByUserId FK
        long createdAt
    }

    USER_FAVORITES {
        long userId PK,FK
        long quoteId PK,FK
        string personalNote
        long savedAt
    }
```

---

## Key Engineering Upgrades Over the Prototype Apps

1. **Cryptographic Password Storage (`PasswordHasher`)**: Replaced plaintext SQLite password checks from the prototype with **PBKDF2WithHmacSHA256** (120,000 iterations, per-user 16-byte `SecureRandom` salt, constant-time `MessageDigest.isEqual` verification).
2. **Per-User Multi-Tenant Vault**: Composite primary keys `(userId, quoteId)` with `ON DELETE CASCADE` ensure bookmarks, personal reflections, and custom user-authored quotes stay isolated per local account.
3. **Resilient Background Scheduling (`WorkManager`)**: Upgraded `AlarmManager.setRepeating` (which resets across device reboots and gets throttled under Doze mode) to `WorkManager` unique periodic work (`ExistingPeriodicWorkPolicy.UPDATE`) plus instant test-notification triggers.
4. **Deduplicated Seed Dataset (`QuoteSeedData`)**: Normalized and expanded the original quote list (which contained duplicate entries) into **45 unique curated philosophy quotes** categorized by philosophical tradition.
5. **Declarative UI & Testability**: Replaced imperative `RecyclerView` + XML boilerplate with **Jetpack Compose + Material 3**, reactive Kotlin `Flow`/`StateFlow`, and pure-JVM unit test suites.
