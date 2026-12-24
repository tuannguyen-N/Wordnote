---
name: plan-step
description: Plans one step of the Wordnote roadmap and waits for the owner's approval. Use when starting a new step or when asked for a plan.
argument-hint: "[step number]"
---

Plan step $ARGUMENTS. Do not write code at this stage.

1. Read `docs/roadmap.md`. If an earlier step it depends on is not finished, stop and report.
2. Read the step's `F-`, `BR-`, `FL-` and `S-` codes in the spec, and the design of the screens involved.
3. Look for blockers: **[Open]** items, questions in `docs/waiting-on-owner.md`, places where the spec and the design disagree. Add new ones to that file and ask the owner before writing the plan.
4. Write `docs/plans/step-<n>.md` in English, modelled on `docs/plans/step-1.md`:
   - Task table: code `T<n>-<number>`, who does it, what it depends on, a measurable "Done when", and a test level (Light, Standard or Deep, defined in `/run-task`).
   - Each task belongs to one dev and is small enough to review in one sitting.
   - Tasks that define interfaces come first, so both devs can work in parallel.
   - The last task is the tester checking the whole step.
   - A written layout for each screen that has no design.
   - Anything that needs the owner's permission: new libraries, files to download.
5. Set the step's status in the roadmap to "Awaiting plan approval".
6. Summarise the plan for the owner in Vietnamese, then stop and wait for approval.
