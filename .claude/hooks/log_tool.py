#!/usr/bin/env python3
"""PostToolUse, PostToolUseFailure: log each tool call as one JSON line.

Logs only the file name or the start of the command, never results. Read it with .claude/scripts/tool_report.py.
"""
import json
import os
import sys
from datetime import datetime
from pathlib import Path

LOGS = Path(os.environ.get("CLAUDE_PROJECT_DIR", ".")) / ".claude" / "logs"


def main():
    event = json.load(sys.stdin)
    args = event.get("tool_input") or {}
    agent = event.get("agent_type") or "manager"
    try:
        tasks = json.loads((LOGS / "current.json").read_text())
    except (OSError, ValueError):
        tasks = {}
    target = next((args[k] for k in ("command", "file_path", "skill", "url", "query", "subagent_type", "pattern") if args.get(k)), "")
    LOGS.mkdir(parents=True, exist_ok=True)
    row = {
        "time": datetime.now().isoformat(timespec="seconds"),
        "task": tasks.get(agent, "-"),
        "agent": agent,
        "tool": event.get("tool_name"),
        "target": str(target)[:300],
        "ok": event.get("hook_event_name") != "PostToolUseFailure",
    }
    with open(LOGS / "tools.jsonl", "a", encoding="utf-8") as f:
        f.write(json.dumps(row, ensure_ascii=False) + "\n")


if __name__ == "__main__":
    try:
        main()
    except Exception as error:  # A logging failure must never block the work.
        print(f"log_tool: {error}", file=sys.stderr)
