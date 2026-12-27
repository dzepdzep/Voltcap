"""Sega: Genesis / Mega Drive, Game Gear, Master System, Mark III, 32X, Sega Card, SG-1000 and the special Mega Drive cartridges.

Photographs were looked at and measured only. "Flickr n" = https://www.flickr.com/photo.gne?id=n ; "VGCollect n" = the cartridge picture on
https://vgcollect.com/item/n (contributors' photographs and scans, no open licence: measured, never copied).
"""
import numpy as np
from relief import Cart

BLACK = "#26272a"


class Lit(Cart):
    """A Cart with a soft shine of its own on top of the lamp's (see roll)."""
    glow = 0.0

    def light(self):
        mul, add, sh = super().light(); return mul, np.clip(add + self.glow, 0, 1), sh


def mirror(left, w):
    """A closed outline from its left half (points top to bottom down the left side): the right half first, then back up the left."""
    return [(w - x, y, r) for x, y, r in left] + [(x, y, r) for x, y, r in reversed(left)]


def sides(c, top, foot):
    """Each row's left and right edge in mm. A lock notch and the rounded corners don't count: it goes straight past them."""
    half = c.W // 2; m = c.poly(c.outline); ys = c.y[:, 0]; ok = (ys > top) & (ys < c.h - foot)
    if getattr(c, "notch", None): ok &= (ys < c.notch[0]) | (ys > c.notch[1])
    k = np.hanning(61); s = lambda v: np.convolve(np.pad(np.interp(ys, ys[ok], v[ok]), 30, "edge"), k / k.sum(), "valid")[:, None]
    return s((1 - m[:, :half]).sum(1) / c.k), s((1 - m[:, half:]).sum(1) / c.k)


def roll(c, w, deep, y0=-1.0, gleam=0.0, top=8.0, foot=8.0, at=0.62):
    """The left and right sides curve away like a barrel: w mm wide, deep mm down at the edge (follows the outline).
    gleam 0..1: the soft upright shine a barrel shows in every photograph, stronger on the lamp's side; at: how far in (of w)."""
    L, R = sides(c, max(top, y0 + 1), foot); dl, dr = c.x - L, c.w - R - c.x; m = (c.y > y0).astype(np.float32)
    t = 1 - np.clip(np.minimum(dl, dr) / w, 0.03, 1); c.z -= m * deep * (1 - np.sqrt(1 - t * t))
    if gleam:
        band = lambda d: np.exp(-((d - w * at) / (w * .2)) ** 2)
        ends = np.clip((c.y - max(y0, 0) - .8) / 4, 0, 1) * np.clip((c.h - 1.5 - c.y) / 4, 0, 1); ends = ends * ends * (3 - 2 * ends)
        c.glow = c.glow + gleam * m * ends * (1.05 - .45 * c.y / c.h) * (band(dl) + .6 * band(dr))


def top_roll(c, r, deep):
    """The front curves back over the top edge (a sticker that folds over it)."""
    t = 1 - np.clip(c.y / r, 0.02, 1); c.z -= deep * (1 - np.sqrt(1 - t * t))


def groove(c, pts, w=0.6, deep=0.4):
    """A thin moulded line."""
    c.sink(c.curve(pts, w), deep, w / 2, True)


def arc(x0, x1, y, sag, n=33):
    """Points of a shallow curve from (x0, y) to (x1, y), sagging by sag mm in the middle."""
    t = np.linspace(0, 1, n); return [(x0 + (x1 - x0) * a, y + sag * 4 * a * (1 - a)) for a in t]


def bend(p0, p1, p2, n=15):
    """A rounded corner from p0 to p2 around p1."""
    t = np.linspace(0, 1, n); return [((1 - a) ** 2 * p0[0] + 2 * a * (1 - a) * p1[0] + a * a * p2[0], (1 - a) ** 2 * p0[1] + 2 * a * (1 - a) * p1[1] + a * a * p2[1]) for a in t]


