"""
Retroid Pocket Flip 2 (2025), indigo with the yellow right stick, open. 140.5 x 89.5 x 24.4 mm closed (DROIX). The front measured on Rocknix' straightened picture (the sticks' wells come out round), sides, lid and finger keys on
Retro Handhelds' first impressions (photos looked at only). Approximate: the underside (no picture of it found; kept plain), socket depths, hinge radius +-0.5 mm.
"""
from kit import *
import nds


SETS = {'flip2': dict(console=('flip2_console', 0, 0, -12), pad=None, cam=(-8, 34, 1.0))}
mat('rf_case', '#434a9a', 0.42, 0.035, 0.1); mat('rf_glass', '#050608', 0.05, 0, 1.0); mat('rf_lcd', '#0b0e14', 0.04, 0, 1.0); mat('rf_deep', '#0a0b12', 0.75); mat('rf_key', '#cdcbc8', 0.42, 0.015); mat('rf_yellow', '#eab51f', 0.42, 0.015); mat('rf_pale', '#cdcbc8', 0.42, 0.015); mat('rf_teal', '#12a08c', 0.3, 0.01, 0.3); mat('rf_red', '#cf1d2c', 0.3, 0.01, 0.3); mat('rf_glow', '#b9a6f0', 0.4, 0, 0.2, 0, 0.3)
LOOKS = {
    'black': dict(rf_case='#232427', rf_key='#1e1f22', rf_yellow='#1e1f22', rf_pale='#1e1f22', rf_teal='#1e1f22', rf_red='#1e1f22', rf_glow='#35dfe2', marks='#55585c', letters='#d3d5d7', ink='#8a8d91', card='#4a4c50', words='#55585c'),
    'us': dict(rf_case='#c3c2c6', rf_key='#6c6d74', rf_yellow='#6c6d74', rf_teal='#6a4fc0', rf_red='#6a4fc0', rf_pale='#a99be6', rf_glow='#45e6de', marks='#4a4b51', letters='#f0eff6', ink='#77777d', card='#a5a4a9', words='#4a4b51'),
    'ice': dict(rf_case=('clear', '#3fd6cb', '#1c5f5d'), rf_key='#26282b', rf_yellow='#26282b', rf_pale='#1e1f22', rf_teal='#1e1f22', rf_red='#1e1f22', rf_glow='#58f0ea', marks='#5d6064', letters='#e2e4e5', ink='#9fe9e2', card='#2c8f88', words='#5d6064')}
I = wear({k: dict(v) for k, v in LOOKS.items()})
AX = (39.1, 18.8); TIP = 62.0; TOP = 16.5
STICKS = ((-49.3, 15.0, 'rf_key'), (49.3, 15.0, 'rf_yellow')); CROSS = (-34.0, -8.6); KEYS = ((33.8, -1.0, 'X', 'rf_pale'), (25.1, -9.3, 'Y', 'rf_pale'), (42.3, -9.3, 'A', 'rf_teal'), (33.8, -17.5, 'B', 'rf_red'))


