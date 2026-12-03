#!/usr/bin/env python3
"""HW-34 (812-art): As designed vs Automatic on the device - compare, grade, gallery.

  python tools/qa/tools/hw34cmp.py RUNDIR [--gallery OUTDIR --label "KONKR qa fd70684"]

RUNDIR = a pulled /sdcard/pc/<TAG> of tools/qa/device/hw34.sh: <LAYOUT>_<MODE>_<ART>_<SCALE>_<n>.png + qa_clip/*.json + log.txt.
For every shot taken in both modes it measures how much of the picture changed (the status bar band - its clock - left out):
- ART wide (the fixture gives EVERY game a wide picture): Automatic must change NOTHING -> PASS under 1.5 % of the pixels (moving
  theme scenes / marquees are the slack), else FAIL (a real-art game must look the same).
- ART real (the QA library as it is - real art for some games, none for others, so Automatic is meant to change the art-less
  tiles): reported CHANGED / same like covers / none; whether a real picture itself changed is judged in the frames.
- ART covers / none (the fallback cases): the change is listed (expected on the apps / cover-only / no-art games); judged by eye.
It then runs clashcheck.py on the Automatic dumps (no overlaps / duplicate names introduced) and reports the log's STOP / restore.
--gallery: self-contained HTML files (pictures inlined as JPEG), each under 25 MB, one row per shot: As designed | Automatic.
Exit 0 = every graded check PASS; 1 = a FAIL; 3 = nothing to compare (NOT TESTED).
"""
import base64, io, json, os, re, subprocess, sys
from PIL import Image, ImageChops

NAME = re.compile(r'^(?P<lay>.+?)_(?P<mode>AS_DESIGNED|AUTOMATIC|CROP)_(?P<art>[a-z]+)_(?P<sc>x\d+c?)_(?P<n>\d+)\.png$')


def changed(a, b, band):
    a = Image.open(a).convert('L'); b = Image.open(b).convert('L')
    if a.size != b.size: return 1.0
    w, h = a.size; top = int(h * band)
    d = ImageChops.difference(a.crop((0, top, w, h)), b.crop((0, top, w, h))).point(lambda v: 255 if v > 24 else 0)
    return sum(d.histogram()[255:]) / float(w * (h - top))


def main():
    args = sys.argv[1:]
    if not args: print(__doc__); return 2
    run = args[0]; gal = None; label = os.path.basename(run.rstrip('/\\'))
    if '--gallery' in args: gal = args[args.index('--gallery') + 1]
    if '--label' in args: label = args[args.index('--label') + 1]
    shots = {}
    for f in sorted(os.listdir(run)):
        m = NAME.match(f)
        if m: shots.setdefault((m['lay'], m['art'], m['sc'], m['n']), {})[m['mode']] = os.path.join(run, f)
    games = {}
    log = os.path.join(run, 'log.txt')
    if os.path.exists(log):
        for line in open(log, encoding='utf-8', errors='replace'):
            p = line.strip().split(' ', 1)
            if len(p) == 2 and NAME.match(p[0] + '.png'): games[p[0]] = p[1]
    pairs = [(k, v) for k, v in sorted(shots.items()) if 'AS_DESIGNED' in v and 'AUTOMATIC' in v]
    if not pairs: print('NOT TESTED  no As designed / Automatic pairs in', run); return 3
    fails = 0; rows = []
    for (lay, art, sc, n), v in pairs:
        r = changed(v['AS_DESIGNED'], v['AUTOMATIC'], 0.085)
        g = games.get(f'{lay}_AUTOMATIC_{art}_{sc}_{n}', '?')
        if art == 'wide':
            ok = r < 0.015; fails += 0 if ok else 1
            verdict = 'PASS' if ok else 'FAIL'
        else:
            verdict = 'CHANGED' if r >= 0.015 else 'same'
        rows.append((lay, art, sc, n, g, r, verdict, v))
        print(f'{verdict:8s} {lay:14s} {art:6s} {sc:4s} #{n} {g:22s} {r * 100:5.1f} % changed')
    real = [x for x in rows if x[1] == 'wide']
    if real: print(f'{"PASS" if not fails else "FAIL"}  real art unchanged by Automatic: {len(real) - fails} / {len(real)}')
    dumps = sorted(os.path.join(run, 'qa_clip', f) for f in os.listdir(os.path.join(run, 'qa_clip'))
                   if '_AUTOMATIC_' in f) if os.path.isdir(os.path.join(run, 'qa_clip')) else []
    if dumps:
        here = os.path.dirname(os.path.abspath(__file__))
        cc = subprocess.run([sys.executable, '-X', 'utf8', os.path.join(here, 'clashcheck.py'), *dumps], capture_output=True, text=True)
        print(f'{"PASS" if cc.returncode == 0 else "FAIL"}  Automatic dumps: no overlap / duplicate (clashcheck, {len(dumps)} dumps)')
        for line in cc.stdout.splitlines():
            if '[FAIL]' in line: print('  ' + line.strip())
        fails += 0 if cc.returncode == 0 else 1
    else:
        print('NOT TESTED  no Automatic QaClip dumps')
    for line in open(log, encoding='utf-8', errors='replace') if os.path.exists(log) else []:
        if 'STOP' in line or 'restore' in line or 'start TAG' in line: print('log: ' + line.strip())
    if gal: gallery(rows, gal, label)
    return 1 if fails else 0


def jpg(p, scale=0.5, q=78):
    im = Image.open(p).convert('RGB'); im = im.resize((int(im.width * scale), int(im.height * scale)), Image.LANCZOS)
    b = io.BytesIO(); im.save(b, 'JPEG', quality=q); return base64.b64encode(b.getvalue()).decode()


def gallery(rows, out, label, cap=24 * 1024 * 1024):
    os.makedirs(out, exist_ok=True)
    head = ('<!doctype html><meta charset="utf-8"><title>HW-34 %s</title><style>body{background:#111;color:#ddd;font:14px sans-serif}'
            'td{vertical-align:top;padding:4px}img{max-width:100%%}h2{margin:18px 0 4px}</style><h1>HW-34 Smart Artwork - %s</h1>'
            '<p>QA app (com.shelf.launcher.qa), LEVEL 1, hooks only (no key input). Left: Missing artwork = As designed (default). '
            'Right: Automatic. The %% is the share of pixels that changed below the status bar.</p><table>') % (label, label)
    part, body, size, files = 1, [], len(head), []
    def flush():
        nonlocal part, body, size
        if not body: return
        fn = os.path.join(out, 'HW34_%s_part%d.html' % (re.sub(r'\W+', '_', label), part))
        open(fn, 'w', encoding='utf-8').write(head + ''.join(body) + '</table>'); files.append(fn)
        part += 1; body = []; size = len(head)
    for lay, art, sc, n, g, r, verdict, v in rows:
        cell = ('<tr><td colspan=2><h2>%s - %s - art=%s - %s - %s (%.1f %% changed)</h2></td></tr><tr><td>As designed<br><img src="data:image/jpeg;base64,%s"></td>'
                '<td>Automatic<br><img src="data:image/jpeg;base64,%s"></td></tr>') % (lay, g, art, sc, verdict, r * 100, jpg(v['AS_DESIGNED']), jpg(v['AUTOMATIC']))
        if size + len(cell) > cap: flush()
        body.append(cell); size += len(cell)
    flush()
    for f in files: print('gallery %s (%.1f MB)' % (f, os.path.getsize(f) / 1048576))


if __name__ == '__main__':
    sys.exit(main())
