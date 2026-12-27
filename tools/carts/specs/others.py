"""ColecoVision, Intellivision, Vectrex, Odyssey2 / Videopac, Channel F, Evercade, N-Gage, game.com, Supervision, Mega Duck, GX4000,
Super Cassette Vision, PV-1000, Loopy, Microvision.

Most were measured on flat scans kept at archive.org whose resolution is written in the file (600 - 2400 dpi), so their millimetres are
the scan's own. "Tray" = https://www.flickr.com/photos/66988833@N02/37196944355/ (CC BY-NC-SA 2.0): forty cartridges in one photo from above.
Nothing of a scan or photo is in the pictures: looked at and measured only."""
import cv2
import numpy as np
from relief import Cart

TRAY = "https://www.flickr.com/photos/66988833@N02/37196944355/ (CC BY-NC-SA 2.0, all in one photo from above)"
IA = "https://archive.org/details/"


def leather(c, m, amp=.02, size=.22, seed=3):
    """The fine leathery grain moulded into black cartridges. amp: how deep (mm), size: how coarse (mm)."""
    g = np.random.default_rng(seed).normal(0, 1, c.z.shape).astype(np.float32); g = cv2.GaussianBlur(g, (0, 0), size * c.k); c.z += m * g / g.std() * amp


def whole(c): return c.poly(c.outline)


def tri(c, x, y, w, h): return c.poly([(x, y, .2), (x + w, y, .2), (x + w / 2, y + h, .2)])


def colecovision():
    w, h, a, b, ear = 81, 96, 2.7, 78.3, 22.2
    c = Cart("colecovision", w, h, [(.4, 0, 1.2), (w - .4, 0, 1.2), (w, ear - 1, .6), (w - .8, ear, .5), (b, ear + .6, .4), (b, h, 1.2), (a, h, 1.2), (a, ear + .6, .4), (.8, ear, .5), (0, ear - 1, .6)],
             (4.6, 1.1, 71.6, 71.7), label_r=(.5, 1.1), label_fold=13, label_top_open=True, label_gap=.55, label_depth=.3, colour="#333335", edge=1.5, edge_h=1.2, gloss=.25, grain=.8,
             refs="https://www.flickr.com/photos/relic/3345493251/ (CC BY-NC-ND 2.0, flat scan, US); " + IA + "DonkeyKongColecoVisionPALCart (1200 dpi scan, PAL, front and top; no licence stated); " + TRAY +
                  ". Measured: width, height 96 (not 87), the two shoulders and where they end, sticker, its bed, the grain, how far the sticker folds over the top (13). "
                  "Approximate: depths. The PAL cartridge's shoulders are 10 mm longer with a notch in each; this is the US one.")
    f = whole(c); bed = c.rect(3.6, -2, 73.8, 76.2, (0, 0, 1.5, 1.5))
    leather(c, c.cut(f, bed), .013, .14)
    for x in (a, w - a): c.sink(c.line(x, 1.5, x, ear, .55), .35, .25, True)            # the shoulders are parts of the side walls
    c.ridges(0, 6, 1.5, 14.5, 9, depth=.5); c.ridges(w - 1.5, 6, 1.5, 14.5, 9, depth=.5)
    c.sink(bed, .55, .45)
    return c


