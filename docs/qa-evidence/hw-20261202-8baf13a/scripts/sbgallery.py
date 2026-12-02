#!/usr/bin/env python3
"""Status Bar 2.0 gallery (QA evidence): every layout's home at x1.0 / x1.3 / x1.3 crowded with a zoom of the status cluster
(its box read from the QaClip dump - windows[focus].statusBars[].shown), the statuscheck verdict per frame, and a D410 / D411
focus section. Output: one self-contained HTML (JPEG data URIs) + phone-size contact sheets (JPEG).
Usage: sbgallery.py OUT_DIR --dev "KONKR:RUN_DIR:RUN" [--dev ...] --order "L1 L2 ..." [--focus LIBRARY,NIGHT] [--title T]
"""
import argparse, base64, glob, html, io, json, os, re
from PIL import Image, ImageDraw, ImageFont

SC = [('x10', 'x1.0'), ('x13', 'x1.3'), ('x13c', 'x1.3 crowded')]


def font(n):
    for f in ('C:/Windows/Fonts/segoeui.ttf', 'C:/Windows/Fonts/arial.ttf'):
        if os.path.exists(f):
            return ImageFont.truetype(f, n)
    return ImageFont.load_default()


def uri(im, w, q=80):
    im = im.convert('RGB')
    if im.width > w:
        im = im.resize((w, round(im.height * w / im.width)), Image.LANCZOS)
    b = io.BytesIO(); im.save(b, 'JPEG', quality=q, optimize=True)
    return 'data:image/jpeg;base64,' + base64.b64encode(b.getvalue()).decode()


def bars(js):
    try:
        d = json.load(open(js, encoding='utf-8'))
    except Exception:
        return []
    out = []
    for w in d.get('windows', []):
        if w.get('focus'):
            for b in w.get('statusBars', []):
                s = b.get('shown') or [0, 0, 0, 0]
                if s[2] > 0 and s[3] > 0:
                    out.append(s)
    return out


def zoom(png, boxes, pad=18, maxw=560):
    im = Image.open(png).convert('RGB')
    if not boxes:
        return None
    x0 = min(b[0] for b in boxes) - pad; y0 = min(b[1] for b in boxes) - pad
    x1 = max(b[0] + b[2] for b in boxes) + pad; y1 = max(b[1] + b[3] for b in boxes) + pad * 3
    c = im.crop((max(0, x0), max(0, y0), min(im.width, x1), min(im.height, y1)))
    k = min(2.0, maxw / max(1, c.width))
    return c.resize((round(c.width * k), round(c.height * k)), Image.LANCZOS)


def verdicts(run_dir):
    v = {}
    for f in glob.glob(os.path.join(run_dir, '*_statuscheck.txt')):
        for line in open(f, encoding='utf-8', errors='replace'):
            m = re.match(r'\s*\[(FAIL|WARN|INFRA)\]\s+(\S+)\.json\s+(.*)', line)
            if m:
                v.setdefault(m.group(2), []).append(f'{m.group(1)}: {m.group(3)}')
    return v


