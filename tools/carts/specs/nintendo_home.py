"""Nintendo's home consoles: NES, Famicom, Famicom Disk System, SNES (North America), Super Famicom / SNES PAL, SF Memory, N64, 64DD - and the Virtual Boy.

Measured on photographs straightened with cv2.findHomography on a known size (each refs= says which); no photograph is in the pictures.
"""
import cv2
import numpy as np
from relief import Cart, _smooth


# ---- helpers of this family ----
def _inside(c, m):
    """c.sd, but the picture's border does not count as an edge: for shapes that run off the cartridge (an open recess, a panel top to foot)."""
    f, p = 3, 270; b = (cv2.resize(m, None, fx=f, fy=f, interpolation=cv2.INTER_LINEAR) > 0.5).astype(np.uint8); b = cv2.copyMakeBorder(b, p, p, p, p, cv2.BORDER_REPLICATE)
    d = np.maximum(0, cv2.distanceTransform(b, cv2.DIST_L2, cv2.DIST_MASK_PRECISE)[p:-p, p:-p] - 0.5)
    return cv2.resize(d, (c.W, c.H), interpolation=cv2.INTER_AREA) / (c.k * f)


def _step(c, m, h, bevel=0.6, round_=False):
    """Lift (h > 0) or sink a shape that runs off the cartridge."""
    t = np.clip(_inside(c, m) / bevel, 0, 1); c.z += h * (np.sqrt(np.clip(1 - (1 - t) ** 2, 0, 1)) if round_ else _smooth(t))


def _flank(c, face, wide, deep):
    """Everything outside the front face falls away evenly: deep mm over wide mm (the Famicom cassette's slanted sides)."""
    c.z -= deep * np.clip(_inside(c, 1 - face) / wide, 0, 1)


def _roll(c, wide, deep):
    """The left and right sides roll away over the last wide mm."""
    d = np.clip(np.minimum(c.x, c.w - c.x) / wide, 0, 1); c.z -= deep * (1 - np.sqrt(np.clip(1 - (1 - d) ** 2, 0, 1)))


def _pill(c, x, y, w, h): return c.rect(x, y, w, h, h / 2)


# ---- SNES, North America ----
def snes_na():
    w, h, a, b, t = 135.85, 87.7, 21.4, 114.45, 3.3       # a, b: the middle block's sides; t: the wings start this far down
    c = Cart("snes_na", w, h, [(a, 0, 1.6), (b, 0, 1.6), (b, t, .1), (w, t, 1.6), (w, 87.4, 1.6), (b, 87.4, .1), (b, h, 1.4), (a, h, 1.4), (a, 87.4, .1), (0, 87.4, 1.6), (0, t, 1.6), (a, t, .1)],
             (26.675, 0, 82.5, 38), label_r=(0, 2.4), label_fold=7, label_top_open=True, label_depth=.45, label_gap=.75, colour="#a09fa6", edge=1.1, edge_h=.8, gloss=.45, grain=1.0,
             refs="Flickr photo ids 29931877431 [public domain mark] (Uniracers, straight on, the later shell drawn here), 3345497939 [CC BY-NC-ND] (Pilotwings, a scan of the early shell with the long slot), 33533796993 [CC BY-SA] (same later "
                  "shell in clear red). Measured: middle block 21.4-114.4 mm, wings 3.3 mm lower, 5 grooves at 16.7/30.7/45/59.4/73.5 mm, sticker bed to 38.6 mm, the lower recess "
                  "25.7-110.5 mm from 52.8 mm down with its deeper middle 55-81 mm, screws. Approximate: the depths.")
    _step(c, c.rect(a, -2, b - a, h + 4), 1.7, 1.0, True)
    for y in (16.7, 30.7, 45.0, 59.4, 73.5):
        for x in (-1, b + .2): c.sink(c.rect(x, y - .28, a + .8, .56), .7, .22)
    # The recess below the sticker, open at the foot; its middle is deeper still and runs up to the floor.
    _step(c, c.rect(25.9, 52.8, 84.2, 60, 2.8), -1.7, .9, True)
    mid = c.rect(55, 51, 26, 24.6); fade = np.clip((75.6 - c.y) / 10, 0, 1); fade = _smooth(fade)
    inside = c.both(mid, c.rect(25.9, 53.4, 84.2, 60, 2.8)); side = np.clip(np.minimum(c.x - 55, (81 - c.x) / 1.6) / .5, 0, 1)
    c.z -= inside * side * fade * 1.0
    for x in (12.1, 123.75): c.screw(x, 80.8, 3.7, hole=4.8, deep=1.0)
    return c


