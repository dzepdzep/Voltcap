"""
Original Xbox (2001). Measured on Evan-Amos' flat photographs (public domain): Xbox-Console-Flat-Top, -Front, -Side-L, -Back-Flat, -FL.
320 x 258 x 90 mm. Seen from above 1 mm = 2.675 px of the 900 px wide copy; the front 3.59 px, the side 4.29 px.
"""
from kit import *

mat('xb_shell', '#1b1c1d', 0.52, 0.05)
mat('xb_rib', '#17181a', 0.36, 0.0)
mat('xb_dark', '#08090a', 0.6)
mat('xb_gloss', '#0d0e0f', 0.16, 0.0, 0.5)
mat('xb_green', '#4fa51e', 0.22, 0.0, 0.8)
mat('xb_silver', '#b9bdc0', 0.28, 0.0, 0.0, 0.75)
mat('xb_steel', '#9a9ea3', 0.42, 0.0, 0.0, 0.9)
mat('xb_rubber', '#101011', 0.85)

W, D = 320.0, 258.0


def arc(x, a=129.0, b=118.0): return a - (a - b) * (x / 160.0) ** 2


def outline(inset=0.0):
    """From above: front and back bent outwards, the four corners cut, the sides drawn in between the arms."""
    p = []
    for s in (1, -1):
        xs = np.linspace(157 * s, -157 * s, 40)
        p += [(x, s * arc(x)) for x in xs]
        p += [(-160 * s, s * 113), (-160 * s, s * 99), (-157 * s, s * 96)]
    return p


def dome(x, y): return 76.0 + 4.0 * (1 - (x / 160) ** 2) + 8.5 * (1 - (y / 129) ** 2)


