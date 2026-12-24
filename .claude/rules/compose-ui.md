---
paths:
  - "app/src/main/java/**/ui/**/*.kt"
  - "app/src/main/res/**"
---

# Compose UI

- Each screen has two parts: a function connected to the ViewModel, and a stateless function that takes `UiState` and callbacks, for previews and tests.
- The ViewModel exposes one `StateFlow<UiState>`. The screen reads it with `collectAsStateWithLifecycle`.
- Take colours and type from `WordnoteTheme`. No colour codes or text sizes inside screens. No dynamic colour.
- UI text is Vietnamese and lives in `strings.xml`. Use `plurals` for text with a count.
- Icons that carry meaning have a TalkBack label. Decorative images use `contentDescription = null`.
- Touch targets are at least 48dp. Layouts must still work with 200% text.
- Provide `@Preview` for both light and dark themes.
- `modifier` is the first optional parameter.
