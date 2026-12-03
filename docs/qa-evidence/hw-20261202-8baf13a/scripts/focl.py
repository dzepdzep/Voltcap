import json, sys
d = json.load(open(sys.argv[1], encoding='utf-8'))
out = []
for w in d.get('windows', []):
    for n in w.get('nodes', []):
        if n.get('focused'):
            out.append(f"{n.get('label','')!r} {n.get('shown')}")
print(' || '.join(out) or 'NO FOCUS')