# ---- Mega Drive / Genesis ----
def genesis():
    w, h = 109, 70
    c = Lit("genesis", w, h, [(0, .7, 5), (12, 0, 4), (97, 0, 4), (109, .7, 5), (109, 70, 3), (0, 70, 3)],
             (17.4, 0, 74.2, 61), label_r=(0, 2.6), label_fold=7, label_top_open=True, colour=BLACK, edge=1.6, edge_h=1.2, gloss=0.45, grain=0.6)
    roll(c, 11.5, 6, gleam=.15); top_roll(c, 4, 2)
    return c


def megadrive_jp():
    w, h = 106, 67
    left = [(7.0, 0, 1.6), (6.4, 1.9, .4), (0, 1.9, 7), (0, 36.5, .4), (4.2, 36.5, .4), (4.2, 40.5, .4), (0, 40.5, .4), (0, 60, 7), (6.5, 60, .3), (6.5, 65.6, .4), (7.8, 67, .4)]
    right = [(w - x, y, r) for x, y, r in left if not 36 < y < 41]
    c = Lit("megadrive_jp", w, h, right + left[::-1], (13.5, 0, 79, 57), label_r=(0, 3), label_fold=7, label_top_open=True,
             colour="#202124", edge=0.9, edge_h=0.7, gloss=0.7, grain=0.3)
    for s in (0, 1):
        X = (lambda x: w - x) if s else (lambda x: x)
        grip = c.poly([(X(a), b, r) for a, b, r in ([(-1, 0, 0), (7.6, 0, 0), (7.6, 61, 0), (-1, 61, 0)])])
        c.sink(grip, 2.6, 0.5)
        ys = np.arange(14.5, 50.5, 1.7) if s else np.concatenate([np.arange(15, 36, 1.7), np.arange(42, 51, 1.7)])
        a, b = sorted((X(-.5), X(4.6)))
        c.sink(c.union(*[c.rect(a, y, b - a, .85, .4) for y in ys]), 0.9, 0.3, True)
        groove(c, [(X(11), -1), (X(11), 68)], .5, .25)
    top_roll(c, 4, 2)
    return c


def x32():
    w, h = 111, 72
    c = Lit("32x", w, h, mirror([(12, 0, 6), (0, .8, 7), (0, 72, 2)], w), (18, 7, 75, 43), label_r=(3, 3.4),
             colour=BLACK, edge=2.2, edge_h=1.5, gloss=0.4, grain=0.6)
    # The middle panel: a tray with a curved foot.
    L = [(11.5, -1), (12, 14), (13.6, 36), (15, 49)] + bend((15, 49), (16.2, 55), (21, 56.2)); R = [(w - x, y) for x, y in L[::-1]]
    tray = L + arc(21, w - 21, 56.2, 3.4)[1:-1] + R
    c.sink(c.poly(tray), 0.25, 2.0); groove(c, tray, .8, .35)
    # The two hollows at the sides, for the fingers.
    for s in (0, 1):
        X = (lambda x: w - x) if s else (lambda x: x)
        side = [(X(-1), 8), (X(2.2), 8)] + [(X(a), b) for a, b in bend((2.2, 8), (4.2, 9), (4.6, 14)) + bend((9.4, 56), (10.4, 63.6), (5, 64.6))] + [(X(-1), 66)]
        c.sink(c.poly(side), 0.3, 2.0); groove(c, side[1:-1], .8, .35)
    c.sink(c.union(*[c.rect(x - .35, 65, .7, 2.8, .3) for x in 55.5 + (np.arange(6) - 2.5) * 11.1]), 0.6, 0.3, True)
    return c


