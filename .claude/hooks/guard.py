#!/usr/bin/env python3
"""PreToolUse: block actions outside an agent's role. Exit 2 blocks; stderr is the reason sent to the agent.

This guards against mistakes. It is not a security boundary: a shell command can still write files.
"""
import json
import os
import re
import sys

TEAM = {"dev-data", "dev-ui", "tester"}
READ_ONLY_GIT = {"status", "diff", "log", "show", "ls-files", "blame", "grep", "rev-parse"}
ARG = r"""(?:"[^"]*"|'[^']*'|(?:\\.|\S)+)"""
GIT = re.compile(rf"\bgit\s+(?:(?:-[Cc]\s+{ARG}|--?[\w-]+(?:={ARG})?)\s+)*([a-z][\w-]*)")


def deny(reason):
    print(reason, file=sys.stderr)
    sys.exit(2)


def main():
    event = json.load(sys.stdin)
    agent = event.get("agent_type") or ""
    args = event.get("tool_input") or {}

    if event.get("tool_name") == "Bash":
        for sub in GIT.findall(args.get("command", "")):
            if sub == "push":
                deny("This project uses Git locally only. Do not push.")
            if agent in TEAM and sub not in READ_ONLY_GIT:
                deny(f"{agent} may not run 'git {sub}'. The manager commits and merges.")
        return

    if agent not in TEAM:
        return
    root = os.path.realpath(event.get("cwd") or ".")
    path = os.path.realpath(os.path.join(root, args.get("file_path") or ""))
    if agent == "tester":
        if not re.search(r"/app/src/(test|androidTest)/", path):
            deny("tester may only edit files in app/src/test and app/src/androidTest. Report bugs in app code to the manager.")
    # Worktrees live in .claude/worktrees/<name>/, so drop that part before checking.
    elif re.search(r"/(docs|\.claude)/|/CLAUDE\.md$", re.sub(r"/\.claude/worktrees/[^/]+", "", path)):
        deny("Devs may not edit docs, .claude or CLAUDE.md. Put suggestions in your final report for the manager.")


if __name__ == "__main__":
    main()
