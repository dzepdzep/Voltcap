#!/usr/bin/env python3
"""812 Smart Artwork comparison gallery (CLOUD RENDER, Robolectric).

Reads the before / after PNG pairs SmartArt812RoboTest writes (VOLTCAP_SHEET812=1 -> app/build/sheet812/NAME_before.png,
NAME_after.png) and writes:
  - OUT/SMART_ART_812_GALLERY.html - every pair side by side (As designed | Automatic), grouped by surface, each frame at its full
    rendered size as an embedded JPEG (one self-contained file);
  - OUT/sheet_<group>.jpg - contact sheets per group (before left, after right) for a quick look.

usage: smartart_gallery812.py SHEET_DIR OUT_DIR
"""
import base64
import io
import os
import sys

from PIL import Image, ImageDraw

KINDS = [("android_game", "Android game (icon only)"), ("emulator", "Emulator app (icon only)"), ("utility", "Utility app (light icon)"),
         ("cover_only", "Cover-only game"), ("no_art", "Game with no artwork"), ("real_art", "Game with real art (must not change)")]
HERO = [("cinema", "Cinema - hero ground + tiles"), ("arctic", "Arctic hub - fanart ground + tiles"), ("dash", "Dashboard - Now playing card"),
        ("hub", "Console hub - big tile + row"), ("panels", "Panel dashboard (2008) - faces"), ("resume", "Resume & discover"),
        ("magazine", "Magazine - cover page"), ("twin_showcase", "Twin showcase - top screen")]
OTHER = [("details", "Details overlay - banner"), ("saver", "Screen saver - slideshow"), ("tiles", "Tile home - square tiles"),
         ("dock", "Voltcap row - wide card")]


def jpeg_b64(path, q=88):
    im = Image.open(path).convert("RGB")
    buf = io.BytesIO()
    im.save(buf, "JPEG", quality=q)
    return base64.b64encode(buf.getvalue()).decode("ascii"), im.size


def pair_html(sheet, name, label):
    b, a = os.path.join(sheet, name + "_before.png"), os.path.join(sheet, name + "_after.png")
    if not (os.path.exists(b) and os.path.exists(a)):
        return "<p class=miss>%s: NOT RENDERED</p>" % label
    bb, (w, h) = jpeg_b64(b)
    ab, _ = jpeg_b64(a)
    same = Image.open(b).convert("RGB").tobytes() == Image.open(a).convert("RGB").tobytes()
    tag = " <span class=same>identical</span>" if same else ""
    return ("<div class=pair><h4>%s%s</h4><div class=row><figure><img width=%d height=%d src='data:image/jpeg;base64,%s'><figcaption>As designed (default)"
            "</figcaption></figure><figure><img width=%d height=%d src='data:image/jpeg;base64,%s'><figcaption>Automatic</figcaption></figure></div></div>"
            % (label, tag, w, h, bb, w, h, ab))


def sheet_jpg(sheet, names, out, title):
    pairs = [(os.path.join(sheet, n + "_before.png"), os.path.join(sheet, n + "_after.png"), lab) for n, lab in names]
    pairs = [p for p in pairs if os.path.exists(p[0]) and os.path.exists(p[1])]
    if not pairs:
        return
    w, h = Image.open(pairs[0][0]).size
    s = 0.5
    tw, th = int(w * s), int(h * s)
    cap = 18
    img = Image.new("RGB", (tw * 2 + 30, 30 + len(pairs) * (th + cap + 8)), (18, 20, 24))
    d = ImageDraw.Draw(img)
    d.text((10, 8), title + "  -  left: As designed (default) | right: Automatic  -  CLOUD RENDER", fill=(230, 230, 230))
    y = 30
    for b, a, lab in pairs:
        d.text((10, y), lab, fill=(200, 200, 200))
        img.paste(Image.open(b).convert("RGB").resize((tw, th)), (10, y + cap))
        img.paste(Image.open(a).convert("RGB").resize((tw, th)), (20 + tw, y + cap))
        y += th + cap + 8
    img.save(out, "JPEG", quality=84)


