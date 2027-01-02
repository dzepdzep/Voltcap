"""
PlayStation 5 with disc drive (2020, CFI-10xx), standing. 104 x 260 x 390 mm without its stand (maker). Measured on the straight front photo
(Commons, PlayStation_5_and_DualSense_with_transparent_background: 2.45 px per mm) and iFixit's three-quarter and rear photos (looked at only).
"""
from scipy.interpolate import PchipInterpolator
from kit import *

mat('p5_white', '#eceef0', 0.44, 0.03)
mat('p5_gloss', '#08090b', 0.07, 0.0, 1.0)
mat('p5_black', '#121316', 0.42, 0.03)
mat('p5_deep', '#050506', 0.7)
mat('p5_steel', '#9fa3a8', 0.3, metal=0.9)
mat('p5_blue', '#1f5fd0', 0.4)
mat('p5_line', '#50545a', 0.4)
mat('p5_gold', '#a8873c', 0.35, metal=0.8)

D = 260.0


def along(*pts):
    """A smooth value over the height."""
    z, v = zip(*sorted(pts)); f = PchipInterpolator(z, v); t = np.linspace(-20, 410, 861); q = f(np.clip(t, z[0], z[-1]))
    return lambda a: np.interp(a, t, q).astype(F)


# Over the height, seen from the front: the panels' front edges, their widest line behind the crease, how far back the crease lies.
EDGE = {-1: along((0, -19.5), (60, -22), (120, -25), (200, -28.5), (280, -32.5), (330, -37), (365, -43.5), (392, -50.5)),
        1: along((0, 16), (60, 18), (120, 21.5), (200, 27), (280, 32), (330, 37), (365, 43.5), (392, 50.5))}
WIDE = {-1: along((0, -40.5), (60, -40.5), (120, -39.5), (200, -38.6), (280, -40.5), (330, -43.5), (365, -47.5), (392, -52)),
        1: along((0, 55), (60, 55.5), (120, 53), (175, 47), (220, 42.5), (280, 41.5), (330, 43.5), (365, 47.5), (392, 52))}
DEEP = {-1: along((0, 62), (120, 54), (240, 40), (392, 26)), 1: along((0, 58), (100, 56), (200, 44), (300, 30), (392, 24))}
FACE = along((0, 14.5), (60, 17.5), (120, 20.3), (200, 23.2), (280, 26), (350, 28.6), (392, 29))
MIDX = along((0, -1.6), (200, -0.6), (392, 0))


def panel(s, y, z):
    """Where the panel's outer skin lies: an angled front that turns, along a soft crease, into the long side."""
    a = s * EDGE[s](z); b = s * WIDE[s](z); d = DEEP[s](z); v = np.clip(y, 0, D)
    front = a + (b - a) * v / d; k = 9.0; h = np.maximum(k - np.abs(front - b), 0) / k
    return s * (np.minimum(front, b) - h * h * k * 0.25 - 2.5 * np.square(np.clip((v - 200) / 60, 0, 1)))


SIDE = Flat([tuple(p) for p in rounded(262, 390, 1, (130, 195))] and
            __import__('dualsense').rounded_poly([(0.5, 392), (0.5, 4), (258, 6), (261, 372)], 7), 0.5, 20, 0.4)