def console():
    o = Flat(outline(), 0.3)
    sides = [Flat([(s * 66, 0), (s * 170, 107), (s * 170, -107)][::s], 0.4) for s in (1, -1)]
    bays = [Flat([(0, s * 93), (41, s * 133), (41, s * 170), (-41, s * 170), (-41, s * 133)][::-s], 0.4) for s in (1, -1)]

    def holes(x, y): return np.minimum(np.minimum(sides[0](x, y), sides[1](x, y)), np.minimum(bays[0](x, y), bays[1](x, y)))

    def line(x, y, z, at, d, w=0.45, deep=1.1): return np.maximum(np.abs(z - at) - w, -(d + deep))

    def shell(x, y, z):
        d = o(x, y); h = holes(x, y); top = dome(x, y)
        flat = np.maximum(d, -h)                                                    # the arms, from above
        up = np.maximum(z - top, 8.0 - z) / 1.03
        a = rim(flat, up, 1.6)
        # The round seat of the jewel: a slanted ring down to a flat.
        r = length(x, y); seat = np.maximum(r - 41.5, (top - 1.2 - np.clip((41.5 - r) * 0.42, 0, 3.2)) - z); a = cut(a, seat * 0.9, 1.0)
        for at in (69.0, 55.0): a = cut(a, line(x, y, z, at, d), 0.3)
        # Controller ports with their sunken rims.
        for cx in (-93.6, -57.7, 58.0, 94.0):
            a = cut(a, port(x, y, z, cx, 0.0), 0.8)
        a = cut(a, np.maximum(np.maximum(np.abs(x + 128) - 0.45, np.abs(z - 62) - 7), -(d + 1.1)), 0.3)   # the tray's left end
        # The back: a wide opening for the louvres and sockets.
        a = cut(a, box(x, y, z, (0, 126, 40), (232, 30, 56), 2.0), 0.8)
        return a

    def port(x, y, z, cx, more):
        y0 = -arc(np.float32(cx))
        q = rim(length(np.maximum(np.abs(x - cx) - 5.0, 0), z - 22.5) - 7.4 + more, np.abs(y - y0) - 1.2, 0.4)
        hole = length(np.maximum(np.abs(x - cx) - 4.6, 0), np.maximum(np.abs(z - 22.5) - 1.2, 0)) - 4.4
        return np.minimum(q, np.maximum(hole, np.abs(y - y0) - 9.0))

    Part('shell', shell, (-164, -133, 4), (164, 133, 94), 'xb_shell', 0.7, 5200)

    # Under the arms: the body the ribs run round, its side windows with the metal behind them.
    core = Flat(rounded(306, 236, 3), 0.4)

    def ribs(x, y, z):
        d = core(x, y); top = dome(x, y) - 8.0 + np.clip((np.abs(x) - 66) * 0.035, 0, 3.0)
        a = rim(d, np.maximum(z - top, 7.0 - z), 2.0)
        t = (y + 4.0) % 8.0 - 4.0                                                    # a rib every 8 mm
        grown = rim(d - 2.6, np.maximum(z - top - 4.2, 12.0 - z), 2.0)
        r = np.maximum(np.maximum(grown, np.abs(t) - 0.95 - np.clip((np.abs(x) - 150) * -0.012, 0, 0.5)), np.abs(y) - 90.0)
        a = union(a, r, 0.5)
        m = y % 8.0 - 4.0
        win = np.maximum(np.maximum(np.abs(m) - 2.1, np.minimum(np.abs(z - 53.5) - 10.5, np.abs(z - 27.5) - 10.5)), np.maximum(np.abs(y) - 80.5, 146.0 - np.abs(x)))
        a = cut(a, win, 0.3)
        # The plain frame at both ends of the ribs.
        f = np.maximum(grown - 0.4, np.abs(np.abs(y) - 91.5) - 1.5); a = union(a, f, 0.4)
        a = cut(a, np.maximum(length(x, y) - 52, 60 - z), 0.5)                             # nothing of it under the jewel
        # The back wall goes in for the sockets.
        return cut(a, box(x, y, z, (0, 122, 40), (228, 22, 54), 1.5), 0.5)
    Part('ribs', ribs, (-160, -120, 5), (160, 120, 86), 'xb_rib', 0.7, 15000)
    for s in (1, -1): Part('steel%d' % s, lambda x, y, z, s=s: box(x, y, z, (s * 146.5, 0, 40), (1.5, 166, 56), 0.3), (s * 146.5 - 3, -86, 10), (s * 146.5 + 3, 86, 70), 'xb_steel', 1.0, 12)

    # The base it stands on, and the front bay between the arms.
    foot = Flat(rounded(298, 226, 4), 0.4)
    Part('base', lambda x, y, z: rim(foot(x, y + 2), np.maximum(z - 10, 0.8 - z), 1.0), (-154, -120, -2), (154, 120, 12), 'xb_dark', 1.2, 120)
    for sx in (-120, 120):
        for sy in (-90, 84): Part('foot', lambda x, y, z, sx=sx, sy=sy: rod(x, y, z, (sx, sy, 0.9), 8, 1.8, 2, 0.5), (sx - 10, sy - 10, -1), (sx + 10, sy + 10, 3), 'xb_rubber', 0.8, 60)

    def bay(x, y, z):
        t = bays[1](x, y) + 1.1; fy = -arc(x) + 3.0                                   # a little behind the arms
        top = 74.5 + np.clip((y + 126) * 0.14, 0, 6)
        a = rim(np.maximum(t, fy - y), np.maximum(z - top, 9.0 - z), 0.9)
        a = np.maximum(a, np.abs(x) - 34)
        for at in (68.5, 54.5): a = cut(a, np.maximum(np.abs(z - at) - 0.4, y - fy - 1.0), 0.2)
        a = cut(a, np.maximum(np.maximum(np.abs(x - 0.5) - 0.4, np.abs(z - 61.5) - 7), y - fy - 1.0), 0.2)
        a = cut(a, rod(x, y, z, (0, -126, 37), 8.0, 5.0, 1, 0.3), 0.5)
        return cut(a, rod(x, y, z, (0, -126, 19), 5.0, 5.0, 1, 0.3), 0.5)
    Part('bay', bay, (-37, -130, 6), (37, -88, 84), 'xb_shell', 0.5, 700)

    def back(x, y, z):
        t = bays[0](x, y) + 1.1; top = 74.5 + np.clip((126 - y) * 0.14, 0, 6)
        return np.maximum(rim(np.maximum(t, y - arc(x) + 3.0), np.maximum(z - top, 58.0 - z), 0.9), np.abs(x) - 34)
    Part('backbay', back, (-37, 88, 54), (37, 130, 84), 'xb_shell', 0.7, 160)
    Part('eject', lambda x, y, z: rod(x, y, z, (0, -126.2, 37), 7.0, 4.4, 1, 0.9), (-9, -131, 28), (9, -122, 46), 'xb_silver', 0.35, 220)
    Part('power', lambda x, y, z: rod(x, y, z, (0, -126.2, 19), 4.0, 4.4, 1, 0.8), (-6, -131, 13), (6, -122, 25), 'xb_silver', 0.3, 160)
    tri = Flat([(0, 40.6), (3.3, 36.2), (-3.3, 36.2)], 0.1, 4, 0.05)

    def sign(x, y, z): return np.maximum(np.minimum(np.maximum(tri(x, z), -(tri(x, z) + 0.8)), np.abs(np.maximum(np.abs(x) - 3.2, np.abs(z - 34.2) - 0.6))  - 0.3), np.abs(y + 128.3) - 0.35)
    Part('ejectsign', sign, (-5, -130, 32), (5, -126, 43), 'xb_dark', 0.15, 90)

    # The jewel: a shallow green lens in its seat.
    zj = float(dome(np.float32(0), np.float32(0))) - 4.4

    def jewel(x, y, z): return np.maximum(length(x, y, z - (zj + 3.6 - 190)) - 190, rod(x, y, z, (0, 0, zj), 33.2, 12, 2, 1.1))
    Part('jewel', jewel, (-36, -36, zj - 8), (36, 36, zj + 6), 'xb_green', 0.6, 420)

    # Ports: the black throats with their contacts' bridge.
    for cx in (-93.6, -57.7, 58.0, 94.0):
        y0 = -float(arc(cx))
        Part('throat', lambda x, y, z, cx=cx, y0=y0: box(x, y, z, (cx, y0 + 8.4, 22.5), (22, 2, 14), 0.4), (cx - 13, y0 + 6, 13), (cx + 13, y0 + 11, 32), 'xb_dark', 0.9, 12)
        Part('bridge', lambda x, y, z, cx=cx, y0=y0: box(x, y, z, (cx, y0 + 5.2, 23.2), (11.5, 6, 2.6), 0.5), (cx - 8, y0 + 1, 20), (cx + 8, y0 + 10, 27), 'xb_rib', 0.5, 40)

    # The back: louvres, the fan's grille, power, picture and network.
    Part('backwall', lambda x, y, z: box(x, y, z, (0, 110.5, 38), (230, 2.5, 58), 0.3), (-118, 107, 6), (118, 114, 70), 'xb_dark', 1.2, 30)
    def lou(x, y, z):
        x = -x                                                                       # seen from behind: power at the left, network at the right
        a = np.minimum.reduce([box(x, y, z, (0, 117.5, q), (230, 11, 3.0), 0.7) for q in (62.5, 56.0, 49.5, 43.0)])
        b = np.minimum.reduce([box(x, y, z, (-38, 117.0, q), (72, 11, 2.2), 0.6) for q in (36.5, 31.0, 25.5, 20.0, 14.5)])
        c = np.minimum.reduce([box(x, y, z, (-96, 117, 25), (38, 11, 29), 1.0), box(x, y, z, (58, 117, 25), (114, 11, 29), 1.0)])
        c = cut(c, rod(x, y, z, (-91, 123, 25), 9.0, 8, 1, 0.5), 0.3); c = cut(c, rod(x, y, z, (-101, 123, 25), 9.0, 8, 1, 0.5), 0.3)
        c = cut(c, box(x, y, z, (29, 123, 25), (31, 12, 11), 1.0), 0.4)
        return np.minimum(np.minimum(a, b), cut(c, box(x, y, z, (100, 123, 26), (15, 12, 13), 0.6), 0.4))
    Part('louvres', lou, (-118, 109, 5), (118, 125, 68), 'xb_rib', 0.7, 1500)
    Part('lan', lambda x, y, z: cut(box(x, y, z, (-100, 118.6, 26), (14.5, 8, 12.5), 0.4), box(x, y, z, (-100, 121, 26), (11.5, 8, 9), 0.3), 0.1), (-110, 113, 18), (-91, 124, 34), 'xb_steel', 0.5, 90)
    Part('av', lambda x, y, z: cut(box(x, y, z, (-29, 117.5, 25), (28, 6, 8), 0.8), box(x, y, z, (-29, 120, 25), (24, 6, 4.5), 0.4), 0.2), (-45, 112, 19), (-13, 122, 31), 'xb_dark', 0.6, 90)
    for q in (101, 91): Part('pin', lambda x, y, z, q=q: rod(x, y, z, (q - 1.0 * (1 if q > 95 else -1), 119.0, 25), 1.5, 6, 1, 0.5), (q - 4, 114, 21), (q + 4, 123, 29), 'xb_steel', 0.4, 40)

    # Its signs. The jewel: the wordmark let into it, dark with a bright edge; the switches' symbols; the sockets' names raised in the same plastic.
    word = art('p_Xbox', (0.36, 0, 1, 1), '#39463a'); Badge(outlined(word, 0.045, '#dff2d2'), (0, 0, zj + 4), (1, 0, 0), (0, 1, 0), 50.5, 'sunk', 0.25, gloss=0.9, name='wordmark')
    Badge(power_sign('#4c5054'), (0, -129, 19), (1, 0, 0), (0, 0, 1), 4.6, 'print', gloss=0.5, name='powersign')
    Badge(words('Audio Video\nInput/Output', 'helv', '#2a2b2d'), (-51, 123, 25), (-1, 0, 0), (0, 0, 1), 15, 'raised', 0.2, body='same', name='avword')
    Badge(words('100V-127V ~ 2.1A\n50/60 Hz', 'helv', '#c9cbcd'), (122, 127, 12.5), (-1, 0, 0), (0, 0, 1), 19, 'print', gloss=0.5, name='rating')
