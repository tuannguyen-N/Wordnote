# Step 2 plan: review and practice

| | |
|---|---|
| Status | Approved by the owner on 25/12/2026, including the three rules at the end |
| Result | The user reviews due words with Flashcard, practises any words with Flashcard or Typing, and sees the result. Everything works offline |
| Features | F-06, F-07, F-08, F-09 |
| Rules | BR-10 to BR-16, BR-20 to BR-23, BR-30 to BR-33, FL-03, FL-04 |
| Design | [0.4](../design/design-v0.4.md) for S-08, S-10, S-11, B-01 and the S-04 button; [0.3](../design/mockups/THAY-DOI.md) for S-02, S-09 and B-03 |
| Done when | Every rule from BR-10 to BR-33 has an automated test (section 12 of the spec) |
| Not included | Pronunciation (step 3), passages as a source (step 4), the Pomodoro card (step 5), Settings and sample decks (step 6), the Đánh trùm game (MK-03) |

Parts that belong to a later step are left out of the screens, never shown disabled.

## Tasks

| Code | Task | Who | Depends on | Test level | Done when |
|---|---|---|---|---|---|
| T2-01 | Study day, `Rating`, schedule, daily weight. Interface `PracticeRepository`. All numbers in one file | dev-data | – | Deep | Unit tests, written first, for BR-10 to BR-13, BR-20 and BR-23, including the 1, 3, 8, 20, 50, 125, 313 example, the limits of `ease` and weight, and 03:59 against 04:00 |
| T2-02 | Building a session: due words, new-word limit, weighted draw, words that come back. Grading typed answers, synonyms, hiding the answer | dev-data | T2-01 | Standard | Unit tests for BR-14, BR-15, BR-21, BR-22, BR-31, BR-32. The random source is replaceable, so tests are repeatable |
| T2-03 | Database version 2 with a migration. `RoomPracticeRepository` saves an answer in one transaction | dev-data | T2-02 | Deep | A device test migrates a version 1 database with no word, meaning, deck or date lost. The 8 required tests in section 12 pass on real Room. The manifest locks the app to portrait (DS-06) |
| T2-04 | Shared study-session frame and S-09 Flashcard | dev-ui | T2-02 | Light | Matches `s09-*`. Rating buttons appear only after the flip. The session continues after the system closes the app |
| T2-05 | S-10 Typing | dev-ui | T2-04 | Standard | Matches `s10-*`. The field, the message and the main button stay visible with the keyboard open, also at 200% text |
| T2-06 | S-11 Results | dev-ui | T2-05 | Light | Matches `s11-*`. Back never returns to a question |
| T2-07 | S-08 Practice, B-01 setup, "Luyện bộ này" on S-04 | dev-ui | T2-03, T2-06 | Light | Matches `s08-*` and `b01-*`. Start is locked with its reason when no word can be studied |
| T2-08 | S-02 Today and B-03 | dev-ui | T2-07 | Light | Matches `s02-*` and `b03-*`, without the parts of later steps. Counts change after a session and on a new study day |
| T2-09 | Check the whole step on an emulator | tester | T2-08 | Standard | Full flow offline: review, leave midway, reopen, results, extra practice. 200% text, small screen, light and dark. Rotating a phone does not turn the screen |

```mermaid
flowchart LR
    T1[T2-01] --> T2[T2-02] --> T3[T2-03] --> T7[T2-07]
    T2 --> T4[T2-04] --> T5[T2-05] --> T6[T2-06] --> T7 --> T8[T2-08] --> T9[T2-09]
```

T2-03 runs in parallel with T2-04 to T2-06, each dev in its own worktree. Until T2-03 is merged, the UI uses a fake repository in tests and previews.

T2-01 and T2-03 are Deep because a mistake there silently gives every word a wrong date, or loses saved words.

## Database version 2

| Change | Why |
|---|---|
| `word_progress` gains `ease`, `streak`, `lapses` | BR-12. Existing words get the starting values 2.5, 0, 0 |
| New table `review_logs` | One row per answer: game, rating, scheduled or not, time, study day |
| New table `daily_practice` | Weight, last rating and number of answers per word and study day (BR-16, BR-20) |
| `decks` gains `lastPracticedAt` | S-08 lists recently practised decks. Not in section 6 of the spec yet; added there with T2-03 |

`DailyPractice` is keyed by study day, so weights return to 1 without any clean-up job (BR-23).

## How the rules are read

These follow from the spec and are written down so that both devs read them the same way:

- A new word is due (section 3), so its first answer is a scheduled review even in extra practice. It then counts towards the limit of 10 new words.
- The study day uses the device's time zone at the moment of the answer.
- Words that come back in a session (BR-22) are extra practice, because the first answer already moved the date (BR-11).
- On S-11, "Ôn tiếp" starts the next session of today's review with the same game. "Luyện thêm" opens B-01.
- The new-word limit stays 10 until Settings exists (step 6).

## Rules approved with this plan

Approved on 25/12/2026 and written into the spec (BR-31, BR-32, FL-04).

| # | Question | Decision | Why |
|---|---|---|---|
| 1 | BR-32: when do two words have "the same primary meaning"? | Split the Vietnamese meaning at commas, semicolons and slashes. One shared part is enough | *happy* "vui, mừng" and *glad* "mừng" would otherwise be marked wrong |
| 2 | BR-31: which forms of the word are hidden in examples before step 3 brings the real list of forms? | The word itself and its regular endings: *-s, -es, -ed, -ing, -er, -est, -ly*, with the usual spelling changes. Irregular forms such as *went* for *go* are not hidden until step 3 | Good enough without a word list |
| 3 | B-01 with "Chờ ôn" and "Tất cả": how many words? | At most 20 per session, then S-11 offers to continue | BR-15 already limits a review session to 20 |

No new library and no file to download. The illustrations come from the approved mockups.