# ---- Super Famicom / SNES PAL, and the white SF Memory cassette (the same mould) ----
def _sfc(id, colour, refs, soft=1.0):
    """soft: how deep the cuts are drawn (white plastic throws light back into them, so their shadows are paler)."""
    w, h = 127, 86
    c = Cart(id, w, h, [(0, 0, 2.4), (w, 0, 2.4), (w, h, 1.8), (0, h, 1.8)], (10.9, 4.3, 105.2, 36.2), label_r=(4, 4), label_depth=.35, label_gap=.45,
             colour=colour, edge=1.3, edge_h=.9 * soft, gloss=.35, grain=.9 * soft, refs=refs)
    _roll(c, 3.6, 1.3)
    for x in (20.6, 106.4): c.sink(c.rect(x - .28, -2, .56, h + 4), .7 * soft, .22)
    # Five grips cut into each shoulder.
    for i in range(5):
        for x in (-1, w - 3.7): c.sink(c.rect(x, 5.7 + 3.98 * i, 4.7, 1.55, .4), .75 * soft, .5)
    # The long slot: a soft funnel, ribs lying in its floor, the middle third deeper.
    c.sink(_pill(c, 26.6, 51.6, 73.6, 8.2), .8 * soft, 1.4); floor = _pill(c, 28, 53, 70.8, 5.4); c.sink(floor, .9 * soft, .5)
    c.z -= c.both(floor, c.rect(50.6, 50, 25.8, 12)) * np.clip(np.minimum(c.x - 50.6, 76.4 - c.x) / .7, 0, 1) * .5 * soft
    for i in range(5): c.sink(c.both(floor, c.rect(27, 53.62 + .93 * i, 73, .34)), .28 * soft, .15)
    for x in (7.6, 119.4): c.screw(x, 79.3, 3.8, hole=4.8, deep=1.1)
    return c


def sfc():
    return _sfc("sfc", "#a9a7ad", "Flickr photo ids 32861213514 [CC BY-SA] (Seiken Densetsu 3), 19220552473 [CC BY-SA] (Mother 2), 9365598124 [CC BY-SA]; proportions from gamespark.jp/article/2025/10/29/158891.html "
                "(SF Memory cassette, straight on, looked at only). Measured: 127 x 86 (ConsoleMods' 127; the photo's 1.46 rules out 130 x 86), sticker recess 10.4-116.1 x 3.8-40.9 mm, seams at 20.5 and "
                "106.3 mm, five grips each side, the slot 28-98.7 x 53-58.4 mm in three parts, screws. The PAL cartridge is the same mould (8842465206 [CC BY-NC-SA]). Approximate: the depths.")


def np_sfc():
    return _sfc("np_sfc", "#ecebe8", "gamespark.jp/article/2025/10/29/158891.html, picture 1049786 (the white cassette straight on; all rights reserved, looked at and measured only). Everything measured on it as for sfc. "
                "Approximate: the depths.", soft=.6)


# ---- Nintendo 64 ----
def n64():
    w, h, R = 116, 76.6, 162.0
    arc = lambda x: R - np.sqrt(R * R - (x - 58) ** 2)
    top = [(0, arc(1.2), 3.6)] + [(x, arc(x)) for x in np.linspace(9, 107, 99)] + [(w, arc(1.2), 3.6)]
    c = Cart("n64", w, h, top + [(w - .9, h, 2.2), (.9, h, 2.2)], (29.4, 6.5, 57.2, 63.3), label_r=(4, 4), label_arc=2 * R, label_depth=.3, label_gap=.55, colour="#8c8d92",
             edge=.9, edge_h=.5, gloss=.5, grain=.8,
             refs="Flickr photo ids 53689945445 [CC0] (Zelda), 16348491762 [CC BY-SA] (Harvest Moon), 7635296808 [CC BY] (Paper Mario), 275568205 [CC BY] (four paks). Measured on the three straightened views: "
                  "the top is one arch of about 162 mm radius (10 mm lower at the ends, not 6.5), seams at 22.5 and 93.5 mm, sticker 57 x 63 mm, the guide recesses low on each side "
                  "(from 52-55 mm down, 8 mm wide). Approximate: the depths, the sides' rounding.")
    # The sides roll away.
    side = np.minimum(c.x, w - c.x); _roll(c, 7.5, 2.6)
    d = np.clip((R - np.hypot(c.x - 58, c.y - R)) / 3, 0, 1); c.z -= 1.2 * (1 - np.sqrt(1 - (1 - d) ** 2))   # the arch's own edge
    for x in (22.5, 93.5): c.sink(c.rect(x - .38, -2, .76, h + 4), 1.1, .25)
    # The guide recesses: their upper edge starts at nothing at the side and curves down into a step.
    left = [(-9, 51.3), (0, 52.2), (3.6, 53.2), (6.6, 54.5, 2.6), (8.2, 57.8, 2.2), (8.2, 90), (-9, 90)]
    for pts in (left, [(w - p[0], *p[1:]) for p in left][::-1]):
        m = c.poly(pts); d = cv2.GaussianBlur(_inside(c, m), (0, 0), .12 * c.k); c.z -= _smooth(d / .8) * .8 * np.clip(side / 3.2, 0.12, 1)
    return c


