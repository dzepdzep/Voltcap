"""Game Boy, Game Boy Color, Game Boy Advance and their special cartridges; DS, 3DS, Switch, Switch 2, Pokemon mini.

Measured off straight-on photographs warped to the cartridge's known size (mm). Most come from the Game Boy hardware database
(gbhwdb.gekkio.fi, photos CC BY-SA 4.0): looked at and measured only, nothing of them is in here.
"""
import sys

import cv2
import numpy as np
from relief import Cart

GBH = "https://gbhwdb.gekkio.fi/cartridges/"


# ---- helpers ----
def pebble(c, m, h=0.0042, size=0.11, seed=3):
    """The coarse moulded grain of the outer shell (the sunken panels are smooth). h: how rough (mm), size: the bumps' size (mm)."""
    g = np.random.default_rng(seed).normal(0, 1, c.z.shape).astype(np.float32)
    g = cv2.GaussianBlur(g, (0, 0), size * c.k) - cv2.GaussianBlur(g, (0, 0), size * 2.2 * c.k); g /= g.std() + 1e-6
    c.z += g * h * m


def scoop(c, m, y0, y1, edge, deep, power=2.0, bevel=0.15):
    """A panel hollowed like the inside of a pipe lying across: `edge` mm deep along its top and bottom, `deep` in its middle."""
    t = np.clip((c.y - (y0 + y1) / 2) / ((y1 - y0) / 2), -1, 1); d = edge + (deep - edge) * (1 - np.abs(t) ** power)
    c.z -= d * np.clip(c.sd(m) / bevel, 0, 1)


def tri(c, x0, x1, y0, y1, depth, r=0.5, bevel=0.15):
    """The foot's arrow: a sunken triangle pointing to the connector."""
    m = c.poly([(x0, y0, r), (x1, y0, r), ((x0 + x1) / 2, y1, r)]); c.sink(m, depth, bevel); return m


def pill(c, x, y, w, h):
    """A long shape with half-round ends."""
    r = h / 2; return c.union(c.circle(x + r, y + r, r), c.rect(x + r, y, w - h, h), c.circle(x + w - r, y + r, r))


def tint(c, m, hexcol, much=1.0, metal=0.0):
    """A shape's own colour laid over what is there; right for soft and see-through shapes too (Cart.colour_ darkens those)."""
    col = np.array([int(hexcol[i:i + 2], 16) / 255 for i in (1, 3, 5)], np.float32); a = np.clip(m * much, 0, 1); old = c.paint[..., 3] * (1 - a); new = a + old
    c.paint[..., :3] = (col * a[..., None] + c.paint[..., :3] * old[..., None]) / np.maximum(new, 1e-4)[..., None]
    c.paint[..., 3] = new; c.metal = c.metal * (1 - m) + metal * m


def sheen(c, m, much):
    """A soft lamp's reflection on smooth plastic (m: a soft shape, 0..1)."""
    tint(c, m, "#ffffff", much)


def band(c, m, y, half, x=None, half_x=None):
    """A lying soft streak at y inside shape m, fading over `half` mm (and to the sides over half_x around x)."""
    b = np.exp(-((c.y - y) / half) ** 2)
    if x is not None: b = b * np.exp(-np.abs((c.x - x) / half_x) ** 4)
    return (b * m).astype(np.float32)


# ---- Game Boy ----
GB_LABEL = (7.2, 18.5, 42.6, 38.5)
GB_REFS = (GBH + "DMG-TRA-0/3615retro-1.html and DMG-BMAE-0/gekkio-1.html (photos CC BY-SA 4.0). Measured on the first, warped to 57 x 65 mm: the "
           "power-lock notch (4.9 x 3 mm, top right), the wider upper body (to 27 mm down), the hollow panel 44 x 12.2 mm, five smooth slots a side, the "
           "label's bed 44.1 x 39.3 mm, the foot arrow 8.8 x 5 mm. The sticker's place is the one measured in update 424 (sticker sizes differ by region: 42 - 43 x 37 - 38.5).")


def dmg(id, colour, refs, h=65.0):
    """The Game Boy Game Pak's front (grey, black dual-mode, white GB Memory: one mould)."""
    sl = [(5.45, 6.45), (7.45, 8.5), (9.5, 10.5), (11.5, 12.5), (13.55, 14.6)]                       # the slots between the grip bars
    left = [p for a, b in reversed(sl) for p in ((0, b, .12), (.42, b, .05), (.42, a, .05), (0, a, .12))]
    right = [p for a, b in sl for p in ((57, a, .12), (56.58, a, .05), (56.58, b, .05), (57, b, .12))]
    out = [(0, 0, 1.1), (52.1, 0, .9), (52.1, 3, .15), (57, 3, 1.1)] + right + [(57, 26.9, .5), (56.35, 27.1, .15), (56.3, h, 1), (.7, h, 1), (.65, 27.1, .15), (0, 26.9, .5)] + left
    c = Cart(id, 57, h, out, GB_LABEL, label_r=(1.2, 1.2), colour=colour, edge=.8, edge_h=.55, label_depth=0, gloss=.35, grain=.12, refs=refs)
    dish = pill(c, 6.4, 3.8, 44.2, 12.2); ring = pill(c, 5.4, 2.8, 46.2, 14.2)
    slots = c.cut(c.union(*[c.rect(-2, a, 61, b - a) for a, b in sl]), ring); slots = c.both(slots, c.union(c.rect(-2, 0, 9.05, 20), c.rect(50, 0, 9, 20)))
    c.sink(slots, .5, .15)
    scoop(c, dish, 3.8, 16, .10, 1.0, bevel=.25); sheen(c, band(c, dish, 13.3, 1.0, 28.5, 19), .30)
    bed = c.rect(6.6, 18, 44.1, 39.3, 1.4); c.sink(bed, .32, .2)
    paper = c.label_mask(); c.raise_(paper, .08, .06)
    arrow = tri(c, 24.2, 33, 58.25, 63.25, .25)
    # The narrower lower body: a smooth strip down each side, a little lower than the front.
    strips = c.union(c.poly([(-1, 26.9), (.9, 26.9), (1.9, 27.4), (1.7, h + 1), (-1, h + 1)]), c.poly([(58, 26.9), (56.1, 26.9), (55.1, 27.4), (55.3, h + 1), (58, h + 1)]))
    c.sink(strips, .3, .3)
    pebble(c, 1 - np.clip(c.union(slots, dish, bed, arrow, strips) * 1.0, 0, 1))
    return c


