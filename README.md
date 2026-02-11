# Rick and Morty — Kotlin Coroutines Showcase

A small Android app that consumes the [Rick and Morty API](https://rickandmortyapi.com/api) to demonstrate advanced (but practical) Kotlin coroutines patterns within a clean architecture.

## How to Run

1. Open in Android Studio (Hedgehog+)
2. Sync Gradle
3. Run on emulator or device (minSdk 26)
4. No API key needed — the Rick and Morty API is public

## Architecture

```
app/
├── di/              → Hilt modules (network, bindings)
├── navigation/      → NavHost setup
├── RickAndMortyApp  → @HiltAndroidApp
core/
├── common/          → AppResult, AppError, DispatcherProvider, retry, bounded concurrency
├── network/         → safeApiCall (centralized error mapping)
feature/characters/
├── data/
│   ├── remote/      → Retrofit API, DTOs, mappers
│   └── repository/  → CharacterRepositoryImpl
├── domain/
│   ├── model/       → Character, Episode, CharacterPage, CharacterFilter
│   ├── repository/  → CharacterRepository interface
│   └── usecase/     → GetCharacters, SearchCharacters, GetCharacterDetail
└── presentation/
    ├── list/        → CharacterListViewModel + CharacterListScreen
    ├── detail/      → CharacterDetailViewModel + CharacterDetailScreen
    ├── components/  → StatusIndicator, ErrorContent, LoadingContent
    └── model/       → UiState, UiEvent, UiMapper
```

## Coroutine Highlights

| Pattern | Where | Why |
|---|---|---|
| **StateFlow** | ViewModels → `uiState` | Hot stream for UI state; survives config changes |
| **Channel + receiveAsFlow** | ViewModels → `events` | One-time events (navigation, snackbar); buffered so events aren't lost |
| **debounce + distinctUntilChanged + flatMapLatest** | CharacterListViewModel search pipeline | Prevents excessive API calls; cancels in-flight search on new query |
| **supervisorScope** | GetCharacterDetailUseCase | Partial failure: episode fetch can fail without cancelling character fetch |
| **coroutineScope + Semaphore** | `mapAsync` utility | Bounded parallel execution for batch operations |
| **retryWithBackoff** | SearchCharactersUseCase | Exponential backoff for transient failures only; non-retryable errors return immediately |
| **Structured cancellation** | viewModelScope everywhere | Leaving a screen cancels all in-flight work automatically |
| **DispatcherProvider** | Repository, use cases | Testable dispatcher injection; tests use TestDispatcher |

## Layer Boundaries

- **Domain** has zero Android dependencies — pure Kotlin
- **Data** maps `Dto → Domain` via explicit mapper functions
- **Presentation** maps `Domain → UiModel` via explicit mapper functions
- **Error flow**: `IOException/HttpException → AppError (data) → user message (presentation)`

## Tech Stack

- Kotlin 2.0, Coroutines 1.9, Flow
- Retrofit + OkHttp + Kotlinx Serialization
- Hilt for DI
- Jetpack Compose + Navigation Compose
- Coil for image loading
- JUnit + kotlinx-coroutines-test for testing

## Tests

```bash
./gradlew test
```

- `SearchCharactersUseCaseTest` — use case with fake repository
- `UiMapperTest` — error → user message mapping
- `RetryUtilsTest` — retry/backoff behavior with transient vs non-retryable errors
