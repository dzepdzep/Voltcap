"""
DualSense (2020), white. Outline and every control measured on two straight photographs (front and rear, Wikimedia Commons, 7 Feb 2026 set);
160 x 106 x 66 mm (maker). 1 mm = 5.6 px of the 960 px wide front photo. Thicknesses read off the iFixit and three-quarter photos: approximate.
"""
import json, os
from kit import *

mat('ds_white', '#e8eaed', 0.46, 0.035)
mat('ds_black', '#17181b', 0.40, 0.03)
mat('ds_key', '#e9edf0', 0.10, 0.0, 1.0)
mat('ds_sign', '#8e949c', 0.35)
mat('ds_rubber', '#1d1e21', 0.72, 0.05)
mat('ds_rubber_knurl', '#24252a', 0.62, 0.45)
mat('ds_gloss', '#0c0d0f', 0.12, 0.0, 0.6)
mat('ds_grey', '#8f949a', 0.4)
mat('ds_light', '#3f6dff', 0.5, glow=2.2)
mat('ds_gold', '#b08d3a', 0.3, metal=0.9)

OUT = json.load(open(os.path.join(os.path.dirname(__file__), '..', 'outlines.json')))['dualsense']
OUT = [(x, y - 8.9) for x, y in OUT]          # the controls below are measured from the picture's middle


