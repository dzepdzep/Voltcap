"""
DualShock 3 (2007), black. 157 x 97 x 55 mm with its triggers. Measured on DualShock3WhiteFromFront (Commons, 5.95 px per mm at the face, seen
41 degrees from straight) and checked on PlayStation3-DualShock3.png and iFixit's picture; rear from DualShock3WhiteTopMarkings.
Its build is its own: two round pods, a bridge, two stick barrels and two separate, drooping grips.
"""
from dualsense import rounded_poly, pill
from kit import *

mat('d3_body', '#1a1b1d', 0.40, 0.035)
mat('d3_key', '#202124', 0.50, 0.04)
mat('d3_gloss', '#0e0f11', 0.18, 0.0, 0.5)
mat('d3_rubber', '#26272a', 0.60, 0.10)
mat('d3_green', '#3bb8a0', 0.4); mat('d3_red', '#dc5660', 0.4); mat('d3_blue', '#8b9fe6', 0.4); mat('d3_pink', '#d07fcb', 0.4)
mat('d3_home', '#8d9299', 0.14, 0.0, 0.6, 0.6)
mat('d3_lamp', '#5a1f22', 0.3)
mat('d3_steel', '#a9adb2', 0.3, metal=0.9)

POD = 47.5; STICK = (25.5, -26.0)


def taper(x, y, z, a, b, ra, rb, squash=0.86):
    """A round limb from [a] (radius [ra]) to [b] (radius [rb]), a little flatter than it is wide."""
    a = np.array(a, float); b = np.array(b, float); d = b - a; n = d @ d
    t = np.clip(((x - a[0]) * d[0] + (y - a[1]) * d[1] + (z - a[2]) * d[2]) / n, 0, 1); r = ra + (rb - ra) * t * t * (3 - 2 * t)
    return (length(x - a[0] - d[0] * t, y - a[1] - d[1] * t, (z - a[2] - d[2] * t) / squash) - r) * 0.93


