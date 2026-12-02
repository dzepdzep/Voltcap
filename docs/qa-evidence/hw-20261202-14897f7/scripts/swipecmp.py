"""swipecmp.py OUTDIR SC - Settings strip touch check from setswipe2.sh dumps: how far each tab moved (open -> swipe -> swipeback) and
where the D-pad focus is. INJECTED adb swipes; evidence only, PASS when the strip moved > 20 px and came back within 20 px."""
import json, sys
O, sc = sys.argv[1], sys.argv[2]
YH = []
def tabs(p):
    d = json.load(open(p, encoding='utf-8')); w = next(w for w in d['windows'] if w.get('focus'))
    f = [n for n in w['nodes'] if n.get('focused') and n['full'][2] < 600]
    if not YH and f:
        YH.extend([f[0]['full'][1], f[0]['full'][3]])  # the strip row: the focused tab's y / height in the opening frame
    row = {n['label']: n['full'][0] for n in w['nodes'] if YH and abs(n['full'][1] - YH[0]) < 6 and n['full'][3] == YH[1]}
    return row, (f[0]['label'] if f else None)
a, fa = tabs(f'{O}/set_{sc}_open.json'); b, fb = tabs(f'{O}/set_{sc}_swipe.json'); c, fc = tabs(f'{O}/set_{sc}_swipeback.json')
mv = [abs(b[k] - a[k]) for k in a if k in b] if b else []
back = [abs(c[k] - a[k]) for k in a if k in c] if c else []
print(f'open focus {fa}; after swipe focus {fb}; after swipe back focus {fc}')
ok1 = bool(mv) and max(mv) > 20; ok2 = bool(back) and max(back) <= 20
print(('PASS' if ok1 else 'FAIL') + f' Settings {sc} swipe moved the strip (max {max(mv) if mv else 0} px)')
print(('PASS' if ok2 else 'FAIL') + f' Settings {sc} swipe back returned it (max off {max(back) if back else "n/a"} px)')
sys.exit(0 if ok1 and ok2 else 1)
