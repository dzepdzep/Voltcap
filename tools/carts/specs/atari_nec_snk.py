"""Atari 2600 / 5200 / 7800 / Lynx / Jaguar, PC Engine, Neo Geo (AES, MVS, Pocket), WonderSwan.

Measured on photographs made straight with the known size (four corners -> mm). Nothing moulded with a maker's name is drawn: the empty panel
is there, its rectangle is in the refs. The refs say what was only judged by eye.
"""
import cv2
import numpy as np
from relief import Cart

FLICKR = "https://www.flickr.com/photo.gne?id="


def leather(c, m, amp=0.05, size=0.22, seed=3):
    """The pebbled skin of the Atari shells: small soft bumps, only inside the shape m."""
    n = np.random.default_rng(seed).normal(0, 1, c.z.shape).astype(np.float32)
    n = cv2.GaussianBlur(n, (0, 0), size * c.k * 0.6) - cv2.GaussianBlur(n, (0, 0), size * c.k * 1.6)
    c.z += amp * n / (n.std() + 1e-6) * cv2.GaussianBlur(m, (0, 0), 0.3 * c.k) * m


def pads(c, x, y, w, h, n, colour, duty=0.72, metal=0.8):
    """Contact pads in a colour of their own (relief.pads is always bright gold)."""
    s = w / n; m = c.union(*[c.rect(x + s * i + s * (1 - duty) / 2, y, s * duty, h, 0.1) for i in range(n)])
    c.raise_(m, 0.04, 0.1); c.colour_(m, colour, metal=metal)


def grooves(c, x, y0, w, pitch, n, width, deep):
    """n thin lying grooves, the first one's middle at y0."""
    c.sink(c.union(*[c.rect(x, y0 + pitch * i - width / 2, w, width, width * .3) for i in range(n)]), deep, width * .45)


def hucard():
    c = Cart("hucard", 53, 84, [(0, 0, 1.4), (53, 0, 1.4), (53, 84, 3.4), (0, 84, 3.4)], (2.2, 27.7, 48.6, 49.3), label_r=(.15, .15),
             colour="#eeeef0", edge=.7, edge_h=.45, label_depth=0, gloss=.55, grain=.15,
             refs=FLICKR + "29530336091 , " + FLICKR + "35631062881 , " + FLICKR + "28492262513 (Bryan Ochalla, CC BY-SA 2.0). Measured: black window, "
             "38 pads on the top edge, printed picture, grip arrow, corners. Two moulds exist: black window to 25.5 mm (this one, also the American "
             "TurboChip) or to 33 mm with a lower picture (28492262513). Approximate: depths.")
    win = c.rect(1.2, 1.1, 50.6, 24.5, (.3, .3, 3.2, 3.2)); c.sink(win, .16, .14); c.colour_(win, "#0d0d0f")
    c.colour_(c.rect(1.2, 1.1, 50.6, 4.1, (.3, .3, 0, 0)), "#1d1c1c")
    pads(c, 2.75, 1.5, 47.5, 3.6, 38, "#b58a45", duty=.62)
    grip = c.poly([(19, 80.9, .2), (26.5, 78.6, .4), (34, 80.9, .2), (34, 83.0, .2), (19, 83.0, .2)])
    c.sink(grip, .2, .14); c.raise_(c.both(grip, c.union(*[c.rect(19.3, 79.55 + .62 * i, 14.4, .38, .1) for i in range(6)])), .17, .17, True)
    return c


def _atari(id, w, h, label, bed, refs):
    """The Atari shell of the 2600 and 7800: a pebbled frame round one big sunken sticker."""
    c = Cart(id, w, h, [(0, 0, 1.6), (w, 0, 1.6), (w, h, 2), (0, h, 2)], label, label_r=(1.3, 1.3), colour="#2a2a2b", edge=2.6, edge_h=1.7,
             label_depth=0, gloss=.4, grain=.8, refs=refs)
    b = c.rect(*bed, 1.5); leather(c, c.cut(c.poly(c.outline), b), .013, .15); c.sink(b, .85, .5)
    return c


def atari2600():
    return _atari("atari2600", 82, 98, (5.3, 5.6, 71.4, 87), (4.4, 4.9, 73.2, 89.5),
                  FLICKR + "4354344618 (Sascha Grant, CC BY-NC-ND 2.0, looked at only). Measured: frame, sunken bed, sticker, corners (the silver-label shell; the "
                  "first black / picture-label ones are the same shape). Approximate: bed depth, skin.")


