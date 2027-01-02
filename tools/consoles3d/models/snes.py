"""
Super Nintendo, European model SNSP-001 (1992; the Super Famicom's case). 200 x 242 mm, 63 high to the cover, 69 to the eject key.
Measured on Nintendo-Super-Famicom-Console-FL / BR, Super-Famicom-Controller, SNES-Controller-Flat (Evan-Amos, public domain). The American machine is in snesna.py and uses this pad with its own colours.
"""
from kit import *
import nin

SETS = {'snes': dict(console=('snes_console', -35, 70, 18), pad=('snes_pad', 62, -130, -14), cam=(-2, 32, 1.0), plug='snes_plug', port=(-32.5, 0.5, 23.6), out=((-0.7, 32, -8), (0, 1, 0)), r=2.3, mt='nn_wire', via=[(-95, -95), (-70, -165), (15, -60)])}
mat('sn_body', '#a9a9ab', 0.48, 0.05); mat('sn_cover', '#cccccb', 0.46, 0.05); mat('sn_panel', '#8b8c8f', 0.5, 0.05); mat('sn_flap', '#77787b', 0.5, 0.04); mat('sn_dark', '#56585b', 0.45, 0.03); mat('sn_eject', '#96989b', 0.45, 0.04); mat('sn_frame', '#d6d6d4', 0.45, 0.03); mat('sn_deep', '#0a0a0b', 0.8); mat('sn_led', '#d02a20', 0.3, glow=0.7); mat('sn_core', '#8f9092', 0.5, 0.03)
mat('sn_pad', '#c7c7c5', 0.44, 0.04); mat('sn_field', '#9b9b9c', 0.5, 0.05); mat('sn_rubber', '#3b3b3d', 0.6); mat('sn_cross', '#47484a', 0.38, 0.02); mat('sn_plug', '#333437', 0.5, 0.04)
mat('sn_g', '#2f9a56', 0.18, 0, 0.5); mat('sn_b', '#2a56b4', 0.18, 0, 0.5); mat('sn_r', '#cc2f22', 0.18, 0, 0.5); mat('sn_y', '#efb91c', 0.18, 0, 0.5); mat('sn_lilac', '#9f98cc', 0.22, 0, 0.4); mat('sn_purple', '#4b3296', 0.2, 0, 0.45)


def port_hole(x, z, side): return np.minimum(rounded2(x, z, 37, 12.0, 6.0), np.maximum(np.maximum(-x * side, x * side - 18.5), np.abs(z) - 6.0))  # round on one end, square on the other
def port_core(name, cx, cz, y, side, mt, at=None):
    """The seven round contacts: three in the round half, four in the square one."""
    def f(x, y_, z):
        X = (x - cx) * side; Z = z - cz; a = np.maximum(np.maximum(port_hole(X, Z, 1) + 1.9, np.abs(y_ - y - 3.5) - 3.2), 0.5 - np.abs(X + 2.7)); d = None
        for px in (-13.3, -9.0, -4.9, 0.3, 4.6, 8.9, 13.2): q = np.maximum(length(X - px, Z) - 1.55, y_ - y - 5); d = q if d is None else np.minimum(d, q)
        return cut(a, d, 0.1)
    Part(name, f, (cx - 20, y - 1, cz - 7), (cx + 20, y + 8, cz + 7), mt, 0.3, 320, at)


