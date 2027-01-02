"""
Nintendo Game Boy Color CGB-001 (1998), grape. 78 x 133.5 x 27.4 mm. Face straightened from Nintendo-Game-Boy-Color-FL, back from -BL / -BR (Evan-Amos, public
domain; that one is clear violet, the shape is the same); the colour after Game-Boy-Color-Purple (Evan-Amos, public domain).
"""
from kit import *
import nin
from gameboy import turned

SETS = {'gbc': dict(console=('gbc_hand', 0, 0, 0), hand=(133.5, 27.4), stand='gbc_stand', pad=None, cam=(-20, 16, 1.0))}
mat('gc_case', '#4a2f96', 0.42, 0.04, 0.15); mat('gc_frame', '#121215', 0.08, 0, 0.9); mat('gc_lcd', '#8d958d', 0.16, 0, 0.7); mat('gc_key', '#1c1c20', 0.36, 0.01, 0.2); mat('gc_deep', '#0c0c0e', 0.8); mat('gc_led', '#c02020', 0.3, glow=0.8); mat('gc_metal', '#9fa0a2', 0.35, 0, 0, 0.8); mat('gc_ir', '#26131c', 0.08, 0, 0.9)


def face(x, y):
    """Straight sides with a slight waist, a bowed bottom."""
    w = 39.0 - 0.9 * np.exp(-np.square((y + 6) / 26)); low = -66.7 + 6.2 * np.square(x / 39.0); a = np.maximum(np.abs(x) - w, np.maximum(y - 66.7, (low - y) * 0.96)); k = 5.0
    qx = np.abs(x) - w + k; qy = np.maximum(y - 66.7, (low - y) * 0.96) + k; return length(np.maximum(qx, 0), np.maximum(qy, 0)) + np.minimum(np.maximum(qx, qy), 0) - k


def bed(x, y, g=0.0):
    low = -5.0 + 2.6 * np.square(x / 34.4) - g; qx = np.abs(x) - 34.4 - g + 2.6; qy = np.maximum(y - 61.8 - g, low - y) + 2.6; return length(np.maximum(qx, 0), np.maximum(qy, 0)) + np.minimum(np.maximum(qx, qy), 0) - 2.6


DOTS = [(0, 0)] + [(r * math.cos(2 * math.pi * i / n + o), r * math.sin(2 * math.pi * i / n + o)) for r, n, o in ((2.9, 6, 0), (5.7, 12, 0.26), (8.4, 18, 0))  for i in range(n)]


