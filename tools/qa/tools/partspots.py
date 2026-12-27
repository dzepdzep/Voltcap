"""860: where a layout is free. Reads the shots of PresetHome848RoboTest (VOLTCAP_PRESETSHOT=free: black background, no Edit Home parts, a list of
everything with words or a press on it) and finds the biggest empty rectangles per layout and per preset, in dp.
  python3 partspots.py <dir> <size: flip2|nova> <layouts.json: {preset: layout}> [out.json]
A picture without words (a cover) counts by its pixels. Only a proposal: the places in ui/PartSpots.kt were looked at one by one."""
import json, sys, os, glob
import numpy as np
from PIL import Image

CELL = 4  # dp
PAD = 5   # dp kept free round everything
MINW, MINH = 150, 34

def occupied(base, w_dp):
    im = np.asarray(Image.open(base + ".png").convert("RGB")).astype(int)
    d = im.shape[1] / w_dp
    h_dp = im.shape[0] / d
    gw, gh = int(w_dp // CELL), int(h_dp // CELL)
    lum = im.max(axis=2)
    occ = np.zeros((gh, gw), bool)
    for y in range(gh):
        for x in range(gw):
            c = lum[int(y * CELL * d):int((y + 1) * CELL * d), int(x * CELL * d):int((x + 1) * CELL * d)]
            occ[y, x] = c.max() > 46
    for line in open(base + ".txt"):
        if "Who's playing?" in line or "saves your battery" in line: break  # (windows over the home come after it)
        l, t, r, b, what = line.rstrip("\n").split(" ", 4)
        l, t, r, b = map(float, (l, t, r, b))
        if (r - l) * (b - t) > (0.06 if what == "press" else 0.3) * w_dp * h_dp: continue  # (a whole page that takes a press)
        occ[max(0, int((t - PAD) // CELL)):int((b + PAD) // CELL) + 1, max(0, int((l - PAD) // CELL)):int((r + PAD) // CELL) + 1] = True
    return occ, h_dp

def rects(occ, top=14):
    gh, gw = occ.shape; out = []; hist = np.zeros(gw, int)
    for y in range(gh):
        hist = np.where(occ[y], 0, hist + 1); st = []
        for x in range(gw + 1):
            h = hist[x] if x < gw else 0; s = x
            while st and st[-1][1] >= h:
                s, hh = st.pop()
                if (x - s) * CELL >= MINW and hh * CELL >= MINH: out.append((s * CELL, (y + 1 - hh) * CELL, x * CELL, (y + 1) * CELL))
            st.append((s, h))
    out = sorted(set(out), key=lambda r: -(r[2] - r[0]) * (r[3] - r[1])); keep = []
    for r in out:
        def share(a, b):
            i = max(0, min(a[2], b[2]) - max(a[0], b[0])) * max(0, min(a[3], b[3]) - max(a[1], b[1]))
            return i / ((a[2] - a[0]) * (a[3] - a[1]))
        if all(share(r, k) < 0.6 for k in keep): keep.append(tuple(int(v) for v in r))
        if len(keep) >= top: break
    return keep

if __name__ == "__main__":
    folder, size, table = sys.argv[1], sys.argv[2], json.load(open(sys.argv[3]))
    w = 698 if size == "flip2" else 640
    per = {}; res = {}
    for f in sorted(glob.glob(f"{folder}/{size}_*_free.png")):
        pid = os.path.basename(f)[len(size) + 1:-len("_free.png")]
        occ, h = occupied(f[:-4], w); per.setdefault(table.get(pid, "?"), []).append((pid, occ))
        res[pid] = rects(occ)
    for lay, l in per.items(): res["=" + lay] = rects(np.logical_or.reduce([o for _, o in l]))
    json.dump(res, open(sys.argv[4], "w")) if len(sys.argv) > 4 else None
    for lay, l in sorted(per.items()):
        print(lay, [tuple(map(int, r)) for r in res["=" + lay]][:6])
        for pid, _ in l: print("   ", pid, [tuple(map(int, r)) for r in res[pid]][:6])
