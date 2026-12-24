#!/usr/bin/env python3
"""PreToolUse: chặn những việc sai vai trò. Thoát 2 = chặn, stderr là lý do gửi cho agent.

Đây là rào chắn chống nhầm lẫn, không phải hàng rào bảo mật: lệnh shell vẫn có thể ghi file.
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
                deny("Dự án chỉ dùng Git trên máy. Không push.")
            if agent in TEAM and sub not in READ_ONLY_GIT:
                deny(f"{agent} không được chạy 'git {sub}'. Quản lý là người commit và gộp nhánh.")
        return

    if agent not in TEAM:
        return
    root = os.path.realpath(event.get("cwd") or ".")
    path = os.path.realpath(os.path.join(root, args.get("file_path") or ""))
    if agent == "tester":
        if not re.search(r"/app/src/(test|androidTest)/", path):
            deny("tester chỉ sửa file trong app/src/test và app/src/androidTest. Lỗi trong mã app thì báo lại cho quản lý.")
    # Worktree nằm trong .claude/worktrees/<tên>/, nên bỏ phần đó trước khi xét.
    elif re.search(r"/(docs|\.claude)/|/CLAUDE\.md$", re.sub(r"/\.claude/worktrees/[^/]+", "", path)):
        deny("Dev không sửa docs, .claude hay CLAUDE.md. Ghi đề xuất vào báo cáo cuối, quản lý sẽ cập nhật.")


if __name__ == "__main__":
    main()
