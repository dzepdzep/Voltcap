"""
Nintendo 3DS CTR-001 (2011), aqua blue, open on the table with its stylus. 134 x 74 x 21 mm closed. Both faces straightened from Nintendo-3DS-AquaOpen
(Evan-Amos, public domain) on the 61.4 x 46 and 76.8 x 46 mm screens. Only that one photo: back edge, outside of the lid approximate (two camera eyes, wordmark).
"""
from kit import *
import nin
from nds import rolled, lid

SETS = {'3ds': dict(console=('n3ds_console', 0, 12, -14), pad=('n3ds_stylus', 54, -62, 24), cam=(-4, 40, 1.0))}
mat('t_case', '#05749b', 0.3, 0.02, 0.5, 0.25); mat('t_low', '#16a9c4', 0.25, 0, 0.6, 0.15); mat('t_black', '#101113', 0.28, 0.01, 0.3); mat('t_lcd', '#55585d', 0.1, 0, 0.8); mat('t_pad', '#8f92a8', 0.6, 0.02); mat('t_deep', '#060607', 0.8); mat('t_metal', '#c3c5c8', 0.2, 0, 0, 0.9); mat('t_led', '#3fa9ff', 0.3, glow=1.0); mat('t_eye', '#1b2026', 0.05, 0, 1.0)
AX = (34.6, 13.0)