# ---- NES ----
def nes():
    w, h = 120, 134
    c = Cart("nes", w, h, [(0, 0, 1.2), (4.4, 0, .5), (4.8, 1.4, .3), (10.6, 1.4, .3), (11, 0, .5), (109, 0, .5), (109.4, 1.4, .3), (115.2, 1.4, .3), (115.6, 0, .5), (w, 0, 1.2),
                           (w, 109.2, 1), (113.3, 109.2, .4), (113.3, h, 1), (6.9, h, 1), (6.9, 109.2, .4), (0, 109.2, 1)],
             (48.7, 0, 55, 91), label_r=(0, 1.5), label_fold=7, label_top_open=True, label_depth=.28, label_gap=.4, colour="#858587", edge=1.0, edge_h=.8, gloss=.5, grain=.8,
             refs="Flickr photo ids 8871189454 [CC BY-NC-SA] (Bugs Bunny Blowout), 1377524324 [CC BY] (Super Mario Bros. 3), 28034247443 [CC BY-SA] (American Gladiators); the 55 mm sticker with 7 mm over the top from ConsoleMods. "
                  "Measured on the two straightened views: the grip column 18.6-44.7 mm, its ribs 4.95 mm apart from 21.7 to 121 mm, the finger dent down to 17.5 mm, sticker to 91-92 mm, the moulded "
                  "arrow 54.4-65.6 x 99-108 mm, the top's two notches, the narrower foot. Approximate: the depths.")
    # The grip column: a little lower than the face, ribs across it, the finger dent at the top.
    a, b = 18.6, 44.75
    _step(c, c.rect(a, -3, b - a, h + 6), -.35, .25)
    ribs = lambda x, y, wide, n, much: c.raise_(c.union(*[c.rect(x, y + 4.95 * i, wide, 2.6, .15) for i in range(n)]), much, .28)
    ribs(a + .75, 21.7, b - a - 1.5, 21, .3)
    dent = c.rect(a + .6, -4, b - a - 1.0, 21.5, .6); _step(c, dent, -1.6, .5)
    ribs(a + 1.5, 1.9, b - a - 2.8, 3, .26)
    c.sink(c.poly([(54.3, 99), (65.7, 99), (60, 108.2)]), .3, .25)
    return c


# ---- Famicom ----
def famicom():
    w, h = 108, 71
    c = Cart("famicom", w, h, [(0, 0, 2.4), (w, 0, 2.4), (w, 61.8, 1.2), (100.9, 61.8, .3), (100.9, h, .9), (7.1, h, .9), (7.1, 61.8, .3), (0, 61.8, 1.2)],
             (7.7, 5.3, 92.6, 46.8), label_r=(1.4, 1.4), label_depth=.3, label_gap=.5, colour="#d8d5ce", edge=1.0, edge_h=.6, gloss=.7, grain=.35,
             refs="Flickr photo ids 35967380924 [CC BY-SA] (Onyanko Town), 32691125464 [CC BY-SA] (Final Fantasy), 7804461296 [CC BY-SA] (Banana), 24417246540 [CC BY-SA] (Jaleco's own shell, for the outline). Measured: the raised face "
                  "3.6 mm in from the sides, slanting away to the sides and under the shoulders, the plug's face as wide as the sticker, the step at 61-62 mm. The sticker is 92.6 x 46.8 mm at the photographs' "
                  "proportions (ConsoleMods' 90 x 45.5 does not fill the face of a 108 mm shell); that and the depths are approximate. Shell colours vary by game.")
    face = c.poly([(3.7, 1.0, 1.6), (104.3, 1.0, 1.6), (104.3, 58.4, .8), (100.9, 58.4, .2), (100.9, h + 9), (7.1, h + 9), (7.1, 58.4, .2), (3.7, 58.4, .8)])
    _flank(c, face, 3.8, 2.1)
    # A fine raised rim round the sticker's bed.
    c.raise_(c.cut(c.label_mask(1.3), c.label_mask(.45)), .12, .3)
    return c


