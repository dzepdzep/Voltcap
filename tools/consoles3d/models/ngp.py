"""
SNK Neo Geo Pocket (1998, "carbon black") and Neo Geo Pocket Color (1999). 125 x 76 x 27 mm and 130 x 80 x 30 mm.
Faces straightened from Neo-Geo-Pocket-Anthra-Left (Evan-Amos, public domain) and Neo_Geo_Pocket_Color_Front. The first model's outer size is an estimate from its picture (+-3 mm);
the back is approximate.
"""
import functools
from kit import *

SETS = {'ngp': dict(console=('ngp_hand', 0, 0, 0), hand=(76, 27), stand='ngp_stand', pad=None, cam=(-20, 18, 1.0)), 'ngpc': dict(console=('ngp_color', 0, 0, 0), hand=(80, 30), stand='ngp_stand', pad=None, cam=(-20, 18, 1.0))}
mat('np_case', '#4b4e57', 0.3, 0.006, 0.35); mat('np_low', '#2e2f35', 0.42, 0.03); mat('np_glass', '#0a0a0b', 0.07, 0, 1.0); mat('np_frame', '#26221f', 0.3, 0.02); mat('np_lcd', '#8b8d86', 0.22, 0, 0.5); mat('np_key', '#232427', 0.34, 0.01); mat('np_ring', '#3b3d45', 0.25, 0.005, 0.4); mat('np_deep', '#08080a', 0.8); mat('np_led', '#5a1512', 0.2, 0, 0.6)
ORANGE = '#cf5a2e'


def both_marks():
    """The makers' mark: white letters, the running P and its rays in orange."""
    a = art('s_ngp').copy(); sat = a[..., :3].max(-1) - a[..., :3].min(-1); k = np.clip((sat - 0.15) * 6, 0, 1)[..., None]; c = np.array([0.81, 0.33, 0.17], F); a[..., :3] = a[..., :3] * (1 - k) + c * k; return a


