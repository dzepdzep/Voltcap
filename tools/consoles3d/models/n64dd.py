"""
Nintendo 64DD NUS-010 (1999, Japan) under its Nintendo 64. Camera solved on 64DD-Attached (Evan-Amos, CC BY-SA 3.0) from the measured N64; the unit is 62 mm high at its legs, +-3 mm.
Approximate: its back and underside (no photo found) and the small pictures beside the slot. The console and the controller are the N64's own.
"""
from kit import *
import nin, n64

Z0 = 62.3
SETS = {'n64dd': dict(console=('n64dd_console', -38, 62, 16), pad=('n64dd_pad', 78, -108, -16), cam=(-2, 33, 1.0), plug='n64dd_plug', port=(-65.3, 3.0, 32 + Z0), out=((-3, 73, -14), (0, 1, 0)), r=2.3, mt='nn_wire', via=[(-112, -85), (-95, -165), (20, -45)])}
mat('dd_bay', '#3b3b3f', 0.6, 0.1); mat('dd_eject', '#b4b4b6', 0.4, 0.03)


def drive():
    def plan(x, y):
        m = rounded2(x, y - 98.5, 228, 183, 23); leg = length(np.abs(x) - 102.5, y - 28) - 27.5; k = 20.0; h = np.clip(0.5 + 0.5 * (leg - m) / k, 0, 1) * (y > 28); return np.where(y > 28, leg * (1 - h) + m * h - k * h * (1 - h), np.minimum(m, leg))
    def body(x, y, z):
        d = both(plan(x, y) + 0.5 * np.square(np.clip((z - 54) / 8, 0, 1)), np.abs(z - 34) - 28.2, 2.2)
        d = cut(d, np.maximum(np.maximum(np.abs(x) - 76, z - 9.0), y - 10.4), 0.5)                                       # the tray between the legs stands back a little
        seam = np.where(np.abs(x) < 78.0, np.where(y < 20, 9.0, 0.0), 0.0); d = cut(d, np.maximum(np.abs(z - 31.5) - 0.35 + seam, -(plan(x, y) + 0.7)), 0.15); d = cut(d, np.maximum(np.maximum(np.abs(rounded2(x, z - 32.0, 156, 40.0, 10)) - 0.35, y - 7.8), 0 * x - 99), 0.12)
        d = cut(d, np.maximum(rounded2(x, z - 30.6, 148.0 - 0.10 * (y - 7), 23.2, 5.5), y - 24), 0.9)                     # the hollow, its sill added below
        d = cut(d, np.maximum(length(x / 2.2, z - 56.0) - 2.7, y - 8.0), 0.2)
        v = np.maximum(vents(y, x, z, 137, 5.0, 2.6, 0), np.maximum(np.maximum(np.abs(y - 137) - 39, np.abs(z - 16.0) - 8.0), 109 - np.abs(x))); return cut(d, v, 0.25)
    Part('drive', body, (-131, -1, 4), (131, 191, 64), 'n6_body', 0.68, 4600)
    def bay(x, y, z):
        box_ = np.maximum(rounded2(x, z - 30.6, 147.6, 22.8, 5.3), np.abs(y - 22.5) - 2.0); sill = np.maximum(rounded2(x, z - 30.6, 147.6, 22.8, 5.3), np.maximum(z - 19.2 - (y - 7.4) * 0.60, 7.4 - y) * 0.86); d = np.minimum(box_, np.maximum(sill, y - 23))
        d = cut(d, np.maximum(rounded2(x - 2.7, z - 34.0, 104.5, 12.6, 0.8), 15 - y), 0.3); f = rounded2(x - 2.7, z - 34.0, 104.5, 12.6, 0.8); d = np.minimum(d, np.maximum(np.maximum(-f - 0.0, f - 1.5), np.abs(y - 20.2) - 1.2))
        d = np.minimum(d, both(rounded2(x + 56.5, z - 34.4, 12.6, 12.0, 0.5), np.abs(y - 20.6) - 0.6, 0.2)); return cut(d, np.maximum(length(x - 63.4, z - 32.0) - 9.0, y - 21.6), 0.3)
    Part('bay', bay, (-75, 6, 18), (75, 25, 43), 'dd_bay', 0.45, 900)
    Part('flap', lambda x, y, z: np.maximum(np.maximum(np.abs(x - 2.7) - 51.6, np.abs(z - 34.6) - 5.6), np.abs(y - 25.0 - 0.45 * (34 - z)) - 0.5), (-51, 19, 27), (56, 31, 42), 'n6_key', 0.45, 60); block('dark', (2.7, 31, 34), (108, 1, 16), 'n6_deep', 0.2, light=12)
    for x in (-38, 44): block('rib', (x, 23.4, 34.2), (0.8, 1.0, 9.6), 'n6_key', 0.2, light=12)
    Part('eject', lambda x, y, z: both(length(x - 63.4, z - 32.0) - 8.1 - 0.02 * (y - 6), np.maximum(5.2 + 0.006 * (np.square(x - 63.4) + np.square(z - 32)) - y, y - 23), 0.9), (54, 4, 23), (73, 24, 41), 'dd_eject', 0.4, 260)
    put(words('EJECT', 'helv', '#8d8d90', 0.72), (63.4, -20, 32.0), 11.6, 'front', how='raised', deep=0.25, gloss=0.5, name='word'); put(words('ACCESS', 'helv', '#57575c', 0.8), (-14.6, -20, 56.0), 9.6, 'front', how='raised', deep=0.2, gloss=0.5, name='word')
    put(nin.nintendo_oval('#55555a'), (0, 11.0, 24.6), 25, 'front', how='raised', deep=0.35, lean=50, gloss=0.5, name='maker')
    def way(p):                                              # which way a disk goes in
        p.box(-2.2, 0.6, 4.4, 4.8, None, '#56565b', 0.35, 0.3); p.box(-2.2, 2.0, 2.4, 1.4, None, '#56565b', 0.3); p.oval(-2.2, -0.4, 1.6, 1.6, None, '#56565b', 0.3); p.poly([(1.0, 2.2), (4.6, 2.2), (2.8, 4.0)], '#56565b'); p.box(2.8, 0.4, 1.4, 3.6, '#56565b'); p.line([(-4.4, -3.6), (4.6, -3.6)], '#56565b', 0.35)
    put(canvas(11, 10, way, 26), (-56.5, 10, 34.4), 11, 'front', gloss=0.5, name='word', reach=14)
    Part('led', lambda x, y, z: both(length(x / 2.2, z - 56.0) - 2.5, np.abs(y - 8.0) - 1.3, 0.5), (-7, 5, 52), (7, 10, 60), 'n6_led', 0.35, 90)
    def foot(x, y, z): return rim(length(np.abs(x) - 102.5, y - 28) - 26.4, np.abs(z - 3.0) - 3.0, 0.8)
    for s in (-1, 1): Part('foot', foot, (s * 102.5 - 28, 0, -1), (s * 102.5 + 28, 56, 7), 'n6_foot', 0.6, 120)
    for x in (-88, 88): knob('pad', (x, 172, 3.0), 8, 6.2, 'n6_foot', light=60)
    block('tray', (0, 98, 7.0), (150, 168, 5.0), 'n6_body', 1.0, 1.2, 60)


def console(): drive(); on((0, 0, Z0), n64.console)
def pad(at=None): n64.pad(at)
def plug(): n64.plug()
