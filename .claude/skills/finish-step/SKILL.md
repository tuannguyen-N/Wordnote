---
name: finish-step
description: Closes one step of the Wordnote roadmap with a full check, a summary report and the owner's acceptance. Use when every task of the step is done.
argument-hint: "[step number]"
---

Close step $ARGUMENTS.

1. Every task in `docs/plans/step-<n>.md` is done and has a report. Finish missing ones with `/run-task`.
2. Run `./gradlew assembleDebug testDebugUnitTest lintDebug assembleRelease` once. Open the release build on the emulator, and run the device tests if there are any.
3. Compare the result with the step's "Done when" in section 12 of the spec. State which parts pass and which do not.
4. Write `docs/reports/step-<n>.md` **in Vietnamese**:
   - What the app can do now, with emulator screenshots if there are screens.
   - A map of the code after this step: what is new and how it connects to the rest.
   - The three things most worth learning, linking to the task reports.
   - Remaining debt and risks.
   - Steps for the owner to try it.
5. Check that `docs/architecture.md` and `docs/reports/cong-cu.md` still match the code.
6. Set the roadmap status to "Awaiting acceptance", commit, then stop and wait for the owner.

Change it to "Done" only after the owner accepts the step.