def gb(): return dmg("gb", "#a29e97", GB_REFS)


def gbc_dual(): return dmg("gbc_dual", "#242527", GB_REFS + " Black pak: DMG-BMAE-0 and DMG-ABEJ-0 (gekkio), the same mould.")


def np_gb(): return dmg("np_gb", "#dfe2dd", "https://vgcollect.com/item/19472 (cart photo by a site member, no free licence: looked at only): the Game Boy Game Pak's own mould in white, "
                        "notch, panel, slots and arrow in the same places. Measurements as gb: " + GB_REFS)


# ---- Game Boy Advance ----
def arc(x0, x1, y0, y1, n=31):
    """Points of a shallow bow from (x0, y0) over its middle (y1) to (x1, y0)."""
    t = np.linspace(-1, 1, n); return [((x0 + x1) / 2 + (x1 - x0) / 2 * a, y1 + (y0 - y1) * a * a) for a in t]


def ramp(c, m, y0, y1, deep):
    """Sink a shape more and more from y0 (flush) to y1 (deep)."""
    c.z -= deep * np.clip((c.y - y0) / (y1 - y0), 0, 1) * np.clip(c.sd(m) / .12, 0, 1)


GBA_REFS = (GBH + "AGB-AA2P-0/3615retro-1.html and AGB-ADLP-0/ikk5-1.html (photos CC BY-SA 4.0). Measured, warped to 60 x 35 mm: the grip 60 wide with 3 mm corners and a top bowed "
            "0.6 mm, 7 mm tall, the body 57.2 wide, the thumb hollow's bow from 9 to 51 mm (1.3 mm down in the middle), the label's bed 45.2 x 23.7 from 7.4 mm down, the foot's shallow "
            "arrow. Sticker 43 x 22 (ConsoleMods, test-fitted; 44 x 22.6 on the photos) centred in that bed. Depths judged by eye.")


def gba():
    top = arc(3, 57, .55, 0, 9)
    out = [(0, .75, 3)] + top[1:-1] + [(60, .75, 3), (60, 7, .5), (58.6, 7.1, .3), (58.6, 35, 1.3), (1.4, 35, 1.3), (1.4, 7.1, .3), (0, 7, .5)]
    c = Cart("gba", 60, 35, out, (8.5, 8.25, 43, 22), label_r=(1, 1), colour="#414446", edge=1.0, edge_h=.7, label_depth=0, gloss=.4, grain=.15, refs=GBA_REFS)
    # The top's rounded brow, and the hollow for the thumb under it: the wall leans in from the bow, the floor runs out to the label.
    u = np.clip(1 - ((c.x - 30) / 21.4) ** 2, 0, 1)
    c.z += -.5 * np.clip(1 - (c.y - .1) / (1.75 - 1.3 * u), 0, 1) ** 1.5
    yo = 5.3 - 4.0 * u; yi = 5.3 - 2.1 * u; wall = np.clip((c.y - yo) / np.maximum(yi - yo, .1), 0, 1); wall = wall * wall * (3 - 2 * wall); wall[c.y <= yo] = 0
    floor = np.clip((7.3 - c.y) / np.maximum(7.3 - yi, .1), 0, 1) ** .8; c.z -= 1.35 * u ** .95 * wall * np.where(c.y > yi, floor, 1)
    bed = c.rect(7.4, 7.4, 45.2, 23.7, 1.4); c.sink(bed, .4, .25); c.raise_(c.label_mask(), .08, .06)
    foot = c.poly([(24.3, 32.1, 0), (35.7, 32.1, 0), (30, 34.2, .4)]); ramp(c, foot, 32.1, 34.0, .45)
    strips = c.union(c.rect(-1, 7, 3.6, 30), c.rect(57.4, 7, 4, 30)); c.sink(strips, .3, .3)
    # Behind the grip's step the body lies lower: the grip's under edge.
    pebble(c, 1 - np.clip(c.union(bed, strips), 0, 1), .0022)
    return c


# ---- Game Boy Color (clear) ----
def rim(c, inset, much, soft=.35):
    """See-through plastic is denser where it is seen edge on: the outer walls as a soft darker frame, `inset` mm wide."""
    m = np.clip((inset + soft / 2 - c.body) / soft, 0, 1); tint(c, m.astype(np.float32), "#2b2f36", much)


