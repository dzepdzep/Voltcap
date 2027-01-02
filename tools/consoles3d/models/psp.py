"""
PSP-1000 (2004/05), piano black. 170 x 74 x 23 mm (maker). Front measured on iFixit's straight photo (8.6 px per mm; looked at only); the back from
the PSP-1000 photos on Commons, approximate. Lies like a controller: x right, y up its face, z out of its screen.
"""
from dualsense import rounded_poly, pill
from kit import *

mat('pp_piano', '#0b0c0e', 0.06, 0.0, 1.0)
mat('pp_back', '#131417', 0.30, 0.02, 0.2)
mat('pp_key', '#15171b', 0.14, 0.0, 0.8)
mat('pp_silver', '#b4b9c0', 0.26, 0.0, 0.0, 0.85)
mat('pp_clear', '#c6d2dc', 0.10, 0.0, 0.8, 0.0, 0.0, 0.55)
mat('pp_screen', '#1a1f2a', 0.05, 0.0, 1.0)
mat('pp_sign', '#c3c9d0', 0.35)
mat('pp_rubber', '#33363b', 0.7, 0.05)
mat('pp_green', '#3fd0a0', 0.4, glow=0.8); mat('pp_amber', '#e0a93c', 0.4, glow=0.5)

SIDE = [(69, 36.7), (72.4, 34.6), (75.3, 30.3), (80.0, 20.5), (83.4, 11), (85, 1.5), (84.5, -9), (82.2, -18.5), (78.8, -26), (75.5, -30.4)]


def both_sides(p): return p + [(-x, y) for x, y in p[::-1]]


