"""
PlayStation (SCPH-1001, 1995) with its first pad, the one without sticks (SCPH-1080). 275 x 190 mm. Measured on iFixit 128089 (front, top, back) and checked on
PSX-Console-wController and PSX-Original-Controller (Evan-Amos, public domain). Height: 57 mm to the lid (two camera fits; the often printed 63.5 mm did not fit).
"""
from dualsense import rounded_poly, pill
from kit import *

mat('p1_body', '#9d9a9c', 0.50, 0.05); mat('p1_side', '#8b888a', 0.55, 0.05); mat('p1_key', '#98969b', 0.45, 0.03); mat('p1_line', '#3a393a', 0.8); mat('p1_slot', '#5d5b5d', 0.6, 0.03)
mat('p1_port', '#2c2b2d', 0.5); mat('p1_dark', '#434245', 0.42, 0.03); mat('p1_gloss', '#39383b', 0.25, 0, 0.3); mat('p1_wire', '#35343a', 0.55); mat('p1_lamp', '#35c46a', 0.3, 0, 0, 0, 1.2)

SETS = {'psx': dict(console=('psx_console', -45, 60, 14), pad=('psx_pad', 75, -125, -16), cam=(-6, 30, 1.0), plug='psx_plug', port=(-33.5, -90.5, 12.6), out=((0, 27, -12.5), (0, 1, 0)), r=2.0, mt='p1_wire', via=[(-95, -75), (-60, -140), (20, -75)])}

LID = (0.0, -2.5); R = 82.5


