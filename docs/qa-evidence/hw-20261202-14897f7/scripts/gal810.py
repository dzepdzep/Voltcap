"""gal810.py OUT.html TITLE "LAYOUT LAYOUT ..." [--notes notes.json] [--before-scale 1.0] [--extra extra.json]
Self-contained comparison gallery: per layout, per device (KONKR, RP Classic), per scale (x1.0 / x1.3 / x1.3 crowded) the 808 frame
(before) beside the 810 frame (after), both embedded as JPEG at full pixel size (before optionally scaled), with this run's grader lines
(statuscheck / clashcheck / homecut) for the 810 frame and Claude's own inspection note. Label: QA (isolated QA app), 808 = qa-808-8baf13a,
810 = qa-810-14897f7."""
import base64, glob, html, io, json, os, re, sys
from PIL import Image
out, title, lays = sys.argv[1], sys.argv[2], sys.argv[3].split()
args = sys.argv[4:]
notes = json.load(open(args[args.index('--notes') + 1], encoding='utf-8')) if '--notes' in args else {}
bscale = float(args[args.index('--before-scale') + 1]) if '--before-scale' in args else 1.0
extra = json.load(open(args[args.index('--extra') + 1], encoding='utf-8')) if '--extra' in args else []
DEV = [('KONKR', 's1konkr12', 's1konkr11'), ('RP Classic', 's2rpc12', 's2rpc11')]
if '--dev' in args:
    DEV = [d for d in DEV if d[0] == args[args.index('--dev') + 1]]
QUAL = int(args[args.index('--q') + 1]) if '--q' in args else 84
SC = [('x10', 'x1.0'), ('x13', 'x1.3'), ('x13c', 'x1.3 crowded')]
SUITES = ('core', 'core2', 'extra', 'all1', 'all2')
grader_lines = {}
for _, run, _ in DEV:
    for t in glob.glob(f'qa-out/{run}/*_statuscheck.txt') + glob.glob(f'qa-out/{run}/*_clashcheck.txt') + glob.glob(f'qa-out/{run}/*_homecut.txt'):
        g = os.path.basename(t).split('_')[-1].replace('.txt', '')
        for ln in open(t, encoding='utf-8', errors='replace'):
            m = re.search(r'(s\w+?_(?:core2?|extra|all[12])_[A-Z_]+?_on_x13c?|s\w+?_(?:core2?|extra|all[12])_[A-Z_]+?_on_x10)\.json', ln)
            if m and ('FAIL' in ln or 'WARN' in ln):
                grader_lines.setdefault(m.group(1), []).append(f'{g}: ' + ln.strip()[:400])


def find(run, lay, sc):
    for s in SUITES:
        p = f'qa-out/{run}/{run}_{s}_{lay}_on_{sc}.png'
        if os.path.exists(p):
            return p
    return None


def emb(p, scale=1.0, q=None):
    q = q or QUAL
    im = Image.open(p).convert('RGB')
    if scale != 1.0:
        im = im.resize((round(im.width * scale), round(im.height * scale)))
    b = io.BytesIO(); im.save(b, 'JPEG', quality=q)
    return f'data:image/jpeg;base64,{base64.b64encode(b.getvalue()).decode()}', im.size


def stem(p):
    return os.path.basename(p)[:-4]


parts, toc, n_img = [], [], 0
for lay in lays:
    toc.append(f'<a href="#{lay}">{lay}</a>')
    sec = [f'<section id="{lay}"><h2>{lay}</h2>']
    if notes.get(lay, {}).get('_'):
        sec.append(f'<p class="note">{html.escape(notes[lay]["_"])}</p>')
    for dn, run, brun in DEV:
        sec.append(f'<h3>{dn}</h3><div class="row">')
        for sc, scn in SC:
            a = find(run, lay, sc); b = find(brun, lay, sc)
            if not a and not b:
                continue
            cell = [f'<div class="cell"><div class="sc">{scn}</div><div class="pair">']
            for lab, p, s in (('808 (before)', b, bscale), ('810 (after)', a, 1.0)):
                if p:
                    src, sz = emb(p, s); n_img += 1
                    cell.append(f'<figure><figcaption>{lab} - {sz[0]}x{sz[1]}</figcaption><a href="{src}" target="_blank">'
                                f'<img loading="lazy" src="{src}" alt="{lay} {dn} {scn} {lab}"></a></figure>')
                else:
                    cell.append(f'<figure class="none"><figcaption>{lab}</figcaption><div class="miss">not captured in this run</div></figure>')
            cell.append('</div>')
            if a:
                gl = grader_lines.get(stem(a), [])
                cell.append('<div class="g ok">graders: no FAIL on this frame</div>' if not gl else
                            ''.join(f'<div class="g bad">{html.escape(x)}</div>' for x in gl))
            nt = notes.get(lay, {}).get(f'{dn}|{sc}')
            if nt:
                cls = 'bad' if nt.startswith(('FAIL', 'ISSUE')) else 'mine'
                cell.append(f'<div class="g {cls}">Claude: {html.escape(nt)}</div>')
            cell.append('</div>')
            sec.append(''.join(cell))
        sec.append('</div>')
    sec.append('</section>')
    parts.append(''.join(sec))
