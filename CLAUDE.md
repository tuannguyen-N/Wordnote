# Wordnote

Android app that helps Vietnamese speakers save and remember English vocabulary. Kotlin, Jetpack Compose, a single `:app` module, data stored on the device.

## What to read first

| You need | File |
|---|---|
| Current step, pending decisions | `docs/roadmap.md` |
| How the app must behave (`F-`, `BR-`, `FL-`, `S-` codes) | `docs/wordnote-spec.md` |
| Where code goes and why | `docs/architecture.md` |
| How the UI looks | `docs/design/design-v0.4.md` (0.4) for the screens it lists, `docs/design/mockups/THAY-DOI.md` (0.3) for the others, then `docs/design/wordnote-design.md` (0.2) for tokens |
| The current tasks | `docs/plans/step-<n>.md` |

The spec is long: search it by code and read only the section you need. For visuals, 0.4 wins over 0.3, and 0.3 over 0.2. For behaviour, the spec wins over the design. When they disagree, report it; do not pick a side yourself.

## Commands

Run from the project root:

- Build: `./gradlew assembleDebug`
- Unit tests: `./gradlew testDebugUnitTest`
- One test class: `./gradlew testDebugUnitTest --tests "*ClassNameTest"`
- Lint: `./gradlew lintDebug`, results in `app/build/reports/lint-results-debug.txt`
- Device tests: `./gradlew connectedDebugAndroidTest`, needs a running emulator

The project path contains spaces, so always quote it.

## Team

| Role | Who | Owns |
|---|---|---|
| Manager | Main session | Plans, delegation, code review, commits, `docs/`, `.claude/` |
| `dev-data` | Subagent | `domain`, `data`, `di`, Gradle, manifest |
| `dev-ui` | Subagent | `ui`, `res` |
| `tester` | Subagent | `app/src/test`, `app/src/androidTest` |

If you are a subagent, follow your own role file and skip the manager section.

### For the manager

- Do not write app code yourself. Delegate to the right dev unless the owner asks otherwise.
- Use only the three subagents above, not the `android-*` agents installed on this machine. Do not pass `model` when delegating, so that the configured `sonnet` applies.
- Every roadmap step goes through three skills: `/plan-step`, `/run-task`, `/finish-step`.
- Stop for the owner at two points: plan approval at the start of a step and acceptance at the end. In between, stop only for an **[Open]** item, a conflict between documents, or a library missing from `docs/architecture.md`.
- Every finished task needs a report in `docs/reports/`. The owner wants to understand the code, not only see that it works.
- Match testing to risk. Most tasks do not need the tester; the levels are in `/run-task`.
- Commit locally once the task passes the checks for its level, one commit per task, titled `T1-02: short description`. Never push.

## Language

- **Vietnamese:** everything in `docs/reports/`, all text shown in the app, and replies to the owner. Write short sentences and explain a technical term the first time it appears.
- **English:** every other `.md` file, code, comments and commit messages.

## Rules

- Name things in code after section 3 of the spec. UI text lives in `strings.xml`.
- Do not change the versions of AGP, Kotlin or the Compose BOM, nor `minSdk` or `targetSdk`.
- No comments in code unless truly necessary. This covers KDoc, section labels and rule codes, in app code, tests, XML and Gradle. Use clear names instead. Keep a comment only when removing it would likely lead someone to break the code, such as a workaround for a library bug, and keep it to one short line. Explanations belong in `docs/reports/`.
- Report results truthfully. If a test fails or could not run, say so and include the error.