def console():
    K = (('X', 48.6, 13.9), ('Y', 41.4, 6.7), ('A', 55.8, 6.7), ('B', 48.6, -0.5))
    def base(x, y, z):
        d = rounded2(x, y + 0.6, 130.5, 72.4, 4.4); a = both(d, np.abs(z - 9.2) - 3.4, 0.9); a = cut(a, np.maximum(length(y - AX[0], z - AX[1]) - 6.0, 10.0 - z), 0.3); a = cut(a, np.maximum(27.6 - y, 11.4 - z), 0.5)
        a = cut(a, np.maximum(rounded2(x, y + 3.2, 68.6, 60.0, 1.4), 12.1 - z), 0.2); a = cut(a, np.maximum(rounded2(x, y, 61.6, 46.2, 0.6), 11.2 - z), 0.12)
        r = length(x + 49.0, y - 9.5); a = cut(a, np.maximum(r - 11.6, 11.9 - z - 0.0 * r), 0.4); a = cut(a, np.maximum(r - 9.6, 9.6 - z), 0.3)
        cr = np.minimum(rounded2(x + 49.3, y + 15.3, 19.0, 7.0, 1.0), rounded2(x + 49.3, y + 15.3, 7.0, 19.0, 1.0)); a = cut(a, np.maximum(cr, 9 - z), 0.2)
        for _, cx, cy in K: a = cut(a, np.maximum(length(x - cx, y - cy) - 4.0, 9 - z), 0.2)
        a = cut(a, np.maximum(rounded2(x - 40.4, y + 27.2, 5.7, 5.7, 0.9), 10 - z), 0.15); return cut(a, np.maximum(length(x - 28.5, y + 34.3) - 0.5, 11.6 - z), 0.05)
    Part('base', base, (-66, -38, 5), (66, 37, 14), 't_case', 0.46, 3200)
    def low(x, y, z):
        d = rounded2(x, y + 0.2, 133.6, 73.4, 5.0); a = both(d, np.abs(z - 3.6) - 3.6, 1.8)
        a = cut(a, np.maximum(length(x - 3.2, z - 4.2) - 1.9, y + 33), 0.2); a = cut(a, np.maximum(rounded2(y - 12, z - 4.0, 17, 2.6, 0.5), 65.2 - x), 0.15)
        for cx in (42, 53): a = cut(a, np.maximum(rounded2(x - cx, z - 5.6, 1.6, 0.9, 0.3), y + 36.3), 0.05)
        return cut(a, np.maximum(rounded2(x + 2, z - 3.6, 36, 4.0, 0.5), 33 - y), 0.15)
    Part('low', low, (-68, -38, -1), (68, 38, 8), 't_low', 0.5, 1500); block('jack', (3.2, -32.4, 4.2), (4, 1, 4), 't_deep', 0.1, light=12)
    block('lcd', (0, 0, 11.3), (61.4, 46.0, 0.3), 't_lcd', 0.05, light=12); block('slots', (-2, 32.6, 3.6), (36, 1.6, 4), 't_deep', 0.1, light=12); block('vol', (66.2, 12, 4.0), (1.8, 4.5, 2.2), 't_metal', 0.4); block('power', (40.4, -27.2, 11.6), (5.1, 5.1, 2.7), 't_case', 0.7)
    knob('well', (-49, 9.5, 10.0), 9.7, 0.9, 't_deep', e=0.1); Part('slide', lambda x, y, z: cut(both(length(x + 49, y - 9.5) - 7.7, np.abs(z - 12.6) - 1.5, 1.0), ball(x, y, z, (-49, 9.5, 36.0), (22.9, 22.9, 22.9)), 0.4), (-58, 1, 10), (-40, 19, 15), 't_pad', 0.3, 300); knob('slidefoot', (-49, 9.5, 11), 4, 3, 't_pad', e=0.1)
    nin.cross(-49.3, -15.3, 8.9, 6.2, 14.4, 9.6, mt='t_case', arrows=False, dish=0.0)
    W = '#e6eef2'
    for t, cx, cy in K: knob('key', (cx, cy, 12.1), 3.6, 4.6, 't_case', e=0.6, light=170, dish=-0.35); put(words(t, 'inter', W), (cx, cy, 60), 2.5, gloss=0.6, name='sign')
    bar = drawn(lambda X, Y: np.maximum(np.abs(X) - 0.17, np.abs(Y) - 1.45), 0.7, 3.2, W)
    for dx, dy, t in ((0, 5.3, 0), (0, -5.3, 0), (5.3, 0, 90), (-5.3, 0, 90)): put(bar, (-49.3 + dx, -15.3 + dy, 60), 0.55, turn=t, gloss=0.6, name='mark')
    Part('bar', lambda x, y, z: cut(both(rounded2(x, y + 29.4, 66.4, 6.4, 1.0), np.abs(z - 11.5) - 1.0, 0.4), np.maximum(np.abs(np.abs(x) - 11) - 0.12, 12.2 - z), 0.05), (-34, -33, 10), (34, -25, 13), 't_case', 0.3, 160)
    for t, x, w in (('SELECT', -20.9, 7.6), ('HOME', 2.2, 6.4), ('START', 20.6, 6.2)): put(words(t, 'inter', W), (x, -29.6, 60), w, gloss=0.6, name='word')
    put(drawn(lambda X, Y: np.maximum(np.minimum(np.maximum(np.abs(X) - 1.0, np.abs(Y + 0.5) - 0.9), np.maximum(-Y + 0.1, np.abs(X) * 0.72 + Y * 0.69 - 1.15)), -np.maximum(np.abs(X) - 0.3, np.abs(Y + 1.0) - 0.45)), 4, 4, W), (-3.5, -29.5, 60), 2.9, gloss=0.6, name='mark')
    put(power_sign(W), (40.4, -27.2, 60), 2.6, gloss=0.6, name='mark'); put(words('POWER', 'inter', W), (48.2, -27.2, 60), 7.2, gloss=0.6, name='word')
    for s in (-1, 1): Part('shoulder', lambda x, y, z, s=s: both(np.maximum(rounded2(x, y + 0.2, 133.4, 73.2, 5.0), np.maximum(47 - s * x, 29.4 - y)), np.abs(z - 8.6) - 2.3, 0.7), (min(s * 46, s * 68), 28, 5), (max(s * 46, s * 68), 38, 12), 't_case', 0.3, 220)
    rolled(AX, (('ends', -65.4, -53.0, 5.4), ('roll', -52.7, 50.6, 5.2), ('ends', 50.9, 65.4, 5.4)), 't_case'); L = lid(36.0, AX, 31.0); Part('led', lambda x, y, z: np.maximum(np.abs(length(y - AX[0], z - AX[1]) - 5.45) - 0.12, np.maximum(np.abs(x - 58.4) - 0.7, np.abs(y - AX[0] + 1.0) - 0.8)), (57, 31, 16), (60, 36, 19.5), 't_led', 0.15, 40)
    def top(x, y, z):
        d = rounded2(x, y - 5.6, 133.4, 61.4, 5.0); a = both(d, np.abs(z + 3.9) - 3.9, 1.4); a = cut(a, np.maximum(rounded2(x, y - 5.2, 129.0, 57.6, 3.6), -0.55 - z), 0.15); a = cut(a, np.maximum(np.maximum(np.abs(x - 64.0) - 1.3, np.abs(y + 8) - 8), -1.6 - z), 0.15); a = cut(a, np.maximum(np.abs(z + 4.6) - 0.16, -(d + 0.4)), 0.08)
        for s in (-1, 1): a = cut(a, np.maximum(length(x - s * 17.5, y - 27) - 3.2, z + 7.3), 0.2)
        return a
    Part('lid', top, (-68, -26, -9), (68, 37, 1), 't_case', 0.5, 2000, L)
    def panel(x, y, z):
        a = both(rounded2(x, y - 5.2, 128.4, 57.0, 3.4), np.abs(z + 0.7) - 0.65, 0.25); a = cut(a, np.maximum(rounded2(x, y, 77.0, 46.2, 0.4), -0.35 - z), 0.1); a = cut(a, np.maximum(np.maximum(np.abs(x - 64.0) - 1.3, np.abs(y + 8) - 8), -9 - z), 0.1); a = cut(a, np.maximum(length(x - 0.3, y - 30.0) - 2.2, -0.45 - z), 0.08)
        for s in (-1, 1):
            for dx, dy in ((0, 0), (3.1, 0), (-3.1, 0), (0, 3.1), (0, -3.1)): a = cut(a, np.maximum(length(x - s * 52 - dx, y - 5.0 - dy) - 0.65, -1.2 - z), 0.06)
        return a
    Part('panel', panel, (-66, -25, -2), (66, 35, 0.5), 't_black', 0.4, 700, L); block('lcd', (0, 0, -0.3), (76.8, 46.0, 0.25), 't_lcd', 0.05, light=12, at=L); knob('eye', (0.3, 30, -0.35), 1.9, 0.3, 't_eye', e=0.05, light=50, at=L); knob('eye2', (0.3, 30, -0.2), 0.8, 0.25, 't_deep', e=0.05, light=30, at=L)
    for s in (-1, 1): block('grille', (s * 52, 5, -1.5), (9, 9, 0.7), 't_deep', 0.2, light=12, at=L)
    block('depth', (64.0, -5.2, -0.6), (2.1, 5.4, 2.0), 't_metal', 0.35, at=L); block('neck', (-1, -28.2, -2.9), (102, 6, 4.6), 't_case', 0.8, light=40, at=L)
    for s in (-1, 1): knob('camera', (s * 17.5, 27, -7.5), 3.0, 0.9, 't_eye', e=0.2, light=60, at=L)
    put(words('OFF', 'inter', W), (58.4, -12.4, 60), 4.2, gloss=0.5, name='word', frame=L); put(drawn(lambda X, Y: np.maximum(np.maximum(np.abs(Y) - 3.3, -X - 0.55), X * 0.985 + (-Y) * 0.16 - 0.03), 1.6, 7.0, W), (61.9, -8.6, 60), 1.1, gloss=0.5, name='mark', frame=L)
    put(art('b_3DS', (0, 0, 1, 1), colour='#c9d5da'), (0, 3, -60), 38, 'down', gloss=0.3, name='name', frame=L)


def stylus():
    Part('stylus', lambda x, y, z: union(union(np.maximum(length(x, z) - 2.1, np.abs(y - 15) - 27), np.maximum(length(x, z) - 1.45, np.abs(y + 20) - 15), 0.2), np.maximum(length(x, z) - 0.5 - np.clip((y + 42) * 0.25, 0, 0.95), np.maximum(-41 - y, y + 34)), 0.3), (-3, -43, -3), (3, 44, 3), 't_black', 0.25, 600)
