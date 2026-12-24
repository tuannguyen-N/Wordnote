# Wordnote design 0.5

| | |
|---|---|
| Status | **Approved by the owner on 24/12/2026**, including DS-01. Build from it |
| Date | 24/12/2026 |
| Adds | The states of the small Pomodoro button, and the running states of the Pomodoro card on Today |
| Mockups | Open [mockups-v0.5/index.html](mockups-v0.5/index.html). Images, light and dark side by side: `mockups-v0.5/screens/<name>.png` |

Everything else stays as in [0.4](design-v0.4.md) and [0.3](mockups/THAY-DOI.md). No new colour, type or spacing token.

## 1. Decisions this version draws

| Code | Decision by the owner, 24/12/2026 | Drawn in |
|---|---|---|
| RM-03 | In B-03, a word without a Vietnamese meaning shows its English definition, at most two lines, with no warning | Mockup 0.3 already shows it: [b03-tu-da-on-dai](mockups/b03-tu-da-on-dai.html). Nothing to redraw |
| RM-04 | The small Pomodoro is a round button in the top corner of Vocabulary, Practice and Reading. Today uses its Pomodoro card. There is no bar above the navigation bar | This version |
| DS-01 | The button stays after a phase ends, until the user starts the next phase or finishes | This version |

## 2. Round button

48 × 48, at the right end of the tab header. It grows with the text up to 64 at 200%. The ring is 3 wide on a `surfaceContainerHigh` track and fills with the elapsed time of the current phase. Tapping it opens S-15; it never pauses or resumes. It is absent while the timer is idle.

| State | Icon | Ring | TalkBack |
|---|---|---|---|
| Focus | Timer | `onSurface` | "Đang tập trung, còn 18 phút 24 giây" |
| Paused, in focus | Pause | `outline`, not moving | "Pomodoro đã tạm dừng, còn 18 phút 24 giây" |
| Short or long break | Cup | `onSurface` | "Đang nghỉ, còn 3 phút 12 giây" |
| Phase ended (DS-01) | Check on a `primary` disc | Full | "Xong chặng 2, mở Pomodoro để nghỉ" |

TalkBack reads the time only when the button gets focus, not every second. The button also shows on the empty, loading and error states of the three tabs, because the timer does not depend on their data. It does not show on Deck detail, Word detail or any other screen that is not the root of a tab.

## 3. Pomodoro card on Today

The card keeps its size and place. The icon on the left and the title follow the state. The second line gives the time left, with tabular figures. The ring surrounds the arrow on the right. The whole card is one touch target and opens S-15. While idle it stays as in mockup 0.3.

## 4. Mockups

| Mockup | Shows |
|---|---|
| `nut-pomodoro` | Every state of the button and the card. A reference sheet, not a screen of the app |
| `s08-dang-tap-trung` | S-08, focus |
| `s03-tam-dung` | S-03, paused |
| `s12-dang-nghi` | S-12, break |
| `s02-dang-tap-trung` | S-02, focus |

## 5. Checks

`node docs/design/mockups-v0.5/src/check.mjs` opens all 10 pages at 412×915, 360×640, and 360×780 with 200% text. Result on 24/12/2026: no problems with overflow, touch targets or contrast.

Not checked: S-02 and S-03 at 200% text, because they reuse 0.3 pages with fixed text sizes. Their button and card were checked at 200% on the other pages. Also not checked: a real Android device and TalkBack.

## 6. Settled question

**DS-01**, approved on 24/12/2026. BR-53 covers a timer that is running or paused, but not the moment after a phase ends, while the app waits for the next tap (BR-51). The button stays, in the "Phase ended" state above, until the user starts the next phase or finishes.
