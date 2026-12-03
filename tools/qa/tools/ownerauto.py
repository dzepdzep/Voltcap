#!/usr/bin/env python3
"""809 (owner 2 Dec: "Automate the remaining owner checks wherever technically possible ... Do not mark physical controller checks as
passed without actual evidence"): the graders for sb2run.sh's `owner` suite. Every verdict says what drove it - INJECTED (adb input
into the isolated QA app) or HOOKS (the QA app's own test hooks) - and is never a physical-controller result.

usage:
  ownerauto.py tap DUMP.json            print "x y": the centre of the largest empty spot of the home's window (no control, no text),
                                        for the touch before D252's first D-pad press; exit 3 = none found (INFRA)
  ownerauto.py d252 BEFORE.json AFTER.json   PASS (0) when the selected game changed with the ONE D-pad press after the touch
  ownerauto.py hw32 PREFS.json VALUE    PASS (0) when the saved name alignment (name_align_774) is VALUE after the QA app's restart
Exit codes (qalib): 0 PASS, 1 FAIL, 3 INFRA.
"""
import json, sys


def _focus_window(d):
    ws = d.get("windows") or []
    return next((w for w in ws if w.get("focus")), ws[0] if ws else None)


def tap_point(d, grid=24):
    w = _focus_window(d)
    if not w:
        return None
    sw, sh = (d.get("screen") or [0, 0])[:2]
    if not sw or not sh:
        return None
    boxes = [n.get("full") for n in (w.get("nodes") or []) if n.get("kind") in ("control", "text") and n.get("full")]
    boxes += [t.get("full") for t in (w.get("texts") or []) if t.get("full")]
    # (the whole-screen root control - the home itself - is not an obstacle)
    boxes = [b for b in boxes if len(b) == 4 and not (b[2] >= sw * 0.9 and b[3] >= sh * 0.9)]
    cols, rows = sw // grid, sh // grid
    free = [[True] * cols for _ in range(rows)]
    for x, y, bw, bh in boxes:
        for r in range(max(0, int(y // grid) - 1), min(rows, int((y + bh) // grid) + 2)):
            for c in range(max(0, int(x // grid) - 1), min(cols, int((x + bw) // grid) + 2)):
                free[r][c] = False
    # the largest all-free square of cells (keep clear of the screen's edges: the system's gesture strips)
    best, at = 0, None
    dp = [[0] * cols for _ in range(rows)]
    for r in range(1, rows - 1):
        for c in range(1, cols - 1):
            if free[r][c]:
                dp[r][c] = 1 + min(dp[r - 1][c], dp[r][c - 1], dp[r - 1][c - 1])
                if dp[r][c] > best:
                    best, at = dp[r][c], (r, c)
    if not at or best < 2:
        return None
    r, c = at
    return int((c - best / 2 + 1) * grid), int((r - best / 2 + 1) * grid)


def main(argv):
    if len(argv) < 2:
        print(__doc__); return 3
    cmd = argv[1]
    try:
        if cmd == "tap":
            p = tap_point(json.load(open(argv[2], encoding="utf-8")))
            if not p:
                print("INFRA  no empty spot found in the home's window"); return 3
            print(f"{p[0]} {p[1]}"); return 0
        if cmd == "d252":
            a, b = (json.load(open(f, encoding="utf-8")) for f in argv[2:4])
            fa, fb = a.get("focusedGame"), b.get("focusedGame")
            if not fa or not fb:
                print("INFRA  D252: a dump without the selected game"); return 3
            ok = fa != fb
            print(f"{'PASS' if ok else 'FAIL'}  D252 (INJECTED touch + one D-pad press, not a physical controller): selection "
                  f"{'moved' if ok else 'did NOT move'} on the first press ({fa.rsplit('/', 1)[-1]} -> {fb.rsplit('/', 1)[-1]})")
            return 0 if ok else 1
        if cmd == "hw32":
            prefs = json.load(open(argv[2], encoding="utf-8")); want = argv[3]
            flat = prefs.get("features", prefs) if isinstance(prefs, dict) else {}
            got = flat.get("name_align_774")
            if got is None:
                for v in prefs.values() if isinstance(prefs, dict) else []:
                    if isinstance(v, dict) and "name_align_774" in v: got = v["name_align_774"]
            if got is None:
                print("INFRA  HW-32: name_align_774 not in the settings dump"); return 3
            # (D476: the settings dump writes typed values, "s:CENTER" - compare the value, not its type prefix)
            got = str(got)[2:] if len(str(got)) > 2 and str(got)[1] == ":" and str(got)[0] in "sibflS" else got
            ok = str(got).upper() == want.upper()
            print(f"{'PASS' if ok else 'FAIL'}  HW-32 (HOOKS): name alignment after the QA app's restart = {got} (set {want})")
            return 0 if ok else 1
    except (OSError, ValueError, IndexError) as e:
        print(f"INFRA  {cmd}: {e}"); return 3
    print(__doc__); return 3


if __name__ == "__main__":
    sys.exit(main(sys.argv))
