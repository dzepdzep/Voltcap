"""
Nintendo Game Boy DMG-01 (1989). 90 x 148 x 32 mm (maker). Face straightened from Game-Boy-FL (Evan-Amos, public domain), back from Game-Boy-BL / BR.
Lies like a handheld: x right, y up its face, z out of its screen. The serial sticker and the small print on the back are left out.
"""
from kit import *
import nin

SETS = {'gameboy': dict(console=('gameboy_hand', 0, 0, 0), hand=(148, 32), stand='gameboy_stand', pad=None, cam=(-20, 16, 1.0))}
mat('gb_case', '#bdb8b2', 0.5, 0.05); mat('gb_frame', '#77757f', 0.1, 0, 0.8); mat('gb_lcd', '#727f2c', 0.16, 0, 0.8); mat('gb_black', '#17171a', 0.3, 0.01, 0.3); mat('gb_red', '#9c1c58', 0.28, 0, 0.5); mat('gb_rub', '#87858b', 0.55); mat('gb_deep', '#101012', 0.8); mat('gb_led', '#5a1414', 0.2, 0, 0.6); mat('gb_metal', '#9fa0a2', 0.35, 0, 0, 0.8)
BLUE = '#2f3186'


def outline(x, y, w, h, r, big):
    """A rectangle with one big round corner at the bottom right."""
    R_ = np.where((x > 0) & (y < 0), big, r); qx = np.abs(x) - w / 2 + R_; qy = np.abs(y) - h / 2 + R_; return length(np.maximum(qx, 0), np.maximum(qy, 0)) + np.minimum(np.maximum(qx, qy), 0) - R_


def turned(x, y, cx, cy, deg): c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg)); X = x - cx; Y = y - cy; return X * c + Y * s, -X * s + Y * c


SLITS = [(13.2 + 4.25 * i, -66.0 + 2.05 * i) for i in range(6)]


