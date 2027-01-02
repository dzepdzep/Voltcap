"""
PlayStation 3, first model (CECHA01, 2006). 325 x 274 x 98 mm (maker). From the side it is a lens on a base: read off iFixit guide 48134's straight
side photo (3.57 px per mm), the top view of guide 1260 and Evan-Amos' CECHA01 three-quarter views (public domain).
"""
from kit import *

mat('p3_piano', '#0a0a0c', 0.07, 0.0, 1.0)
mat('p3_satin', '#131416', 0.34, 0.02)
mat('p3_dark', '#050506', 0.7)
mat('p3_chrome', '#c9ccd1', 0.12, 0.0, 0.0, 1.0)
mat('p3_mirror', '#5c6067', 0.05, 0.0, 0.4, 1.0)
mat('p3_mark', '#c6cad0', 0.35)
mat('p3_red', '#c0262c', 0.4, glow=0.35)

HW = 162.5


def top(y): return 98 - 26.5 * ((np.asarray(y, float) - 150) / 124.0) ** 2


def console():
    ys = np.linspace(37, 272, 60)
    low = curve([(273, 67), (262, 50), (240, 32), (205, 17), (165, 9.5), (125, 9), (85, 12.5), (50, 18.5), (26, 24)], 60, closed=False)
    lens = Flat([(y, top(y)) for y in ys] + [(274, 70.5)] + [tuple(p) for p in low] + [(2, 29.5), (0, 31), (0, 37.2), (1, 38.2), (30, 45.5), (34.5, 73.0)], 0.25, 12, 1.0)
    door = Flat([(0.2, 39.4), (30.4, 46.8), (34.0, 73.2), (1.2, 47.8), (0.2, 46.6)], 0.2, 12, 0.3)

    def grid(a, b, pa, pb, w): return np.maximum(np.abs((a % pa) - pa / 2), np.abs((b % pb) - pb / 2)) - w

    def shell(x, y, z):
        a = rim(lens(y, z), np.abs(x) - HW, 1.1)
        a = cut(a, np.maximum(np.abs(z - 57.5 + np.square((y - 150) / 124) * 3) - 0.45, np.maximum(HW - 0.9 - np.abs(x), 40 - y)), 0.3)          # the seam along both sides
        a = cut(a, np.maximum(np.abs(z - 38.6 - y * 0.24) - 0.5, np.maximum(x + 3, y - 32)), 0.3)
        # The right side breathes: fine holes in two fields.
        t = top(y); side = np.maximum(HW - 5 - x, np.maximum(np.maximum(z - t + 6, 61 - z), np.maximum(66 - y, y - 252)))
        side2 = np.maximum(HW - 5 - x, np.maximum(np.maximum(z - 53, lens(y, z) + 7), np.maximum(66 - y, y - 244)))
        return cut(a, np.maximum(np.minimum(side, side2), grid(y, z, 4.6, 4.6, 1.35)), 0.25)
    Part('shell', shell, (-165, -2, 6), (165, 276, 100), 'p3_piano', 0.8, 6000)

    def flap(x, y, z):
        a = rim(door(y, z), np.maximum(-HW - x, x + 2.5 - (z - 47) * 0.22), 0.9)
        for i in (-1, 0, 1): a = cut(a, rod(x, y, z, (-83 + i * 4.2, 0.4, 43.2), 0.9, 2.4, 1, 0.2), 0.2)
        return a
    Part('flap', flap, (-165, -2, 36), (6, 37, 76), 'p3_piano', 0.55, 700)
    # The bright line across, and the mirror with the slot for the disc.
    Part('line', lambda x, y, z: rim(np.maximum(np.abs(y - 36.4) - 2.7, np.abs(z - top(y) + 1.3) - 2.0), np.abs(x) - HW - 0.25, 0.5), (-165, 30, 66), (165, 42, 82), 'p3_chrome', 0.5, 260)

    def mirror(x, y, z):
        plane = y - (30.0 + (z - 46) * 0.16); a = rim(np.maximum(np.abs(z - 58.8) - 12.4, np.abs(plane) - 1.1), np.abs(x - 83) - 78.0, 0.5)
        return cut(a, np.maximum(np.maximum(np.abs(z - 66.0) - 1.7, np.abs(x - 82) - 68), np.abs(plane) - 3), 0.3)
    Part('mirror', mirror, (2, 26, 44), (164, 37, 74), 'p3_mirror', 0.5, 420)
    Part('slot', lambda x, y, z: box(x, y, z, (82, 34.2, 66), (138, 2.6, 5), 0.3), (10, 32, 62), (154, 37, 70), 'p3_dark', 0.7, 24)

    # Marks on the shelf: eject and power (signs only, no maker's name).
    def shelf(x, y): return 38.0 + y * 0.245
    def eject(x, y, z):
        X = x - 84; Y = y - 13; tri = np.maximum(np.abs(X) * 0.75 + Y * 0.66 - 2.5, -Y - 0.6); bar = np.maximum(np.abs(X) - 3.0, np.abs(Y + 2.4) - 0.8)
        d = np.abs(np.minimum(tri, bar)) - 0.28; return np.maximum(d, np.abs(z - shelf(x, y)) - 0.35)

    def power(x, y, z):
        X = x - 140; Y = y - 13; q = length(X, Y); d = np.minimum(np.maximum(np.abs(q - 3.0) - 0.35, np.maximum(0, Y - np.abs(X) * 1.6)), np.maximum(np.abs(X) - 0.35, np.abs(Y - 2.4) - 2.0))
        return np.maximum(d, np.abs(z - shelf(x, y)) - 0.35)
    Part('lamp', lambda x, y, z: np.minimum(box(x, y, z, (128, 0.2, 34), (1.3, 1, 5), 0.2), box(x, y, z, (134, 0.2, 34), (1.3, 1, 5), 0.2)), (126, -1, 30), (136, 1.5, 38), 'p3_red', 0.25, 24)

    # Its signs. The name across the back of the curve, to be read standing up on its side; the coloured emblem on the mirror; eject, power and the maker on the shelf.
    def over(P, n):                                                                            # the name follows the curve: looked down at it along the curve's own slope
        return P, np.repeat(np.array([[0.0, 0.0, -1.0]]), len(P), 0)
    Badge(art('s_ps3', colour='#a9adb0'), (0, 138, 110), (0, -1, 0), (1, 0, 0), 152, 'print', gloss=0.6, name='name', reach=70, bend=over)
    Badge(art('p_PS1'), (83, 20, 57.5), (1, 0, 0), (0, 0, 1), 10.5, 'print', gloss=0.9, name='emblem', reach=5)
    Badge(eject_sign('#c9cdd0'), (84, 14, 41), (1, 0, 0), (0, 1, 0), 7, 'print', gloss=0.7, name='ejectsign')
    Badge(beside(words('I/', 'helv', '#c9cdd0'), power_sign('#c9cdd0'), gap=0.1), (134, 14, 41), (1, 0, 0), (0, 1, 0), 12, 'print', gloss=0.7, name='powersign')
    Badge(art('i_sony', colour='#b9bdc0'), (150, 18, 42), (0, -1, 0), (1, 0, 0), 16, 'print', gloss=0.7, name='maker')

    def base(x, y, z):
        a = np.maximum(box(x, y, z, (0, 156, 15), (286, 214, 30), 1.2), lens(y, z) * 0 + z - 29)
        a = union(a, box(x, y, z, (0, 154, 4.5), (290, 222, 9), 1.0), 0.6)
        front = np.maximum(np.maximum(np.abs(x) - 132, np.abs(z - 19.5) - 8.5), y - 54); a = cut(a, np.maximum(front, grid(x, z - 11, 8.5, 8.5, 2.9)), 0.3)
        back = np.maximum(np.maximum(np.abs(x + 30) - 100, np.abs(z - 16) - 11), 258 - y); return cut(a, np.maximum(back, grid(x, z - 5, 7.5, 7.5, 2.6)), 0.3)
    Part('base', base, (-147, 41, -0.5), (147, 267, 31), 'p3_satin', 0.75, 3000)
    Part('hollow', lambda x, y, z: box(x, y, z, (0, 156, 15), (270, 200, 20), 0.5), (-138, 54, 3), (138, 258, 27), 'p3_dark', 2.0, 20)

    # The back: a straight wall under the lens with its sockets.
    def rear(x, y, z):
        a = np.maximum(box(x, y, z, (0, 252, 38), (300, 24, 40), 1.0), lens(y, z) - 0.0); a = np.maximum(a, -99)
        for cx, w, h in REAR: a = cut(a, box(x, y, z, (cx, 264, 38), (w, 8, h), 0.6), 0.3)
        return a
    REAR = [(112, 24, 17), (60, 16, 7), (30, 15, 13), (2, 12, 9), (-26, 24, 8)]
    Part('rear', rear, (-152, 238, 16), (152, 266, 60), 'p3_satin', 0.8, 300)
