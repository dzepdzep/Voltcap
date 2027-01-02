"""
NEC PC Engine (Japan, 1987) and its first pad, PI-PD001. Console 138 x 138 x 35 mm, pad 130 x 64 mm.
Console: both cameras solved from NEC-PC-Engine-Console-FL and -BR (Evan-Amos, public domain), the top straightened. Pad: straightened from PC-Engine-Console-Set and, for the shared mould,
NEC-TurboGrafx-16-Controller-FL; plug from NEC-PC-Engine-Controller-Plug. The pad's width is an estimate (+-4 mm), its underside and the HE SYSTEM mark's lettering are approximate.
"""
import functools
from kit import *

SETS = {'pcengine': dict(console=('pcengine_console', 52, 50, -14), pad=('pcengine_pad', -72, -52, 12), cam=(4, 36, 1.0), plug='pcengine_plug', port=(45.0, -1.0, 17.0), out=((2, 40, -8), (0.05, 1, 0)), r=2.3, mt='pce_wire', via=[(-62, 62), (-20, 92), (-20, -30), (40, -110), (88, -60)])}
mat('pce_body', '#dfdfd9', 0.36, 0.035); mat('pce_low', '#d9d9d3', 0.38, 0.035); mat('pce_deep', '#0b0c0b', 0.8); mat('pce_green', '#2f9a5f', 0.3, 0.01, 0.2); mat('pce_green2', '#1f8049', 0.34, 0.01); mat('pce_black', '#1d1d1f', 0.4, 0.02); mat('pce_wire', '#1b1b1d', 0.45, 0.01); mat('pce_board', '#2c4a38', 0.5); mat('pce_key', '#75767a', 0.34, 0.012); mat('pce_dark', '#37383b', 0.32, 0.01)
RED = '#e2513c'
nec = lambda c: art('w_NEC1963', colour=c)


def plan(x, y, inset=0.0, r=8.0): q = rounded2(x, y - 69, 138 - 2 * inset, 138 - 2 * inset, r); return q