def gbc():
    w, h = 57, 65.5; g = [(7.0 + 1.94 * i, 8.25 + 1.94 * i) for i in range(5)]                      # five small bumps a side
    right = [p for a, b in g for p in ((56.72, a, .1), (57, a, .2), (57, b, .2), (56.72, b, .1))]
    left = [p for a, b in reversed(g) for p in ((.28, b, .1), (0, b, .2), (0, a, .2), (.28, a, .1))]
    out = [(.28, 1.35, 3.6)] + arc(3.6, 53.4, 1.0, 0, 15) + [(56.72, 1.35, 3.6)] + right + [(56.72, h, 1.3), (.28, h, 1.3)] + left
    c = Cart("gbc", w, h, out, (7.25, 22.2, 42.5, 37.4), label_r=(1.2, 1.2), colour="#b5b8b7", edge=.9, edge_h=.6, label_depth=0, gloss=.7, grain=.15,
             refs=GBH + "CGB-AQOP-0/gekkio-1.html and CGB-ALMP-0/3615retro-1.html (photos CC BY-SA 4.0). Measured, scaled to 57 mm wide: its own mould, not the grey pak's: bowed top with 3.6 mm "
             "corners and no notch, five small bumps a side 7 - 16 mm down, a waisted thumb hollow 43 x 15.3 mm from 4.3 mm down with two ribs, sticker 42.5 x 37.4 from 22.2 mm down (drawn 18.5 before) "
             "in a bed 43.8 x 39.6, a small foot arrow. Height 65.5 kept (the photos give 64.6 - 64.8). Depths judged by eye.")
    for a, b in ((8.8, 11.6), (21.6, 35.4), (45.4, 48.2)): c.sink(c.rect(a, 1.15, b - a, 1.5, .2), .18, .2)   # the back half's catches, seen in the rim
    # The front stands a little proud of the shell's rim.
    c.raise_(c.poly([(2, 3.6, 2.4)] + arc(5, 52, 2.75, 2.1, 15) + [(55, 3.6, 2.4), (55, h - .7, .8), (2, h - .7, .8)]), .3, .35)
    side = [(8.6 - 1.75 * abs((y - 11.8) / 7.5) ** 2.2, y) for y in np.linspace(4.5, 19.1, 21)]      # the hollow's waisted left side
    hol = c.poly(arc(side[0][0], 57 - side[0][0], 4.5, 4.2, 15) + [(57 - x, y) for x, y in side] + arc(57 - side[-1][0], side[-1][0], 19.1, 19.9, 15) + side[::-1])
    scoop(c, hol, 4.2, 19.9, .15, 1.05, 2.2, .3); sheen(c, band(c, hol, 6.3, 1.6, 28.5, 22), .22)
    for y, a, b in ((16.35, 15.3, 41.7), (18.1, 14.0, 43.0)): c.raise_(c.curve(arc(a, b, y - .15, y + .1, 15), .5), .4, .25, True)
    c.sink(c.rect(6.6, 21.4, 43.8, 39.4, 1.4), .3, .2); c.raise_(c.label_mask(), .08, .06)
    tri(c, 27.2, 29.8, 62.0, 63.7, .25, .2)
    pebble(c, c.both(hol, np.ones_like(hol)), .004, .09)
    rim(c, 2.1, .20)
    return c


# ---- the special Game Boy / Color cartridges ----
def gold_screw(c, x, y, d=3.6):
    c.screw(x, y, d, hole=5.4, deep=1.3); tint(c, c.circle(x, y, d / 2), "#b08a4e", .75, .9)


def kirby_tilt():
    w, h = 57, 65.3
    c = Cart("kirby_tilt", w, h, [(0, 0, 1.4), (57, 0, 1.4), (57, 14.5, 2), (56.4, 17.5, 2), (56.4, h, 1.3), (.6, h, 1.3), (.6, 17.5, 2), (0, 14.5, 2)], (7.5, 24.1, 42.3, 37.3), label_r=(1.2, 1.2),
             colour="#dc9ba4", edge=1.0, edge_h=.7, label_depth=0, gloss=.75, grain=.1,
             refs=GBH + "CGB-KKKJ-0/gekkio-1.html and CGB-KTNE-0/endrift-1.html (photos CC BY-SA 4.0). Measured, scaled to 57 mm wide: the oval dish 44.8 x 13.8 mm with its rings around (28.6, 9.7), the "
             "housing's bowed under edge (16.7 mm down at the sides, 22 in the middle), the two posts at 49 mm, sticker 42.3 x 37.3 from 24.1 mm down. How far the housing stands out is by eye.")
    c.sink(c.cut(np.ones_like(c.z), c.rect(1.9, 1.6, 53.2, 70, .8)), .25, .3)
    house = c.poly([(-2, -2), (59, -2)] + arc(59, -2, 16.4, 22, 41)); c.sink(1 - house, .8, 1.9)
    for i, (rx, ry, d) in enumerate(((22.4, 6.9, .30), (21.3, 6.35, .22), (20.2, 5.85, .22), (19.2, 5.4, .22))): c.sink(c.ellipse(28.6, 9.7, rx, ry), d * .7, .35)
    dish = c.ellipse(28.6, 9.7, 22.4, 6.9); e = np.clip(1 - ((c.x - 28.6) / 19) ** 2 - ((c.y - 9.7) / 5.3) ** 2, 0, 1); c.z -= .5 * e
    for x in (4.45, 52.65): c.sink(c.circle(x, 49.1, 2.5), .12, .2); c.raise_(c.circle(x, 49.1, .95), .25, .25)
    c.sink(c.rect(6.7, 23.4, 43.6, 38.9, 1.3), .25, .2); c.raise_(c.label_mask(), .08, .06)
    sheen(c, band(c, dish, 14.6, .7, 28.6, 15), .30); sheen(c, band(c, dish, 4.6, .5, 28.6, 12), .25)
    rim(c, 2.0, .14); return c


