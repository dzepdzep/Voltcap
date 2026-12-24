#!/usr/bin/env python3
"""821: the home tour of the real app (tools/qa/device/homes821.sh) - its layout list, its grade and its contact sheets.

  homes821.py layouts                       every HomeLayout name, from the source (one line)
  homes821.py grade OUT LAYOUT...           verdict.txt + sheet_<shot>_<n>.jpg in OUT from OUT/raw/h821p*/

The verdict covers the tour's mechanics only: every layout walked and shot, the app showing the layout asked for, no crash,
settings put back. How the homes LOOK is judged from the sheets by a person; a PASS never says a layout looks right.
"""
import glob, json, os, re, sys

SHOTS = ("1first", "2mid", "3down", "4one", "5win")
SRC = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..", "app", "src", "main", "java", "com", "shelf", "launcher", "data", "AppearanceStore.kt")


def layouts(src=SRC):
    text = open(src, encoding="utf-8").read()
    body = text[text.index("enum class HomeLayout"):]
    body = body[body.index("{") + 1:body.index("\n}")]
    return re.findall(r"^    ([A-Z][A-Z0-9_]*)\(\"", body, re.M)


def grade(out, lays):
    """(verdict, [reasons]) of the pulled runs."""
    fails, gaps, runs = [], [], sorted(glob.glob(os.path.join(out, "raw", "h821p*")))
    if not runs:
        return "NOT TESTED", ["no run folder pulled"]
    logs = {r: (open(os.path.join(r, "log.txt"), encoding="utf-8", errors="replace").read() if os.path.isfile(os.path.join(r, "log.txt")) else "") for r in runs}
    for r, log in logs.items():
        name = os.path.basename(r)
        m = re.search(r"STOP (.*)", log)
        if m: gaps.append(f"{name}: stopped: {m.group(1).strip()}")
        m = re.search(r"run done fatal=(\d+)", log)
        if not m: gaps.append(f"{name}: did not finish")
        elif int(m.group(1)): fails.append(f"{name}: {m.group(1)} FATAL EXCEPTION")
        if not re.search(r"restore verify: OK", log): gaps.append(f"{name}: settings restore not confirmed")
    for lay in lays:
        n = lay.replace("@", "_")
        run = next((r for r, log in logs.items() if re.search(r"\b%s done\b" % re.escape(lay), log)), None)
        if run is None:
            gaps.append(f"{lay}: not walked"); continue
        for s in SHOTS:
            if not os.path.isfile(os.path.join(run, f"{n}_{s}.png")): gaps.append(f"{lay}: no {s} picture")
        d = glob.glob(os.path.join(run, f"*_{n}_1first.json"))
        try: shown = json.load(open(d[0], encoding="utf-8")).get("homeLayout") if d else None
        except ValueError: shown = None
        if shown and shown != lay.split("@")[0]: gaps.append(f"{lay}: the app showed {shown}")
    return ("FAIL" if fails else "NOT TESTED" if gaps else "PASS"), fails + gaps


def sheets(out, lays, cols=3, rows=3, w=640):
    from PIL import Image, ImageDraw
    made = 0
    for s in SHOTS:
        pics = [(lay, p) for lay in lays for p in glob.glob(os.path.join(out, "raw", "h821p*", f"{lay.replace('@', '_')}_{s}.png"))]
        for i in range(0, len(pics), cols * rows):
            part = pics[i:i + cols * rows]
            h = max(int(w * im.height / im.width) for im in (Image.open(p) for _, p in part))
            sheet = Image.new("RGB", (cols * w, rows * (h + 22)))
            dr = ImageDraw.Draw(sheet)
            for k, (lay, p) in enumerate(part):
                im = Image.open(p).convert("RGB"); im = im.resize((w, int(w * im.height / im.width)))
                x, y = k % cols * w, k // cols * (h + 22)
                dr.text((x + 6, y + 5), f"EMULATOR {lay} {s}", fill="white"); sheet.paste(im, (x, y + 22))
            sheet.save(os.path.join(out, f"sheet_{s}_{i // (cols * rows) + 1}.jpg"), quality=84); made += 1
    return made


def main():
    if len(sys.argv) > 1 and sys.argv[1] == "layouts":
        print(" ".join(layouts())); return 0
    if len(sys.argv) > 3 and sys.argv[1] == "grade":
        out, lays = sys.argv[2], sys.argv[3:]
        v, why = grade(out, lays)
        try: n = sheets(out, lays)
        except Exception as e:  # noqa: BLE001 - the pictures are still in raw/
            n = f"none ({e})"
        with open(os.path.join(out, "verdict.txt"), "w", encoding="utf-8") as fh:
            fh.write(f"VERDICT: {v}\nhome tour 821: {len(lays)} layouts, {n} sheets\n" + "".join(f"- {x}\n" for x in why))
            fh.write("The tour's mechanics only - how the homes look is judged from the sheets. EMULATOR evidence, not a handheld.\n")
        print(open(os.path.join(out, "verdict.txt"), encoding="utf-8").read()); return 0
    print(__doc__); return 2


if __name__ == "__main__":
    sys.exit(main())