def console():
    SLOT = (29, 31.5, 148)                                                  # the disc slot: how deep, from, to

    for s in (-1, 1):
        def white(x, y, z, s=s):
            p = panel(s, y, z); a = np.abs(x - (p - s * 1.4)) * 0.86 - 1.35; a = both(a, SIDE(y, z), 1.6)
            if s > 0:
                n = np.maximum(np.abs(y - 31) - 6.0, np.abs(z - 92) - 60); a = cut(a, n, 0.8)
            return a
        Part('panel%d' % s, white, (-54 if s < 0 else 13, -3, 1), (-15 if s < 0 else 58, 264, 395), 'p5_white', 0.75, 4200, None)
    # Behind the slot.
    Part('slot', lambda x, y, z: np.maximum(np.abs(x - panel(1, y, z) + 3.6) - 1.0, np.maximum(np.abs(y - 31) - 9, np.abs(z - 92) - 64)), (16, 21, 26), (58, 42, 158), 'p5_deep', 0.9, 60)

    top = 366.0

    def core_side(y, z, r=46.0, y0=13.0, y1=249.0, up=top):
        """The black middle from the side: a large round shoulder in front, rounded at the back."""
        qy = np.where(y < 130, y0 + r - y, y - (y1 - 14)); rr = np.where(y < 130, r, 14); qz = z - (up - rr) - np.where(y < 130, 0, -4)
        a = length(np.maximum(qy, 0), np.maximum(qz, 0)) + np.minimum(np.maximum(qy, qz), 0) - rr
        return np.maximum(a, 3.0 - z)

    def half(x, z): return np.abs(x - MIDX(z)) - FACE(z)
    Part('face', lambda x, y, z: cut(cut(both(half(x, z), core_side(y, z), 2.2), np.maximum(np.maximum(length(np.maximum(np.abs(x + 1.6) - 2.0, 0), np.maximum(np.abs(z - 168) - 5.5, 0)) - 1.0, y - 24), -1), 0.3),
                                         np.maximum(length(np.maximum(np.abs(x + 1.4) - 0.3, 0), np.maximum(np.abs(z - 146) - 3.0, 0)) - 1.4, y - 24), 0.3), (-33, 8, 0), (33, 130, 372), 'p5_gloss', 0.8, 1500)
    Part('usb', lambda x, y, z: box(x, y, z, (-1.0, 21, 168), (1.6, 10, 11), 0.3), (-4, 14, 160), (3, 28, 176), 'p5_line', 0.5, 20)
    Part('usbc', lambda x, y, z: box(x, y, z, (-1.4, 21, 146), (0.8, 11, 5), 0.2), (-4, 13, 141), (2, 28, 152), 'p5_line', 0.35, 20)
    for z0, h in ((38, 12), (58, 5)):
        Part('key', lambda x, y, z, z0=z0, h=h: np.maximum(length(np.maximum(np.abs(x + 1.4) - 0.2, 0), np.maximum(np.abs(z - z0) - h / 2, 0)) - 0.8, np.abs(y - 13.0) - 0.45), (-5, 11, z0 - 10), (3, 15, z0 + 10), 'p5_line', 0.3, 30)

    # The cooling gaps between the middle and the panels: slanted blades all the way up, and the grille across the back.
    def inside(x, y, z, gap): return np.maximum(panel(-1, y, z) + gap - x, x - panel(1, y, z) + gap)

    def body(x, y, z):
        side = core_side(y, z, 40.0, 22.0, 248.0, top - 4)
        hull = np.maximum(inside(x, y, z, 2.6), side)
        deep = np.maximum(inside(x, y, z, 8.5), core_side(y, z, 36.0, 30.0, 236.0, top - 10))
        w = z + (y - 22) * 0.45; blade = np.abs((w % 10.5) - 5.25) - 1.3
        keep = np.minimum(blade, np.abs(y - 128) - 76)                      # solid in the middle, where no one looks
        keep = np.where(y > 190, np.minimum(np.abs((z % 11.0) - 5.5) - 1.5, y - 212), keep)
        if MODE['plain']: keep = np.where(y > 190, y - 212, -1.0)
        band = np.maximum(np.abs(x - 2) - 10.5, z - 196)                    # the strip with the sockets
        a = np.minimum(np.maximum(hull, np.minimum(keep, np.where(y > 190, band, 99))), deep)
        a = cut(a, np.maximum(np.maximum(np.abs(y - 31) - 11, np.abs(z - 92) - 66), 8 - x + FACE(z)), 0.3)
        for z0, w0, h0 in SOCKETS: a = cut(a, np.maximum(np.maximum(np.abs(x - 2) - w0 / 2, np.abs(z - z0) - h0 / 2), 240 - y), 0.3)
        return a
    SOCKETS = [(27, 9.5, 21), (66, 6, 15), (105, 13, 15), (132, 7, 13.5), (160, 7, 13.5)]
    Part('body', body, (-54, 18, 0), (58, 253, 366), 'p5_black', 0.95, 5200)
    for z0, w0, h0 in SOCKETS[1:]:
        Part('socket', lambda x, y, z, z0=z0, w0=w0, h0=h0: box(x, y, z, (2, 241, z0), (w0 * 0.42, 9, h0 * 0.82), 0.3), (-6, 234, z0 - 10), (10, 248, z0 + 10), 'p5_blue' if h0 == 13.5 else 'p5_steel', 0.5, 24)
    for dz in (-4.5, 4.5): Part('pole', lambda x, y, z, dz=dz: rod(x, y, z, (2, 242, 27 + dz), 1.4, 10, 1, 0.3), (-1, 235, 20 + dz), (5, 249, 34 + dz), 'p5_steel', 0.4, 24)

    # The round stand.
    def stand(x, y, z):
        q = length(x - 1, y - 142); a = np.maximum(q - 62 - np.clip(-z, 0, 16) * 0.22, np.abs(z + 6.5) - 7.5) + 1.2
        a = np.maximum(a, 0) * 0 + a; a = cut(a, np.maximum(np.abs(length(x - 1, y - 142) - 62.5) - 0.35, np.abs(z + 9) - 0.5), 0.2)
        return union(a - 1.2, box(x, y, z, (1, 142, 3), (30, 60, 10), 3.0), 3.0)
    Part('stand', stand, (-70, 70, -17), (72, 214, 10), 'p5_black', 0.95, 900)