def atari7800():
    return _atari("atari7800", 81, 99, (5.6, 5.1, 69.8, 87.3), (4.9, 4.5, 71.2, 89.8),
                  "https://atariage.com/7800/carts/c_DonkeyKong_front.jpg (scan, no licence stated, looked at only) and " + FLICKR +
                  "37196944355 (Richard Fahey, CC BY-NC-SA 2.0). Measured: height 99 (the 87 mm in CartShells.kt does not fit either picture), bed, sticker.")


def atari2600_activision():
    r = lambda pts: pts + [(81 - x, y, q) for x, y, q in reversed(pts)]
    left = [(.6, 97, 1.4), (.2, 96.2, .6), (.2, 92.3, .4), (1.2, 91.3, .2)] + [p for i in range(6) for p in ((1.0, 91 - i, .1), (1.55, 90.5 - i, .1))] + [(1.2, 84.6, .2), (0, 84, .2), (0, 0, 1)]
    c = Cart("atari2600_activision", 81, 97, r(left), (6.9, 1.7, 67.6, 94.3), label_r=(1.2, .3), colour="#252527", edge=1.4, edge_h=1.0, label_depth=0,
             gloss=.5, grain=.8, refs=FLICKR + "4353728469 (Sascha Grant, CC BY-NC-ND 2.0, looked at only), " + FLICKR + "34692687990 (coruxa, CC BY 2.0). Measured: "
             "sticker (it runs on over the bottom end), side strips, slots, teeth, feet. Approximate: depths.")
    bed = c.rect(6.4, 1.2, 68.2, 97, (1.2, 1.2, 0, 0)); leather(c, c.cut(c.poly(c.outline), bed), .024, .2); c.sink(bed, .45, .35)
    for x in (2.6, 76.6): c.sink(c.rect(x, 39.5, 1.8, 43.2, .8), .8, .3)
    for x in (0, 75.6): c.sink(c.rect(x, 90.9, 5.4, .8, 0), .3, .3)
    return c


def atari5200():
    c = Cart("atari5200", 112, 104, [(0, 4.2, .6), (3.8, 0, .6), (108.2, 0, .6), (112, 4.2, .6), (112, 100, .6), (108.2, 104, .6), (3.8, 104, .6), (0, 100, .6)],
             (13.5, 9.7, 85, 69.4), label_r=(1.8, 1.8), colour="#2f2f31", edge=1.6, edge_h=1.2, label_depth=0, gloss=.4, grain=.8,
             refs="https://atariage.com/5200/carts/c_PacMan_front.jpg (scan, no licence stated, looked at only), " + FLICKR + "37196944355 (Richard Fahey, "
             "CC BY-NC-SA 2.0). Measured: 112 wide x 104 tall (the app had it standing), sloped sides with 15 slots, bevelled frame, sticker. "
             "The moulded maker's mark sits at x 49..65, y 84..101.5 and is left out. Approximate: depths.")
    frame = c.rect(10.4, 7, 91.2, 75.4, .8); face = c.rect(3.5, 3.6, 105, 97.4); leather(c, c.cut(face, frame), .013, .16)
    # Everything outside the flat face falls away; the ribs of the sides stand on that slope.
    c.z += -2.4 * (1 - np.clip(1 - np.maximum.reduce([3.5 - c.x, c.x - 108.5, (3.6 - c.y) * .8, (c.y - 101) * .9, np.zeros_like(c.x)]) / 3.5, 0, 1)) ** 1.0
    slots = []
    for i in range(15):
        y = 6.9 + 6.16 * i
        for x in (-1, 105): slots.append(c.rect(x, y, 8, 2.6, .2))
    c.sink(c.union(*slots), 2.1, .3)
    c.sink(frame, 1.5, 2.4); return c


def lynx():
    c = Cart("lynx", 58, 61, [(0, 0, .8), (58, 0, .8), (58, 61, 3.4), (0, 61, 3.4)], (.8, 13.6, 56.4, 38.6), label_r=(.8, .2), colour="#3c4043", edge=.6,
             edge_h=.4, label_depth=.12, label_gap=.25, gloss=.35, grain=.7,
             refs="https://atariage.com/Lynx/carts/c_HardDrivin_front.jpg , c_ShadowOfTheBeast_front.jpg , c_Basketbrawl_front.jpg (scans, no licence stated, "
             "looked at only), " + FLICKR + "37196944355 (Richard Fahey, CC BY-NC-SA 2.0). Measured: sticker, the contacts below it on this same side, corners. "
             "Approximate: how far the top finger lip curls up.")
    c.z += 1.7 * np.clip(1 - c.y / 3.4, 0, 1) ** 1.6                                       # the lip that curls towards you
    strip = c.rect(1.4, 52.3, 55.4, 5.4, .4); c.sink(strip, .12, .15); c.colour_(strip, "#6d6244", metal=.4)
    pads(c, 1.8, 52.5, 54.6, 5.0, 34, "#a69b78", duty=.7, metal=.5); return c


