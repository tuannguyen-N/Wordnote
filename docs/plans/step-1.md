# Step 1 plan: vocabulary and decks

| | |
|---|---|
| Status | Approved by the owner on 24/12/2026, including the font download. Reopened the same day for design 0.4 |
| Result | Save, find, edit and delete words and decks without a network. Meanings are typed by hand |
| Rules | BR-01 to BR-07, FL-07 (except sample decks), section 9.3 |
| Not included | Dictionary lookup, reviews, sample decks, Settings |

## Tasks

| Code | Task | Who | Depends on | Test level | Done when |
|---|---|---|---|---|---|
| T1-01 (done) | Add Room, Hilt, Navigation, DataStore, serialization | dev-data | – | Light | Build, tests and lint pass. The app opens on an emulator. The report states the versions and why they were chosen |
| T1-02 (done) | Models and repository interfaces for words, meanings and decks. Word text normalisation | dev-data | T1-01 | Light | Unit tests for BR-01, BR-02, BR-03 |
| T1-03 (done) | Room database and repository implementations | dev-data | T1-02 | Standard | Tests against real Room for BR-01 to BR-07. The schema is exported to a file |
| T1-04 (done) | Colours, type, fonts, shared components | dev-ui | T1-01 | Light | Matches mockup 0.3, including the new dark palette. Light and dark previews exist |
| T1-05 (done) | 4-tab frame, routes between screens, Back behaviour | dev-ui | T1-04 | Light | Follows section 9.3. Unfinished tabs show an empty state |
| T1-06 (done) | S-03 Vocabulary: list, search, filters | dev-ui | T1-03, T1-05 | Light | F-05. When nothing is found, it offers to add the word just typed |
| T1-07 (done) | S-06 Add/edit word and S-05 Word detail | dev-ui | T1-06 | Standard | F-01. A duplicate opens the existing word. Delete has Undo. Leaving with unsaved changes asks first |
| T1-08 (done) | S-04 Deck detail; create, rename and delete decks | dev-ui | T1-07 | Light | F-04, FL-07 |
| T1-09 (done) | Check the whole step on an emulator | tester | T1-08 | Standard | The full flow works offline, with 200% text, in light and dark, and TalkBack reads every label |

Only T1-03 and T1-07 go through the tester on their own, because mistakes there can lose the user's words. T1-09 checks the whole step in one pass. Levels are defined in `.claude/skills/run-task/SKILL.md`.

```mermaid
flowchart LR
    T1[T1-01] --> T2[T1-02] --> T3[T1-03] --> T6[T1-06]
    T1 --> T4[T1-04] --> T5[T1-05] --> T6
    T6 --> T7[T1-07] --> T8[T1-08] --> T9[T1-09]
```

The branches T1-02, T1-03 and T1-04, T1-05 run in parallel, each dev in its own worktree.

## Rebuild after design 0.4

The owner approved [design 0.4](../design/design-v0.4.md) on 24/12/2026 and asked to redo step 1 with it. Mockups: `docs/design/mockups-v0.4/screens/`.

| Code | Task | Who | Depends on | Test level | Done when |
|---|---|---|---|---|---|
| T1-10 (done) | One transaction that adds and removes words of a deck | dev-data | – | Light | A device test proves both changes happen, and neither happens on failure |
| T1-11 (done) | Shared parts: dialogs H-01 to H-04, error state, skeleton, illustrations. S-03 states | dev-ui | – | Light | Matches `s03-*` and `h0*` |
| T1-12 (done) | S-04 Deck detail, menu, empty deck, add and remove words on one screen | dev-ui | T1-10, T1-11 | Light | Matches `s04-*`. Nothing is written before "Lưu"; the line above it counts both changes |
| T1-13 (done) | S-05 Word detail and S-06 editing | dev-ui | T1-12 | Light | Matches `s05-*` and `s06-sua-tu`. No typed text is lost when a meaning folds |
| T1-14 (done) | Check the rebuilt screens on an emulator | tester | T1-13 | Standard | Main flow offline, 200% text, small screen, light and dark |

T1-10 and T1-11 run in parallel. Parts that need a later step are left out, not shown disabled; the list is in section 6 of design 0.4.

The three layout problems at 200% text from T1-09 are fixed here as well, because the new layouts touch the same places.

## Layouts for the two screens without a design

> Replaced by design 0.4. Kept to explain the first version.

**S-05 Word detail**, top to bottom:

1. Header: back button, Edit button, menu with Delete.
2. The word in `displaySmall`, its phonetic spelling and its status.
3. Primary meaning card: part of speech, Vietnamese meaning, English definition, examples. Shows the warning block when the Vietnamese meaning is missing.
4. Other meanings, one collapsed card each.
5. Decks containing the word, as chips. Note. Next review date.

The pronunciation button and saved sentences arrive in steps 3 and 4.

**S-04 Deck detail**, top to bottom:

1. Header: back button, menu with Rename and Delete deck. The + button floats, as in S-03.
2. Cover image, deck name, number of words by status.
3. Word list, reusing the word row from S-03.
4. An empty deck offers to add a new word or pick an existing one.

The "Practise this deck" button arrives in step 2.

## Permission needed with this plan

T1-04 downloads fonts to bundle in the app, from the official `github.com/google/fonts` repository, under the OFL licence:

| File | Size |
|---|---|
| `BeVietnamPro-Regular.ttf`, `-Medium.ttf`, `-SemiBold.ttf`, `-Bold.ttf` | about 135 KB each |
| `NotoSans[wdth,wght].ttf` | 2 MB. Much smaller if it can be cut down to phonetic characters |
| `OFL.txt` for both fonts | 4 KB each |
