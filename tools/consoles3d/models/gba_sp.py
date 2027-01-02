"""
Nintendo Game Boy Advance SP AGS-001 (2003), cobalt blue, open on the table. 82 x 84.6 x 24.3 mm closed. Camera solved on Game-Boy-Advance-SP-Mk1-Blue (Evan-Amos,
CC BY-SA 3.0); front shell, back, ports and lid checked on iFixit's guide photos (CC BY-NC-SA, looked at only). Opened as far as in the photo.
"""
from kit import *
import nin

SETS = {'gba_sp': dict(console=('gba_sp_console', 0, 0, -12), pad=None, cam=(-16, 40, 1.0))}
mat('sp_case', '#2d55a8', 0.3, 0.02, 0.35); mat('sp_lid', '#24519f', 0.28, 0.02, 0.4); mat('sp_lens', '#1b1c1e', 0.1, 0, 0.8); mat('sp_lcd', '#5a5d60', 0.12, 0, 0.8); mat('sp_key', '#5b5c5e', 0.34, 0.01, 0.25); mat('sp_grip', '#4c4d4f', 0.5, 0.03)
mat('sp_deep', '#0b0b0d', 0.8); mat('sp_dot', '#1b4fae', 0.16, 0, 0.5); mat('sp_led', '#7f8389', 0.15, 0, 0.7); mat('sp_label', '#17181a', 0.35, 0.01); mat('sp_screw', '#9b9ea3', 0.3, metal=0.9); mat('sp_gold', '#c9a24a', 0.3, metal=1.0)
H = 14.8; AY, AZ, R = 78.3, 4.8 + H, 4.75                                                     # the top of the lower half, the roll
K = (('A', 26.3, 48.4), ('B', 13.4, 44.6))


COVER = Flat([(-29.5, 77.5), (-29.5, 40.8), (-15.6, 40.8), (-7.0, 35.4), (7.0, 35.4), (15.6, 40.8), (29.5, 40.8), (29.5, 77.5)], 0.2, soft=0.8); PLATE = Flat([(-36.9, 12.7), (36.9, 12.7), (36.9, 38.2), (16.4, 38.2), (7.6, 33.0), (-7.6, 33.0), (-16.4, 38.2), (-36.9, 38.2)], 0.2, soft=0.6)


def lid(): return pose((0, 117.3, 21.4 + H), 0, 22.4)


