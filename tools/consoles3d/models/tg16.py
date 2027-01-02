"""
NEC TurboGrafx-16 (North America, 1989) with its TurboPad. The camera was solved from NEC-TurboGrafx-16-Console-FL (Evan-Amos, public domain) and the top straightened, the back from NEC-TurboGrafx-16-Console-BR, pad and plug
from TurboGrafx16-Console-Set. Scale: the card's bay (56 mm as on the PC Engine) and the eight-pin DIN port: body 290 x 124 x 39 mm, 167 deep with the part over the plug (+-5 mm; the 14 1/4 in some museums give cannot be
the bare console). Approximate: underside, depth of the holes at the left side, the inside of the plug behind. Name: Voltcap's own logo picture. The pad: pcengine.py's mould with two speed slides.
"""
from kit import *
import pcengine

SETS = {'tg16': dict(console=('tg16_console', 30, 60, 0), pad=('tg16_pad', -62, -66, 14), cam=(-16, 34, 1.0), plug='tg16_plug', port=(109.7, -2.0, 13.0), out=((2, 40, -8), (0.05, 1, 0)), r=2.5, mt='tg_wire', via=[(-62, 20), (-40, 4), (30, -30), (88, -96), (120, -92)])}
mat('tg_body', '#2c2c2f', 0.5, 0.05); mat('tg_low', '#29292c', 0.52, 0.05); mat('tg_deep', '#070708', 0.85); mat('tg_dot', '#d8d23c', 0.3, 0.0, 0.4); mat('tg_wire', '#19191b', 0.45, 0.01); mat('tg_slide', '#1a1a1c', 0.34, 0.02, 0.2); mat('tg_board', '#1f4a30', 0.5)
mat('tg_pad', '#2a2a2d', 0.5, 0.06); mat('tg_key', '#68696c', 0.34, 0.012); mat('tg_btn', '#56575b', 0.32, 0.01, 0.2); mat('tg_rubber', '#4a4b4e', 0.5, 0.01); mat('tg_plate', '#cfcbc0', 0.3, 0.0, 0.0, 0.9)
W, D, CX, YB = 290.0, 124.0, 61.9, 167.0; HUMP = 65.3; SEAM = 10.7
ORANGE, YELLOW = '#f26a35', '#d6dc46'


def tops(x): return 39.0 - 3.6 * np.clip((np.abs(x) - 92) / 53, 0, 1) ** 2
def rise(x, y):
    """The broad shoulder round the card's bay: it swells towards the bay."""
    q = np.minimum(length(x - 63.7, y - 72) - 35, np.maximum(np.abs(x - 63.7) - 35, y - 72)); return 1.5 * np.clip(-q / 7.0, 0, 1)
