#!/usr/bin/env python3
"""911: grades a museum911.sh run (OUT/raw/mu911). Mechanics only: the pictures are looked at by a person, and an emulator's
pace says nothing about a handheld. `python3 museum911.py OUT`"""
import re, sys
from pathlib import Path


def grade(log: str, shots) -> list:
    """(name, PASS / FAIL / NOT TESTED, why). [shots]: name -> size in bytes of each picture."""
    out = []
    def add(n, ok, why): out.append((n, ok if isinstance(ok, str) else "PASS" if ok else "FAIL", why))
    if "STOP" in log or "DONE" not in log:
        m = re.search(r"STOP .*", log); add("run", False, m.group(0) if m else "no DONE")
    else: add("run", True, "to its end")
    m = re.search(r"opened: (room=.*)", log); add("opened", bool(m) and "ready=true" in m.group(1), m.group(1) if m else "no line")
    # 917: a flat picture is a few dozen KB, a drawn room several hundred: the room stands there before anything is pressed.
    k, t = shots.get("1still"), shots.get("2turned")
    add("the room is there by itself", "NOT TESTED" if not k or not t else k * 4 > t, f"picture {k} bytes, after turning {t}")
    # (Its first run passed with an empty museum: nothing hung there, so nothing had been tried.)
    n = re.search(r"opened: .*exhibits=(\d+)", log); add("exhibits hang", bool(n) and int(n.group(1)) > 0, n.group(1) if n else "no line")
    spot = lambda what: (lambda k: k and (k.group(1), k.group(2), k.group(3)))(re.search(what + r": room=(\d+) .*?x=(\S+) z=(\S+)", log))
    a, b, c, d = spot("opened"), spot("after three R1"), spot("moving"), spot("D-pad up held")
    add("R1 walks to exhibits", bool(a and b) and a != b and b[0] != "0", f"{a} -> {b}")
    add("D-pad walks", bool(c and d) and c != d, f"{c} -> {d}")
    add("A opens the card", "A: sheet=card" in log, "sheet"); add("X opens the map", "X: sheet=guide0" in log, "sheet")
    for q, want in (("LIGHT", "full=false"), ("FULL", "full=true")):
        k = re.search(rf"\b{q}: (room=.*)", log); add(f"drawn on {q}", bool(k) and want in k.group(1) and "ready=true" in k.group(1), k.group(1) if k else "no line")
    m = re.search(r"rest: drawn (\d+) -> (\d+)", log)
    add("nothing drawn at rest", "NOT TESTED" if not m else int(m.group(2)) - int(m.group(1)) <= 2, m.group(0) if m else "no line")
    m = re.search(r"closed: lines (\d+) -> (\d+)", log)
    add("stops when closed", "NOT TESTED" if not m else m.group(1) == m.group(2), m.group(0) if m else "no line")
    m = re.search(r"back from Home: (room=.*)?", log)
    add("comes back from Home", "NOT TESTED" if not m else bool(m.group(1)) and "ready=true" in m.group(1), m.group(0) if m else "emulator only")
    m = re.search(r"fatal=(\d+)", log); add("no crash", bool(m) and m.group(1) == "0", m.group(0) if m else "no line")
    want = {"1in", "2turned", "3third", "4card", "5volt", "6map", "8closed", "9LIGHT", "9FULL"}
    add("pictures", want <= set(shots), "missing: " + ", ".join(sorted(want - set(shots))) if want - set(shots) else "all there, to be looked at")
    return out


def main(out: str) -> int:
    o = Path(out); d = o / "raw" / "mu911"
    log = (d / "log.txt").read_text(errors="replace") if (d / "log.txt").exists() else ""
    rows = grade(log, {p.stem: p.stat().st_size for p in d.glob("*.png") if p.stat().st_size > 5000})
    v = "FAIL" if any(r[1] == "FAIL" for r in rows) else "PASS"
    text = "\n".join([f"VERDICT: {v}", "museum 911 (made-up masteries; EMULATOR unless the log says otherwise)"] + [f"- {n}: {r} ({w})" for n, r, w in rows])
    (o / "verdict.txt").write_text(text + "\n"); print(text); print("```\n" + log + "```")
    return 0


if __name__ == "__main__": sys.exit(main(sys.argv[1]))
