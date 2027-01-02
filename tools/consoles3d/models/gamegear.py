"""
Sega Game Gear (1990). 210 x 113 x 38 mm. Measured on Game-Gear-Handheld (Evan-Amos, public domain), straightened by its 3.2 inch 4:3 picture and brought to the real width.
The back (battery humps, cartridge slot) follows descriptions of the machine: its lines are approximate.
"""
from kit import *
import sg

SETS = {'gamegear': dict(console=('gamegear_hand', 0, 0, 0), hand=(113, 38), stand='gamegear_stand', pad=None, cam=(-20, 18, 1.0))}
mat('gg_case', '#2a2b2f', 0.46, 0.10); mat('gg_band', '#232428', 0.3, 0.03, 0.2); mat('gg_shield', '#08080a', 0.07, 0, 1.0); mat('gg_bezel', '#6f7075', 0.34, 0.02); mat('gg_lcd', '#4d504f', 0.14, 0, 0.7); mat('gg_key', '#101012', 0.12, 0, 0.9); mat('gg_start', '#3b63c4', 0.2, 0, 0.6); mat('gg_deep', '#070708', 0.85); mat('gg_led', '#d4463a', 0.25, glow=0.5); mat('gg_low', '#242529', 0.52, 0.09)


def sc(p): return [((x - 3.2) * 1.034, (y + 15) * 1.05) for x, y in p]          # the picture's grid -> millimetres from the middle
def at_(x, y): return (x - 3.2) * 1.034, (y + 15) * 1.05


HALF = [(0, 56.6), (30, 55.6), (60, 53.6), (80, 52.0), (92, 51.0), (96.4, 48.4), (98.6, 43), (101.5, 30), (103.6, 14), (104.9, -6), (105, -22), (103.4, -36), (98.5, -46), (90, -51.6), (74, -54), (40, -56.2), (0, -57)]
BAND = [(0, 62), (71, 62), (70.5, 53), (66.5, 32), (58, 5), (49.6, -12.5), (43, -20.5), (33, -25.0), (16, -27.0), (0, -27.4)]
SHLD = [(0, 51.4), (22, 50.6), (44, 48.4), (55, 46.4), (62, 41.5), (62.4, 33), (56, 10), (47.5, -9.5), (41, -17.6), (32, -21.4), (16, -23.2), (0, -23.6)]


def half(p): return p + [(-x, y) for x, y in p[::-1] if x]


