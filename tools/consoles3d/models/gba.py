"""
Nintendo Game Boy Advance AGB-001 (2001), indigo. 144.5 x 82 x 24.5 mm. Measured on VoltCap's own straight picture of it (console_hw/gba) against
Nintendo-Game-Boy-Advance-Purple-FL (Evan-Amos, public domain); the back after Game_Boy_Advance_back (Commons).
"""
from kit import *
import nin
from gameboy import turned

SETS = {'gba': dict(console=('gba_hand', 0, 0, 0), hand=(82, 24.5), stand='gba_stand', pad=None, cam=(-20, 18, 1.0))}
mat('ga_case', '#463d90', 0.36, 0.03, 0.2); mat('ga_frame', '#121315', 0.07, 0, 0.9); mat('ga_lcd', '#565c5d', 0.12, 0, 0.8); mat('ga_white', '#c9cbd0', 0.3, 0.01, 0.3); mat('ga_key', '#cfd0d3', 0.4, 0.02); mat('ga_deep', '#0c0c0e', 0.8); mat('ga_led', '#43d44a', 0.3, glow=0.9); mat('ga_label', '#26272b', 0.4); mat('ga_metal', '#9fa0a2', 0.35, 0, 0, 0.8)
H1 = [(0, 39.6), (7, 39.6), (20, 39.5), (33, 39.2), (38.5, 37.6), (44, 33.9), (52, 30.2), (60, 27.6), (65.0, 25.2), (67.6, 21.5), (69.6, 13), (71.3, 3), (71.9, -6), (71.0, -15), (68.4, -22), (63, -27.2), (55, -30.4), (44.3, -34.2), (36, -37.8), (30, -39.2), (16, -40.3), (7, -40.6), (0, -40.6)]
H2 = [(0, 31.0), (6, 31.0), (16, 30.7), (28, 29.6), (33.5, 28.0), (36.0, 24.5), (37.6, 12), (38.6, -2), (38.9, -12), (38.0, -21.5), (35.6, -26.2), (30, -28.6), (18, -30.9), (7, -31.7), (0, -31.8)]


def whole(h): r = [tuple(p) for p in curve(h, 90, closed=False)]; return r + [(-x, y) for x, y in r[::-1]]


