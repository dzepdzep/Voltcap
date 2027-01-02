"""
PlayStation Vita (PCH-1000, 2011), crystal black. 182 x 83.5 x 18.6 mm (maker). Measured on iFixit 7872's straight front (3.4 px per mm), checked on PlayStation-Vita-1101-FL (Evan-Amos, public
domain); back from iFixit 7872's second photo, approximate in its small print.
"""
from dualsense import rounded_poly, pill
from kit import *

SETS = {'psvita': dict(console=('psvita_hand', 0, 0, 0), hand=(82, 18.6), stand='psvita_stand', pad=None, cam=(-20, 18, 1.0))}
mat('pv_face', '#0c0d0f', 0.07, 0, 1.0); mat('pv_back', '#17181a', 0.38, 0.03); mat('pv_silver', '#a9aeb5', 0.28, 0, 0, 0.85); mat('pv_key', '#191a1d', 0.16, 0, 0.7); mat('pv_bed', '#232427', 0.35, 0.02)
mat('pv_screen', '#10141d', 0.04, 0, 1.0); mat('pv_clear', '#cfd8df', 0.10, 0, 0.8, 0, 0, 0.5); mat('pv_rubber', '#2a2b2e', 0.6, 0.03); mat('pv_ring', '#8d9299', 0.2, 0, 0, 0.9)


def oval(x, y, g=0.0): return length(np.maximum(np.abs(x) - 50, 0), y) - 41 - g


