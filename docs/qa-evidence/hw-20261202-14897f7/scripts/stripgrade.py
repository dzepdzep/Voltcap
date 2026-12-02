"""stripgrade.py - grade the 810 category-strip walk (strip810.sh) from its QaClip dumps. INJECTED input evidence only.
  stripgrade.py --y CLIP        y centre of the Settings strip's focused tab (for the swipe)
  stripgrade.py --ylib CLIP     y centre of the Library strip (for the swipe)
  stripgrade.py OUTDIR W        grade every sequence; one PASS / FAIL line per check, exit 0 only when all PASS
Checks: no '+N' counter text anywhere; the focused (Settings) / selected (Library, Pocket Quest) tab whole and on screen after every
press; one tab per press in strip order; focus never lost; the selected tab clear of the status cluster; a swipe moves the strip and
keeps the focus; the strip's offset moves only when the new tab was not already whole (else 'reposition' is reported)."""
import glob, json, os, re, sys
CNT = re.compile(r'^\s*[‹<]?\s*\+\d+\s*[›>]?\s*$')
DIG = re.compile(r'^\d+$')


def win(p):
    d = json.load(open(p, encoding='utf-8'))
    for w in d.get('windows', []):
        if w.get('focus'):
            return w
    return {'nodes': [], 'texts': [], 'statusBars': []}


def cy(r):
    return r[1] + r[3] / 2


def vis(r, W):
    return r[2] > 0 and r[3] > 0


def whole(n, W):
    f, s = n['full'], n['shown']
    return s[2] >= f[2] - 2 and s[3] >= f[3] - 2 and s[0] >= -1 and s[0] + s[2] <= W + 1


def counters(w):
    cl = [b['full'] for b in w.get('statusBars', [])]  # the status cluster's own '+2' (controllers) is not a strip counter
    out = [n.get('label') for n in w['nodes'] if CNT.match(n.get('label') or '') and vis(n.get('shown') or [0] * 4, 0)
           and not any(overlap(n['full'], c) > 0 for c in cl)]
    out += [t.get('text') for t in w.get('texts', []) if CNT.match(t.get('text') or '') and t.get('placed', True)
            and vis(t.get('shown') or [0] * 4, 0) and not any(overlap(t['full'], c) > 0 for c in cl)]
    return out


H0 = [0]


def set_strip(w, y0):
    """Settings strip = nodes on the focused tab's row (its full y centre +- 8 px) and of a tab's height (the group label beside the
    strip, e.g. 'Look', is shorter), in layout (full x) order."""
    ns = [n for n in w['nodes'] if n.get('label') and abs(cy(n['full']) - y0) <= 8 and not CNT.match(n.get('label') or '')
          and (not H0[0] or abs(n['full'][3] - H0[0]) <= 8)]
    return sorted(ns, key=lambda n: n['full'][0])


def in_cluster(n, w):
    return any(overlap(n['full'], b['full']) > 0 for b in w.get('statusBars', []))


def row_of(w, y):
    return sorted([n for n in w['nodes'] if n.get('kind') == 'text' and abs(cy(n['full']) - y) <= 8 and not in_cluster(n, w)
                   and not DIG.match(n.get('label') or '') and not CNT.match(n.get('label') or '')], key=lambda n: n['full'][0])


def lib_strip(w):
    """Library strip: the row holding the selected tab (a tab followed by its game-count digits; the count may be animating in,
    so its laid-out box counts). Pocket Quest marks no selected tab in the dump: (row, None)."""
    ns = [n for n in w['nodes'] if n.get('kind') == 'text' and not in_cluster(n, w)]
    for d in ns:
        if DIG.match(d.get('label') or '') and d['full'][1] < 200:
            for t in ns:
                if t is not d and abs(cy(t['full']) - cy(d['full'])) <= 6 and 0 <= d['full'][0] - (t['full'][0] + t['full'][2]) <= 30:
                    return row_of(w, cy(t['full'])), t
    return [], None


def overlap(a, b):
    return max(0, min(a[0] + a[2], b[0] + b[2]) - max(a[0], b[0])) * max(0, min(a[1] + a[3], b[1] + b[3]) - max(a[1], b[1]))


if sys.argv[1] in ('--y', '--ylib'):
    w = win(sys.argv[2])
    if sys.argv[1] == '--y':
        f = [n for n in w['nodes'] if n.get('focused') and n.get('label')]
        if f:
            print(round(cy(f[0]['shown'])))
    else:
        row, sel = lib_strip(w)
        if sel:
            print(round(cy(sel['shown'])))
    sys.exit(0)

O, W = sys.argv[1], int(sys.argv[2])
res = []


def grade(ok, msg):
    res.append(('PASS ' if ok else 'FAIL ') + msg)


def clips(prefix):
    fs = glob.glob(f'{O}/{prefix}_*.json')
    return sorted(fs, key=lambda p: int(re.search(r'_(\d+)\.json$', p).group(1)) if re.search(r'_(\d+)\.json$', p) else -1)


