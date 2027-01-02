"""
Xbox Series X (2020). 151 x 151 x 301 mm, a plain dark tower with a hollow, pierced top, green inside. Measured on iFixit 138451: front (next to the Series S), straight back, underside.
"""
from kit import *
import series_s

SETS = {'xboxseries_x': dict(console=('series_x_console', -65, 45, 34), pad=('series_x_pad', 90, -95, -14), cam=(-4, 27, 1.0))}
mat('xx_body', '#232426', 0.48, 0.05); mat('xx_green', '#128a14', 0.5, glow=0.35); mat('xx_deep', '#070808', 0.8); mat('xx_label', '#0e0f10', 0.2, 0, 0.3); mat('xx_sticker', '#8f9193', 0.5)


def console():
    H = 301.0; B = 75.5
    def grid(x, y, p, r, n=None): u = x - np.round(x / p) * p; v = y - np.round(y / p) * p; return length(u, v) - r
    def dish(x, y): return H - 1.2 - 5.5 * np.clip(1 - np.square(length(x, y) / 92), 0, 1)
    def shell(x, y, z):
        a = box(x, y, z, (0, 0, 3.5 + 297.5 / 2), (151, 151, 297.5), 1.0)
        a = cut(a, np.maximum(np.maximum(np.abs(x), np.abs(y)) - 71.5, dish(x, y) - z), 0.4)
        a = cut(a, fine(np.maximum(np.maximum(grid(x + 5.65, y + 5.65, 11.3, 4.85), np.maximum(np.abs(x), np.abs(y)) - 67.8), 285 - z)), 0.35)
        a = cut(a, np.maximum(rounded2(x + 58, z - 75.5, 6.0, 143, 2.9), y + 70.5), 0.3); a = cut(a, np.maximum(length(x + 58.3, z - 158) - 3.5, y + 72), 0.2); a = cut(a, np.maximum(length(x - 61.6, z - 37.9) - 3.9, y + 72), 0.2); a = cut(a, np.maximum(length(x + 58.7, z - 280) - 6.6, y + 74.9), 0.1)
        a = cut(a, box(x, y, z, (61.8, -75.5, 19), (7.4, 8, 15), 0.4), 0.2)
        for cx, n in ((-44.3, 6), (44.6, 6)):                                            # the two pierced fields of the back
            a = cut(a, fine(np.maximum(np.maximum(grid(x - cx + 4.05, z - 61.5, 8.1, 3.75), np.maximum(np.abs(x - cx) - 24, np.abs(z - 61.5) - 44.6)), 72.5 - y)), 0.25)
        for cx, cz, w, h in REAR: a = cut(a, box(x, y, z, (cx, 77, cz), (w, 8, h), 0.8), 0.2)
        a = cut(a, np.maximum(rounded2(x, z - 278, 40, 6.2, 3.0), 73.5 - y), 0.2)
        e = np.maximum(np.maximum(np.abs(x) - 71.5, np.abs(z - 152) - 141.5), 73 - y); return cut(a, fine(np.maximum(np.abs(e) - 0.25, 74.9 - y)), 0.1)
    REAR = [(-7.5, 98.3, 6.4, 14.4), (-7.5, 77, 6.4, 14.4), (-5, 54, 13, 15.6), (-6.5, 26.5, 9.6, 17.6), (8.3, 61.6, 6.2, 31.5), (8, 26, 6.4, 15.6)]
    Part('shell', shell, (-77, -77, 2), (77, 77, 303), 'xx_body', 0.72, 5200)
    block('inside', (0, 0, 144), (148, 145, 280), 'xx_deep', 0.5, step=2.5, light=24)
    Part('green', lambda x, y, z: np.maximum(np.maximum(grid(x + 5.65, y + 5.65, 11.3, 99), np.maximum(np.abs(x), np.abs(y)) - 68), np.abs(z - 286.5) - 1.2), (-70, -70, 284), (70, 70, 289), 'xx_green', 1.5, 24)
    Part('mesh', lambda x, y, z: cut(np.maximum(np.maximum(np.abs(x), np.abs(y)) - 68, np.abs(z - 289) - 1.0), grid(x + 5.65, y + 5.65 - 1.2, 11.3, 4.3), 0.2), (-70, -70, 287), (70, 70, 291), 'xx_deep', 0.6, 60) if not MODE['plain'] else None
    block('slot', (0, 73.6, 278), (42, 1, 8), 'xx_green', 0.1)
    for i in range(4): knob('leaf', (-14 + i * 9.3, 74.3, 278), 3.0, 1.2, 'xx_green', 1, 0.5, light=30)
    block('slotin', (-58, -70.9, 75.5), (5.6, 0.8, 142), 'xx_deep', 0.2); knob('eject', (-58.3, -74.2, 158), 3.2, 3.2, 'xx_body', 1, 0.4); knob('pair', (61.6, -74.0, 37.9), 3.6, 3.4, 'xx_body', 1, 0.4)
    block('usb', (61.8, -72.2, 19), (7.0, 1, 14.6), 'xx_deep', 0.1); Part('usbrim', lambda x, y, z: cut(box(x, y, z, (61.8, -74.6, 19), (7.2, 1.6, 14.8), 0.5), box(x, y, z, (61.8, -74.6, 19), (5.6, 4, 13.2), 0.3), 0.1), (57, -76, 11), (67, -73, 27), 'k_steel', 0.25, 60); block('tongue', (60.6, -73.6, 19), (1.6, 2.0, 11), 'k_black', 0.2)
    for cx, cz, w, h in REAR:
        block('socketin', (cx, 73.4, cz), (w - 0.4, 0.8, h - 0.4), 'k_deep', 0.1)
        if h < 20 and w < 7: Part('socketrim', lambda x, y, z, cx=cx, cz=cz, w=w, h=h: cut(box(x, y, z, (cx, 74.8, cz), (w - 0.2, 1.6, h - 0.2), 0.5), box(x, y, z, (cx, 75, cz), (w - 1.6, 4, h - 1.6), 0.3), 0.1), (cx - 5, 73, cz - 9), (cx + 5, 76, cz + 9), 'k_steel', 0.25, 60); block('tongue', (cx + 0.6, 74.3, cz), (1.5, 1.4, h - 4), 'k_black', 0.2)
    for s in (-1, 1): knob('pins', (-6.5, 74.4, 26.5 + s * 4.2), 1.2, 2, 'k_steel', 1, 0.3, 0.25, 30)
    block('label', (0, 75.5, 127), (136, 0.5, 24), 'xx_label', 0.2, step=0.3); block('sticker', (-52, 75.7, 127), (31, 0.5, 23.6), 'xx_sticker', 0.2, step=0.3)
    knob('foot', (0, 0, 1.9), 66, 3.8, 'xx_deep', e=0.6, step=0.6, light=160); knob('standring', (0, 0, 2.6), 60, 3.2, 'xx_body', e=0.5, step=0.6, light=120)
    for z in (30, 262):
        for y in (-55, 55): knob('dot', (75.7, y, z), 4.2, 1.2, 'xx_deep', 0, 0.3, light=40)
    W = '#f1f3f4'
    put(art('p_XboxSeries', colour=W), (-58.7, -80, 280), 12.0, 'front', gloss=0.6, glow=0.8, name='emblem')
    Badge(beside(art('p_XboxSeries', colour='#0b0c0d'), art('p_Xbox', (0.36, 0, 1, 1), '#0b0c0d'), gap=0.25, heights=(1, 0.66)), (-80, 61, 30), (0, 0, 1), (0, 1, 0), 31, 'print', gloss=0.85, name='mark')
    t = (0, 0, 1); u = (1, 0, 0)
    def turned_(a, x, z, w): Badge(a, (x, 82, z), (0, 0, -1), (-1, 0, 0), w, 'print', gloss=0.5, name='print')
    def along(a, x, z, w): Badge(a, (x, 82, z), (-1, 0, 0), (0, 0, 1), w, 'print', gloss=0.5, name='print')
    along(words('Xbox Series X', 'inter', '#b9bcbf'), (49), 134, 30); along(words('MICROSOFT CORP.   ONE MICROSOFT WAY   REDMOND, WA 98052', 'inter', '#77797c'), (24), 128, 78); along(words('INPUT 100-240 V   4.3-1.6 A   50-60 Hz', 'inter', '#77797c'), (36), 124, 52); along(words('HDMI', 'helvb', '#b9bcbf', 1.15), -27, 134, 15)
    turned_(words('STORAGE EXPANSION', 'inter', '#b9bcbf'), 13.6, 61.6, 20); turned_(words('HDMI OUT', 'inter', '#b9bcbf'), 13.6, 26, 11); turned_(words('SS', 'inter', '#b9bcbf'), -12.5, 98.3, 3); turned_(words('SS', 'inter', '#b9bcbf'), -12.5, 77, 3)


def pad(at=None): series_s.pad(at, 'x')