def pad(at=None):
    o = Flat(OUT, 0.25, soft=0.5)
    # Seen from the front: how high its face is, and how deep its back (mm; 0 = the touch pad's middle).
    face = sheet([(0, 40, -1), (0, 20, 0), (0, -10, -3), (0, -24, -7), (28, 40, -1.5), (28, 6, -1.5), (30, -18, -6), (50, 40, -4), (50, 23, -2.5), (56, 0, -4),
                  (62, -25, -9), (67, -45, -16), (68, -62, -25), (74, 20, -7), (80, -10, -12), (48, -20, -9), (55, -45, -19)]
                 + [(-28, 40, -1.5), (-28, 6, -1.5), (-30, -18, -6), (-50, 40, -4), (-50, 23, -2.5), (-56, 0, -4), (-62, -25, -9), (-67, -45, -16), (-68, -62, -25),
                    (-74, 20, -7), (-80, -10, -12), (-48, -20, -9), (-55, -45, -19)])
    back = sheet([(0, 46, -19), (0, 20, -28), (0, -20, -27), (30, 44, -24), (30, 10, -31), (30, -18, -30), (52, 30, -33), (56, 0, -38), (62, -28, -43), (67, -60, -46), (80, 0, -32)]
                 + [(-30, 44, -24), (-30, 10, -31), (-30, -18, -30), (-52, 30, -33), (-56, 0, -38), (-62, -28, -43), (-67, -60, -46), (-80, 0, -32)])
    reach = sheet([(0, 40, 9), (0, -20, 9), (50, 30, 15), (62, -20, 17), (67, -55, 15), (-50, 30, 15), (-62, -20, 17), (-67, -55, 15)])
    body = Blown(o, face, back, lambda x, y: np.clip(reach(x, y), 6, 18), 2.15)

    # The black middle: from under the touch pad round both sticks and down the inside of the grips.
    side = [(0, 17.5), (-24, 17.5), (-27.8, 19.5), (-31, 15.5), (-36, 7.5), (-43.5, -3.5), (-49, -14), (-53.5, -25), (-57.5, -37), (-61, -49), (-64, -62), (-64, -75), (-30, -75)]
    edge = curve(side[2:11], 60, closed=False)
    left = [(0, 17.5), (-24, 17.5)] + [tuple(p) for p in edge] + [(-62, -78), (0, -78)]
    region = Flat(left + [(-x, y) for x, y in left[::-1]], 0.25, 8, 0.3)

    def dark(x, y, z):
        """Inside the black part: on the front, and round the grips' inner sides as far as the back shell."""
        m = body.middle(x, y) - 2.0 - 7.0 * np.clip(1 - np.abs(x) / 40, 0, 1)
        return np.maximum(region(x, y), (m - 5.0 - z) * 0.9)
    touch = Flat([tuple(p) for p in rounded_poly([(33.6, 56), (24.8, 18.6), (-24.8, 18.6), (-33.6, 56)], 4.2)], 0.2, 8, 0.25)
    wells = (-25.0, 25.0); ys = 5.5

    def seats(a, x, y, z, more=0.0):
        """Holes for the sticks."""
        for cx in wells: a = cut(a, np.maximum(length(x - cx, y - ys) - 11.3 - more, face(x, y) - 16 - z), 1.6)
        return a

    def hump(x, y, z):
        """The raised collars round the sticks."""
        h = np.full_like(x, 0)
        for cx in wells:
            r = length(x - cx, y - ys); h = h + 2.8 * np.exp(-np.square(np.maximum(r - 11.5, 0) / 4.2))
        return h

    def whole(x, y, z): return body(x, y, z - hump(x, y, z) * np.clip((z - body.middle(x, y)) / 8, 0, 1))

    def white(x, y, z):
        a = whole(x, y, z); a = cut(a, dark(x, y, z) - 0.22, 0.5)
        a = cut(a, np.maximum(touch(x, y) - 1.0, face(x, y) - 9 - z), 0.5)
        for cx, cy in DPAD + FACE: a = cut(a, hollow(SEAT[cx, cy], x, y, z) if (cx, cy) in FACE else np.maximum(KEY(x, y, cx, cy) - 0.45, face(x, y) - 5 - z), 0.35)
        for s in (-1, 1): a = cut(a, np.maximum(pill(x, y, s * 37.0, 38.2, 4.9, 7.6, s * 8), face(x, y) - 4 - z), 0.3)
        # The shoulder buttons' openings at the back of the top edge.
        for s in (-1, 1): a = cut(a, box(x, y, z, (s * 47.5, 53.5, -22.5), (25.5, 24, 30), 5.0), 1.0)
        return a
    DPAD = [(-48.6, 23.3 + 8.3), (-48.6, 23.3 - 8.3), (-48.6 - 8.3, 23.3), (-48.6 + 8.3, 23.3)]
    FACE = [(49.4, 23 + 11.2), (49.4, 23 - 11.2), (49.4 - 11.4, 23), (49.4 + 11.4, 23)]
    SEAT = {(cx, cy): seat(whole, cx, cy, lean=0.6) for cx, cy in FACE}

    def hollow(st, x, y, z): u, v, w = st(x, y, z); return np.maximum(length(u, v) - 5.9, np.abs(w) - 5)
    keyform = Flat([tuple(p) for p in rounded_poly([(4.55, 4.9), (4.55, -1.6), (0, -5.6), (-4.55, -1.6), (-4.55, 4.9)], 1.5)], 0.1, 5, 0.1)

    def KEY(x, y, cx, cy):
        dx = cx + 48.6; dy = cy - 23.3
        if abs(dy) > 1: return keyform(x - cx, (y - cy) * (1 if dy > 0 else -1))
        return keyform((y - cy), (x - cx) * (1 if dx > 0 else -1))

    lo, hi = (-84, -69, -52), (84, 52, 8)
    Part('white', white, lo, hi, 'ds_white', 0.48, 5200, at)

    def black(x, y, z):
        a = np.maximum(whole(x, y, z) + 0.25, dark(x, y, z) + 0.1); a = seats(a, x, y, z)
        a = cut(a, np.maximum(touch(x, y) - 1.0, face(x, y) - 9 - z), 0.4)
        # The speaker's holes, the mute key's seat, the headset socket and contacts in the lower edge.
        for i in range(5): a = cut(a, np.maximum(length(x - (i - 2) * 2.35, y - 13.0) - 0.62, face(x, y) - 2.5 - z), 0.1)
        for i in range(4): a = cut(a, np.maximum(length(x - (i - 1.5) * 2.35, y - 10.9) - 0.62, face(x, y) - 2.5 - z), 0.1)
        a = cut(a, np.maximum(pill(x, y, 0, -7.4, 8.3, 2.7), face(x, y) - 2 - z), 0.2)
        a = cut(a, np.maximum(emblem(x, y) - 0.35, face(x, y) - 1.6 - z), 0.15)
        return cut(a, rod(x, y, z, (0, -24, -14), 2.3, 14, 1, 0.3), 0.3)
    emblem = Flat([tuple(p) for p in rounded_poly([(-4.6, -3.2), (4.6, -3.2), (4.6, 3.2), (-4.6, 3.2)], 2.6)], 0.1, 4, 0.1)
    Part('black', black, (-74, -70, -48), (74, 24, 8), 'ds_black', 0.42, 3200, at)
    Part('home', lambda x, y, z: rim(emblem(x, y), np.abs(z - face(x, y) + 1.0) - 1.1, 0.5), (-6, -5, -6), (6, 5, 2), 'ds_gloss', 0.35, 110, at)
    Part('mute', lambda x, y, z: rim(pill(x, y, 0, -7.4, 7.5, 1.9), np.abs(z - face(x, y) + 0.6) - 1.0, 0.4), (-6, -10, -7), (6, -4, 1), 'ds_grey', 0.3, 70, at)

    # The touch pad, and the light in the gap round it.
    Part('touch', lambda x, y, z: rim(np.maximum(touch(x, y), o(x, y) + 1.2), np.abs(z - face(x, y) + 2.4 - 0.25) - 2.6, 0.8), (-36, 14, -12), (36, 52, 4), 'ds_white', 0.5, 700, at)

    def strip(x, y, z):
        d = touch(x, y); return np.maximum(np.maximum(np.maximum(0.2 - d, d - 0.95), np.abs(z - face(x, y) + 1.5) - 0.6), np.maximum(y - 46, np.maximum(18 - y, o(x, y) + 1.5)))
    Part('light', strip, (-36, 14, -8), (36, 50, 2), 'ds_light', 0.3, 260, at)

    # D-pad arms and the clear face buttons with their signs.
    for cx, cy in DPAD:
        Part('arm', lambda x, y, z, cx=cx, cy=cy: rim(KEY(x, y, cx, cy), np.abs(z - face(np.float32(cx) * 0 + x, y) + 0.9) - 2.3, 1.0), (cx - 7, cy - 7, -10), (cx + 7, cy + 7, 3), 'ds_key', 0.35, 190, at)
        ux = np.sign(round(cx + 48.6, 1)); uy = np.sign(round(cy - 23.3, 1))
        tri = Flat([(ux * 1.1 - uy * 1.0 + cx + ux * 0.6, uy * 1.1 + ux * 1.0 + cy + uy * 0.6)] * 0 + [(cx + ux * 2.4, cy + uy * 2.4), (cx + ux * 0.9 + uy * 1.2, cy + uy * 0.9 + ux * 1.2), (cx + ux * 0.9 - uy * 1.2, cy + uy * 0.9 - ux * 1.2)], 0.08, 3, 0.05)
        Part('mark', lambda x, y, z, tri=tri: np.maximum(tri(x, y), np.abs(z - face(x, y) - 1.42) - 0.12), (cx - 4, cy - 4, -6), (cx + 4, cy + 4, 4), 'ds_sign', 0.14, 30, at)
    for n, (cx, cy) in enumerate(FACE):
        st = SEAT[cx, cy]; top = st.z

        def button(x, y, z, st=st): u, v, w = st(x, y, z); return both(rod(u, v, w, (0, 0, -0.9), 5.45, 6.0, 2, 0.7), length(u, v, w - (1.6 - 14)) - 14, 0.5)
        Part('button', button, (cx - 7.5, cy - 7.5, top - 6), (cx + 7.5, cy + 7.5, top + 5), 'ds_key', 0.35, 240, at)

        def sign(x, y, z, n=n, st=st):
            X, Y, w = st(x, y, z)
            if n == 0: d = np.abs(np.maximum(-Y - 1.9, np.abs(X) * 0.866 + Y * 0.5 - 1.75)) - 0.27
            elif n == 1: d = np.maximum(np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707 - 0.27, np.maximum(np.abs(X), np.abs(Y)) - 2.2)
            elif n == 2: d = np.abs(np.maximum(np.abs(X), np.abs(Y)) - 2.1) - 0.27
            else: d = np.abs(length(X, Y) - 2.5) - 0.27
            return np.maximum(d, np.abs(w - (1.6 - 14) - np.sqrt(np.maximum(196 - X * X - Y * Y, 1))) - 0.1)
        Part('sign', sign, (cx - 4.5, cy - 4.5, top - 1), (cx + 4.5, cy + 4.5, top + 4), 'ds_sign', 0.16, 110, at)
    for s in (-1, 1): Part('small', lambda x, y, z, s=s: rim(pill(x, y, s * 37.0, 38.2, 4.2, 6.9, s * 8), np.abs(z - face(x, y) + 0.5) - 1.5, 0.6), (s * 37 - 6, 32, -8), (s * 37 + 6, 44, 2), 'ds_white', 0.35, 110, at)

    sticks(at, wells, ys, 'ds_rubber', 'ds_gloss')

    # L1 / R1 and the curved triggers behind them.
    for s in (-1, 1):
        def one(x, y, z, s=s):
            d = np.maximum(o(x, y) - 1.0, np.abs(x - s * 47.5) - 11.4); return rim(np.maximum(d, 34 - y), np.abs(z + 12.0) - 3.9, 1.8)
        Part('one', one, (s * 47.5 - 14, 32, -16), (s * 47.5 + 14, 60, -3), 'ds_gloss', 0.5, 320, at)
        def two(x, y, z, s=s):
            # Curved: it reaches out further the lower it goes, its corners rounded, narrower towards the tip.
            t = np.clip((-17 - z) / 21, 0, 1); X = (x - s * 47.5) / 11.0; reach = 44.6 + 7.0 * np.sin(t * 1.9) - 1.6 * X * X - 2.4 * X ** 4
            return both(both(np.maximum(y - reach, 28 - y), np.abs(z + 27) - 10.6, 3.2), np.abs(x - s * 47.5) - 11.0 + 2.8 * t * t, 3.6)
        Part('two', two, (s * 47.5 - 14, 26, -38), (s * 47.5 + 14, 60, -12), 'ds_black', 0.5, 420, at)
    Part('port', lambda x, y, z: rim(length(np.maximum(np.abs(x) - 3.0, 0), z + 12) - 1.5, np.abs(y - 42.0) - 6, 0.2), (-7, 34, -16), (7, 50, -8), 'ds_black', 0.35, 60, at)


