#!/usr/bin/env python3
"""Live project dashboard. Reads docs/ on every request, so it never shows a stored copy.

  server.py                serve on http://localhost:8765 (or $PORT)
  server.py check          list codes with no Vietnamese text, or whose source changed since it was written
  server.py stamp BR-53    mark the Vietnamese text in codes.json as matching the source again
"""
import hashlib
import json
import os
import re
import subprocess
import sys
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import parse_qs, urlparse

HERE = Path(__file__).resolve().parent
CODE = r"(?:BR|FL|OD|RM|DS|DV|MK|DD|F|S|B|H|T\d+)-\d{2}"
OWN_TEXT = ("RM", "DS", "DV", "MK", "DD", "H")


def main_checkout():
    out = subprocess.run(["git", "worktree", "list", "--porcelain"], cwd=HERE, capture_output=True, text=True).stdout
    return Path(out.splitlines()[0].removeprefix("worktree ")) if out else HERE.parents[2]


ROOT = main_checkout()
DOCS = ROOT / "docs"


def read(path):
    return path.read_text(encoding="utf-8") if path.exists() else ""


def cells(line):
    return [c.strip() for c in line.strip().strip("|").split("|")]


def section(text, title):
    match = re.search(rf"^## {re.escape(title)}\s*\n(.*?)(?=^## |\Z)", text, re.M | re.S)
    return match[1] if match else None


def rows(text):
    table = [cells(l) for l in (text or "").splitlines() if l.lstrip().startswith("|")]
    return [r for r in table[1:] if not all(re.fullmatch(r":?-+:?", c) for c in r)]


def doc_files():
    plans = sorted((DOCS / "plans").glob("*.md"))
    designs = sorted((DOCS / "design").glob("design-v*.md"), reverse=True)
    first = [DOCS / "wordnote-spec.md", *plans, *designs]
    rest = [p for p in sorted(DOCS.rglob("*.md")) if p not in first and "node_modules" not in p.parts]
    return [p for p in first if p.exists()] + rest


def definitions(files):
    found, mentions = {}, {}
    for path in files:
        name = str(path.relative_to(ROOT))
        lines = read(path).splitlines()
        for i, line in enumerate(lines):
            for code in re.findall(rf"\b{CODE}\b", line):
                mentions.setdefault(code, {"file": name, "text": line.strip()})
            row = re.match(rf"\|\s*({CODE})\b[^|]*\|(.*)", line)
            rule = re.match(rf"- \*\*({CODE})\.\s*(.*)", line)
            flow = re.match(rf"### ({CODE})\. (.*)", line)
            if row:
                code, text = row[1], " | ".join(cells(row[2]))
            elif rule or flow:
                code = (rule or flow)[1]
                stop = r"- \*\*|#|---" if rule else r"##"
                body = []
                for following in lines[i + 1:]:
                    if re.match(stop, following):
                        break
                    body.append(following)
                head = (rule or flow)[2]
                if rule:
                    head = head[2:].lstrip() if head.startswith("**") else "**" + head
                text = "\n".join([head, *body]).strip()
            else:
                continue
            found.setdefault(code, {"file": name, "text": text})
    return found, mentions


def digest(text):
    return hashlib.sha1(" ".join(text.split()).encode()).hexdigest()[:8]


def load_codes():
    return json.loads(read(HERE / "codes.json"))


