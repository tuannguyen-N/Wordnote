# Wordnote design 0.6: Đánh trùm

| | |
|---|---|
| Status | **Approved by the owner on 24/12/2026**, including DS-02 to DS-05 |
| Date | 24/12/2026 |
| Adds | The Đánh trùm game (MK-01): 13 screens and states |
| Mockups | Open [mockups-v0.6/index.html](mockups-v0.6/index.html). Images, light and dark side by side: `mockups-v0.6/screens/<name>.png` |
| Source | [review-games.md](../marketing/research/review-games.md) |

**Not a go-ahead for Dev.** Planning and code wait for MK-03, even after this design is approved.

Everything else stays as in [0.5](design-v0.5.md), [0.4](design-v0.4.md) and [0.3](mockups/THAY-DOI.md).

## 1. The idea

The boss is the rating "Quên" as a creature. It swallows the words forgotten today; typing a word correctly takes it back. This one idea explains the rest:

1. **One health tick is one word.** The session ticks become the health bar, so health is never a separate score.
2. **The boss watches the user type.** It hangs over the edge of the sheet, where the eyes already are.
3. **The boss reacts, the user is never punished.** No lives, no timer, no score, no sound.
4. **The typing part is S-10, unchanged.** Same order, field, letter meter, hint and keyboard behaviour. Only the button says "Đánh" instead of "Kiểm tra".

## 2. New components

| Component | Description |
|---|---|
| Boss | Eight poses in `mockups-v0.6/src/boss-art.mjs`: `idle`, `smug`, `scorn`, `hit` (upper half, paws on the sheet edge), `stand`, `asleep`, `down`, `flee`. Filled paths only, so they import as VectorDrawable. The parts drawn in `ink` (ground line) follow the surface; everything else is the same in both themes |
| Health bar | Up to 10 ticks, 14 high, radius 4, gap 6. Full: `resultForgot`. Empty: 1.5 outline in `sessionTrack`. The tick just lost shows `onSessionHeader` until the next word. "Còn 5" on the right says the same in text |
| Arena | Boss 148 wide, centred, paws overlapping the sheet by 12 |
| Word block | On the endings. `surface` in light, `surfaceContainer` in dark, radius 20, 12 apart, like the blocks of B-03. Header: icon, name, number of words. "Trùm còn giữ" has the boss, 36 wide, and the Quên colour; "Đã lấy lại" has the tick and the Nhớ colour |
| Boss card | The game card of S-08, with an optional label "7 từ bị nuốt" |

| New token | Value, both themes | Use |
|---|---|---|
| `bossBody` | `#FFB3A3`, equal to `resultForgot` | Body, label background |
| `bossLine` | `#232327` | Outline, face, label text |
| `bossLight` | `#FFFFFF` | Eyes, horns, teeth, letter tiles |

A colour of its own is needed because the boss sits on a dark header and on light cards, and must look like the same creature on both.

## 3. Screens

S-17 is a proposed code for the fight and its ending. The manager decides the final code.

| Mockup | Decisions |
|---|---|
| `s08-co-trum` | Third card on Practice. Tapping it starts the fight at once, without B-01, because the words and their number are already known. B-01 does not list this game |
| `s08-it-tu`, `s08-khong-co-trum` | The boss sleeps. The card is not a button and says why. With no words saved at all, `s08-chua-co-tu` from 0.4 still applies |
| `s11-gap-trum` | Only when today's review is finished and the boss holds enough words. "Đánh trùm" is the main button and "Để sau" closes. While words remain to review, S-11 stays as in 0.4 |
| `s17-dang-danh` | Idle boss, eyes on the field |
| `s17-go-dung` | Boss hit, a letter of the word flies out, one tick lost |
| `s17-sai-lan-dau` | Boss smug. The typed text stays |
| `s17-dung-lan-hai` | Rated Mơ hồ, so no tick is lost. The message says so and that the word returns |
| `s17-goi-y` | The boss looks down with scorn: half-closed eyes, one brow up, a crooked mouth. It keeps this face until the word is answered; a wrong answer changes it to smug. The hint says beforehand that this hit will not count. Also shows a word with only an English definition |
| `s17-dap-an` | As in S-10. When the word has no return left (BR-22), the last line reads "Trùm giữ từ này đến hết trận." |
| `s17-thang` | Every word is back |
| `s17-con-trum` | More than 10 words were waiting and at least 3 are left: the main button starts the next fight |
| `s17-trum-chay` | Two separate blocks, words still held first. No immediate rematch: a gap helps more than another try right away |

Not drawn because nothing changes: a synonym (BR-32) uses the S-10 message with the idle boss; a database read error uses the shared layout `s03-loi-doc`.

**Leaving midway.** ✕ or Back returns to where the fight started, with no confirmation, because every answer is already saved (BR-33). Words taken back stay back. The card on S-08 then shows the words still held.

## 4. Small screens and large text

| Case | Rule |
|---|---|
| Height up to 800 with the keyboard open | Hide the title and the arena. A 52 wide boss and the health bar move into the top bar |
| S-10 rules for a low sheet | Apply unchanged |
| Boss card narrower than 17 × the font size | Hide the boss, keep the label |
| Word lists at 200% text | The meaning goes under the word |

## 5. Motion and TalkBack

| Moment | Motion | With animations turned off |
|---|---|---|
| Fight starts | Boss rises from behind the sheet, 300 ms | Already in place |
| Correct | Pose changes, boss shakes 6 sideways twice, 240 ms. The letter flies up 24 and fades. The tick drains | Pose and tick change at once |
| Wrong | Pose changes, boss rises 6 and settles, 200 ms | Pose changes at once |
| Won | Boss drops flat, letters pop out one by one, 500 ms in total | Final image |
| Boss flees | Boss slides out to the right and back in to its place, 400 ms | Final image |

Motion never delays input: the field and "Tiếp tục" work from the first frame.

TalkBack ignores the boss, because the text always says what happened. The health bar reads "Trùm còn 5 trong 7 máu". Answer messages are announced as in S-10. The title of an ending gets focus when it opens.

## 6. Checks

`node docs/design/mockups-v0.6/src/check.mjs` opens all 26 pages at 412×915, 360×640, and 360×780 with 200% text. Result on 24/12/2026: no problems with overflow, touch targets, contrast (100% text only) or hidden fields.

Not checked: a real Android device, TalkBack, the motion, landscape and tablets.

## 7. Decisions by the owner

Approved on 24/12/2026 as shown in the last column.

| Code | Question | Decision |
|---|---|---|
| DS-02 | Which words does the boss hold? In a review, a forgotten word returns until it is remembered, so its **last** rating is usually Nhớ | Every word rated Quên or Mơ hồ at least once today, in any game. It leaves when taken back in a fight, and returns if forgotten again after that. Empty again on a new study day. `ReviewLog` already has the data needed |
| DS-03 | When does the boss lose health? The research says "correctly without a hint", which leaves the second try open | Only for Nhớ: correct on the first try without a hint. This matches BR-22, where a word stops returning only at Nhớ |
| DS-04 | How many words make a fight? | At least 3, because with 1 or 2 the answer would come back right after being shown. At most 10, words with a Quên first; the rest wait for the next boss |
| DS-05 | Where does the game start? | S-08, and S-11 once today's review is finished. There "Đánh trùm" replaces "Xong" as the main button, and "Luyện thêm" gives way to "Để sau" |

The manager needs to update the spec: sections 2 and 4.1, FL-03, FL-04, BR-22 or a new rule for the fight, and the screen list.
