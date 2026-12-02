# GitHub Explorer: Android demo project

A small Android app that searches a GitHub user's public repositories and shows the details of a selected repository. It uses the **GitHub REST API**.
I use it in interviews to show the patterns used in enterprise Android apps: **Clean Architecture, MVVM, Unidirectional Data Flow, DI, and testing**.

## Tech stack

| Concern | Library |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation Compose (type-safe routes) |
| Architecture | MVVM + Clean Architecture (data / domain / presentation) |
| Async | Kotlin Coroutines, `StateFlow` |
| DI | Hilt (with KSP) |
| Networking | Retrofit, OkHttp (logging interceptor), kotlinx.serialization |
| Images | Coil |
| Unit tests | JUnit4, Mockito (+ mockito-kotlin), kotlinx-coroutines-test, Turbine, MockWebServer |
| UI tests | Compose UI Test (`androidTest`) |
| Build | Gradle Kotlin DSL, Version Catalog (`gradle/libs.versions.toml`), GitHub Actions CI |

## Run in Android Studio

1. Use Android Studio **Rabbit 2 (2026.2.2) or newer** with **JDK 17** (the bundled JBR is fine) and install the Android 17 (API 37) SDK.
2. Open the project with **File > Open** and select this folder. Android Studio reads `gradle/wrapper/gradle-wrapper.properties` and downloads Gradle 9.6.0.
3. Wait for Gradle sync, then run the **app** configuration on an emulator or device (API 24+).

The app compiles and targets Android 17 (API 37), exceeding [Google Play's current target API requirement](https://support.google.com/googleplay/android-developer/answer/11926878). Publishing also requires a signed release bundle and compliance with applicable Play policies and declarations.

Command-line tasks:
```bash
./gradlew assembleDebug          # build APK
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew connectedDebugAndroidTest  # Compose UI tests (needs emulator)
./gradlew bundleRelease          # unsigned release bundle; sign before publishing
```

## Project structure

```
app/src/main/java/com/jitu/githubexplorer
├── GitHubExplorerApp.kt        @HiltAndroidApp
├── MainActivity.kt             @AndroidEntryPoint, hosts Compose
├── core
│   ├── common                  AppResult / AppError, @IoDispatcher qualifier
│   └── network                 safeApiCall(): exception → typed error mapping
├── data
│   ├── remote                  Retrofit GitHubApi + DTOs (@Serializable)
│   ├── mapper                  DTO → domain mappers
│   └── repository              GitHubRepositoryImpl
├── domain
│   ├── model                   Pure Kotlin models
│   ├── repository              GitHubRepository interface
│   └── usecase                 GetUserReposUseCase, GetRepoDetailUseCase
├── di                          NetworkModule, RepositoryModule, DispatcherModule
└── presentation
    ├── navigation              Type-safe NavHost
    ├── repolist                Screen + ViewModel + UiState
    ├── repodetail              Screen + ViewModel + UiState (sealed)
    ├── components              Loading/Error views, AppError → string mapping
    └── theme                   Material 3 + dynamic color
```

### Data flow

```
Compose UI  ──events──▶  ViewModel  ──▶  UseCase  ──▶  Repository (interface)
    ▲                       │                               │
    └──── StateFlow<UiState>┘                   GitHubRepositoryImpl ──▶ Retrofit ──▶ GitHub API
```

## Talking points for the interview

- **Clean Architecture.** The `domain` layer is plain Kotlin and has no Android or Retrofit imports. `data` implements the domain's `GitHubRepository` interface (Dependency Inversion), so you can replace the data source (for example with Room) without touching the UI.
- **MVVM + UDF.** Each screen exposes a single immutable `UiState` through `StateFlow`. The UI sends events (`onQueryChange`, `search`, `load`) and never changes state itself.
- **State hoisting.** `RepoListRoute` (stateful, gets the ViewModel through `hiltViewModel()`) wraps `RepoListScreen` (stateless). The stateless screen is easy to preview and UI-test.
- **Lifecycle awareness.** `collectAsStateWithLifecycle()` stops collecting when the app is in the background.
- **Coroutines.**
  - `viewModelScope` cancels work automatically when the ViewModel is cleared.
  - The IO dispatcher is **injected** (`@IoDispatcher`), so tests can replace it.
  - `searchJob?.cancel()` stops an outdated search from overwriting a newer result.
  - `safeApiCall` rethrows `CancellationException` so it never swallows cancellation.
- **Error handling.** Exceptions are turned into a sealed `AppError` (Network, NotFound, RateLimited, Server, Unknown) at the data boundary. The UI maps each error to a `@StringRes` message, so it can be localized.
- **Hilt.**
  - `@Provides` supplies third-party objects (OkHttp, Retrofit, Json).
  - `@Binds` connects the repository interface to its implementation.
  - Singletons are scoped to `SingletonComponent`.
  - `@HiltViewModel` receives `SavedStateHandle` automatically.
- **Navigation.** Routes are `@Serializable` (Navigation 2.8+). Arguments arrive in the ViewModel through `SavedStateHandle`, so they survive process death.
- **Networking.**
  - An OkHttp interceptor adds the GitHub `Accept` header.
  - Body logging is turned on only in debug builds (`BuildConfig.DEBUG`).
  - `ignoreUnknownKeys` keeps parsing working when the API adds new fields.
  - The base URL is set in `BuildConfig`.
- **Build.** A version catalog holds all dependency versions, the Compose BOM keeps Compose library versions aligned, KSP is used instead of kapt for faster builds, and R8 minifies release builds.

## Testing strategy

| Test | What it shows |
|---|---|
| `GetUserReposUseCaseTest` | Business rules (sorting, trimming) tested with a Mockito-mocked repository |
| `GitHubRepositoryImplTest` | DTO → domain mapping and HTTP/IO → `AppError` mapping, using an injected test dispatcher |
| `GitHubApiTest` | Retrofit contract (path, query params, JSON parsing) checked against **MockWebServer** |
| `RepoListViewModelTest` | Loading → Success emission order with **Turbine**, error mapping, input validation |
| `RepoDetailViewModelTest` | `SavedStateHandle` arguments, success and error states |
| `RepoListScreenTest` (androidTest) | Compose UI test of the stateless screen (loading indicator, click callback) |

`MainDispatcherRule` swaps `Dispatchers.Main` for a `TestDispatcher`, so `viewModelScope` code runs on the test scheduler and the results are deterministic.

## Possible extensions (good follow-up discussion)
- Offline cache with **Room** (single source of truth) and `Flow`-based repository
- **Paging 3** for large repo lists
- Multi-module setup (`:core:network`, `:feature:repolist`, ...) with convention plugins
- Hilt instrumented tests (`@HiltAndroidTest`) with fake repository modules
- Static analysis: ktlint/detekt; code coverage with Kover/JaCoCo