def console():
    def top(y): return 60.6 + 2.4 * y / 242
    def body(x, y, z):
        d = rounded2(x, y - 121, 200, 242, 25); a = both(d * 0.97 + 9.0 * np.clip((z - 36) / 20, 0, 1) ** 2.2 - 0.0, np.abs(z - 33.3) - 22.7, 3.0)
        a = cut(a, np.maximum(rounded2(x, y - 121, 184.6, 228.6, 13), 51 - z), 0.5)
        a = cut(a, np.maximum(np.abs(z - 26) - 0.3, np.maximum(-(d + 0.5), -(np.maximum(rounded2(x, z - 23.5, 141, 22, 11), y - 20)))), 0.15)
        cap = rounded2(x, z - 23.5, 140, 21, 10.5); a = cut(a, np.maximum(np.abs(cap) - 0.35, y - 1.0), 0.15)
        for s in (-1, 1):
            a = cut(a, np.maximum(port_hole((x - s * 32.5) * -s, z - 23.6, 1) - 1.7, y - 1.4), 0.5); a = cut(a, np.maximum(port_hole((x - s * 32.5) * -s, z - 23.6, 1), y - 9), 0.3)
            a = cut(a, np.maximum(np.abs(length(x - s * 61, z - 23.6) - 5.2) - 0.25, y - 0.5), 0.1)
        v = np.maximum(vents(x, y, z, -0.5 + 3.08, 6.16, 3.1, 0), np.maximum(np.abs(x + 0.5) - 67, np.maximum(np.maximum(29 - z, z - 53.5), 236 - y))); a = cut(a, v, 0.3)
        return a
    Part('body', body, (-101, -1, 9), (101, 243, 58), 'sn_body', 0.62, 3200)
    def plinth(x, y, z): a = rim(rounded2(x, y - 122.5, 170, 225, 14), np.abs(z - 6.5) - 6.5, 1.5); return cut(a, np.maximum(np.maximum(np.abs(x + 35) - 43, 226 - y), np.minimum(z - 3.5, 99) * 0 + np.abs(z - 9) - 6), 0.5)
    Part('plinth', plinth, (-87, 8, -1), (87, 237, 14), 'sn_body', 0.7, 320)
    def cover(x, y, z):
        d = rounded2(x, y - 121, 182, 226, 12); a = both(d, np.maximum(z - top(y), 50 - z), 4.5)
        a = cut(a, np.maximum(rounded2(x, y - 119.5, 160.8, 165.8, 8), top(y) - 1.0 - z), 0.2)
        a = cut(a, np.maximum(np.maximum(np.abs(np.abs(x) - 75.5) - 0.3, 60 - np.abs(y - 121)), top(y) - 0.6 - z), 0.12)
        a = cut(a, np.maximum(np.maximum(np.abs(np.abs(x) - 75.5) - 0.3, np.abs(z - 56) - 6), 112.4 - np.abs(y - 121)), 0.12)
        return cut(a, np.maximum(rounded2(x - 58, y - 15, 8.6, 3.6, 1.8), top(y) - 1.4 - z), 0.3)
    Part('cover', cover, (-92, 7, 49), (92, 235, 65), 'sn_cover', 0.55, 1700)
    def panel(x, y, z):
        t = top(y); a = np.maximum(rounded2(x, y - 119.5, 160, 165, 7.7), np.maximum(z - t - 0.25, t - 2.5 - z))
        a = cut(a, np.maximum(rounded2(x, y - 133, 130, 24, 9), t - 1.1 - z), 0.8)
        for cx, w in ((-48, 31), (49.5, 32)): a = cut(a, np.maximum(rounded2(x - cx, y - 67, w, 39, 4), t - 3.6 - z), 0.2)
        return cut(a, np.maximum(rounded2(x - 0.5, y - 67, 58.4, 39, 3), t - 3.6 - z), 0.3)
    Part('panel', panel, (-82, 35, 58), (82, 204, 65), 'sn_panel', 0.5, 900)
    Part('flap', lambda x, y, z: cut(np.maximum(rounded2(x, y - 133, 125, 20.5, 8), np.abs(z - top(y) + 1.5) - 1.3), np.maximum(np.minimum(np.abs(np.abs(x) - 51) - 0.35, np.abs(y - 133) * 0.0 + 99), np.maximum(np.abs(y - 133) - 8, top(y) - 0.8 - z)), 0.1), (-64, 121, 57), (64, 145, 64), 'sn_flap', 0.45, 200)
    for s in (-1, 1): block('tab', (s * 51, 133, float(top(133)) + 0.0), (1.4, 12, 1.4), 'sn_flap', 0.5)
    for cx, w in ((-48, 30.6), (49.5, 31.6)):
        Part('frame', lambda x, y, z, cx=cx, w=w: cut(rim(rounded2(x - cx, y - 67, w, 38.6, 3.8), np.abs(z - top(y) + 1.0) - 1.9, 0.5), np.maximum(rounded2(x - cx, y - 67, w - 5.6, 33, 2), -99), 0.4), (cx - 17, 46, 57), (cx + 17, 88, 65), 'sn_frame', 0.35, 260)
        block('well', (cx, 67, 59.2), (w - 5, 33.6, 1.5), 'sn_deep', 0.2, step=0.6)
    def power(x, y, z):
        t = top(y); a = np.maximum(rounded2(x + 48, y - 64.5, 24.4, 27, 1.5), np.maximum(z - t - 0.3, 59 - z)); hill = both(np.abs(x + 48) - 12.2, np.maximum(z - t - 5.6 + 0.10 * np.square(np.maximum(68 - y, 0)), np.maximum(y - 78, 62 - y)), 1.0)
        g = np.maximum(np.maximum(vents(x, y, z, 70, 2.0, 0.9, 1), np.abs(y - 72) - 4), t + 4.6 - z); return cut(union(a, hill, 0.8), g, 0.2)
    Part('power', power, (-62, 49, 58), (-34, 80, 70), 'sn_dark', 0.38, 420)
    Part('eject', lambda x, y, z: both(rounded2(x - 0.5, y - 67, 57, 37.6, 3), np.maximum(z - top(y) - 6.2 + 0.0052 * np.square(np.maximum(82 - y, 0)) + 0.012 * np.square(np.maximum(y - 78, 0)) * 4, 59 - z), 1.6), (-30, 46, 58), (31, 88, 71), 'sn_eject', 0.45, 500)
    Part('reset', lambda x, y, z: cut(rim(rounded2(x - 49.5, y - 67, 25.4, 32.4, 1.8), np.abs(z - top(y) + 0.4) - 2.0, 0.5), ball(x, y, z, (49.5, 67, float(top(67)) + 100.4), (99.6, 99.6, 99.6)), 0.3), (35, 49, 58), (64, 85, 65), 'sn_dark', 0.38, 220)
    block('led', (58, 15, 60.0), (7.6, 2.6, 1.0), 'sn_led', 0.4)
    for s in (-1, 1):
        cx = s * 32.5; block('portbed', (cx, 9.0, 23.6), (38, 0.8, 13), 'sn_deep', 0.2); port_core('portcore', cx, 23.6, 0.9, -s if s < 0 else -s, 'sn_core')
    L = '#e8e8e6'; z = 75
    put(nin.super_emblem(), (57.5, 179.5, z), 16.5, gloss=0.7, name='emblem'); Part('disc', lambda x, y, z: np.maximum(length(x - 57.5, y - 179.5) - 12, np.abs(z - top(y) - 0.15) - 0.25), (44, 166, 60), (71, 193, 65), 'sn_body', 0.35, 60)
    put(nin.super_nintendo('#4a4b50'), (-50, 21.5, z), 46, gloss=0.5, name='name')
    put(words('POWER', 'helvb', L, 1.25), (-48, 55.5, z), 15, gloss=0.5, name='word'); put(words('RESET', 'helvb', L, 1.25), (49.5, 55.5, z), 15, gloss=0.5, name='word'); put(words('EJECT', 'helvb', '#c3c4c6', 1.25), (0.5, 59, z), 15, gloss=0.5, name='word'); put(words('POWER', 'helvb', '#b2b2b1', 1.25), (58, 20.5, z), 9, gloss=0.5, name='word')
    put(drawn(lambda X, Y: np.abs(Y + 1.2 - np.abs(X) * 0.45) - 0.28, 7, 3.6, '#5f6063'), (0, 126.5, z), 7, gloss=0.5, name='arrow')
    for s, t in ((-1, '1'), (1, '2')): put(nin.nes(t, '#7d7e81'), (s * 61, -8, 23.6), 3.4 if t == '2' else 1.8, 'front', gloss=0.5, name='number')
    b = 226.3; block('avbed', (-35, b, 9), (84, 0.8, 11.6), 'sn_panel', 0.2); block('av', (21 - 42, b + 0.6, 10.6), (22, 0.8, 6.6), 'sn_deep', 0.2) ; block('avt', (-21, b + 1.0, 10.6), (17, 1.0, 1.4), 'sn_dark', 0.2); socket('rca:steel', -44, 9, b + 0.2); block('chan', (-56, b + 0.6, 10), (6, 0.8, 3.4), 'sn_deep', 0.2); knob('dc', (-69, b + 0.6, 9), 3.8, 1.0, 'sn_deep', 1, 0.1); knob('dcpin', (-69, b + 1.0, 9), 1.1, 1.4, 'k_steel', 1, 0.3, 0.25, 30)
    for x, t, w in ((-21, 'MULTI OUT', 15), (-44, 'RF OUT', 9), (-56, 'CH1-CH2', 9), (-69, 'DC', 4)): put(words(t, 'helvb', '#a6a7a9', 1.2), (x, b + 8, 4.9), w, 'back', gloss=0.5, name='word')
    block('inside', (0, 220, 44), (150, 28, 24), 'sn_deep', 0.5, step=0.8, light=12)
    for s in (-1, 1):
        for y in (28, 214): knob('foot', (s * 66, y, 0.4), 7, 1.4, 'k_rubber', light=60)