def pokemon_pinball():
    w, h = 61, 84
    c = Cart("pokemon_pinball", w, h, [(1.3, 0, 3), (59.7, 0, 3), (60.5, 24.6, .3), (61, 25.1, .5), (61, 41, 2), (59, 45, 1), (58.4, 45.6, .5), (58.4, h, 1.4), (2.6, h, 1.4), (2.6, 45.6, .5), (2, 45, 1), (0, 41, 2), (0, 25.1, .5), (.5, 24.6, .3)],
             (3.9, 2.2, 53.6, 20.2), label_r=(1.2, 1.2), colour="#1f2023", edge=1.3, edge_h=.9, label_depth=0, gloss=.5, grain=.15,
             refs=GBH + "DMG-VPHE-0/gekkio-1.html (photo CC BY-SA 4.0). Measured, scaled to 84 mm tall (then 61 mm wide; the part that enters the console 55.8): the sticker fills the TOP (53.6 x 20.2 mm), under it "
             "the rounded battery housing with its door 33 mm wide, tab and arrow, a hollow panel, two gold screws at 68 mm. Depths by eye.")
    c.sink(c.rect(3.1, 1.5, 55.2, 21.8, 1.6), .45, .3); c.raise_(c.label_mask(), .08, .06)
    c.sink(c.line(-1, 24.8, 62, 24.8, .55), .6, .2)
    # The battery housing: a half pipe lying across, then the flat plug part well below it.
    low = c.rect(-2, 45.2, 66, 50); c.z -= 3.2 * np.clip((c.y - 34) / 11.2, 0, 1) ** 2.4; c.sink(low, .3, .3)
    door = c.rect(14, 30.1, 33, 16.2, .8); g = c.cut(door, c.rect(14.35, 30.45, 32.3, 15.5, .6)); c.sink(g, .4, .1)
    tab = c.rect(22.4, 26, 16.5, 6.4, (.5, .5, 2.4, 2.4)); c.sink(tab, .9, .25); c.sink(c.rect(22.8, 29, 15.7, 3.1, (.3, .3, 2.2, 2.2)), .5, .9)
    t = lambda o: c.poly([(27.8 + o * 1.7, 33.2 + o * .7, .4), (33.4 - o * 1.7, 33.2 + o * .7, .4), (30.6, 36.8 - o * 1.2, .4)]); c.sink(c.cut(t(0), t(.35)), .3, .1)
    pan = c.rect(15.7, 46.4, 29.8, 16.4, .4); c.z -= .9 * np.clip((62.8 - c.y) / 16, 0, 1) ** 1.1 * np.clip(c.sd(pan) / .25, 0, 1)
    ov = pill(c, 21.1, 68.9, 18.8, 4.2); c.raise_(ov, .3, .3); c.sink(pill(c, 21.6, 69.4, 17.8, 3.2), .28, .2)
    c.z -= .5 * np.clip((c.y - 74) / 2.5, 0, 1)
    for x in (8.4, 52.6): gold_screw(c, x, 68.1)
    pebble(c, 1 - c.union(tab, c.rect(3.1, 1.5, 55.2, 21.8)), .003); sheen(c, band(c, np.clip(c.body / 1.5, 0, 1), 38.3, 1.6, 30.5, 28), .13)
    return c


# ---- the special Game Boy Advance cartridges (60 mm wide at the grip, 57.2 at the body, as every GBA pak) ----
def mirror(pts, w=60.0):
    """The left half's outline points (from the foot up to the middle) and their mirror images: a closed clockwise outline."""
    pts = [tuple(p) + ((0.0,) if len(p) == 2 else ()) for p in pts]; return pts + [(w - x, y, r) for x, y, r in reversed(pts)]


def flow(pts, n=5):
    """A smooth curve through the points (Catmull-Rom)."""
    p = np.array([pts[0], *pts, pts[-1]], float); out = []
    for a, b, c_, d in zip(p, p[1:], p[2:], p[3:]):
        for t in np.linspace(0, 1, n, endpoint=False): out.append(tuple(.5 * (2 * b + (c_ - a) * t + (2 * a - 5 * b + 4 * c_ - d) * t * t + (3 * b - a - 3 * c_ + d) * t ** 3)))
    return out + [tuple(pts[-1])]


def agb_body(c, y, h):
    """The plug part's sides: a lower smooth strip down each edge, and the slight step to the label's panel."""
    c.sink(c.union(c.rect(-2, y, 4.7, h), c.rect(57.3, y, 5, h)), .5, .4)


def sensor_pak(id, h, label, colour, refs, dome):
    """Yoshi's tilt pak and Boktai's solar pak: one mould (AGB-013 and its clear sister); only the clear one has the round boss in its middle."""
    out = mirror([(1.4, h, .8), (1.4, 17.3, .2), (0, 17.1, .7), (1.3, 7.5, 6), (3.2, 2.9, 3.4)] + [(x, y) for x, y in arc(6.6, 53.4, 1.95, 0, 21)[:11]][:-1])
    c = Cart(id, 60, h, out, label, label_r=(1.2, 1.2), colour=colour, edge=1.7, edge_h=1.3, label_depth=0, gloss=.45, grain=.15, refs=refs)
    house = c.poly([(-2, -2), (62, -2), (62, 15.6), (56.5, 15.6)] + arc(56.5, 3.5, 15.6, 20.1, 31) + [(-2, 15.6)]); d = .75 if dome else 1.7
    c.sink(1 - house, d, 1.3); x, y, w, hh = label
    for m, dd in ((c.union(c.rect(-2, 17, 4.7, h), c.rect(57.3, 17, 5, h)), .5), (c.rect(4.3, 15, 51.4, y + hh + .4 - 15, .8), .2)): c.sink(c.cut(m, house), dd, .3)
    pan = c.poly([(4.0, 12.0, 4), (5.3, 6.7, 3)] + arc(8.5, 51.5, 5.4, 3.35, 21) + [(54.7, 6.7, 3), (56, 12.0, 4), (53.6, 15.3, 2)] + arc(51, 9, 16.0, 18.1, 21) + [(6.4, 15.3, 2)])
    c.sink(pan, .45, .3); c.z -= .45 * np.clip(1 - ((c.y - 10.6) / 8) ** 2, 0, 1) * np.clip(c.sd(pan) / 2, 0, 1)
    for a, b in ((9.4, 10.6), (50.3, 10.6)): m = c.circle(a, b, 2.0); c.sink(m, .75, 1.1); c.raise_(c.circle(a, b, .42), .4, .3, True)
    if dome: c.sink(c.circle(29.7, 13.1, 2.05), .3, .2); c.raise_(c.circle(29.7, 13.1, 1.75), .55, 1.6, True)
    sheen(c, band(c, pan, 14.2, 1.4, 30, 21), .20); c.raise_(c.label_mask(), .08, .06)
    pebble(c, np.clip(c.cut(house, pan), 0, 1), .0035)
    if dome: rim(c, 1.9, .16)
    return c