def console():
    def top(x, y, z):
        lean = np.maximum(z - 14.6, 0) * 0.09; wall = both(plan(x, y) + lean, z - 29.6, 1.2)
        q = rounded2(x, y - 68.6, 131.6, 135.8, 6.5); hill = both(q + np.maximum(z - 29, 0) * 0.35, z - 33.7, 2.6); d = np.maximum(union(wall, np.maximum(hill, 24 - z), 0.3), 14.6 - z); a = np.abs(x)
        # The card's bay: a wide mouth at the front, a floor with a round finger dip, a sloping back wall with the slot beneath it.
        ytop = 71.0 - 5.0 * (x / 28.0) ** 2; back = np.where(z > 26.2, 64.5 + (ytop - 64.5) * np.clip((z - 26.2) / 7.4, 0, 1.2), 64.5); bay = np.maximum(a - 28.0 - 0.05 * (z - 20), np.maximum(y - back, 20.0 - z)); d = cut(d, bay, 0.5)
        d = cut(d, np.maximum(a - 26.6, np.maximum(np.maximum(63 - y, y - 90), np.maximum(20.4 - z, z - 25.6))), 0.15)
        dip = np.minimum(length(x, y - 24) - 14.0, np.maximum(a - 14.0, y - 24)); t = 15.7 + 2.2 * np.clip((y - 8) / 28, 0, 1) ** 2; d = cut(d, np.maximum(dip, t - z), 1.1)
        rib = np.maximum(np.abs(np.mod(x + 2.45, 4.9) - 2.45) - 0.28, np.maximum(a - 20.4, np.maximum(y - 62.5, np.where(x < -14, 30, 42) - y))); d = union(d, np.maximum(rib, np.maximum(z - 20.35, 19 - z)), 0.1)
        d = cut(d, np.maximum(np.maximum(np.abs(x + 28.5) - 1.6, np.abs(y - 4.2) - 1.3), 20.3 - z), 0.1); d = cut(d, np.maximum(np.maximum(np.abs(x + 23.5) - 4.6, np.abs(y - 3.6) - 0.7), 18.9 - z), 0.1)
        # Five grooves at each front corner, running over the edge.
        g = np.maximum(np.abs(np.mod(y - 27.0 + 2.07, 4.14) - 2.07) - 0.8, np.abs(y - 35.3) - 9.4); d = cut(d, np.maximum(np.maximum(g, 38.4 - a), np.maximum(31.9 - z - np.maximum(a - 60, 0) * 0.9, 28.8 - z)), 0.2)
        # Ribs over the plug at the back, the raised frames.
        d = union(d, fine(np.maximum(np.maximum(vents(x, y, z, 1.45, 2.9, 1.5), a - 36.6), np.maximum(np.maximum(y - 138.5 + (z - 14.6) * 0.09, 130 - y), np.maximum(21.4 - z, z - 30.4)))), 0.1)
        fr = np.minimum(np.minimum(np.maximum(np.abs(rounded2(x - 58, y - 90, 21.6, 27.6, 2.2)) - 0.22, 47 - x), np.abs(rounded2(x - 49.5, y - 90, 5.6, 27.6, 2.2)) - 0.22), np.minimum(np.maximum(np.abs(rounded2(x + 59, y - 92.5, 19.6, 27.6, 2.2)) - 0.22, x + 49), np.abs(rounded2(x + 52.2, y - 91, 5.2, 24.0, 1.4)) - 0.22))
        pad = np.maximum(np.abs(np.minimum(length(x - 45.5, y - 18) - 2.9, np.maximum(np.abs(x - 45.5) - 2.9, y - 18))) - 0.22, -y - 1); pw = np.minimum(length(x + 45.2, y - 17.5) - 2.8, np.minimum(np.maximum(np.abs(x + 45.2) - 2.8, np.maximum(8 - y, y - 17.5)), rounded2(x + 45.2, y - 11.6, 17.4, 8.0, 1.0))); stem = np.maximum(np.abs(x + 45.2) - 2.8, y - 8); pw = np.abs(np.minimum(pw, stem)) - 0.22
        d = cut(d, fine(np.maximum(np.minimum(np.minimum(fr, pad), pw), np.maximum(33.3 - z, 2 - y))), 0.05)
        for cx in (-45.2, 45.5): tip = np.maximum(np.abs(x - cx) - 2.9, 24.6 + np.abs(x - cx) * 0.9 - z); d = cut(d, fine(np.maximum(np.abs(tip) - 0.22, np.maximum(y - 3.0, 0) - 0.5 + np.maximum(0.35 - y + (z - 14.6) * 0.09, -9))), 0.05)
        return holes(x, y, z, d)
    def holes(x, y, z, d):
        d = cut(d, np.maximum(rounded2(x + 44.6, z - 16.8, 18.6, 10.8, 1.0), y - 7), 0.3); d = union(d, np.maximum(np.maximum(length(x - 45.5, z - 17) - 7.7, 5.9 - length(x - 45.5, z - 17)), np.maximum(-0.9 - y, y - 4)), 0.3); d = cut(d, np.maximum(length(x - 45.5, z - 17) - 5.9, y - 9), 0.2)
        d = cut(d, np.maximum(rounded2(x, z - 14.0, 76.5, 13.2, 0.8), 128 - y), 0.25); d = cut(d, np.maximum(rounded2(y - 93.2, z - 13.4, 10.4, 19, 0.6), x + 64), 0.2)
        d = cut(d, np.maximum(rounded2(y - 100.6, z - 16.0, 17.6, 14.0, 1.4), 64.5 - x), 0.3); return cut(d, np.maximum(rounded2(y - 81.7, z - 15.5, 9.0, 3.0, 0.3), 66 - x), 0.15)
    Part('top', top, (-71, -2, 13), (71, 140, 35), 'pce_body', 0.55, 7600)
    def low(x, y, z): d = np.maximum(both(plan(x, y) + np.maximum(0, 0), 1.2 - z, 2.4), z - 14.3); return holes(x, y, z, d)
    Part('low', low, (-71, -2, 0), (71, 140, 15.5), 'pce_low', 0.6, 2200); Part('seam', lambda x, y, z: np.maximum(holes(x, y, z, plan(x, y) + 0.55), np.abs(z - 14.45) - 0.4), (-71, -2, 13), (71, 140, 16), 'k_deep', 0.5, 160)
    for sx in (-1, 1):
        for yy in (14, 124): knob('foot', (sx * 56, yy, 0.8), 5, 1.6, 'pce_low', e=0.3, light=40)
    # The card's slot with its contacts, the green power slide, the pad's round port.
    block('slotbed', (0, 78, 20.1), (54, 24, 0.6), 'pce_deep', 0.1, light=12); block('slotback', (0, 84, 23), (54, 1, 6), 'pce_deep', 0.1, light=12); block('slottop', (0, 78, 25.9), (54, 24, 0.6), 'pce_deep', 0.1, light=12); Part('pins', lambda x, y, z: cut(box(x, y, z, (0, 70, 21.6), (48, 6, 1.6), 0.2), fine(np.maximum(vents(x, y, z, 0, 1.27, 0.5), 21.5 - z)), 0.05), (-25, 66, 20), (25, 74, 23), 'pce_board', 0.3, 60)
    block('slide', (-44.6, 5.4, 16.8), (18.4, 1, 10.6), 'pce_green2', 0.1, light=12)
    Part('knob', lambda x, y, z: np.minimum(np.minimum(box(x, y, z, (-50.6, 3.9, 16.8), (5.6, 3.6, 10.0), 0.5), box(x, y, z, (-50.4, 1.7, 16.8), (2.4, 4.2, 10.0), 0.5)), box(x, y, z, (-46.6, 2.6, 16.8), (1.9, 3.6, 10.0), 0.5)), (-55, -1, 11), (-44, 7, 23), 'pce_green', 0.28, 120)
    knob('port', (45.5, 6.5, 17), 5.8, 1, 'pce_deep', 1, 0.1, light=60); Part('port2', lambda x, y, z: np.maximum(np.maximum(length(x - 45.5, z - 17) - 4.6, 4.0 - length(x - 45.5, z - 17)), np.abs(y - 5) - 2.5), (40, 2, 12), (51, 8, 22), 'k_steel', 0.25, 90)
    Part('port3', lambda x, y, z: cut(both(length(x - 45.5, z - 17) - 3.9, np.abs(y - 4.8) - 1.6, 0.2), fine(np.maximum(functools.reduce(np.minimum, [length(x - 45.5 - a, z - 17 - b) - 0.55 for a, b in ((-2.3, 0), (0, 0.2), (2.3, 0), (-1.5, 2.1), (1.5, 2.1), (-1.5, -1.9), (1.5, -1.9), (0, -2.7))]), y - 5)), 0.05), (41, 2.5, 12), (50, 7, 22), 'pce_black', 0.2, 90)
    # Behind: the long expansion plug; left: the power jack; right: aerial out and the channel switch.
    block('expbed', (0, 128.4, 14), (76, 1, 13), 'pce_deep', 0.1, light=12); Part('exp', lambda x, y, z: np.maximum(box(x, y, z, (0, 131.5, 15.3), (70, 7, 7.0), 0.4), -box(x, y, z, (0, 134, 15.3), (67.5, 7, 4.6), 0.3)), (-37, 127, 11), (37, 137, 20), 'pce_black', 0.35, 90)
    Part('exppins', lambda x, y, z: np.maximum(np.maximum(-fine(0.3 - np.abs(np.mod(x, 2.54) - 1.27)), np.abs(x) - 32.9), np.maximum(np.minimum(np.abs(z - 14.1), np.abs(z - 16.6)) - 0.3, np.abs(y - 132.6) - 2)), (-34, 130, 13), (34, 135.5, 18), 'k_gold', 0.2, 12); block('board', (0, 133, 9.6), (74, 8, 1.4), 'pce_board', 0.1, light=12)
    block('ac', (-64.6, 93.2, 13.4), (8, 10.2, 18.8), 'pce_black', 0.3); knob('achole', (-68.7, 93.2, 13.4), 2.9, 0.4, 'k_deep', 0, 0.1, light=40); knob('acpin', (-68.8, 93.2, 13.4), 0.9, 0.5, 'k_steel', 0, 0.1, light=30)
    block('rfbed', (65, 100.6, 16), (1, 17.4, 13.8), 'k_steel', 0.1, light=12); knob('rf', (67.5, 100.6, 16), 4.3, 5.5, 'k_steel', 0, 0.4, light=90); knob('rfin', (70.3, 100.6, 16), 3.0, 0.5, 'k_orange' if 0 else 'pce_black', 0, 0.1, light=60); knob('rfhole', (70.6, 100.6, 16), 1.5, 0.4, 'k_deep', 0, 0.1, light=30)
    block('chbed', (66.6, 81.7, 15.5), (0.8, 8.8, 2.8), 'pce_deep', 0.1, light=12); block('ch', (68.2, 83.4, 15.5), (3.4, 2.6, 2.4), 'pce_black', 0.3)
    # The red mark and the raised words.
    put(art('b_PCEngine', colour=RED), (0.3, 88.5, 50), 42.0, gloss=0.5, name='mark')
    B = '#dfdfd9'; w = lambda t, font='helvb', wide=1.0: words(t, font, B, wide, 0.05)
    put(nec(B), (-53.5, 131.4, 50), 12.5, how='raised', deep=0.35, name='maker'); put(w('AC ADAPTER'), (-52.2, 91, 50), 21, turn=-90, how='raised', deep=0.3, name='word'); put(w('RF OUTPUT'), (49.5, 90, 50), 20.5, turn=90, how='raised', deep=0.3, name='word'); put(w('PAD'), (45.5, 13.4, 50), 8.4, turn=90, how='raised', deep=0.3, name='word')
    put(w('POWER'), (-45.2, 12.0, 50), 12.0, turn=-90, how='raised', deep=0.3, name='word'); put(w('OFF'), (-50.9, 11.6, 50), 5.6, turn=-90, how='raised', deep=0.3, name='word'); put(w('ON'), (-39.5, 11.6, 50), 4.6, turn=-90, how='raised', deep=0.3, name='word')