def hand(at=None):
    face = Flat(whole(H1), 0.15, soft=0.3); bed = Flat(whole(H2), 0.12, soft=0.1); white = Flat(whole([(0, 36), (34, 36), (41.0, 37.8), (50, 36.2), (59, 33.4), (65.2, 30.0), (68.6, 25.0), (69.6, 19.0), (71.0, 15), (72.3, 4), (72.9, -6), (72.0, -15.5), (69.2, -22.8), (63.5, -28.0), (55, -31), (40, -30), (0, -30)]), 0.15, soft=0.2)
    def rounding(d, t, r): a = d + r; b = t + r; return length(np.maximum(a, 0), np.maximum(b, 0)) + np.minimum(np.maximum(a, b), 0) - r
    def front(x, y, z):
        d = face(x, y); a = np.maximum(rounding(d, z, 2.8), -11.0 - z); a = cut(a, np.maximum(bed(x, y) - 0.25, -1.6 - z), 0.15)
        cr = np.minimum(rounded2(x + 54.7, y - 6.2, 19.6, 7.4, 1.0), rounded2(x + 54.7, y - 6.2, 7.4, 19.6, 1.0)); a = cut(a, np.maximum(cr, -4 - z), 0.35)
        for cx, cy in ((47.3, 3.3), (60.4, 7.7)): a = cut(a, np.maximum(length(x - cx, y - cy) - 5.0, -4 - z), 0.3)
        for cy in (-12.1, -20.1):
            u, v = turned(x, y, -52.0, cy + 0.9, -7); a = cut(a, np.maximum(rounded2(u, v, 19.0, 5.9, 2.9), -0.55 - z), 0.35); a = cut(a, np.maximum(length(x + 45.4, y - cy) - 2.65, -3 - z), 0.1)
        for i in range(5): u, v = turned(x, y, 51.0, -9.6 - 3.1 * i, 13 - 1.0 * i); a = cut(a, np.maximum(rounded2(u, v, 16.6, 1.25, 0.6), -2.8 - z), 0.12)
        a = cut(a, np.maximum(length(x - 47.0, y - 23.9) - 1.6, -1.0 - z), 0.2)
        return cut(a, fine(np.maximum(np.abs(rounded2(x, y - 34.2, 18.6, 4.5, 2.2)) - 0.16, -0.25 - z)), 0.08)
    Part('front', front, (-74, -42, -12), (74, 41, 1), 'ga_case', 0.42, 4200, at)
    def hull(x, y, z): d = face(x, y); return np.maximum(rounding(d + 0.25, -z - 17.5 - 7.0 * np.exp(-np.power(np.abs(x) / 42, 4.0)) * np.clip(1.05 - 0.02 * np.maximum(y - 5, 0) , 0.5, 1), 5.0), z + 11.35)
    def rear(x, y, z):
        a = hull(x, y, z)
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 29.5, 24 - y), z + 17.5), 0.8); a = cut(a, np.maximum(np.maximum(np.abs(x) - 29.5, -8 - y), np.abs(z + 17.4) - 3.0), 0.2)
        a = cut(a, fine(np.maximum(np.abs(rounded2(x, y + 21.0, 72, 41, 1.5)) - 0.3, z + 18.5)), 0.1); a = cut(a, fine(np.maximum(np.maximum(np.abs(rounded2(x, y + 22, 39, 11, 0.8)) - 0.18, -99), z + 24.0)), 0.08); a = cut(a, np.maximum(rounded2(x, y + 2.5, 14, 9, 1.4), z + 22.5), 0.3)
        for s in (-1, 1): a = cut(a, np.maximum(length(x - s * 48, y - 27) - 2.6, z + 15), 0.3); a = cut(a, np.maximum(length(x - s * 67, y + 17.5) - 2.0, z + 14), 0.3)
        # Bottom edge: volume wheel, phones, power switch; the link port on top.
        a = cut(a, np.maximum(rounded2(x + 45, z + 15, 13, 3.6, 0.8), y + 28), 0.2); a = cut(a, np.maximum(length(x - 36, z + 15.0) - 3.0, y + 33), 0.2); a = cut(a, np.maximum(rounded2(x - 48, z + 15, 11, 3.4, 0.8), y + 29), 0.2)
        return a
    Part('rear', rear, (-74, -42, -25.5), (74, 41, -11), 'ga_case', 0.5, 2600, at)
    # The clear-white shoulders and bumpers at both ends.
    for s in (-1, 1):
        def side(x, y, z, s=s):
            a = both(white(x, y), np.abs(z + 11.2) - 6.4, 2.4); a = np.maximum(a, np.where(y > 0, 40.0 - s * x, (62.0 - s * x) * 0.8)); a = np.maximum(a, -(face(x, y) + 4.2)); gap = np.maximum(np.abs(y - 20.6 + (s * x - 69) * 0.5) - 0.35, 60 - s * x); a = cut(a, gap, 0.3); return a
        Part('shoulder', side, (min(s * 39, s * 75), -32, -19), (max(s * 39, s * 75), 40, -4), 'ga_white', 0.42, 900, at)
    Part('frame', lambda x, y, z: cut(rim(bed(x, y), np.abs(z + 0.75) - 1.0, 0.5), np.maximum(rounded2(x, y - 3.9, 63.6, 42.0, 0.6), -0.55 - z), 0.1), (-40, -33, -2.3), (40, 32, 1), 'ga_frame', 0.34, 480, at)
    block('lcd', (0, 3.9, -0.55), (63.5, 41.9, 0.25), 'ga_lcd', 0.05, light=12, at=at)
    nin.cross(-54.7, 6.2, 9.3, 6.8, 2.2, -3.2, at, 'ga_key')
    for t, cx, cy in (('B', 47.3, 3.3), ('A', 60.4, 7.7)): knob('key', (cx, cy, 0.2), 4.65, 6.0, 'ga_key', e=0.9, light=220, at=at, dish=0.3); put(words(t, 'helvb', '#aeb0b5'), (cx, cy, 30), 2.7, gloss=0.4, name='sign', frame=at)
    for cy in (-12.1, -20.1): knob('small', (-45.4, cy, -0.4), 2.4, 3.4, 'ga_key', e=0.6, light=120, at=at, dish=-0.3)
    block('dark', (51, -16, -3.0), (20, 20, 0.6), 'ga_deep', 0.2, light=12, at=at); knob('led', (47.0, 23.9, -0.6), 1.45, 0.9, 'ga_led', e=0.3, light=50, at=at, dish=-0.2); block('pins', (0, -5.5, -17.4), (52, 4, 4.5), 'ga_deep', 0.3, light=24, at=at)
    Part('wheel', lambda x, y, z: both(length(x + 45, y + 27.6) - 6.4 - 0.18 * np.cos(np.arctan2(y + 27.6, x + 45) * 36), np.abs(z + 15) - 1.4, 0.3), (-53, -36, -17), (-37, -20, -13), 'ga_key', 0.28, 220, at); block('power', (46.5, -30.0, -15), (4.4, 3.2, 2.6), 'ga_deep', 0.4, at=at); block('link', (0, 36.6, -12.2), (15, 5.4, 6.2), 'ga_deep', 0.6, at=at)
    Part('latch', lambda x, y, z: both(rounded2(x, y + 2.2, 11.5, 6, 0.9), np.abs(z + 22.3) - 1.0, 0.4), (-7, -6, -25), (7, 2, -20), 'ga_case', 0.3, 90, at); Part('label', lambda x, y, z: np.maximum(np.maximum(hull(x, y, z) - 0.12, -0.5 - hull(x, y, z)), np.maximum(rounded2(x, y - 11, 70, 12.5, 0.8), z + 18)), (-36, 4, -26), (36, 18, -17), 'ga_label', 0.3, 260, at)
    for s in (-1, 1): knob('screw', (s * 48, 27, -15.6), 2.2, 1.0, 'ga_metal', e=0.3, light=50, at=at)
    z = 30; D = '#2c2670'
    put(art('b_GBA', (0, 0, 1, 1), colour='#d7d8dc'), (0, -23.3, z), 43.4, gloss=0.3, name='name', frame=at); put(nin.nintendo(D), (0, 34.2, z), 15.0, gloss=0.45, name='maker', frame=at)
    put(words('POWER', 'helvb', D), (54.0, 23.9, z), 8.0, gloss=0.45, name='word', frame=at); put(words('START', 'helvb', D), (-53.4, -10.9, z), 6.4, turn=-7, gloss=0.45, name='word', frame=at); put(words('SELECT', 'helvb', D), (-53.6, -18.9, z), 7.2, turn=-7, gloss=0.45, name='word', frame=at)
    for s, t in ((-1, 'L'), (1, 'R')): put(words(t, 'helvb', '#aeb1b7'), (s * 55, 32.2, z), 1.9, turn=-s * 18, gloss=0.4, name='sign', frame=at)
    put(art('b_GBA', (0, 0, 1, 1), colour='#c9cacd'), (19, 14.4, -60), 28, 'down', gloss=0.45, name='name', frame=at); put(words('MODEL NO. AGB-001', 'helvb', '#c9cacd'), (-16, 14.4, -60), 24, 'down', gloss=0.45, name='word', frame=at)
    put(art('b_GB', (0, 0, 1, 1), colour=D), (0, -22, -60), 27, 'down', gloss=0.45, name='name', frame=at)


def stand(): cradle(144.5, 82, 24.5)