def intellivision():
    w, h = 68, 88
    c = Cart("intellivision", w, h, [(1, 0, 1.2), (67, 0, 1.2), (67.4, 71.5, .8), (67, 88, 1.5), (1, 88, 1.5), (.6, 71.5, .8)],
             (3.9, 74.9, 60.2, 10.9), label_r=(.8, .8), label_depth=.25, colour="#2f3033", edge=1.1, edge_h=.9, gloss=.25, grain=.8,
             refs=IA + "NightStalkerIntellivisionScans900dpi (900 dpi scan of a Mattel cartridge; no licence stated); " + TRAY +
                  ". Measured: line, moulded words INSERT TO THIS LINE, the eight grip pockets, the slanted end with the sticker, grain. The real sticker is this narrow strip at the outer end; "
                  "the big empty face is the part that goes into the console. Approximate: depths, sticker height (it sits on a slope; seen from straight above).")
    face = c.rect(-1, -1, 70, 73.4); end = c.rect(-1, 72.4, 70, 20); leather(c, c.both(whole(c), face), .012, .13)
    c.z -= np.where(c.y > 72.4, (c.y - 72.4) * .16 + .25, 0).astype(np.float32)          # the end slopes away from you
    leather(c, c.both(whole(c), end), .006, .13)
    c.sink(c.line(.9, 49.8, 67.1, 49.8, .75), .55, .3, True)
    for y in (52.1, 57.1, 62.1, 67.1):
        c.sink(c.rect(-3, y, 23.7, 3.7, 1.85), .75, .4); c.sink(c.rect(47.3, y, 23.7, 3.7, 1.85), .75, .4)
    c.sink(c.text("INSERT TO", 33.6, 45.1, 3.1, font="/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", stretch=.9, spacing=.12), .28, .2)
    c.sink(c.text("THIS LINE", 33.6, 54.6, 3.1, font="/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", stretch=.9, spacing=.12), .28, .2)
    return c


def vectrex():
    w, h = 74.5, 71.5
    c = Cart("vectrex", w, h, [(2.4, 0, 1.3), (72.1, 0, 1.3), (72.1, 28.2, .3), (74.5, 28.9, .8), (74.5, 71.5, 2.2), (0, 71.5, 2.2), (0, 28.9, .8), (2.4, 28.2, .3)],
             (2.3, 31.7, 69.9, 37.4), label_r=(.5, .5), label_depth=.3, colour="#2b2d2f", edge=1.2, edge_h=1.0, gloss=.3, grain=.8,
             refs=TRAY + "; https://www.flickr.com/photos/blakespot/3475757933/ (CC BY 2.0, two lying on a floor); size and side shape checked on a printable copy of the shell, " + IA +
                  "thingiverse-4756848 (CC BY 4.0, 74.8 x 72 mm). Measured: the narrower plain half that goes into the console, the step, sticker. "
                  "Moulded arrow and INSERT TO THIS LINE: from the printable copy, faint in the photo. Approximate: depths, side ribs.")
    f = whole(c); leather(c, f, .006, .13)
    c.sink(c.rect(-1, -2, 77, 31, 0), .65, .6)                                             # the half that goes in stands lower
    c.sink(c.line(-1, 29.4, 76, 29.4, .5), .25, .2, True)
    c.ridges(-.4, 48, 1.7, 17, 7, depth=.35); c.ridges(73.2, 48, 1.7, 17, 7, depth=.35)
    c.sink(c.text("INSERT TO THIS LINE", w / 2, 24.9, 2.0, font="/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", spacing=.06), .2, .15)
    arrow = c.union(c.rect(34.9, 10.4, 4.7, 3.6), c.poly([(31.8, 10.9), (42.7, 10.9), (37.25, 6.3)])); inner = c.sd(arrow) > .42
    c.sink(c.cut(arrow, inner.astype(np.float32)), .25, .15)
    return c