def pad(at=None, kind='pal'):
    us = kind == 'us'; C = 42.2; BX = 41.4
    K = (('Y', 27.7, 0.0, 'sn_lilac' if us else 'sn_g'), ('X', 41.3, 10.6, 'sn_lilac' if us else 'sn_b'), ('A', 55.2, 0.0, 'sn_purple' if us else 'sn_r'), ('B', 41.3, -10.6, 'sn_purple' if us else 'sn_y')); q = math.radians(37.8)
    def plan(x, y):
        lobes = length(np.abs(x) - C, y) - 30.7; bar = np.maximum(np.abs(x) - C, np.maximum(y - 30.7, -23.8 - y)); k = 9.0; h = np.clip(0.5 + 0.5 * (bar - lobes) / k, 0, 1); s = bar * (1 - h) + lobes * h - k * h * (1 - h); return np.where(y < 0, s, np.minimum(lobes, bar))
    def slot(x, y, w=6.9): u = math.cos(q) * x + math.sin(q) * y; v = -math.sin(q) * x + math.cos(q) * y; return length(np.maximum(np.abs(u) - 8.6, 0), v) - w
    def slots(x, y): return np.minimum(slot(x - 34.5, y - 5.3), slot(x - 48.25, y + 5.3))
    def dome(x, y): return -0.35 * np.square(length(np.maximum(np.abs(x) - C, 0), y) / 30)
    def body(x, y, z):
        d = plan(x, y); a = both(rim(d, np.abs(z + 7.5) - 7.5, 4.2), z - dome(x, y), 0.8)
        a = cut(a, np.maximum(np.abs(z + 8.2) - 0.25, -(d + 0.5)), 0.12)
        a = cut(a, ball(x, y, z, (-C, 0, 94.9), (96.5, 96.5, 96.5)), 0.6)                                    # the shallow dish under the cross
        cr = lambda m: np.minimum(np.maximum(np.abs(x + C) - 12.9 - m, np.abs(y) - 4.9 - m), np.maximum(np.abs(x + C) - 4.9 - m, np.abs(y) - 12.9 - m)); a = cut(a, np.maximum(cr(0), -5 - z), 0.5)
        a = cut(a, np.maximum(length(x - BX, y) - 27.2, -1.0 - z), 0.2)
        for cx in (-13.4, 2.2): X = x - cx; Y = y + 4.5; u = math.cos(q) * X + math.sin(q) * Y; v = -math.sin(q) * X + math.cos(q) * Y; a = cut(a, np.maximum(rounded2(u, v, 12.6, 4.6, 2.3), -3 - z), 0.3)
        a = cut(a, np.maximum(rounded2(np.abs(x) - 41, y - 34, 33, 14, 3), np.abs(z + 7) - 3.9), 0.4)          # the shoulder keys' openings
        return a
    Part('body', body, (-74, -32, -16), (74, 32, 1), 'sn_pad', 0.45, 2600, at)
    def field(x, y, z):
        a = np.maximum(length(x - BX, y) - 27.0, np.abs(z + 0.75) - 0.8); a = cut(a, np.maximum(slots(x, y) - 0.25, -0.5 - z), 0.1)
        return a
    Part('field', field, (13, -28, -2.5), (70, 28, 1), 'sn_field', 0.32, 220, at)
    def islands(x, y, z):
        a = np.maximum(slots(x, y), np.abs(z + 0.3) - 0.5)
        for _, cx, cy, _ in K: a = cut(a, length(x - cx, y - cy) - 5.7, 0.15)
        return a
    Part('island', islands, (16, -25, -1.5), (67, 25, 1), 'sn_pad', 0.3, 220, at)
    for c, cx, cy, m in K: knob('button', (cx, cy, 0.3), 5.35, 5.2, m, e=0.9, light=240, at=at, dish=0.8 if us and c in 'XY' else -0.7)
    nin.cross(-C, 0, 12.2, 8.4, 2.3, -4, at, 'sn_cross')
    for cx in (-13.4, 2.2):
        def pill(x, y, z, cx=cx): X = x - cx; Y = y + 4.5; u = math.cos(q) * X + math.sin(q) * Y; v = -math.sin(q) * X + math.cos(q) * Y; return rim(rounded2(u, v, 11.8, 3.9, 1.95), np.abs(z) - 1.5, 0.7)
        Part('pill', pill, (cx - 7, -11, -2.5), (cx + 7, 2, 2.5), 'sn_rubber', 0.27, 130, at)
    for s in (-1, 1): Part('shoulder', lambda x, y, z, s=s: both(rim(np.maximum(plan(x, y) - 1.3, np.abs(x - s * 41) - 15.8), np.abs(z + 7) - 3.5, 1.0), 22 - y, 0.5), (s * 41 - 18, 20, -12), (s * 41 + 18, 34, -2), 'sn_pad', 0.4, 260, at)
    W = '#c9c9c8'; D = '#7c7d81'
    for t, x, y in (('X', 50.6, 17.2), ('Y', 19.0, -6.3), ('A', 64.2, 6.2), ('B', 33.0, -17.3)): put(words(t, 'helvi' if us else 'helvb', W), (x, y, 8), 3.0, gloss=0.5, name='letter', frame=at)
    for t, x, w in (('SELECT', -14.2, 10.6), ('START', 1.4, 9.0)): put(words(t, 'helvi', D, 0.72), (x, -15, 8), w, gloss=0.5, name='word', frame=at)
    put(nin.super_nintendo('#85868b'), (-5.7, 19.3, 8), 34.5, gloss=0.5, name='name', frame=at)
    Part('neck', lambda x, y, z: np.maximum(length(x + 0.7, z + 8) - 3.0, np.abs(y - 31) - 3), (-5, 27, -12), (4, 35, -4), 'nn_wire', 0.4, 80, at)


def plug():
    """The wide seven-pin plug: a flat block with a sunk field, its boot and lead."""
    def grip(x, y, z): a = both(rounded2(x, z, 41, 15.6, 3.0), np.abs(y + 11) - 11.5, 1.4); a = cut(a, np.maximum(rounded2(x, y + 12, 27, 11, 1.5), 7.0 - z), 0.3); return a
    Part('grip', grip, (-22, -24, -9), (22, 2, 9), 'sn_plug', 0.42, 420)
    Part('boot', lambda x, y, z: cut(np.maximum(length(x, z) - 4.4 + 0.10 * np.maximum(-y - 22, 0), np.abs(y + 29.5) - 8.5), fine(np.maximum(vents(x, y, z, -26, 3, 1, 1), 3.2 - length(x, z))), 0.2), (-7, -39, -7), (7, -20, 7), 'nn_wire', 0.38, 200)