SENSOR = "Warped to 60 mm at the grip: bowed top, oval panel 52 x 14.8 mm, two dimples 4 mm wide at (9.4 | 50.3, 10.6), the housing's bowed under edge (15.6 mm down at the sides, 20.1 in the middle). Depths by eye. "


def yoshi_topsy():
    return sensor_pak("yoshi_topsy", 44.8, (4.85, 21.1, 50.2, 20.2), "#11794c", GBH + "AGB-KYGP-0/3615retro-1.html (photo CC BY-SA 4.0). " + SENSOR + "Sticker 50.2 x 20.2 mm.", False)


def boktai():
    return sensor_pak("boktai", 45, (4.85, 21.9, 50.1, 20.4), "#d2d5d6", GBH + "AGB-U3IP-0/3615retro-1.html (photo CC BY-SA 4.0). " + SENSOR + "Sticker 50.1 x 20.4 mm; the round boss at (29.7, 13.1).", True)


def drill_dozer():
    h = 46
    c = Cart("drill_dozer", 60, h, [(.5, 0, 6.8), (59.5, 0, 6.8), (60, 18.7, .6), (58.7, 18.8, .2), (58.7, h, .9), (1.3, h, .9), (1.3, 18.8, .2), (0, 18.7, .6)], (4.75, 20, 50.5, 21.7), label_r=(1.4, 1.4),
             colour="#ad7656", edge=.9, edge_h=.7, label_depth=0, gloss=.35, grain=.2,
             refs=GBH + "AGB-V49E-0/3615retro-1.html (photo CC BY-SA 4.0). Scaled to 60 mm at the grip: 6 mm round top corners, eight rounded ribs in the top 11.3 mm (1.39 mm apart), sticker 50.5 x 21.7 mm in "
             "a bed 51.3 x 23, the foot's shallow arrow 12.6 mm wide. Depths by eye.")
    g = [1.5 + 1.39 * i for i in range(8)]; d = np.min([np.abs(c.y - v) for v in g], 0); m = np.clip((c.body - .55) / .4, 0, 1)
    c.z -= .5 * np.clip(1 - d / .62, 0, 1) ** 1.5 * m
    agb_body(c, 18.8, h); c.sink(c.rect(4.4, 19.2, 51.3, 22.9, 1.6), .4, .25); c.raise_(c.label_mask(), .08, .06)
    ramp(c, c.poly([(23.9, 43.0, 0), (36.5, 43.0, 0), (30.2, 44.9, .4)]), 42.6, 44.8, .4)
    pebble(c, np.clip(c.body - .8, 0, 1) * (1 - c.rect(4.4, 19.2, 51.3, 22.9, 1.6)), .0042, .10); return c


def warioware_twisted():
    h = 55
    out = mirror([(1.3, h, 1), (1.3, 29.4, .2), (0, 29.1, .6)] + flow([(.5, 21), (1.4, 14.9), (2.4, 11.9), (4.5, 9.0), (6.4, 7.1), (7.6, 5.0), (10, 2.8), (15, 1.1), (22.5, .25), (30, 0)])[:-1])
    c = Cart("warioware_twisted", 60, h, out, (4.7, 29.5, 50.6, 20.9), label_r=(1.3, 1.3), colour="#a09c98", edge=1.6, edge_h=1.2, label_depth=0, gloss=.6, grain=.12,
             refs=GBH + "AGB-RZWE-0/3615retro-1.html (photo CC BY-SA 4.0). Scaled to 60 mm at the grip: sticker 50.6 x 20.9 mm, the arched housing over a hollow front, the shoulders at 7 mm, boss at (30, 25.4), foot arrow. "
             "APPROXIMATE: total height 55 mm (the close-up makes the thick top look taller; the rear photos gave 53 at this width).")
    # The arched housing: a thick bow over a front that lies well below it.
    face = c.poly([(3.0, 28.4, .5), (5.2, 19.6, 4), (8.6, 15.4, 5)] + arc(15, 45, 13.6, 12.9, 15) + [(51.4, 15.4, 5), (54.8, 19.6, 4), (57, 28.4, .5)]); c.sink(face, 1.9, 1.5)
    c.sink(c.rect(-2, 29.2, 64, 40), 1.9, .5); agb_body(c, 29, h)
    c.raise_(c.rect(3.0, 27.4, 54, 1.7, .4), .35, .4)
    hump = c.poly([(6.9, 30), (6.4, 7.1)] + flow([(7.6, 5.0), (10, 2.8), (15, 1.1), (30, 0), (45, 1.1), (50, 2.8), (52.4, 5.0)]) + [(53.6, 7.1), (53.1, 30)]); c.sink(c.cut(1 - hump, c.rect(-2, 28.5, 64, 40)), .9, 2.2)
    c.sink(c.circle(30, 25.4, 2.4), .3, .3); c.raise_(c.circle(30, 25.4, 2.1), .8, 1.7, True)
    c.sink(c.rect(4.2, 29.0, 51.4, 21.9, 1.5), .25, .25); c.raise_(c.label_mask(), .08, .06)
    foot = c.poly([(24.1, 51.4, 0), (36.7, 51.4, 0), (30.2, 53.7, .4)]); ramp(c, foot, 51.0, 53.5, .45); sheen(c, band(c, foot, 52.7, .7, 30.2, 5), .3)
    sheen(c, band(c, c.cut(hump, face), 7.8, 3.4, 30, 15), .16); c_tint = c.union(face, c.cut(np.ones_like(c.z), c.rect(-2, 28.4, 64, 40))); tint(c, c_tint, "#1d1a1a", .42); tint(c, face, "#1d1a1a", .16)
    rim(c, 1.7, .16); return c


