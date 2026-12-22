# Today

A Kotlin Multiplatform (KMP) news reader app for Android and iOS, built with Clean Architecture.

Today fetches articles from a news API (via Firebase Cloud Functions), displays a paginated feed, renders full article content with HTML, and supports saving articles for offline reading.

- **Home**: the feed, filtered by section if wanted, with editors' picks, most viewed stories and, if the reader turns it on, news about their city or country
- **Search**: articles by text, section and order, with recent searches kept on the device
- **Saved**: articles to read offline
- **Settings**: local news on or off, and the edition that editors' picks and most viewed come from
- **Articles** end with related stories

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Shared Logic** | Kotlin Multiplatform (2.5) |
| **UI** | Compose Multiplatform, one UI for Android and iOS (17+) |
| **DI** | Koin (one graph for Android and iOS) |
| **Navigation** | Navigation Compose with type-safe routes |
| **Images** | Coil 3 |
| **Networking** | Ktor Client (OkHttp on Android, Darwin on iOS) |
| **Database** | SQLDelight |
| **Serialization** | kotlinx.serialization |
| **Logging** | Kermit |
| **CI/CD** | GitHub Actions |

## Project Structure

```
Today/
├── android/app/                # Android host: Activity, Application, Firebase
├── iOS/                        # iOS host
│   ├── todayiOS/               # SwiftUI App that shows the Compose view controller
│   └── todayiOSUITests/        # End-to-end flows against the live API
├── ui/                         # Compose Multiplatform screens
│   ├── app/                    # Root composable: theme, tabs, navigation; uiModules()
│   ├── feed/                   # Home: feed, sections, editors' picks, local news; most viewed
│   ├── article/                # Article detail (ViewModel, HTML parsing and rendering, save button)
│   ├── saved/                  # Saved articles tab (bookmarks, readable offline)
│   ├── search/                 # Search tab
│   ├── settings/               # Settings tab
│   ├── stories/                # Story lists shared by the screens: paging, rows, carousel, section filter
│   ├── browser/                # In-app browser (WebView / WKWebView)
│   └── core/                   # Theme, font, icons, strings, routes, shared widgets
├── shared/                     # Logic without UI
│   ├── common/                 # Logging, link policy and small platform utilities
│   ├── domain/                 # Domain models, typed errors, use cases, repository interfaces
│   ├── data/                   # Repository implementations, data store interfaces
│   ├── remote/                 # Ktor networking, API DTOs and their mapping to domain models
│   ├── cache/                  # SQLDelight database and its mapping to domain models
│   ├── location/               # Finds the city and country the device is in
│   └── main/                   # Koin graph (sharedModules) and the iOS framework (TodayShared)
├── buildSrc/                   # Dependency and version management
└── .github/workflows/          # CI configuration
```

### Architecture

The project follows **Clean Architecture**: every arrow points toward `shared:domain`, which depends on nothing else in the project.

#### Modules

```mermaid
flowchart TB
  subgraph platforms["Platform hosts"]
    direction LR
    app[":android:app<br/>MainActivity · startKoin"]
    ios["iOS app<br/>TodayApp.swift"]
  end

  subgraph ui["Compose Multiplatform"]
    uiapp[":ui:app<br/>TodayApp() · NavHost · uiModules()"]
    feed[":ui:feed<br/>FeedViewModel"]
    search[":ui:search<br/>SearchViewModel"]
    article[":ui:article<br/>ArticleViewModel · HTML blocks"]
    saved[":ui:saved<br/>SavedViewModel"]
    settings[":ui:settings<br/>SettingsViewModel"]
    stories[":ui:stories<br/>NewsItemsSource · story rows"]
    browser[":ui:browser<br/>WebView · WKWebView"]
    uicore[":ui:core<br/>theme · strings · routes · ViewState"]
  end

  subgraph shared["Kotlin Multiplatform"]
    main[":shared:main<br/>Koin graph (sharedModules) · iOS framework"]
    domain[":shared:domain<br/>models · Outcome / DomainError<br/>use cases · repository interfaces"]
    data[":shared:data<br/>repositories · store interfaces"]
    remote[":shared:remote<br/>Ktor · DTOs → domain"]
    cache[":shared:cache<br/>SQLDelight · rows → domain"]
    location[":shared:location<br/>PlaceFinder"]
  end

  api[("News API<br/>Cloud Function")]
  db[("SQLite<br/>today.db")]

  app -->|"TodayApp()"| uiapp
  app -->|"sharedModules()"| main
  ios -->|"TodayShared framework"| main
  main -->|"iOS only: MainViewController"| uiapp
  uiapp --> feed & search & article & saved & settings & browser
  feed & search & article --> stories
  stories & saved & settings & browser --> uicore
  feed & search & article & saved & settings -->|"use cases"| domain
  uicore -->|DomainError| domain
  main --> data & remote & cache & location
  location -->|"implements PlaceFinder"| domain
  remote & cache -->|"implement store interfaces"| data
  data --> domain
  remote -.->|HTTPS| api
  cache -.-> db
```