for p0 in sorted(glob.glob(f'{O}/set_*_0.json')):
    sc = p0.split('set_')[1].split('_0')[0]
    w0 = win(p0)
    f0 = [n for n in w0['nodes'] if n.get('focused') and n.get('label')]
    if not f0:
        grade(False, f'Settings {sc}: no focused tab at the start ({os.path.basename(p0)})'); continue
    y0 = cy(f0[0]['full']); H0[0] = f0[0]['full'][3]
    tabs = [n['label'] for n in set_strip(w0, y0)]
    vis0 = [n['label'] for n in set_strip(w0, y0) if whole(n, W)]
    res.append(f'INFO Settings {sc}: {len(tabs)} tabs, {len(vis0)} whole on screen at the start: {vis0}')
    grade(not counters(w0), f'Settings {sc}: no +N counter at the start {counters(w0) or ""}')
    for tag, step in (('R', 1), ('L', -1), ('R1', 0), ('L1', 0)):
        prev_idx = tabs.index(f0[0]['label']) if f0[0]['label'] in tabs else None
        prev_w = w0
        bad, cnt, order, repos, seq = [], [], [], 0, []
        files = [p for p in clips(f'set_{sc}_{tag}') if re.search(rf'set_{sc}_{tag}_\d+\.json$', p)]
        if tag == 'L':  # the LEFT walk starts where the RIGHT walk ended
            rf = [p for p in clips(f'set_{sc}_R') if re.search(rf'set_{sc}_R_\d+\.json$', p)]
            if rf:
                pw = win(rf[-1]); ff = [n for n in pw['nodes'] if n.get('focused') and n.get('label')]
                prev_idx = tabs.index(ff[0]['label']) if ff and ff[0]['label'] in tabs else None; prev_w = pw
        for p in files:
            w = win(p)
            st = set_strip(w, y0)
            f = [n for n in st if n.get('focused')]
            cnt += counters(w)
            if len(f) != 1:
                bad.append(f'{os.path.basename(p)}: {len(f)} focused tabs in the strip'); prev_w = w; continue
            f = f[0]; seq.append(f['label'])
            if not whole(f, W):
                bad.append(f"{os.path.basename(p)}: focused '{f['label']}' not whole (full {f['full']} shown {f['shown']})")
            idx = tabs.index(f['label']) if f['label'] in tabs else None
            if step and idx is not None and prev_idx is not None:
                exp = min(max(prev_idx + step, 0), len(tabs) - 1)
                if idx != exp:
                    order.append(f"{os.path.basename(p)}: '{f['label']}' (#{idx}) after #{prev_idx}, expected #{exp}")
            # reposition: the strip moved although the new focused tab was already whole in the previous frame
            pst = {n['label']: n for n in set_strip(prev_w, y0)}
            pf = pst.get(f['label'])
            if pf is not None and whole(pf, W) and abs(pf['full'][0] - f['full'][0]) > 4:
                repos += 1
            prev_idx, prev_w = idx, w
        if not files:
            grade(False, f'Settings {sc} {tag}: no dumps (INFRA)'); continue
        grade(not bad, f'Settings {sc} {tag} x{len(files)}: focused tab whole + one focus every press ' + ('; '.join(bad[:4]) if bad else ''))
        grade(not cnt, f'Settings {sc} {tag}: no +N counters {sorted(set(cnt)) if cnt else ""}')
        if step:
            grade(not order, f'Settings {sc} {tag}: one tab per press in strip order ' + ('; '.join(order[:4]) if order else ''))
        res.append(f'INFO Settings {sc} {tag}: focus path {seq}; strip moved with the tab already whole: {repos}x')
    for tag in ('swipe', 'swipeback'):
        p = f'{O}/set_{sc}_{tag}.json'
        if not os.path.exists(p):
            grade(False, f'Settings {sc} {tag}: no dump (INFRA)'); continue
        w = win(p); st = set_strip(w, y0)
        base = win(f'{O}/set_{sc}_L1_3.json') if os.path.exists(f'{O}/set_{sc}_L1_3.json') else w0
        b = {n['label']: n['full'][0] for n in set_strip(base, y0)}
        moved = [abs(n['full'][0] - b[n['label']]) for n in st if n['label'] in b]
        f = [n for n in st if n.get('focused')]
        grade(bool(moved) and max(moved) > 20 if tag == 'swipe' else True,
              f'Settings {sc} {tag}: the touch swipe moved the strip (max {max(moved) if moved else 0} px)')
        grade(len(f) == 1, f"Settings {sc} {tag}: focus kept ({f[0]['label'] if f else 'none'})")