# ---- DS, 3DS ----
def card(c, frame, cut):
    """The sunken bed of a DS / 3DS card's sticker, its lower left corner cut off like the sticker's. frame: x, y, right, bottom."""
    x0, y0, x1, y1 = frame; m = c.poly([(x0, y0, 1), (x1, y0, 1), (x1, y1, 1), (x0 + cut, y1, .6), (x0, y1 - cut, .6)]); c.sink(m, .45, .35)
    x, y, w, h = c.label; k = cut - .3; c.raise_(c.poly([(x, y, .8), (x + w, y, .8), (x + w, y + h, .8), (x + k, y + h, .3), (x, y + h - k, .3)]), .08, .06)


def ds():
    c = Cart("ds", 33, 35, [(0, 0, 1.2), (33, 0, 1.2), (33, 32, .1), (32.65, 32.1, .1), (32.65, 35, .9), (.35, 35, 4.4), (.35, 29.9, .1), (0, 29.8, .1)], (2.9, 1.6, 27, 29), label_r=(.8, .8), colour="#3d3c41", edge=.7, edge_h=.5,
             label_depth=0, gloss=.35, grain=.2, refs="https://www.flickr.com/photos/bochalla/16634491227 and /21149307689 (Bryan Ochalla, CC BY-SA 2.0), both warped to 33 x 35 mm: the lower left corner is ROUND (about 3.5 mm) with a "
             "small step above it at 30 mm (it was drawn as a straight cut), a step low on the right at 32 mm, the sticker's bed 28.4 x 30.4 mm with a 3 mm cut corner. The sticker's place is update 208's (the photos: 0.3 mm lower).")
    card(c, (2.2, 1.0, 30.6, 31.4), 3.0); pebble(c, 1 - c.rect(2.2, 1, 28.4, 30.4), .0016, .06); return c


def _3ds():
    c = Cart("3ds", 34, 35, [(0, 0, 1.2), (34, 0, 1.0), (34, 5.0, .9), (32.6, 6.5, .9), (32.6, 31, .1), (32.25, 31.1, .1), (32.25, 35, .9), (.35, 35, 4.4), (.35, 29.7, .1), (0, 29.6, .1)], (2.9, 2.6, 27, 29), label_r=(.8, .8),
             colour="#cdcecd", edge=.7, edge_h=.5, label_depth=0, gloss=.35, grain=.15, refs="https://www.flickr.com/photos/bochalla/33670018833 and /12465250165 (Bryan Ochalla, CC BY-SA 2.0), the first warped: the tab stands out from "
             "the very TOP to 5 mm down with a slanted shoulder (drawn as a small bump at 3.5 - 7 mm before), round lower left corner with its step, the bed starts 2 mm down (sticker from 2.6, was 1.6). Tab width 1.4 - 2 mm: approximate.")
    card(c, (2.2, 2.0, 30.6, 32.2), 3.0); pebble(c, 1 - c.rect(2.2, 2, 28.4, 30.2), .0012, .06); return c


# ---- Switch, Switch 2 ----
SW_REFS = ("cart photos by site members on vgcollect.com (no free licence: looked at only): {}. Measured, scaled to 21 mm wide (they give 31.0 - 31.1 tall): corners about 2 mm, the sticker 17.7 x 24.3 mm from 2.7 mm down with "
           "0.9 mm corners (drawn 18 x 25 from 4 mm before), its bed 18.8 x 25.2, the finger notch 6.8 mm wide joined to the bed's top, the sunken arrow at the foot. There is no ridge across the top.")


def switch_card(id, colour, refs, arrow):
    c = Cart(id, 21, 31, [(0, 0, 2.7), (21, 0, 2.7), (21, 31, 3.0), (0, 31, 3.0)], (1.65, 2.7, 17.7, 24.3), label_r=(1.1, 1.1), colour=colour, edge=.7, edge_h=.5, label_depth=0, gloss=.4, grain=.15, refs=refs)
    c.sink(c.union(c.rect(1.1, 2.35, 18.8, 25.2, 1.2), c.rect(7.1, 1.5, 6.8, 1.4, .25)), .4, .22); c.sink(c.rect(7.1, 1.5, 6.8, .85, .2), .25, .15); c.raise_(c.label_mask(), .08, .06)
    m = tri(c, 8.4, 12.4, 28.45, 29.95, .22, .15, .12); tint(c, m, "#000000", arrow); pebble(c, 1 - c.rect(1.1, 1.5, 18.8, 26), .0012, .05); return c


