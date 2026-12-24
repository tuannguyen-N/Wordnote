# Review games: ideas and evidence

> **On hold for Dev.** Do not plan or build Đánh trùm until the owner explicitly says so (MK-03 in `docs/waiting-on-owner.md`). Design comes first. An approved design is not a go-ahead by itself.

Status: on 2026-12-24 the owner decided that Đánh trùm is part of the first version (MK-01). The other games are not decided (MK-02).
All links checked on 2026-12-24.

The spec still limits the first version to Flashcard and Typing (sections 2 and 4.2). The manager has to update it for MK-01. Neither Flashcard nor Typing is built yet (roadmap step 2).

## Recommendation

Build one game first: **Đánh trùm** (Boss fight), where the player beats a monster by recalling the words forgotten today. It goes into the first version, design first, and Dev waits for the owner's go-ahead.

It makes the player recall the whole English word, which is what the evidence supports best. It also reuses Typing and needs no change to the review schedule.

**Điền vào câu** (Sentence gap) and **Nghe và gõ** (Listen and type) are kept in reserve. Decide on them after seeing how Đánh trùm is received.

## What the evidence says

"Abstract" means only the abstract was read.

| Method | Finding | Limits | Source |
|---|---|---|---|
| **Retrieval practice** (testing effect) | After one week, students who kept being tested recalled about 80% of 40 Swahili-English pairs. Those who stopped being tested on a pair once they had recalled it got 33 to 36% | One experiment with college students | [Karpicke & Roediger 2008](https://learninglab.psych.purdue.edu/downloads/2008/2008_Karpicke_Roediger_Science.pdf), full text |
| **Recall beats recognition** | Recall tests give larger benefits than recognition tests, across many studies | Not specific to vocabulary | [Rowland 2014](https://api.openalex.org/works/doi:10.1037/a0037559), abstract |
| The same, for vocabulary | Recall is better for producing and spelling the word. Recognition is preferable when spelling is not needed | 64 students, one study | [Nakata 2016](https://api.openalex.org/works/doi:10.1515/iral-2015-0022), abstract |
| **Spaced practice** | Medium-to-large benefit for second languages. Longer gaps win on delayed tests | Meta-analysis of 48 experiments; results vary by task | [Kim & Webb 2022](https://api.openalex.org/works/doi:10.1111/lang.12479), abstract |
| **Retrieval in context** | Sentences that do not give the answer away led to better later recall than sentences that did | Learners recalled the meaning, not the English word | [van den Broek et al. 2018](https://api.openalex.org/works/doi:10.1111/lang.12285), abstract |
| **Generation effect** | Producing an answer beats reading it: 0.40 overall, 0.37 for word fragments, **-0.05 for anagrams** | Mostly first-language words. Compared with reading, not with typing | [Bertsch et al. 2007](https://mcdaniel97.github.io/Publications/Bertsch%20et%20al.%202007.pdf), full text |
| **Hypercorrection** | Errors made with high confidence were the most likely to be fixed after seeing the right answer | Not tested on vocabulary | [Butterfield & Metcalfe 2001](https://doi.org/10.1037//0278-7393.27.6.1491), abstract |
| **Feedback** | Showing the right answer after multiple choice raises later recall and reduces learning of wrong options | Studied with passages | [Butler & Roediger 2008](https://doi.org/10.3758/mc.36.3.604), abstract |
| **Dictation** | Better than comprehension questions right away, but most of the advantage was gone after two weeks | Phrases, not single words | [Yu, Boers & Tremblay 2022](https://api.openalex.org/works/doi:10.1177/13621688221117242), abstract |
| **Semantic interference** | Learning similar new words together was harder in older studies. A newer one found equal scores but more mix-ups | Results are mixed | [Tinkham 1993](https://eric.ed.gov/?id=EJ472775), [Waring 1997](https://eric.ed.gov/?id=EJ547530), [Nakata & Suzuki 2019](https://eric.ed.gov/?id=EJ1221509), abstracts |
| **Gamification** | Small positive effects: learning 0.49, motivation 0.36, behaviour 0.25. The last two were less stable | Not specific to vocabulary. What makes it work is unresolved | [Sailer & Homner 2020](https://eric.ed.gov/?id=EJ1245270), abstract |

No study found here tested these exact games or Vietnamese learners. The methods have evidence; the game designs are our own application of them.

## What other apps do

| App | Games | Note |
|---|---|---|
| Duolingo | Match Madness: pair words against the clock | Readers of a [2022 review](https://duoplanet.com/duolingo-match-madness/) complained about difficulty and paying for more time |
| Drops | Matching, hear and pick, missing letters, unscramble | A [reviewer](https://iaintfluent.com/blog/drops-review) notes the games mostly test recognition |
| 4English | Fill-in, dictation, word chain | From its [App Store page](https://apps.apple.com/vn/app/h%E1%BB%8Dc-ti%E1%BA%BFng-anh-4english/id1287426517?l=vi) |

Matching is familiar but is recognition, and time limits draw complaints. This is a small sample of opinions, not a survey. Quizlet, Memrise and Google Play pages could not be opened, so they are left out.

## The first game: Đánh trùm (Boss fight)

- **Method:** retrieval practice repeated with gaps inside the session.
- **Play:** after today's review, the words rated Quên or Mơ hồ become a monster with one health point per word. The player sees the Vietnamese meaning and types the English word. A word typed correctly without a hint removes one point.
- **When wrong:** the answer is shown and the word returns after at least 3 other cards, at most 3 times (BR-22). If words remain, the monster runs away and they stay marked as forgotten. The player never loses a life.
- **Why it is not boring:** there is a goal and an ending, and hard words become the opponent.
- **Rating:** as in Typing (BR-31). These words are no longer due that day, so the schedule does not change (BR-11).
- **Needs:** Typing (step 2) and new artwork. It is the cheapest idea here, because it reuses Typing.

### What Design needs to cover

The rules above are a proposal, so the owner approves them together with the design.

- Where the game starts: after today's review, and whether it also appears in Practice (S-08, B-01).
- The fight: monster, health, Vietnamese meaning, input field, hint, "Không nhớ".
- Reactions to a correct answer, a second try and a wrong answer with the right one shown.
- The two endings: monster beaten, and monster gone with the words still to learn.
- When no word was forgotten today, and when only one or two were.
- Leaving midway, reduced motion, TalkBack, dark theme.

## In reserve, already worked out

### Điền vào câu (Sentence gap)

- **Method:** retrieval practice in context.
- **Play:** a sentence with a gap, plus the Vietnamese meaning. Example: "She was ____ to leave her old school." (miễn cưỡng) → *reluctant*. The player types the word, then sees the full sentence.
- **Sentences:** first the one the user saved while reading (BR-41), then a dictionary example. A word without a sentence is played as normal Typing.
- **Why it is not boring:** the sentences come from what the user read.
- **Rating:** as in Typing. It can count as a scheduled review because the whole word is recalled.
- **Needs:** Typing (step 2), examples (step 3), saved sentences (step 4). To settle: accept the base form when the sentence uses another form, such as *went* for *go*.

### Nghe và gõ (Listen and type)

- **Method:** dictation. Long-term evidence is weak, so its main value is linking sound to spelling and adding variety.
- **Play:** the phone says the word and the player types it. After a first mistake the Vietnamese meaning appears, which also separates words that sound alike, such as *their* and *there*. The meaning is always shown at the end.
- **Rating:** as in Typing, but extra practice only. A player can spell a word by ear without knowing its meaning.
- **Needs:** pronunciation (step 3) and sound turned on.

## Other ideas

| Idea | Verdict |
|---|---|
| **Ghép cặp**: match 5 words with 5 meanings | Good warm-up, but recognition only. No timer, and never two words with the same primary meaning in one round |
| **Chắc hay đoán?**: say "sure" or "guessing" before the answer is checked | Hypercorrection. Works better as an option inside Typing than as its own game |
| **Khuyết chữ**: fill in h_p_y | Generation effect. Suits newly learned words. Easier than Typing, so warm-up only |
| **Xếp chữ**: unscramble a whole word | Skip. Anagrams showed no benefit in Bertsch et al. |
| Races against the clock | Skip. They add stress, and speed is not memory |

## Rules for every game

1. Always show the right answer after a mistake.
2. No timer by default. Speed never lowers a rating.
3. Do not deliberately group words with similar meanings.
4. Rewards follow correct recall, not time spent in the app.

## Effect on the spec

- Section 5 says every game returns a `Rating`, and BR-10 makes any answer on a due word a scheduled review. That fits Đánh trùm and Điền vào câu, so the first game needs no change here.
- It does not fit Nghe và gõ, Ghép cặp or Khuyết chữ: an easy win would push a poorly remembered word far into the future.
- **Proposal (MK-02), needed only if one of them is built:** these games never change the schedule and only draw words that are not due. New words count as due, so they join after their first review.

## Wording for the store

Allowed once the features exist: "Ôn bằng cách tự nhớ lại, theo lịch lặp lại ngắt quãng".
Not allowed: any claim that a game is proven to improve memory, or any percentage from the studies above.
