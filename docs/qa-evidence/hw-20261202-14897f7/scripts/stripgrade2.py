"""stripgrade2.py OUTDIR W - grade strip810c.sh (Live tiles, Stacks, Spotlight: R2 x8 then L2 x8 per scale) from its QaClip dumps.
INJECTED input evidence only. These layouts do not mark the current tab in the dump (and the home root's label lags a press), so the
dump checks are: no '+N' counter text; the strip row has at least one whole tab after every press; no strip tab under the status
cluster; the focused game changes on every press (each press did something). Which category each end frame shows (R2end / L2end,
expected 8 steps there and back) is Claude's look at the frames."""
import glob, json, os, re, sys
O, W = sys.argv[1], int(sys.argv[2])
CNT = re.compile(r'^\s*[‹<]?\s*\+\d+\s*[›>]?\s*$')
res = []


def load(p):
    d = json.load(open(p, encoding='utf-8'))
    ws = d.get('windows', [])
    return next((w for w in ws if w.get('focus')), ws[0] if ws else {'nodes': []}), d


def ov(a, b):
    return max(0, min(a[0] + a[2], b[0] + b[2]) - max(a[0], b[0])) * max(0, min(a[1] + a[3], b[1] + b[3]) - max(a[1], b[1]))


def grade(ok, msg):
    res.append(('PASS ' if ok else 'FAIL ') + msg)


for lay in ('LIVE', 'STACKS', 'SPOT'):
    for sc in ('x10', 'x13', 'x13c'):
        p0 = f'{O}/{lay}_{sc}_0.json'
        if not os.path.exists(p0):
            continue
        w0, d0 = load(p0)
        sw, sh = d0['screen'][:2]
        cl0 = [b['shown'] for b in w0.get('statusBars', [])]
        # the strip row: the row of texts holding 'All' (the start category) in the top 40 % of the screen, below the cluster
        alls = [n for n in w0['nodes'] if n.get('kind') == 'text' and n.get('label') == 'All' and n['full'][1] < sh * 0.4]
        if not alls:
            res.append(f'INFO {lay} {sc}: no category strip with "All" in the top of the screen - not graded by dump (frames only)'); continue
        yy = alls[0]['full'][1] + alls[0]['full'][3] / 2
        for tag in ('R2', 'L2'):
            fs = sorted(glob.glob(f'{O}/{lay}_{sc}_{tag}_*.json'), key=lambda p: int(re.search(r'_(\d+)\.json$', p).group(1)))
            if not fs:
                grade(False, f'{lay} {sc} {tag}: no dumps (INFRA)'); continue
            cnt, empty, under, same, games = [], [], [], [], []
            prev = d0.get('focusedGame') if tag == 'R2' else None
            if tag == 'L2':
                _, dl = load(sorted(glob.glob(f'{O}/{lay}_{sc}_R2_*.json'), key=lambda p: int(re.search(r'_(\d+)\.json$', p).group(1)))[-1])
                prev = dl.get('focusedGame')
            for p in fs:
                w, d = load(p)
                cnt += [n['label'] for n in w['nodes'] if n.get('kind') == 'text' and CNT.match(n.get('label') or '')]
                row = [n for n in w['nodes'] if n.get('kind') == 'text' and abs(n['full'][1] + n['full'][3] / 2 - yy) < 12]
                if not [n for n in row if n['shown'][2] >= n['full'][2] - 1 and n['full'][2] > 0 and 0 <= n['full'][0] and n['full'][0] + n['full'][2] <= sw]:
                    empty.append(os.path.basename(p))
                cl = [b['shown'] for b in w.get('statusBars', [])]
                under += [n['label'] for n in row if n['shown'][2] > 0 and any(ov(n['shown'], c) > 0 for c in cl)]
                g = d.get('focusedGame')
                games.append((g or '').rsplit('/', 1)[-1][:24])
                if g == prev:
                    same.append(os.path.basename(p))
                prev = g
            grade(not cnt, f'{lay} {sc} {tag} x{len(fs)}: no +N counters {sorted(set(cnt)) if cnt else ""}')
            grade(not empty, f'{lay} {sc} {tag}: a whole tab in the strip after every press {empty[:3] if empty else ""}')
            grade(not under, f'{lay} {sc} {tag}: no strip tab under the status cluster {sorted(set(under)) if under else ""}')
            grade(not same, f'{lay} {sc} {tag}: the focused game changed on every press {same[:3] if same else ""}')
            res.append(f'INFO {lay} {sc} {tag}: focused games {games}')
for r in res:
    print(r)
fails = [r for r in res if r.startswith('FAIL')]
print(f'stripgrade2: {sum(r.startswith("PASS") for r in res)} PASS, {len(fails)} FAIL')
sys.exit(1 if fails else 0)