def genesis_ea():
    w, h = 95, 88
    c = Lit("genesis_ea", w, h, [(0, 0, 2.5), (95, 0, 2.5), (95, 88, 2), (0, 88, 2)], (20.4, 0, 65.6, 71.5), label_r=(0, 1.6), label_fold=7,
             label_top_open=True, colour=BLACK, edge=1.2, edge_h=0.9, gloss=0.35, grain=0.8)
    roll(c, 6, 2.6, gleam=.10)
    groove(c, [(88.4, -1), (88.4, 89)], .8, .45)
    # The yellow tab clipped into the left side.
    c.sink(c.poly([(-1, 5.6, 0), (17, 5.6, 1.5), (19, 7.4, 1), (19, 32, 1), (17, 34, 1.5), (-1, 34, 0)]), 1.2, 0.35)
    tab = c.poly([(-1, 7, 0), (16.6, 7.6, 1.6), (17.9, 9, 1), (17.9, 31, 1), (16.6, 32, 1.6), (-1, 33, 0)])
    c.colour_(tab, "#e6bb1a"); c.raise_(tab, 1.5, 0.7, True)
    c.sink(c.rect(8.8, 12.4, 6.6, 15.8, .5), 0.35, 0.3); c.raise_(c.rect(9.8, 13.6, 4.6, 13.4, .3), 0.25, 0.3)
    return c


CODE = [(17.5, 0, 3), (12.6, 4.4, 4), (8.6, 10.5, 6), (4.6, 20, 8), (2.0, 30, 8), (.6, 39, 6), (0, 47, 5), (0, 75, 1.6)]


def slots(c, ys, x=9.4):
    for y in ys:
        for s in (0, 1):
            m = c.rect(-2 if not s else c.w - x, y - 1.15, x + 2, 2.3, 1.1); c.sink(m, 1.8, 0.6, True); c.darken(c.rect(-2 if not s else c.w - x + .7, y - .55, x + 1.3, 1.1, .5), .45)


def codemasters():
    c = Lit("codemasters", 98, 75, mirror(CODE, 98), (17.2, 3.8, 63.6, 61), label_r=(13, 2), colour=BLACK, edge=1.4, edge_h=1.0, gloss=0.4, grain=0.7)
    roll(c, 8, 4.5, gleam=.15, top=4); slots(c, (45, 50.6, 56.1, 61.6))
    return c


def jcart():
    c = Lit("jcart", 98, 75, mirror(CODE, 98), (17, 33.6, 64, 32.8), label_r=(1, 1), colour="#2d2f33", edge=1.4, edge_h=1.0, gloss=0.35, grain=0.9)
    roll(c, 7, 3.5, gleam=.10, top=4)
    # The raised block that holds the two controller ports.
    block = c.poly([(24, 12.6, 5), (74, 12.6, 5), (82, 28, 5), (81, 31.6, 2.5), (17, 31.6, 2.5), (16, 28, 5)]); c.raise_(block, 1.5, 1.4)
    for x, n in ((24.6, "3"), (56.4, "4")):
        ring = c.poly([(x, 17.2, 1.5), (x + 17, 17.2, 1.5), (x + 15.6, 27, 2.6), (x + 1.4, 27, 2.6)]); well = c.poly([(x + 1, 18, 1.2), (x + 16, 18, 1.2), (x + 14.8, 26.2, 2.2), (x + 2.2, 26.2, 2.2)])
        c.raise_(ring, .35, .5); c.sink(well, 2.6, .4); c.darken(well, .75)
        for y, k in ((20.7, 5), (23.6, 4)):
            for i in range(k):
                pin = c.circle(x + 8.5 + (i - (k - 1) / 2) * 2.77, y, .52); c.raise_(pin, 1.2, .3, True); c.colour_(pin, "#cfa958", metal=1)
        c.raise_(c.text("CONTROL " + n, x + 8.5, 15.3, 1.5), .25, .15)
    slots(c, (46.2, 51.7, 57.2, 62.7))
    return c


