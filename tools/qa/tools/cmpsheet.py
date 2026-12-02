#!/usr/bin/env python3
"""809 (D410 / D411, owner 2 Dec: "send me direct comparison screenshots showing the specific Library and Night watermark concerns
before making further design changes"): one comparison sheet per concern - the frame with the boxes a grader flagged (red: the
layout's texts named; blue: Status Bar 2.0's cluster and profile picture, from the same QaClip dump) and a zoom of the spot.

usage: python3 tools/qa/tools/cmpsheet.py FRAME.png DUMP.json --names "Continue playing,Nintendo 3DS" --title "..." [--note "..."]
       [--crop x0,y0,x1,y1] --out SHEET.png
       python3 tools/qa/tools/cmpsheet.py --run qa-out/RUN     every Library / Night still of a run with its dump (*_LIBRARY_on_x10 /
       x13, *_NIGHT_on_x10 / x13): the D410 / D411 sheets as *_cmp.png beside them; exit 0 when at least one was made
The frame and the dump must be the same capture (a still and its dump); --crop defaults to the flagged boxes plus 40 px.
Exit 0 = sheet written; 2 = a named text is not in the dump (the frame / dump pair is wrong: nothing is drawn, never a guess).
"""
import argparse, json, sys

from PIL import Image, ImageDraw, ImageFont


def boxes(dump, names):
    red, blue = [], []
    for w in dump.get("windows") or []:
        for t in w.get("texts") or []:
            if t.get("text") in names and (t.get("shown") or [0, 0, 0, 0])[2] > 0:
                red.append((t["text"], t["shown"]))
        for b in w.get("statusBars") or []:
            blue.append(("status cluster", b.get("shown") or b.get("full")))
        for a in w.get("avatars") or []:
            blue.append(("profile picture", a.get("shown") or a.get("full")))
    return red, [b for b in blue if b[1]]


def font(sz):
    for p in ("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", "C:/Windows/Fonts/arial.ttf", "/System/Library/Fonts/Helvetica.ttc"):
        try:
            return ImageFont.truetype(p, sz)
        except Exception:
            pass
    return ImageFont.load_default()


def crop_of(red, blue, w, h, pad=40):
    bs = [b for _, b in red + blue]
    x0 = max(0, min(b[0] for b in bs) - pad); y0 = max(0, min(b[1] for b in bs) - pad)
    x1 = min(w, max(b[0] + b[2] for b in bs) + pad); y1 = min(h, max(b[1] + b[3] for b in bs) + pad)
    return x0, y0, x1, y1


RUN_NAMES = {"LIBRARY_on_x10": "Continue playing,Nintendo 3DS", "LIBRARY_on_x13": "Donkey Konga 2", "NIGHT_on_x10": "ALL", "NIGHT_on_x13": "ALL"}


def run_dir(d):
    import glob, os
    made = 0
    for key, names in RUN_NAMES.items():
        for f in sorted(glob.glob(os.path.join(d, f"*_{key}.json"))):
            png = f[:-5] + ".png"
            if not os.path.exists(png):
                continue
            code = main([png, f, "--names", names, "--title", f"{os.path.basename(f[:-5])} - HARDWARE (QA app) - statuscheck D410 / D411",
                         "--out", f[:-5] + "_cmp.png"])
            made += code == 0
    print(f"{made} sheet(s)")
    return 0 if made else 3


def main(argv=None):
    argv = sys.argv[1:] if argv is None else argv
    if len(argv) == 2 and argv[0] == "--run":
        return run_dir(argv[1])
    ap = argparse.ArgumentParser()
    ap.add_argument("frame"); ap.add_argument("dump")
    ap.add_argument("--names", required=True); ap.add_argument("--title", required=True)
    ap.add_argument("--note", action="append", default=[]); ap.add_argument("--crop"); ap.add_argument("--out", required=True)
    a = ap.parse_args(argv)
    names = [n.strip() for n in a.names.split(",") if n.strip()]
    red, blue = boxes(json.load(open(a.dump, encoding="utf-8")), names)
    missing = [n for n in names if n not in {t for t, _ in red}]
    if missing:
        print(f"NOT IN THE DUMP (shown): {missing} - the frame / dump pair is wrong; no sheet written")
        return 2
    im = Image.open(a.frame).convert("RGB"); dr = ImageDraw.Draw(im)
    for _, b in blue: dr.rectangle([b[0], b[1], b[0] + b[2], b[1] + b[3]], outline=(0, 200, 255), width=3)
    for _, b in red: dr.rectangle([b[0], b[1], b[0] + b[2], b[1] + b[3]], outline=(255, 40, 40), width=3)
    x0, y0, x1, y1 = [int(v) for v in a.crop.split(",")] if a.crop else crop_of(red, blue, im.width, im.height)
    z = im.crop((x0, y0, x1, y1)); k = min(3.0, im.height / max(1, y1 - y0), 900 / max(1, x1 - x0))
    z = z.resize((max(1, int((x1 - x0) * k)), max(1, int((y1 - y0) * k))), Image.LANCZOS)
    head = 46 + 20 * (len(a.note) + 1) + 30
    sheet = Image.new("RGB", (im.width + z.width + 30, max(im.height, z.height) + head + 10), (250, 250, 250))
    d = ImageDraw.Draw(sheet); F, S = font(18), font(15)
    d.text((10, 8), a.title, fill=(0, 0, 0), font=F)
    notes = a.note + ["red = the layout's text the grader flags; blue = Status Bar 2.0's cluster / profile picture (same QaClip dump)"]
    for i, l in enumerate(notes): d.text((10, 36 + 20 * i), l, fill=(40, 40, 40), font=S)
    sheet.paste(im, (10, head)); sheet.paste(z, (im.width + 20, head))
    d.rectangle([10 + x0, head + y0, 10 + x1, head + y1], outline=(255, 200, 0), width=2)
    d.text((im.width + 20, head - 22), f"zoom x{k:.1f} of the yellow box", fill=(90, 90, 90), font=S)
    sheet.save(a.out)
    print(f"sheet {a.out}: {len(red)} flagged text box(es), {len(blue)} status box(es)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