def odyssey2():
    w, h, s = 80, 127, 25.5
    # The hole of the handle is part of the outline: a slit of no width leads to it from the top edge and back.
    win = [(13, 11.7, .8), (13, 24.6, .8), (67, 24.6, .8), (67, 11.7, .8)]; m = 40
    out = [(3, 0, 6.5), (m, 0, 0), (m, 11.7, 0)] + [win[0], win[1], win[2], win[3]] + [(m, 11.7, 0), (m, 0, 0), (77, 0, 6.5), (80, 23, 1.5), (80, 127, 1.2), (0, 127, 1.2), (0, 23, 1.5)]
    c = Cart("odyssey2", w, h, out, (5.2, 31.6, 69.6, 73.2), label_r=(.6, .6), label_depth=.4, label_gap=.5, colour="#2a2a2c", edge=1.5, edge_h=1.3, gloss=.3, grain=.8,
             refs="https://www.flickr.com/photos/fujoshi/8677399110/ (CC BY-NC-ND 2.0, two side by side); https://www.flickr.com/photos/bcostin/51089505830/ (CC BY-NC-SA 2.0); " + TRAY +
                  "; 80 x 127 mm and the cut-out checked on a printable copy, " + IA + "thingiverse-4706352 (CC BY 4.0). Measured (perspective taken out): sticker, handle's opening and its two seams, the cut-out at "
                  "the foot, the lower edge of the back half. Approximate: how high the handle is against the body (22 - 27 mm in the photos), depths. Same shell for Videopac.")
    leather(c, whole(c), .006, .12)
    legs = c.union(c.poly([(3, 0, 6.5), (12.2, 0, .8), (13, 11, .8), (13, s, 1.2), (0, s, .8), (0, 23, 1.5)]), c.poly([(67.8, 0, .8), (77, 0, 6.5), (80, 23, 1.5), (80, s, .8), (67, s, 1.2), (67, 11, .8)]))
    c.raise_(legs, 1.0, 1.1, True)                                                          # the two legs stand out, the bar lies between them
    c.sink(c.rect(26.9, -1, 25, 13.5), .5, .3)                                             # the bar's middle part
    c.sink(c.line(13, 11.2, 67, 11.2, 1.2), .5, .6, True)
    c.sink(c.rect(-1, 124.7, 82, 5), 3.2, .5); c.sink(c.rect(4, 124.9, 72, 1.1, .3), 1.5, .3)    # the slot at the foot, back half below it
    cut = c.rect(22.2, 111.9, 9.6, 12.9); c.sink(cut, 1.0, .25)                             # cut-out at the foot, deeper to the right
    c.z -= cut * np.clip((c.x - 25) * .22, 0, 1.6).astype(np.float32)
    return c


def channelf():
    w, h, g = 102, 136, 108.3
    c = Cart("channelf", w, h, [(1, 0, 2.6), (101, 0, 2.6), (101, g, .3), (102, g + .7, .6), (102, 134.6, 1), (101, 136, 1), (1, 136, 1), (0, 134.6, 1), (0, g + .7, .6), (1, g, .3)],
             (9.4, 15.6, 82, 91.6), label_r=(2.3, 2.3), label_depth=.3, colour="#edb30f", edge=1.8, edge_h=1.5, gloss=.45, grain=.4,
             refs="https://www.thehenryford.org/collections/explore/artifact/508257 (museum photo from the front, rights not stated; its box is 146 x 106 mm); https://www.flickr.com/photos/acidhelm/31849880081/ (CC BY 2.0); "
                  "https://www.flickr.com/photos/photophonic/509053023/ (CC BY-NC-SA 2.0); " + TRAY + ". Measured against its width: height, sticker, the ridged grip along the foot (10 ridges). "
                  "Approximate: the width itself (102, fits the box and a printed holder), depths. Other prints of the sticker have the big number.")
    c.raise_(c.rect(-1, g, 104, 30), .5, .5, True)
    c.ridges(-1, g + .5, 104, 26.6, 10, depth=.6, duty=.72, r=.4)
    c.sink(c.line(2, 5.2, 100, 5.2, .5), .12, .25, True)
    return c