def console():
    def plan(x, y): return rounded2(x, y - 41.8, 82, 83.4, 6.6)
    def soft(x, y, z):                                                               # the lower half: full corners at the front, round edges above and below
        return both(plan(x, y), np.abs(z - H / 2) - H / 2, 2.6)
    def base(x, y, z):
        a = soft(x, y, z); blocks = both(both(np.abs(y - 78.2) - 4.9, np.abs(np.abs(x) - 37.3) - 3.55, 1.6), np.maximum(z - AZ, H - 4 - z), 0.2); caps = both(length(y - AY, z - AZ) - R - 0.1, np.abs(np.abs(x) - 37.3) - 3.55, 1.5); a = union(a, np.minimum(blocks, caps), 1.4)
        a = cut(a, np.maximum(length(y - AY, z - AZ) - R - 0.45, np.maximum(-34.4 - x, x - 33.6)), 0.3); a = cut(a, np.maximum(np.maximum(-34.4 - x, x - 33.6), np.maximum(73.4 - y, H - 1.0 - z)), 0.4)
        d = plan(x, y); a = cut(a, fine(np.maximum(np.abs(z - H + 4.3) - 0.16, -(d + 0.5))), 0.08)
        # Dishes: cross, A and B, light, SELECT and START.
        def dish(f, deep=0.9): return np.maximum(f + np.maximum(H - z, -0.2) * 0.9, H - deep * 1.25 - z)
        seg = np.hypot(x - np.clip(0.9595 * (0.9595 * (x - 19.85) + 0.2817 * (y - 46.5)), -6.45, 6.45) - 19.85, y - 46.5 - np.clip(0.9595 * (x - 19.85) + 0.2817 * (y - 46.5), -6.72, 6.72) * 0.2817)
        for f, e in ((length(x + 20.15, y - 46.0) - 12.1, 0.9), (seg - 6.9, 0.9), (length(x, y - 64.0) - 3.9, 1.0), (length(x + 6.9, y - 10.5) - 5.5, 1.1), (length(x - 6.9, y - 10.5) - 5.5, 1.1)): a = cut(a, dish(f, e), 0.22)
        cr = np.minimum(rounded2(x + 20.15, y - 46.0, 18.7, 6.6, 0.8), rounded2(x + 20.15, y - 46.0, 6.6, 18.7, 0.8)); a = cut(a, np.maximum(np.maximum(cr, length(x + 20.15, y - 46.0) - 9.4), H - 5 - z), 0.15)
        for _, cx, cy in K: a = cut(a, np.maximum(length(x - cx, y - cy) - 4.35, H - 5 - z), 0.15)
        for cx, cy, r in ((0, 64.0, 2.5), (-6.9, 10.5, 2.75), (6.9, 10.5, 2.75)): a = cut(a, np.maximum(length(x - cx, y - cy) - r, H - 5 - z), 0.12)
        for cx in (-5.94, -1.98, 1.98, 5.94): 
            for cy in (34.4, 30.45, 26.5, 22.5): a = cut(a, np.maximum(length(x - cx, y - cy) - 0.5, H - 2 - z), 0.06)
        for cy in (65.8, 60.4): a = cut(a, np.maximum(np.maximum(np.abs(y - cy) - 1.15, 38.6 - x), H - 2.2 - z), 0.1)                                                                  # lamps on the right edge
        # Right: power slide. Left: volume. Under it: the cartridge mouth between two feet.
        a = cut(a, np.maximum(rounded2(y - 26.4, z - H + 6.6, 20.6, 9.0, 1.2), 40.35 - x), 0.25); a = cut(a, np.maximum(rounded2(y - 26.4, z - H + 4.9, 15.6, 3.4, 0.4), 37.5 - x), 0.15); a = cut(a, np.maximum(rounded2(y - 58.0, z - H + 5.0, 13.6, 3.2, 0.5), 37.5 + x), 0.15)
        a = cut(a, both(np.maximum(np.abs(x) - 31.3, y - 6.6), z - H + 7.9, 0.6), 0.8); a = cut(a, np.maximum(np.maximum(np.abs(x) - 29.0, y - 10.2 + 3.7 * np.square(x / 25.0)), np.maximum(z - 5.9, -2 - z)), 0.4); a = cut(a, np.maximum(np.maximum(np.abs(x) - 29.0, y - 40), np.abs(z - 4.3) - 2.0), 0.15)
        for cx, cy in ((-35, 8.5), (35, 8.5), (-33.7, 69.4), (33.7, 69.4)): a = cut(a, np.maximum(length(x - cx, y - cy) - 2.0, z - 3.4), 0.25)
        a = cut(a, fine(np.maximum(np.abs(COVER(x, y)) - 0.18, z - 0.5)), 0.08); a = cut(a, np.maximum(PLATE(x, y) - 0.25, z - 0.3), 0.1)
        for s in (-1, 1): a = cut(a, np.maximum(rounded2(x - s * 27.0, y - 81.2, 4.4, 2.3, 1.1), z - 1.6), 0.15); a = cut(a, np.maximum(rounded2(x - s * 24.4, z - 5.0, 3.6, 5.2, 0.4), 80.4 - y), 0.2); a = cut(a, np.maximum(np.maximum(s * -x + 32.0, 75.3 - y), z - 9.9), 0.3)
        for cx, w, h in ((-8.7, 6.4, 4.4), (9.7, 8.0, 4.8)): a = cut(a, np.maximum(rounded2(x - cx, z - 5.2, w, h, 0.5), 77.5 - y), 0.15)
        return a
    Part('base', base, (-42, -1, -1), (42, 84.5, AZ + 6), 'sp_case', 0.42, 5200)
    nin.cross(-20.15, 46.0, 9.1, 6.2, H + 2.0, H - 2.5, mt='sp_key', arrows=False, dish=0.5)
    for t, cx, cy in K: knob('key', (cx, cy, H + 0.25), 4.15, 4.4, 'sp_key', e=0.7, light=200, dish=-0.35); put(words(t, 'helv', '#4c4d4f'), (cx, cy, 60), 2.6, how='raised', deep=0.14, gloss=0.3, name='sign')
    for cx, cy, r in ((0, 64.0, 2.3), (-6.9, 10.5, 2.6), (6.9, 10.5, 2.6)): knob('small', (cx, cy, H - 0.35), r, 3.0, 'sp_key', e=0.5, light=110, dish=-0.3)
    for t, cx, w in (('SELECT', -6.9, 8.6), ('START', 6.9, 7.8)): put(words(t, 'helvi', '#284fa8'), (cx, 17.8, 60), w, how='raised', deep=0.15, gloss=0.35, name='word')
    for cy in (65.8, 60.4): block('led', (40.0, cy, H - 1.25), (2.3, 2.0, 2.3), 'sp_led', 0.5, 0.25, 50)
    block('deep', (38.4, 26.4, H - 4.9), (1.0, 15.4, 3.3), 'sp_deep', 0.1, light=12); block('slide', (39.6, 23.2, H - 4.9), (1.6, 9.0, 3.2), 'sp_key', 0.3, 0.25, 60); block('slide', (40.5, 23.2, H - 4.9), (1.4, 3.8, 2.8), 'sp_key', 0.5, 0.25, 60)
    block('deep', (-38.4, 58.0, H - 5.0), (1.0, 13.4, 3.0), 'sp_deep', 0.1, light=12); block('slide', (-40.2, 57.0, H - 5.0), (1.8, 4.2, 2.6), 'sp_key', 0.5, 0.25, 60)
    put(words('OFF', 'helv', '#274ea6'), (80, 20.4, H - 8.9), 4.4, 'right', how='raised', deep=0.14, gloss=0.35, name='word'); put(words('ON', 'helv', '#274ea6'), (80, 32.4, H - 8.9), 3.2, 'right', how='raised', deep=0.14, gloss=0.35, name='word')
    # Behind: EXT.1, EXT.2, the two finger keys.
    for cx, w, h in ((-8.7, 6.2, 4.2), (9.7, 7.8, 4.6)):
        Part('metal', lambda x, y, z, cx=cx, w=w, h=h: np.maximum(np.maximum(np.abs(rounded2(x - cx, z - 5.2, w - .4, h - .4, 0.4)) - 0.25, np.abs(y - 81) - 2.4), -99), (cx - 5, 78, 1), (cx + 5, 84, 9), 'sp_screw', 0.2, 90); block('deep', (cx, 79.2, 5.2), (w - 0.8, 2.0, h - 0.8), 'sp_deep', 0.1, light=12); block('tongue', (cx, 80.8, 4.4), (w - 2.4, 3.2, 1.3), 'sp_key', 0.2, light=12)
        for i in range(3): block('pin', (cx - (w - 3.6) / 2 + i * (w - 3.6) / 2, 81.2, 5.15), (0.8, 2.6, 0.25), 'sp_gold', 0.05, light=12)
    for s, t in ((-1, 'L'), (1, 'R')):
        Part('finger', lambda x, y, z, s=s: both(rounded2(x - s * 36.75, y - 80.1, 9.2, 9.4, 3.0), np.abs(z - 4.6) - 5.0, 1.3), (min(s * 31, s * 42), 74, -1), (max(s * 31, s * 42), 86, 11), 'sp_grip', 0.34, 320); put(words(t, 'helvb', '#3f4042'), (s * 36.6, 120, 4.8), 2.0, 'back', how='raised', deep=0.16, gloss=0.3, name='sign')
    # Under it.
    for cx, cy in ((-35, 8.5), (35, 8.5), (-33.7, 69.4), (33.7, 69.4)): Part('screw', lambda x, y, z, cx=cx, cy=cy: both(length(x - cx, y - cy) - 1.7, np.abs(z - 3.0) - 0.5, 0.2), (cx - 2, cy - 2, 2), (cx + 2, cy + 2, 4), 'sp_deep', 0.2, 24)
    knob('screw', (0, 39.7, 0.6), 1.6, 1.0, 'sp_screw', e=0.2, light=40, at=None); knob('screw', (0, 4.3, H - 7.6), 1.6, 1.0, 'sp_screw', e=0.2, light=40); block('mouth', (0, 22, 4.3), (57.6, 30, 3.6), 'sp_deep', 0.1, light=12)
    Part('label', lambda x, y, z: np.maximum(PLATE(x, y), np.abs(z - 0.3) - 0.16), (-37.5, 12, -0.3), (37.5, 39, 0.9), 'sp_label', 0.2, 60)
    W = '#c9ccd1'
    def small(p):                                                                    # the plate: 73.8 x 25.5 mm, its front edge up
        for i, (t, w) in enumerate((('MODEL NO. AGS-001', 12.6), ('RATING : 5.2V = 1.6W', 13.7), ('BATTERY : Li-ion(AGS-003)', 17.5))): p.sign(words(t, 'helvb', W), -36.0 + w / 2, 11.0 - 1.75 * i, w)
        for i, (t, w) in enumerate((('THIS DEVICE COMPLIES WITH PART 15 OF', 20.5), ('THE FCC RULES. OPERATION IS SUBJECT', 20.5), ('TO THE FOLLOWING TWO CONDITIONS:', 20.5), ('(1) THIS DEVICE MAY NOT CAUSE HARMFUL', 20.5), ('INTERFERENCE, AND (2) THIS DEVICE MUST', 20.5), ('ACCEPT ANY INTERFERENCE RECEIVED,', 20.5), ('INCLUDING INTERFERENCE THAT MAY', 20.5), ('CAUSE UNDESIRED OPERATION.', 17.2), ('THIS CLASS B DIGITAL APPARATUS', 18.6), ('COMPLIES WITH CANADIAN ICES-003.', 20.5))): p.sign(words(t, 'helv', W), -36.0 + w / 2, 5.6 - 1.585 * i, w)
        p.sign(words('C/AGS-USA', 'helv', W), -32.6, -11.2, 6.7); p.sign(words('MADE IN CHINA', 'helv', W), -21.0, -11.2, 9.6)
        p.box(10.3, 5.4, 50.2, 12.8, '#eceded', r=0.5); rng = np.random.default_rng(7); u = -9.6
        while u < 30.5: w = float(rng.choice([.2, .2, .35, .5])); p.box(u + w / 2, 7.9, w, 6.6, '#1a1a1c'); u += w + float(rng.choice([.22, .3, .45]))
        p.sign(words('© 2002 Nintendo', 'helv', W), 29.2, -7.4, 12.6); p.sign(words('Patents issued and Pending,', 'helv', W), 27.4, -9.4, 16.2); p.sign(words('See booklet.', 'helv', W), 32.0, -11.4, 7.1)
    put(canvas(73.8, 25.6, small, 24), (0, 25.4, -60), 73.8, 'down', turn=180, gloss=0.35, name='word'); put(art('b_GBA', (0, 0, 1, 1), colour=W), (16.4, 29.9, -60), 26.6, 'down', turn=180, gloss=0.35, name='name'); put(words('SP', 'jostl', W), (33.2, 29.9, -60), 4.6, 'down', turn=180, gloss=0.35, name='name')
    put(canvas(36, 10.6, lambda p: (p.box(0, 0, 35.4, 9.9, None, '#274ea6', 0.35, 0.8),), 24), (0, 59.3, -60), 36, 'down', turn=180, how='raised', deep=0.15, gloss=0.35, name='frame'); put(art('b_GB', (0, 0, 1, 1), colour='#274ea6'), (0, 59.3, -60), 25, 'down', turn=180, how='raised', deep=0.2, gloss=0.35, name='name')
    put(words('EXT.1', 'helv', '#274ea6'), (-8.7, 79.3, -60), 4.3, 'down', turn=180, how='raised', deep=0.12, gloss=0.35, name='word'); put(words('5.2V = IN  EXT.2', 'helv', '#274ea6'), (4.2, 79.3, -60), 13.6, 'down', turn=180, how='raised', deep=0.12, gloss=0.35, name='word')
    # The roll: two arms belong to the lid, the middle to the lower half.
    for name, a, b, mt in (('arm', -34.2, -0.3, 'sp_lid'), ('roll', 0.0, 28.4, 'sp_case'), ('arm', 28.7, 33.3, 'sp_lid')): Part(name, lambda x, y, z, a=a, b=b: both(length(y - AY, z - AZ) - R, np.abs(x - (a + b) / 2) - (b - a) / 2, 0.25), (a - 1, AY - 6, AZ - 6), (b + 1, AY + 6, AZ + 6), mt, 0.32, 360)
    block('cheek', (14.2, AY, H - 1.0), (28.2, 7.4, 6.0), 'sp_case', 0.5, light=40)
    for s in (-1, 1): Part('cap', lambda x, y, z, s=s: np.maximum(np.abs(length(y - AY, z - AZ) - 3.1) - 0.12, np.abs(np.abs(x) - 40.9) - 0.12), (min(s * 40, s * 42), AY - 5, AZ - 5), (max(s * 40, s * 42), AY + 5, AZ + 5), 'sp_deep', 0.16, 60)
    L = lid()
    def top(x, y, z):
        d = rounded2(x, y + 1.1, 82, 68.8, 6.2); a = both(d, np.abs(z + 4.75) - 4.75, 1.5); a = cut(a, fine(np.maximum(np.abs(z + 5.85) - 0.15, -(d + 0.5))), 0.08); w = rounded2(x, y + 1.3, 70.4, 49.8, 2.0); a = cut(a, np.maximum(w + np.maximum(-z, -0.2) * 0.7, -1.0 - z), 0.3)
        for cx, cy in ((-34.7, 28.1), (0, 28.1), (34.7, 28.1), (-34.7, -32.0), (34.7, -32.0)): a = cut(a, np.maximum(length(x - cx, y - cy) - 2.75, -1.0 - z), 0.1)
        for s in (-1, 1):
            for cy in (23.5, -28.7): a = cut(a, np.maximum(np.maximum(np.abs(y - cy) - 1.35, np.abs(z + 5.3) - 0.6), 40.0 - s * x), 0.08)
        return cut(a, np.maximum(nin_oval(x, y), z + 9.5 - 0.35), 0.1)
    def nin_oval(x, y): return rounded2(x, y - 26.0, 23.4, 6.6, 3.3)
    Part('lid', top, (-42, -37, -10.5), (42, 35, 1), 'sp_lid', 0.42, 3000, L)
    for a, b in ((-34.2, -0.3), (28.7, 33.3)): Part('arm', lambda x, y, z, a=a, b=b: both(np.maximum(np.abs(x - (a + b) / 2) - (b - a) / 2, np.abs(y + 38.2) - 4.6), np.abs(z + 3.0 + 0.12 * (y + 34)) - 2.2, 0.5), (a - 1, -44, -7), (b + 1, -32, 1), 'sp_lid', 0.36, 90, L)
    Part('lens', lambda x, y, z: cut(both(rounded2(x, y + 1.3, 69.4, 48.8, 1.6), np.abs(z + 0.9) - 0.45, 0.15), np.maximum(rounded2(x, y, 61.8, 41.4, 0.3), -0.85 - z), 0.06), (-36, -27, -2), (36, 25, 0), 'sp_lens', 0.3, 160, L); block('lcd', (0, 0, -0.95), (62.0, 41.6, 0.3), 'sp_lcd', 0.05, light=12, at=L)
    for cx, cy, h in ((-34.7, 28.1, 0.45), (0, 28.1, -0.1), (34.7, 28.1, 0.45), (-34.7, -32.0, -0.1), (34.7, -32.0, -0.1)): knob('dot', (cx, cy, h), 2.6, 1.2 + h, 'sp_dot', e=0.4 if h > 0.2 else 0.1, light=90, dish=-0.4 if h > 0.2 else 0.0, at=L)
    put(art('b_GBA', (0, 0, 1, 1), colour='#c4c6ca'), (-2.9, -23.3, 30), 28.6, gloss=0.2, name='name', frame=L); put(words('SP', 'jostl', '#c4c6ca'), (14.9, -23.3, 30), 4.8, gloss=0.2, name='name', frame=L)
    Part('plate', lambda x, y, z: np.maximum(nin_oval(x, y) + 0.1, np.abs(z + 9.35) - 0.22), (-13, 22, -10), (13, 30, -9), 'sp_label', 0.2, 60, L); put(nin.nintendo_oval('#d3d5d8'), (0, 26.0, -60), 23.0, 'down', gloss=0.2, turn=180, name='maker', frame=L)