def pill(x, y, cx, cy, w, h, turn=0.0):
    X, Y = turned(x, y, turn, (cx, cy)); r = min(w, h) / 2
    return length(np.maximum(np.abs(X) - (w / 2 - r), 0), np.maximum(np.abs(Y) - (h / 2 - r), 0)) - r


def rounded_poly(p, r, n=8):
    """A polygon with every corner rounded by [r]."""
    out = []; m = len(p)
    for i in range(m):
        a, b, c = (np.array(p[(i + k) % m], float) for k in (-1, 0, 1)); u = (a - b) / np.linalg.norm(a - b); w = (c - b) / np.linalg.norm(c - b)
        h = math.acos(np.clip(u @ w, -1, 1)) / 2; t = min(r / math.tan(h), np.linalg.norm(a - b) * 0.48, np.linalg.norm(c - b) * 0.48)
        p0 = b + u * t; p1 = b + w * t
        for k in range(n + 1): q = k / n; out.append((1 - q) ** 2 * p0 + 2 * q * (1 - q) * b + q * q * p1)
    return out


def sticks(at, wells, ys, rubber, gloss, r=9.4, z0=0.0):
    """Analogue sticks: a ball joint in its well, a slim neck, a dished cap with a knurled rim."""
    for cx in wells:
        Part('ball', lambda x, y, z, cx=cx: np.maximum(length(x - cx, y - ys, z + 9 - z0) - 11.6, -14 + z0 - z), (cx - 13, ys - 13, z0 - 16), (cx + 13, ys + 13, z0 + 4), gloss, 0.6, 260, at)
        def cap(x, y, z, cx=cx):
            X = x - cx; Y = y - ys; q = length(X, Y)
            stem = cone(x, y, z, (cx, ys, z0 + 3.6), 5.6, 4.4, 8, 2, 0.4)
            top = z0 + 11.2; a = rod(x, y, z, (cx, ys, top - 2.3), r, 4.6, 2, 1.9)
            a = cut(a, length(X, Y, z - (top + 24.6)) - 26.0, 0.8)                 # the dish
            return union(a, stem, 1.6)
        Part('cap', cap, (cx - r - 2, ys - r - 2, z0 - 2), (cx + r + 2, ys + r + 2, z0 + 13), rubber, 0.36, 620, at)
        Part('ring', lambda x, y, z, cap=cap, cx=cx: np.maximum(np.maximum(cap(x, y, z) - 0.07, r * 0.735 - length(x - cx, y - ys)), z0 + 9.2 - z), (cx - r - 2, ys - r - 2, z0 + 8), (cx + r + 2, ys + r + 2, z0 + 13), rubber + '_knurl', 0.36, 500, at)