def switch(): return switch_card("switch", "#2c2d31", SW_REFS.format("items 214297, 133725, 171091"), .35)


def switch2(): return switch_card("switch2", "#cb2d1e", SW_REFS.format("items 287595, 292368, 293669") + " The indent that keeps it out of a first Switch is on the back.", .12)


def switch2_key(): return switch_card("switch2_key", "#cb2d1e", SW_REFS.format("items 287313, 283288, 290458") + " Same card as switch2; the key mark is PRINTED on the sticker's red band.", .12)


# ---- Pokemon mini ----
def pokemini():
    w, h = 26, 24; top = arc(1.6, 24.4, .75, 0, 11); foot = arc(24.2, 1.8, 21.9, h, 15)
    out = [(0, 1.1, 1.5)] + top + [(26, 1.1, 1.5), (26, 7.1, .8), (25.5, 8.0, .5), (25.5, 9.1, .15), (25.1, 9.3, .1), (25.1, 10.6, .1), (25.5, 10.8, .15), (25.5, 18.6, 1.5), (26, 20.2, .8), (25.9, 21.4, .9)] + foot + [(.1, 21.4, .9), (0, 20.2, .8), (.5, 18.6, 1.5), (.5, 8.0, .5), (0, 7.1, .8)]
    c = Cart("pokemini", w, h, out, (1.9, 8.1, 22.1, 10.9), label_r=(1.0, 3.6), colour="#a4a9af", edge=.8, edge_h=.6, label_depth=0, gloss=.75, grain=.1,
             refs="https://www.pokemon-mini.net/disassembly/ (photo card.jpg, no licence given: looked at only). Measured proportions: 1.08 times as wide as tall, clear plastic, bowed top and foot, a grip housing in the top 7.3 mm with "
             "a thumb bow, the sticker below it (its real lower edge is bowed 2.2 mm), a small notch on the right, foot arrow. APPROXIMATE: the size itself (26 mm wide kept; no ruler found).")
    house = c.poly([(-1, -1), (27, -1), (27, 7.5), (-1, 7.5)]); c.sink(1 - house, .7, .7)
    c.sink(c.cut(c.rect(1.9, 1.7, 22.2, 4.4, .8), c.poly(arc(5.2, 20.0, 6.0, 4.05) + [(20, 7), (5.2, 7)])), .12, .25)
    u = np.clip(1 - ((c.x - 12.6) / 7.4) ** 2, 0, 1); yo = 6.05 - 1.95 * u; m = np.clip((c.y - yo) / .35, 0, 1) * np.clip((7.0 - c.y) / 1.8, 0, 1) * (c.y > yo); c.z -= .9 * m * np.minimum(1, u * 3)
    x0, x1 = 1.35, 24.65; bed = c.poly([(x0, 7.75, 1.1), (x1, 7.75, 1.1), (x1, 17.6, .8)] + arc(x1 - .5, x0 + .5, 17.9, 20.2, 15) + [(x0, 17.6, .8)]); c.sink(bed, .3, .2); c.raise_(c.label_mask(), .08, .06)
    tri(c, 11.1, 14.6, 21.9, 23.5, .22, .2, .12); rim(c, .9, .18); sheen(c, band(c, np.clip(c.body / .6, 0, 1), 1.5, .45, 13, 9), .25)
    return c


# ---- the big ones: Game Boy Camera, e-Reader ----
def gb_camera():
    w, h = 57, 110; ball = [(28.3 - 16.7 * np.sin(a), 16.7 - 16.7 * np.cos(a)) for a in np.radians(np.linspace(130, -130, 41))]
    out = [(0, 30.6, 1.2), (1.6, 29.5, 1), (6.2, 27.4, .8)] + ball + [(50.6, 27.4, .8), (55.4, 29.5, 1), (57, 30.6, 1.2), (57, h, 1.4), (0, h, 1.4), (0, 46.3, .3), (.5, 46.2, .1), (.5, 42.4, .1), (0, 42.3, .3)]
    c = Cart("gb_camera", w, h, out, (11.2, 29.9, 33.5, 9.2), label_r=(1.2, 1.2), colour="#343e58", edge=1.0, edge_h=.7, label_depth=0, gloss=.5, grain=.12,
             refs="https://www.computinghistory.org.uk/det/71551/Game-Boy-Camera/ (museum photo, no free licence: looked at only), warped to 57 mm wide; Flickr uberlab/2315199922 and razor512/52052615852 for the parts. Measured: ball 33.4 mm "
             "across at the top, its pale face 26 mm, the lens well 10 mm, body 83 mm tall from 27.4 mm down (drawn with a flat blue tower and a 65 mm body before), the sticker is the SMALL plate 33.5 x 9.2 mm under the ball (drawn 47 x 30 "
             "lower down before), two shallow channels, an empty panel 50.6 x 15.6 mm low down, the notch at the left. Depths by eye. The front is navy on this one; its red shows only at the plate and the back half.")
    b = c.circle(28.3, 16.7, 16.7); d = np.hypot(c.x - 28.3, c.y - 16.7); c.z += np.where(d < 16.7, 5.5 * np.sqrt(np.clip(1 - (d / 17.2) ** 2, 0, 1)) - 1.4, 0) * np.clip((27.6 - c.y) / .4, 0, 1)
    face = c.both(c.circle(28.2, 13.2, 13.1), c.rect(0, -1, 57, 28.1)); c.sink(c.cut(c.circle(28.2, 13.2, 13.4), c.circle(28.2, 13.2, 13.1)), .3, .1); tint(c, face, "#aebed3")
    fd = np.hypot(c.x - 28.2, c.y - 13.2); c.z += face * (-np.where(d < 16.7, 5.5 * np.sqrt(np.clip(1 - (d / 17.2) ** 2, 0, 1)), 0) + 4.4 * np.sqrt(np.clip(1 - (fd / 17) ** 2, 0, 1)) + .6)
    c.sink(c.circle(28.1, 14.4, 5.0), 2.2, 1.7); tint(c, c.circle(28.1, 14.4, 3.7), "#0c0d11"); c.sink(c.circle(28.1, 14.4, 3.7), .6, .4); c.sink(c.circle(28.1, 14.4, 2.2), .5, .5); sheen(c, np.exp(-((c.x - 27.3) ** 2 + (c.y - 13.4) ** 2) / .5).astype(np.float32), .5)
    c.sink(c.poly([(17.6, 14.4, .2), (20.4, 12.9, .3), (20.4, 15.9, .3)]), .35, .12)
    blk = c.poly([(9.8, 28.2, 1.2), (46.8, 28.2, 1.2), (47.3, 40.2, 1.2), (9.3, 40.2, 1.2)]); c.raise_(blk, 1.6, 1.0); c.sink(c.rect(10.8, 29.5, 34.3, 10, 1.4), .3, .2); c.raise_(c.label_mask(), .08, .06)
    c.sink(c.rect(-1, 41.6, 60, 70), .5, .5)
    for x in (10.4, 42.2): c.sink(c.rect(x, 42.5, 3.7, 58, .2), .22, .3)
    pl = c.rect(3.1, 74.6, 50.6, 15.6, .9); c.sink(pl, .25, .25); c.sink(c.rect(-1, 99.6, 60, 20), .3, .5)
    n = c.rect(-1, 42.3, 4.9, 4.0, .2); c.sink(n, 1.4, .25); tint(c, n, "#000000", .35)
    pebble(c, 1 - np.clip(c.union(b, blk, pl), 0, 1), .003); sheen(c, band(c, c.cut(b, face), 6, 5, 14, 5), .22); return c


