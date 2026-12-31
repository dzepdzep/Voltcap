#!/usr/bin/env python3
"""911: grades a museum911.sh run (OUT/raw/mu911). Mechanics only: the pictures are looked at by a person, and an emulator's
pace says nothing about a handheld. `python3 museum911.py OUT`"""
import re, sys
from pathlib import Path


def grade(log: str, shots: set) -> list:
    """(name, PASS / FAIL / NOT TESTED, why)"""
    out = []
    def add(n, ok, why): out.append((n, ok if isinstance(ok, str) else "PASS" if ok else "FAIL", why))
    if "STOP" in log or "DONE" not in log:
        m = re.search(r"STOP .*", log); add("run", False, m.group(0) if m else "no DONE")
    else: add("run", True, "to its end")
    m = re.search(r"opened: (room=.*)", log); add("opened", bool(m) and "ready=true" in m.group(1), m.group(1) if m else "no line")
    m = re.search(r"rest: drawn (\d+) -> (\d+)", log)
    add("nothing drawn at rest", "NOT TESTED" if not m else int(m.group(2)) - int(m.group(1)) <= 2, m.group(0) if m else "no line")
    m = re.search(r"closed: lines (\d+) -> (\d+)", log)
    add("stops when closed", "NOT TESTED" if not m else m.group(1) == m.group(2), m.group(0) if m else "no line")
    m = re.search(r"back from Home: (room=.*)?", log)
    add("comes back from Home", "NOT TESTED" if not m else bool(m.group(1)) and "ready=true" in m.group(1), m.group(0) if m else "emulator only")
    m = re.search(r"fatal=(\d+)", log); add("no crash", bool(m) and m.group(1) == "0", m.group(0) if m else "no line")
    want = {"1in", "2turned", "3third", "4card", "5volt", "6map", "8closed"}
    add("pictures", want <= shots, "missing: " + ", ".join(sorted(want - shots)) if want - shots else "all there, to be looked at")
    return out


def main(out: str) -> int:
    o = Path(out); d = o / "raw" / "mu911"
    log = (d / "log.txt").read_text(errors="replace") if (d / "log.txt").exists() else ""
    rows = grade(log, {p.stem for p in d.glob("*.png") if p.stat().st_size > 5000})
    v = "FAIL" if any(r[1] == "FAIL" for r in rows) else "PASS"
    text = "\n".join([f"VERDICT: {v}", "museum 911 (made-up masteries; EMULATOR unless the log says otherwise)"] + [f"- {n}: {r} ({w})" for n, r, w in rows])
    (o / "verdict.txt").write_text(text + "\n"); print(text); print("```\n" + log + "```")
    return 0


if __name__ == "__main__": sys.exit(main(sys.argv[1]))
