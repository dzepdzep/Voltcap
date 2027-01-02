"""
Nintendo DS Lite USG-001 (2006), black, open on the table with its stylus. 133 x 73.9 x 21.5 mm closed. Both faces straightened from
Nintendo-DS-Lite-Black-Open on the 62 x 46.5 mm screens; stylus from Nintendo-DS-Lite-w-stylus (Evan-Amos, public domain). No rear photo: back edge approximate.
"""
from kit import *
import nin

SETS = {'nds': dict(console=('nds_console', 0, 12, -14), pad=('nds_stylus', 52, -62, 24), cam=(-4, 40, 1.0))}
mat('ds_case', '#17171a', 0.34, 0.015, 0.25); mat('ds_edge', '#1a1a1d', 0.12, 0, 0.8); mat('ds_lcd', '#4a4c50', 0.1, 0, 0.8); mat('ds_key', '#1d1d21', 0.25, 0, 0.5); mat('ds_deep', '#070708', 0.8); mat('ds_led', '#45d060', 0.3, glow=1.0); mat('ds_rub', '#26262a', 0.7)
AX = (35.6, 12.2); TIP = 36.0


def lid(tip=TIP, ax=AX, up=34.0):
    """Where the upper half hangs: its own plane, screen's middle at 0, hinge [up] mm under it."""
    M = pose((0, ax[0], ax[1]), 0, tip); T = np.eye(4); T[1, 3] = up; return M @ T


def rolled(ax, parts, mt, r=5.4):
    for name, a, b, rr in parts: Part(name, lambda x, y, z, a=a, b=b, rr=rr: both(length(y - ax[0], z - ax[1]) - rr, np.abs(x - (a + b) / 2) - (b - a) / 2, 0.8 if abs(a) > 60 or abs(b) > 60 else 0.25), (a - 1, ax[0] - 7, ax[1] - 7), (b + 1, ax[0] + 7, ax[1] + 7), mt, 0.34, 420)


