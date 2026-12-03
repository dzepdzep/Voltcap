#!/usr/bin/env python3
"""810 (owner 2 Dec, D474: "avoid another series of small fixes followed by new regressions"): the collisions the 806 / 808 re-runs
found by eye, graded from the QaClip dumps (ui/QaClip.kt "nodes", "texts", "statusBars") - what is SHOWN counts.

usage: python3 tools/qa/tools/clashcheck.py RUN_DIR|DUMP.json [...] [--json out.json]
Per dump, the focused window:
  FAIL  a layout's own control (icon, nav button, tab) lying under the status cluster - its shown box overlaps the cluster's by
        more than 2 px both ways and its centre is outside it (D457 Hub icons, D458 Case stacks tools, D459 Cover details head,
        D462 Spotlight)
  FAIL  a no-art tile's own name shown twice - its plate and a caption with the same words on the tile, touching or over it
        (D463); a caption under the tile or a layout's dedicated title area (QaClip.Title, the D445 rule) is by design
  FAIL  a control narrower than its label - a text inside a control needs more than the control's shown width (D461 Disc Station's
        Play pill, D466 Pocket Quest's 22 px chips)
  FAIL  a short label (12 characters or fewer: a clock, a console tag, START) sliding, or any text sliding in a box under 40 % of its
        width (D465 Pocket Ribbon's clock '11', D470 Night 'SNI', D471 Timeline 73 px for 396); the owner's by-design marquees
        (Terminal's path / 'Directory of', Hero / Cinema console names) are left out
  FAIL  two different texts over each other (D459 Cover details' 'All games' chip on the selected title)
  A row / grid of game names (over-long texts of one box width on 2+ rows of a scrolling container: faded at rest by design), decorative texts ("decor", Night's watermark), no-art plates ("plate", homecut's D445 rule), unplaced / off-screen / 0 x 0 /
  paged nodes are left out.
  NOT TESTED  nothing to grade in the dump
  INFRA a dump without "texts" / "nodes" (a build before 810's dump fields: "decor", "slides")
Exit code: qalib (0 = PASS only).
"""
import glob, json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import qalib  # noqa: E402

TOL = 2
NEAR_PX = 2
SHORT = 12
TINY = 0.4


def rect(a):
    x, y, w, h = a
    return (x, y, x + w, y + h)


# The owner's by-design marquees (PC session brief, 2 Dec): Terminal's path and 'Directory of', the Hero / Cinema console names.
BY_DESIGN_SLIDES = (("TERMINAL", lambda t: t.startswith("C:\\") or t.lower().startswith("directory of")),
                    ("HERO", lambda t: True), ("CINEMA", lambda t: True))


def shown_ok(n, sw, sh):
    """On screen and drawn: placed, a shown box at least 6 px each way (a sliver at a clip's edge is not read), its centre on the
    screen, not a paged-away row."""
    if n.get("placed", True) is False or n.get("paged"):
        return False
    s = n.get("shown") or [0, 0, 0, 0]
    if s[2] < 6 or s[3] < 6:
        return False
    cx, cy = s[0] + s[2] / 2, s[1] + s[3] / 2
    return not (sw and sh) or (0 <= cx <= sw and 0 <= cy <= sh)


def overlap(a, b):
    ra, rb = rect(a), rect(b)
    return min(ra[2], rb[2]) - max(ra[0], rb[0]), min(ra[3], rb[3]) - max(ra[1], rb[1])


def gap(a, b):
    ra, rb = rect(a), rect(b)
    dx = max(0, max(ra[0], rb[0]) - min(ra[2], rb[2])); dy = max(0, max(ra[1], rb[1]) - min(ra[3], rb[3]))
    return (dx * dx + dy * dy) ** 0.5


def centre_in(s, r):
    cx, cy = s[0] + s[2] / 2, s[1] + s[3] / 2
    rr = rect(r)
    return rr[0] <= cx <= rr[2] and rr[1] <= cy <= rr[3]


def norm(t):
    return " ".join((t or "").split()).casefold()


def under_status(nodes, bars, sw, sh):
    out = []
    for b in bars:
        for n in nodes:
            if n.get("kind") != "control" or not shown_ok(n, sw, sh):
                continue
            s = n["shown"]
            if centre_in(s, b["shown"]):
                continue  # the cluster's own pieces (search, bell, picture)
            if centre_in(b["shown"], s):
                continue  # a container the cluster lies in (the home's own full-screen clickable area, a panel) - not beside it
            ox, oy = overlap(s, b["shown"])
            if ox > TOL and oy > TOL:
                out.append(f"{n.get('label', '')!r} under the status cluster ({ox}x{oy} px at {s})")
    return out


