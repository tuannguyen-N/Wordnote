# Wordnote

Android app that helps Vietnamese speakers save and remember English vocabulary. Kotlin, Jetpack Compose, a single `:app` module, data stored on the device.

## What to read first

| You need | File |
|---|---|
| Current step | `docs/roadmap.md` |
| Questions waiting for the owner | `docs/waiting-on-owner.md` |
| How the app must behave (`F-`, `BR-`, `FL-`, `S-` codes) | `docs/wordnote-spec.md` |
| Where code goes and why | `docs/architecture.md` |
| How the UI looks | Newest first, each for what it lists: `docs/design/design-v0.6.md` (Đánh trùm game only), `design-v0.5.md` (small Pomodoro button, Pomodoro card on Today), `design-v0.4.md` (most screens), `mockups/THAY-DOI.md` (0.3, the other screens), `wordnote-design.md` (0.2, tokens) |
| The current tasks | `docs/plans/step-<n>.md` |

The spec is long: search it by code and read only the section you need. For visuals, the newer design version wins. Design 0.6 is approved but is not a go-ahead: plan or build nothing from it until the owner settles MK-03 in `docs/waiting-on-owner.md`. For behaviour, the spec wins over the design. When they disagree, report it; do not pick a side yourself.

## Commands

Run from the project root:

- Device tests: `./gradlew connectedDebugAndroidTest`, needs a running emulator

The project path contains spaces, so always quote it.

## Team

Three leads, each in its own session. The owner talks to each one directly. A session is the manager unless it was started with `/lead-design` or `/lead-marketing`.

| Role | Who | Owns |
|---|---|---|
| Manager (Dev lead) | Main session, by default | Plans, delegation, code review, `.claude/`, `CLAUDE.md`, and `docs/` except the two folders below |
| Design lead | Main session, `/lead-design` | `docs/design/` |
| Marketing lead | Main session, `/lead-marketing` | `docs/marketing/` |
| `dev-data` | Subagent | `domain`, `data`, `di`, Gradle, manifest |
| `dev-ui` | Subagent | `ui`, `res` |
| `tester` | Subagent | `app/src/test`, `app/src/androidTest` |
| `researcher` | Subagent of the Marketing lead | Nothing. It reads the web and reports |

If you are a subagent, follow your own role file and skip the sections for leads and for the manager.

### For every lead

- Edit only what your role owns. If something else has to change, tell the owner which lead should do it. Leads hand over through files, never by editing each other's folders.
- Only the owner changes behaviour. Put proposals and questions in `docs/waiting-on-owner.md`, with your recommendation. When the owner asks what is waiting for them, answer from that file and the roadmap.
- That file has one real copy, in the main checkout: the first path of `git worktree list`. Edit it there even when you work in a worktree, and commit it alone: `git commit -m "<title>" -- docs/waiting-on-owner.md`.
- The Design and Marketing leads work in their own worktree. Once the owner approves the result, commit it there with a title starting `Design:` or `Marketing:`, then merge the branch into `main` from the main checkout. If Git refuses or reports a conflict, abort the merge and tell the owner.
- The owner follows the project on a dashboard that reads `docs/` live (`.claude/scripts/dashboard/server.py`). Keep the headings and table columns of the roadmap, the plans and `waiting-on-owner.md`. The manager runs `server.py check` before committing a change to codes, updates the Vietnamese text in `codes.json`, then runs `server.py stamp <codes>`.
- In the main checkout, stage files by name. Another lead may have unfinished work there.
- Never push.

### For the manager

- Do not write app code yourself. Delegate to the right dev unless the owner asks otherwise.
- Use only `dev-data`, `dev-ui` and `tester`, not the `android-*` agents installed on this machine. Do not pass `model` when delegating, so that the configured `sonnet` applies.
- Every roadmap step goes through three skills: `/plan-step`, `/run-task`, `/finish-step`.
- Stop for the owner at two points: plan approval at the start of a step and acceptance at the end. In between, stop only for an **[Open]** item, a conflict between documents, or a library missing from `docs/architecture.md`.
- Every finished task needs a report in `docs/reports/`. The owner wants to understand the code, not only see that it works.
- Match testing to risk. Most tasks do not need the tester; the levels are in `/run-task`.
- Commit locally once the task passes the checks for its level, one commit per task, titled `T1-02: short description`. Never push.

## Language

- **Vietnamese:** everything in `docs/reports/`, `docs/waiting-on-owner.md`, the texts for users in `docs/marketing/`, all text shown in the app, and replies to the owner. Write short sentences and explain a technical term the first time it appears.
- **English:** every other `.md` file, code, comments and commit messages.

## Rules

- Name things in code after section 3 of the spec. UI text lives in `strings.xml`.
- Do not change the versions of AGP, Kotlin or the Compose BOM, nor `minSdk` or `targetSdk`.
- No comments in code unless truly necessary. This covers KDoc, section labels and rule codes, in app code, tests, XML and Gradle. Use clear names instead. Keep a comment only when removing it would likely lead someone to break the code, such as a workaround for a library bug, and keep it to one short line. Explanations belong in `docs/reports/`.
- Report results truthfully. If a test fails or could not run, say so and include the error.