# ------------------------------------------------------------------------------------------------ the pad (one mould for the PC Engine's pad and the TurboPad)
HX, HY, HR = 0.0, 16.0, 18.0; DX, DY = -46.0, -7.0; B2, B1 = (29.9, -11.6), (44.4, -11.3); KY = -12.0; KX = (-7.6, 7.2)


def hull(x, y, z):
    up = 31.6 - 4.2 * np.clip(np.abs(x) / 62, 0, 1.1) ** 1.6; o = both(np.abs(x) - 65 + 0.06 * np.maximum(z * -1, 0), np.maximum(y - up, -28.2 - y), 5.5); return o
def field(x, y):
    """Where the printed plate lies: a broad panel, scooped out for the bump, for the cross and round the two buttons."""
    a = both(both(-55.0 - x, x - 52.0, 1.5), both(y - 20.6, -21.2 - y, 1.5), 1.6); a = np.minimum(a, np.maximum(length(x - B1[0], y - B1[1]) - 9.4, x * 0 - 1)); a = both(a, 24.0 - np.minimum(length(x - HX, y - HY), np.where(y > HY, np.abs(x - HX), 99)), 1.3)
    cr = 14.9 - length(x - DX, y - DY); a = both(a, cr, 1.0); return np.maximum(a, np.minimum(-34.8 - x, 99) * 0 + np.where((x < -40) & (y < -7), 5.0, -99))


