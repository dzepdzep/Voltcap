"""nodeat.py CLIP.json REGEX [N] - centre "x y" of the N-th (0-based) node in the focused window whose label matches REGEX
(shown box [x,y,w,h], px). Prints nothing when not found. `--list REGEX` prints every match with its box."""
import json, re, sys
a = sys.argv[1:]
lst = a[0] == '--list'
if lst:
    a = a[1:]
d = json.load(open(a[0], encoding='utf-8'))
rx = re.compile(a[1]); k = int(a[2]) if len(a) > 2 else 0
hits = []
for w in d.get('windows', []):
    if not w.get('focus'):
        continue
    for n in w.get('nodes', []):
        s = n.get('shown') or [0, 0, 0, 0]
        if s[2] > 0 and s[3] > 0 and rx.search(n.get('label', '') or ''):
            hits.append((n.get('label'), s, n.get('focused')))
hits.sort(key=lambda h: (h[1][1], h[1][0]))
if lst:
    for h in hits:
        print(repr(h[0]), h[1], 'FOCUSED' if h[2] else '')
elif len(hits) > k:
    s = hits[k][1]
    print(round(s[0] + s[2] / 2), round(s[1] + s[3] / 2))