def sonic_knuckles():
    w, h = 121.65, 84
    left = [(6, 0, 4.5), (2.6, 4, 5), (.2, 17, 2), (0, 20.2, .4), (1.1, 20.4, .3), (1.1, 34.6, .8), (6.3, 34.8, .3), (6.3, 51.5, .4), (10.4, 51.5, .4), (10.4, 58, .4), (6.3, 58, .4), (6.3, 82, 2.5), (9, 84, 2)]
    right = [(w - x, y, r) for x, y, r in left if not 51 < y < 59]
    c = Lit("sonic_knuckles", w, h, right + left[::-1], (4.6, 22.2, 112.4, 10.4), label_r=(5, 5), colour=BLACK, edge=1.2, edge_h=0.9, gloss=0.5, grain=0.5)
    c.notch = (50.5, 59); roll(c, 11, 5, y0=34.7, gleam=.15)
    c.sink(c.rect(-1, 34.7, w + 2, 60), 3.0, 0.3)
    # The hinged lid over the upper slot: it slopes back, with a thumb rest and an arrow.
    lid = c.y < 20.2; c.z -= lid * np.clip((9 - c.y) / 9, 0, 1) ** 2 * 3.2
    hump = c.poly([(28, 6.6), *bend((28, 6.6), (33, 5.6), (35.5, 2.6)), *bend((35.5, 2.6), (37, .6), (41, .4)), *bend((w - 41, .4), (w - 37, .6), (w - 35.5, 2.6)), *bend((w - 35.5, 2.6), (w - 33, 5.6), (w - 28, 6.6))])
    c.raise_(hump, 1.5, 1.2)
    groove(c, [(-1, 20.2), (w + 1, 20.2)], .8, .9)
    groove(c, [(w / 2 - 2.9, 9.9), (w / 2, 7.4), (w / 2 + 2.9, 9.9)], .9, .5)
    # The lines moulded into the body.
    L = [(31, 34.5), (37.2, 58.6)] + bend((37.2, 58.6), (38.8, 65.2), (43.5, 65.2)); groove(c, L + [(w - x, y) for x, y in L[::-1]], .55, .4)
    groove(c, [(34.8, 48.8), (w - 34.8, 48.8)], .45, .3)
    return c


def virtua_racing():
    w, h = 109, 108
    c = Lit("virtua_racing", w, h, mirror([(24, 0, 3), (21, 2, 2), (0, 2.6, 10), (0, 108, 7)], w),
             (13.4, 18.6, 82.2, 34.6), label_r=(6, 5), colour=BLACK, edge=2.4, edge_h=1.8, gloss=0.6, grain=0.4, label_depth=0.2)
    roll(c, 9, 3.5, gleam=.12)
    # The window round the sticker: a rim that bulges at the foot.
    def win(g): return [(13 - g, 26), *bend((13 - g, 26), (13 - g, 17.6 - g), (21, 17.6 - g)), (88, 17.6 - g), *bend((88, 17.6 - g), (96 + g, 17.6 - g), (96 + g, 26)), *bend((96 + g, 45), (96 + g, 52.6 + g), (87, 54 + g)), *arc(87, 22, 54 + g, 2.2)[1:-1], *bend((22, 54 + g), (13 - g, 52.6 + g), (13 - g, 45))]
    c.raise_(c.poly(win(2.6)), 0.8, 1.2, True); c.sink(c.poly(win(.4)), 1.0, 0.5)
    # The carrying handle at the top.
    hood = c.poly([(21, -2, 0), (88, -2, 0), (88.6, 13, 2), (85, 16.4, 2), *[(x, y, 0) for x, y in arc(82, 27, 16.6, 1.0)], (24, 16.4, 2), (20.4, 13, 2)])
    c.raise_(hood, 2.0, 1.0); groove(c, [(22.8, -1), (22.8, 15)], .5, .3); groove(c, [(86.2, -1), (86.2, 15)], .5, .3)
    c.sink(c.rect(28.5, 5, 52, 8, 4), 0.7, 0.9); c.raise_(c.rect(32.5, 7.3, 44, 3.4, 1.7), 0.8, 1.2, True)
    for x in (20.8, 88.2): groove(c, [(x, 57.5), (x, 109)], .8, .5)
    groove(c, [(50, 94), (59, 94), (54.5, 98.6), (50, 94)], .7, .4)
    return c