def hand(at=None):
    def body(x, y, z):
        d = face(x, y); a = rim(d, np.abs(z + 13.7) - 13.7, 2.6)
        a = cut(a, fine(np.maximum(np.abs(z + 11.4) - 0.2, -(d + 0.5))), 0.1); a = cut(a, np.maximum(bed(x, y, 0.25), -1.6 - z), 0.15)
        a = cut(a, np.maximum(length(x + 22.6, y + 27.1) - 13.0, -0.8 - z), 0.9); cr = np.minimum(rounded2(x + 22.6, y + 27.1, 21.0, 8.2, 1.0), rounded2(x + 22.6, y + 27.1, 8.2, 21.0, 1.0)); a = cut(a, np.maximum(cr, -4 - z), 0.25)
        for cx, cy in ((12.9, -29.0), (26.9, -24.3)): a = cut(a, np.maximum(length(x - cx, y - cy) - 5.1, -4 - z), 0.3)
        for cx in (-5.9, 5.7): a = cut(a, np.maximum(rounded2(x - cx, y + 49.4, 11.0, 6.2, 3.0), -0.6 - z), 0.4); a = cut(a, np.maximum(rounded2(x - cx, y + 49.4, 8.8, 4.0, 1.95), -3 - z), 0.1)
        h = np.min([length(x - 25.2 - u, y + 51.4 - v) for u, v in DOTS], axis=0) - 0.72; a = cut(a, fine(np.maximum(h, -2.6 - z)), 0.08)
        a = cut(a, fine(np.maximum(np.abs(rounded2(x + 0.2, y + 12.4, 20.5, 5.0, 2.5)) - 0.22, -0.4 - z)), 0.08)
        # Top: the infrared window; sides: link port, volume, power switch; bottom: phones.
        a = cut(a, np.maximum(rounded2(x + 8, z + 9, 14, 5.5, 1.2), 65.2 - y), 0.2)
        a = cut(a, np.maximum(rounded2(y - 22, z + 8, 13, 5, 1.2), x + 36.6), 0.3); a = cut(a, np.maximum(rounded2(y - 46, z + 9, 14, 7.0, 1.4), x + 36.0), 0.3); a = cut(a, np.maximum(rounded2(y - 36, z + 8, 16, 4.0, 1.2), 37.0 - x), 0.3)
        a = cut(a, np.maximum(length(x + 20, z + 12) - 3.0, y + 58), 0.2)
        # Back: cartridge bay, label panel, battery door.
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 28.8, 47 - y), z + 19.5), 0.8); a = cut(a, np.maximum(np.maximum(np.abs(x) - 28.8, 12 - y), np.abs(z + 20.6) - 3.4), 0.3)
        a = cut(a, fine(np.maximum(np.abs(rounded2(x, y + 33, 55, 41, 5.5)) - 0.3, z + 26.6)), 0.1); a = cut(a, fine(np.maximum(np.abs(rounded2(x, y + 29, 32, 11, 1.0)) - 0.2, z + 27.1)), 0.08); a = cut(a, np.maximum(rounded2(x, y + 54, 11, 6, 1.2), z + 25.8), 0.3)
        for cx, cy in ((-33, 55), (33, 55), (-33, 2), (33, 2)): a = cut(a, np.maximum(length(x - cx, y - cy) - 2.4, z + 23), 0.3)
        return a
    Part('body', body, (-40, -68, -28.5), (40, 68, 1), 'gc_case', 0.46, 5600, at)
    def frame(x, y, z): a = rim(bed(x, y), np.abs(z + 0.75) - 1.0, 0.4); return cut(a, np.maximum(rounded2(x - 0.6, y - 32.6, 45.8, 43.2, 0.6), -0.55 - z), 0.1)
    Part('frame', frame, (-36, -7, -2.3), (36, 63, 1), 'gc_frame', 0.34, 420, at)
    block('lcd', (0.6, 32.6, -0.55), (45.7, 43.1, 0.25), 'gc_lcd', 0.05, light=12, at=at)
    nin.cross(-22.6, -27.1, 10.0, 7.6, 1.9, -3.2, at, 'gc_key')
    for t, cx, cy in (('B', 12.9, -29.0), ('A', 26.9, -24.3)): knob('key', (cx, cy, 0), 4.75, 6.0, 'gc_key', e=0.8, light=220, at=at, dish=0.3); put(words(t, 'helvb', '#35353b'), (cx, cy, 30), 2.9, gloss=0.35, name='sign', frame=at)
    for cx in (-5.9, 5.7): Part('small', lambda x, y, z, cx=cx: both(rounded2(x - cx, y + 49.4, 8.2, 3.4, 1.65), np.abs(z + 1.2) - 1.9, 0.6), (cx - 5, -52, -4), (cx + 5, -47, 1.2), 'gc_key', 0.26, 150, at)
    block('dark', (25.2, -51.4, -2.9), (20, 20, 0.6), 'gc_deep', 0.2, light=12, at=at); block('irglass', (-8, 65.6, -9), (13.4, 1.4, 5.0), 'gc_ir', 0.4, light=40, at=at); block('pins', (0, 14.5, -20.6), (50, 4, 5), 'gc_deep', 0.3, light=24, at=at)
    block('port', (-36.3, 46, -9), (1.0, 11.5, 4.5), 'gc_deep', 0.3, light=24, at=at); block('power', (37.6, 38, -8), (2.2, 6.5, 3.2), 'gc_key', 0.5, at=at)
    Part('wheel', lambda x, y, z: both(length(x + 31.4, y - 22) - 7.0 - 0.2 * np.cos(np.arctan2(y - 22, x + 31.4) * 38), np.abs(z + 8) - 1.7, 0.3), (-40, 14, -10.5), (-24, 30, -5.5), 'gc_key', 0.28, 260, at)
    Part('latch', lambda x, y, z: both(rounded2(x, y + 53.4, 9, 3.6, 0.8), np.abs(z + 25.6) - 0.9, 0.3), (-6, -57, -28), (6, -50, -24), 'gc_case', 0.3, 80, at)
    for cx, cy in ((-33, 55), (33, 55), (-33, 2), (33, 2)): knob('screw', (cx, cy, -23.6), 2.1, 1.0, 'gc_metal', e=0.3, light=50, at=at)
    z = 30; G = '#c6c7cb'
    put(art('b_GBC', (0, 0, 0.59, 1), colour='#d3d4d8'), (-7.6, 3.9, z), 22.6, gloss=0.3, name='name', frame=at); put(art('p_GBC', (0.594, 0, 1, 1)), (12.0, 3.9, z), 15.6, gloss=0.3, name='name', frame=at)
    knob('led', (-30.9, 41.0, 0.2), 0.95, 0.3, 'gc_led', e=0.1, light=36, at=at); arc = drawn(lambda X, Y: np.maximum(np.abs(length(X + 1.0, Y) - 1.4) - 0.24, 0.2 - X), 2.4, 2.6, G)
    for i in range(3): put(arc, (-28.9 + 2.0 * i, 41.0, z), 1.8, gloss=0.3, name='mark', frame=at)
    put(words('POWER', 'helv', G, 1.06), (-28.2, 37.4, z), 7.2, gloss=0.3, name='word', frame=at); put(nin.nintendo('#392373'), (-0.2, -12.4, z), 16.6, gloss=0.5, name='maker', frame=at)
    put(words('SELECT', 'helv', '#392373', 1.06), (-6.0, -55.2, z), 9.6, gloss=0.5, name='word', frame=at); put(words('START', 'helv', '#392373', 1.06), (5.9, -55.2, z), 8.2, gloss=0.5, name='word', frame=at); put(words('COMM.', 'helv', '#392373', 1.06), (-20, 64.0, z), 8.0, gloss=0.5, name='word', frame=at)
    put(art('b_GB', (0, 0, 1, 1), colour='#392373'), (0, -29, -60), 26, 'down', gloss=0.5, name='name', frame=at)


def stand(): cradle(78, 133.5, 27.4)