# ---- Famicom Disk System ----
def fds():
    w, h = 71, 76
    c = Cart("fds", w, h, [(0, 0, 1), (8, 0, .5), (9.2, 1.4, .5), (27.6, 1.4, .5), (28.9, 0, .5), (42, 0, .5), (43.3, 1.4, .5), (61.8, 1.4, .5), (63, 0, .5), (w, 0, 1), (w, h, 1), (0, h, 1)],
             (10.1, 48.1, 48.7, 18.6), label_r=(1.4, 1.4), label_depth=.2, label_gap=.3, colour="#e6a02c", edge=.7, edge_h=.5, gloss=.55, grain=.3, px=1000,
             refs="Flickr photo ids 6538065139 [CC BY-SA] (Ice Climber, nearly straight on), 8164638336 [CC BY-SA] (Otocky), 5411048352 [CC BY-SA]. Measured on the straightened view (71 x 76 mm taken as given): sticker, head window, "
                  "hub, the tongue round them, write-protect hole and tab, the four side catches, the handling marks, the panel along the foot (the real one has the maker's name cut into it: left empty). "
                  "Approximate: the depths.")
    t = np.linspace(0, np.pi, 61); tongue = c._fill([(22.8, -9), (47.9, -9)] + [(35.35 + 12.55 * np.cos(a), 33.5 + 12.55 * np.sin(a)) for a in t]); _step(c, tongue, -.35, .45)
    win = c.rect(32.2, 2.9, 6.7, 23.2, .3); c.sink(win, 1.2, .25); c.colour_(win, "#16130f")
    hole = c.circle(35.7, 34.4, 7.5); c.sink(hole, 1.0, .25); c.colour_(hole, "#16130f")
    disc = c.circle(35.7, 34.4, 6.5); c.colour_(disc, "#e2e4e6"); c.raise_(disc, .5, .2)
    c.raise_(c.cut(c.circle(35.7, 34.4, 3.1), c.circle(35.7, 34.4, 2.4)), .3, .25)
    hub = c.circle(35.7, 34.4, 2.35); c.sink(hub, .8, .3); c.colour_(hub, "#7e7c86")
    for x, y, dark in ((33.0, 32.2, 0), (39.5, 33.6, 0), (34.7, 37.9, 0), (37.0, 38.8, 1)):
        o = c.circle(x, y, .62 if dark else .45); c.sink(o, .3, .15); c.colour_(o, "#16130f" if dark else "#a9abb0")
    c.sink(c.rect(1.3, 3.8, 4.6, 5.7, .2), 1.8, .3); c.darken(c.rect(1.7, 4.4, 3.8, 5, .2), .45)
    slit = c.cut(c.rect(65.5, 4.0, 4.6, 7.4, .2), c.rect(66.15, 2.0, 3.3, 8.7, .1)); c.sink(slit, 1.2, .15); c.darken(slit, .55)
    for x, y, a, b in ((-1, 12, 6.4, 4.5), (65.7, 12.4, 6.4, 4.3), (-1, 62.2, 9.1, 4.4), (62.9, 62.2, 9.1, 4.4)): _step(c, c.rect(x, y, a, b, .3), -.5, .3)
    # Handling marks: arrow with a frame, two crosses over two little disks.
    c.raise_(c.union(c.curve([(9.6, 7.0), (8.3, 7.0), (8.3, 10.6), (13.7, 10.6), (13.7, 7.0), (12.4, 7.0)], .5), c.curve([(9.6, 7.0), (9.6, 6.1), (8.1, 6.1), (11, 4.2), (13.9, 6.1), (12.4, 6.1), (12.4, 7.0)], .5)), .22, .2)
    for x in (27.7, 43.2):
        c.raise_(c.union(c.line(x - 3.0, 6.4, x + 3.0, 10.4, .55), c.line(x - 3.0, 10.4, x + 3.0, 6.4, .55)), .25, .25)
        c.raise_(c.cut(c.rect(x - 3, 17.1, 6, 6.6, .1), c.rect(x - 2.6, 17.5, 5.2, 5.8)), .2, .15); c.raise_(c.circle(x, 20.8, .7), .25, .3)
    c.sink(c.rect(5.0, 68.3, 62, 7.0, (3.2, 3.2, 1.4, 1.4)), .5, .4)
    return c