# ---- 8-bit ----
def game_gear():
    w, h = 66, 68
    left = [(12, 0, 6), (3, .7, 4), (0, 3.6, 4), (0, 26.6, 1.6), (1.1, 27.6, .5), (1.1, 68, .8)]
    c = Lit("game_gear", w, h, mirror(left, w), (6.7, 12.8, 53, 39.3), label_r=(5.4, 1.4), colour="#3a3b3f", edge=0.9, edge_h=0.7, gloss=0.4, grain=0.7, label_gap=0.75)
    # The raised hood round the upper half.
    inner = [(4.8, 29), (4.8, 14.5), *bend((4.8, 14.5), (5.2, 6.4), (13.2, 6.1)), (w - 13.2, 6.1), *bend((w - 13.2, 6.1), (w - 5.2, 6.4), (w - 4.8, 14.5)), (w - 4.8, 29)]
    arch = c.cut(c.rect(-1, -1, w + 2, 28.6, (0, 0, 2.2, 2.2)), c.poly(inner)); c.raise_(arch, 2.2, 1.5, True)
    top = 1 - np.clip(c.y / 4.5, 0.05, 1); c.z -= 2.0 * (1 - np.sqrt(1 - top * top))
    for y in (7.6, 9.8): c.raise_(c.rect(16.8, y - .45, 32.4, .9, .45), 0.5, 0.45, True)
    c.raise_(c.union(*[c.circle(33 + (i - 4.5) * 1.95, 1.0, .42) for i in range(10)]), 0.4, 0.3, True)
    # The oval for the maker's name (left empty).
    c.sink(c.rect(20.4, 56.3, 25.2, 7.4, 3.7), 0.4, 0.4)
    return c


def sms():
    w, h = 109.1, 69.3
    left = [(0, 0, .6), (0, 18.0, .1), (.8, 18.1, .1), (.8, 19.2, .1), (0, 19.3, .1), (0, 20.0, .1), (.8, 20.1, .1), (.8, 21.2, .1), (0, 21.3, .1), (0, 69.3, .8)]
    c = Lit("sms", w, h, mirror(left, w), (2.9, 0, 103.3, 15.7), label_r=(0, .8), label_fold=7, label_top_open=True, colour="#232427", edge=0.8, edge_h=0.6, gloss=0.35, grain=0.3)
    for y in (18.6, 20.6, 22.6): c.sink(c.rect(-1, y - .6, w + 2, 1.2), 0.9, 0.3)
    # The big face: a shallow bevel all round and a leathery grain.
    c.sink(c.cut(c.rect(-1, 23.2, w + 2, 60), c.rect(2.6, 25, w - 5.2, 41.8, .5)), 0.45, 0.4)
    leather(c, c.rect(2.6, 25, w - 5.2, 41.8, .5))
    return c


def leather(c, m, h=0.012, size=0.17):
    import cv2
    g = cv2.GaussianBlur(np.random.default_rng(3).normal(0, 1, (c.H, c.W)).astype(np.float32), (0, 0), size * c.k); g /= g.std() + 1e-6; c.z += m * g * h


def tall(id, colour, grain):
    w, h = 84.3, 107.1; teeth = [y for i in range(14) for y in (5.8 + i * 2.72, 5.8 + i * 2.72 + 1.5)]
    left = [(1.1, 0, .8)] + [p for i in range(0, 28, 2) for p in ((1.1, teeth[i], .1), (0, teeth[i] + .35, .35), (0, teeth[i + 1] - .35, .35), (1.1, teeth[i + 1], .1))] + [(1.1, 107.1, .8)]
    c = Lit(id, w, h, mirror(left, w), (7.2, 0, 69.9, 63.2), label_r=(0, .7), label_fold=7, label_top_open=True, colour=colour, edge=0.8, edge_h=0.6, gloss=0.3, grain=0.3)
    leather(c, c.poly(c.outline), grain, .2)
    return c


def sms_jp(): return tall("sms_jp", "#e6e2d6", .007)


def sg1000(): return tall("sg1000", "#26272b", .014)