def hand(at=None, color=False):
    C = color; HW = 65.0 if C else 62.5; YT = 38.6 if C else 36.4; YB = -40.2 if C else -38.9; T = 30.0 if C else 27.0; TF = -11.0
    STK = (-46.8, 5.6) if C else (-44.2, 8.0); PW = (-54.0, 25.0) if C else (-51.0, 27.8); LED = (-41.8, 24.8) if C else (-38.2, 27.9); OPT = (52.7, 30.6) if C else (51.9, 29.3); A, B = ((40.6, 5.8), (52.8, 14.4)) if C else ((38.3, 6.0), (50.8, 14.8)); SP = (-46.8, -19.4) if C else (-45.2, -17.5)
    DOT = [(x, y) for x in ((38.7, 46.7, 54.7) if C else (35.5, 43.4, 51.3)) for y in ((-11, -19.2, -27.5) if C else (-6.3, -15.3, -24.6))]
    FR = (32.0, 35.6, -28.0) if C else (29.8, 34.6, -23.6)                                                          # the window's frame: half width, top, bottom
    def plan(x, y, g=0.0):
        a = np.abs(x); yt = YT - 2.4 * np.clip((a - 48) / 16, 0, 1.2) ** 2; yb = YB + 3.6 * (a / HW) ** 2; d = both(a - HW + 0.012 * np.maximum(y, 0), yb - y, 12.0); return both(d, y - yt, 2.5) + g
    def zt(x, y):
        z = -0.35 * (np.abs(x) / 60) ** 2; u = np.clip((-25.0 - y) / 15, 0, 1); return z - 6.5 * u ** 2
    def win(x, y, g=0.0): return both(both(np.abs(x) - FR[0] - g, y - FR[1] - g, 2.0 if C else 1.0), FR[2] - g - 0.9 * (1 - (x / 32) ** 2) - y, 2.0 if C else 1.0)
    def front(x, y, z):
        p = plan(x, y); q = np.maximum(p + 3.2, 0); t = zt(x, y) - (3.2 - np.sqrt(np.maximum(10.24 - np.minimum(q, 3.2) ** 2, 0))); d = np.maximum(np.maximum(p, (z - t) * 0.92), TF - z)
        if C: d = union(d, np.maximum(np.maximum(win(x, y, 1.0), z - 0.9), -4 - z), 1.0); d = cut(d, np.maximum(np.abs(np.abs(x) - 61.2) - 0.3, np.maximum(t - 0.6 - z, -36 - y)), 0.15)
        d = cut(d, np.maximum(win(x, y, 0.15), -2.4 - z), 0.1)
        r = length(x - STK[0], y - STK[1]); d = cut(d, np.maximum(r - 10.9 + 0.30 * np.maximum(-z, 0), -3.2 - z), 0.35); d = cut(d, np.maximum(r - 9.3, -7 - z), 0.2)
        ang = np.arctan2(y - STK[1], x - STK[0]); k = np.abs((ang / (math.pi / 4) + 0.5) % 1 - 0.5) * (math.pi / 4) * r; d = cut(d, np.maximum(np.maximum(k - 0.75, np.abs(r - 11.0) - 0.9), -1.1 - z), 0.1)
        d = cut(d, np.maximum(rounded2(x - PW[0], y - PW[1], 10.4, 5.2, 2.6), -4 - z), 0.35); d = cut(d, np.maximum(length(x - LED[0], y - LED[1]) - 1.8, -1.6 - z), 0.25); d = cut(d, np.maximum(np.maximum(np.abs(y - PW[1]) - 0.3, np.abs(x - (PW[0] + LED[0]) / 2) - 4.5), -0.6 - z), 0.05)
        d = cut(d, np.maximum(length(x - OPT[0], y - OPT[1]) - 3.1, -4 - z), 0.3)
        if C: m = ((A[0] + B[0]) / 2, (A[1] + B[1]) / 2); u = ((x - m[0]) * 0.817 + (y - m[1]) * 0.576, -(x - m[0]) * 0.576 + (y - m[1]) * 0.817); rr = length(np.maximum(np.abs(u[0]) - 6.5, 0), u[1]) - 7.2; d = cut(d, np.maximum(rr + 0.9 * np.maximum(-z, 0) * 0, -2.0 + 0.0 * x - z + np.maximum(rr + 5, 0) * 0.34), 0.5)
        for cx, cy in (A, B): d = cut(d, np.maximum(length(x - cx, y - cy) - 5.15, -5 - z), 0.3)
        gx = np.clip(np.round((x - SP[0]) / 2.33), -2, 2); gy = np.clip(np.round((y - SP[1]) / 2.33 - 0.5), -2, 1) + 0.5; d = cut(d, fine(np.maximum(length(x - SP[0] - gx * 2.33, y - SP[1] - gy * 2.33) - 0.72, -2.5 - z)), 0.1)
        dots = functools.reduce(np.minimum, [length(x - a, y - b, z - zt(a, b) + 0.5) for a, b in DOT]) - 0.95; return union(d, fine(dots), 0.1)
    Part('front', front, (-67, -43, TF - 1), (67, 41, 2), 'np_case', 0.42, 4600, at); block('spk', (SP[0], SP[1], -3), (13, 11, 0.8), 'np_deep', 0.2, light=12, at=at)
    def rear(x, y, z):
        p = plan(x, y, 0.5); q = np.maximum(p + 6, 0); t = -T + 6 - np.sqrt(np.maximum(36 - np.minimum(q, 6) ** 2, 0)); d = np.maximum(np.maximum(p, (t - z) * 0.9), z - TF + 0.5); d = cut(d, np.maximum(np.maximum(np.abs(x) - 24, 9 - y), z + T - 4.5), 0.5)
        d = cut(d, np.maximum(np.abs(rounded2(x, y + 17, 62, 22, 2.5)) - 0.28, z + T - 0.8), 0.1)
        for s in (-1, 1): d = cut(d, np.maximum(length(x - s * 54, y - 24) - 2.3, z + T - 3), 0.2); d = cut(d, np.maximum(length(x - s * 52, y + 24) - 2.3, z + T - 3), 0.2)
        # The lower edge: two thumb wheels in shallow bites, phones, link and power sockets.
        for cx, w in ((-15, 12), (19, 12)): d = cut(d, np.maximum(rounded2(x - cx, z + 17.5, w, 5.0, 1.5), y - YB - 4.5), 0.5)
        d = cut(d, np.maximum(length(x - 0.5, z + 17.5) - 2.6, y - YB - 5), 0.2); return cut(d, np.maximum(rounded2(x - 9, z + 17.5, 5.0, 4.0, 0.5), y - YB - 5), 0.2)
    Part('rear', rear, (-67, -43, -T - 1), (67, 41, TF), 'np_low', 0.5, 2600, at); Part('seam', lambda x, y, z: np.maximum(plan(x, y, 0.9), np.abs(z - TF + 0.25) - 0.35), (-66, -42, TF - 1), (66, 40, TF + 0.5), 'np_deep', 0.5, 120, at)
    for cx in (-15, 19): Part('wheel', lambda x, y, z, cx=cx: both(length(x - cx, y - YB - 5.6) - 6.0 - fine(0.14 * np.cos(np.arctan2(y - YB - 5.6, x - cx) * 44)) * (MODE['plain'] is False), np.abs(z + 17.5) - 1.9, 0.3), (cx - 7, YB - 2, -20.5), (cx + 7, YB + 12, -14.5), 'np_key', 0.28, 180, at)
    Part('jack', lambda x, y, z: np.maximum(np.maximum(length(x - 0.5, z + 17.5) - 2.5, 1.75 - length(x - 0.5, z + 17.5)), np.abs(y - YB - 2.5) - 1.6), (-3, YB - 1, -21), (4, YB + 6, -14), 'k_steel', 0.2, 70, at)
    # The window: frame, black glass, grey picture.
    if C:
        Part('frame', lambda x, y, z: np.maximum(both(win(x, y), np.abs(z + 0.8) - 1.6, 0.3), -np.maximum(np.maximum(np.abs(x + 0.2) - 28.7, np.abs(y - 2.6) - 27.3), 0.25 - z)), (-33, -30, -3), (33, 37, 1.5), 'np_frame', 0.4, 260, at)
    Part('glass', lambda x, y, z: both(win(x, y, -3.4 if C else -0.05) if not C else np.maximum(np.abs(x + 0.2) - 28.5, np.abs(y - 2.6) - 27.1), np.abs(z + 0.95) - 1.1, 0.25), (-33, -30, -3), (33, 37, 1), 'np_glass', 0.4, 160, at)
    LX, LY = (0.3, 1.8) if C else (-0.3, 5.4); put(np.ones((6, 6, 4), F) * np.array([0.545, 0.553, 0.525, 1], F), (LX, LY, 9), 48.6 if C else 49.4, gloss=0.22, name='lcd', frame=at) if 0 else put(canvas(48.6 if C else 49.4, 45.6 if C else 46.6, lambda p: (p.box(0, 0, 60, 60, (126, 128, 121)), p.box(-24.2, 0, 1.0, 60, (84, 86, 82)), p.box(0, 23.0 if not C else 22.5, 60, 1.0, (84, 86, 82))), 6), (LX, LY, 9), 48.6 if C else 49.4, gloss=0.35, name='lcd', frame=at)
    g = dict(gloss=0.8, frame=at); put(both_marks(), (0.2, -24.9 if C else -20.9, 9), 16.0, name='mark', **g)
    if C:
        put(lean_(words('COLOR', 'helvb', ORANGE, 1.25, 0.42)), (21.2, 32.3, 9), 16.0, name='color', **g)
        for i, t in enumerate(('NEOGEOPOCKET COLOR /Color High Reflective TFT Liquid Crystal Display', 'Display 2.6 inches type / Pixel Format 160 X 152 / Pixel Pitch 0.3 X 0.3mm')): put(words(t, 'helv', '#8d8a86'), (-8.0, 33.2 - i * 1.35, 9), 41.0, name='small', **g)
    # Clicking stick, keys.
    X, Y = STK; Part('stick', lambda x, y, z: functools.reduce(lambda a, b: union(a, b, 0.5), [both(length(x - X, y - Y) - 8.3, np.maximum(z + 1.2, -6 - z), 0.8), both(length(x - X, y - Y) - 7.0, np.maximum(z - 2.2, -4 - z), 0.9), cut(both(length(x - X, y - Y) - 6.1, np.maximum(z - 4.4 + 0.012 * length(x - X, y - Y) ** 2, -2 - z), 0.9), np.maximum(np.abs(length(x - X, y - Y) - 4.3) - 0.3, 3.7 - z), 0.1)]), (X - 9, Y - 9, -6.5), (X + 9, Y + 9, 5.5), 'np_key', 0.3, 900, at)
    Part('ring', lambda x, y, z: both(np.maximum(length(x - X, y - Y) - 9.2, 8.5 - length(x - X, y - Y)), np.abs(z + 4) - 1.6, 0.2), (X - 10, Y - 10, -6.5), (X + 10, Y + 10, -2), 'np_deep', 0.3, 120, at)
    for cx, cy in (A, B): knob('button', (cx, cy, -0.3), 4.65, 6.4, 'np_key', e=0.8, light=260, at=at, dish=-0.35)
    knob('option', (OPT[0], OPT[1], -0.9), 2.6, 4.0, 'np_key', e=0.5, light=120, at=at, dish=-0.2); Part('power', lambda x, y, z: both(rounded2(x - PW[0], y - PW[1], 9.0, 3.9, 1.95), np.maximum(z - 0.9, -4 - z), 0.6), (PW[0] - 6, PW[1] - 3, -4.5), (PW[0] + 6, PW[1] + 3, 1.6), 'np_key', 0.28, 130, at); knob('led', (LED[0], LED[1], -1.2), 1.2, 1.0, 'np_led', e=0.4, light=60, at=at)
    # The carbon pattern over the whole face, leaving out everything that is not the case.
    def carbon(px=11):
        w, h = 2 * HW + 2, YT - YB + 2; cy = (YT + YB) / 2; nx, ny = int(w * px), int(h * px); x, y = np.meshgrid((np.arange(nx) + 0.5) / px - w / 2, cy + h / 2 - (np.arange(ny) + 0.5) / px); P = 1.62; R = P * 0.866
        j = np.round(y / (P / 2) / 1.0); v = 9.0
        for dj in (-1, 0, 1):
            jj = j + dj; off = (jj % 2) * P / 2 * 1.0; i = np.round((x - off) / P); v = np.minimum(v, length((x - off - i * P) / 1.0, (y - jj * P / 2) * 1.0))
        a = np.clip((0.44 - v) * px * 0.8 + 0.5, 0, 1)
        keep = np.minimum.reduce([win(x, y, 1.3 if C else 0.3), length(x - STK[0], y - STK[1]) - 11.2, rounded2(x - PW[0], y - PW[1], 10.8, 5.6, 2.8), length(x - LED[0], y - LED[1]) - 2.0, length(x - OPT[0], y - OPT[1]) - 3.3, length(x - A[0], y - A[1]) - 5.4, length(x - B[0], y - B[1]) - 5.4, -plan(x, y) - 1.0]); a = a * np.clip(keep * px + 0.5, 0, 1)
        o = np.zeros((ny, nx, 4), F); o[..., :3] = np.array([0.085, 0.088, 0.105], F); o[..., 3] = a; return o, w, cy
    o, w, cy = carbon(); put(o, (0, cy, 9), w, gloss=0.3, name='carbon', frame=at, reach=24)
    c = '#4b4e57'; r = dict(how='raised', deep=0.3, frame=at, lift=0.07)
    for t, x, y, wd in (('POWER', PW[0], PW[1] + 5.3 + (1.0 if C else 0), 9.4), ('OPTION', 43.3 if C else 42.3, OPT[1] - 0.2, 9.0), ('A', A[0] - 4.0 if C else A[0], A[1] + (11.0 if C else 8.2), 2.1), ('B', B[0] - 6.0 if C else B[0], B[1] + (9.3 if C else 8.0), 1.9)): put(words(t, 'helvb', c), (x, y, 9), wd, name='word', **r)
    put(art('w_SNK', colour=c), (0, -34.9 if C else -31.2, 9), 15.8, name='maker', turn=0, **r)


def lean_(a, s=0.3):
    h, w = a.shape[:2]; n = int(h * s) + 1; o = np.zeros((h, w + n, 4), F); o[..., :3] = a[a[..., 3] > 0.9].mean(0)[:3]
    for j in range(h): k = int((h - 1 - j) * s); o[j, k:k + w, 3] = a[j, :, 3]
    return o


def color(at=None): hand(at, True)
def stand(): cradle(118, 78, 28)