def twice(texts, density, sw, sh):
    """D463: a no-art tile's own name ("plate") repeated by a caption ON the tile (touching or over it - Channel, Hub, Live tiles,
    Twin showcase on 808). A caption under a tile, a layout's dedicated title area ("title", the D445 rule) and names in panels
    elsewhere are by design (the owner's 808 gallery review), as are two names that are not plates."""
    out, seen = [], set()
    near = NEAR_PX
    vis = [t for t in texts if shown_ok(t, sw, sh) and not t.get("decor") and len(norm(t.get("text"))) >= 4]
    for i in range(len(vis)):
        for j in range(i + 1, len(vis)):
            a, b = vis[i], vis[j]
            k = norm(a.get("text"))
            if k != norm(b.get("text")) or k in seen:
                continue
            if not (a.get("plate") or b.get("plate")) or a.get("title") or b.get("title"):
                continue
            g = gap(a["shown"], b["shown"])
            if g <= near:
                seen.add(k)
                out.append(f"{a.get('text', '')!r} shown twice {g:.0f} px apart ({a['shown']} / {b['shown']})")
    return out


def same_line_twice(texts, sw, sh):
    """812 (D478 - Resume on 810: 'All gamesAll games', 'Game Boy' over 'Game Boy'): the same words twice on one line, touching or
    over each other (a gap of at most 8 px) - one label drawn by two parts. Lines apart (a caption under a picture's name) are not."""
    out, seen = [], set()
    # (a fanned card's labels repeat the next card's - 'Rarity', 'Never played' on Cards - the card under is cut by the one on top:
    # cut or turned texts are not one label drawn twice)
    vis = [t for t in texts if shown_ok(t, sw, sh) and not t.get("decor") and len(norm(t.get("text"))) >= 3 and not clipped(t) and not turned(t)]
    for i in range(len(vis)):
        for j in range(i + 1, len(vis)):
            a, b = vis[i], vis[j]
            k = norm(a.get("text"))
            if k != norm(b.get("text")) or k in seen:
                continue
            sa, sb = a["shown"], b["shown"]
            ca, cb = sa[1] + sa[3] / 2, sb[1] + sb[3] / 2
            if abs(ca - cb) > 0.5 * min(sa[3], sb[3]):
                continue
            gx = max(sa[0], sb[0]) - min(sa[0] + sa[2], sb[0] + sb[2])  # < 0: over each other
            if gx <= 8:
                seen.add(k)
                out.append(f"{a.get('text', '')!r} drawn twice on one line ({'over each other' if gx < 0 else f'{gx} px apart'}: {sa} / {sb})")
    return out


def turned(t):
    """A text drawn turned (a fanned card): its shown box is taller or wider than the one it was laid out in - the box of a
    rotation, not its words' outline."""
    f, s = t.get("full") or [0, 0, 0, 0], t.get("shown") or [0, 0, 0, 0]
    return s[2] > f[2] + 1 or s[3] > f[3] + 1  # (a clip only ever makes it smaller)


def clipped(t):
    """Shown narrower than laid out by more than 2 px without sliding: cut by what it sits in (a card under another)."""
    f, s = t.get("full") or [0, 0, 0, 0], t.get("shown") or [0, 0, 0, 0]
    return not t.get("slides") and s[2] < f[2] - 2


def over_text(texts, sw, sh):
    """Two visible texts over each other (> 2 px both ways) - D459 Cover details' 'All games' chip on the title. Left out: decoration,
    tilted faces (their straight boxes overlap by the tilt), one text inside the other's box by more than 90 % (a label on its own
    backing text) and the same words (graded as a duplicate)."""
    out = []
    # (a sliding / faded still line is laid out at its whole width and drawn clipped to its own box - its laid-out box is not ink)
    vis = [t for t in texts if shown_ok(t, sw, sh) and not t.get("decor") and not t.get("tilt") and not turned(t) and not t.get("slides")]
    for i in range(len(vis)):
        for j in range(i + 1, len(vis)):
            a, b = vis[i], vis[j]
            if norm(a.get("text")) == norm(b.get("text")):
                continue
            # (812, D479 - Cards on 810: a fanned card's label cut by its own card (shown narrower than laid out) under the lit card's
            # label - the card on top hides it; only that pair, a cut text against the lit one, is left out)
            if (clipped(a) and b.get("lit")) or (clipped(b) and a.get("lit")):
                continue
            ox, oy = overlap(a["shown"], b["shown"])
            # (over each other: more than 6 px across and more than a quarter of the lower line's height - line boxes that touch by a
            # few px, the side bearing of a neighbour, are not)
            if ox <= 6 or oy <= max(TOL, 0.25 * min(a["shown"][3], b["shown"][3])):
                continue
            small = min(a["shown"][2] * a["shown"][3], b["shown"][2] * b["shown"][3]) or 1
            if ox * oy > 0.9 * small:
                continue
            out.append(f"{a.get('text', '')[:30]!r} over {b.get('text', '')[:30]!r} ({ox}x{oy} px)")
    return out


