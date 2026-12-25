# Wordnote: product spec

| | |
|---|---|
| Version | 0.5, translated to English with no change in behaviour |
| Updated | 24/12/2026 |
| Status | Awaiting the owner's approval |
| Covers | Features, business flows, data, screens, navigation |
| Does not cover | Visual design ([design](design/wordnote-design.md)), code structure and libraries ([architecture.md](architecture.md)) |

## 1. How to use this document

This is the official source for how Wordnote **behaves**. Each point carries one of three labels:

- **[Decided]**: the owner has decided. Do not change it without asking.
- **[Proposed]**: a default chosen by the author. You may build it now, but the owner can change it.
- **[Open]**: no decision yet, see [section 11](#11-od-items). Ask before building anything that depends on it.

Anything without a label is [Proposed]. The Vietnamese design documents use [Chốt], [Đề xuất] and [Mở] for the same three labels.

For agents:

- Use the names in [section 3](#3-terms) in code.
- Cite codes as you work: `F-xx` (feature), `BR-xx` (rule), `FL-xx` (flow), `S-xx` and `B-xx` (screen, sheet or dialog), `OD-xx` (owner decision).
- When a new request contradicts this document, ask the owner and update the document before writing code.
- Text in Vietnamese quotation marks or in brackets after a name is the wording shown in the app.

## 2. Overview

Wordnote is an Android app that helps Vietnamese speakers save English words and remember them for the long term. The core loop:

> Meet a new word → save it with its meaning → review it just before forgetting → meet it again while reading.

### Decisions made

| Topic | Decision |
|---|---|
| Languages | English → Vietnamese |
| Definitions | Looked up automatically through FreeDictionaryAPI.com and filled in. The user can edit them or type their own. The app warns when there is no Vietnamese meaning |
| Future direction | May be published for people learning English through English, so the English definition is always saved alongside the Vietnamese meaning |
| Storage | On the device, no account. The data is designed so that sync can be added later |
| Passages | Pasted by the user, and a library built into the app |
| Review method | Spaced repetition |
| Games in the first version | Flashcard and Typing. Đánh trùm is also decided for this version, but planning and building it wait for the owner's go-ahead (MK-03) |
| Pomodoro | A separate tool that does not know what the user is studying |
| Grouping | A word can belong to several decks but has only one learning progress |
| Words without a Vietnamese meaning | Still reviewed if they have an English definition |
| Words with several meanings | One card per word. The user picks the primary meaning |
| Practice results | A due word updates its review schedule. A word that is not due only changes how often it appears that day |
| Navigation | 4 tabs: Today (Hôm nay), Vocabulary (Từ vựng), Practice (Luyện tập), Reading (Đọc) |
| Release | Google Play, for the general public |

## 3. Terms

| Term | In the app | Name in code | Meaning |
|---|---|---|---|
| Word | Từ | `Word` | An English word or phrase the user has saved |
| Meaning | Nghĩa | `Meaning` | One sense of a word: part of speech, Vietnamese meaning, English definition, examples |
| Primary meaning | Nghĩa chính | `primaryMeaning` | The meaning shown on the card during review. Each word has exactly one |
| Deck | Bộ từ | `Deck` | A group of words named by the user |
| Progress | Tiến độ | `WordProgress` | How well a word is remembered, and its review schedule |
| Due date | Lịch ôn | `dueDate` | The date a word must be reviewed again |
| Due | Đến hạn | `isDue` | A new word not yet studied, or a word whose `dueDate` ≤ today |
| Scheduled review | Ôn chính thức | `ScheduledReview` | An answer that changes the review schedule |
| Extra practice | Luyện thêm | `ExtraPractice` | An answer that does **not** change the review schedule |
| Daily weight | Trọng số ngày | `dailyWeight` | How likely a word is to appear, valid for that day only |
| Rating | Mức nhớ | `Rating` | `FORGOT` (Quên), `VAGUE` (Mơ hồ), `REMEMBERED` (Nhớ) |
| Study day | Ngày học | `studyDate` | From 04:00 to 03:59 the next day in device time, so late-night study counts for the previous day |
| Passage | Đoạn văn | `Passage` | A text to read, from the library or pasted by the user |
| Study session | Phiên học | `StudySession` | One run of Flashcard or Typing, from start to the results screen |
| Focus session | Phiên tập trung | `FocusSession` | One focus phase of the Pomodoro |

A study session and a focus session are separate concepts and never refer to each other.

## 4. Features

### Use case diagram

Who uses the app and for what. It only redraws the features in 4.1 and adds no behaviour; if the two differ, the table wins.

```mermaid
flowchart LR
    U(("Learner"))

    subgraph APP["Wordnote"]
        subgraph VOC["Vocabulary"]
            F01(["F-01 Save words"])
            F04(["F-04 Decks"])
            F05(["F-05 Search and filter"])
            F03(["F-03 Pronunciation"])
            F02(["F-02 Look up definitions"])
        end
        subgraph PRA["Practice"]
            F06(["F-06 Today's review"])
            F09(["F-09 Extra practice"])
            F07(["F-07 Flashcard"])
            F08(["F-08 Typing"])
        end
        subgraph REA["Reading"]
            F10(["F-10 Read passages"])
            F11(["F-11 Manage passages"])
        end
        subgraph OTH["Other"]
            F12(["F-12 Pomodoro"])
            F13(["F-13 Onboarding"])
            F14(["F-14 Settings"])
        end
    end

    API(("FreeDictionaryAPI.com"))
    TTS(("Device text-to-speech"))

    U --- F01 & F04 & F05 & F03
    U --- F06 & F09
    U --- F10 & F11
    U --- F12 & F13 & F14

    F01 & F10 -. can use .-> F02
    F06 & F09 -. done with .-> F07 & F08
    F02 --- API
    F03 --- TTS
```

- **Circles** are actors: people or outside systems that interact with the app. There is one kind of user, because the app has no accounts.
- **"can use"** marks an optional step ("extend" in UML): a word can be saved, or a passage read, without looking anything up.
- **"done with"** means Flashcard and Typing are the two forms a review or practice session can take.

### 4.1. First version (MVP)

| Code | Feature | Description |
|---|---|---|
| F-01 | Save words | Add, edit and delete words. No duplicates. A word can be saved before it has a meaning |
| F-02 | Look up definitions | Fills in the English definition, the Vietnamese meaning if there is one, phonetic spelling, part of speech and examples, when adding a word or tapping one in a passage |
| F-03 | Pronunciation | Uses the device's English text-to-speech, because the dictionary API has no audio |
| F-04 | Decks | Create, rename and delete decks. Add words to a deck or remove them |
| F-05 | Search and filter | Search by word or meaning. Filter by deck, status, no meaning at all, no Vietnamese meaning |
| F-06 | Today's review | Due words plus new words within the daily limit. Look back at the words reviewed that day |
| F-07 | Flashcard | See the word, flip the card, rate your own memory |
| F-08 | Typing | See the meaning, type the English word, the app grades it |
| F-09 | Extra practice | Choose words to practise at any time, including words that are not due |
| F-10 | Read passages | Read a text with saved words marked. Tap a word to look it up and save it |
| F-11 | Manage passages | Browse the built-in library. Paste, edit and delete your own texts |
| F-12 | Pomodoro | Focus and break timer that keeps running outside the app |
| F-13 | Onboarding | Short introduction, daily number of new words, add the sample deck |
| F-14 | Settings | New-word limit, Pomodoro lengths, light or dark theme, data credits, privacy policy |
| F-15 | Đánh trùm | A typing game to take back the words forgotten that day (BR-60 to BR-63). Waits for the owner's go-ahead (MK-03) |

### 4.2. After the first version

Do not build these in the MVP, but do not block them either:

- More games: multiple choice, matching, listen and choose.
- Saving a word by selecting text in another app.
- Daily review reminders by notification.
- Statistics: study streak, words mastered, focus time.
- Export and import to a file.
- English-only mode that shows only English definitions.
- Passages grouped by level and topic.
- Accounts and sync between devices, possibly with Firebase (OD-05).

## 5. How the features relate

```mermaid
flowchart LR
    Dict["Definition lookup F-02"]
    Read["Reading F-10"]
    Vocab["Words and decks F-01, F-04"]
    Prog["Progress and schedule"]
    Today["Today's review F-06"]
    Extra["Extra practice F-09"]
    Modes["Flashcard F-07, Typing F-08"]
    Pomo["Pomodoro F-12"]

    Dict -->|fills in meanings| Vocab
    Read -->|looks up the tapped word| Dict
    Read -->|saves the word with its sentence| Vocab
    Vocab -->|marks saved words| Read
    Vocab -->|new words| Prog
    Prog -->|due words| Today
    Prog -->|daily weight| Extra
    Today --> Modes
    Extra --> Modes
    Modes -->|rating| Prog
    Pomo
```

Four points shape the whole design:

1. **Vocabulary is the centre.** Reading and the dictionary bring words in. Practice takes words out.
2. **Only practice changes progress.** Reading a passage, viewing a word or editing a meaning never changes the schedule.
3. **Flashcard and Typing are two faces of one mechanism.** Both return only a `Rating`. Future games follow the same rule.
4. **Pomodoro stands alone.** It neither reads nor writes vocabulary data.

### Who reads and writes what

| Feature | Words, meanings | Decks | Progress | Passages | Focus sessions |
|---|---|---|---|---|---|
| Save words | Write | Write | Create | – | – |
| Decks | Read | Write | Read | – | – |
| Today's review, extra practice | Read | Read | Write | Read | – |
| Reading | Read; write through Save words | Read | – | Write the read status | – |
| Pomodoro | – | – | – | – | Write |

## 6. Data model

This is a conceptual model, not the database schema.

```mermaid
erDiagram
    WORD ||--o{ MEANING : "has"
    WORD }o--o{ DECK : "belongs to"
    WORD ||--|| WORD_PROGRESS : "has"
    WORD ||--o{ REVIEW_LOG : "logs"
    WORD ||--o{ DAILY_PRACTICE : "per day"
    WORD ||--o{ WORD_CONTEXT : "met in"
    PASSAGE |o--o{ WORD_CONTEXT : "contains"
    FOCUS_SESSION
```

| Entity | Main attributes |
|---|---|
| `Word` | `text`, `normalizedText` (unique), `ipa`, `forms`, `note`, `sourceUrl` |
| `Meaning` | `partOfSpeech`, `meaningVi`, `definitionEn`, `examples`, `isPrimary`, `order` |
| `Deck` | `name`, `description` |
| `WordProgress` | `status`, `dueDate`, `intervalDays`, `ease`, `streak`, `lapses` |
| `ReviewLog` | `mode`, `rating`, `isScheduled`, `answeredAt`, `studyDate` |
| `DailyPractice` | `studyDate`, `dailyWeight`, `lastRating`, `answerCount` |
| `Passage` | `title`, `content`, `origin` (`LIBRARY`/`USER`), `readAt` |
| `WordContext` | `sentence`, references to the word and the passage |
| `FocusSession` | `startedAt`, `endedAt`, `plannedMinutes`, `completed` |

So that sync can be added later without reworking the data, every entity the user creates has: an `id` that is a UUID generated on the device, `createdAt`, `updatedAt`, and `deletedAt` (marked as deleted instead of removed). **[Proposed]**

## 7. Business rules

### 7.1. Words and decks

- **BR-01. No duplicates.** `normalizedText` is the text with extra spaces removed and converted to lower case. Adding a word that already exists opens the existing word and lets the user add decks or meanings. It never creates a second copy.
- **BR-02. What can be studied.** **[Decided]** A word can be studied when its primary meaning has a Vietnamese meaning **or** an English definition. A word with neither can be saved but never enters a review. Vocabulary has two filters: "Thiếu nghĩa" (has neither) and "Chưa có nghĩa Việt" (no Vietnamese meaning).
- **BR-03. Primary meaning.** The first meaning is the primary one. If it is deleted, the next one takes its place.
- **BR-04. Respect the user's data.** A lookup result never overwrites what the user has typed.
- **BR-05. Decks.** A word belongs to zero, one or several decks. Deleting a deck does not delete its words.
- **BR-06. Deleting a word.** A deleted word disappears from every deck and review list. An Undo button appears right after deleting.
- **BR-07. Editing a word.** Editing a meaning, note or deck does not reset progress.

### 7.2. Definition lookup

Source: `GET https://freedictionaryapi.com/api/v1/entries/en/{word}?translations=true`. **[Decided, for now]**

- **BR-08. Missing Vietnamese warning. [Decided]** Vietnamese belongs to each meaning, not to the whole word. A meaning without it shows "Chưa có nghĩa tiếng Việt" right there. If the primary meaning lacks it, show a warning with a field for the user to type one, but never block saving. Exception: in B-03 a word without a Vietnamese meaning shows its English definition, at most two lines, with no warning.
- **BR-09. Choosing a meaning.** Keep the dictionary's order. Show the first 5 meanings of each part of speech and a button for more (*run* has 70 meanings). Do not move meanings that have Vietnamese to the top, because they may be minor ones: *run* has only "chảy", which matches the sense "to flow".

API behaviour to handle, checked on 24/12/2026:

| Behaviour | Handling |
|---|---|
| An unknown word still returns status 200, with empty `entries` | Treat empty `entries` as not found |
| It is case-sensitive: *Happy* returns a person's name | Look up the lower-case form first, then the form the user typed |
| Inflected forms have their own entry, such as "present participle and gerund of run" | Recognise the base form from this pattern and suggest saving the base form |
| `forms` lists the word's forms (*runs*, *running*) | Save them, to mark the word in passages |
| There is no audio | Use the device's text-to-speech |
| The limit is 1,000 requests per hour per IP address; beyond it the status is 429 | Look up only when the user confirms the word, not on every keystroke. On 429, tell the user to try again later |

Lookup must sit behind a common interface so that the source can change without affecting the rest.

### 7.3. Review schedule

The principles are **[Decided]**. The numbers are approved as starting values and may be tuned later, so keep them in a single place in the code.

- **BR-10. When an answer is a scheduled review.** It is a scheduled review if the word was due just before the answer, in either Flashcard or Typing, from any tab. Every other answer is extra practice.
- **BR-11. At most once a day.** After a scheduled review, `dueDate` is always tomorrow or later. If the word appears again that day, it is extra practice.
- **BR-12. Computing the next date.** `dueDate` = today + `intervalDays`. Starting values: `ease` 2.5, `streak` 0, `intervalDays` 0.

| Rating | `streak` | New `intervalDays` | New `ease` |
|---|---|---|---|
| Forgot (Quên) | reset to 0 | 1 | minus 0.2 (minimum 1.3) |
| Vague (Mơ hồ) | unchanged | the larger of 1 and `intervalDays` × 1.2 | minus 0.15 (minimum 1.3) |
| Remembered (Nhớ) | plus 1 | new `streak` = 1: 1 day; = 2: 3 days; from 3 on: the larger of `intervalDays` + 1 and `intervalDays` × old `ease` | plus 0.05 (maximum 2.5) |

Round to the nearest whole number, with 0.5 rounded up. The longest interval is 365 days. `lapses` goes up by 1 when a word that is no longer New is forgotten.

Example of a word that is always remembered: reviewed again after 1, 3, 8, 20, 50, 125 and 313 days.

- **BR-13. Status.** Derived from progress; the user never sets it. In the app: NEW is "Mới", LEARNING is "Đang học", MASTERED is "Đã thuộc".

```mermaid
stateDiagram-v2
    [*] --> NEW: Word saved
    NEW --> LEARNING: First scheduled review
    LEARNING --> MASTERED: Interval of 21 days or more
    MASTERED --> LEARNING: Interval under 21 days
```

- **BR-14. New-word limit.** Today's review adds at most 10 new words a day (can be changed in Settings). New words studied through extra practice also count towards the limit but are never blocked, because the user chose them.
- **BR-15. Order of today's review.** The most overdue words first, then new words in the order they were saved. A session has at most 20 words; when it ends, offer to continue.
- **BR-16. Looking back at today's words. [Decided]** The "từ đã ôn hôm nay" card opens dialog B-03. The details below are **[Proposed]**:
  - A word counts when it has at least one answer in the current study day, including extra practice. Each word counts once.
  - The rating shown is `DailyPractice.lastRating`. Order: Forgot, Vague, Remembered.
  - The dialog is for viewing only and changes neither the schedule nor the daily weight. Tapping a word opens Word detail.
  - Hide the card when no word has been reviewed that day.

### 7.4. How often a word appears during the day

The principle is **[Decided]**: practising a word that is not due never shifts its schedule, but remembering or forgetting it decides whether it appears less or more often in the rest of that day's practice. The numbers are also starting values that may be tuned later.

- **BR-20. Weight.** Every word starts the study day with `dailyWeight` = 1. After **every** answer, including scheduled reviews:

| Rating | Weight | Effect |
|---|---|---|
| Forgot | × 2 | Appears more often |
| Vague | × 1.5 | Appears slightly more often |
| Remembered | × 0.5 | Appears less often |

  Limited to between 0.25 and 4, so no word disappears completely or takes over a session.

- **BR-21. Picking words for extra practice.** Draw at random, with probability proportional to `dailyWeight`. A word is not picked twice when the initial list is built.
- **BR-22. Repeating within a session.** A word rated Forgot or Vague returns after at least 3 other cards, at most 3 times per session, and stops once it is rated Remembered. If fewer than 3 cards remain, put it at the end of the session.
- **BR-23. End of the day.** On a new study day, weights return to 1. Extra practice today has no effect on tomorrow.

**Example.** The word *reluctant* is due on Friday. Today is Tuesday, and the user does extra practice and chooses Forgot. It is still due on Friday. Its weight rises from 1 to 2, so it is twice as likely to appear in Tuesday's next practice. That time the user chooses Remembered, and the weight goes back to 1. On Wednesday morning everything starts afresh.

### 7.5. Grading

- **BR-30. Flashcard.** Front: the word, phonetic spelling, pronunciation button. Back: the Vietnamese of the primary meaning, the English definition, examples, and the other meanings collapsed. Without a Vietnamese meaning, the English definition takes its place. The three buttons Quên, Mơ hồ and Nhớ appear only after the card is flipped.
- **BR-31. Typing.** Show the Vietnamese of the primary meaning, or the English definition if there is none, with the part of speech and the number of letters. If the definition or an example contains the word itself or one of its forms, replace it with "____" so that the answer is not revealed. **[Decided]** The forms hidden are the word itself and its regular endings *-s, -es, -ed, -ing, -er, -est, -ly* with the usual spelling changes. Irregular forms, such as *went* for *go*, are hidden once lookup saves the word's `forms` (F-02). Matching ignores letter case and extra spaces.

| Typed answer | Rating |
|---|---|
| Correct on the first try, no hint | Remembered |
| Correct on the second try, or with a hint (the hint shows the first letter) | Vague |
| Wrong twice, or the user taps "Không nhớ" | Forgot |

- **BR-32. Synonyms.** If the user types a different saved word that has the same primary meaning, the app says "Đúng nghĩa, nhưng đang cần một từ khác" and does not count it as wrong. **[Decided]** Two words have the same primary meaning when their Vietnamese meanings, split at commas, semicolons and slashes, share at least one part: *happy* "vui, mừng" and *glad* "mừng".
- **BR-33. Save immediately.** Every answer is saved at once. Leaving midway loses nothing already done.

### 7.6. Reading

- **BR-40.** Tapping a word looks up the exact form in the text, then the base form if nothing is found (*running* → *run*). When saving, suggest the base form and let the user change it.
- **BR-41.** A word saved while reading keeps the sentence that contained it. The sentence appears in Word detail.
- **BR-42.** Saved words, including the inflected forms that can be recognised, are marked in the text with both colour and underline.
- **BR-43.** Reading never changes the schedule or the daily weight.
- **BR-44.** **[Decided]** The first version has 1–2 library passages to try out the flow, with no levels or topics.
- **BR-45.** Library passages are read-only. Passages pasted by the user can be edited and deleted, up to 20,000 characters. Deleting a passage does not delete saved words or their sentences.

### 7.7. Pomodoro

- **BR-50.** By default, 25 minutes of focus, a 5-minute short break, and a 15-minute long break after 4 phases. Can be changed in Settings and applies from the next phase.
- **BR-51.** When a phase ends, notify the user and wait for them to start the next one.
- **BR-52.** There is only one timer. It stays correct when the user leaves the app, turns off the screen, or the system closes the app. Compute the remaining time from the end time; do not count down in memory.
- **BR-53. [Decided]** While the timer runs or is paused, a round button in the top corner of Vocabulary, Practice and Reading shows its progress and opens S-15. Today shows the same state on its Pomodoro card. When a phase ends, the button stays and becomes a check mark on a dark disc until the user starts the next phase or finishes; the card on Today changes too. During a study session or while reading, hide the button; the end of a phase only sends a notification and never interrupts the user.
- **BR-54.** Only a focus phase that runs to the end counts as completed.

### 7.8. Đánh trùm

**[Decided]** on 24/12/2026 (DS-02 to DS-05). Planning and building wait for MK-03. The look is in [design 0.6](design/design-v0.6.md).

- **BR-60. Words the boss holds.** Every word rated Forgot or Vague at least once in the current study day, in any game. A word leaves when it is taken back in a fight, and returns if it is rated Forgot or Vague again after that. On a new study day the boss holds nothing.
- **BR-61. Taking a word back.** Answers are graded as in Typing (BR-31, BR-32). Only Remembered, which means correct on the first try without a hint, takes the word back and costs the boss one health. After any other rating the word returns by BR-22.
- **BR-62. Size of a fight.** From 3 to 10 words, those with a Forgot that day first. The rest wait for the next fight. With fewer than 3 words there is no fight.
- **BR-63. Where a fight starts.** From S-08, without B-01, and from S-11 once today's review is finished and the boss holds enough words. On S-11, "Đánh trùm" is then the main button and "Để sau" closes the screen.

## 8. Business flows

### FL-01. First launch

1. A short introduction to Wordnote.
2. Choose the number of new words a day: 5, 10, 15 or 20. The default is 10.
3. Add the sample deck, or skip it.
4. Go to the Today tab. With the sample deck, the user can review right away; otherwise the screen explains how to add the first word.

No account is required and no permission is requested here.

### FL-02. Add a word

```mermaid
flowchart TD
    A["Tap add, type a word"] --> B{"Already saved?"}
    B -->|Yes| C["Open the existing word, allow adding decks or meanings"]
    B -->|No| D["Look up the definition"]
    D --> E{"Result?"}
    E -->|Primary meaning has Vietnamese| F["Fill it in, user picks meanings"]
    E -->|Primary meaning is English only| G["Fill in the English definition, warn that Vietnamese is missing"]
    E -->|Not found or network error| H["Type it by hand or retry"]
    F --> I["Choose decks, save"]
    G --> I
    H --> I
    I --> J{"Has Vietnamese or an English definition?"}
    J -->|Yes| K["Status New, ready to study"]
    J -->|No| L["Listed under the filter Thiếu nghĩa"]
```

Lookup must never block saving: the Save button works as soon as the word has text.

### FL-03. Today's review

1. The Today tab shows the number of due words and new words.
2. Tap **Ôn ngay** to use Flashcard. To review the same words by Typing, open B-01 and choose the source **Chờ ôn** (FL-04).
3. The app builds the list from BR-14 and BR-15.
4. Each answer is handled as follows:

```mermaid
flowchart TD
    A["User answers"] --> B["Convert to a rating"]
    B --> C{"Is the word due?"}
    C -->|Yes| D["Update the schedule, BR-12"]
    C -->|No| E["Keep the schedule"]
    D --> F["Update the daily weight, BR-20"]
    E --> F
    F --> G["Save to the review log"]
    G --> H{"Forgot or Vague?"}
    H -->|Yes| I["Put it back in the session, BR-22"]
    H -->|No| J["Next word or results"]
    I --> J
```

5. The results show the number of words at each rating and list the forgotten ones. Each word counts once, by its **first** answer in the session. If words remain, offer to continue; if not, offer extra practice, or Đánh trùm when BR-63 applies.

### FL-04. Extra practice

1. Start from the Practice tab, a deck, a passage or the results screen. Đánh trùm skips steps 2 and 3, because the boss already decides the words (BR-60, BR-62).
2. Choose the game, the source (all words, one deck, the words of one passage, or **Chờ ôn**) and the number of words: 5, 10, 20 or all, 10 by default.
3. The app draws words using BR-21. The list may mix due and not-due words. **Chờ ôn** is different: it uses the list and order of today's review (BR-14, BR-15). **[Decided]** With **Chờ ôn** and "all", a session still has at most 20 words, then S-11 offers to continue.
4. Each answer follows the same diagram as FL-03.

If the source has no word that can be studied, the Start button is disabled and gives the reason, for example "3 từ trong bộ này chưa có nghĩa".

### FL-05. Learn words from a passage

1. Open a library passage, or paste a new one.
2. Saved words are already marked.
3. Tap a word and the lookup sheet slides up without leaving the passage.
4. For a new word, choose the meaning and decks, then save. For a saved word, show its saved meaning and status.
5. Tap **Đã đọc xong**. If the passage has saved words, the app offers **Luyện các từ trong bài**, which leads to FL-04.

### FL-06. Pomodoro

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Focus: Start
    Focus --> FocusPaused: Pause
    FocusPaused --> Focus: Resume
    Focus --> FocusDone: Time is up
    FocusDone --> Break: Start break
    FocusDone --> Focus: Skip break
    Break --> BreakDone: Time is up
    Break --> Focus: Skip break
    BreakDone --> Focus: Next phase
    Focus --> Idle: Stop
    FocusPaused --> Idle: Stop
    FocusDone --> Idle: Finish
    Break --> Idle: Stop
    BreakDone --> Idle: Finish
```

The first time the user taps Start, the app explains why before asking for notification permission. If it is refused, the timer still runs but cannot notify in the background, and the screen says so.

### FL-07. Manage decks

1. Create a deck with a name, or install the sample deck.
2. Add words: create a new word in the deck, or tap **Thêm, bỏ từ** to tick the words that belong to it. That one screen adds and removes, and shows how many words will change before saving, so there is no confirm dialog.
3. Delete a deck: the dialog states "Từ trong bộ vẫn được giữ lại".

Installing the sample deck copies its words into the user's vocabulary with status New. Words the user already has are only linked to the deck; their meanings and progress stay as they are.

## 9. Screens and navigation

### 9.1. Navigation map

```mermaid
flowchart TD
    ON["S-01 Onboarding"] --> T1
    subgraph Tabs["4 main tabs"]
        T1["S-02 Today"]
        T2["S-03 Vocabulary"]
        T3["S-08 Practice"]
        T4["S-12 Reading"]
    end
    T1 --> POMO["S-15 Pomodoro"]
    T1 --> SET["S-16 Settings"]
    T1 --> FC["S-09 Flashcard"]
    T1 --> TY["S-10 Typing"]
    T1 --> ADD["S-06 Add or edit word"]
    T1 --> RV["B-03 Words reviewed today"]
    RV --> WD
    T2 --> ADD
    T2 --> WD["S-05 Word detail"]
    T2 --> DK["S-04 Deck detail"]
    T2 --> SMP["S-07 Sample decks"]
    DK --> WD
    DK --> ADD
    WD --> ADD
    DK --> PS["B-01 Practice setup"]
    T3 --> PS
    PS --> FC
    PS --> TY
    FC --> RES["S-11 Results"]
    TY --> RES
    T3 --> BOSS["S-17 Đánh trùm"]
    RES --> BOSS
    T4 --> RD["S-13 Reader"]
    T4 --> PE["S-14 Add or edit passage"]
    RD --> LK["B-02 Lookup sheet"]
    LK --> WD
    RD --> PS
```

### 9.2. Screen list

| Code | Screen | Main content | Main action |
|---|---|---|---|
| S-01 | Onboarding (Khởi đầu) | Introduction, new-word limit, sample deck | Start studying |
| S-02 | Today (Hôm nay) | Review card, words-reviewed-today card, Pomodoro card | Review now |
| S-03 | Vocabulary (Từ vựng) | Two sections, Words and Decks; search; filters | Add word |
| S-04 | Deck detail (Chi tiết bộ) | Word list, number of words by status | Practise this deck |
| S-05 | Word detail (Chi tiết từ) | Meanings, pronunciation, saved sentences, decks, next review date | Edit |
| S-06 | Add or edit word (Thêm, sửa từ) | Word field, lookup result, meanings, decks, note | Save |
| S-07 | Sample decks (Bộ từ mẫu) | Sample deck, number of words, preview | Add to vocabulary |
| S-08 | Practice (Luyện tập) | The two games, recently practised decks | Choose a game |
| S-09 | Flashcard | Card, session progress | Flip, rate |
| S-10 | Typing (Gõ chữ) | Meaning, input field, hint, session progress | Check |
| S-11 | Results (Kết quả) | Words by rating, forgotten words | Continue or finish |
| S-12 | Reading (Đọc) | Two sections, Library (Thư viện) and Mine (Của tôi) | Open a passage |
| S-13 | Reader (Trình đọc) | Passage, marked words, text size | Tap a word to look it up |
| S-14 | Add or edit passage (Thêm, sửa bài) | Title, content | Save |
| S-15 | Pomodoro | Timer, current phase, phases completed today | Start, pause |
| S-16 | Settings (Cài đặt) | Study, Pomodoro, appearance, information and credits | – |
| S-17 | Đánh trùm | Boss, health bar, typing sheet, ending (BR-60 to BR-63) | Đánh |
| B-01 | Practice setup (bottom sheet) | Game, source, number of words | Start |
| B-02 | Lookup sheet (bottom sheet) | Phonetic spelling, meanings, missing-Vietnamese warning, status, deck choice | Save word |
| B-03 | Words reviewed today (dialog) | Words reviewed that day, meaning, rating (BR-16) | Close |

### 9.3. Navigation rules

- **Start tab** is Today. Each tab keeps its own back stack and scroll position. Tapping the current tab again returns to its root.
- **Back** at the root of another tab goes to Today; at Today it leaves the app.
- **The navigation bar** shows on the 4 tabs, Deck detail, Word detail and Sample decks. It is hidden on every other screen, because those need focus or the full screen.
- **The add-word button (+)** is on Today, Vocabulary and Deck detail. Opened from Deck detail, that deck is already selected. An empty deck hides it, because the header card already offers the same action. On the Reading tab, the button adds a passage.
- **Settings** opens from the icon in Today's header.
- **Study session**: the Results screen replaces the session, so Back from Results goes to where the session started and never returns to a question. Leaving midway needs no confirmation because every answer is already saved.
- **Adding or editing a word or passage**: Back asks for confirmation when there are unsaved changes.
- **The Pomodoro notification** opens S-15; Back from there goes to Today.

### 9.4. Special states

| Screen | Situation | Show |
|---|---|---|
| Today | No words yet | Invite the user to add the first word or choose the sample deck |
| Today | Review finished | Say it is complete, offer extra practice, give the next review date |
| Vocabulary | Search finds nothing | Offer to add the word just typed |
| Add word, Lookup sheet | Looking up | Show progress; typing by hand and saving still work |
| Add word, Lookup sheet | No network | Say so clearly; allow typing by hand and retrying |
| Add word, Lookup sheet | Primary meaning has no Vietnamese | Warning, English definition, optional field for a Vietnamese meaning |
| Reading, Mine section | No passages | Invite the user to paste the first one |

## 10. General requirements

- **Offline.** Everything works without a network except lookup. Saved words can be viewed and reviewed offline.
- **Privacy.** An online lookup sends only the word itself. Passages, notes and progress never leave the device. Settings has a privacy policy.
- **Credits.** Word detail and the Lookup sheet link to the original Wiktionary page (`sourceUrl`). Settings and the Google Play page credit FreeDictionaryAPI.com and the CC BY-SA 4.0 licence.
- **Permissions.** Only the notification permission is requested, the first time a Pomodoro starts.
- **Changing devices.** Turn on Android's automatic backup to lower the risk of losing data while there is no sync.
- **Accessibility.** Touch targets of at least 48dp, support for TalkBack and large text, and no information conveyed by colour alone.
- **Orientation. [Decided]** Portrait only (DS-06). From `targetSdk` 37, Android ignores this lock on large screens (smallest width 600 dp or more, such as tablets), so the app may still rotate there.
- **Interface language.** Vietnamese. Every string is a resource, so it can be translated later.

## 11. OD items

| Code | Topic | Status |
|---|---|---|
| OD-01 | Source of definitions | **[Decided, for now]** FreeDictionaryAPI.com, with a warning when Vietnamese is missing |
| OD-02 | Library content | **[Decided]** 1–2 sample passages, no levels. **[Proposed]** Likewise, 1 sample deck of about 20 words with Vietnamese meanings included. All written by us |
| OD-03 | Schedule and weight numbers | **[Decided]** Use the current values, tune after real use |
| OD-04 | Technology | **[Decided]** The owner configures it in Android Studio. Agents follow the existing Gradle configuration and never change versions. Libraries to add: Room, Hilt, Navigation Compose, Retrofit. Details in [architecture.md](architecture.md) |
| OD-05 | Accounts and sync | **[Open]** To consider after the app is finished, possibly with Firebase. Do not add Firebase to the MVP |
| OD-06 | Can a word with only an English definition be reviewed? | **[Decided]** Yes, see BR-02. The card shows the English definition in place of the Vietnamese meaning |
| OD-07 | Does FreeDictionaryAPI.com allow use in a published app? | **[Open]** Their site does not clearly address commercial use. Ask them before release |

### Note on OD-01

In a test of 20 common words on 24/12/2026, only 11 had at least one Vietnamese meaning, and it was not always the most common one. The warning will therefore appear often; it is not a rare case.

If more Vietnamese meanings are needed later, the option already explored is to bundle data from [Kaikki's extract of vi.wiktionary](https://kaikki.org/viwiktionary/rawdata.html). vi.wiktionary had an entry for all 20 test words. Check the data licence before using it.

## 12. Build order

Each step delivers something usable and depends only on earlier steps. Progress and task lists are in [roadmap.md](roadmap.md).

| Step | Content | Done when |
|---|---|---|
| 1 | 4-tab frame on the existing Android Studio project (OD-04), F-01, F-04, F-05, meanings typed by hand | Words and decks can be saved, found, edited and deleted without a network |
| 2 | Review schedule, F-06, F-07, F-08, F-09 | Every rule from BR-10 to BR-33 has an automated test |
| 3 | F-02, F-03 | A common word can be added without typing a definition, with a warning when Vietnamese is missing |
| 4 | F-10, F-11 | FL-05 works from start to finish with a pasted passage and with 1–2 sample passages |
| 5 | F-12 | The timer stays correct with the screen off and with the app closed |
| 6 | F-13, F-14, release preparation | Every state in section 9.4, the credits and the privacy policy exist. Needs OD-07 |

Step 5 is independent and can run in parallel with any step after step 1.

### Required tests for the review schedule

1. A due word typed correctly at once: `dueDate` moves later and `dailyWeight` = 0.5.
2. A word that is not due, rated Forgot: `dueDate`, `intervalDays` and `ease` do not change and `dailyWeight` = 2.
3. A due word answered twice in one day: only the first answer changes the schedule.
4. A word in two decks, reviewed in one: the other deck shows the same progress.
5. An answer at 01:00 counts for the previous study day.
6. On a new study day, every `dailyWeight` returns to 1 and `dueDate` stays the same.
7. A word with neither a Vietnamese meaning nor an English definition never appears in any session.
8. A word with only an English definition can be reviewed, and Typing does not reveal the answer in the definition.

### Required tests for lookup

1. The API returns empty `entries`: say nothing was found; the word can still be saved.
2. Typing *Happy* returns the adjective *happy*, not a person's name.
3. A word without Vietnamese shows the warning and can still be saved.
4. With no network or status 429, everything the user typed is still there.