def hand(at=None):
    def body(x, y, z):
        d = outline(x, y, 90, 148, 2.6, 21); a = rim(d, np.abs(z + 16) - 16, 1.9)
        # Head strip with its two notches, the line round the middle, and the grip ribs on the sides.
        a = cut(a, fine(np.maximum(np.abs(y - 66.6) - 0.28, -0.55 - z)), 0.15)
        for cx in (-39.2, 36.3): a = cut(a, fine(np.maximum(np.maximum(np.abs(x - cx) - 0.55, 66.6 - y), -0.9 - z)), 0.2)
        a = cut(a, fine(np.maximum(np.abs(z + 14.0) - 0.22, -(d + 0.55))), 0.1)
        rib = np.abs(((y + 10) % 3.3) - 1.65) - 0.55; a = cut(a, np.maximum(np.maximum(rib, np.maximum(y + 8, -48 - y)), np.maximum(z + 15.5, -(d + 0.8))), 0.4)
        # The screen's bed, hollows round the keys, slots and speaker.
        a = cut(a, np.maximum(outline(x, y - 31.8, 77.4, 60.4, 2.6, 16), -1.7 - z), 0.15)
        cr = np.minimum(rounded2(x + 27.2, y + 28.6, 23.2, 9.0, 1.0), rounded2(x + 27.2, y + 28.6, 9.0, 23.2, 1.0)); a = cut(a, np.maximum(cr, -4 - z), 0.3)
        for s, cx, cy in ((1, 16.0, -33.0), (1, 31.0, -26.2)): a = cut(a, np.maximum(length(x - cx, y - cy) - 6.15, -4 - z), 0.35)
        u, v = turned(x, y, 23.5, -29.6, 24.4); a = cut(a, np.maximum(rounded2(u, v, 32, 16.2, 8.0), -0.8 - z), 1.2)
        for cx, cy in ((-13.6, -51.2), (1.6, -51.2)): u, v = turned(x, y, cx, cy, 23); a = cut(a, np.maximum(rounded2(u, v, 12.4, 5.5, 2.7), -0.8 - z), 0.7); a = cut(a, np.maximum(rounded2(u, v, 10.9, 4.0, 1.95), -3 - z), 0.1)
        for cx, cy in SLITS: u, v = turned(x, y, cx, cy, 26); a = cut(a, np.maximum(rounded2(u, v, 1.75, 13.4, 0.87), -3.2 - z), 0.15)
        # OFF ON and PHONES marks: shallow pills.
        for cx, cy, w in ((-29.2, 70.1, 15), (-7.6, -69.4, 13.5)): a = cut(a, fine(np.maximum(np.abs(rounded2(x - cx, y - cy, w, 3.1, 1.5)) - 0.13, -0.22 - z)), 0.08)
        a = cut(a, np.maximum(np.maximum(np.abs(x + 29) - 7.5, 72.2 - y), np.abs(z + 5.0) - 1.9), 0.3); a = cut(a, np.maximum(length(x + 7.6, z + 16) - 3.2, y + 66), 0.2)
        # Sides: the contrast wheel left, volume wheel right, power socket and link port.
        for s, cy, zz in ((-1, 31, -7), (1, 18, -7)): a = cut(a, np.maximum(rounded2(y - cy, z - zz, 17, 4.6, 1.2), 42.6 - s * x), 0.4)
        a = cut(a, np.maximum(rounded2(y - 38, z + 8, 17, 7.6, 1.2), 43.8 - x), 0.3); a = cut(a, np.maximum(length(y - 9, z + 22) - 3.1, x + 42), 0.3)
        # The back: cartridge bay, label field, battery door and its ribs, screws.
        a = cut(a, np.maximum(np.maximum(np.abs(x) - 29.0, 41 - y), z + 22.5), 0.8); a = cut(a, np.maximum(np.maximum(np.abs(x) - 29.0, 10 - y), np.abs(z + 24) - 3.6), 0.3)
        a = cut(a, fine(np.maximum(np.abs(rounded2(x, y + 30.5, 57, 73, 1.5)) - 0.3, z + 31.2)), 0.1); a = cut(a, np.maximum(rounded2(x, y - 8.5, 13.5, 11, 1.6), z + 30.0), 0.4)
        ry = np.abs(((y + 2) % 3.4) - 1.7) - 0.45; a = cut(a, np.maximum(np.maximum(ry, np.maximum(y - 2, -48 - y)), np.maximum(z + 31.45, np.minimum(np.abs(x) - 25.5, 31.5 - np.abs(x)))), 0.3)
        a = cut(a, fine(np.maximum(np.maximum(np.abs(rounded2(x, y - 26, 48, 21, 0.8)) - 0.16, -99), z + 31.75)), 0.08)
        for cx, cy in ((-37, 60), (37, 60), (-37, 16), (37, 16)): a = cut(a, np.maximum(length(x - cx, y - cy) - 2.6, z + 27), 0.3)
        return a
    Part('body', body, (-46, -75, -33), (46, 75, 1), 'gb_case', 0.48, 6400, at)
    def frame(x, y, z):
        a = rim(outline(x, y - 31.8, 76.6, 59.6, 2.3, 15.6), np.abs(z + 1.0) - 1.15, 0.35); a = cut(a, np.maximum(rounded2(x, y - 30.9, 48.6, 45.4, 0.5), -1.0 - z), 0.12); return cut(a, np.maximum(length(x + 33.6, y - 37.4) - 1.1, -0.9 - z), 0.1)
    Part('frame', frame, (-40, -1, -2.5), (40, 63, 1), 'gb_frame', 0.35, 420, at)
    block('lcd', (0, 30.9, -0.95), (48.4, 45.2, 0.25), 'gb_lcd', 0.05, light=12, at=at); knob('led', (-33.6, 37.4, -0.35), 0.95, 0.7, 'gb_led', e=0.25, light=40, at=at, dish=-0.2)
    nin.cross(-27.2, -28.6, 11.0, 8.0, 2.0, -3.4, at, 'gb_black')
    for cx, cy in ((16.0, -33.0), (31.0, -26.2)): knob('key', (cx, cy, 0), 5.75, 6.4, 'gb_red', e=0.9, light=240, at=at, dish=0.45)
    for cx, cy in ((-13.6, -51.2), (1.6, -51.2)):
        def pill_(x, y, z, cx=cx, cy=cy): u, v = turned(x, y, cx, cy, 23); return both(rounded2(u, v, 10.3, 3.5, 1.7), np.abs(z + 1.4) - 2.0, 0.6)
        Part('small', pill_, (cx - 7, cy - 5, -4), (cx + 7, cy + 5, 1.5), 'gb_rub', 0.28, 160, at)
    block('dark', (21.5, -58.8, -3.5), (30, 21, 0.8), 'gb_deep', 0.2, light=12, at=at); block('bay', (0, 50, -21.5), (57, 44, 0.8), 'gb_case', 0.2, light=12, at=at); block('pins', (0, 12.5, -24), (50, 4, 5), 'gb_deep', 0.3, light=24, at=at)
    Part('latch', lambda x, y, z: both(rounded2(x, y - 7.4, 11, 7.5, 1.0), np.abs(z + 30.1) - 1.0, 0.4), (-7, 2, -32), (7, 13, -28), 'gb_case', 0.35, 90, at)
    for s, cy in ((-1, 31), (1, 18)):
        def wheel(x, y, z, s=s, cy=cy): X = x - s * 36.2; Y = y - cy; r = length(X, Y); return both(r - 8.6 - 0.22 * np.cos(np.arctan2(Y, X) * 44), np.abs(z + 7) - 1.6, 0.3)
        Part('wheel', wheel, (s * 36.2 - 10, cy - 10, -9), (s * 36.2 + 10, cy + 10, -5), 'gb_black', 0.28, 300, at)
    Part('switch', lambda x, y, z: both(np.maximum(np.abs(x + 32) - 3.6, np.abs(y - 73.0) - 1.8), np.abs(z + 5.0) - 1.5, 0.4) + 0.25 * (np.sin(x * 4.2) > 0) * (y > 74.2), (-37, 70, -8), (-27, 76, -2), 'gb_case', 0.25, 120, at)
    for cx, cy in ((-37, 60), (37, 60), (-37, 16), (37, 16)): knob('screw', (cx, cy, -28.0), 2.3, 1.2, 'gb_metal', e=0.3, light=50, at=at)
    z = 30
    def line(w, c): return drawn(lambda X, Y: np.maximum(np.abs(X) - w / 2, np.abs(Y) - 0.33), w + 0.4, 1.0, c)
    for cx, w in ((-25.6, 19.6), (30.2, 9.4)): put(line(w, '#8c2f66'), (cx, 58.35, z), w + 0.4, gloss=0.35, name='line', frame=at); put(line(w, '#33357f'), (cx, 57.0, z), w + 0.4, gloss=0.35, name='line', frame=at)
    put(words('DOT MATRIX WITH STEREO SOUND', 'helv', '#d4d2d8', 1.06), (5.0, 57.7, z), 37.5, gloss=0.35, name='word', frame=at); put(words('BATTERY', 'helv', '#d4d2d8', 1.08), (-32.9, 33.6, z), 8.0, gloss=0.35, name='word', frame=at)
    put(nin.nintendo(BLUE), (-28.9, -3.5, z), 19.2, gloss=0.6, name='maker', frame=at); put(art('b_GB', (0, 0, 1, 1), colour=BLUE), (-3.2, -3.6, z), 29.6, gloss=0.6, name='name', frame=at)
    for t, cx, cy, w in (('B', 19.0, -42.3, 2.7), ('A', 34.0, -35.5, 2.7)): put(words(t, 'helvb', BLUE), (cx, cy, z), w, turn=24, gloss=0.6, name='sign', frame=at)
    put(words('SELECT', 'helvb', BLUE, 1.08), (-11.9, -55.6, z), 12.2, turn=23, gloss=0.6, name='sign', frame=at); put(words('START', 'helvb', BLUE, 1.08), (3.3, -55.6, z), 10.8, turn=23, gloss=0.6, name='sign', frame=at)
    put(words('OFF  ON', 'helvb', '#a39e98'), (-29.2, 70.1, z), 9.5, gloss=0.6, name='word', frame=at); put(words('PHONES', 'helvb', '#a39e98', 1.06), (-7.6, -69.4, z), 9.6, gloss=0.6, name='word', frame=at)


def stand(): cradle(90, 148, 32)