def find(run_dir, run, lay, sc):
    for suite in ('all1', 'all2', 'core', 'core2', 'extra'):
        p = os.path.join(run_dir, f'{run}_{suite}_{lay}_on_{sc}.png')
        if os.path.exists(p):
            return p, f'{run}_{suite}_{lay}_on_{sc}'
    return None, None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('out'); ap.add_argument('--dev', action='append', required=True)
    ap.add_argument('--order', required=True); ap.add_argument('--focus', default='LIBRARY,NIGHT')
    ap.add_argument('--title', default='Status Bar 2.0 gallery'); ap.add_argument('--note', default='')
    a = ap.parse_args()
    os.makedirs(a.out, exist_ok=True)
    order = a.order.split(); focus = a.focus.split(',')
    devs = []
    for d in a.dev:
        name, rd, run = d.split(':')
        devs.append((name, rd, run, verdicts(rd)))
    H = [f'<!doctype html><meta charset=utf-8><meta name=viewport content="width=device-width,initial-scale=1"><title>{html.escape(a.title)}</title>',
         '<style>:root{--bg:#111;--fg:#eee;--mut:#9a9a9a;--ok:#3fb950;--bad:#f85149;--warn:#d29922}body{background:var(--bg);color:var(--fg);font:14px system-ui,sans-serif;margin:0 16px 40px}'
         'h1{font-size:20px}h2{font-size:17px;margin:28px 0 6px;border-top:1px solid #333;padding-top:14px}h3{font-size:14px;margin:12px 0 4px;color:var(--mut)}'
         '.row{display:flex;flex-wrap:wrap;gap:10px;align-items:flex-start}.cell{max-width:100%}.cell img{max-width:100%;border:1px solid #333;display:block}'
         '.cap{font-size:12px;color:var(--mut);margin:2px 0 6px}.ok{color:var(--ok)}.bad{color:var(--bad)}.warn{color:var(--warn)}nav a{color:#8ab4f8;margin-right:8px;font-size:12px;line-height:20px}'
         '.toc{columns:4 160px}</style>', f'<h1>{html.escape(a.title)}</h1><p class=cap>{html.escape(a.note)}</p>']
    sheets = []  # (layout, device, [images])
    def block(lay, full=True):
        out = []
        for name, rd, run, verd in devs:
            got = [(sc, lab, *find(rd, run, lay, sc)) for sc, lab in SC]
            if not any(g[2] for g in got):
                out.append(f'<h3>{name}: not captured in this run</h3>')
                continue
            out.append(f'<h3>{name}</h3><div class=row>')
            for sc, lab, p, stem in got:
                if not p:
                    out.append(f'<div class=cell><p class=cap>{lab}: not captured</p></div>'); continue
                bx = bars(p[:-4] + '.json')
                z = zoom(p, bx)
                vs = verd.get(stem, [])
                cls = 'bad' if any(s.startswith('FAIL') for s in vs) else 'ok'
                txt = ' / '.join(vs) if vs else 'statuscheck PASS'
                if full and sc != 'x13c':
                    out.append(f'<div class=cell><img loading=lazy src="{uri(Image.open(p), 480)}"><p class=cap>{lab} - whole screen</p></div>')
                if z is not None:
                    out.append(f'<div class=cell><img loading=lazy src="{uri(z, 560, 85)}"><p class="cap {cls}">{lab} - cluster zoom: {html.escape(txt)}</p></div>')
                else:
                    out.append(f'<div class=cell><p class="cap warn">{lab}: no status bar in the dump ({html.escape(txt)})</p></div>')
                sheets.append((lay, name, lab, p, z, cls))
            out.append('</div>')
        return out
    H.append('<h2 id=focus>Focus: D410 Library and D411 Night</h2>')
    for lay in focus:
        H.append(f'<h3 style="color:#eee">{lay}</h3>'); H += block(lay)
    H.append('<h2>All layouts</h2><nav class=toc>' + ''.join(f'<a href="#{l}">{l}</a>' for l in order) + '</nav>')
    sheets.clear()
    for lay in order:
        H.append(f'<h2 id="{lay}">{lay}</h2>'); H += block(lay)
    open(os.path.join(a.out, 'gallery.html'), 'w', encoding='utf-8').write('\n'.join(H))
    # phone contact sheets: per device, x1.0 whole + x1.3 whole + x1.3 cluster zoom, 6 layouts per sheet
    f1, f2 = font(22), font(16)
    for name, rd, run, verd in devs:
        lays = [l for l in order if find(rd, run, l, 'x10')[0]]
        for k in range(0, len(lays), 6):
            part = lays[k:k + 6]; W = 1500; rh = 330
            sheet = Image.new('RGB', (W, 50 + rh * len(part)), (17, 17, 17)); dr = ImageDraw.Draw(sheet)
            dr.text((12, 12), f'{name} - Status Bar 2.0 - layouts {k + 1}-{k + len(part)} of {len(lays)}', fill=(238, 238, 238), font=f1)
            for i, lay in enumerate(part):
                y = 50 + i * rh
                dr.text((12, y + 4), lay, fill=(238, 238, 238), font=f1)
                x = 12
                for sc in ('x10', 'x13'):
                    p, stem = find(rd, run, lay, sc)
                    if p:
                        im = Image.open(p).convert('RGB'); im.thumbnail((430, 280)); sheet.paste(im, (x, y + 36))
                        bad = any(s.startswith('FAIL') for s in verd.get(stem, []))
                        dr.text((x, y + 36 + im.height + 2), sc.replace('x1', 'x1.').replace('x1.3', 'x1.3') + (' statuscheck FAIL' if bad else ' PASS'),
                                fill=(248, 81, 73) if bad else (63, 185, 80), font=f2)
                        x += im.width + 12
                p, stem = find(rd, run, lay, 'x13')
                z = zoom(p, bars(p[:-4] + '.json'), maxw=W - x - 12) if p else None
                if z is not None:
                    z.thumbnail((W - x - 12, 280)); sheet.paste(z, (x, y + 36))
                    dr.text((x, y + 36 + z.height + 2), 'x1.3 cluster zoom', fill=(154, 154, 154), font=f2)
            fn = os.path.join(a.out, f'sheet_{name.replace(" ", "")}_{k // 6 + 1:02d}.jpg')
            sheet.save(fn, 'JPEG', quality=82, optimize=True)
            print(fn)
    print(os.path.join(a.out, 'gallery.html'))


if __name__ == '__main__':
    main()
