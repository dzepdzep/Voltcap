"""
Bandai WonderSwan (1999, clear black) and WonderSwan Color (2000, clear blue). 121 x 74.3 x 24.3 mm and 128 x 74.3 x 24.3 mm.
Faces straightened from WonderSwan-Black-Left and WonderSwan-Color-Blue-Left (Evan-Amos, public domain). The clear shell is drawn as a dark glossy one with what lies under it
showing faintly. Approximate: the back, the lower edge.
"""
import functools
from kit import *

SETS = {'wonderswan': dict(console=('wonderswan_hand', 0, 0, 0), hand=(74, 24), stand='wonderswan_stand', pad=None, cam=(-20, 18, 1.0)), 'wonderswancolor': dict(console=('wonderswan_color', 0, 0, 0), hand=(76, 24), stand='wonderswan_stand', pad=None, cam=(-20, 18, 1.0))}
mat('ws_case', '#33332f', 0.16, 0.0, 0.8); mat('ws_low', '#252523', 0.2, 0.0, 0.7); mat('ws_silver', '#b9bcc0', 0.34, 0.03, 0.0, 0.35); mat('ws_key', '#dcdcd8', 0.3, 0.01, 0.2); mat('ws_small', '#9c9d9c', 0.34, 0.01); mat('ws_well', '#1c1c1a', 0.3, 0.0, 0.4); mat('ws_lcd', '#9ea5a5', 0.12, 0, 0.7); mat('ws_deep', '#0b0b0b', 0.6)
mat('wc_case', '#6a80c8', 0.14, 0.0, 0.9); mat('wc_low', '#5a70b8', 0.18, 0.0, 0.8); mat('wc_frame', '#dedfdc', 0.3, 0.01, 0.15); mat('wc_key', '#cfdbe6', 0.16, 0.0, 0.6); mat('wc_small', '#e4e1cf', 0.28, 0.01, 0.2); mat('wc_orange', '#d5682e', 0.28, 0.01, 0.3); mat('wc_well', '#3c4f9e', 0.24, 0.0, 0.6); mat('wc_lcd', '#35323d', 0.07, 0, 1.0)