# ---- 64DD ----
def dd():
    w, h = 101, 103
    c = Cart("64dd", w, h, [(0, 0, 3), (59.2, 0, .8), (60.6, 1.5, .5), (97.4, 1.5, .3), (97.8, 0, .4), (w, 0, 2.6), (w, h, 3.4), (0, h, 3.4)],
             (21.6, 37.5, 58.4, 34.7), label_r=(3.4, 3.6), label_arc=190, label_depth=.35, label_gap=.45, colour="#918d8a", edge=1.6, edge_h=1.0, gloss=.35, grain=.8,
             refs="Flickr photo ids 11390992863 [CC BY-NC-ND] (Doshin the Giant, wda-fr.org). One photograph, straightened on the shell's 101 x 103 mm (that size itself is not confirmed). Measured on it: the dished middle with "
                  "two horseshoe-ended tongues, sticker with its arched top, moulded arrow, four dimples, the shutter's opening in the top edge. Approximate: the depths.")
    # The middle is dished between the two side strips; two horseshoe-ended tongues come back up to their height at the top and the foot.
    d = np.clip(np.minimum(c.x - 9.7, 91.4 - c.x) / 4.5, 0, 1); dish = 1 - (1 - d) ** 2; cx = 50.1
    def up(y_out, y_in, top):
        """1 on the tongue, falling to 0 over its ramp."""
        def tongue(half, y):
            s = 1 if top else -1; far = -30 if top else h + 30
            return c._fill([(cx - half, far)] + [(cx - half * np.cos(a), y - half * s + s * half * np.sin(a)) for a in np.linspace(0, np.pi, 61)] + [(cx + half, far)])
        o, i = _inside(c, tongue(15.1, y_out)), _inside(c, 1 - tongue(9.35, y_in)); t = np.where(o > 0, o / np.maximum(o + i, 1e-3), 0)
        return cv2.GaussianBlur(t.astype(np.float32), (0, 0), .14 * c.k)
    c.z -= 1.6 * dish * (1 - up(34.9, 28.5, True)) * (1 - up(74.6, 81.0, False))
    c.sink(c.poly([(44, 9.4), (56.2, 9.4), (50.1, 5.8)]), .4, .25)
    for x in (43.6, 47.2, 50.7, 54.2): c.sink(c.circle(x, 97.4, .9), .5, .6, True)
    return c


# ---- Virtual Boy ----
def vb():
    w, h, cap = 75.8, 73.74, 61.4
    c = Cart("vb", w, h, [(0, 0, 4.6), (w, 0, 4.6), (w, h, 3.8), (0, h, 3.8)], (11.9, 6.2, 52, 42), label_r=(1.2, 1.2), label_depth=.3, label_gap=.45, colour="#8a8b90",
             edge=1.7, edge_h=1.1, gloss=.35, grain=.5,
             refs="Flickr photo id 461584217 [CC BY-NC-SA] (six cassettes; straightened on the measured 52 x 42 mm sticker) and mariowiki.com/File:Virtual_Boy-VBWL_Cartridge.png (upper part, licence not checked, looked at only). "
                  "Measured: grey plastic (it was drawn black), round upper corners, bevelled edge, the double line 7.6 / 9.2 mm in from each side, the black dust cap over the lower 12 mm. "
                  "Approximate: the depths, the lines' lower end (hidden by the cap).")
    # The middle stands a little higher than the guide strips at the sides, a fine rail between them.
    _step(c, c.rect(9.2, 2.6, w - 18.4, cap - 3, .3), .28, .3)
    for x in (7.6, w - 7.6): _step(c, c.rect(x - .3, 2.6, .6, cap - 3, .2), -.4, .2)
    m = c.rect(-3, cap, w + 6, 40); _step(c, m, .9, .9, True); c.colour_(c.rect(-3, cap + .1, w + 6, 40), "#2a2b31")
    return c


def carts(): return [snes_na(), n64(), nes(), sfc(), famicom(), np_sfc(), vb(), fds(), dd()]