def evercade():
    w, h, e, st = 57.5, 54.5, 1.3, 39.6
    c = Cart("evercade", w, h, [(0, 0, 1.6), (w, 0, 1.6), (w, h, 1.0), (0, h, 1.0)], (3.7, 4.3, 50.2, 33.8), label_r=(1.9, 1.9), label_depth=.25, label_gap=.45, colour="#eceded",
             edge=1.0, edge_h=.8, gloss=.5, grain=.3,
             refs="https://www.techradar.com/how-to/evercade-cartridges-explained-everything-you-need-to-know (press photo, all rights reserved, looked at only); https://retrododo.com/evercade/ (same); " + IA +
                  "thingiverse-5588352 (Creative Commons, which one not stated in the copy; many standing in a holder). Measured (perspective taken out): sticker, margins, the narrower foot and its side rails. "
                  "Approximate: 57.5 mm wide from three printed holders whose slots are 57 mm; height 54.5 from the photo's proportion, to about 2 mm. The plastic is white: red / purple is only the sticker's band.")
    for x in (-1, w - e): c.sink(c.rect(x, st, e + 1, 20), .9, .35); c.raise_(c.rect(x + (0 if x < 0 else .55), st + 1.2, e + .45, 20, .4), .35, .3)
    c.sink(c.line(e, 53.6, w - e, 53.6, .3), .15, .1)
    return c


def ngage():
    w, h = 24, 32
    c = Cart("ngage", w, h, [(0, 0, .8), (19.9, 0, .4), (24, 4.1, .4), (24, 32, .8), (0, 32, .8)], (1.65, 5.2, 20.3, 24.0), label_r=(1.3, 1.3), label_depth=.07, label_gap=.12, colour="#1d2224",
             edge=.45, edge_h=.3, gloss=.6, grain=.15,
             refs=IA + "nokia-n-gage-pathway-to-glory-manual (2400 dpi scan, front and back; no licence stated). Measured: everything but the depths (a MultiMediaCard, 24 x 32 mm).")
    c.sink(c.rect(.95, 3.75, 22.1, 26.5, 1.3), .13, .12); c.sink(c.line(1.2, 30.75, 22.8, 30.75, .16), .07, .06, True)
    return c


def gamecom():
    w, h = 40, 39.6
    top = [(0, 1.3, .5), (8, .55, 5), (16, .1, 5), (24, .1, 5), (32, .55, 5), (40, 1.3, .5)]
    side = lambda x, d: [(x, 25, .2), (x + d * .55, 25.6, .3), (x + d * .55, 28.6, .3), (x, 29.3, .2)]
    c = Cart("gamecom", w, h, top + side(40, -1) + [(40, 37.5, .4), (38.9, 39.6, .4), (1.1, 39.6, .4), (0, 37.5, .4)] + side(0, 1)[::-1], (2.2, 6.1, 35.5, 18.4), label_r=(.4, .5),
             label_depth=.18, label_gap=.12, colour="#242528", edge=.7, edge_h=.7, gloss=.3, grain=.8,
             refs=IA + "tiger-game-com-sonic-jam-scans (1200 dpi scan; no licence stated); https://www.flickr.com/photos/155643540@N07/44370990482/ (CC BY 2.0). Measured: all but the depths.")
    leather(c, whole(c), .004, .08)
    c.sink(c.rect(1.95, 5.45, 36, 19.2, (.9, .9, .3, .3)), .3, .2)
    c.sink(tri(c, 16.3, 32.4, 7.6, 4), .4, .12)
    for x in (.75, 39.25): c.sink(c.line(x, 2, x, 38, .16), .18, .1, True)
    return c


def board(c, x, y, w, h, n, col, pad, y0, ph, duty):
    """The bare end of the circuit board under a cartridge: pale board, worn copper / gold strips."""
    m = c.rect(x, y, w, h, (0, 0, .9, .9)); c.sink(c.rect(-2, y, c.w + 4, h + 4), 2.2, .25); c.colour_(m, col)
    s = w * .965 / n; x0 = x + w * .0175
    p = c.union(*[c.rect(x0 + s * i + s * (1 - duty) / 2, y0, s * duty, ph, .7) for i in range(n)]); c.raise_(p, .05, .1); c.colour_(p, pad, metal=.6)