def hand(at=None):
    o = Flat(curve(half(HALF), 420, smooth=0.5), 0.25, soft=0.4); band = Flat(curve(half(BAND[:2]) if False else [(x, y) for x, y in half(BAND)], 400, smooth=0.6), 0.25, soft=0.3); sh = Flat(curve(half(SHLD), 400, smooth=0.5), 0.2, soft=0.25)
    DX, DY = at_(-79, -3); B2 = at_(85, 0.8); B1 = at_(69, -10.8); ST = at_(69.8, 17)
    hx = lambda x, y: 9.0 * np.exp(-np.power(np.maximum(-band(x, y) * 0 + band(x, y), 0) / 30.0, 2)) * 0
    def skin(x, y):
        """How far the case's front lies under its middle: rounded grips and the hollow the thumb finds under each key."""
        a = np.abs(x); z = -0.00075 * np.square(np.maximum(a - 60, 0)) * 2.0 - 0.0035 * np.square(np.maximum(-y - 22, 0)) * 1.1
        q = math.radians(-35); u = math.cos(q) * (x - 76) + math.sin(q) * (y - 1); v = -math.sin(q) * (x - 76) + math.cos(q) * (y - 1); z = z - 2.6 * np.clip(1.4 * (1 - np.square(u / 30) - np.square(v / 15)), 0, 1)
        q = math.radians(28); u = math.cos(q) * (x - DX - 2) + math.sin(q) * (y - DY + 2); v = -math.sin(q) * (x - DX - 2) + math.cos(q) * (y - DY + 2); return z - 2.2 * np.clip(1.4 * (1 - np.square(u / 21) - np.square(v / 19)), 0, 1)
    def lump(d, t, r): a = d + r; b = t + r; return length(np.maximum(a, 0), np.maximum(b, 0)) + np.minimum(np.maximum(a, b), 0) - r
    def front(x, y, z):
        d = o(x, y); a = np.maximum(lump(d, z - skin(x, y), 7.5), -15.0 - z); a = cut(a, np.maximum(band(x, y) - 0.25, -2.6 - z), 0.3)
        a = cut(a, np.maximum(length(x - DX, y - DY) - 12.6, -7 - z), 0.5)
        for cx, cy in (B1, B2): a = cut(a, np.maximum(length(x - cx, y - cy) - 6.6, -7 - z), 0.4)
        a = cut(a, np.maximum(length(x - ST[0], y - ST[1]) - 6.5, -6 - z), 0.3); p, q = at_(-69, -44); X = x - p; Y = y - q
        for i in range(8):
            for j in range(5):
                if i in (0, 7) and j in (0, 4): continue
                a = cut(a, np.maximum(length(X - (i - 3.5) * 3.42, Y - (j - 2) * 3.55) - (1.15 if 0 < i < 7 else 0.8), (-5.5 if 0 < i < 7 else -1.2) - z + skin(x, y)), 0.15)
        return a
    Part('front', front, (-107, -59, -16), (107, 59, 1), 'gg_case', 0.5, 4600, at)
    def rear(x, y, z):
        d = o(x, y); a = np.abs(x); hump = np.clip((a - 47) / 10, 0, 1); hump = hump * hump * (3 - 2 * hump); t = -z - 27.5 - 10.5 * hump; b = both(np.maximum(lump(d + 0.3, t, 8.5), z + 15.4), -99 * np.ones_like(z), 0)
        b = cut(b, np.maximum(np.maximum(np.abs(x) - 35, 50.5 - y), np.abs(z + 20) - 5.6), 0.4)                                          # the cartridge slot
        b = cut(b, fine(np.maximum(np.abs(np.maximum(np.abs(a - 78) - 19, np.abs(y + 5) - 33)) - 0.35, z + 33)), 0.12)                 # battery covers
        b = cut(b, fine(np.maximum(np.maximum(np.abs(y - 29) - 0.0 - 2.5, np.abs(vents(x, y, z, 78 if True else 0, 2.2, 1.0, 0)) * 0 + np.maximum(np.abs(a - 78) - 6, vents(x, y, z, 0, 2.2, 1.0, 0))), z + 36.5)), 0.15)
        b = cut(b, np.maximum(rounded2(x, y - 6, 74, 48, 1.5), z + 27.0), 0.15)
        for s in (-1, 1):
            for yy in (-42, 42): b = cut(b, np.maximum(length(x - s * 40, y - yy) - 2.8, z + 21), 0.3)
        return b
    Part('rear', rear, (-107, -59, -39), (107, 59, -15), 'gg_low', 0.6, 3200, at)
    def strip(x, y, z): a = np.maximum(np.maximum(band(x, y), o(x, y) + 0.3), np.maximum(lump(o(x, y), z + 0.2 + 0.0, 7.0), -9 - z)); return cut(a, np.maximum(sh(x, y) - 0.3, -1.6 - z), 0.35)
    Part('band', strip, (-74, -30, -10), (74, 59, 1), 'gg_band', 0.4, 1500, at)
    def shield(x, y, z): a = rim(sh(x, y), np.abs(z + 1.2) - 1.1, 0.35); return cut(a, np.maximum(rounded2(x, y - 15.6, 79.6, 60.9, 2.0), -99), 0.15)
    Part('shield', shield, (-64, -25, -3), (64, 53, 0.5), 'gg_shield', 0.38, 620, at)
    def bezel(x, y, z): w = rounded2(x, y - 15.6, 79, 60.3, 2.2); i = rounded2(x, y - 15.9, 66.8, 50.6, 0.8); a = both(w, z - 0.35 + 0.0 * w, 0.5); k2 = np.clip(-w / 5.2, 0, 1); a = np.maximum(a, z - 0.35 + 2.0 * k2); return np.maximum(np.maximum(a, -3.2 - z), -i)
    Part('bezel', bezel, (-41, -16, -4), (41, 48, 1), 'gg_bezel', 0.36, 520, at); block('lcd', (0, 15.9, -2.3), (67.4, 51.2, 0.5), 'gg_lcd', 0.05, light=12, at=at)
    def dpad(x, y, z):
        X = x - DX; Y = y - DY; r = length(X, Y); top = -0.1 - 0.006 * r * r + 1.2; a = both(r - 12.0, np.maximum(z - top, -6.5 - z), 1.0); g = np.minimum(np.abs(X - Y), np.abs(X + Y)) * 0.7071; arm = np.minimum(np.abs(np.abs(X) - 4.6), np.abs(np.abs(Y) - 4.6)); inner = np.maximum(g - 0.3, r - 6.4); outer = np.maximum(np.minimum(np.where(np.abs(Y) > 4.6, np.abs(np.abs(X) - 4.6), 99), np.where(np.abs(X) > 4.6, np.abs(np.abs(Y) - 4.6), 99)) - 0.3, 6.4 - r)
        a = cut(a, np.maximum(np.minimum(inner, outer), top - 1.0 - z), 0.3); return cut(a, np.maximum(np.minimum(np.abs(X), np.abs(Y)) * 0 + 1 * (4.6 - np.minimum(np.abs(X), np.abs(Y))), np.maximum(r - 20, top - 0.9 - z)), 0.4)
    Part('dpad', dpad, (DX - 13, DY - 13, -7), (DX + 13, DY + 13, 2.5), 'gg_key', 0.26, 620, at)
    for cx, cy in (B1, B2): knob('button', (cx, cy, -2.0), 6.0, 8.0, 'gg_key', e=1.0, light=260, at=at, dish=-0.9)
    knob('start', (ST[0], ST[1], -2.2), 6.0, 6.6, 'gg_start', e=0.9, light=240, at=at, dish=-0.6)
    LX, LY = at_(-46.7, 7.7); knob('led', (LX, LY, -0.2), 1.5, 1.4, 'gg_led', e=0.4, light=60, at=at, dish=-0.3)
    block('speaker', (*at_(-69, -44), -7.5), (28, 20, 1), 'gg_deep', 0.2, light=12, at=at)
    z = 30; W = '#e6e6e6'; G = '#159a74'
    dark = lambda r, g, b: np.clip((0.35 - np.maximum(np.maximum(r, g), b)) * 6, 0, 1)
    def letters(c): return art('p_GameGear', crop=(0.53, 0, 1, 1), colour=c)
    x0, y0 = at_(-47.7, 22.8); put(art('p_GameGear', crop=(0, 0, 0.53, 1)), (x0, y0, z), 13.8, gloss=0.9, name='ovals', frame=at); x0, y0 = at_(-48.4, 15); put(letters(W), (x0, y0, z), 15.2, gloss=0.9, name='name', frame=at)
    x0, y0 = at_(-46.9, 3.1); put(words('POWER', 'helvb', W), (x0, y0, z), 6.0, gloss=0.9, name='word', frame=at)
    x0, y0 = at_(49.4, 18.8); put(sg.sega(W), (x0, y0, z), 15.0, gloss=0.9, name='maker', frame=at)
    for t, u, v, w in (('PORTABLE', 48, 14.8, 12.4), ('VIDEO GAME', 49.3, 12.2, 15.2), ('SYSTEM', 46.9, 9.6, 9.8)): p, q = at_(u, v); put(words(t, 'helv', G, 1.12), (p, q, z), w, gloss=0.9, name='word', frame=at)
    p, q = at_(80.6, 17.4); put(words('START', 'helvb', W), (p, q, z), 9.6, gloss=0.5, name='word', frame=at); p, q = at_(67.5, -2.2); put(words('1', 'inter', W), (p, q, z), 1.9, gloss=0.5, name='word', frame=at, turn=38); p, q = at_(84, 10.0); put(words('2', 'inter', W), (p, q, z), 3.0, gloss=0.5, name='word', frame=at, turn=38)
    def line(X, Y): return np.minimum(np.maximum(np.abs(Y - 1.2) - 0.22, np.abs(X) - 9.0), np.minimum(np.maximum(np.abs(X + 8.9 - (1.2 - Y) * 0.0) - 0.22, np.abs(Y) - 1.3), np.maximum(np.abs(X - 8.9) - 0.22, np.abs(Y) - 1.3)))
    p, q = at_(74.6, 6.2); put(drawn(line, 18.8, 3.2, W), (p, q, z), 18.8, gloss=0.5, name='line', frame=at, turn=39)
    put(sg.sega('#4a4b50'), (0, 20, -60), 30, 'down', gloss=0.45, name='maker', frame=at); put(art('b_GameGear', colour='#4a4b50'), (0, 6, -60), 42, 'down', gloss=0.45, name='name', frame=at)
    # Top edge: EXT., DC; bottom: volume, brightness, phones (a wheel and a power switch).
    Part('wheel', lambda x, y, z: both(length(x + 52, y + 50.3) - 7.4 - 0.16 * np.cos(np.arctan2(y + 50.3, x + 52) * 40), np.abs(z + 17.5) - 1.5, 0.3), (-61, -60, -20), (-43, -42, -15), 'gg_key', 0.28, 200, at); block('power', (-54, 53.0, -17), (10, 3.4, 3.6), 'gg_key', 0.6, at=at); block('ext', (55, 52.4, -18), (16, 3.0, 6), 'gg_deep', 0.5, at=at); knob('dc', (82, 51.4, -18), 3.0, 2.6, 'gg_deep', 1, 0.3, light=50, at=at)


def stand(): cradle(210, 113, 38)
