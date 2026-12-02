# iTunesSearcher

An Android app that searches music tracks against the public iTunes Search API and shows a
detail screen for any result. Built with Jetpack Compose and a feature-based multi-module
architecture, it demonstrates a clear Data/Domain/Presentation separation, task cancellation,
an in-memory cache with TTL, and unit + UI tests.

## Public API

[iTunes Search API](https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/iTuneSearchAPI/)
— public, no API key required. Base URL `https://itunes.apple.com/`.

| Feature | Endpoint | Parameters |
| --- | --- | --- |
| Search | `GET /search` | `term`, `media=music`, `entity=song`, `limit=50` |
| Detail | `GET /lookup` | `id`, `entity=song` |

Both endpoints return the same track payload, so a single `Track` domain entity is reused by
both features.

## Requirements

- JDK/JBR 17
- Android SDK (compileSdk 37, minSdk 31)

## How to run

Open the project in Android Studio and run the `app` configuration, or from the command line:

```bash
./gradlew :app:installDebug   # build and install on a connected device/emulator
```

No API key or extra configuration is needed.

## Architecture

Feature-based multi-module architecture with a strict Data/Domain/Presentation split. `core`
modules hold infrastructure only (networking, design system); each feature (`search`, `track`)
owns its own domain, data and presentation layers. Shared Gradle logic lives in `build-logic`
convention plugins, and dependency injection is wired with Koin.

```mermaid
graph TD
    app[":app"]
    searchPres[":search:presentation"]
    trackPres[":track:presentation"]
    searchData[":search:data"]
    trackData[":track:data"]
    searchDomain[":search:domain"]
    trackDomain[":track:domain"]
    coreNetwork[":core:network"]
    coreUi[":core:ui"]

    app --> searchPres
    app --> trackPres
    app --> searchData
    app --> trackData
    app --> coreNetwork
    app --> coreUi
    searchPres --> searchDomain
    searchPres --> coreUi
    trackPres --> trackDomain
    trackPres --> coreUi
    searchData --> searchDomain
    searchData --> coreNetwork
    trackData --> trackDomain
    trackData --> coreNetwork
    searchDomain --> trackDomain
```

- **Domain** modules are pure Kotlin (no framework): entities, repository contracts and use
  cases. `search:domain` re-exports `track:domain` so the `Track` entity is shared, never
  duplicated.
- **Data** modules implement the repositories: Retrofit service, DTOs, mappers and cache. Each
  `data` module's Koin module `includes()` its `domain` module, so `:app` composes the graph
  from only the data and presentation modules.
- **Presentation** modules hold the Compose screens and `ViewModel`s, depending only on their
  `domain` module.

## Key decisions

### Task cancellation

Search is reactive. `SearchViewModel` exposes the query as a `StateFlow` and derives the UI
state with:

```kotlin
query.debounce(300).map(String::trim).distinctUntilChanged()
    .flatMapLatest { term -> searchFlow(term) }
```

`flatMapLatest` cancels the in-flight request as soon as a new query arrives, so results from a
previous search are never shown. Debounce (300 ms) and a minimum query length of 2 avoid
needless calls.

### Cache

Each `data` module keeps an in-memory cache (by query term for search, by id for detail) with a
3-minute TTL. A valid cached entry is returned without hitting the network; an expired entry is
dropped and refetched. The cache takes an injectable `java.time.Clock` (provided by Koin) so
expiry is deterministic in tests.

### Dependency injection

Koin. Pure-Kotlin modules get `koin-core` from the `jvm.library` convention plugin; each layer
declares its own module, and data modules `include` their domain module. A `verify()` test
statically checks that the whole graph resolves.

## Testing

```bash
./gradlew test                  # unit tests (domain/data/presentation + Koin graph)
./gradlew connectedAndroidTest  # UI/instrumentation tests (requires a device/emulator)
```

- **Unit tests**: cache behaviour (hit/expiry) in data modules, reactive search
  (debounce, cancellation, states) and detail states in the ViewModels, plus a Koin graph
  verification test.
- **UI tests**: Compose component tests for the detail, search and row composables, and an
  end-to-end navigation test that drives the real `NavHost` and Koin graph with fake
  repositories.

## Out of scope / possible improvements

The following were intentionally left out to keep the test focused and simple:

- **Shared TTL cache**: `TrackCache` and `SearchCache` duplicate the same TTL logic. A generic
  `InMemoryTtlCache<K, V>` could be extracted, but that would need a shared home module and was
  not worth expanding the module graph for two small caches.
- **Persistent cache**: the cache is in-memory only (enough per the spec). A Room/DataStore
  layer would survive process death and enable offline browsing.
- **Audio preview**: `Track.previewUrl` is mapped but unused; the detail screen could play the
  30s preview.
- **Richer error handling**: a single `Error` state is used. Network vs. parsing vs. empty-body
  could be distinguished to show more specific messages, with connectivity awareness.
- **Pagination**: search is capped at `limit=50`; infinite scroll with paging could be added.
- **Type-safe navigation**: routes are plain strings. Compose Navigation's type-safe routes
  (via kotlinx.serialization) would remove the stringly-typed argument.
- **Higher-resolution artwork**: the raw `artworkUrl100` is used; the detail screen could
  request a larger image by transforming the URL.
- **Localization & accessibility**: strings are English-only; translations and a full
  accessibility pass (content descriptions, larger-font layouts) would follow.
- **Code style checks**: a linter/formatter (ktlint or detekt, e.g. wired through Spotless and a
  convention plugin) could enforce a consistent code style and catch smells on every build.
- **CI**: a GitHub Actions workflow could run the unit tests, the code style checks and the
  instrumentation tests (on an emulator) on every push.