def pad(at=None):
    right = [tuple(p) for p in curve([(68, 36.75)] + SIDE, 60, closed=False)]
    face = Flat(both_sides([(0, 36.8)] + right + [(64.0, -30.9), (62.2, -31.5), (56.2, -36.0), (54, -36.9), (0, -36.9)]), 0.15, soft=0.35)
    loop = Flat([tuple(p) for p in rounded_poly([(-77, -28), (-71.5, -35.2), (-67, -37.0), (-52, -37.0), (-60, -27)], 2.0)], 0.15, 8, 0.2)
    eye = Flat([tuple(p) for p in rounded_poly([(-71.0, -31.0), (-67.0, -35.2), (-58.0, -35.2), (-62.5, -31.6), (-66, -31.0)], 1.0)], 0.1, 6, 0.1)
    corner = {s: Flat([tuple(p) for p in rounded_poly([(s * 55.0, 42), (s * 55.2, 36), (s * 59.0, 31.7), (s * 62.5, 30.2), (s * 90, 30.2), (s * 90, 42)][::s], 1.0)], 0.15, 6, 0.2) for s in (-1, 1)}

    def corners(x, y): return np.minimum(corner[1](x, y), corner[-1](x, y))

    def rounding(d, z, top, r):
        """Over the edge: the face falls away in a soft quarter."""
        a = d + r; b = z - top + r; return length(np.maximum(a, 0), np.maximum(b, 0)) + np.minimum(np.maximum(a, b), 0) - r
    PAD = (-66.2, 3.5); KEYS = (66.0, 3.5); NUB = (-65.9, -19.4)

    def front(x, y, z):
        d = face(x, y); a = np.maximum(rounding(d, z, 0, 2.6), -8.2 - z); a = cut(a, np.maximum(corners(x, y) - 0.25, -99 - z), 0.3)
        a = cut(a, np.maximum(length(x - PAD[0], y - PAD[1]) - 13.0, -2.6 - z), 0.35)
        for dx, dy in DIRS: a = cut(a, np.maximum(length(x - KEYS[0] - dx * 10, y - KEYS[1] - dy * 10) - 4.65, -2.5 - z), 0.3)
        a = cut(a, fine(np.maximum(np.maximum(np.abs(length(x - KEYS[0], y - KEYS[1]) - 10.2) - 0.16, -0.3 - z), -1)), 0.1)
        a = cut(a, np.maximum(length(x - NUB[0], y - NUB[1]) - 6.5, -2.5 - z), 0.5)
        a = cut(a, fine(np.maximum(np.abs(screen(x, y)) - 0.12, -0.25 - z)), 0.1)
        for f, cx in LOW: a = cut(a, np.maximum(f(x - cx, y + 31.5) - 0.35, -1.2 - z), 0.2)
        # The speaker's fine holes along the top.
        row = np.round((y - 34.0) / 1.25); gx = ((x + (row % 2) * 0.75) % 1.5) - 0.75; gy = (y - 34.0) - row * 1.25
        a = cut(a, fine(np.maximum(np.maximum(length(gx, gy) - 0.42, np.maximum(np.abs(row + 0.5) - 1.2, np.abs(x) - 55.5 + (34 - y) * 0.9)), -1.6 - z)), 0.1)
        for s in (-1, 1): a = cut(a, fine(np.maximum(pill(x, y, s * 56.5, -26.2, 4.2, 2.0), -0.5 - z)), 0.2)
        return a
    DIRS = ((0, 1), (0, -1), (1, 0), (-1, 0))
    screen = Flat(rounded(97.6, 55.6, 0.8, (-0.2, 2.5)), 0.12, 5, 0.1)
    moon = Flat([tuple(p) for p in rounded_poly([(-4.9, 2.1), (4.9, 2.1), (3.6, -0.9), (1.8, -2.4), (-1.8, -2.4), (-3.6, -0.9)], 1.1)], 0.08, 4, 0.1)

    def small(x, y): return pill(x, y, 0, 0, 5.4, 4.1)
    LOW = [(moon, -48.0), (small, -35.5), (small, -24.2), (small, 18.4), (small, 25.9), (moon, 36.6), (moon, 47.7)]
    Part('front', front, (-87, -39, -9), (87, 39, 1), 'pp_piano', 0.30, 5200, at)
    Part('screen', lambda x, y, z: np.maximum(screen(x, y) + 0.12, np.abs(z - 0.0) - 0.045), (-50, -27, -0.5), (50, 32, 0.5), 'pp_screen', 0.25, 30, at)
    Part('band', lambda x, y, z: rim(cut(np.minimum(face(x, y) + 0.1, loop(x, y)), eye(x, y), 0.5), np.abs(z + 10.0) - 1.9, 0.5), (-87, -39, -13), (87, 39, -7), 'pp_silver', 0.35, 1000, at)

    def rear(x, y, z):
        d = face(x, y); a = np.maximum(rounding(d + 0.2, -z, 22.4, 5.5), z + 11.8)
        q = length(x + 2, y - 2); a = cut(a, fine(np.maximum(np.abs(q - 33.2) - 0.35, z + 21.6)), 0.2); a = cut(a, fine(np.maximum(np.abs(box(x, y, z, (60, 2, -22), (30, 48, 90), 4)) - 0.25, z + 21.9)), 0.2)
        return cut(a, np.maximum(corners(x, y) + 2.0, -18 - z), 0.3)
    Part('rear', rear, (-87, -39, -24), (87, 39, -11), 'pp_back', 0.42, 1800, at)
    Part('ring', lambda x, y, z: rim(np.abs(length(x + 2, y - 2) - 30.6) - 1.8, np.abs(z + 22.4) - 0.5, 0.35), (-37, -33, -24), (33, 37, -21), 'pp_silver', 0.35, 420, at)

    # Clear shoulder keys.
    for s in (-1, 1):
        Part('shoulder', lambda x, y, z, s=s: np.maximum(rounding(np.maximum(face(x, y), corner[s](x, y)), z, 0, 2.2), -9.6 - z), (min(s * 54, s * 78), 29, -11), (max(s * 54, s * 78), 38, 1), 'pp_clear', 0.3, 360, at)

    arm = Flat([tuple(p) for p in rounded_poly([(4.1, 4.9), (4.1, -0.9), (0, -4.9), (-4.1, -0.9), (-4.1, 4.9), (0, 5.5)], 1.0)], 0.08, 4, 0.08)
    for dx, dy in DIRS:
        cx = PAD[0] + dx * 7.2; cy = PAD[1] + dy * 7.2
        def key(x, y, z, dx=dx, dy=dy, cx=cx, cy=cy):
            a = arm(x - cx, (y - cy) * dy) if dy else arm(y - cy, (x - cx) * dx); a = np.maximum(a, length(x - PAD[0], y - PAD[1]) - 12.5)
            return rim(a, np.maximum(z - 1.1 - 0.05 * ((x - cx) * dx + (y - cy) * dy), -3 - z), 0.8)
        Part('arm', key, (cx - 6.5, cy - 6.5, -4), (cx + 6.5, cy + 6.5, 3), 'pp_key', 0.25, 190, at)
        tx = PAD[0] + dx * 8.8; ty = PAD[1] + dy * 8.8
        def mark(x, y, z, dx=dx, dy=dy, tx=tx, ty=ty, cx=cx, cy=cy):
            u = (x - tx) * dx + (y - ty) * dy; w = np.abs((x - tx) * dy) + np.abs((y - ty) * dx); d = np.abs(np.maximum(-u - 0.7, u * 0.707 + w * 0.707 - 0.72)) - 0.13
            return np.maximum(d, np.abs(z - 1.1 - 0.05 * ((x - cx) * dx + (y - cy) * dy)) - 0.08)
        Part('mark', mark, (tx - 2.5, ty - 2.5, 0.5), (tx + 2.5, ty + 2.5, 2.2), 'pp_sign', 0.09, 50, at)
    Part('well', lambda x, y, z: rod(x, y, z, (*PAD, -2.5), 12.9, 1.2, 2, 0.1), (PAD[0] - 14, PAD[1] - 14, -4), (PAD[0] + 14, PAD[1] + 14, -1), 'pp_back', 0.5, 40, at)

    for n, (dx, dy) in enumerate(DIRS):
        cx = KEYS[0] + dx * 10; cy = KEYS[1] + dy * 10
        Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, -0.6), 4.4, 4.6, 2, 0.6), length(x - cx, y - cy, z + 18.1) - 20, 0.3), (cx - 5.5, cy - 5.5, -4), (cx + 5.5, cy + 5.5, 3), 'pp_key', 0.25, 230, at)

        def sign(x, y, z, n=n, cx=cx, cy=cy):
            X = x - cx; Y = y - cy
            if n == 0: d = np.abs(np.maximum(-Y - 1.25, np.abs(X) * 0.866 + Y * 0.5 - 1.2)) - 0.16
            elif n == 1: d = np.maximum(np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707 - 0.16, np.maximum(np.abs(X), np.abs(Y)) - 1.45)
            elif n == 2: d = np.abs(length(X, Y) - 1.65) - 0.16
            else: d = np.abs(np.maximum(np.abs(X), np.abs(Y)) - 1.4) - 0.16
            return np.maximum(d, np.abs(z + 18.1 - np.sqrt(np.maximum(400 - X * X - Y * Y, 1))) - 0.07)
        Part('sign', sign, (cx - 2.5, cy - 2.5, 0.8), (cx + 2.5, cy + 2.5, 2.2), 'pp_sign', 0.1, 100, at)

    def nub(x, y, z):
        X = x - NUB[0]; Y = y - NUB[1]; a = both(rod(x, y, z, (*NUB, 0.6), 5.7, 3.4, 2, 1.0), 23.6 - length(X, Y, z - 25.2), 0.3)
        u = (X + Y) * 0.707; v = (X - Y) * 0.707; return a + 0.10 * np.maximum(np.cos(u * 5.7), np.cos(v * 5.7)) * (z > 1.2)
    Part('nub', nub, (NUB[0] - 7, NUB[1] - 7, -2), (NUB[0] + 7, NUB[1] + 7, 4), 'pp_rubber', 0.2, 420, at)
    Part('stem', lambda x, y, z: rod(x, y, z, (*NUB, -1.5), 3.5, 3, 2, 0.2), (NUB[0] - 5, NUB[1] - 5, -4), (NUB[0] + 5, NUB[1] + 5, 1), 'pp_rubber', 0.4, 30, at)
    for f, cx in LOW: Part('low', lambda x, y, z, f=f, cx=cx: rim(f(x - cx, y + 31.5), np.maximum(z - 0.35, -2 - z), 0.35), (cx - 6, -35.5, -2.5), (cx + 6, -28, 1), 'pp_key', 0.2, 90, at)
    for cx, w in ((-35.5, 0), (-24.2, 1)):
        Part('sign', lambda x, y, z, cx=cx, w=w: np.maximum(np.minimum(np.maximum(np.abs(x - cx) - 0.9, np.abs(y + 31.5) - 0.13), np.maximum(np.abs(y + 31.5) - 0.9, np.abs(x - cx) - 0.13) if w else 9), np.abs(z - 0.35) - 0.06), (cx - 1.5, -33, 0), (cx + 1.5, -30, 0.7), 'pp_sign', 0.09, 24, at)
    for cx, cy, m in ((-80.6, -14.3, 'pp_amber'), (-77.4, -22.1, 'pp_green'), (80.4, -14.5, 'pp_green'), (77.2, -22.3, 'pp_amber')):
        Part('lamp', lambda x, y, z, cx=cx, cy=cy: length(x - cx, y - cy, (z + 0.1) * 2) - 0.55, (cx - 1, cy - 1, -1), (cx + 1, cy + 1, 1), m, 0.15, 24, at)
    # Its signs, white print under the clear front; the three letters cut into the metal ring's middle behind.
    W = '#c8ccd0'
    Badge(art('i_ps', colour=W), (-57.5, 25.3, 2), (1, 0, 0), (0, 1, 0), 6.0, 'print', gloss=0.9, name='emblem', frame=at)
    Badge(art('i_sony', colour=W), (61.0, 24.6, 2), (1, 0, 0), (0, 1, 0), 14.6, 'print', gloss=0.9, name='maker', frame=at)
    Badge(art('i_psp', colour=W), (-3, -31.6, 2), (1, 0, 0), (0, 1, 0), 21, 'print', gloss=0.9, name='name', frame=at)
    for t, cx, w in (('HOME', -48, 5.6), ('VOL', -29.8, 3.0), ('SELECT', 36.6, 5.8), ('START', 47.7, 5.2)): Badge(words(t, 'helv', W), (cx, -31.5, 2), (1, 0, 0), (0, 1, 0), w, 'print', gloss=0.9, name='word', frame=at)
    Badge(words('POWER', 'helv', '#4fb7a0', 1.1), (73.0, -16.4, 2), (1, 0, 0), (0, 1, 0), 7.2, 'print', gloss=0.9, name='power', frame=at)
    Badge(words('HOLD', 'helv', W, 1.1), (70.5, -23.0, 2), (1, 0, 0), (0, 1, 0), 5.8, 'print', gloss=0.9, name='hold', frame=at)
    Badge(art('i_psp', colour='#b9bdc0'), (-2, 2, -28), (-1, 0, 0), (0, 1, 0), 37, 'print', gloss=0.7, name='backname', frame=at)
    Badge(words('UMD', 'helv', '#b9bdc0', 1.2), (-29, 32.0, -28), (-1, 0, 0), (0, 1, 0), 8, 'print', gloss=0.6, name='umd', frame=at)
    Badge(words('\u266a', '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', W), (25.9, -31.5, 2), (1, 0, 0), (0, 1, 0), 1.5, 'print', gloss=0.9, name='note', frame=at)
    Badge(drawn(lambda x, y: np.abs(rim(np.abs(x) - 0.9, np.abs(y) - 0.75, 0.5)) - 0.14, 2.4, 2.2, W), (18.4, -31.5, 2), (1, 0, 0), (0, 1, 0), 2.1, 'print', gloss=0.9, name='light', frame=at)


def stand(): cradle(170, 74, 23)