def hand(at=None):
    def plate(x, y): return np.maximum(union(np.maximum(np.abs(x) - 58.5, np.abs(y) - 41), length(np.maximum(np.abs(x) - 50, 0) * 0.855, y) - 34.6, 4.0), oval(x, y, -0.9))
    DP = (-73.5, 14.3); FA = (73.8, 15.2); SL = (-69.6, -7.3); SR = (70.0, -7.3)
    def bed(x, y, c, s): return union(length(x - c[0], y - c[1]) - 12.2, length(x - s[0], y - s[1]) - 8.6, 6.0)
    def front(x, y, z):
        a = rim(plate(x, y), np.maximum(z, -5.4 - z), 0.8)
        for c, s in ((DP, SL), (FA, SR)): a = cut(a, np.maximum(bed(x, y, c, s), -1.5 - z), 0.2)
        for cx, cy, w, h in ((-72, -24.2, 13.4, 6.8), (67.4, -22.8, 9.6, 5.0), (77.3, -22.8, 9.6, 5.0)): a = cut(a, np.maximum(length((x - cx) / (w / 2), (y - cy) / (h / 2)) * h / 2 - h / 2, -2 - z), 0.2)
        for s in (-84.0, 84.0):
            for i in range(3):
                for j in range(2): a = cut(a, fine(np.maximum(length(x - s - (i - 1) * 2.6, y + 8.4 - (j - 0.5) * 2.6) - 0.75, -2 - z)), 0.1)
        a = cut(a, np.maximum(length(x - 63.3, y - 26) - 2.3, -0.6 - z), 0.1); return cut(a, fine(np.maximum(np.abs(screen(x, y)) - 0.1, -0.2 - z)), 0.08)
    screen = Flat(rounded(110.6, 62.7, 0.5, (0, 4.6)), 0.15, 5, 0.1)
    Part('face', front, (-92, -43, -6), (92, 43, 1), 'pv_face', 0.34, 3600, at)
    Part('screen', lambda x, y, z: np.maximum(screen(x, y) + 0.12, np.abs(z) - 0.05), (-57, -28, -0.5), (57, 38, 0.5), 'pv_screen', 0.3, 30, at)
    for n, (c, s) in enumerate(((DP, SL), (FA, SR))): Part('bed', lambda x, y, z, c=c, s=s: np.maximum(bed(x, y, c, s) + 0.1, np.abs(z + 2.1) - 1.2), (min(c[0], s[0]) - 14, -18, -4), (max(c[0], s[0]) + 14, 29, 0), 'pv_bed', 0.4, 120, at)
    # The metal band: whole round the middle, open loops at the lower corners, and the clear keys in the upper ones.
    def loops(x, y): return np.maximum(np.maximum(plate(x, y) + -1.2, oval(x, y, -2.6)), np.maximum(y + 24, 59 - np.abs(x)))
    def band(x, y, z):
        a = rim(oval(x, y, 0), np.abs(z + 7.0) - 2.2, 0.9); a = cut(a, np.maximum(-loops(x, y) * -1, -99), 0.6); return cut(a, np.maximum(np.maximum(plate(x, y) - 0.6, -99) * -1, 30.4 - y), 0.3)
    Part('band', band, (-93, -43, -10), (93, 43, -4), 'pv_silver', 0.35, 1500, at)
    for s in (-1, 1): Part('shoulder', lambda x, y, z, s=s: both(rim(oval(x, y, 0), np.maximum(z + 1.2, -10.5 - z), 1.6), np.maximum(-(plate(x, y) - 0.5), np.maximum(30.6 - y, 50 - s * x)), 0.4), (min(s * 48, s * 88), 26, -12), (max(s * 48, s * 88), 43, 0), 'pv_clear', 0.3, 300, at)
    def rear(x, y, z):
        d = oval(x, y, -0.5); a = rim(d, np.maximum(z + 8.6, -18.6 - z), 4.4); a = cut(a, loops(x, y), 0.6)
        t = pill(x, y, 0, 2, 104, 52); a = cut(a, np.maximum(np.abs(t) - 0.3, z + 18.2), 0.2)
        for s in (-1, 1): a = cut(a, np.maximum(length((x - s * 69) / 14, (y + 6) / 22) * 14 - 14, z + 17.6), 1.0)
        return cut(a, np.maximum(length(x, y - 34) - 3.0, z + 18.2), 0.2)
    Part('rear', rear, (-92, -43, -20), (92, 43, -8), 'pv_back', 0.42, 2200, at)
    Part('eye', lambda x, y, z: rod(x, y, z, (0, 34, -18.3), 2.4, 0.8, 2, 0.2), (-4, 30, -20), (4, 38, -17), 'pv_face', 0.2, 60, at)
    def cross(x, y, z):
        X = np.abs(x - DP[0]); Y = np.abs(y - DP[1]); d = np.minimum(np.maximum(X - 10.2, Y - 3.7), np.maximum(X - 3.7, Y - 10.2)); q = np.maximum(X, Y)
        return rim(d + 0.3, np.maximum(z - 0.9 - 0.06 * q, -3 - z), 0.9)
    Part('cross', cross, (DP[0] - 12, DP[1] - 12, -4), (DP[0] + 12, DP[1] + 12, 3), 'pv_key', 0.25, 420, at)
    for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)): Badge(drawn(lambda X, Y: np.abs(np.maximum(-Y - 0.6, np.abs(X) * 0.8 + Y * 0.6 - 0.6)) - 0.13, 2.4, 2.2, '#7e8287'), (DP[0] + dx * 7.4, DP[1] + dy * 7.4, 5), (dy, -dx, 0), (dx, dy, 0), 2.6, 'print', gloss=0.8, name='pointer', frame=at)
    for n, dx, dy in ((0, 0, 1), (1, 0, -1), (3, -1, 0), (2, 1, 0)):
        cx = FA[0] + dx * 7.8; cy = FA[1] + dy * 7.8
        Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, -0.6), 3.55, 4.2, 2, 0.6), length(x - cx, y - cy, z + 17.6) - 19.2, 0.3), (cx - 5, cy - 5, -4), (cx + 5, cy + 5, 3), 'pv_key', 0.25, 160, at); put(ps_sign(n, '#c9ced3', 0.17), (cx, cy, 5), 4.1, gloss=0.9, name='sign', frame=at)
    for c in (SL, SR):
        Part('ring', lambda x, y, z, c=c: rim(np.abs(length(x - c[0], y - c[1]) - 7.9) - 0.55, np.abs(z + 0.2) - 0.7, 0.3), (c[0] - 10, c[1] - 10, -2), (c[0] + 10, c[1] + 10, 2), 'pv_ring', 0.22, 160, at)
        def stick(x, y, z, c=c):
            q = length(x - c[0], y - c[1]); a = union(rim(q - 6.6, np.abs(z - 2.6) - 1.3, 1.0), np.maximum(q - 5.2, np.abs(z - 0) - 2.6), 1.0); return cut(a, length(q, z - 13.6) - 10.6, 0.5)
        Part('stick', stick, (c[0] - 8, c[1] - 8, -4), (c[0] + 8, c[1] + 8, 5), 'pv_rubber', 0.25, 320, at)
    for cx, cy, w, h, t, tw in ((-72, -24.2, 12.6, 6.0, None, 0), (67.4, -22.8, 9.0, 4.4, 'SELECT', 6.2), (77.3, -22.8, 9.0, 4.4, 'START', 5.4)):
        Part('small', lambda x, y, z, cx=cx, cy=cy, w=w, h=h: rim(length((x - cx) / (w / 2), (y - cy) / (h / 2)) * h / 2 - h / 2, np.abs(z + 0.5) - 1.4, 0.5), (cx - w / 2 - 1, cy - h / 2 - 1, -3), (cx + w / 2 + 1, cy + h / 2 + 1, 2), 'pv_key', 0.22, 120, at)
        if t: put(words(t, 'helvb', '#d5d9dd'), (cx, cy, 4), tw, gloss=0.8, frame=at)
    W = '#d9dde0'
    put(art('i_ps', colour=W), (-72, -24.2, 4), 5.4, gloss=0.9, name='emblem', frame=at); put(art('i_sony', colour=W), (-65.6, 28.6, 3), 13.2, gloss=0.9, name='maker', frame=at); put(art('i_vita', colour=W), (0, -32.6, 3), 20.8, gloss=0.9, name='mark', frame=at)
    put(art('i_sony', colour='#5a5d62'), (0, -32.5, -22), 11, 'down', gloss=0.5, name='maker', frame=at)
    for i in range(-3, 4):
        for j in range(-1, 2): put(ps_sign((i + j * 2) % 4, '#2c2e32', 0.16), (i * 14 + (7 if j % 2 else 0) - 3, 2 + j * 15, -22), 7.5, 'down', gloss=0.55, name='pattern', frame=at, patch=True)
    Part('jack', lambda x, y, z: rod(x, y, z, (20, -40.7, -9.5), 2.6, 1.4, 1, 0.2), (16, -43, -13), (24, -39, -6), 'k_deep', 0.3, 50, at); Part('port', lambda x, y, z: box(x, y, z, (2, -40.6, -9.5), (17, 1.4, 2.8), 0.3), (-8, -43, -12), (12, -39, -7), 'k_deep', 0.3, 20, at)


def stand(): cradle(182, 82, 18.6)
