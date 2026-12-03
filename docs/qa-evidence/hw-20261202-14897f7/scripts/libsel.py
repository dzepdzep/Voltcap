"""libsel.py DUMP - print the Library strip's selected tab: 'label full_x shown_w full_w' (the tab followed by its count digits)."""
import json, re, sys
d = json.load(open(sys.argv[1], encoding='utf-8')); ws = d.get('windows', [])
w = next((w for w in ws if w.get('focus')), ws[0])
cl = [b['shown'] for b in w.get('statusBars', [])]
DIG = re.compile(r'^\s*\d+\s*$')
cy = lambda r: r[1] + r[3] / 2
ns = [n for n in w['nodes'] if n.get('kind') == 'text']
for dg in ns:
    if DIG.match(dg.get('label') or '') and dg['full'][1] < 200:
        for t in ns:
            if t is not dg and abs(cy(t['full']) - cy(dg['full'])) <= 6 and 0 <= dg['full'][0] - (t['full'][0] + t['full'][2]) <= 30:
                print(t['label'].replace(' ', '_'), t['full'][0], t['shown'][2], t['full'][2]); sys.exit(0)
print('none')
