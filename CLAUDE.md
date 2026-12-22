# CLAUDE.md

## Project: Today (Kotlin Multiplatform News App)

Multi-module Kotlin Multiplatform (KMP) project for Android and iOS, following Clean Architecture.

## Tech Stack
- **Languages**: Kotlin (2.5), Swift
- **UI**: Compose Multiplatform (Material 2), shared by Android and iOS; Swift only hosts it
- **DI**: Koin (single graph for Android and iOS)
- **Images**: Coil 3
- **Networking**: Ktor Client
- **Database**: SQLDelight (Local caching)
- **Concurrency**: Coroutines
- **Serialization**: kotlinx.serialization
- **Logging**: Kermit
- **Date/Time**: kotlinx-datetime
- **Testing**: kotlin.test (JVM and iOS simulator), Compose UI tests in `ui/*/src/iosTest`, XCUITest

## Project Structure
- `android/app`: Android host (Activity, Application, Firebase)
- `ui/`: Compose Multiplatform modules
    - `app`: root composable `TodayApp()`, tabs, navigation, `uiModules()`
    - `feed`, `search`, `article`, `saved`, `settings`, `browser`: screens with their ViewModels
    - `stories`: story lists shared by the screens (paging, rows, carousel, section filter)
    - `core`: theme, icons, strings and font (`Res`), routes, shared widgets
- `shared/`: Multiplatform modules
    - `main`: DI setup and the iOS framework `TodayShared` (`startToday()`, `MainViewController()`)
    - `domain`: Business logic, UseCases, and Repository interfaces
    - `data`: Repository implementations and DataStore logic
    - `remote`: Ktor networking logic
    - `cache`: SQLDelight database and local storage
    - `location`: `PlaceFinder` implementations (device location to city and country)
    - `common`: Shared utilities and data models
- `iOS/`: iOS host (iOS 17+): `todayiOS/TodayApp.swift` shows the Compose view controller; `todayiOSUITests` runs against the live API
- `buildSrc/`: Dependency and version management

## Build & Test Commands
- **Build Android**: `./gradlew :android:app:assembleDebug`
- **Build All**: `./gradlew build`
- **Run Tests**:
    - All: `./gradlew test`
    - Shared: `./gradlew :shared:common:test` (replace `common` with module name)
    - Android Unit: `./gradlew :android:app:testDebugUnitTest`
    - Android Instrumentation: `./gradlew :android:app:connectedDebugAndroidTest`
    - On the iOS simulator, with Compose UI tests: `./gradlew iosSimulatorArm64Test`
    - iOS end to end (live API): `cd iOS && xcodebuild test -scheme todayiOS -destination 'platform=iOS Simulator,name=<iPhone>'`
    - Native Gradle tasks and xcodebuild need full Xcode: set `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer` if `xcode-select` points at the Command Line Tools
- **SQLDelight**: `./gradlew generateSqlDelightInterface`
- **Schema changes**: never edit a released table in place; add `shared/cache/src/commonMain/sqldelight/migrations/N.sqm` and the `databases/N.db` snapshot (see README "Database migrations")

## Code Style & Architecture
- **Clean Architecture**: Separation of concerns between `domain`, `data`, and presentation layers.
- **Repository Pattern**: Data abstraction for remote and local sources.
- **UseCase Pattern**: Business logic encapsulated in single-purpose classes.
- **DI Strategy**: Shared bindings live in `shared/main` (`sharedModules()`); each screen module declares its ViewModels in its own Koin module (`feedModule`, `articleModule`, `savedModule`, `searchModule`, `settingsModule`), listed in `uiModules()` in `ui/app`. Android starts Koin in `TodayApplication`, iOS in `startToday()`.
- **UI code**: Goes in `commonMain`; use `expect`/`actual` only for what Compose lacks (web view, opening other apps, location permission, system bars). Strings go in `ui/core/src/commonMain/composeResources`. Use `testTag` for elements the iOS UI tests look up.
- **Naming**: Follow standard Kotlin and Swift naming conventions.
- **Formatting**: Use 2-space indentation (common in this project's Gradle files and Kotlin source).

## API limits and privacy
- **Quota**: The news API allows 500 requests a day for all users together. Load only what the reader asks for or sees; no requests while typing.
- **Story identity**: `itemId` is new in every response; compare stories by `articleId`.
- **Private values**: Search texts and places must not reach the log; add such query parameters to `privateParams` in `LogRedaction.kt`. Device coordinates are never stored, logged or sent to the API.

## Configuration
- **Secrets**: Requires `local.properties` with:
    - `API_KEY`: News API Key
    - `BASE_URL`: API Base URL
    - `BASE_PATH`: API Base Path
- **Firebase**: Requires `google-services.json` in `android/app/`.
