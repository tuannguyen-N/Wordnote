# Wordnote: roadmap

The only place that records project **progress**. The manager updates it after every task. The content and "Done when" of each step come from [section 12 of the spec](wordnote-spec.md#12-build-order) and are not repeated here.

**Now:** Step 2 is in progress, following [its plan](plans/step-2.md).

## Progress

Statuses: Not started, Awaiting plan approval, In progress, Awaiting acceptance, Done.

| Step | What the user gets | Features | Depends on | Status |
|---|---|---|---|---|
| 0 | Workflow, documents and agents ready | – | – | Done, [report](reports/step-0.md) |
| 1 | Save, find and edit words and decks | F-01, F-04, F-05 | 0 | Done, [report](reports/step-1.md) |
| 2 | Today's review, Flashcard, Typing, extra practice | F-06 to F-09 | 1 | In progress |
| 3 | Type a word and get its definition, hear it spoken | F-02, F-03 | 1 | Not started |
| 4 | Read a passage and save words from it | F-10, F-11 | 3 | Not started |
| 5 | Pomodoro | F-12 | 1 | Not started |
| – | Đánh trùm game | F-15 | 2 | Waiting for the owner's go-ahead (MK-03) |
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

Moved to [waiting-on-owner.md](waiting-on-owner.md), shared by the three leads.

## Roadmap changes

| Date | Change |
|---|---|
| 24/12/2026 | Created the roadmap, finished step 0 |
| 24/12/2026 | Step 1 plan approved. RM-01 moved to step 6 because it does not block the work |
| 24/12/2026 | Design 0.4 approved. Step 1 reopened for tasks T1-10 to T1-14. RM-02 settled by DD-04: Today keeps one button, and Typing reaches today's words through the "Chờ ôn" source |
| 24/12/2026 | Testing now depends on the risk of each task, at the owner's request |
| 24/12/2026 | The owner accepted step 1. The Đánh trùm game joins the first version (MK-01), but is not planned or built until the owner says so (MK-03) |
| 24/12/2026 | Team split into three leads, each in its own session: Dev, Design and Marketing. Pending decisions moved to their own file |
| 25/12/2026 | Step 2 plan approved with its three rules. The Đánh trùm rules (DS-02 to DS-05) are in the spec as F-15, BR-60 to BR-63 and S-17; the game still waits for MK-03 |