def slant(x, y, ax, ay, bx, by, r):
    dx, dy = bx - ax, by - ay; k = np.clip(((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy), 0, 1); return length(x - ax - k * dx, y - ay - k * dy) - r


def console():
    def base(x, y, z):
        d = rounded2(x, y, 140.5, 89.5, 6.5); a = np.maximum(d, z - TOP); a = np.maximum(a, z - TOP + 0.45 * np.maximum(d + 1.0, 0) ** 2)
        # Below the seam it steps in, up to the grip behind, which also hangs lower.
        g = 15.0 + (6.4 - z) * 1.35; inn = np.where(y < g, 1.9, 0.0); a = np.maximum(a, np.where(z < 6.3, d + inn, -9)); bulge = 2.6 * np.clip((y - 22) / 16, 0, 1) ** 2 * (3 - 2 * np.clip((y - 22) / 16, 0, 1)) * np.clip((np.abs(x) - 30) / 14, 0, 1)
        q = np.clip(d + inn + 5.0, 0, 5); a = np.maximum(a, (5 - np.sqrt(np.maximum(25 - q * q, 0))) * 0.8 - bulge - z)
        e = np.maximum(rounded2(x, y - 39.1, 140.5, 11.2, 5.0), np.abs(z - 15.0) - 9.4); e = np.maximum(e, length(np.maximum(y - 39.1, 0), np.maximum(z - AX[1], 0)) - 5.6); e = np.maximum(e, length(np.maximum(39.1 - y, 0), np.maximum(z - AX[1], 0)) - 5.6); k = np.maximum(np.abs(x) - 65.6, 0); e = np.maximum(e, z - 24.4 + 0.22 * k * k); a = union(a, np.maximum(e, 50.4 - np.abs(x)), 0.5)
        a = cut(a, np.maximum(length(y - AX[0], z - AX[1]) - 6.0, np.abs(x) - 50.4), 0.15); a = cut(a, np.maximum(np.maximum(np.abs(x) - 50.4, 33.5 - y), TOP - z), 0.15)
        for cx, cy, _ in STICKS: r = length(x - cx, y - cy); a = cut(a, np.maximum(r - 9.3 - 0.9 * np.clip(z - 12.4, 0, 4.1), 12.4 - z), 0.7)
        r = length(x - CROSS[0], y - CROSS[1]); a = cut(a, np.maximum(r - 13.0, TOP - 0.55 * (1 - (np.minimum(r, 13) / 13) ** 2) - 0.12 - z), 0.25)
        a = cut(a, np.maximum(np.minimum(rounded2(x - CROSS[0], y - CROSS[1], 21.2, 8.9, 1.4), rounded2(x - CROSS[0], y - CROSS[1], 8.9, 21.2, 1.4)), 13 - z), 0.25)
        for p, q_ in ((0, 1), (2, 3)): a = cut(a, np.maximum(np.abs(slant(x, y, *KEYS[p][:2], *KEYS[q_][:2], 4.75)) - 0.17, TOP - 0.3 - z), 0.06)
        for cx, cy, _, _ in KEYS: a = cut(a, np.maximum(length(x - cx, y - cy) - 4.15, 13 - z), 0.2)
        a = cut(a, np.maximum(np.abs(rounded2(x + 0.05, y - 18.2, 19.4, 7.2, 3.5)) - 0.17, TOP - 0.3 - z), 0.06)
        for cx, w in ((-20.2, 6.9), (-6.4, 5.7), (19.8, 6.9), (4.2, 8.9)): a = cut(a, np.maximum(rounded2(x - cx, y - 18.1, w, 6.9 if abs(cx) > 15 else 5.7, 2.8), 14 - z), 0.15)
        a = cut(a, fine(np.maximum(length(x - 27.2, y - 18.1) - 0.5, 14 - z)), 0.08)
        for s in (-1, 1):
            X = s * x - 48.0; a = cut(a, np.maximum(np.abs(rounded2(X, y + 35.8, 21.6, 5.2, 2.55)) - 0.17, TOP - 0.3 - z), 0.06)
            row = np.clip(np.round((y + 35.8) / 1.5), -1, 1); i = np.where(row == 0, np.clip(np.round(X / 2.93), -3, 3), np.clip(np.round(X / 2.93 - 0.5), -3, 2) + 0.5); a = cut(a, np.maximum(length(X - i * 2.93, y + 35.8 - row * 1.5) - 0.72, 12 - z), 0.1)
            # The strap's slots at the corner, the beds of the finger keys.
            a = cut(a, np.maximum(rounded2(z - 12.0, s * x - 65.5, 4.0, 1.9, 0.5), y + 41), 0.15) if s < 0 else a; a = cut(a, np.maximum(rounded2(z - 12.0, y + 40.4, 4.0, 1.9, 0.5), 67 - s * x), 0.15) if s < 0 else a
            a = cut(a, np.maximum(np.maximum(45.0 - s * x, 33.0 - y), np.maximum(z - 12.6, -(d + 2.0) - 0 * z)), 0.3)
        a = union(a, rim(rounded2(x, y + 45.0, 26.4, 3.6, 0.9), np.abs(z - 15.6) - 0.9, 0.3), 0.2)
        a = cut(a, fine(np.maximum(np.abs(z - 6.4) - 0.17, -(d + 0.5))), 0.06)
        for m in (np.maximum(rounded2(x, z - 9.2, 9.0, 3.3, 1.6), y + 40), np.maximum(length(x - 15.5, z - 10) - 2.1, y + 40), np.maximum(np.abs(rounded2(x + 22.8, z - 10.6, 18.8, 5.0, 1.2)) - 0.15, y + 44.2)): a = cut(a, m, 0.12)
        a = cut(a, np.maximum(np.abs(rounded2(y + 2.5, z - 11.4, 17.0, 5.0, 2.45)) - 0.15, 69.8 - x), 0.06)
        a = cut(a, np.maximum(np.maximum(np.abs(np.mod(x + 1.6, 3.2) - 1.6) - 0.85, np.abs(x) - 15.8), np.maximum(41 - y, np.abs(z - 6.4) - 3.4 + 0.02 * x * x * (np.abs(x) > 13))), 0.15)
        for s in (-1, 1):
            for cx, cy in ((58, -36), (40, 36)): a = cut(a, np.maximum(length(x - s * cx, y - cy) - 1.7, z - 1.6), 0.15)
        return a
    Part('base', base, (-73, -49, -5), (73, 47, 26), 'rf_case', 0.5, 5200)
    Part('air', lambda x, y, z: box(x, y, z, (0, 40.4, 6.4), (33, 1.0, 7.4), 0.2), (-18, 39, 1), (18, 42, 11), 'rf_deep', 0.4, 12); block('portbed', (4, -39.4, 9.6), (30, 1, 5.4), 'rf_deep', 0.2, light=12); block('tongue', (0, -41.6, 9.2), (6.6, 4, 0.8), 'rf_deep', 0.2, light=12)
    for cx in (-48.0, 48.0): block('speaker', (cx, -35.8, 12.2), (20, 4.6, 1.2), 'rf_deep', 0.1, light=12)
    for cx, cy, m in STICKS:
        knob('floor', (cx, cy, 11.6), 9.4, 1.8, 'rf_case', light=30); Part('glow', lambda x, y, z, cx=cx, cy=cy: rim(np.abs(length(x - cx, y - cy) - 7.4) - 1.1, np.abs(z - 13.0) - 0.9, 0.4), (cx - 10, cy - 10, 11.5), (cx + 10, cy + 10, 14.5), 'rf_glow', 0.25, 160)
        def stick(x, y, z, cx=cx, cy=cy):
            q = length(x - cx, y - cy); a = union(rim(q - 7.15, np.abs(z - 17.9) - 2.3, 1.1), np.maximum(q - 4.6, np.abs(z - 14.5) - 3), 1.0); a = cut(a, length(q, z - 38.9) - 19.2, 0.5)
            if MODE['plain']: return a
            t = np.arctan2(y - cy, x - cx) * 30 / (2 * math.pi); k = np.abs(np.mod(t + z * 0.7, 1) - 0.5) + np.abs(np.mod(t - z * 0.7, 1) - 0.5); return a + 0.28 * k * (np.abs(z - 17.9) < 1.9) * (q > 5.8)
        Part('stick', stick, (cx - 9, cy - 9, 11), (cx + 9, cy + 9, 24), m, 0.22, 420)
    def cross(x, y, z):
        X, Y = x - CROSS[0], y - CROSS[1]; q = np.maximum(np.abs(X), np.abs(Y)); a = np.maximum(np.minimum(rounded2(X, Y, 20.6, 8.0, 1.2), rounded2(X, Y, 8.0, 20.6, 1.2)), length(X, Y) - 10.6); a = rim(a, np.maximum(z - 18.5 - 0.09 * np.maximum(q - 3, 0), 13 - z), 0.6); g = np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.707; return cut(a, np.maximum(g - 0.25, np.maximum(q - 4.9, 18.0 - z)), 0.15)
    Part('cross', cross, (CROSS[0] - 12, CROSS[1] - 12, 12), (CROSS[0] + 12, CROSS[1] + 12, 21), 'rf_key', 0.25, 480)
    arrow = drawn(lambda X, Y: np.minimum(np.abs(np.maximum(-Y - 0.0, np.abs(X) * 0.8 + Y * 0.6 - 0.85)) - 0.12, np.maximum(np.abs(Y + 0.65) - 0.13, np.abs(X) - 0.95)), 3.4, 3.4, I('marks', '#a9a7a4'))
    for i, (dx, dy) in enumerate(((0, 1), (-1, 0), (0, -1), (1, 0))): put(arrow, (CROSS[0] + dx * 7.0, CROSS[1] + dy * 7.0, 60), 3.4, turn=i * 90, how='sunk', deep=0.14, gloss=0.5, name='mark')
    for cx, cy, t, m in KEYS:
        Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, 16.4), 3.95, 6.0, 2, 0.5), length(length(x - cx, y - cy), z + 6.5) - 26.0, 0.4), (cx - 5, cy - 5, 12), (cx + 5, cy + 5, 21), m, 0.25, 220); s = words(t, 'jostb', I('letters', '#f6f6f4')); put(s, (cx, cy, 60), 3.4 * s.shape[1] / s.shape[0], gloss=0.7, name='letter')
    INK = I('ink', '#2a2f6c')
    def sign(i):
        def paint(p):
            if i == 0: p.box(0, 0, 2.3, 2.3, INK, None, 0, 0.3)
            elif i == 1: p.poly([(0, 1.5), (1.6, 0.1), (1.0, 0.1), (1.0, -1.2), (-1.0, -1.2), (-1.0, 0.1), (-1.6, 0.1)], INK)
            elif i == 2: p.poly([(-1.0, 1.35), (1.5, 0), (-1.0, -1.35)], INK)
            else: t = np.radians(np.arange(-55, 236, 10)); p.line([(1.1 * math.cos(a), 1.1 * math.sin(a)) for a in t], INK, 0.3); p.line([(0, 0.2), (0, 1.35)], INK, 0.3)
        return canvas(4, 4, paint, 28)
    for i, cx in ((0, -20.2), (1, -6.4), (2, 19.8)): knob('small', (cx, 18.1, 16.3), 3.1 if i != 1 else 2.55, 3.0, 'rf_case', e=0.5, light=90); put(sign(i), (cx, 18.1, 60), 4, gloss=0.6, name='sign')
    Part('power', lambda x, y, z: rim(rounded2(x - 4.2, y - 18.1, 8.5, 5.1, 2.5), np.abs(z - 16.3) - 1.5, 0.5), (-1, 14, 14), (10, 22, 19), 'rf_case', 0.25, 110); put(sign(3), (4.2, 18.1, 60), 4, gloss=0.6, name='sign')
    for t, cx, cy, w in (('SELECT', -20.2, 11.8, 7.6), ('START', 19.8, 11.8, 6.6), ('HOME', -6.4, 24.6, 6.6), ('POWER', 5.0, 24.6, 8.2)): put(words(t, 'mich', INK), (cx, cy, 60), w, gloss=0.6, name='word')
    k = words('TF CARD', 'mich', I('card', '#353b80')); put(k, (-22.8, -60, 10.6), 12, 'front', how='sunk', deep=0.12, gloss=0.6, name='word')
    for cy, f in ((-8.4, 0), (3.4, 1)): knob('volume', (70.1, cy, 11.4), 2.3, 1.6, 'rf_case', 0, 0.3, light=80); put(drawn(lambda X, Y, f=f: np.minimum(np.maximum(np.abs(Y) - 0.16, np.abs(X) - 1.0), np.maximum(np.abs(X) - 0.16, np.abs(Y) - 1.0) + (0 if f else 9)), 2.6, 2.6, INK), (90, cy, 11.4), 2.6, 'right', gloss=0.6, name='mark')
    for s, one, two in ((-1, 'L1', 'L2'), (1, 'R1', 'R2')):
        # The upper key wraps round the corner; the lower one is a half disc curling away from the body.
        Part('bumper', lambda x, y, z, s=s: both(np.maximum(rounded2(x, y + 20, 142.8, 133.0, 8.5), np.maximum(45.8 - s * x, 33.8 - y)), np.abs(z - 9.7) - 2.75, 0.7), (min(s * 44, s * 73), 32, 6), (max(s * 44, s * 73), 48.5, 14), 'rf_key', 0.3, 340)
        def trigger(x, y, z, s=s): X = s * x - 57.9; d = np.maximum(length(X / 11.6, np.minimum(z - 6.2, 0) / 12.0) * 11.6 - 11.6, z - 6.6); o = 45.6 + 0.028 * np.maximum(4 - z, 0) ** 2; return both(np.maximum(d, np.maximum(o - 2.6, 36 + 0 * y) - y), y - o, 0.8)
        Part('trigger', trigger, (min(s * 45, s * 71), 36, -8), (max(s * 45, s * 71), 52, 8), 'rf_key', 0.33, 420)
        for t, z in ((one, 9.7), (two, 0.2)): k = words(t, 'mich', I('words', '#a5a3a0')); put(k, (s * 57.6, 90, z), 5.4, 'back', how='sunk', deep=0.15, gloss=0.5, name='word')
        for cx, cy in ((58, -36), (40, 36)): knob('screw', (s * cx, cy, 1.7), 1.4, 0.8, 'rf_deep', e=0.3, light=30)
    L = nds.lid(TIP, AX, 43.6)
    nds.rolled(AX, (('roll', -50.0, 50.0, 5.6),), 'rf_case')
    def top(x, y, z):
        d = rounded2(x, y, 140.0, 77.0, 6.5); q = np.maximum(d + 4.5, 0); a = np.maximum(np.maximum(d, z - 3.2), -4.5 + (4.5 - np.sqrt(np.maximum(20.25 - np.minimum(q, 4.5) ** 2, 0))) * 0.9 - z); a = np.maximum(a, z - 3.2 + 0.4 * np.maximum(d + 0.9, 0) ** 2); a = cut(a, np.maximum(rounded2(x, y, 136.6, 73.6, 5.0), 2.2 - z), 0.1)
        # Outside: the maker's ring, open in one quarter, a wedge sunk beside it, hairlines leading away.
        Y = y + 1.0; r = length(x, Y); ring = np.maximum(np.abs(r - 19.0) - 0.42, -np.maximum(-Y, x)); a = cut(a, np.maximum(ring, z + 4.0), 0.12); w = np.maximum(np.maximum(r - 18.6, x), Y); a = cut(a, np.maximum(w, z + 4.5 - 1.1 * np.clip(-Y / 19, 0, 1)), 0.1)
        for m in (np.maximum(np.abs(Y) - 0.16, np.maximum(x, -62 - x)), np.maximum(np.abs(Y) - 0.16, np.maximum(21 - x, x - 62)), np.maximum(np.abs(x) - 0.16, np.maximum(Y + 20.5, -36.5 - Y)), np.maximum(np.abs(x) - 0.16, np.maximum(17 - Y, Y - 36))): a = cut(a, np.maximum(m, z + 4.15), 0.06)
        return a
    Part('lid', top, (-72, -40, -6), (72, 40, 4.5), 'rf_case', 0.45, 1700, L); Part('neck', lambda x, y, z: both(np.maximum(np.abs(x) - 49.8, np.abs(y + 39.5) - 4.0), np.abs(z + 0.8) - 3.4, 0.6), (-52, -45, -6), (52, -34, 4), 'rf_case', 0.5, 120, L)
    Part('glass', lambda x, y, z: rim(rounded2(x, y, 136.2, 73.2, 4.8), np.maximum(z - 3.0, 1.5 - z), 0.25), (-70, -38, 0), (70, 38, 4.5), 'rf_glass', 0.45, 120, L); Part('screen', lambda x, y, z: np.maximum(rounded2(x, y, 121.8, 68.5, 0.8), np.abs(z - 2.55) - 0.47), (-62, -36, 1), (62, 36, 4), 'rf_lcd', 0.3, 40, L)