def jaguar():
    b0, b1 = 2.7, 105.3; r = lambda pts: pts + [(108 - x, y, q) for x, y, q in reversed(pts)]
    c = Cart("jaguar", 108, 88.4, r([(b0, 88.4, 1.2), (b0, 18.5, .8), (6.9, 18.5, .1), (6.9, 17.1, .1), (.9, 17.1, 1), (0, 14, 6), (0, 2.6, 6), (.9, 0, 1.6)]),
             (6.9, 23, 94.2, 43.3), label_r=(2.6, .3), colour="#2b2b2a", edge=1.3, edge_h=.9, label_depth=0, gloss=.5, grain=.6,
             refs=FLICKR + "5583443294 (Stuart B, CC BY-NC 2.0), https://atariage.com/Jaguar/carts/c_AlienVsPredator_front.jpg (scan, no licence "
             "stated, looked at only). Measured: rolled handle, neck, sticker, 19 fine grooves under it. Approximate: how far the handle stands out.")
    whole = c.poly(c.outline); hand = c.both(whole, c.rect(0, 0, 108, 17.1)); leather(c, c.cut(whole, c.rect(6.4, 22.5, 95.2, 70)), .012, .17)
    t = np.clip((c.y - 8.0) / 9.1, -.97, .97); c.z += np.where(c.y < 17.1, 4.6 * np.sqrt(1 - t * t), 0) * (hand > .5)       # the handle: a rolled bar
    c.sink(c.rect(6.9, 16.9, 94.2, 1.7), .9, .3)                                           # the neck
    c.sink(c.rect(6.5, 22.6, 95, 70, (2.9, 2.9, 0, 0)), .55, .35)
    grooves(c, 6.9, 67.6, 94.2, 1.03, 19, .5, .4); return c


def neogeo_aes():
    y0 = 3.7
    c = Cart("neogeo_aes", 190.5, 146, [(0, y0, 3), (26, y0, 6), (43, 0, 8), (147.5, 0, 8), (164.5, y0, 6), (190.5, y0, 3), (190.5, 146, 2.5), (0, 146, 2.5)],
             (49.7, 0, 91.1, 62.8), label_r=(0, 1.8), colour="#323234", edge=2.4, edge_h=1.8, label_depth=0, gloss=.6, grain=.35,
             refs="https://free-images.com/display/neo_geo_aes_cartridge.html (Evan Amos, public domain), " + FLICKR + "37196944355 (Richard Fahey, CC BY-NC-SA 2.0). "
             "Measured: raised middle, sticker running off the top edge, the three ribs and eight lines of the grip. The screws are on the back only. Approximate: depths.")
    # The sticker's bed runs off the top.
    c.sink(c.rect(48.9, -6, 92.7, 69.5, 2.2), .7, .45)
    for x, w in ((-2, 22.7), (23.6, 69.4), (97.4, 69.4), (169.8, 22.7)):
        for i in range(8):                                                                 # stepped bars: a sharp drop, then a slow rise
            y = 114.6 + 3.55 * i; m = c.rect(x, y, w, 3.55); c.z -= m * .6 * np.clip(1 - (c.y - y) / 3.0, 0, 1) ** .8
    c.z -= .8 * np.clip((c.y - 143.3) / 2.7, 0, 1) ** 2; return c


def neogeo_mvs():
    c = Cart("neogeo_mvs", 190, 140, [(0, 0, 3), (190, 0, 3), (190, 140, 3), (0, 140, 3)], (22, 44.2, 146, 23.6), label_r=(1, 1), colour="#1b1b1d", edge=2.2,
             edge_h=1.7, label_depth=0, gloss=1, grain=.08,
             refs=FLICKR + "846917117 (Jared Lindsay, CC BY-NC-ND 2.0, looked at only), " + FLICKR + "15786693928 (htomari, CC BY-SA 2.0), " + FLICKR + "37196944355 (Richard Fahey, "
             "CC BY-NC-SA 2.0). Measured: the vents, the white triangle, the shape (190 x 140, scaled on the AES cartridge beside it). THE REAL FRONT HAS NO "
             "STICKER (it is on the spine): the app's is put on the smooth band between the vents, over the moulded name (x 44..145, y 46..66).")
    v = c.union(*[c.rect(6.8 + 44.7 * g, y - .75, 42.3, 1.5, .3) for y in (16.4, 22, 27.6, 33.2, 38.8, 73, 78.7, 84.4, 90.1, 95.8) for g in range(4)])
    c.sink(v, 1.8, .22); c.darken(v, .75)
    c.colour_(c.poly([(84.6, 118.2), (105.4, 118.2), (95, 134.6)]), "#e9e9e6"); return c


