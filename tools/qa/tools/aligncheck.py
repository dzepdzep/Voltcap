#!/usr/bin/env python3
"""814 (owner, 3 Dec 2026): home alignment audit - do the text column and the game row share one left edge?

  python tools/qa/tools/aligncheck.py DUMP.json [...] [--json OUT]

For each QaClip home dump: the text column's left edge = the smallest x of the texts that are not inside a game tile, not in a
scrolling strip and below the status bar, in the left third of the screen; the row's edge = the smallest on-screen x of the game
tiles (badgeTiles) that start in the left third. A difference of 3 - 14 dp is a NEAR MISS (two independent paddings that almost
agree) -> FAIL; 0 - 2 dp PASS; more than 14 dp is a deliberate offset (an indented row, a side panel) -> SKIP, as are dumps without
both. Texts inside pills / buttons sit a pill's padding in: they are left out on purpose (the pill's edge isn't in the dump).
815 (D496): the dump's "edges" (QaClip, AlignEdgeTag) are boxes whose visible edge is what the eye lines up - the category
title's pill ("category": a text inside it counts at the pill's edge) and a tile's frame ("tile": the row's edge is the frame's,
not the picture's inside it).
815b (owner, 3 Dec 2026: "Preserve Channel's intentionally centered grid"): a Channel home (the dump's homeLayout CHAN) centres its grid
on purpose, so its offset is reported as DELIBERATE (shown, never graded, never PASS). Every other layout is graded as before.
Exit 0 all PASS / SKIP / DELIBERATE, 1 a FAIL, 3 nothing graded.
"""
import json, os, sys

# owner decisions: a layout whose offset is designed, not a near miss (never PASS, never graded)
DELIBERATE = {"CHAN": "Channel's centred grid, kept by the owner (3 Dec 2026)"}


def edges(d):
    sw = d['screen'][0]; dens = float(d.get('density') or 1)
    bars = [b for w in d.get('windows', []) for b in w.get('statusBars', []) if b.get('shown') and b['shown'][2] > 0]
    top = max((b['shown'][1] + b['shown'][3] for b in bars), default=0)
    tx, cards = [], []
    def inside(s, e):
        return e[0] - 1 <= s[0] and s[0] + s[2] <= e[0] + e[2] + 1 and e[1] - 1 <= s[1] and s[1] + s[3] <= e[1] + e[3] + 1
    for w in d.get('windows', []):
        if not w.get('focus', True): continue
        boxes = [(e.get('what', ''), e.get('shown') or [0, 0, 0, 0]) for e in w.get('edges', [])]
        boxes = [(k, s) for k, s in boxes if s[2] > 0]
        for t in w.get('texts', []):
            s = t.get('shown') or [0, 0, 0, 0]
            if s[2] <= 0 or t.get('tile') or t.get('scroll') or s[1] < top or s[0] > sw / 3: continue
            box = next((e for k, e in boxes if k != 'tile' and inside(s, e)), None)
            tx.append((box[0], t.get('text', '')) if box else (s[0], t.get('text', '')))
        for b in w.get('badgeTiles', []):
            s = b.get('shown') or [0, 0, 0, 0]
            if s[2] <= 0 or s[0] > sw / 3: continue
            frame = next((e for k, e in boxes if k == 'tile' and inside(s, e)), None)
            cards.append(frame[0] if frame else s[0])
    return dens, (min(tx) if tx else None), (min(cards) if cards else None)


def main():
    a = sys.argv[1:]; out = None
    if '--json' in a: i = a.index('--json'); out = a[i + 1]; del a[i:i + 2]
    res, fails, graded = [], 0, 0
    for f in a:
        try: d = json.load(open(f, encoding='utf-8'))
        except Exception as e: print('INFRA', f, e); continue
        dens, t, c = edges(d)
        name = os.path.basename(f)
        if t is None or c is None:
            v = 'SKIP'; msg = 'no text column and row edge both'
        else:
            dx = abs(t[0] - c) / dens
            msg = 'text %r at %d px, first card at %d px: %.1f dp apart' % (t[1][:24], t[0], c, dx)
            v = 'PASS' if dx <= 2 else ('FAIL' if dx <= 14 else 'SKIP')
            if d.get('homeLayout') in DELIBERATE and v != 'SKIP':
                v = 'DELIBERATE'; msg += ' - ' + DELIBERATE[d['homeLayout']]
            if v not in ('SKIP', 'DELIBERATE'): graded += 1
            if v == 'FAIL': fails += 1
        res.append({'dump': name, 'verdict': v, 'detail': msg})
        print('[%s] %s %s' % (v, name, msg))
    print('Alignment gate (text column vs first card): %s  (FAIL=%d, graded=%d, total=%d)' % ('FAIL' if fails else ('PASS' if graded else 'NOT TESTED'), fails, graded, len(res)))
    if out: json.dump(res, open(out, 'w', encoding='utf-8'), indent=1)
    return 1 if fails else (0 if graded else 3)


if __name__ == '__main__':
    sys.exit(main())
