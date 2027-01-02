#!/usr/bin/env python3
"""957: the museum's consoles. docs/claude/museum/consoles_*.json hold what was measured (sizes, pieces, colours, sources, what is an
estimate); this writes the short form the app builds its shapes from: app/src/main/assets/museum/consoles.json.

  python3 -I tools/museum/consoles.py

Millimetres; x to the right, y up, z from the front to the back. No maker's name, logo or emblem on any of them."""
import glob, json, os, re, sys
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
HAND = {'psp', 'psvita', 'android', 'gamegear', 'gb', 'gameboy', 'gbc', 'gba', 'gbasp', 'gba_sp', 'nds', 'ds', 'dslite', 'nds_lite', 'ndsl', '3ds', 'n3ds', 'lynx', 'ngp', 'ngpc', 'wonderswan', 'wsc', 'switch_handheld', 'virtualboy'}
# Shown turned a little: what makes it known is on its side.
TURN = {'xboxseries_s': 0.75, 'xboxseries_x': 0.35, 'ps5': 0.45, 'pc': 0.55}
# What the pieces alone don't say (each from the notes of its own file).
FIX = {
    ('ps3', 'domed shell'): [dict(x=0, w=165), dict(x=165, w=160, profile_zy=[[30, 29], [0, 38], [0, 44], [39, 44], [39, 78], [90, 92], [140, 98], [200, 92], [274, 68], [264, 58], [264, 29]])],
    ('ps3_slim', 'upper shell'): [dict(x=0, w=120), dict(x=120, w=170, profile_zy=[[28, 38.5], [28, 51], [80, 60], [140, 65], [200, 63], [290, 48], [290, 38.5]]), dict(x=120, w=170, profile_zy=[[0, 46.5], [0, 48], [28, 51], [28, 46.5]])],
    ('psx', 'lower tray'): [dict(kind='box')],
    ('psx', 'eject mark'): [],
}
def hexof(c):
    m = re.search(r'#([0-9a-fA-F]{6})', str(c)); return m.group(1).lower() if m else '808080'
def dark(c):
    """Blacks measured under studio light read too grey (the notes say so): a little darker, the rest as measured."""
    r, g, b = (int(c[i:i + 2], 16) for i in (0, 2, 4)); m = max(r, g, b)
    # (A nearly grey black took the lamp's or the sky's tint in the photo.)
    if m < 110 and m - min(r, g, b) < 34: a = (r + g + b) / 3; r, g, b = (a + (v - a) * 0.3 for v in (r, g, b))
    k = 0.62 if m < 70 else 0.62 + 0.38 * min(1, (m - 70) / 70)
    return '%02x%02x%02x' % tuple(round(v * k) for v in (r, g, b))
def axis(p):
    a = p.get('axis') or ''
    m = re.search(r'axis[ :]*([xyz])\b', p['note']) if not a else None
    if a: return a[-1]
    if m: return m.group(1)
    if 'vertical' in p['note']: return 'y'
    w, h, d = p['w'], p['h'], p['d']; s = sorted([(abs(w - h), 'z'), (abs(w - d), 'y'), (abs(h - d), 'x')]); return s[0][1]
def num(v): v = round(float(v), 2); return int(v) if v == int(v) else v
def piece(p):
    out = dict(k={'box': 'b', 'rounded box': 'r', 'plate': 'p', 'cylinder': 'c', 'wedge': 'b', 'cut': 'b'}[p['kind']], a=[num(p[k]) for k in 'xyzwhd'], c=dark(hexof(p['color'])))
    if p['kind'] == 'cylinder': out['axis'] = axis(p)
    for key, ax in (('profile_zy', 'x'), ('outline_xz', 'y'), ('front_edge_xy', None), ('front_outline_xy', None)):
        if key in p and ax: out['k'] = 'e'; out['axis'] = ax; out['o'] = [num(v) for q in p[key] for v in q]
    if 'y_top_front' in p: out['k'] = 's'; out['top'] = [num(p['y_top_front']), num(p['y_top_back'])]
    if p.get('taper') and p['kind'] == 'wedge': out['k'] = 't'; out['taper'] = p['taper'] if isinstance(p['taper'], (int, float)) else 0.9
    return out
def skip(p):
    t = (p['name'] + ' ' + p['note']).lower()
    return p['kind'] == 'cut' or 'SUBTRACT' in p['note'] or any(w in p['name'].lower() for w in ('emblem', 'logo', 'wordmark', 'lettering')) or 'do not draw' in t
def pieces(i, ps):
    out = []
    for p in ps:
        if skip(p): continue
        f = FIX.get((i, p['name']))
        out += [piece({**p, **x}) for x in f] if f is not None else [piece(p)]
    return out
def main():
    all_ = {}
    for f in sorted(glob.glob(os.path.join(ROOT, 'docs/claude/museum/consoles_*.json'))):
        for x in json.load(open(f)):
            i = x['id']; s = x['size_mm']; e = dict(size=[num(s['w']), num(s['h']), num(s['d'])], parts=pieces(i, x['parts']))
            if i in HAND: e['stand'] = True
            if i in TURN: e['turn'] = TURN[i]
            c = x.get('controller') or {}
            if c.get('parts') and i not in HAND: e['pad'] = dict(size=[num(c['size_mm'][k]) for k in 'whd'], parts=pieces(i + '/pad', c['parts']))
            all_[i] = e
    out = os.path.join(ROOT, 'app/src/main/assets/museum/consoles.json')
    open(out, 'w').write('{\n' + ',\n'.join(json.dumps(k) + ':' + json.dumps(v, separators=(',', ':')) for k, v in all_.items()) + '\n}\n')
    print(len(all_), 'consoles', os.path.getsize(out), 'bytes:', ' '.join(all_))
main()
