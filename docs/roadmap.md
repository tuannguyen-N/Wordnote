# Wordnote: roadmap

The only place that records project **progress**. The manager updates it after every task. The content and "Done when" of each step come from [section 12 of the spec](wordnote-spec.md#12-build-order) and are not repeated here.

**Now:** Step 1 is reopened to rebuild its screens after design 0.4. See the [plan](plans/step-1.md#rebuild-after-design-04).

## Progress

Statuses: Not started, Awaiting plan approval, In progress, Awaiting acceptance, Done.

| Step | What the user gets | Features | Depends on | Status |
|---|---|---|---|---|
| 0 | Workflow, documents and agents ready | – | – | Done, [report](reports/step-0.md) |
| 1 | Save, find and edit words and decks | F-01, F-04, F-05 | 0 | In progress |
| 2 | Today's review, Flashcard, Typing, extra practice | F-06 to F-09 | 1 | Not started |
| 3 | Type a word and get its definition, hear it spoken | F-02, F-03 | 1 | Not started |
| 4 | Read a passage and save words from it | F-10, F-11 | 3 | Not started |
| 5 | Pomodoro | F-12 | 1 | Not started |
| 6 | Onboarding, settings, ready to publish | F-13, F-14 | 2 to 5 | Not started |

## Preparation for each step

| Step | Screens without a design | What the owner will learn |
|---|---|---|
| 1 | S-04, S-05 | Room, Hilt, Navigation, StateFlow |
| 2 | S-08, S-10, S-11, B-01 | Algorithms in plain Kotlin, test-first work, managing a study session |
| 3 | Lookup-in-progress and network-error states of S-06 | Retrofit, network errors, the device's text-to-speech |
| 4 | S-12, S-14, looking up a word with TalkBack | Styled, tappable text in Compose |
| 5 | Permission request and end-of-phase notification | Background work, notifications, Android limits |
| 6 | S-01, S-07, S-16 | DataStore, app signing, publishing |

The full list, including missing states, is in [missing-designs.md](design/missing-designs.md). All of them are now designed in [design 0.4](design/design-v0.4.md). Any screen still without a design reuses components from the [design document](design/wordnote-design.md) and [mockup 0.3](design/mockups/THAY-DOI.md). Their layout is written into the step's plan for approval before any code.

## Pending decisions

| Code | Question | Needed before |
|---|---|---|
| RM-01 | What is the real package name, replacing `com.example.wordnote`? Google Play rejects names starting with `com.example`, and the name cannot change after publishing | Step 6. Until then keep `com.example.wordnote`; only `applicationId` has to change |
| RM-03 | In B-03, mockup 0.3 shows the English definition when a word has no Vietnamese meaning, but BR-08 requires "Chưa có nghĩa tiếng Việt". Which one? | Step 2 |
| RM-04 | Mockup 0.3 replaces the small Pomodoro bar with a round button in the top corner, but BR-53 still describes a bar on all 4 tabs. Which one? | Step 5 |
| OD-07 | Permission to use FreeDictionaryAPI.com in a published app | Step 6 |
| OD-05 | Sync | After the MVP |

## Roadmap changes

| Date | Change |
|---|---|
| 24/12/2026 | Created the roadmap, finished step 0 |
| 24/12/2026 | Step 1 plan approved. RM-01 moved to step 6 because it does not block the work |
| 24/12/2026 | Design 0.4 approved. Step 1 reopened for tasks T1-10 to T1-14. RM-02 settled by DD-04: Today keeps one button, and Typing reaches today's words through the "Chờ ôn" source |
| 24/12/2026 | Testing now depends on the risk of each task, at the owner's request |