def ereader():
    w, h = 92, 94.5
    left = [(17.4, h, 1), (17.4, 72.4, .2), (15.2, 72.2, .6), (15.2, 38, 5), (12.4, 27.6, 5), (.7, 24.4, 3), (0, 3.6, 3)]
    out = left + arc(3, 89, 2.8, 0, 21) + [(92 - x, y, r) for x, y, r in reversed(left)]
    c = Cart("ereader", w, h, out, (32.5, 33, 27, 17), label_r=(1.2, 1.2), colour="#2e3044", edge=2.2, edge_h=1.7, label_depth=0, gloss=.5, grain=.12,
             refs="https://www.ifixit.com/Guide/Disassembly+of+the+Nintendo+E-Reader/229523 (photos CC BY-NC-SA; shell from inside and from behind) and https://www.computinghistory.org.uk/det/57147 (museum photo, looked at only): the Japanese Card "
             "e-Reader AGB-010. Measured against its 57.2 mm plug: head 92 mm wide and 25 tall, body 61.6, plug 22 mm, 94.5 mm in all (drawn 120 x 72 before), the card slot bowing round the round lamp housing, the raised block with a SMALL plate. "
             "APPROXIMATE: block and plate places (only a slanted photo), depths; the American AGB-014 was not seen from the front.")
    c.sink(c.rect(-2, 27, 96, 80), 1.6, 3.5)
    dome = c.ellipse(46, 11.5, 23.5, 12.5); dd = np.clip(1 - ((c.x - 46) / 23.5) ** 2 - ((c.y - 11.5) / 12.5) ** 2, 0, 1); c.z += 3.0 * np.sqrt(dd)
    xs = np.linspace(0, 92, 61); bow = 11.2 + 7.4 * np.clip(1 - ((xs - 46) / 24.5) ** 2, 0, 1) ** .6; sl = c.curve(list(zip(xs, bow)), 1.7); sl = c.both(sl, c.rect(2.2, 0, 87.6, 40)); c.sink(sl, 3.0, .35); tint(c, sl, "#050506", .75)
    c.raise_(c.poly([(30.2, 19, 3), (61.8, 19, 3), (62.6, 57.5, 3), (29.4, 57.5, 3)]) * (c.y > 20), 2.0, 1.8)
    pl = c.rect(31.9, 32.4, 28.2, 18.2, 1.5); c.sink(pl, .35, .25); c.raise_(c.label_mask(), .08, .06)
    c.sink(c.rect(-2, 72.3, 96, 30), 1.2, .5); c.raise_(c.circle(46, 82, 1.1), .3, .5, True)
    t = lambda o: c.poly([(43.1 + 1.8 * o, 8.4 - .7 * o, .5), (48.9 - 1.8 * o, 8.4 - .7 * o, .5), (46, 3.6 + 1.3 * o, .5)]); c.sink(c.cut(t(0), t(.3)), .4, .12)
    pebble(c, 1 - pl, .003, .16); sheen(c, band(c, c.cut(dome, sl), 5.4, 2.6, 40, 13), .16); return c


ALL = [gb, gba, gbc, gbc_dual, np_gb, kirby_tilt, pokemon_pinball, warioware_twisted, boktai, drill_dozer, yoshi_topsy,
       ds, _3ds, switch, switch2, switch2_key, pokemini, gb_camera, ereader]


def carts():
    # (A preview of a few builds only those.)
    want = sys.argv[3:] if sys.argv[1:2] == ["--preview"] else []
    return [f() for f in ALL if not want or f.__name__.lstrip("_") in want]