def strokes(text, colour, thick=0.085):
    """The narrow even letters of the TurboPad (the ones its logo picture has not got), drawn as lines."""
    r = [(0, 0), (0, 1), (.2, 1), (.31, .93), (.34, .8), (.31, .62), (.2, .55), (0, .55)]
    G = {'P': [r], 'D': [[(0, 0), (0, 1), (.16, 1), (.28, .94), (.34, .8), (.34, .2), (.28, .06), (.16, 0), (0, 0)]], 'A': [[(0, 0), (0, .8), (.06, .95), (.17, 1), (.28, .95), (.34, .8), (.34, 0)], [(0, .4), (.34, .4)]], 'I': [[(.05, 0), (.05, 1)]], 'R': [r, [(.16, .55), (.36, 0)]],
         'S': [[(.33, .8), (.3, .94), (.17, 1), (.05, .95), (0, .8), (.05, .62), (.3, .4), (.34, .22), (.29, .05), (.17, 0), (.04, .05), (0, .2)]], 'e': [[(0, .34), (.27, .34), (.27, .5), (.22, .63), (.14, .66), (.05, .62), (0, .5), (0, .14), (.05, .02), (.14, 0), (.25, .05)]], 'l': [[(0, 1), (0, 0)]],
         'c': [[(.27, .5), (.22, .63), (.14, .66), (.05, .62), (0, .5), (0, .14), (.05, .02), (.14, 0), (.23, .03), (.27, .15)]], 't': [[(.08, .95), (.08, .1), (.2, 0)], [(0, .66), (.2, .66)]], 'u': [[(0, .66), (0, .12), (.06, .02), (.14, 0), (.27, .1)], [(.27, .66), (.27, 0)]],
         'n': [[(0, 0), (0, .66)], [(0, .5), (.08, .63), (.16, .66), (.25, .6), (.27, .5), (.27, 0)]]}
    seg = []; at = 0.0
    for ch in text:
        g = G[ch]; seg += [((a[0] + at, a[1]), (b[0] + at, b[1])) for l in g for a, b in zip(l, l[1:])]; at += max(p[0] for l in g for p in l) + 0.24
    w = at - 0.24 + 2 * thick
    def f(x, y):
        x = x + w / 2 - thick; y = y + 0.5; o = np.full_like(x, 9)
        for (ax, ay), (bx, by) in seg: dx, dy = bx - ax, by - ay; k = np.clip(((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy + 1e-9), 0, 1); o = np.minimum(o, length(x - ax - k * dx, y - ay - k * dy) - thick / 2)
        return o
    return _trim(drawn(f, w, 1.2, colour, 500))
from kit import _trim


def console():
    def plan(x, y, r=9.0): return rounded2(x, y - D / 2, W, D, r)
    def hump(x, y, r=7.0): return rounded2(x, y - (YB + 90) / 2, 2 * HUMP, YB - 90, r)
    def top(x, y, z):
        lean = np.maximum(z - SEAM, 0) * 0.035; t = tops(x); d = both(plan(x, y) + lean, z - t, 2.4); d = union(d, np.maximum(plan(x, y) + 1.0, (z - t - rise(x, y)) * 0.97), 0.8)
        # Over the plug: a raised panel in a ledge that runs round it; a broad raised field on either side of the back wall.
        h = both(hump(x, y) + lean, z - 34.4, 2.2); pl = both(rounded2(x + 0.5, y - 126, 2 * HUMP - 13, 73, 5), z - 36.6, 1.0); h = union(h, np.maximum(pl, 30 - z), 0.5); d = union(d, h, 0.6)
        for s in (-1, 1): d = union(d, np.maximum(rounded2(x - s * 102, z - 19, 66, 30, 6), np.maximum(y - D - 1.2 + lean, 110 - y)), 0.9)
        d = np.maximum(d, SEAM - z); g = np.abs(np.mod(y - 33.4 + 2.02, 4.04) - 2.02) - 0.95; band = np.maximum(g, np.abs(y - 33.4) - 9.4); deep = np.where(np.abs(x) < 138, tops(x) - 2.2 - z, np.maximum(28.0 - z, 142.6 - np.abs(x)))
        d = cut(d, np.maximum(np.maximum(band, np.maximum(22.3 - x, x - 101.9) * np.where((x > 22.3) & (x < 101.9), -1, 1) * 0 + np.where((x > 22.3) & (x < 101.9), 9.0, -9.0)), deep), 0.25)
        # The card's bay: its floor, the slot behind, a finger's dip open to the front.
        a = np.abs(x - CX); back = 61.2 - 3.6 * (a / 28.0) ** 2; bay = np.maximum(a - 28.0, np.maximum(y - back, 25.0 - z)); d = cut(d, bay, 0.5); d = cut(d, np.maximum(a - 27.2, np.maximum(np.maximum(54 - y, y - 84), np.maximum(25.3 - z, z - 30.5))), 0.15)
        dip = np.minimum(length(x - 62.4, y - 8.9) - 15.9, np.maximum(np.abs(x - 62.4) - 15.9 + 2.5 * np.clip((19 - z) / 5, 0, 1) ** 2, y - 8.9)); f = 14.6 + 3.6 * np.clip((y - 6) / 17, 0, 1) ** 2; d = cut(d, np.maximum(dip, f - z), 1.3)
        rib = np.maximum(np.abs(np.mod(x - CX + 2.4, 4.8) - 2.4) - 0.3, np.maximum(a - 24.6, np.maximum(y - 53.6, np.where(a > 17, 6.5 + np.where(x < CX, 0, 4), 26.5 + 0.0 * a) - y))); d = cut(d, fine(np.maximum(rib, 24.6 - z)), 0.05)
        d = cut(d, np.maximum(np.maximum(np.abs(x - 40.0) - 4.6, np.abs(y - 3.4) - 0.8), 23.0 - z), 0.1); d = cut(d, np.maximum(np.maximum(np.abs(x - 34.6) - 1.3, np.abs(y - 3.4) - 0.8), np.maximum(23 - z, z - 33)), 0.1)
        # Ribs of the grille over the plug behind, running over the edge.
        r = np.abs(np.mod(x + 1.3, 2.6) - 1.3) - 0.42; e = np.minimum(np.maximum(160.5 - y, np.abs(z - 35.0) - 1.7), np.maximum(YB - 1.6 - y, 21 - z)); d = union(d, fine(np.maximum(np.maximum(r, np.abs(x) - 40.5), np.maximum(e, np.maximum(y - YB + lean - 0.45, z - 36.4)))), 0.1)
        # Small sunken lines that lead from every word to its yellow dot.
        def line(pts, wide=0.34):
            o = np.full_like(x, 99)
            for (ax, ay), (bx, by) in zip(pts, pts[1:]): dx, dy = bx - ax, by - ay; k = np.clip(((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy), 0, 1); o = np.minimum(o, length(x - ax - k * dx, y - ay - k * dy) - wide)
            return o
        L = np.minimum.reduce([line([(-140.6, 109.4), (-138.5, 112.0), (-114.5, 112.0), (-113.6, 110.9)]), line([(-140.6, 92.0), (-138.5, 94.2), (-119.5, 94.2), (-118.6, 93.1)]), line([(-13.6, 15.6), (-12.6, 18.6), (5.6, 18.6), (6.6, 17.6), (6.6, 15.0)]), line([(2.2, 5.0), (2.2, 13.6)]), line([(107.8, 6.0), (107.8, 16.6), (109.0, 18.0), (127.2, 18.0), (128.6, 16.4), (128.6, 14.6)])])
        d = cut(d, fine(np.maximum(L, tops(x) - 0.45 - z)), 0.05); d = cut(d, fine(np.maximum(line([(-59.6, 137.8), (-57.6, 140.4), (-32.6, 140.4), (-31.4, 139.0)]), 36.1 - z)), 0.05)
        return holes(x, y, z, d)
    def holes(x, y, z, d):
        d = cut(d, np.maximum(rounded2(x - 4.2, z - 17.6, 18.9, 15.6, 1.0), y - 7), 0.3); q = length(x - 109.7, z - 13.0); d = union(d, np.maximum(np.maximum(q - 9.6, 8.2 - q), np.maximum(-0.8 - y, y - 4)), 0.3); d = cut(d, np.maximum(q - 8.2, y - 11), 0.2)
        d = cut(d, np.maximum(rounded2(x, z - 13.0, 84.5, 16.6, 0.8), 157 - y), 0.25); d = cut(d, np.maximum(length(y - 107.8, z - 13.2) - 7.2, x + 138), 0.3); d = cut(d, np.maximum(rounded2(y - 90.0, z - 15.4, 8.6, 7.6, 0.6), x + 139), 0.15)
        return cut(d, np.maximum(rounded2(y - 133.0, z - 15.0, 11.0, 15.0, 0.8), x + HUMP - 5), 0.2)
    Part('top', top, (-147, -2, 9), (147, 169, 42), 'tg_body', 0.72, 8600)
    def low(x, y, z): p = np.minimum(plan(x, y), hump(x, y)); d = np.maximum(both(p + 0.05 * np.maximum(4 - z, 0), 1.2 - z, 2.6), z - SEAM + 0.3); return holes(x, y, z, d)
    Part('low', low, (-147, -2, 0), (147, 169, 12), 'tg_low', 0.8, 2000); Part('seam', lambda x, y, z: np.maximum(holes(x, y, z, np.minimum(plan(x, y), hump(x, y)) + 0.7), np.abs(z - SEAM + 0.15) - 0.4), (-147, -2, 9), (147, 169, 12), 'k_deep', 0.7, 160)
    for sx in (-1, 1):
        for yy in (14, 110): knob('foot', (sx * 128, yy, 0.8), 6, 1.6, 'tg_low', e=0.3, light=40)
    # Slot and contacts, the power slide, the pad's port with its bright collar.
    block('slotbed', (CX, 70, 25.0), (54, 30, 0.6), 'tg_deep', 0.1, light=12); block('slotback', (CX, 82, 28), (55, 1, 7), 'tg_deep', 0.1, light=12); block('slottop', (CX, 73, 30.8), (55, 24, 0.6), 'tg_deep', 0.1, light=12); Part('pins', lambda x, y, z: cut(box(x, y, z, (CX, 60, 26.4), (50, 7, 1.8), 0.2), fine(np.maximum(vents(x, y, z, CX, 1.27, 0.5), 26.6 - z)), 0.05), (36, 55, 25), (88, 65, 28), 'tg_board', 0.3, 60)
    block('slidebed', (4.2, 7.0, 17.6), (18.6, 1, 15.4), 'tg_low', 0.1, light=12)
    Part('slide', lambda x, y, z: np.minimum.reduce([box(x, y, z, (0.0, 4.2, 17.6), (9.0, 4.4, 14.6), 0.5), box(x, y, z, (-1.9, 0.4, 17.4), (2.4, 5.4, 13.8), 0.6), box(x, y, z, (2.6, 0.9, 17.4), (2.6, 4.6, 13.8), 0.6)]), (-6, -3, 9), (6, 8, 26), 'tg_slide', 0.3, 140)
    knob('port', (109.7, 8.5, 13), 8.0, 1, 'tg_deep', 1, 0.1, light=60); Part('port2', lambda x, y, z: np.maximum(np.maximum(length(x - 109.7, z - 13) - 7.9 + 0.35 * np.clip(y - 0.4, 0, 2), 6.3 - length(x - 109.7, z - 13)), np.abs(y - 4.4) - 4.6), (101, -1, 4), (119, 10, 22), 'k_steel', 0.3, 120)
    PINS = [(5.0 * math.cos(math.radians(a)), 5.0 * math.sin(math.radians(a))) for a in (0, 45, 90, 135, 180, -41, -139)] + [(0, 0)]
    def face(x, y, z):
        o = np.full_like(x, 99)
        for a, b in PINS: o = np.minimum(o, length(x - 109.7 - a * 0.84, z - 13 - b * 0.84) - 0.75)
        return cut(both(length(x - 109.7, z - 13) - 5.9, np.abs(y - 4.4) - 2.0, 0.2), fine(np.maximum(o, y - 5.4)), 0.05)
    Part('port3', face, (103, 1.8, 6), (116, 7, 20), 'tg_slide', 0.25, 90)
    # Left side: aerial lead and channel switch, in the hump's side the mains lead.
    knob('rf', (-142.0, 107.8, 13.2), 5.0, 6, 'k_steel', 0, 0.4, light=90); knob('rfin', (-145.2, 107.8, 13.2), 3.6, 0.5, 'tg_slide', 0, 0.1, light=60); knob('rfhole', (-145.5, 107.8, 13.2), 1.6, 0.4, 'k_deep', 0, 0.1, light=30); block('chbed', (-139.5, 90, 15.4), (1, 8.4, 7.4), 'tg_deep', 0.1, light=12); block('ch', (-142.0, 91.6, 15.4), (4.6, 3.0, 4.2), 'tg_slide', 0.3)
    block('ac', (-61.6, 133, 15), (4, 10.4, 14.4), 'tg_slide', 0.4); knob('achole', (-63.7, 133, 15), 3.0, 0.4, 'k_deep', 0, 0.1, light=40); knob('acpin', (-63.8, 133, 15), 0.9, 0.6, 'k_steel', 0, 0.1, light=30)
    # The plug behind: bright plate with its two screws, a wide mouth, rows of pins.
    block('expbed', (0, 157.4, 13), (84, 1, 16.2), 'tg_deep', 0.1, light=12)
    def plate(x, y, z): m = rounded2(x, z - 13.8, 65, 9.6, 3.6); return cut(np.maximum(rounded2(x, z - 13.4, 83.0, 13.4, 0.8), np.abs(y - 163.4) - 0.5), np.maximum(m, -9 + 0 * y), 0.1)
    Part('plate', plate, (-43, 162, 5), (43, 165, 21), 'tg_plate', 0.35, 160); Part('mouth', lambda x, y, z: np.maximum(np.maximum(rounded2(x, z - 13.8, 65, 9.6, 3.6), -rounded2(x, z - 13.8, 63.6, 8.2, 3.0)), np.abs(y - 161) - 2.6), (-34, 158, 8), (34, 164, 20), 'tg_plate', 0.3, 120)
    Part('exppins', lambda x, y, z: np.maximum(np.maximum(-fine(0.42 - np.abs(np.mod(x, 2.54) - 1.27)), np.abs(x) - 29.0), np.maximum(np.minimum(np.abs(z - 12.3), np.abs(z - 15.2)) - 0.42, np.abs(y - 160) - 2.4)), (-30, 157, 11), (30, 163, 17), 'k_gold', 0.25, 14)
    for s in (-1, 1): knob('screw', (s * 37.2, 164.6, 14.2), 2.9, 1.8, 'tg_plate', 1, 0.7, light=90); block('cross', (s * 37.2, 165.5, 14.2), (3.2, 0.3, 0.6), 'k_deep', 0.05, light=12); block('cross', (s * 37.2, 165.5, 14.2), (0.6, 0.3, 3.2), 'k_deep', 0.05, light=12)
    # The sunken name plate, yellow dots, raised words.
    for cx, cy, t in ((-141.6, 107.8, None), (-141.6, 90.2, None), (4.7, 4.9, None), (110.3, 7.0, None), (-59.9, 136.0, 34.2)): knob('dot', (cx, cy, (t if t else float(tops(np.array(cx))) - 0.5) + 0.2), 1.25, 1.2, 'tg_dot', e=0.5, light=50)
    def plaque(p): p.box(0, 0, 65.6, 20.8, '#252528', '#3a3a3e', 1.6, 0.35); p.sign(art('s_tg16'), 0, 0, 57.0)
    put(canvas(65.6, 20.8, plaque, 24), (-60.1, 59.7, 60), 65.6, gloss=0.4, name='name')
    B = '#2c2c2f'; w = lambda t, wide=1.0: words(t, 'helvb', B, wide, 0.06); put(pcengine.nec(B), (129.0, 114.0, 60), 12.0, how='raised', deep=0.4, name='maker')
    for t, x, y, wide in (('RF OUTPUT', -123.6, 109.4, 17.5), ('CH 3-4', -124.6, 91.6, 10.5), ('POWER', -5.8, 15.9, 10.0), ('PAD', 121.6, 15.2, 6.4), ('AC ADAPTER', -45.2, 137.8, 18.5)): put(w(t), (x, y, 60), wide, how='raised', deep=0.35, name='word')


def pad(at=None):
    def print_(s):
        s(art('s_tg16', crop=(0, 0, 0.395, 1)), -41.4, 15.4, 9.4); s(strokes('PAD', YELLOW), -32.4, 14.8, 7.0); s(strokes('Select', YELLOW), pcengine.KX[0], -17.9, 7.6); s(strokes('Run', YELLOW), pcengine.KX[1], -17.9, 5.0)
        for t, c in (('II', pcengine.B2), ('I', pcengine.B1)): s(strokes(t, YELLOW, 0.13), c[0], c[1] + 11.0, 1.9 if t == 'II' else 0.75)
        for i in range(3):
            for j in range(3): s(drawn(lambda x, y: length(x, y) - 1, 2.2, 2.2, '#d8422c' if j < 1 else '#8d3a30', 60), 35.4 + i * 2.5, 13.8 - j * 3.0, 1.15 - 0.15 * j)
    pcengine.pad(at, turbo=print_)
    for cx, v in ((30.6, -1.9), (45.2, 1.9)): knob('speed', (cx, 10.6 + v, -2.0), 1.9, 3.0, 'tg_key', e=0.6, light=90, at=at)
    put(art('s_tg16', colour='#2a2a2d'), (0.4, 9.0, 12), 23.0, how='raised', deep=0.35, name='hump', frame=at)


def plug():
    """A full-size DIN plug in its own boxy grip: wide at the mouth, a waist, ribs where the lead leaves."""
    r = lambda x, z: length(x, z); Part('collar', lambda x, y, z: np.maximum(np.maximum(r(x, z) - 6.5, 5.9 - r(x, z)), np.abs(y - 3) - 6), (-7, -4, -7), (7, 10, 7), 'k_steel', 0.35, 90)
    def grip(x, y, z): k = np.clip(-y / 34, 0, 1); a = both(rounded2(x, z, 19.5 - 4.0 * k, 14.5 - 2.5 * k, 2.6), np.abs(y + 17) - 17, 0.9); a = cut(a, np.maximum(np.abs(np.abs(x) - 9.9 + 2.0 * k) - 1.1, np.maximum(np.abs(np.mod(y + 1.5, 3.0) - 1.5) - 0.6, np.abs(y + 20) - 9)), 0.3); return cut(a, fine(np.maximum(np.minimum(np.abs(rounded2(x, y + 9, 8, 8, 1)) - 0.2, np.maximum(np.abs(x) - 1.0, np.abs(y + 9) - 2.4)), 6.2 - z)), 0.05)
    Part('grip', grip, (-11, -35, -8), (11, 1, 8), 'tg_wire', 0.4, 620)
    Part('boot', lambda x, y, z: cut(both(r(x, z) - 4.6 + 0.08 * np.maximum(-y - 34, 0), np.abs(y + 42) - 9.5, 0.4), fine(np.maximum(np.maximum(vents(x, y, z, -37, 2.8, 1.2, 1), 3.0 - r(x, z)), np.minimum(0.9 - np.abs(x), 0.9 - np.abs(z)))), 0.15), (-6, -53, -6), (6, -31, 6), 'tg_wire', 0.38, 300)