def pad(at=None):
    arm = Flat([tuple(p) for p in rounded_poly([(4.7, 5.2), (4.7, -1.2), (0, -5.4), (-4.7, -1.2), (-4.7, 5.2)], 1.0)], 0.1, 5, 0.1)

    def body(x, y, z):
        X = np.abs(x)
        pod = rod(X, y, z, (POD, 0, -12.6), 25.4, 25.2, 2, 1.9)
        bridge = box(X, y, z, (0, -5.6, -14.4), (80, 46, 25.6), 2.6)
        grip = taper(X, y, z, (53.0, -6, -16.5), (60.3, -45.2, -31), 20.6, 17.2)
        barrel = rod(X, y, z, (STICK[0], STICK[1], -16.2), 17.8, 33.0, 2, 1.7)
        neck = box(X, y, z, (44.7, 18.5, -15.5), (24.5, 27, 22), 4.0)                      # the shoulder block
        a = union(pod, grip, 2.2); a = union(a, bridge, 1.6); a = union(a, neck, 2.0); a = union(a, barrel, 1.4)
        # The line between the two halves, dropping along the grips.
        s = -17.5 + 0.36 * np.minimum(y + 12, 0); skin = np.maximum(np.abs(z - s) - 0.28, -(a + 0.7)); a = cut(a, skin, 0.25)
        # A seam round each pod's face; the cross panel the keys stand in.
        a = cut(a, np.maximum(np.abs(length(X - POD, y) - 23.4) - 0.22, -0.5 - z), 0.25)
        cross = np.minimum(np.maximum(np.abs(X - POD) - 18.0, np.abs(y) - 7.3), np.maximum(np.abs(X - POD) - 7.3, np.abs(y) - 18.0))
        a = cut(a, np.maximum(cross, -0.45 - z), 0.35)
        # Wells for the sticks, seats for the small keys.
        a = cut(a, np.maximum(length(X - STICK[0], y - STICK[1]) - 12.6, -18 - z), 1.3)
        a = cut(a, np.maximum(length(x, y + 9.0) - 5.9, -2.6 - z), 0.4)
        for s0 in (-1, 1): a = cut(a, box(x, y, z, (s0 * 14.5, 1, -2), (8.0, 5.6, 5), 0.8), 0.3)
        # Shoulder openings, the socket, the lamps.
        a = cut(a, box(X, y, z, (44.7, 31.5, -12.4), (20.6, 9, 9.4), 1.6), 0.5)
        a = cut(a, box(x, y, z, (0, 18, -15), (9.5, 6, 5), 0.6), 0.3)
        return a
    Part('body', body, (-80, -65, -49), (80, 36, 3), 'd3_body', 0.52, 7200, at)

    for s in (-1, 1):
        cx = s * 44.7
        def one(x, y, z, cx=cx): return rim(np.maximum(np.abs(x - cx) - 9.7, np.abs(z + 12.4) - 4.2), np.abs(y - 29.5) - 4.4 + 0.012 * np.square(x - cx), 1.3)
        Part('one', one, (cx - 12, 24, -19), (cx + 12, 38, -6), 'd3_gloss', 0.45, 260, at)

        def two(x, y, z, cx=cx):
            t = np.clip((-19 - z) / 14, 0, 1); reach = 32 + 5.0 * t * t - 0.014 * np.square(x - cx)
            return both(rim(np.maximum(y - reach, 20 - y), np.abs(z + 26.6) - 7.0, 1.6), np.abs(x - cx) - 9.6 - 0.8 * t, 2.2)
        Part('two', two, (cx - 13, 16, -36), (cx + 13, 42, -17), 'd3_gloss', 0.45, 320, at)
        Part('small', (lambda x, y, z: rim(np.maximum(np.abs(x + 14.5) - 3.4, np.abs(y - 1) - 2.2), np.abs(z + 1.2) - 2.4, 0.6)) if s < 0 else
             (lambda x, y, z: rim(np.maximum(np.maximum(11.0 - x, x - 18.2), (np.abs(y - 1) - 2.9 + (x - 11) * 0.27) * 0.96), np.abs(z + 1.2) - 2.4, 0.5)),
             (s * 14.5 - 6, -4, -5), (s * 14.5 + 6, 6, 3), 'd3_key', 0.3, 110, at)
    Part('home', lambda x, y, z: both(rod(x, y, z, (0, -9, -1.4), 5.4, 3.4, 2, 0.4), length(x, y + 9, z + 18) - 18.6, 0.3), (-7, -16, -5), (7, -2, 3), 'd3_home', 0.35, 160, at)
    Part('socket', lambda x, y, z: box(x, y, z, (0, 16.2, -15), (6.6, 2, 2.6), 0.4), (-5, 13, -18), (5, 19, -12), 'd3_steel', 0.35, 24, at)
    for i in range(4): Part('lamp', lambda x, y, z, i=i: box(x, y, z, (14 + i * 3.6, 17.5, -13), (1.3, 1.0, 1.3), 0.2), (12 + i * 3.6, 16, -15), (16 + i * 3.6, 19, -11), 'd3_lamp', 0.25, 12, at)

    for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        cx = -POD + dx * 8.0; cy = dy * 8.0
        def key(x, y, z, dx=dx, dy=dy, cx=cx, cy=cy):
            a = arm(x - cx, (y - cy) * dy) if dy else arm(y - cy, (x - cx) * dx); up = (x - cx) * dx + (y - cy) * dy
            return rim(a, np.maximum(z - 2.9 - up * 0.10, -5 - z), 1.1)                 # each arm rises outwards
        Part('arm', key, (cx - 7, cy - 7, -5), (cx + 7, cy + 7, 5), 'd3_key', 0.33, 190, at)
    for n, (dx, dy, c) in enumerate(((0, 1, 'd3_green'), (0, -1, 'd3_blue'), (-1, 0, 'd3_pink'), (1, 0, 'd3_red'))):
        cx = POD + dx * 12.2; cy = dy * 12.2
        Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, 0.3), 5.9, 5.6, 2, 0.8), length(x - cx, y - cy, z + 36.9) - 40, 0.4), (cx - 7, cy - 7, -3), (cx + 7, cy + 7, 4), 'd3_gloss', 0.35, 220, at)

        def sign(x, y, z, n=n, cx=cx, cy=cy):
            X = x - cx; Y = y - cy
            if n == 0: d = np.abs(np.maximum(-Y - 1.9, np.abs(X) * 0.866 + Y * 0.5 - 1.9)) - 0.3
            elif n == 1: d = np.maximum(np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707 - 0.3, np.maximum(np.abs(X), np.abs(Y)) - 2.5)
            elif n == 2: d = np.abs(np.maximum(np.abs(X), np.abs(Y)) - 2.5) - 0.3
            else: d = np.abs(length(X, Y) - 2.9) - 0.3
            return np.maximum(d, np.abs(z + 36.9 - np.sqrt(np.maximum(1600 - X * X - Y * Y, 1))) - 0.1)
        Part('sign', sign, (cx - 4, cy - 4, 1), (cx + 4, cy + 4, 4), c, 0.16, 110, at)

    for s in (-1, 1):
        cx, cy = s * STICK[0], STICK[1]
        Part('ball', lambda x, y, z, cx=cx: np.maximum(length(x - cx, y - cy, z + 11) - 12.2, -18 - z), (cx - 13, cy - 13, -19), (cx + 13, cy + 13, 3), 'd3_rubber', 0.6, 260, at)

        def cap(x, y, z, cx=cx):
            q = length(x - cx, y - cy); stem = cone(x, y, z, (cx, cy, 3.5), 7.6, 6.2, 9, 2, 0.5)
            top = both(rod(x, y, z, (cx, cy, 9.2), 10.9, 5.4, 2, 2.1), length(x - cx, y - cy, z + 18.8) - 31.4, 1.2)   # a domed cap
            return union(top, stem, 1.4)
        Part('cap', cap, (cx - 13, cy - 13, -2), (cx + 13, cy + 13, 15), 'd3_rubber', 0.36, 560, at)