def pad(at=None, turbo=False):
    """The pad itself: [turbo] gives the TurboGrafx's with its two speed slides."""
    P = 'tg_pad' if turbo else 'pce_body'; L = 'tg_pad' if turbo else 'pce_low'; T = 17.0
    def bump(x, y, grow=0.0): return np.maximum(np.minimum(length(x - HX, y - HY) - HR - grow, np.maximum(np.abs(x - HX) - HR - grow, HY - y)), y - 36.0 - grow)
    def top(x, y, z):
        o = hull(x, y, z); q = np.maximum(o + 6.0, 0); t = -(6.0 - np.sqrt(np.maximum(36 - np.minimum(q, 6.0) ** 2, 0))) * 0.9; d = np.maximum(np.maximum(o, (z - t) * 0.9), -T * 0.55 - z)
        h = both(bump(x, y) + 0.05 * np.maximum(z, 0), z - 1.5 - 0.02 * np.maximum(y - 10, 0), 0.9); d = union(d, np.maximum(h, -9 - z), 0.15); f = field(x, y); d = cut(d, np.maximum(np.abs(f) - 0.2, -0.45 - z), 0.1)
        d = cut(d, np.maximum(length(x - DX, y - DY) - 12.2, -6 - z), 0.35)
        for cx, cy in (B1, B2): d = cut(d, np.maximum(length(x - cx, y - cy) - 5.7, -6 - z), 0.3)
        for cx in KX: d = cut(d, np.maximum(rounded2(x - cx, y - KY, 10.2, 5.2, 2.6), -6 - z), 0.3)
        if turbo:
            for cx in (30.6, 45.2): d = cut(d, np.maximum(rounded2(x - cx, y - 10.6, 4.4, 10.2, 2.2), -3.2 - z), 0.3)
        return d
    Part('shell', top, (-67, -31, -10), (67, 38, 4), P, 0.5, 4200, at)
    def low(x, y, z):
        o = np.minimum(hull(x, y, z), np.maximum(bump(x, y) + 0.4, y - 35.4)) + 0.3; q = np.maximum(o + 3.5, 0); t = -T + 3.5 - np.sqrt(np.maximum(12.25 - np.minimum(q, 3.5) ** 2, 0)); d = np.maximum(np.maximum(o, (t - z) * 0.9), z + T * 0.55 + 0.35)
        for cx in (-54, 54):
            for cy in (-20, 20): d = cut(d, np.maximum(length(x - cx, y - cy) - 2.6, z + T - 2.5), 0.2)
        d = cut(d, np.maximum(np.abs(rounded2(x, y + 2, 62, 24, 2)) - 0.25, z + T - 0.5), 0.1); return cut(d, np.maximum(length(x - 2, z + 8) - 3.0, 30 - y), 0.3)
    Part('under', low, (-67, -31, -18), (67, 38, -8), L, 0.6, 1400, at); Part('seam', lambda x, y, z: np.maximum(hull(x, y, z) + 0.8, np.abs(z + T * 0.55 + 0.15) - 0.35), (-67, -31, -11), (67, 34, -8), 'k_deep', 0.6, 120, at)
    # Cross in its dish, two buttons, two rubber keys.
    def cross(x, y, z):
        u, v = x - DX, y - DY; r = length(u, v); disc = both(r - 11.6, np.maximum(z - 1.3 - 0.010 * r ** 2 * 0.3, -5 - z), 0.5); arm = np.minimum(np.maximum(np.abs(u) - 3.9, r - 11.5), np.maximum(np.abs(v) - 3.9, r - 11.5)); a = union(disc, both(arm, np.maximum(z - 3.4 - 0.006 * r ** 2, -2 - z), 0.5), 0.3)
        return cut(a, length(u, v, z - 3.4 - (4.6 if not turbo else 0)) - (5.4 if not turbo else 0.01), 0.1) if not turbo else union(cut(a, np.maximum(r - 2.9, 2.9 - z), 0.1), np.maximum(r - 2.7 + (z - 2.9) * 1.6, 2 - z), 0.1)
    Part('cross', cross, (DX - 12, DY - 12, -5), (DX + 12, DY + 12, 5.5), 'pce_key' if not turbo else 'tg_key', 0.3, 760, at)
    for cx, cy in (B2, B1): knob('button', (cx, cy, -0.3), 5.25, 5.0, 'pce_key' if not turbo else 'tg_btn', e=0.9, light=260, at=at, dish=-0.5 if not turbo else 0.9)
    for cx in KX: Part('key', lambda x, y, z, cx=cx: both(rounded2(x - cx, y - KY, 9.2, 4.2, 2.1), np.maximum(z - 1.5 + 0.10 * (y - KY) ** 2, -5 - z), 0.6), (cx - 6, KY - 3, -5), (cx + 6, KY + 3, 3), 'pce_dark' if not turbo else 'tg_rubber', 0.28, 140, at)
    # The printed panel.
    W, H = 110, 44; CX, CY = -1.0, -0.5
    def panel(px=14):
        X, Y = np.meshgrid((np.arange(W * px) + 0.5) / px - W / 2 + CX, H / 2 + CY - (np.arange(H * px) + 0.5) / px); f = field(X, Y); o = np.zeros((H * px, W * px, 4), F); aa = lambda d: np.clip(0.5 - d * px, 0, 1)[..., None]; c = lambda h: np.array([int(h[i:i + 2], 16) for i in (1, 3, 5)], F) / 255
        o[..., :3] = c('#38393c' if turbo else '#57575a'); m = aa(f + 0.35)
        def lay(d, h): nonlocal o; a = aa(d); o[..., :3] = o[..., :3] * (1 - a) + c(h) * a
        if not turbo:
            x, y = X - DX, Y - DY; r = length(x, y); t = np.degrees(np.arctan2(y, x)); lay(np.minimum(np.maximum(np.abs(r - 16.8) - 0.62, np.maximum(-47 - t, t - 122)), np.minimum(length(x - 16.8 * math.cos(math.radians(122)), y - 16.8 * math.sin(math.radians(122))), length(x - 16.8 * math.cos(math.radians(-47)), y - 16.8 * math.sin(math.radians(-47)))) - 0.62), RED)
            bx, by = (B1[0] - B2[0]), (B1[1] - B2[1]); k = np.clip(((X - B2[0]) * bx + (Y - B2[1]) * by) / (bx * bx + by * by), 0, 1); lay(length(X - B2[0] - k * bx, Y - B2[1] - k * by) - 7.7, RED)
            for p in (B1, B2): lay(length(X - p[0], Y - p[1]) - 6.35, '#f0f0ec')
            for cx in KX: lay(rounded2(X - cx, Y - KY, 11.4, 6.4, 3.2), '#f0f0ec')
            for p in (B2, B1): x, y = X - p[0], Y - p[1] - 12.5; lay(np.minimum(np.maximum(np.abs(x) - 2.7, np.abs(y + 0.9) - 2.9), np.maximum(y - 4.0, np.maximum(1.9 - y, np.abs(x) - (4.0 - y) * 1.3))), RED)
        hole = np.minimum(np.minimum(length(X - B1[0], Y - B1[1]), length(X - B2[0], Y - B2[1])) - 5.75, np.minimum(rounded2(X - KX[0], Y - KY, 10.2, 5.2, 2.6), rounded2(X - KX[1], Y - KY, 10.2, 5.2, 2.6)) - 0.05); o[..., 3] = m[..., 0] * (1 - aa(hole)[..., 0]); return o
    def signs(p):
        p.sign(panel(36), 0, 0, W); s = lambda a, x, y, w: p.sign(a, x - CX, y - CY, w)
        if not turbo:
            G = '#57575a'; s(nec(RED), -46.9, 15.9, 9.6); s(words('PI-PD001', 'helvb', RED, 1.15), -34.6, 15.3, 12.2); s(words('SELECT', 'helvb', RED, 1.05), KX[0], -18.0, 11.0); s(words('RUN', 'helvb', RED, 1.05), KX[1], -18.0, 6.2); s(words('II', 'frank', G), B2[0], B2[1] + 11.6, 2.9); s(words('I', 'frank', G), B1[0], B1[1] + 11.6, 1.15)
        elif callable(turbo): turbo(s)
    put(canvas(W, H, signs, 12), (CX, CY, 9), W, gloss=0.28, name='panel', frame=at)
    if not turbo:
        B = '#dfdfd9'; put(words('HE', 'mich', B, 1.5), (0.6, 7.0, 9), 9.0, how='raised', deep=0.35, name='hes', frame=at); put(words('SYSTEM', 'mich', B, 1.1), (0.6, 3.1, 9), 9.0, how='raised', deep=0.3, name='hes2', frame=at)
    Part('boot', lambda x, y, z: cut(both(length(x - 2, z + 8) - 3.3 + 0.06 * np.maximum(y - 36, 0), np.abs(y - 38) - 4.5, 0.4), fine(np.maximum(vents(x, y, z, 37, 2.2, 0.8, 1), 2.4 - length(x - 2, z + 8))), 0.1), (-2, 33, -12), (6, 43, -4), 'pce_wire', 0.3, 120, at)


