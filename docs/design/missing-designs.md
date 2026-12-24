# Screens without a design

> **24/12/2026:** every item below now has a draft in [design-v0.4.md](design-v0.4.md), waiting for the owner's review. This list closes when the draft is approved.

Checked on 24/12/2026 against the screen list and special states in the [spec](../wordnote-spec.md) (sections 9.2 and 9.4) and the [mockups 0.3](mockups/index.html). The second mockup set, `mockups-taste`, covers no additional screens.

Already designed: S-02, S-03, S-06, S-09, S-13, S-15, B-02, B-03.

Update this file when a design is added: remove the row, and link the mockup in `mockups/index.html`.

## 1. Whole screens with no design

Ordered by the roadmap step that needs them.

| Code | Screen | Needed for | What the design must show | Rules |
|---|---|---|---|---|
| S-08 | Practice (Luyện tập) | Step 2 | The two games, recently practised decks; no words yet | FL-04 |
| B-01 | Practice setup (bottom sheet) | Step 2 | Game, source, number of words, Start | FL-04 |
| S-10 | Typing (Gõ chữ) | Step 2 | Meaning, input field, hint, progress; answers that are right, wrong, and right in meaning but another word is wanted. Keyboard open | BR-31, BR-32 |
| S-11 | Results (Kết quả) | Step 2 | Words by rating, forgotten words, continue or finish | FL-03 |
| S-12 | Reading (Đọc) | Step 4 | Library and Mine sections; Mine with no passages | BR-44, BR-45 |
| S-14 | Add or edit passage (Thêm, sửa bài) | Step 4 | Title, content, the 20,000-character limit | BR-45 |
| S-01 | Onboarding (Khởi đầu) | Step 6 | Introduction, new-word limit, sample deck | FL-01 |
| S-07 | Sample decks (Bộ từ mẫu) | Step 6 | Sample deck, number of words, preview, add to vocabulary | FL-07 |
| S-16 | Settings (Cài đặt) | Step 6 | Study, Pomodoro, appearance, information and credits | BR-50 |

## 2. Built in step 1 without a design

These work in the app and reuse the shared components. A design is optional and may change them. Current look: [step 1 report](../reports/step-1.md).

| Screen | Code | Built from |
|---|---|---|
| S-04 Deck detail (Chi tiết bộ) | `ui/deck/DeckDetailScreen.kt` | Text layout in the [step 1 plan](../plans/step-1.md) |
| S-05 Word detail (Chi tiết từ) | `ui/word/WordDetailScreen.kt` | Text layout in the step 1 plan |
| Pick existing words for a deck. Not in the spec's screen list | `ui/deck/WordPickerScreen.kt` | The word row and search field of S-03 |
| Dialogs: name a deck, delete a deck, remove a word from a deck, duplicate word, discard changes | `ui/component/DeckNameDialog.kt`, `ui/component/ConfirmDialog.kt` | Material 3 dialog with the Wordnote palette |

## 3. Missing states of designed screens

| Screen | Missing state | Needed for |
|---|---|---|
| S-03 | No words, nothing found, loading, read error. Built in step 1 with the shared empty state | Optional |
| S-06 | Several meanings typed by hand, editing an existing word. Built in step 1 | Optional |
| S-06, B-02 | Looking up a word | Step 3 (S-06), step 4 (B-02) |
| S-06, B-02 | No network, with retry | Step 3 (S-06), step 4 (B-02) |
| S-13 | Looking up a word with TalkBack | Step 4 |
| S-15 | Asking for notification permission, permission refused, end of a phase, short and long break | Step 5 |

## 4. Suggested order

S-10, S-08, B-01 and S-11 come first because step 2 needs all four. S-10 is the most complex: it has the most states and must work with the keyboard open.