for kind, name in (('lib', 'Library'), ('pq', 'Pocket Quest')):
    for p0 in sorted(glob.glob(f'{O}/{kind}_*_0.json')):
        sc = p0.split(f'{kind}_')[1].split('_0')[0]
        w0 = win(p0); row0, sel0 = lib_strip(w0)
        if not sel0 and kind == 'pq':
            # Pocket Quest marks no selected tab in the dump (its gold chip is a picture): counters + a whole tab every press here,
            # the selected chip whole is Claude's look at the pq_*_R2end frames
            yy = None
            for n in w0['nodes']:
                if n.get('kind') == 'text' and n.get('label') == 'All' and n['full'][1] < 120:
                    yy = cy(n['full'])
            if yy is None:
                grade(False, f'{name} {sc}: the strip row not found ({os.path.basename(p0)})'); continue
            fs = [p0] + [p for p in clips(f'pq_{sc}_R2') if re.search(r'_R2_\d+\.json$', p)] + [p for p in clips(f'pq_{sc}_L2') if re.search(r'_L2_\d+\.json$', p)]
            cnt, empty = [], []
            for p in fs:
                w = win(p); cnt += counters(w)
                if not [n for n in row_of(w, yy) if whole(n, W) and n['shown'][2] > 0]:
                    empty.append(os.path.basename(p))
            grade(not cnt, f'{name} {sc} ({len(fs)} dumps): no +N counters {sorted(set(cnt)) if cnt else ""}')
            grade(not empty, f'{name} {sc}: a whole tab in the strip after every press {empty[:4] if empty else ""}')
            res.append(f'INFO {name} {sc}: the selected chip is not in the dump - judged on the pq_{sc}_R2end frame')
            continue
        if not sel0:
            grade(False, f'{name} {sc}: selected tab not found at the start ({os.path.basename(p0)})'); continue
        cl = [b['shown'] for b in w0.get('statusBars', []) if b.get('placed', True)]
        wh = [n['label'] for n in row0 if whole(n, W)]
        clash = [n['label'] for n in row0 if vis(n['shown'], W) and any(overlap(n['shown'], c) > 0 for c in cl)]
        res.append(f'INFO {name} {sc}: {len(row0)} tabs, whole on screen at the start: {wh}')
        grade(not counters(w0), f'{name} {sc}: no +N counter at the start {counters(w0) or ""}')
        grade(not clash, f'{name} {sc}: no tab under the status cluster at the start {clash or ""}')
        if kind == 'lib':
            right = min([b['full'][0] for b in w0.get('statusBars', []) if abs(cy(b['full']) - cy(sel0['full'])) < 20] + [W])
            hidden_room = [n['label'] for n in row0 if n['shown'][2] == 0 and n['full'][0] >= 0 and n['full'][0] + n['full'][2] <= right - 40]
            grade(not hidden_room, f'{name} {sc}: no tab hidden while inside the strip room (a part-shown tab at a faded edge is fine) {hidden_room or ""}')
        for tag in ('R2', 'L2'):
            bad, cnt, path, clash2, under = [], [], [], [], []
            files = [p for p in clips(f'{kind}_{sc}_{tag}') if re.search(rf'{kind}_{sc}_{tag}_\d+\.json$', p)]
            for p in files:
                w = win(p); row, sel = lib_strip(w); cnt += counters(w)
                if not sel:
                    bad.append(f'{os.path.basename(p)}: no selected tab'); continue
                path.append(sel['label'])
                if not whole(sel, W):
                    bad.append(f"{os.path.basename(p)}: selected '{sel['label']}' not whole (full {sel['full']} shown {sel['shown']})")
                cl = [b['shown'] for b in w.get('statusBars', []) if b.get('placed', True)]
                if any(overlap(sel['shown'], c) > 0 for c in cl):
                    clash2.append(sel['label'])
            if not files:
                grade(False, f'{name} {sc} {tag}: no dumps (INFRA)'); continue
            grade(not bad, f'{name} {sc} {tag} x{len(files)}: the selected tab whole after every press ' + ('; '.join(bad[:4]) if bad else ''))
            grade(not cnt, f'{name} {sc} {tag}: no +N counters {sorted(set(cnt)) if cnt else ""}')
            grade(not clash2, f'{name} {sc} {tag}: selected tab never under the status cluster {sorted(set(clash2)) if clash2 else ""}')
            res.append(f'INFO {name} {sc} {tag}: path {path}')
        p = f'{O}/{kind}_{sc}_swipe.json'
        if os.path.exists(p):
            w = win(p); row, sel = lib_strip(w)
            bw = win(clips(f'{kind}_{sc}_L2')[-1]) if clips(f'{kind}_{sc}_L2') else w0
            yy = cy(sel0['full'])
            b = {n['label']: n['full'][0] for n in row_of(bw, yy)}
            moved = [abs(n['full'][0] - b[n['label']]) for n in row_of(w, yy) if n['label'] in b]
            grade(bool(moved) and max(moved) > 20, f'{name} {sc} swipe: the touch swipe moved the strip (max {max(moved) if moved else 0} px)')

for r in res:
    print(r)
fails = [r for r in res if r.startswith('FAIL')]
print(f'stripgrade: {sum(r.startswith("PASS") for r in res)} PASS, {len(fails)} FAIL')
sys.exit(1 if fails else 0)