def main():
    sheet, out = sys.argv[1], sys.argv[2]
    os.makedirs(out, exist_ok=True)
    rows = sorted(f[4:-11] for f in os.listdir(sheet) if f.startswith("row_") and f.endswith("_before.png"))
    parts = ["<!doctype html><meta charset=utf-8><title>Smart Artwork 812 - comparison gallery</title><style>"
             "body{background:#111317;color:#e6e6e6;font:14px system-ui,sans-serif;margin:16px}h2{margin-top:36px;border-bottom:1px solid #333}"
             ".row{display:flex;gap:10px;flex-wrap:wrap}figure{margin:0}figcaption{color:#9aa;font-size:12px}img{display:block;border:1px solid #333}"
             ".same{color:#7c7;font-size:12px;margin-left:8px}.miss{color:#e77}h4{margin:14px 0 4px}nav a{color:#8cf;margin-right:10px}</style>",
             "<h1>Smart Artwork 812 - comparison gallery</h1>",
             "<p><b>CLOUD RENDER</b> (Robolectric, 640 x 427 dp, mdpi) - not a device capture. Left: <b>As designed</b> (the default, unchanged). "
             "Right: <b>Missing artwork &rsaquo; Automatic</b>. Library: an Android game, an emulator and a utility (icons only), a cover-only game, a game "
             "with nothing, and a game with real cover + wide + hero art. All pictures and icons are synthetic test art. 'identical' = pixel-identical.</p>"]
    parts.append("<nav>" + " ".join("<a href='#%s'>%s</a>" % (k, lab.split(" - ")[0]) for k, lab in HERO + OTHER) + " <a href='#rows'>Every other layout</a>"
                 " <a href='#shapes'>App art shapes</a> <a href='#real'>Real-art check</a></nav>")
    for key, lab in HERO + OTHER:
        parts.append("<h2 id='%s'>%s</h2>" % (key, lab))
        for k, kl in KINDS:
            parts.append(pair_html(sheet, "%s_%s" % (key, k), kl))
        sheet_jpg(sheet, [("%s_%s" % (key, k), kl) for k, kl in KINDS], os.path.join(out, "sheet_%s.jpg" % key), lab)
    parts.append("<h2 id='shapes'>App art in every shape (wide card with name, square, portrait, banner)</h2>")
    parts.append(pair_html(sheet, "shapes_apps", "Tide Runner / Pocket Emu / File Shelf"))
    sheet_jpg(sheet, [("shapes_apps", "App art shapes")], os.path.join(out, "sheet_shapes.jpg"), "App art shapes")
    parts.append("<h2 id='rows'>Every other layout (focus on the cover-only game; the row shows all six entries)</h2>")
    for r in rows:
        parts.append(pair_html(sheet, "row_" + r, r.upper()))
    sheet_jpg(sheet, [("row_" + r, r.upper()) for r in rows], os.path.join(out, "sheet_rows.jpg"), "Every other layout")
    parts.append("<h2 id='real'>Real-art check (a library where every game has its own art: must be identical)</h2>")
    reals = sorted(f[:-11] for f in os.listdir(sheet) if f.startswith("realcheck_") and f.endswith("_before.png"))
    for r in reals:
        parts.append(pair_html(sheet, r, r[10:].upper()))
    sheet_jpg(sheet, [(r, r[10:].upper()) for r in reals], os.path.join(out, "sheet_realcheck.jpg"), "Real-art check")
    with open(os.path.join(out, "SMART_ART_812_GALLERY.html"), "w", encoding="utf-8") as f:
        f.write("\n".join(parts))
    print("gallery:", os.path.join(out, "SMART_ART_812_GALLERY.html"))


if __name__ == "__main__":
    main()
