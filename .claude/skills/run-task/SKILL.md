---
name: run-task
description: Carries out one task of an approved Wordnote plan, from delegation through testing and the report to the commit. Use for each T-xx task, or for two tasks in parallel.
argument-hint: "[task code, e.g. T1-02]"
---

Carry out $ARGUMENTS. The owner must already have approved the step's plan.

## 1. Prepare

- The tasks it depends on are done and `git status` is clean.
- Tag the activity log: `python3 .claude/scripts/tool_report.py start <task> <dev> tester`.

## 2. Delegate to the dev

Subagents cannot see this conversation. The brief must contain the task code, the goal, the plan file, the `BR-`/`S-` codes to read, the "Done when" condition and any relevant decision by the owner. Do not pass `model`.

**Run two tasks in parallel** only when they belong to different devs and do not depend on each other. Delegate both with `isolation: "worktree"`. As each dev finishes, review the changes, commit them in that worktree and merge into the main branch, one at a time. Build and test again after each merge.

## 3. Review the code

Read `git diff` yourself, including new files. Check scope, rules, dependency direction and that nothing extra was built. Send problems back to the same dev with SendMessage.

## 4. Test

Give `tester` the task code, the "Done when" condition and the list of rules. Leave out the dev's conclusions.

- FAIL: send the bugs to the dev word for word, then have the tester run again after the fix.
- Still failing after three rounds: stop and tell the owner exactly what is stuck.

## 5. Report

Write `docs/reports/<task>.md` **in Vietnamese**, following the [template](report-template.md):

- Read the code and explain it yourself. Do not paste the dev's report.
- Every file and line you mention must exist at the time of writing.
- The tool table comes from `python3 .claude/scripts/tool_report.py show <task>`.
- Add any new library or tool to `docs/reports/cong-cu.md`.
- Add a line to `docs/reports/README.md`.

## 6. Close

Update the task's status in the plan. Commit the code and the report together, titled `<task>: short description`. Tell the owner in one or two sentences in Vietnamese, with a link to the report.