def supervision():
    w, h, b = 56.4, 59.3, 52.6
    c = Cart("supervision", w, h, [(.3, 0, 1.3), (56.1, 0, 1.3), (56.1, 12, .3), (56.4, b - .5, .6), (54.4, b, .1), (54.4, h, .9), (2.4, h, .9), (2.4, b, .1), (0, b - .5, .6), (.3, 12, .3)],
             (3.5, 13.7, 49.4, 32.4), label_r=(3, 3), label_depth=.2, label_gap=.2, colour="#6e7476", edge=1.1, edge_h=.9, gloss=.35, grain=.35,
             refs=IA + "watara-supervision-honey-bee-box-front and " + IA + "watara-supervision-matta-blatta-box-front (1200 dpi scans; no licence stated). Measured: all but the depths. Real: mid grey, not black.")
    cap = c.poly([(-2, -2), (58.4, -2), (58.4, 12.4), (51.2, 12.4, 1), (50.6, 7.5, 3), (47, 5.7, 3), (9.6, 5.7, 3), (6, 7.5, 3), (5.4, 12.4, 1), (-2, 12.4)])
    c.raise_(cap, 1.0, 2.2)
    for y in (6.6, 7.9): c.raise_(c.rect(13.6, y, 29.2, .55, .27), .4, .27, True)
    c.sink(tri(c, 24.8, 47.7, 6.6, 2.9), .3, .25)
    board(c, 2.4, b, 52, h - b, 20, "#84918b", "#8d7048", b + .5, 5.6, .66)
    return c


def megaduck():
    w, h, b = 52.8, 62.8, 54.4
    c = Cart("megaduck", w, h, [(.2, .8, .8), (13.2, .2, 6), (26.4, 0, 6), (39.6, .2, 6), (52.6, .8, .8), (52.8, b - .3, .7), (49.8, b, .1), (49.8, h, 1), (3, h, 1), (3, b, .1), (0, b - .3, .7)],
             (4.7, 9.5, 43.3, 42), label_r=(1.4, 1.2), label_depth=.25, label_gap=.2, colour="#3c4446", edge=.9, edge_h=.7, gloss=.4, grain=.35,
             refs=IA + "mega-duck-data-bank-manual (1200 dpi scan; no licence stated). Measured: all but the depths; agrees with the 2 1/8 x 2 1/2 in written in the Mega Duck FAQ.")
    for y in (2.9, 5.8): c.raise_(c.rect(5.2, y, 42.4, 1.15, .57), .5, .57, True)
    for x in (2.1, 50.7): c.raise_(c.circle(x, 23.5, .75), .3, .4, True)
    board(c, 3, b, 46.8, h - b, 18, "#8b9995", "#a87c56", b + .9, 6.4, .72)
    return c


def gx4000():
    w, h = 66.5, 67.2
    c = Cart("gx4000", w, h, [(.8, .3, 2.4), (10, 0, .5), (56, 0, .5), (65.7, .3, 2.4), (66.5, 5, 1), (66.5, 66.2, 1.8), (64, 67.2, 2), (2.5, 67.2, 2), (0, 66.2, 1.8), (0, 5, 1)], (9.9, .5, 45.4, 38.3), label_r=(.2, 1.1),
             label_fold=14, label_top_open=True, label_depth=.35, label_gap=.35, colour="#cbcac1", edge=1.9, edge_h=1.6, gloss=.35, grain=.5,
             refs=IA + "pang-amstrad-gx4000-cover-cart-and-manual-scans-600dpi and " + IA + "copter-271-amstrad-gx4000-cover-cart-and-manual-scans-600dpi (600 dpi scans; no licence stated); "
                  "https://www.flickr.com/photos/avail/3926189309/ (CC BY-ND 2.0). Measured: all but the depths. Real: light grey (often yellowed), not dark; the sticker goes over the top (14 mm) and on down the back.")
    c.ridges(-.5, 4.5, 1.7, 11.2, 9, depth=.45); c.ridges(65.3, 4.5, 1.7, 11.2, 9, depth=.45)
    for x in (8.4, 42.6): t = tri(c, x, 57.4, 12, 4.2); c.sink(t, .12, .12); c.z -= t * np.clip((61.6 - c.y) * .13, 0, .6).astype(np.float32)
    return c


