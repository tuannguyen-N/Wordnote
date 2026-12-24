#!/usr/bin/env python3
"""Tests for guard.py. Run: python3 .claude/hooks/test_guard.py"""
import json
import subprocess
import sys
from pathlib import Path

GUARD = Path(__file__).with_name("guard.py")
ROOT = "/my project/Wordnote"
TREE = f"{ROOT}/.claude/worktrees/a1"


def bash(command):
    return {"tool_name": "Bash", "tool_input": {"command": command}}


def edit(path, cwd=ROOT):
    return {"tool_name": "Edit", "cwd": cwd, "tool_input": {"file_path": path}}


# (blocked?, agent, event)
CASES = [
    (True, "dev-ui", bash("cd x && git commit -m hi")),
    (True, "tester", bash('git -C "/a b/c" checkout .')),
    (True, "", bash("rtk git push origin main")),
    (False, "", bash("git commit -m hi")),
    (False, "dev-ui", bash("git --no-pager diff --stat && git status")),
    (False, "dev-data", bash("./gradlew assembleDebug")),
    (True, "tester", edit(f"{ROOT}/app/src/main/java/A.kt")),
    (False, "tester", edit(f"{ROOT}/app/src/test/java/A.kt")),
    (True, "dev-data", edit(f"{ROOT}/docs/roadmap.md")),
    (True, "dev-data", edit(f"{ROOT}/CLAUDE.md")),
    (False, "dev-ui", edit(f"{TREE}/app/src/main/java/A.kt", TREE)),
    (True, "dev-ui", edit(f"{TREE}/docs/a.md", TREE)),
    (False, "", edit(f"{ROOT}/docs/a.md")),
]

failures = 0
for blocked, agent, event in CASES:
    result = subprocess.run([sys.executable, str(GUARD)], input=json.dumps({**event, "agent_type": agent}), text=True, capture_output=True)
    ok = result.returncode == (2 if blocked else 0)
    failures += not ok
    print("ok  " if ok else "FAIL", agent or "manager", event["tool_input"], result.stderr.strip() if not ok else "")
print(f"{len(CASES) - failures}/{len(CASES)} passed")
sys.exit(bool(failures))