def console():
    def wings(x, y, z):
        X = np.abs(x); side = X - 133 - 0.018 * (30 - z); front = np.abs(y) - 94.5 - 0.022 * (26 - z)
        a = rim(both(np.maximum(68.4 - X, side), front, 3.5), np.abs(z - 28.5) - 21.5, 1.8)
        foot = both(rim(np.maximum(X - 131.5 + 0.55 * np.maximum(8 - z, 0), np.abs(y) - 93.0 + 0.55 * np.maximum(8 - z, 0)), np.abs(z - 9) - 7, 0.8), 2 - z, 0.5)
        mid = rim(np.maximum(X - 67.9, np.abs(y + 0) - 93.2), np.abs(z - 27.5) - 20.5, 1.2)
        # The back of the middle drops down to the sockets.
        mid = cut(mid, box(x, y, z, (0, 96, 30), (126, 11, 46), 0.8), 0.5)
        return np.minimum(np.minimum(a, mid), foot)
    def body(x, y, z):
        a = wings(x, y, z); d = length(x - LID[0], y - LID[1]) - R
        a = cut(a, np.maximum(d - 0.9, 44.0 - z), 0.7)                                                  # the round opening under the lid
        a = cut(a, np.maximum(np.abs(z - 9.6) - 0.35, -(np.maximum(np.abs(x) - 133, np.abs(y) - 94.4) + 1.2)), 0.2)   # where the halves meet
        for bx, by, r in ((-99, -65, 19.2), (-108, -27, 9.3), (98, -64, 18.3)): a = cut(a, np.maximum(length(x - bx, y - by) - r, 46.5 - z), 0.5)
        for s in (-1, 1): a = cut(a, box(x, y, z, (s * 33.5, -94, 18.6), (47.5, 7.6, 25.4), 2.2), 0.8)
        a = cut(a, box(x, y, z, (98.0, 95.5, 22), (62, 5, 23), 0.6), 0.3); a = cut(a, box(x, y, z, (-100, 96, 25), (24, 9, 20), 0.8), 0.5)
        a = cut(a, box(x, y, z, (-99, -93, 46.6), (2.6, 6, 5.5), 0.4), 0.2)
        return a
    Part('body', body, (-138, -98, 1), (138, 98, 52), 'p1_body', 0.62, 9500)
    # The ribs on both ends: a comb of upright teeth on a plate.
    for s in (-1, 1):
        def ribs(x, y, z, s=s):
            X = s * x; t = np.clip(vents(x, y, z, 0, 6.75, 2.3, 1), -1, None); plate = X - 134.6 + 1.2 * 0; out = X - 137.5 + 0.02 * (26 - z)
            a = np.maximum(out, -t * 0.9); a = np.minimum(a, plate); return both(both(a, np.maximum(np.abs(y) - 87.5, 131 - X), 0.6), np.abs(z - 27) - 16.5, 0.9)
        Part('ribs', ribs, (s * 134 - 5, -90, 8), (s * 134 + 5, 90, 46), 'p1_side', 0.42, 1500)
    # The lid: a shallow dish with a rounded shoulder, hinged at the back.
    def lid(x, y, z):
        q = length(x - LID[0], y - LID[1]); top = 57.0 - 1.1 * np.square(q / R); d = q - R + 0.16 * np.maximum(50.5 - z, 0)
        return both(rim(d, np.maximum(z - top, 45.5 - z), 2.6), q - R, 0.4)
    Part('lid', lid, (-84, -87, 43), (84, 82, 59), 'p1_body', 0.55, 2600)
    block('hinge', (0, 82, 47.3), (110, 20, 5.0), 'p1_body', 1.6)
    knob('power', (-99, -65, 48.6), 18.5, 4.0, 'p1_key', e=0.9, dish=0.8); knob('reset', (-108, -27, 48.6), 8.7, 4.0, 'p1_key', e=0.8, dish=0.4); knob('open', (98, -64, 48.6), 17.6, 4.0, 'p1_key', e=0.9, dish=0.8)
    block('led', (-99, -92.6, 46.0), (2.0, 3.0, 4.6), 'p1_lamp', 0.3)
    # The two stations in front: a memory card's flap over a controller's socket.
    for s in (-1, 1):
        c = s * 33.5
        Part('station', lambda x, y, z, c=c: cut(cut(box(x, y, z, (c, -89.0, 18.6), (47, 4, 25), 1.6), box(x, y, z, (c, -91.5, 25.2), (43.4, 4.4, 8.2), 0.4), 0.25), box(x, y, z, (c, -91.6, 12.6), (42.4, 4.6, 9.2), 2.4), 0.3), (c - 25, -92.5, 4), (c + 25, -86, 33), 'p1_slot', 0.35, 300)
        block('flap', (c, -88.4, 25.2), (42.6, 2.2, 7.2), 'p1_side', 0.5)
        def port(x, y, z, c=c):
            a = box(x, y, z, (c, -89.6, 12.6), (39.6, 3.6, 7.6), 2.2)
            for i in range(9): a = cut(a, np.maximum(length(x - c - (i - 4) * 4.0 - (i // 3 - 1) * 1.0, z - 12.6) - 1.05, -89.0 - y if False else y + 89.6), 0.12)
            for g in (-1, 1): a = cut(a, np.maximum(np.abs(x - c - g * 6.6) - 0.35, np.abs(y + 91.4) - 0.7), 0.1)
            return a
        Part('port', port, (c - 21, -92.5, 8), (c + 21, -86, 17), 'p1_port', 0.24, 420)
        for i in range(9): knob('pins', (c + (i - 4) * 4.0 + (i // 3 - 1) * 1.0, -90.4, 12.6), 0.55, 1.4, 'k_steel', 1, 0.2, 0.2, 12)
    # Behind: the big lid of the expansion slot, the row of sockets in their own plate, the mains.
    Part('cover', lambda x, y, z: cut(box(x, y, z, (98.4, 93.0, 22), (61.2, 3.2, 22.2), 0.8), box(x, y, z, (71.5, 95.2, 17), (4, 3, 7), 0.5), 0.3), (66, 90, 9), (130, 96, 35), 'p1_body', 0.4, 90)
    block('plate', (0, 91.2, 21), (124, 2.0, 25), 'p1_side', 0.5)
    y = 92.2
    socket('slot', 48, 20, y, wide=17, tall=7.5); socket('rca:red', 30, 20, y); socket('rca:white', 15.5, 20, y); socket('jack', 3, 20, y); socket('rca:yellow', -9, 20, y); socket('slot', -42, 20, y, wide=27, tall=8.5)
    socket('mains', -100, 25, 92.4)
    for s in (-1, 1):
        for q in (-1, 1): knob('foot', (s * 112, q * 74, 1.2), 7, 2.4, 'k_rubber', e=0.4, light=60)
    # Its signs.
    I = '#4b4a4c'; top = 62
    put(art('i_sony', colour='#3f3e41'), (0, 43, top), 37, gloss=0.6, name='maker'); put(art('p_PS1'), (0, -40.5, top), 21, gloss=0.5, name='emblem'); put(art('s_psx', (0.27, 0, 1, 1), I), (0, -55.5, top), 31, gloss=0.5, name='name')
    put(words('POWER', 'helv', '#3fa98f', 1.1), (-99, -65, 55), 16, gloss=0.5); put(words('RESET', 'helv', I, 1.1), (-108, -27, 55), 9.5, gloss=0.5); put(words('OPEN', 'helv', '#5d86c0', 1.1), (98, -64, 55), 13.5, gloss=0.5)
    for s, n in ((-1, '1'), (1, '2')): put(words(n, 'helv', I), (s * 33.5, -99, 37.2), 1.9 if s < 0 else 3.1, 'front', gloss=0.5); put(words('MEMORY CARD', 'helv', I, 1.15), (s * 33.5, -97, 25.4), 28, 'front', gloss=0.5)
    for x, t, w in ((48, 'SERIAL I/O', 13), (30, 'R', 1.8), (15.5, 'L (MONO)', 10), (3, 'DC OUT', 7.5), (-9, 'VIDEO', 7), (-42, 'AV MULTI OUT', 19)): put(words(t, 'helv', I), (x, 99, 29.6), w, 'back', gloss=0.5)
    put(words('PARALLEL I/O', 'helv', I), (98, 99, 37.5), 18, 'back', gloss=0.5); put(words('AC IN', 'helv', I), (-100, 101, 38), 8, 'back', gloss=0.5)


POD = 45.0


def taper(x, y, z, a, b, ra, rb, squash=0.9):
    a = np.array(a, float); b = np.array(b, float); d = b - a; n = d @ d
    t = np.clip(((x - a[0]) * d[0] + (y - a[1]) * d[1] + (z - a[2]) * d[2]) / n, 0, 1); r = ra + (rb - ra) * t * t * (3 - 2 * t)
    return (length(x - a[0] - d[0] * t, y - a[1] - d[1] * t, (z - a[2] - d[2] * t) / squash) - r) * 0.93


def pad(at=None):
    """Two round faces on a thin bridge, two full, blunt grips that hang down; no sticks."""
    arm = Flat([tuple(p) for p in rounded_poly([(4.7, 5.2), (4.7, -1.2), (0, -5.4), (-4.7, -1.2), (-4.7, 5.2)], 1.0)], 0.1, 5, 0.1)
    def body(x, y, z):
        X = np.abs(x); pod = rod(X, y, z, (POD, 0, -12), 24.6, 24.0, 2, 2.0); bridge = box(X, y, z, (0, -1.5, -12.6), (70, 36, 21.6), 3.0)
        grip = taper(X, y, z, (49.5, -7, -15.5), (58.2, -43.0, -26.0), 20.6, 16.2); neck = box(X, y, z, (44.0, 19.5, -12.5), (23.5, 25, 20), 4.0)
        a = union(pod, grip, 2.6); a = union(a, bridge, 2.0); a = union(a, neck, 2.4)
        s = -14.5 + 0.20 * np.minimum(y + 14, 0); a = cut(a, np.maximum(np.abs(z - s) - 0.28, -(a + 0.7)), 0.25)
        cross = np.minimum(np.maximum(np.abs(X - POD) - 17.4, np.abs(y) - 7.0), np.maximum(np.abs(X - POD) - 7.0, np.abs(y) - 17.4)); a = cut(a, np.maximum(cross, -0.4 - z), 0.3)
        a = cut(a, box(x, y, z, (-11.5, -7.6, 0), (7.6, 5.4, 4), 0.6), 0.25); a = cut(a, box(x, y, z, (11.8, -7.6, 0), (8.4, 7.2, 4), 0.6), 0.25)
        return cut(a, box(X, y, z, (44.0, 31.5, -12.2), (21.0, 7, 15.5), 1.6), 0.5)
    Part('body', body, (-78, -62, -45), (78, 36, 3), 'p1_body', 0.52, 5600, at)
    for s in (-1, 1):
        cx = s * 44.0
        for z0, h, n in ((-8.4, 5.6, 'one'), (-16.0, 6.6, 'two')):
            Part(n, lambda x, y, z, cx=cx, z0=z0, h=h: rim(np.maximum(np.abs(x - cx) - 9.8, np.abs(z - z0) - h / 2), np.abs(y - 29.0) - 4.6 + 0.012 * np.square(x - cx), 1.2), (cx - 12, 22, z0 - 5), (cx + 12, 36, z0 + 5), 'p1_dark', 0.4, 220, at)
    Part('small', lambda x, y, z: rim(np.maximum(np.abs(x + 11.5) - 3.3, np.abs(y + 7.6) - 2.2), np.abs(z + 0.6) - 2.4, 0.5), (-17, -12, -4), (-6, -3, 3), 'p1_dark', 0.28, 100, at)
    Part('small', lambda x, y, z: rim(np.maximum(8.2 - x, (np.abs(y + 7.6) + (x - 8.2) * 0.46 - 3.2) * 0.9), np.abs(z + 0.6) - 2.4, 0.5), (6, -13, -4), (18, -2, 3), 'p1_dark', 0.28, 100, at)
    for dx, dy in ((0, 1), (0, -1), (1, 0), (-1, 0)):
        cx = -POD + dx * 8.2; cy = dy * 8.2
        def key(x, y, z, dx=dx, dy=dy, cx=cx, cy=cy):
            a = arm(x - cx, (y - cy) * dy) if dy else arm(y - cy, (x - cx) * dx); up = (x - cx) * dx + (y - cy) * dy; return rim(a, np.maximum(z - 2.9 - up * 0.10, -5 - z), 1.0)
        Part('arm', key, (cx - 7, cy - 7, -5), (cx + 7, cy + 7, 5), 'p1_dark', 0.33, 190, at)
        tip = (-POD + dx * 20.4, dy * 20.4); q = (dx, dy)                                             # the four small pointers pressed into the face
        Part('pointer', lambda x, y, z, tip=tip, q=q: np.maximum(np.abs(np.maximum(-( (x - tip[0]) * q[0] + (y - tip[1]) * q[1]) - 0.9, np.abs((x - tip[0]) * q[1] - (y - tip[1]) * q[0]) * 0.75 + ((x - tip[0]) * q[0] + (y - tip[1]) * q[1]) * 0.66 - 0.9)) - 0.16, np.abs(z) - 0.22), (tip[0] - 3, tip[1] - 3, -1), (tip[0] + 3, tip[1] + 3, 1), 'p1_body', 0.14, 30, at) if not MODE['plain'] else None
    for n, dx, dy, c in ((0, 0, 1, '#45c3ae'), (1, 0, -1, '#8fa6ef'), (3, -1, 0, '#dd86cc'), (2, 1, 0, '#e25a56')):
        cx = POD + dx * 12.0; cy = dy * 12.0
        Part('button', lambda x, y, z, cx=cx, cy=cy: both(rod(x, y, z, (cx, cy, 0.4), 5.9, 5.8, 2, 0.8), length(x - cx, y - cy, z + 36.9) - 40, 0.4), (cx - 7, cy - 7, -3), (cx + 7, cy + 7, 4), 'p1_gloss', 0.33, 220, at)
        Badge(ps_sign(n, c), (cx, cy, 6), (1, 0, 0), (0, 1, 0), 7.8, 'print', gloss=0.8, name='sign', frame=at)
    Part('neck', lambda x, y, z: np.maximum(length(x, z + 12.5) - 3.6 + 0.10 * np.maximum(y - 18, 0), np.abs(y - 21) - 6), (-5, 14, -18), (5, 28, -7), 'p1_wire', 0.4, 120, at)
    I = '#434145'; put(art('i_sony', colour=I), (0, 10.6, 4), 23, gloss=0.5, frame=at); put(art('i_ps', colour=I), (0, 2.0, 4), 7.4, gloss=0.5, frame=at); put(art('s_psx', (0.27, 0, 1, 1), I), (0, -3.6, 4), 12.5, gloss=0.5, frame=at)
    put(words('SELECT', 'helv', I, 1.05), (-11.5, -12.8, 4), 10.0, gloss=0.5, frame=at); put(words('START', 'helv', I, 1.05), (11.5, -12.8, 4), 8.4, gloss=0.5, frame=at)
    for s, n in ((-1, 'L'), (1, 'R')):
        put(words(n, 'helvb', '#9d9a9c'), (s * 44, 27.5, 1), 3.0, how='raised', deep=0.25, gloss=0.5, body='same', frame=at)
        for z0, k in ((-8.4, '1'), (-16.0, '2')): put(words(n + k, 'helvb', '#aaa8a8'), (s * 44.0, 38, z0), 4.0, 'back', gloss=0.5, frame=at)


def plug(): sony_plug('p1_body', 'p1_port', 'p1_wire')


def sony_plug(body, nose, wire_):
    """The flat, wide plug of the first two PlayStations. Goes into the port towards +y; origin at the port's mouth."""
    def grip(x, y, z):
        a = both(both(np.abs(x) - 21.0 + 0.10 * np.maximum(-y - 16, 0), np.abs(z) - 5.6, 1.6), np.abs(y + 12) - 12, 1.6); a = cut(a, np.maximum(np.abs(np.abs(x) - 15.5) - 0.3, 5.1 - np.abs(z)), 0.2)
        return cut(a, np.maximum(np.abs(y + 3.2) - 0.35, -(np.maximum(np.abs(x) - 21, np.abs(z) - 5.6) + 0.5)), 0.2)
    Part('grip', grip, (-23, -26, -8), (23, 2, 8), body, 0.42, 420)
    Part('nose', lambda x, y, z: box(x, y, z, (0, 2, 0), (38.5, 6, 7.0), 2.0), (-21, -2, -5), (21, 6, 5), nose, 0.5, 60)
    Part('neck', lambda x, y, z: np.maximum(length(x, z) - 3.4 + 0.09 * np.maximum(-y - 24, 0), np.abs(y + 29) - 7), (-5, -38, -5), (5, -21, 5), wire_, 0.4, 120)
