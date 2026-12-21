# CLAUDE.md

## Project: Today (Kotlin Multiplatform News App)

Multi-module Kotlin Multiplatform (KMP) project for Android and iOS, following Clean Architecture.

## Tech Stack
- **Languages**: Kotlin (2.5), Swift
- **UI (Android)**: Jetpack Compose
- **UI (iOS)**: SwiftUI
- **DI**: Koin (single graph for shared code, Android and iOS)
- **Networking**: Ktor Client
- **Database**: SQLDelight (Local caching)
- **Concurrency**: Coroutines
- **Serialization**: kotlinx.serialization
- **Logging**: Kermit
- **Date/Time**: kotlinx-datetime
- **Testing**: JUnit 4 (Android/Shared), Espresso, Compose UI Test

## Project Structure
- `android/`: Android-specific modules
    - `app`: Application entry point and UI orchestration
    - `feed`, `article`, `saved`, `browser`, `core`: Feature and utility modules
- `shared/`: Multiplatform modules
    - `main`: KMP bridging and DI setup
    - `domain`: Business logic, UseCases, and Repository interfaces
    - `data`: Repository implementations and DataStore logic
    - `remote`: Ktor networking logic
    - `cache`: SQLDelight database and local storage
    - `common`: Shared utilities and data models
- `iOS/`: iOS app (SwiftUI, iOS 17+)
    - `todayiOS/Bridge`: Swift protocols over the Kotlin facades (`Today.shared` in `shared/main` iosMain); screens only see these
    - `todayiOS/App`, `Feed`, `Article`, `Saved`, `Browser`, `Common`: screens and `@Observable` models
    - `todayiOSTests` (fakes, no network), `todayiOSUITests` (live API)
- `buildSrc/`: Dependency and version management

## Build & Test Commands
- **Build Android**: `./gradlew :android:app:assembleDebug`
- **Build All**: `./gradlew build`
- **Run Tests**:
    - All: `./gradlew test`
    - Shared: `./gradlew :shared:common:test` (replace `common` with module name)
    - Android Unit: `./gradlew :android:app:testDebugUnitTest`
    - Android Instrumentation: `./gradlew :android:app:connectedDebugAndroidTest`
    - Shared on iOS: `./gradlew :shared:main:iosSimulatorArm64Test`
    - iOS app: `cd iOS && xcodebuild test -scheme todayiOS -destination 'platform=iOS Simulator,name=<iPhone>'` (add `-only-testing:todayiOSTests` to skip the live-API UI tests)
    - Native Gradle tasks and xcodebuild need full Xcode: set `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer` if `xcode-select` points at the Command Line Tools
- **SQLDelight**: `./gradlew generateSqlDelightInterface`
- **Schema changes**: never edit a released table in place; add `shared/cache/src/commonMain/sqldelight/migrations/N.sqm` and the `databases/N.db` snapshot (see README "Database migrations")

## Code Style & Architecture
- **Clean Architecture**: Separation of concerns between `domain`, `data`, and presentation layers.
- **Repository Pattern**: Data abstraction for remote and local sources.
- **UseCase Pattern**: Business logic encapsulated in single-purpose classes.
- **DI Strategy**: Shared bindings live in `shared/main` (`sharedModules()`); Android feature modules add their ViewModels in their own Koin module (`feedModule`, `articleModule`, `savedModule`), registered in `TodayApplication`. iOS uses `apiModule()` (facades in `shared/main/.../api`); every facade call goes through `guarded {}` so Swift only ever sees `AppError`.
- **Naming**: Follow standard Kotlin and Swift naming conventions.
- **Formatting**: Use 2-space indentation (common in this project's Gradle files and Kotlin source).

## Configuration
- **Secrets**: Requires `local.properties` with:
    - `API_KEY`: News API Key
    - `BASE_URL`: API Base URL
    - `BASE_PATH`: API Base Path
- **Firebase**: Requires `google-services.json` in `android/app/`.
