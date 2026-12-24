# Wordnote: code architecture

This document answers "where should this code go, and why". App behaviour is in [wordnote-spec.md](wordnote-spec.md). Each library is explained, in Vietnamese, in [reports/cong-cu.md](reports/cong-cu.md).

## 1. Three layers

```mermaid
flowchart TD
    UI["ui: Compose screens and ViewModels"] --> D["domain: models, rules, repository interfaces"]
    DATA["data: Room, Retrofit, DataStore"] --> D
    DI["di: Hilt binds interfaces to implementations"] --> DATA
    DI --> D
```

- `domain` is plain Kotlin and does not import Android, Room, Retrofit or Compose. The review rules can therefore be tested in seconds, without an emulator.
- `ui` and `data` do not know about each other. Both know only `domain`.
- Changing the dictionary source (OD-01) touches only `data`.

The app stays a **single module**, `:app`. The project is small, and more modules would only add configuration work for now.

## 2. Folders

Root: `app/src/main/java/com/example/wordnote/`

| Folder | Contents | Owner |
|---|---|---|
| `domain/model` | `Word`, `Meaning`, `Deck`, `Rating` and so on, named as in section 3 of the spec | dev-data |
| `domain/repository` | Repository interfaces, the contract between the two devs | dev-data |
| `domain/study` | Review schedule, daily weight, word selection (BR-10 to BR-33) | dev-data |
| `domain/time` | The study day that starts at 04:00, and a clock that tests can replace | dev-data |
| `data/local` | Room entities, DAOs and database | dev-data |
| `data/remote` | Calls to FreeDictionaryAPI.com | dev-data |
| `data/repository` | Implementations of the interfaces | dev-data |
| `di` | Hilt modules | dev-data |
| `ui/theme`, `ui/component` | Colours, type and shared components from the design | dev-ui |
| `ui/navigation` | Tabs and routes between screens | dev-ui |
| `ui/<feature>` | `today`, `vocabulary`, `word`, `deck`, `practice`, `reading`, `pomodoro`, `settings`, `onboarding` | dev-ui |

`app/src/main/res` belongs to dev-ui. Gradle files and `AndroidManifest.xml` belong to dev-data. Devs write tests for their own code and the tester adds more.

Work is split by layer so that the two devs rarely edit the same file.

## 3. How data flows

Example: the user saves a word.

```mermaid
sequenceDiagram
    participant S as WordEditScreen
    participant V as WordEditViewModel
    participant R as WordRepository
    participant DB as Room
    S->>V: Tap Save
    V->>R: saveWord(...)
    R->>DB: Write word, meanings, decks and progress in one transaction
    DB-->>R: Flow emits the new list
    R-->>V: Flow of domain models
    V-->>S: StateFlow of UiState
```

- Each screen is split into `XxxRoute`, which connects to the ViewModel, and `XxxScreen`, which only draws `UiState` and reports events. `XxxScreen` can therefore be previewed without Hilt or a database.
- Reads are `Flow`s, so every screen updates itself when the database changes.
- Room entities never leave `data`. They are converted to domain models first.

## 4. Technical decisions

| Code | Decision | Reason |
|---|---|---|
| AD-01 | Room, Hilt, Navigation Compose, Retrofit **[Decided]** | Chosen by the owner on 24/12/2026 |
| AD-02 | kotlinx.serialization for JSON and navigation arguments | One tool for both jobs |
| AD-03 | DataStore for settings | A few single values do not need a table |
| AD-04 | `java.time` for dates and times | Built in from minSdk 26, no library needed |
| AD-05 | Never upgrade AGP, Kotlin, the Compose BOM, minSdk or targetSdk on our own | The owner configures them (OD-04). A new library must have a compatible version; if there is none, stop and report |
| AD-06 | The review-schedule numbers live in one file in `domain/study` | Required by the spec, so they are easy to tune after real use |

Supporting libraries needed by the decisions above: KSP (code generation for Room and Hilt), `hilt-lifecycle-viewmodel-compose` (`hiltViewModel()`), `lifecycle-viewmodel-compose` and `lifecycle-runtime-compose` (ViewModel and state in Compose), `room-testing` and `kotlinx-coroutines-test` (tests only).

The manager must add any other library to this table before it is used.

## 5. Tests

| Type | Location | Used for |
|---|---|---|
| Unit tests | `app/src/test` | `domain`, ViewModels, repositories with fakes |
| Device tests | `app/src/androidTest` | Real Room, screen flows, accessibility |

Test names contain the rule code so they can be traced back, for example `br12_remembered_thirdTime_multipliesByEase`.
