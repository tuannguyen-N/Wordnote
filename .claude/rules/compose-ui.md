---
paths:
  - "app/src/main/java/**/ui/**/*.kt"
  - "app/src/main/res/**"
---

# Compose UI

- Every screen with a ViewModel is split in two, both in `XxxScreen.kt`:
  - `XxxRoute` gets the ViewModel with `hiltViewModel()`, collects its state and passes callbacks. It contains no layout.
  - `XxxScreen` is stateless: it takes `UiState` and callbacks, never a ViewModel or `NavController`, so it can be previewed.
- Navigation keys are named `XxxDestination`, so they do not clash with `XxxRoute`.
- The ViewModel exposes one `StateFlow<UiState>`. The screen reads it with `collectAsStateWithLifecycle`.
- Take colours and type from `WordnoteTheme`. No colour codes or text sizes inside screens. No dynamic colour.
- UI text is Vietnamese and lives in `strings.xml`. Use `plurals` for text with a count.
- Icons that carry meaning have a TalkBack label. Decorative images use `contentDescription = null`.
- Touch targets are at least 48dp. Layouts must still work with 200% text.
- Every `XxxScreen` has light and dark `@Preview`s for its main states, such as content, empty and error.
- `modifier` is the first optional parameter.
