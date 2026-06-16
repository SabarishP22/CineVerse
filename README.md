# CineVerse

CineVerse is a movie discovery app built with **Kotlin Multiplatform** and **Compose Multiplatform**. A single shared UI and business-logic layer powers Android, iOS, Desktop (JVM), and Web (Wasm/JS), so the same screens and features run across every target.

---

## Development Stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin 2.4 |
| UI | Compose Multiplatform 1.11, Material 3 |
| Architecture | Clean Architecture — `domain`, `data`, `presentation` |
| State management | ViewModel + `StateFlow` |
| Navigation | Navigation Compose (type-safe routes) |
| Async | Kotlin Coroutines |
| Serialization | Kotlinx Serialization (JSON) |
| Image loading | Coil 3 (`coil-compose` + `coil-network-ktor3`) |
| Build | Gradle (Kotlin DSL), AGP 9 |

### Project modules

| Module | Purpose |
|--------|---------|
| [`app/shared`](./app/shared) | Shared Compose UI, ViewModels, navigation, and design system |
| [`core`](./core) | Domain models, use cases, repository, API service, and Ktor HTTP client |
| [`app/androidApp`](./app/androidApp) | Android application entry point |
| [`app/iosApp`](./app/iosApp) | iOS application entry point (SwiftUI shell + shared framework) |
| [`app/desktopApp`](./app/desktopApp) | Desktop (JVM) application entry point |
| [`app/webApp`](./app/webApp) | Web application entry point (Wasm / JS) |
| [`server`](./server) | Optional Ktor server (placeholder, not used by the client app) |

---

## APIs & Networking

### External API

CineVerse uses **[JSON Fakery](https://jsonfakery.com)** as its movie data source.

| Endpoint | Method | Description |
|----------|--------|-------------|
| `https://jsonfakery.com/movies/paginated` | `GET` | Paginated movie list |

**Query parameters**

| Parameter | Type | Description |
|-----------|------|-------------|
| `page` | `Int` | Page number (default page size: 20) |

**Response fields used:** `current_page`, `last_page`, `total`, `per_page`, and `data[]` (movie objects with `id`, `original_title`, `original_language`, `overview`, `poster_path`, `backdrop_path`, `release_date`, `vote_average`, `casts`, etc.).

Poster, backdrop, and cast profile images are loaded directly from the URLs returned in the API response.

### Client-side data (no extra API calls)

These features work on the in-memory movie cache populated from pagination — they do not call separate endpoints:

| Feature | How it works |
|---------|--------------|
| Movie details | Resolved from cache; falls back to page 1 fetch if needed |
| Search | Filters cached movies by title, overview, or language |
| Similar movies | Scored locally by language, rating, and popularity |
| Category filters | Filters cached movies by language on the Home screen |

### API tooling (Ktor Client)

All HTTP calls go through **Ktor Client** with platform-specific engines:

| Platform | Ktor engine |
|----------|-------------|
| Android | `ktor-client-okhttp` |
| iOS | `ktor-client-darwin` |
| Desktop (JVM) | `ktor-client-java` |
| Web (JS / Wasm) | `ktor-client-js` |

**Installed Ktor plugins**

- `ContentNegotiation` — JSON deserialization via `kotlinx-serialization-json`
- `Logging` — request/response logging (`LogLevel.INFO`)

The HTTP client is created in [`HttpClientFactory.kt`](./core/src/commonMain/kotlin/com/kmp/cineverse/core/network/HttpClientFactory.kt) and wired through [`MovieApiService`](./core/src/commonMain/kotlin/com/kmp/cineverse/data/remote/MovieApiService.kt) → [`MovieRepositoryImpl`](./core/src/commonMain/kotlin/com/kmp/cineverse/data/repository/MovieRepositoryImpl.kt).

Coil reuses the same Ktor client for image fetching via `KtorNetworkFetcherFactory`.

---

## Screens

All screens live in shared code under `app/shared/src/commonMain/kotlin/com/kmp/cineverse/presentation/`.

### 1. Home (`HomeScreen`)

- Hero carousel with featured movies
- Category chips (filter by language)
- Horizontal rows: Trending, Popular, Recently Released
- Infinite scroll pagination
- Search bar shortcut to the Search screen
- Shared-element transitions into Details

### 2. Details (`DetailsScreen`)

- Backdrop hero with poster and rating
- Overview, release year, and cast row
- Similar movies section
- Shared-element transitions from Home
- Sticky watch button on scroll

### 3. Search (`SearchScreen`)

- Real-time search over cached movies
- Grid layout of results
- Navigate to Details (pops back to Home on selection)

**Navigation graph:** `Home` → `Details` | `Search` → `Details`  
Defined in [`CineVerseNavGraph.kt`](./app/shared/src/commonMain/kotlin/com/kmp/cineverse/presentation/navigation/CineVerseNavGraph.kt).

---

## Cross-Platform Effectiveness

| Platform | Status | Notes |
|----------|--------|-------|
| **Android** | Fully supported | Native Compose; min SDK 24, target SDK 36. Best-tested mobile target. |
| **iOS** | Fully supported | Shared Compose UI in a static `Shared` framework; run from Xcode via [`app/iosApp`](./app/iosApp). |
| **Desktop (JVM)** | Fully supported | Compose Desktop with hot-reload support. Ideal for development and demos. |
| **Web (Wasm)** | Supported | Recommended web target — faster startup and better performance in modern browsers. |
| **Web (JS)** | Supported | Fallback for older browsers; slower than Wasm. |

### What is shared vs platform-specific

| Shared (`commonMain`) | Platform-specific |
|-----------------------|-------------------|
| All 3 screens and UI components | HTTP client engine per platform |
| ViewModels, navigation, theme | App entry points (`MainActivity`, `main.kt`, iOS `ContentView`) |
| Domain, data, and API layers | Platform context for Coil image loading |

Roughly **90%+ of app code is shared** across targets. Platform folders mainly provide entry points and Ktor/Coil engine bindings, which keeps behavior consistent while still using native networking stacks.

---

## Running the apps

Use the run configurations in your IDE, or run these Gradle commands:

- **Android:** `./gradlew :app:androidApp:assembleDebug`
- **Desktop:**
  - Hot reload: `./gradlew :app:desktopApp:hotRun --auto`
  - Standard: `./gradlew :app:desktopApp:run`
- **Server:** `./gradlew :server:run`
- **Web:**
  - Wasm (recommended): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
  - JS (legacy browsers): `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- **iOS:** Open [`app/iosApp`](./app/iosApp) in Xcode and run.

## Running tests

- Android: `./gradlew :app:shared:testAndroidHostTest`
- Desktop: `./gradlew :app:shared:jvmTest`
- Server: `./gradlew :server:test`
- Web Wasm: `./gradlew :app:shared:wasmJsTest`
- Web JS: `./gradlew :app:shared:jsTest`
- iOS: `./gradlew :app:shared:iosSimulatorArm64Test`

---

## Learn more

- [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)
- [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform)
- [Kotlin/Wasm](https://kotl.in/wasm/)
- [Ktor Client](https://ktor.io/docs/client.html)