def ngp():
    c = Cart("ngp", 53, 44.7, [(0, 0, 1.6), (53, 0, 1.6), (53, 6.1, .9), (52.4, 6.3, .2), (52.4, 35, .2), (53, 35.3, .3), (53, 44.7, .6), (0, 44.7, .6), (0, 35.3, .3), (.6, 35, .2), (.6, 6.3, .2), (0, 6.1, .9)],
             (5.6, 10.2, 41.8, 22.4), label_r=(1, 1), colour="#3b3c43", edge=.8, edge_h=.6, label_depth=0, gloss=.35, grain=.55,
             refs=FLICKR + "6448498053 (Andrea Clayton Vail, CC BY-ND 2.0, looked at only), " + FLICKR + "4465466637 (vonguard, CC BY-SA 2.0), " + FLICKR + "18713633 (Dani Armengol Garreta, CC BY 2.0: size, beside a "
             "Game Gear cartridge and the console: about 53 x 44.7, not 47 x 40). Measured: top bar, seven grooves, bed, foot with two sunken panels and the arrow. "
             "Moulded names (left out) sit in x 4.6..19.4 and 33.6..48.4, y 37.6..42.5. Approximate: depths.")
    bar = c.rect(-2, -2, 57, 8.0); c.raise_(bar, .9, .5)
    c.z -= 1.1 * np.clip(1 - c.y / 1.9, 0, 1) ** 2                                         # the bar's round top
    grooves(c, 5, 1.55, 43, .82, 5, .42, .32); grooves(c, 5, 6.6, 43, .82, 3, .42, .32)
    c.sink(c.rect(5, 9.1, 43, 24.7, 1.2), .4, .3)
    c.sink(c.rect(-1, 35.0, 55, .35), .4, .16)
    for x in (4.6, 33.6): c.sink(c.rect(x, 37.6, 14.8, 4.9, .5), .28, .2)
    c.sink(c.poly([(22.4, 37.6, .3), (30.6, 37.6, .3), (26.5, 42.6, .4)]), .35, .22); return c


def wonderswan():
    r = lambda pts: pts + [(65 - x, y, q) for x, y, q in reversed(pts)]
    c = Cart("wonderswan", 65, 40.5, r([(1.2, 40.5, .6), (.1, 39.6, .5), (.1, 37.7, .4), (1.3, 37.0, .2), (1.3, 35.2, .2), (.4, 34.4, .3), (.4, 31, .1), (0, 30.8, .8), (.5, 0, .7)]),
             (2.4, 5.4, 60.2, 23.5), label_r=(1.4, 1.4), colour="#242327", edge=.7, edge_h=.6, label_depth=.14, label_gap=.25, gloss=.9, grain=.05,
             refs=FLICKR + "33916447644 , " + FLICKR + "34758747845 , " + FLICKR + "7190232737 (Bryan Ochalla, CC BY-SA 2.0; the last one lies flat beside Game Boy and "
             "Game Gear cartridges and gives the size: 65 x 40.5, not 52 x 45). Measured: case, sticker, open foot with 48 pads, latches, the long oval at the top "
             "(moulded name, left out: x 18..47, y 1.2..4.1). Approximate: depths. The case is smoky see-through plastic or clear.")
    c.sink(c.rect(-1, 31, 67, 12), 1.5, .3)                                                # the case ends, the board's edge lies open
    board = c.rect(2, 31.1, 61, 8.4, .3); c.raise_(board, .25, .15); c.colour_(board, "#2f7f6c"); c.colour_(c.rect(2, 31.1, 61, 1.9), "#aebfc6")
    pads(c, 3.2, 33.0, 58.6, 5.7, 48, "#b98a4c", duty=.74)
    c.sink(c.rect(17.8, 1.2, 29.4, 2.9, 1.45), .4, .3)
    for x in (9, 50.4): c.sink(c.rect(x, .6, 5.6, 3.9, .3), .22, .2)
    return c


def carts():
    return [hucard(), atari2600(), neogeo_aes(), neogeo_mvs(), ngp(), wonderswan(), atari7800(), jaguar(), lynx(), atari5200(), atari2600_activision()]