for ex in extra:  # extra sections: {"id","title","note","images":[[caption, path], ...]}
    toc.append(f'<a href="#{ex["id"]}">{html.escape(ex["title"])}</a>')
    sec = [f'<section id="{ex["id"]}"><h2>{html.escape(ex["title"])}</h2><p class="note">{html.escape(ex.get("note", ""))}</p><div class="row">']
    for cap, p in ex['images']:
        if os.path.exists(p):
            src, sz = emb(p); n_img += 1
            sec.append(f'<div class="cell"><figure><figcaption>{html.escape(cap)} - {sz[0]}x{sz[1]}</figcaption><a href="{src}" target="_blank">'
                       f'<img loading="lazy" src="{src}" alt="{html.escape(cap)}"></a></figure></div>')
    sec.append('</div></section>')
    parts.append(''.join(sec))
css = """:root{--bg:#f4f4f2;--fg:#1b1b1b;--card:#fff;--mut:#666;--bad:#b3261e;--ok:#1e7a34;--mine:#3a4ea8;--line:#ddd}
@media (prefers-color-scheme:dark){:root{--bg:#121212;--fg:#eee;--card:#1d1d1d;--mut:#aaa;--bad:#ff8a80;--ok:#7fd99a;--mine:#9fb0ff;--line:#333}}
body{margin:0;padding:16px;background:var(--bg);color:var(--fg);font:14px/1.4 system-ui,Segoe UI,sans-serif}
h1{font-size:20px;margin:0 0 6px}h2{font-size:18px;margin:28px 0 6px;border-bottom:1px solid var(--line)}h3{font-size:15px;margin:12px 0 6px}
nav{display:flex;flex-wrap:wrap;gap:6px;margin:10px 0}nav a{color:var(--fg);background:var(--card);border:1px solid var(--line);border-radius:6px;padding:2px 8px;text-decoration:none}
.row{display:flex;flex-direction:column;gap:12px}.cell{background:var(--card);border:1px solid var(--line);border-radius:8px;padding:8px}
.sc{font-weight:600;margin-bottom:4px}.pair{display:flex;gap:8px;flex-wrap:wrap}figure{margin:0;flex:1 1 380px;min-width:0}
figcaption{color:var(--mut);font-size:12px}img{max-width:100%;height:auto;display:block;border-radius:4px}
.miss{padding:30px;color:var(--mut);border:1px dashed var(--line);border-radius:4px;text-align:center}
.g{font-size:12px;margin-top:4px;word-break:break-word}.bad{color:var(--bad)}.ok{color:var(--ok)}.mine{color:var(--mine)}.note{color:var(--mut)}"""
head = (f'<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">'
        f'<title>{html.escape(title)}</title><style>{css}</style></head><body><h1>{html.escape(title)}</h1>'
        '<p class="note">Label: QA (isolated QA app com.shelf.launcher.qa, LEVEL 1). Before = 808 (qa-808-8baf13a), after = 810 (qa-810-14897f7, '
        'APK SHA-256 23125c6d...). Every frame is a real screenshot from the device at its full pixel size (JPEG); click one to open it alone. '
        'Grader lines are this run\'s statuscheck / clashcheck / homecut FAIL lines for that frame; "Claude" lines are Claude\'s own look.</p>'
        f'<nav>{"".join(toc)}</nav>')
open(out, 'w', encoding='utf-8').write(head + ''.join(parts) + '</body></html>')
print(out, n_img, 'images', round(os.path.getsize(out) / 1e6, 1), 'MB')
