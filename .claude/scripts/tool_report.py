#!/usr/bin/env python3
"""Tag agents with a task code and summarise the tool log as Markdown.

  tool_report.py start T1-02 dev-data   dev-data now works on T1-02
  tool_report.py show T1-02             summary to paste into the report

The output is Vietnamese because it goes into docs/reports/.
"""
import json
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LOGS = ROOT / ".claude" / "logs"


def start(task, agents):
    LOGS.mkdir(parents=True, exist_ok=True)
    path = LOGS / "current.json"
    current = json.loads(path.read_text()) if path.exists() else {}
    current.update({agent: task for agent in agents})
    path.write_text(json.dumps(current, indent=2))
    print(f"{task}: {', '.join(agents)}")


def show(task):
    log = LOGS / "tools.jsonl"
    rows = [json.loads(line) for line in log.read_text().splitlines()] if log.exists() else []
    rows = [row for row in rows if row["task"] == task]
    if not rows:
        sys.exit(f"Chưa có nhật ký cho {task}")

    total, failed = Counter(), Counter()
    for row in rows:
        key = (row["agent"], row["tool"])
        total[key] += 1
        failed[key] += not row["ok"]
    print("| Agent | Công cụ | Số lần | Lỗi |\n|---|---|---|---|")
    for (agent, tool), count in sorted(total.items()):
        print(f"| {agent} | {tool} | {count} | {failed[(agent, tool)]} |")

    gradle = Counter()
    for row in rows:
        if row["tool"] == "Bash" and "gradlew" in row["target"]:
            for name in re.findall(r"(?<=\s):?(?:app:)?((?:assemble|bundle|test|lint|connected|install)\w*)", row["target"]):
                gradle[(name, row["ok"])] += 1
    if gradle:
        print("\n| Lệnh Gradle | Kết quả | Số lần |\n|---|---|---|")
        for (name, ok), count in sorted(gradle.items()):
            print(f"| `{name}` | {'Qua' if ok else 'Lỗi'} | {count} |")

    skills = sorted({row["target"] for row in rows if row["tool"] == "Skill"})
    if skills:
        print("\nSkill đã dùng: " + ", ".join(f"`{s}`" for s in skills))
    files = {row["target"] for row in rows if row["tool"] in ("Write", "Edit") and row["ok"]}
    if files:
        print("\nFile đã sửa:\n")
        for name in sorted({re.sub(r"^.*?(?=(app|gradle)/|[^/]+$)", "", f) for f in files}):
            print(f"- `{name}`")


if __name__ == "__main__":
    if len(sys.argv) >= 4 and sys.argv[1] == "start":
        start(sys.argv[2], sys.argv[3:])
    elif len(sys.argv) == 3 and sys.argv[1] == "show":
        show(sys.argv[2])
    else:
        sys.exit(__doc__)