def sega_card():
    w, h = 54, 85.5
    c = Lit("sega_card", w, h, [(0, 0, 3), (54, 0, 3), (54, 85.5, 3.4), (0, 85.5, 3.4)], (2.9, 2.9, 48.2, 49.4), label_r=(1, 1), colour="#2b2b2f", edge=0.7, edge_h=0.5, gloss=0.35, grain=0.5, label_gap=0.25, label_depth=0.25)
    c.sink(c.rect(2.6, 56.2, 48.8, 27, 1.8), 0.35, 0.25); m = c.rect(2.9, 56.5, 48.2, 16.1, (1.6, 1.6, .5, .5)); c.raise_(m, 0.2, 0.2); c.darken(m, .25)
    for n, y in ((17, 73.4), (18, 78.5)):
        p = 48.2 / 18.6
        for i in range(n):
            x = 27 + (i - (n - 1) / 2) * p; pad = c.rect(x - .78, y, 1.56, 3.9, (.78, .78, .1, .1)); c.raise_(pad, .06, .1); c.colour_(pad, "#b98f45", metal=.8)
            c.darken(c.circle(x, y + .8, .2), .8)
    return c


REFS = {
    "genesis": "Flickr 8197230374, 8196136851 (CC BY-NC-SA), 3345501017 (CC BY-NC-ND, flat scan), 6850305908 (PAL, CC BY-NC-SA). Measured: plain "
               "outline without shoulders, sticker's place, its bed, the barrel sides' width. Approximate: how deep the sides curve, the 7 mm fold (earlier table).",
    "megadrive_jp": "Flickr 33758916372, 30078836082, 31597342803 (CC BY-SA); VGCollect 32247, 27115, 32026 (scans). Measured: grips, ribs, lock notch, sticker, "
                    "106 mm over the grips (the older 93 mm is the body between them). Approximate: grip depth, the fold's 7 mm.",
    "game_gear": "Flickr 9042559604 (straight on, CC BY-NC-SA), 8022137831 (CC BY-SA). Measured: hood, two bars, ten dots, sticker, oval. Approximate: hood height.",
    "sms": "Flickr 3346334284 (flat scan, CC BY-NC-ND), 32571029347, 44931361652 (CC BY); VGCollect 15263, 53762. Measured: sticker strip, three grooves, face plate. Approximate: depths, fold.",
    "sms_jp": "VGCollect 40630, 86524, 36380, 57745 (scans). Measured: white plastic, sticker, side teeth (height and reach). Approximate: number of teeth, depths, fold.",
    "32x": "Flickr 29340941277 (CC BY); VGCollect 61428, 92743, 10743. Measured: tray, side hollows, six slits, sticker. Approximate: depths.",
    "sega_card": "Flickr 9040347623 (Western black card; a CC licence, exact one not confirmed); VGCollect 104096, 42027, 87301 (the Japanese My Card has the same face in white). Measured: sticker, foot panel, 17 + 18 pads.",
    "sg1000": "VGCollect 64831, 156685 (scans); Flickr 340447413 (a CC licence, exact one not confirmed; standing in the console: side teeth). Measured: sticker, teeth. Approximate: number of teeth, depths, fold.",
    "genesis_ea": "gamesasylum.com 2017/01 ea_cartridge.jpg (flat scan, no open licence); VGCollect 10431, 41786. Measured: tab, its pocket, sticker, right-hand step. Approximate: depths, fold.",
    "codemasters": "VGCollect 59325, 51960, 46495. Measured: curved outline, four slots a side. Approximate: the sticker, whose real sides taper from 66 to 51 mm (here a rectangle with round shoulders).",
    "jcart": "VGCollect 165545, 32249, 10383, 165351. Measured: outline, raised block, two 9-pin ports, sticker, slots. Approximate: depths.",
    "sonic_knuckles": "VGCollect 58266, 162117, 9572; Flickr 26341799218 (CC BY). Measured: lid, thumb rest, arrow, pill sticker, body, lock notch, moulded lines. Approximate: depths.",
    "virtua_racing": "VGCollect 46248, 10594, 27813. Measured: handle, window, long grooves, arrow. Approximate: depths; the real sticker's foot is slightly curved.",
}


def carts():
    cs = [genesis(), megadrive_jp(), game_gear(), sms(), sms_jp(), x32(), sega_card(), sg1000(), genesis_ea(), codemasters(), jcart(), sonic_knuckles(), virtua_racing()]
    for c in cs: c.refs = REFS[c.id]
    return cs