`:shared:common` (logging, link policy, date formatting) is used by most modules and left out of the diagram.

#### Loading a feed page

```mermaid
sequenceDiagram
  participant UI as HomeScreen
  participant VM as FeedViewModel / NewsItemsSource
  participant UC as GetNewsUseCase
  participant Repo as NewsRepositoryImpl
  participant Remote as NewsRemoteImpl
  participant Cache as NewsCacheImpl

  UI->>VM: collect PagingData
  VM->>UC: invoke(pageNo)
  UC->>Repo: getFeed(FeedQuery: page, last 5 days)
  Repo->>Remote: getFeed(query)
  alt network OK
    Remote-->>Repo: Outcome.Success(FeedPage)
    Repo->>Cache: save page (page 1 clears older pages)
  else network failed
    Remote-->>Repo: Outcome.Failure(DomainError)
    Repo->>Cache: getNewsItems(pageNo)
    Note over Repo,Cache: cached page if there is one,<br/>otherwise the error is passed up
  end
  Repo-->>VM: Outcome
  VM-->>UI: LoadResult.Page, or LoadResult.Error → message + Retry
```

- **domain** holds the models (`NewsItem`, `Article`, `FeedPage`), the `Outcome`/`DomainError` result
  types, use cases (`operator fun invoke`) and repository interfaces. It has no infrastructure dependencies.
- **data** defines store interfaces in domain types and implements the repositories (remote first,
  cache fallback for feed pages and articles).
- **remote** and **cache** implement the store interfaces and keep their own types internal: API DTOs
  and SQLDelight rows are mapped to domain models where they are read. Network failures become a
  `DomainError` (`Network`, `Http(code)`, `Parsing`, `NotFound`, `Unknown`).
- **location** implements the `PlaceFinder` of **domain**. The approximate position goes only to the
  system's geocoder; the news API gets the city and country. The position is never stored or logged, and
  search texts and places are masked in the debug HTTP log.
- **main** builds the shared Koin graph (`sharedModules()`) and, for iOS, the `TodayShared` framework:
  `startToday()` starts Koin and `MainViewController()` returns the whole UI as a view controller.
- **ui** holds every screen once, for both platforms. ViewModels expose a `StateFlow` of `ViewState`, and a
  `DomainError` becomes a localized message. Platform code (`expect`/`actual`) is limited to the web view,
  opening links and settings in other apps, the location permission and the system bars.
- Strings, the font and images are Compose resources in `ui/core`, read through the generated `Res` class.
- Article HTML is parsed into blocks that Compose draws, so nothing in an article can run scripts.

## Prerequisites

- **JDK**: 17 or 21
- **Android Studio**: Hedgehog (2023.1.1) or later
- **Android SDK**: API 34 (compileSdk), minimum API 26
- **Xcode**: 16+ with an iOS 17+ simulator (for iOS development)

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

   iOS: open `iOS/todayiOS.xcodeproj` in Xcode and run the `todayiOS` scheme (iOS 17+).
   A build phase runs `./gradlew :shared:main:embedAndSignAppleFrameworkForXcode`, which builds
   the shared code and UI as the `TodayShared` framework, so Xcode needs a JDK on its `PATH` or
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
| `./gradlew :ui:feed:test` | Run one module's tests on the JVM (any `ui` or `shared` module) |
| `./gradlew :shared:main:linkDebugFrameworkIosSimulatorArm64` | Build the iOS shared framework for the simulator |
| `./gradlew iosSimulatorArm64Test` | Run all tests on the iOS simulator, including the Compose UI tests |
| `cd iOS && xcodebuild test -scheme todayiOS -destination 'platform=iOS Simulator,name=<iPhone>'` | Run the iOS end-to-end tests (they use the live API) |
| `./gradlew generateSqlDelightInterface` | Regenerate SQLDelight database interfaces |

## Database migrations

The SQLDelight schema lives in `shared/cache/src/commonMain/sqldelight`. A released schema must not
be edited in place: change the `CREATE TABLE` in `TodayDatabase.sq` **and** add the matching
`migrations/N.sqm` (N = the version it upgrades from). Before the change, snapshot the released
schema with `./gradlew :shared:cache:generateCommonMainTodayDatabaseSchema` (writes
`databases/N.db`). `./gradlew test` runs `verifySqlDelightMigration`, which fails if the migrations
applied to the snapshots do not produce the current schema.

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

- **Debug**: Verbose logging (HTTP traffic logged with the API key, search texts and places redacted)
- **Release**: R8 minification and resource shrinking enabled; no HTTP logging, and only warnings and errors reach logcat, without exception messages or stack traces

## License

Copyright (c) Abhiroop Patel. All rights reserved.