def build():
    problems = []
    roadmap, waiting = read(DOCS / "roadmap.md"), read(DOCS / "waiting-on-owner.md")
    notes = load_codes()
    files = doc_files()
    found, mentions = definitions(files)

    tasks = {}
    for path in sorted((DOCS / "plans").glob("step-*.md")):
        number = path.stem.removeprefix("step-")
        for line in read(path).splitlines():
            row = re.match(rf"\|\s*(T{number}-\d+)\s*(?:\(([^)]*)\))?\s*\|(.*)", line)
            if row:
                c = cells(row[3])
                report = DOCS / "reports" / f"{row[1]}.md"
                tasks.setdefault(number, []).append({
                    "code": row[1], "status": row[2] or "", "text": c[0], "who": c[1] if len(c) > 1 else "",
                    "report": str(report.relative_to(ROOT)) if report.exists() else "",
                })

    steps = []
    for r in rows(section(roadmap, "Progress")):
        if len(r) < 5:
            problems.append("Một dòng trong bảng Progress của roadmap thiếu cột: " + " | ".join(r))
            continue
        steps.append({"number": r[0], "text": r[1], "features": r[2], "status": r[4], "tasks": tasks.get(r[0], [])})
    if not steps:
        problems.append("Không đọc được bảng Progress trong docs/roadmap.md.")

    def waiting_rows(title, width):
        body = section(waiting, title)
        if body is None:
            problems.append(f'Không thấy mục "{title}" trong docs/waiting-on-owner.md.')
        result = []
        for r in rows(body):
            if len(r) == width:
                result.append(r)
            else:
                problems.append(f'Một dòng trong mục "{title}" có {len(r)} cột thay vì {width}: ' + " | ".join(r)[:120])
        return result

    pending = [dict(zip(("code", "from", "question", "proposal", "needed"), r)) for r in waiting_rows("Đang chờ", 5)]
    decided = [dict(zip(("code", "decision", "date", "where"), r)) for r in waiting_rows("Đã quyết, chờ ghi vào tài liệu", 4)]
    current = next((s for s in steps if s["number"].isdigit() and not s["status"].startswith("Done")), None)
    for p in pending:
        need = re.fullmatch(r"Bước (\d+)", p["needed"])
        p["now"] = bool(need and current and int(need[1]) <= int(current["number"]))

    state = {p["code"]: "pending" for p in pending} | {d["code"]: "decided" for d in decided}
    live = {p["code"]: p["question"] for p in pending} | {d["code"]: d["decision"] for d in decided}
    codes = []
    for code in sorted(set(found) | set(mentions) | {c for c in notes if re.fullmatch(CODE, c)}):
        note, source = notes.get(code, {}), found.get(code) or mentions.get(code)
        own = code.split("-")[0] in OWN_TEXT
        codes.append({
            "code": code, "vi": live[code] if own and code in live else note.get("vi", ""), "state": state.get(code, ""),
            "source": source, "stale": bool(not own and note and source and note.get("src") != digest(source["text"])),
        })
    for s in steps:
        note = notes.get("step " + s["number"] if s["number"].isdigit() else s["text"], {})
        s["vi"] = note.get("vi", "") if note.get("src") == digest(s["text"]) else ""

    newest = max(files, key=lambda p: p.stat().st_mtime)
    return {
        "steps": steps, "current": current and current["number"], "pending": pending, "decided": decided, "codes": codes,
        "problems": problems, "changed": {"file": str(newest.relative_to(ROOT)), "time": newest.stat().st_mtime},
    }


class Handler(BaseHTTPRequestHandler):
    def reply(self, status, kind, body):
        self.send_response(status)
        self.send_header("Content-Type", kind)
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if (self.headers.get("Host") or "").split(":")[0] not in ("localhost", "127.0.0.1"):
            return self.reply(403, "text/plain", b"Forbidden")
        url = urlparse(self.path)
        if url.path == "/":
            return self.reply(200, "text/html; charset=utf-8", (HERE / "index.html").read_bytes())
        if url.path == "/data":
            try:
                return self.reply(200, "application/json", json.dumps(build(), ensure_ascii=False).encode())
            except Exception as error:
                return self.reply(500, "text/plain; charset=utf-8", f"{type(error).__name__}: {error}".encode())
        if url.path == "/doc":
            path = (ROOT / parse_qs(url.query).get("path", [""])[0]).resolve()
            if path.suffix == ".md" and path.is_relative_to(DOCS.resolve()) and path.is_file():
                return self.reply(200, "text/plain; charset=utf-8", path.read_bytes())
        font = re.fullmatch(r"/font/(be_vietnam_pro_\w+\.ttf)", url.path)
        if font and (ROOT / "app/src/main/res/font" / font[1]).is_file():
            return self.reply(200, "font/ttf", (ROOT / "app/src/main/res/font" / font[1]).read_bytes())
        self.reply(404, "text/plain", b"Not found")

    def log_message(self, *args):
        pass


def stamp(wanted):
    notes, data = load_codes(), build()
    sources = {c["code"]: c["source"]["text"] for c in data["codes"] if c["source"]}
    sources |= {("step " + s["number"] if s["number"].isdigit() else s["text"]): s["text"] for s in data["steps"]}
    for code in wanted or notes:
        if code in notes and code in sources and code.split("-")[0] not in OWN_TEXT:
            notes[code]["src"] = digest(sources[code])
    lines = ",\n".join(f"  {json.dumps(k, ensure_ascii=False)}: {json.dumps(v, ensure_ascii=False)}" for k, v in notes.items())
    (HERE / "codes.json").write_text("{\n" + lines + "\n}\n", encoding="utf-8")


if __name__ == "__main__":
    if sys.argv[1:2] == ["stamp"]:
        stamp(sys.argv[2:])
    elif sys.argv[1:2] == ["check"]:
        result = build()
        bad = [f"{c['code']}: {'source changed' if c['stale'] else 'no Vietnamese text'}" for c in result["codes"] if c["stale"] or not c["vi"]]
        print("\n".join(bad + result["problems"]) or "All codes are explained and current.")
        sys.exit(bool(bad or result["problems"]))
    else:
        port = int(os.environ.get("PORT", 8765))
        print(f"http://localhost:{port}", flush=True)
        ThreadingHTTPServer(("127.0.0.1", port), Handler).serve_forever()