def scv():
    w, h = 70.8, 67.4
    c = Cart("scv", w, h, [(.4, .4, 1.4), (4.6, .4, .8), (5.5, 0, .8), (65.3, 0, .8), (66.2, .4, .8), (70.4, .4, 1.4), (70.8, 64, .8), (69.6, 67.4, .8), (1.2, 67.4, .8), (0, 64, .8)], (6.3, 1.0, 58.5, 32.6), label_r=(.8, 2.9),
             label_fold=16.5, label_top_open=True, label_depth=.4, label_gap=.35, colour="#d23a4c", edge=1.0, edge_h=.9, gloss=.55, grain=.2,
             refs=IA + "lupinsanseiepochsupercassettevisionvgscscans (600 dpi, red one, front and top) and " + IA + "MilkyPrincessEpochSuperCassetteVisionVGSCScans (600 dpi, pink one; no licence stated). "
                  "Measured: all but the depths. The plastic had many colours (red and pink seen here), glossy; the sticker folds 16.5 mm over the top.")
    for y in (7.0, 9.45, 11.9, 14.35, 16.8):                                                # five grip bars each side
        for x in (-1, 65.9): c.sink(c.rect(x, y - .15, 5.9, .75, .2), .7, .25, True)
    for x in (4.95, 65.85): c.sink(c.line(x, .5, x, 19.4, .4), .35, .2, True)
    c.raise_(c.rect(5.3, -4, 60.2, 39.4, (0, 0, 3.9, 3.9)), .45, .35, True); c.sink(c.rect(5.9, -4, 59.0, 38.6, (0, 0, 3.3, 3.3)), .4, .3)
    c.z -= np.where(c.y > 63.9, (c.y - 63.9) * .42, 0).astype(np.float32)
    return c


def pv1000():
    w, h = 106.2, 68
    c = Cart("pv1000", w, h, [(0, 0, 1), (w, 0, 1), (w, h, 1), (0, h, 1)], (4.15, .5, 97.9, 63.9), label_r=(.2, .3), label_fold=16, label_top_open=True, label_depth=.45, label_gap=.25, colour="#17446e",
             edge=.9, edge_h=.8, gloss=.45, grain=.3,
             refs=IA + "pooyan-pv1000-hiresscans and " + IA + "dig-dug-pv1000-hiresscans (600 dpi scans, front and top; no licence stated). Measured: all but the depths. Real: dark blue, almost all sticker; it folds 16 mm over the top.")
    for x in (-.6, w - .75): c.ridges(x, 6.5, 1.35, 9.3, 5, depth=.8, duty=.5, raised=False)
    c.sink(c.line(3.7, .4, 3.7, 65, .3), .25, .15, True); c.sink(c.line(102.5, .4, 102.5, 65, .3), .25, .15, True)
    return c


