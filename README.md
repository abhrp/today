# Today

A Kotlin Multiplatform (KMP) news reader app for Android and iOS, built with Clean Architecture.

Today fetches articles from a news API (via Firebase Cloud Functions), displays a paginated feed, renders full article content with HTML, and supports saving articles for offline reading.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Shared Logic** | Kotlin Multiplatform (2.5) |
| **Android UI** | Jetpack Compose |
| **iOS UI** | SwiftUI (first feed page) |
| **DI** | Koin (one graph for shared code, Android and iOS) |
| **Navigation (Android)** | Navigation Compose with type-safe routes |
| **Networking** | Ktor Client (OkHttp on Android, Darwin on iOS) |
| **Database** | SQLDelight |
| **Serialization** | kotlinx.serialization |
| **Logging** | Kermit |
| **CI/CD** | GitHub Actions |

## Project Structure

```
Today/
├── android/                    # Android platform modules
│   ├── app/                    # Application entry point, navigation, theme
│   ├── feed/                   # News feed feature (ViewModel, PagingSource, UI)
│   ├── article/                # Article detail feature (ViewModel, HTML rendering)
│   ├── browser/                # In-app WebView browser
│   └── core/                   # Shared Android components (navigation, theme, UI widgets)
├── shared/                     # Kotlin Multiplatform modules
│   ├── common/                 # Logging and small platform utilities
│   ├── domain/                 # Domain models, typed errors, use cases, repository interfaces
│   ├── data/                   # Repository implementations, data store interfaces
│   ├── remote/                 # Ktor networking, API DTOs and their mapping to domain models
│   ├── cache/                  # SQLDelight database and its mapping to domain models
│   └── main/                   # Koin graph (sharedModules) and the iOS entry point
├── iOS/                        # iOS app (SwiftUI)
├── buildSrc/                   # Dependency and version management
└── .github/workflows/          # CI configuration
```

### Architecture

The project follows **Clean Architecture** with dependencies flowing inward:

```
Presentation (Android ViewModels / iOS NewsFeed)
  └── Use Cases (shared:domain)
       └── Repositories (shared:data)
            ├── Remote (shared:remote) ── Ktor ── API
            └── Cache (shared:cache) ── SQLDelight ── Local DB
```

- **domain** holds the models (`NewsItem`, `Article`, `FeedPage`), the `Outcome`/`DomainError` result
  types, use cases (`operator fun invoke`) and repository interfaces. It has no infrastructure dependencies.
- **data** defines store interfaces in domain types and implements the repositories (remote first,
  cache fallback for feed pages and articles).
- **remote** and **cache** implement the store interfaces and keep their own types internal: API DTOs
  and SQLDelight rows are mapped to domain models where they are read. Network failures become a
  `DomainError` (`Network`, `Http(code)`, `Parsing`, `NotFound`, `Unknown`).
- **main** builds the single Koin graph (`sharedModules()`). Android adds its feature ViewModels to it
  in `TodayApplication`; iOS reaches it through `NewsFeed`.
- Android screens hold a `StateFlow` of `ViewState` and turn a `DomainError` into a localized message.

## Prerequisites

- **JDK**: 17 or 21
- **Android Studio**: Hedgehog (2023.1.1) or later
- **Android SDK**: API 34 (compileSdk), minimum API 26
- **Xcode**: 15+ (for iOS development)

## Setup

1. **Clone the repository**

   ```bash
   git clone https://github.com/abhrp/today.git
   cd today
   ```

2. **Create `local.properties`** in the project root with your API credentials:

   ```properties
   API_KEY=your-api-key
   BASE_URL=your-api-host
   BASE_PATH=/your/api/path/
   ```

   Do not quote the values: `.properties` files keep quote characters as part of the value.

3. **Add Firebase config** (Android):

   Place your `google-services.json` in `android/app/`.

4. **Build and run**

   ```bash
   ./gradlew :android:app:assembleDebug
   ```

   iOS: open `iOS/todayiOS.xcodeproj` in Xcode and run the `todayiOS` scheme (iOS 15+).
   A build phase runs `./gradlew :shared:main:embedAndSignAppleFrameworkForXcode`, which builds
   the shared code as the `TodayShared` framework, so Xcode needs a JDK on its `PATH` or
   `JAVA_HOME`.

## Build Commands

| Command | Description |
|---------|-------------|
| `./gradlew :android:app:assembleDebug` | Build Android debug APK |
| `./gradlew :android:app:assembleRelease` | Build Android release APK |
| `./gradlew build` | Build all modules |
| `./gradlew test` | Run all unit tests |
| `./gradlew :android:app:testDebugUnitTest` | Run Android unit tests |
| `./gradlew :android:app:connectedDebugAndroidTest` | Run Android instrumentation tests |
| `./gradlew :shared:common:test` | Run shared module tests (replace `common` with module name) |
| `./gradlew :shared:main:linkDebugFrameworkIosSimulatorArm64` | Build the iOS shared framework for the simulator |
| `./gradlew generateSqlDelightInterface` | Regenerate SQLDelight database interfaces |

## Module Dependency Graph

```
android:app ──┬── android:feed ──┬── shared:main ──┬── shared:domain ── shared:common
              ├── android:article │                 ├── shared:data ──┬── shared:domain
              ├── android:browser │                 ├── shared:remote ├── shared:common
              ├── android:core    │                 ├── shared:cache
              └── shared:common   └── android:core  └── shared:common
```

## Configuration

### Secrets

Secrets are managed via `local.properties` (local development) and GitHub Secrets (CI):

| Property | Description |
|----------|-------------|
| `API_KEY` | News API authentication key |
| `BASE_URL` | API server hostname |
| `BASE_PATH` | API base path |
| `GOOGLE_SERVICES_JSON` | Firebase config (CI only, the raw JSON file contents) |

### Build Variants

- **Debug**: Verbose logging (HTTP traffic logged with the API key redacted)
- **Release**: R8 minification and resource shrinking enabled; no HTTP logging, and only warnings and errors reach logcat, without exception messages or stack traces

## License

Copyright (c) Abhiroop Patel. All rights reserved.