def hand(at=None, color=False):
    C = color; K = 0.959 if C else 0.917; X0 = 0.25 if C else -4.5; Y0 = -3.0; P = 'wc' if C else 'ws'
    def part(n, f, lo, hi, mt, st, li): return Part(n, lambda x, y, z: f(x / K + X0, y / K + Y0, z / K) * K, ((lo[0] - X0) * K, (lo[1] - Y0) * K, lo[2] * K), ((hi[0] - X0) * K, (hi[1] - Y0) * K, hi[2] * K), mt, st, li, at)
    def sign(a, x, y, w, turn=0, **k): put(a, ((x - X0) * K, (y - Y0) * K, 9), w * K, turn=turn, frame=at, **{'gloss': 0.45, **k})
    L, R = (-66.5, 67.0) if C else (-70.5, 61.5); T, B = (36.5, -42.5) if C else (35.0, -41.5); TH = 24.3 / K; TF = -9.5
    CY, CX, AB = ((-51.5, 18.5), (-51.7, -19.7), (47.0, -22.3)) if C else ((-54.1, 18.5), (-54.7, -20.1), (43.0, -18.6)); SP, SR = ((51.5, 21.0), 10.3) if C else ((47.5, 20.0), 9.6)
    def plan(x, y, g=0.0):
        left = L + 7.5 * (np.abs(y + 6) / 42) ** 2.6; right = R - 2.0 * (np.abs(y + 3) / 40) ** 4; low = B + 3.6 * np.exp(-((x - 8) / 13.0) ** 2); return both(both(left - x, x - right, 1), both(y - T, low - y, 1), 12.0) + g
    def frame(x, y, g=0.0):
        q = lambda v, a: np.interp(np.asarray(v, F).ravel(), *a).reshape(np.shape(v)).astype(F)
        if C: l = q(y, ([-38, -20, 0, 18, 36], [-34.4, -38.4, -39.9, -38.9, -35.2])); r = q(y, ([-38, -20, -4, 14, 32], [37.6, 40.6, 41.5, 40.5, 37.2])); t = q(x, ([-36, -5, 15, 38], [34.0, 33.6, 32.4, 29.2])); b = q(x, ([-36, 0, 38], [-36.4, -37.4, -35.4]))
        else: l = q(y, ([-35, -20, 0, 18, 32], [-34.8, -36.7, -37.5, -36.6, -34.4])); r = q(y, ([-32, -18, -2, 12, 27], [34.6, 36.3, 37.0, 36.5, 34.8])); t = q(x, ([-35, -12, 10, 35], [31.2, 30.6, 28.8, 25.6])); b = q(x, ([-35, 0, 36], [-34.2, -34.4, -31.4]))
        d = both(both(l - x, x - r, 1.0), both(y - t, b - y, 1.0), 2.2)
        k = np.minimum(both(rounded2(x + 18.9, y + 38.0, 20.0, 12.0, 4.5), 0 * x - 9, 0.1), rounded2(x + 0.5, y + 39.2, 11.0, 12.6, 4.5)) if C else rounded2(x + 13.7, y + 36.0, 22.4, 12.4, 4.0); return both(d, -k, 0.8) + g
    WIN = (0.5, -1.4, 64.0, 45.4) if C else (0.0, -1.0, 62.0, 42.4)
    SM = [(-24.5, -35.6, 7.7, 3.9), (-13.3, -35.7, 7.7, 3.9), (-0.5, -36.7, 8.8, 4.8)] if C else [(-20.0, -32.2, 8.6, 3.7), (-7.6, -32.2, 8.6, 3.7)]
    def key(x, y, c, k):
        """One of the four fan-shaped keys round [c]: 0 up, 1 right, 2 down, 3 left."""
        u, v = x - c[0], y - c[1]; u, v = ((u, v), (-v, u), (-u, -v), (v, -u))[k]; d = both(np.abs(u) * 0.80 - (v - 2.0) * 0.60, v - 11.2 + 0.055 * u * u, 1.6); return both(d, np.abs(u) - 5.4, 1.6)
    KEYS = [(c, k) for c in (CY, CX) for k in range(4)] + [(AB, 1), (AB, 2)]
    allkeys = lambda x, y: functools.reduce(np.minimum, [key(x, y, c, k) for c, k in KEYS])
    def front(x, y, z):
        p = plan(x, y); q = np.maximum(p + 5.0, 0); t = -(5.0 - np.sqrt(np.maximum(25 - np.minimum(q, 5.0) ** 2, 0))) * 0.9; d = np.maximum(np.maximum(p, (z - t) * 0.94), TF - z); d = cut(d, np.maximum(frame(x, y, -0.35), -1.0 - z), 0.1)
        for c in (CY, CX):
            r = length(x - c[0], y - c[1]); a, b = x - c[0], y - c[1]; m = np.minimum(np.abs(a - b), np.abs(a + b)) * 0.7071; d = cut(d, np.maximum(np.maximum(m - 1.4 + 0.5 * np.maximum(-z, 0), r - 10.4), -1.6 - z), 0.5); d = cut(d, np.maximum(r - 3.0, -2.0 - z), 0.6)
            for s, n in ((0, 1), (1, 2), (2, 3), (3, 4)):
                for i in range(n): ux, uy = ((0, 1), (1, 0), (0, -1), (-1, 0))[s]; o = (i - (n - 1) / 2) * 1.75; d = union(d, fine(length(a - ux * 12.7 - uy * o, b - uy * 12.7 - ux * o, z - t + 0.15) - 0.52), 0.05)
        d = cut(d, np.maximum(allkeys(x, y) - 0.45, -4 - z), 0.35)
        for cx, cy, w, h in SM: d = cut(d, np.maximum(rounded2(x - cx, y - cy, w + 1.0, h + 1.0, (h + 1) / 2), -4 - z), 0.4)
        # Speaker dish with its five slots over the edge, the curved groove at the right, switch and socket bites.
        r = length(x - SP[0], y - SP[1]); d = cut(d, np.maximum(np.abs(r - SR) - 0.3, -0.5 - z), 0.2); d = cut(d, np.maximum(r - SR, -0.55 - z + 0.03 * r), 0.3)
        sl = np.maximum(np.abs(np.mod(y - SP[1] + 1.05, 2.1) - 1.05) - 0.5, np.maximum(np.abs(y - SP[1]) - 5.2, SP[0] + 2.0 - x)); d = cut(d, fine(np.maximum(sl, np.minimum(-1.8 - z + np.maximum(SP[0] + 8 - x, 0) * 0.15, 99))), 0.12)
        ex = R - 5.5; sw = np.abs(length((x - (ex - 15)) / 1.0, (y + 13.5) / 1.3) - 15.3); d = cut(d, np.maximum(np.maximum(sw - 0.55, np.maximum(ex - 14 - x, np.maximum(y - 5 - 0 * x, -32 - y))), -0.9 - z), 0.35)
        d = cut(d, np.maximum(np.maximum(np.abs(y + 5) - 6.5, R - 1.4 - x), -TF * 0 - 99 - z), 0.3); return cut(d, np.maximum(np.maximum(np.abs(y - 6) - 5.5, x - L - 1.6), -99 - z), 0.3)
    part('front', front, (L - 2, B - 2, TF - 1), (R + 2, T + 2, 1.5), P + '_case', 0.42, 5200)
    def rear(x, y, z):
        p = plan(x, y, 0.5); bump = np.clip((y + 2) / 8, 0, 1); dp = 16.5 + (TH - 16.5) * (1 - bump * bump * (3 - 2 * bump)); q = np.maximum(p + 5, 0); t = -dp + 5 - np.sqrt(np.maximum(25 - np.minimum(q, 5) ** 2, 0)); d = np.maximum(np.maximum(p, (t - z) * 0.9), z - TF + 0.4)
        d = cut(d, np.maximum(np.maximum(np.abs(x - X0) - 28, 14 - y), z + 13.5), 0.5); d = cut(d, np.maximum(np.abs(rounded2(x - X0, y + 24, 70, 18, 3)) - 0.28, z + TH - 0.7), 0.1)
        for a, b in ((L + 12, 26), (R - 12, 26), (L + 12, -31), (R - 12, -31)): d = cut(d, np.maximum(length(x - a, y - b) - 2.3, z + 13), 0.2)
        return cut(d, np.maximum(np.maximum(np.abs(y + 5) - 6.5, R - 1.4 - x), -99 - z), 0.3)
    part('rear', rear, (L - 2, B - 2, -TH - 1), (R + 2, T + 2, TF), P + '_low', 0.6, 2400); part('seam', lambda x, y, z: np.maximum(plan(x, y, 1.0), np.abs(z - TF + 0.2) - 0.4), (L - 1, B - 1, TF - 1.5), (R + 1, T + 1, TF + 1), 'ws_deep', 0.5, 140)
    part('port', lambda x, y, z: cut(box(x, y, z, (R - 2.2, -5, -9.5), (2.2, 12.4, 6), 0.4), np.maximum(np.abs(np.mod(y + 5 + 1.4, 2.8) - 1.4) - 0.8, np.abs(z + 9.5) - 1.8), 0.1), (R - 4, -12, -13), (R, 2, -6), P + ('_frame' if C else '_silver'), 0.3, 90); part('switch', lambda x, y, z: box(x, y, z, (L + 1.6, 6 if not C else 5, -6.5), (2.4, 5, 3.4), 0.5), (L - 1, 2, -9), (L + 4, 10, -4), P + '_well', 0.3, 60)
    # The metal face with its window.
    def face(x, y, z):
        d = np.maximum(frame(x, y), np.abs(z + 0.1) - 1.0); w = np.maximum(np.abs(x - WIN[0]) - WIN[2] / 2, np.abs(y - WIN[1]) - WIN[3] / 2); d = np.maximum(d, -(w - 0.35 * np.maximum(z + 1.0, 0)))
        if C: i = both(both(-35.3 + 2.6 * (np.abs(y) / 24) ** 2 - x, x - 37.0 + 2.2 * (np.abs(y + 1) / 24) ** 2, 1), np.abs(y + 1.2) - 24.8, 1.0); d = cut(d, np.maximum(i, 0.35 - z), 0.2)
        return d
    part('face', face, (-41, -40, -1.5), (43, 36, 1.5), 'wc_frame' if C else 'ws_silver', 0.36, 900)
    block('lcd', ((WIN[0] - X0) * K, (WIN[1] - Y0) * K, -1.0), ((WIN[2] + 0.6) * K, (WIN[3] + 0.6) * K, 0.6), P + '_lcd', 0.05, light=12, at=at)
    # Keys.
    for c, k in KEYS:
        cx, cy = c[0] + (0, 7.4, 0, -7.4)[k], c[1] + (7.4, 0, -7.4, 0)[k]; part('key', lambda x, y, z, c=c, k=k, cx=cx, cy=cy: both(key(x, y, c, k), np.maximum(z - 2.1 + 0.012 * ((x - cx) ** 2 + (y - cy) ** 2), -4 - z), 0.9), (cx - 7.5, cy - 7.5, -4.5), (cx + 7.5, cy + 7.5, 2.8), P + '_key', 0.3, 220)
    for i, (cx, cy, w, h) in enumerate(SM): part('small', lambda x, y, z, cx=cx, cy=cy, w=w, h=h: both(rounded2(x - cx, y - cy, w, h, h / 2), np.maximum(z - 1.3, -4 - z), 0.7), (cx - w / 2 - 1, cy - h / 2 - 1, -4.5), (cx + w / 2 + 1, cy + h / 2 + 1, 2), 'wc_orange' if i == 2 else P + '_small', 0.28, 130)
    # What shows through the clear shell.
    def inside(p):
        S = lambda v, a: (*v, int(a * 255)); Dk = (8, 10, 40) if C else (8, 8, 7); Lt = (196, 216, 252) if C else (92, 94, 66); Gn = (58, 92, 176) if C else (62, 66, 40)
        q = lambda x, y: (x - (L + R) / 2, y - (T + B) / 2)
        p.box(*q(L + 16, -1), 22, 17, S(Gn, 0.55), r=2); p.box(*q(R - 14, -8), 20, 26, S(Gn, 0.5), r=2)
        for a, b, w, h in ((L + 27.5, 0, 1.2, 62), (R - 25.5, 30, 1.0, 9), (L + 22, 29, 1.0, 9), (0, B + 7.5, 70, 0.9), (R - 9, 3, 12, 0.8), (R - 9, -14, 12, 0.8), (R - 11, -6, 0.8, 18)): p.box(*q(a, b), w, h, S(Dk, 0.5))
        for a, b in ((L + 8, 31), (R - 23, 31), (L + 18, -2.5), (L + 6.5, -34.5), (R - 9.5, -34.5), (R - 22, -3.5)): p.oval(*q(a, b), 5.6, 5.6, S(Dk, 0.62)); p.oval(*q(a, b), 2.6, 2.6, S(Lt, 0.5))
        p.oval(*q(*SP), 2 * SR - 1.4, 2 * SR - 1.4, S(Lt, 0.42 if C else 0.5), S(Dk, 0.4), 0.5); p.oval(*q(SP[0] - 1, SP[1]), SR, SR, S(Dk, 0.14))
        if C:
            for i in range(6): p.line([q(43 + i * 1.3, 3 - i), q(43 + i * 1.3, -12 - i * 0.8), q(50 + i, -14 - i)], S(Lt, 0.55), 0.3)
            for i, (a, b) in enumerate(((44, 6), (46.5, 6), (47, -12), (50, -11), (51, -15), (-58, 3.5), (-54, 2.4), (-48, -4.5), (-49.5, -1.6))): p.oval(*q(a, b), 1.7, 1.7, S(Lt, 0.8)); p.oval(*q(a, b), 0.9, 0.9, S(Dk, 0.7))
            for s, (a, b) in ((1, CY), (1, CX)): p.oval(*q(a, b), 24.5, 24.5, None, S(Lt, 0.55), 0.35)
    W, H = (R - L), (T - B); px = 9; im = canvas(W, H, inside, px); im[..., :3] *= im[..., 3:]; im = np.stack([ndimage.gaussian_filter(im[..., i], 0.28 * px if not C else 0.14 * px) for i in range(4)], -1); im[..., :3] /= np.maximum(im[..., 3:], 1e-3)
    nx, ny = im.shape[1], im.shape[0]; x, y = np.meshgrid(L + (np.arange(nx) + 0.5) / px, T - (np.arange(ny) + 0.5) / px); keep = np.minimum.reduce([frame(x, y) - 0.5, allkeys(x, y) - 0.8, -plan(x, y) - 2.5, *[rounded2(x - a, y - b, w + 1.6, h + 1.6, (h + 1.6) / 2) for a, b, w, h in SM]]); im[..., 3] *= np.clip(keep * px + 0.5, 0, 1); sign(im, (L + R) / 2, (T + B) / 2, W, gloss=0.16, name='inside')
    # Marks.
    G = '#8f9193' if C else '#6b6e73'
    if C:
        sign(art('s_wonderswancolor', crop=(0.234, 0, 1, 0.322), colour='#a9abad'), -17.0, 31.0, 27.5, name='mark'); sign(art('s_wonderswancolor', crop=(0.366, 0.40, 0.862, 1), colour='#3f97cb'), -16.6, 26.4, 16.6, name='mark2')
        for c, n in ((CY, 'Y'), (CX, 'X')):
            for k in range(4): sign(words(n + '1234'[k], 'helvb', '#6d7480'), c[0] + (0.1, 7.5, 0, -7.5)[k], c[1] + (8.0, -0.2, -7.9, -0.2)[k], 4.0, turn=-36, name='word')
        for t, x, y in (('A', AB[0] + 7.9, AB[1]), ('B', AB[0], AB[1] - 7.9)): sign(words(t, 'helvb', '#6d7480'), x, y, 2.7, name='word')
    else:
        sign(art('s_wonderswan', crop=(0.1605, 0.15, 1, 1), colour='#55575c'), 15.6, 22.5, 31.0, name='mark'); q = dict(how='raised', deep=0.3, name='word', lift=0.06); c = '#33332f'
        for t, x, y, r in (('Y', -64.2, 8.7, -35), ('X', -64.6, -30.6, -35), ('A', 46.2, -14.6, 0), ('B', 39.9, -20.4, 0)): sign(words(t, 'helvb', c), x, y, 2.3, turn=r, **q)
    for t, (x, y), w, ln, c in ((('SOUND', (-29.6, -28.4), 7.6, ((-33.2, -26.0), (-27.0, -31.8)), G), ('START', (-18.6, -28.4), 7.2, ((-22.4, -26.2), (-16.4, -32.0)), G), ('POWER', (-6.3, -29.4), 7.6, ((-10.2, -26.6), (-3.9, -32.9)), '#4d8fc0')) if C else (('SOUND', (-26.2, -26.1), 7.2, ((-30.8, -23.4), (-23.7, -29.7)), G), ('START', (-13.8, -25.8), 6.9, ((-18.2, -23.4), (-11.3, -29.3)), G))):
        sign(words(t, 'helv', c), x, y, w, turn=-43, name='word'); (a, b), (e, f) = ln; sign(canvas(9, 9, lambda p: p.line([(a - (a + e) / 2, b - (b + f) / 2), (e - (a + e) / 2, f - (b + f) / 2)], c, 0.22)), (a + e) / 2 - 0.25, (b + f) / 2 - 0.25, 9, name='line')


def color(at=None): hand(at, True)
def stand(): cradle(112, 74, 24)