def loopy():
    w, h, s = 116, 100.8, 94.2
    xs = np.linspace(14, 102, 27); top = [(0, 5.6, 7.4)] + [(float(x), float(((x - 58) / 58) ** 2 * 5.9), 0) for x in xs] + [(116, 5.6, 7.4)]
    c = Cart("loopy", w, h, top + [(116, s, 1.2), (109, s, .6), (109, h, 1.2), (7, h, 1.2), (7, s, .6), (0, s, 1.2)], (9.1, 7.2, 97.8, 45.3), label_r=(5, 5), label_arc=560, label_depth=.35, label_gap=.5, colour="#7888a4",
             edge=2.2, edge_h=1.7, gloss=.4, grain=.4,
             refs=IA + "casio-loopy-pc-collection-manual-part-3 and " + IA + "casio-loopy-little-romance-manual-part-2 (1200 dpi scans; no licence stated). Measured: all but the depths; the real sticker's lower edge is bowed too (1.5 mm), "
                  "drawn straight here. Real: 116 mm wide, blue-lilac grey like the console.")
    for x in (19.6, 77.7):
        c.sink(c.rect(x, 68.5, 18.9, 6.7, 3.35), .5, .7, True); c.sink(c.rect(x + .8, 69.4, 17.3, 4.9, 2.4), 1.0, .9, True)
    for x in (46.2, 65.9):
        t = tri(c, x, 65, 4.5, 3.8); c.sink(c.cut(t, (c.sd(t) > .28).astype(np.float32)), .25, .12)
    return c


def microvision():
    w, h, o, b = 88.4, 199, 1.6, 15.9                                                        # o: the clips stand out past the body; b: the tongue
    c = Cart("microvision", w, h, [(12.6, 0, .6), (75.8, 0, .6), (75.8, b, .3), (w - o, b, 1.2), (w - o, 170.6, .4), (w, 171.4, .8), (w, 182.6, .8), (w - o, 183.4, .4), (w - o, h, 1.4), (o, h, 1.4), (o, 183.4, .4),
                                   (0, 182.6, .8), (0, 171.4, .8), (o, 170.6, .4), (o, b, 1.2), (12.6, b, .3)],
             (12.9, 20.7, 62.4, 34.2), label_r=(8, 8), label_depth=.35, label_gap=.5, colour="#a79c86", edge=3.2, edge_h=2.6, gloss=.3, grain=.5,
             refs=IA + "milton-bradley-microvision-connect-four-manual and " + IA + "milton-bradley-microvision-pinball-manual (1200 dpi scans; no licence stated); https://www.flickr.com/photos/orbitalchiller/7168200962/ (CC BY-NC-SA 2.0, five modules); "
                  "https://www.flickr.com/photos/unloveable/2400867214/ (CC BY-NC-SA 2.0). Measured: all but the depths. The number and print of the keys differ per game (six here, as on Connect Four); other games had other plastic colours.")
    c.sink(c.rect(-1, -2, 91, b + 2), 1.8, .4)                                               # the tongue lies lower, it goes under the console
    ch = lambda pts: c.sink(c.curve(pts, .55), .3, .27, True)
    ch([(12.2, 199), (12.2, 65), (13.2, 61.4), (15.6, 59.2), (19, 58.4), (69.4, 58.4), (72.8, 59.2), (75.2, 61.4), (76.2, 65), (76.2, 199)])
    win = c.rect(15.6, 62.2, 57.2, 56, 4); c.raise_(win, .5, .5, True)
    c.sink(c.rect(16.6, 63.2, 55.2, 54, 3), 4.2, 3.6); glass = c.rect(20.4, 65.2, 47.6, 50.4, 1); c.sink(glass, .5, .2); c.colour_(glass, "#565d54")
    c.sink(c.cut(c.rect(14.6, 132.6, 58.8, 52.4, .8), c.rect(14.9, 132.9, 58.2, 51.8, .7)), .12, .1)
    for y in (147, 172.6):
        for x in (15.9, 34.5, 53.1):
            c.sink(c.rect(x, y, 16.9, 11.6, 1), 1.5, .35); c.raise_(c.rect(x + .75, y + .75, 15.4, 10.1, .6), 1.7, .4)
    for x in (.8, w - .8): c.ridges(x - .8, 172, 1.6, 10, 5, depth=.3)
    return c


def carts():
    return [f() for f in (colecovision, intellivision, vectrex, odyssey2, channelf, evercade, ngage, gamecom, supervision, megaduck, gx4000, scv, pv1000, loopy, microvision)]