def console():
    def base(x, y, z):
        d = rounded2(x, y + 0.0, 131.5, 73.4, 5.0); a = both(d, np.abs(z - 6.1) - 6.1, 1.5); a = cut(a, np.maximum(length(y - AX[0], z - AX[1]) - 5.9, np.maximum(np.abs(x) - 70, 10.0 - z)), 0.3); a = cut(a, np.maximum(28.6 - y, 10.9 - z), 0.6)
        a = cut(a, np.maximum(np.abs(z - 9.2) - 0.18, -(d + 0.45)), 0.1); a = cut(a, np.maximum(rounded2(x, y, 62.4, 46.8, 0.8), 10.6 - z), 0.12); a = cut(a, np.maximum(np.abs(rounded2(x, y - 0.4, 67.4, 54.0, 1.0)) - 0.16, 11.9 - z), 0.08)
        cr = np.minimum(rounded2(x + 50.3, y - 5.2, 19.6, 7.6, 1.0), rounded2(x + 50.3, y - 5.2, 7.6, 19.6, 1.0)); a = cut(a, np.maximum(cr, 8.5 - z), 0.2)
        for _, cx, cy in K: a = cut(a, np.maximum(length(x - cx, y - cy) - 4.0, 8.5 - z), 0.2)
        for cy in (-17.2, -25.0): a = cut(a, np.maximum(length(x - 41.1, y - cy) - 2.05, 9.5 - z), 0.15)
        # Front: volume slide, cover of the long slot, earphones. Right: power slide, stylus.
        a = cut(a, np.maximum(rounded2(x + 41, z - 6.0, 13, 3.0, 0.5), y + 34.6), 0.15); a = cut(a, np.maximum(np.abs(rounded2(x - 3.5, z - 5.0, 62.5, 8.4, 0.8)) - 0.2, y + 36.0), 0.08); a = cut(a, np.maximum(np.minimum(length(x - 51.5, z - 6.3) - 2.3, rounded2(x - 46.5, z - 6.3, 7, 2.8, 0.4)), y + 31), 0.15)
        a = cut(a, np.maximum(rounded2(y - 7.5, z - 6.5, 13, 3.0, 0.5), 63.9 - x), 0.15); a = cut(a, np.maximum(length(np.maximum(np.abs(y + 14.5) - 0.5, 0), z - 6.5) - 2.9, 63 - x), 0.2); a = cut(a, np.maximum(rounded2(x + 1, z - 5.6, 33.5, 4.6, 0.5), 33 - y), 0.15); a = cut(a, np.maximum(rounded2(x + 38, z - 5.4, 9, 4.4, 0.5), 33 - y), 0.15)
        return a
    K = (('X', 50.1, 15.4), ('Y', 42.6, 7.8), ('A', 57.6, 7.8), ('B', 50.1, 0.2))
    Part('base', base, (-67, -38, -1), (67, 38, 13), 'ds_case', 0.5, 3600)
    block('lcd', (0, 0, 10.7), (62.2, 46.6, 0.3), 'ds_lcd', 0.05, light=12); block('slots', (0, 32.6, 5.4), (96, 2.4, 4), 'ds_deep', 0.2, light=12); block('vol', (-40.5, -35.6, 6.0), (5.0, 2.2, 2.4), 'ds_key', 0.4); block('pow', (64.9, 8.5, 6.5), (2.2, 5.4, 2.4), 'ds_key', 0.4)
    nin.cross(-50.3, 5.2, 9.2, 6.6, 13.9, 9.0, mt='ds_key', arrows=False, dish=0.0)
    for t, cx, cy in K: knob('key', (cx, cy, 11.6), 3.6, 4.6, 'ds_key', e=0.6, light=170, dish=-0.35); put(words(t, 'inter', '#dadbdd'), (cx, cy, 60), 2.5, gloss=0.7, name='sign')
    for t, cy, w in (('START', -17.2, 6.3), ('SELECT', -25.0, 7.6)): knob('small', (41.1, cy, 11.6), 1.8, 2.4, 'ds_key', e=0.4, light=80, dish=-0.3); put(words(t, 'inter', '#d0d1d4'), (44.2 + w / 2, cy, 60), w, gloss=0.6, name='word')
    bar = drawn(lambda X, Y: np.maximum(np.abs(X) - 0.17, np.abs(Y) - 1.5), 0.7, 3.4, '#d9dadc')
    for dx, dy, t in ((0, 5.6, 0), (0, -5.6, 0), (5.6, 0, 90), (-5.6, 0, 90)): put(bar, (-50.3 + dx, 5.2 + dy, 60), 0.55, turn=t, gloss=0.6, name='mark')
    put(words('VOL.', 'inter', '#c6c7ca'), (-41, -60, 9.9), 4.6, 'front', gloss=0.6, name='word'); put(words('POWER', 'inter', '#c6c7ca'), (90, 7.5, 9.9), 6.4, 'right', gloss=0.6, name='word')
    for s in (-1, 1): Part('shoulder', lambda x, y, z, s=s: both(np.maximum(rounded2(x, y, 131.3, 73.2, 5.0), np.maximum(50 - s * x, 29.8 - y)), np.abs(z - 7.6) - 2.9, 0.7), (min(s * 49, s * 67), 28, 3), (max(s * 49, s * 67), 38, 12), 'ds_edge', 0.3, 220)
    rolled(AX, (('ends', -65.6, -50.6, 5.5), ('roll', -50.3, 47.2, 5.35), ('ends', 47.5, 65.6, 5.5)), 'ds_case'); L = lid()
    Part('mic', lambda x, y, z: np.maximum(np.abs(length(y - AX[0], z - AX[1]) - 5.38) - 0.1, np.maximum(np.abs(x + 1.3) - 0.45, np.abs(y - AX[0] + 2.0) - 1.6)), (-2.4, 28, 12), (0, 36, 19), 'ds_deep', 0.15, 60)
    for cx, c in ((60.4, 'ds_led'), (56.5, 'ds_rub')): Part('led', lambda x, y, z, cx=cx: np.maximum(np.abs(length(y - AX[0], z - AX[1]) - 5.55) - 0.12, np.maximum(np.abs(x - cx) - 0.6, np.abs(y - AX[0] + 0.4) - 1.5)), (cx - 1, 32, 15), (cx + 1, 39, 19), c, 0.15, 40)
    def top(x, y, z):
        d = rounded2(x, y - 2.3, 132.6, 64.4, 4.6); a = both(d, np.abs(z + 4.3) - 4.3, 1.7); a = cut(a, np.maximum(rounded2(x, y, 62.4, 46.8, 0.8), -1.4 - z), 0.12); a = cut(a, np.maximum(np.abs(rounded2(x, y - 0.3, 68, 53, 1.0)) - 0.16, -0.3 - z), 0.08); a = cut(a, np.maximum(np.abs(rounded2(x, y - 2.3, 129.2, 61.0, 3.4)) - 0.2, -0.35 - z), 0.12)
        for s in (-1, 1):
            for dx in (-5, 0, 5):
                for dy in (1.9, -3.0): a = cut(a, np.maximum(length(x - s * 50.4 - dx, y - dy) - 0.72, -2 - z), 0.08)
        # The mark pressed into the lid: two rounded frames.
        for cy in (7.2, -1.8): a = cut(a, np.maximum(np.abs(rounded2(x, y - cy, 10.0, 6.6, 1.4)) - 0.5, z + 8.25), 0.15)
        return a
    Part('lid', top, (-67, -31, -9.5), (67, 36, 1), 'ds_case', 0.5, 2600, L); block('lcd', (0, 0, -1.3), (62.2, 46.6, 0.3), 'ds_lcd', 0.05, light=12, at=L); block('neck', (-1.5, -31.4, -2.8), (96, 5, 5.0), 'ds_case', 0.8, light=40, at=L)
    for sx in (-1, 1):
        for cy in (27.6, -26.2): block('pad', (sx * 47.6, cy, 0), (3.4, 2.8, 0.7), 'ds_rub', 0.25, light=40, at=L)


def stylus():
    """87 mm, a wide end that closes the slot."""
    Part('stylus', lambda x, y, z: union(np.maximum(length(x, z * 1.05) - 2.35 - 0.0 * y, np.maximum(-39.5 - y, y - 30)) , union(np.maximum(length(x, z) - 0.55 - np.clip((y + 47) * 0.2, 0, 1.7), np.maximum(-46.5 - y, y + 38.0)), both(rounded2(x, y - 35, 5.6, 14.5, 2.7), np.abs(z) - 2.9, 1.0), 0.6), 0.5), (-4, -48, -4), (4, 44, 4), 'ds_case', 0.28, 700)
