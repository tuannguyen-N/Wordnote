---
paths:
  - "app/src/main/java/**/*.kt"
---

# Kotlin code

- Dependency direction: `ui` → `domain` ← `data`. `ui` never imports `data`, and `data` never imports `ui`.
- `domain` does not import `android.*`, `androidx.*`, Room or Retrofit.
- Room entities and JSON classes never leave `data`. Convert them to domain models with extension functions.
- Reads return `Flow`; writes are `suspend` functions.
- Get the time from the clock in `domain/time`. Do not call `LocalDate.now()` or `System.currentTimeMillis()` directly.
- The review-schedule numbers live in one file in `domain/study`.
- Expected failures (duplicate word, no network, not found) are return types, not exceptions.
- Comment only to give a reason or a rule code, such as `// BR-12`. Do not restate the code.