def plug():
    """A round eight-pin plug: metal collar, smooth barrel with its arrow and a step, then a ribbed boot."""
    r = lambda x, z: length(x, z); Part('collar', lambda x, y, z: np.maximum(np.maximum(r(x, z) - 4.4, 3.9 - r(x, z)), np.abs(y - 3) - 5), (-5, -3, -5), (5, 9, 5), 'k_steel', 0.3, 80)
    Part('barrel', lambda x, y, z: cut(union(both(r(x, z) - 6.1, np.abs(y + 8.5) - 8.5, 0.5), both(r(x, z) - 6.9, np.abs(y + 17.6) - 1.5, 0.5), 0.2), np.maximum(np.minimum(np.maximum(np.abs(x) - 0.8, np.abs(y + 9) - 2), np.maximum(np.abs(x) + (y + 4.6) * 0.9 - 2.2, -7.2 - y)), 5.6 - z), 0.1), (-8, -20, -8), (8, 1, 8), 'pce_wire', 0.32, 420)
    Part('boot', lambda x, y, z: cut(both(r(x, z) - 5.0 + 0.10 * np.maximum(-y - 19, 0), np.abs(y + 27.5) - 9.5, 0.4), fine(np.maximum(np.maximum(vents(x, y, z, -21.5, 2.6, 1.2, 1), 3.0 - r(x, z)), np.minimum(0.9 - np.abs(x), 0.9 - np.abs(z)) * 1.0)), 0.15), (-6, -38, -6), (6, -17, 6), 'pce_wire', 0.3, 380)