def collapsed(nodes, texts, sw, sh):
    out = []
    for n in nodes:
        if n.get("kind") != "control" or not shown_ok(n, sw, sh):
            continue
        s = n["shown"]
        for t in texts:
            if t.get("decor") or t.get("plate") or not shown_ok(t, sw, sh) or not centre_in(t["shown"], s):
                continue
            need = t.get("needW")
            if need is not None and need > s[2] + TOL:
                out.append(f"{n.get('label', '')!r} collapsed: {s[2]} px wide, its {t.get('text', '')!r} needs {need}")
                break
    return out


def sliding(texts, sw, sh, layout=None):
    out = []
    grid_widths = {}
    for t in texts:
        if t.get("scroll") and t.get("needW") is not None and t.get("boxW") is not None and t["needW"] > t["boxW"] + TOL and shown_ok(t, sw, sh):
            w = t["shown"][2]
            grid_widths.setdefault(w, set()).add(t["shown"][1])
    for t in texts:
        words0 = (t.get("text") or "").strip()
        if layout and any(layout == l and ok(words0) for l, ok in BY_DESIGN_SLIDES):
            continue
        if t.get("decor") or t.get("plate") or not shown_ok(t, sw, sh):
            continue
        # (one line that needs more than its box: sliding (810 dumps say "slides") or cut - "scroll" only says it sits in a
        # scrolling container; a still, faded line is laid out at its whole width and never counts here)
        if (t.get("lines") or 1) > 1:
            continue
        # (game names in a scrolling grid - over-long texts in boxes of one width on two rows or more: the unfocused ones rest still
        # and faded by design (775a, D405; a faded line is marked like a slide); homecut / PlateRule grade names. Headers, tags,
        # buttons, clocks and tabs stay graded here.)
        rows = grid_widths.get((t.get("shown") or [0, 0, 0])[2], set())
        if t.get("scroll") and len(rows) >= 2:  # (a grid: its names on two rows or more; a tab strip is one row)
            continue
        need, box = t.get("needW"), t.get("boxW")
        if need is None or box is None or need <= box + TOL:
            continue
        words = (t.get("text") or "").strip()
        if len(words) <= SHORT:
            out.append(f"{words!r} slides in {box} px (needs {need}) - a short label stays whole")
        elif box < TINY * need:
            out.append(f"{words[:40]!r} slides in {box} px of {need} - a box under {int(TINY * 100)} % of its text")
    return out


def check_dump(path):
    name = os.path.basename(path)
    try:
        d = json.load(open(path, encoding="utf-8"))
    except Exception as e:  # noqa: BLE001
        return [qalib.Result(name, qalib.INFRA, f"unreadable dump: {e}")]
    sw, sh = (d.get("screen") or [0, 0])[:2]
    density = d.get("density") or 1
    wins = [w for w in d.get("windows", []) if w.get("focus")]
    if not wins:
        return [qalib.Result(name, qalib.INFRA, "no focused window in the dump")]
    out = []
    for w in wins:
        if "texts" not in w or "nodes" not in w:
            return [qalib.Result(name, qalib.INFRA, "dump has no texts / nodes")]
        texts = [t for t in w.get("texts", [])]
        nodes = [n for n in w.get("nodes", [])]
        bars = [b for b in w.get("statusBars", []) if b.get("placed", True) is not False and (b.get("shown") or [0, 0, 0, 0])[2] > 0]
        if not texts and not nodes:
            out.append(qalib.Result(name, qalib.NOT_TESTED, "nothing on screen to grade"))
            continue
        for label, bad in (("status clear", under_status(nodes, bars, sw, sh)), ("no duplicate", twice(texts, density, sw, sh) + same_line_twice(texts, sw, sh)),
                           ("controls whole", collapsed(nodes, texts, sw, sh)), ("no tiny slide", sliding(texts, sw, sh, d.get("homeLayout"))),
                           ("texts apart", over_text(texts, sw, sh))):
            out.append(qalib.Result(f"{name} {label}", qalib.FAIL if bad else qalib.PASS, "; ".join(bad) or "clear"))
    return out


def main(argv):
    json_out, paths = None, []
    it = iter(argv)
    for a in it:
        if a == "--json":
            json_out = next(it)
        else:
            paths.append(a)
    files = []
    for p in paths:
        files += sorted(glob.glob(os.path.join(p, "**", "*.json"), recursive=True)) if os.path.isdir(p) else [p]
    files = [f for f in files if os.path.basename(f) not in ("ledger.json",)]
    if not files:
        print("clashcheck: no dumps given - NOT TESTED")
        return qalib.EXIT[qalib.NOT_TESTED]
    results = []
    for f in files:
        results += check_dump(f)
    real = [r for r in results if r.status != qalib.NOT_TESTED]
    return qalib.finish(real if real else results, "Clash gate (status / duplicate / collapsed / tiny slide)", json_out)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
