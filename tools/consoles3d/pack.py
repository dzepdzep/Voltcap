"""pack.py <bake folder> <assets folder> <set> [size]: what bake.py found, as the app's three files: <set>.vcm (corners, triangles, near and far version), <set>_a.webp (colour
with the baked light, gamma 2) and <set>_x, _y, _g.webp (two numbers of the fine surface, and how shiny). Room's axes: x right, y up, z towards you; metres."""
import sys, os, struct, math
import numpy as np, cv2
from PIL import Image
src, out, key = sys.argv[1:4]; size = int(sys.argv[4]) if len(sys.argv) > 4 else 2048; os.makedirs(out, exist_ok=True)
d = np.load(os.path.join(src, key + '_raw.npz')); V = d['V']; N = d['N']; UV = d['UV']; T = d['T']; part = d['part']; lit = d['lit'][..., :3]; H, W = lit.shape[:2]
AXIS = np.array([0.31, 0.17, 0.936]); AXIS /= np.linalg.norm(AXIS)          # as in MuseumShaders.MODEL_F, there in the room's axes
RANGE = 0.8

flat = d['flat']; known = np.linalg.norm(flat, axis=2) > 0.1
def room(v): return np.stack([v[..., 0], v[..., 2], -v[..., 1]], -1)
def frame(n):
    t = np.cross(AXIS, n); t /= np.maximum(np.linalg.norm(t, axis=-1), 1e-6)[..., None]; return t, np.cross(n, t)
nor = d['nor']; ok = known & (np.linalg.norm(nor, axis=2) > 0.5); nor = nor / np.maximum(np.linalg.norm(nor, axis=2), 1e-6)[..., None]
n0 = room(flat); n1 = room(nor); t, b = frame(n0); up = np.maximum((n1 * n0).sum(-1), 0.15)
du = np.where(ok, (n1 * t).sum(-1) / up, 0); dv = np.where(ok, (n1 * b).sum(-1) / up, 0); l = np.maximum(np.hypot(du, dv) / RANGE, 1); du /= l; dv /= l
# (Flat is exactly flat: next to nothing would only give the picture's compression something to make squares of on the glass.)
q_ = np.hypot(du, dv) < 0.002; du[q_] = 0; dv[q_] = 0
# (Glass and piano lacquer mirror the lamps: there a hundredth of a radian already shows as a scratch, so the smallest leanings fade out softly.)
s_ = np.clip((np.hypot(du, dv) - 0.006) / 0.03, 0, 1); s_ = np.where((d['kind'][..., 0] > 0.75) & (d['kind'][..., 1] < 0.5), s_ * s_ * (3 - 2 * s_), 1.0); du = du * s_; dv = dv * s_
# (Kept as its root: fine steps for a face that is nearly flat, where a crease shows at once, coarse ones at the edges; and the noise of the picture's compression all but vanishes round zero.)
def root(x): return np.sign(x) * np.sqrt(np.abs(x) / RANGE)
LOOK = os.environ.get('LOOK', ''); new = np.load(os.path.join(src, key + '_look.npz')) if LOOK else d
base = new['base']; base = base + 0.021 * np.exp(-base / 0.035); kind = new['kind']; light = d['light']
metal = kind[..., 1:2]; glow = kind[..., 2:3]; shade = np.clip(d['shade'], 0, 1)
col = light * base * (1 - metal) + base * metal * (0.25 + 0.35 * shade[..., None]) + base * np.minimum(glow, 1.6) * 0.6
col = np.clip(col * 0.86, 0, 1); a = np.sqrt(col); g = kind[..., 0]; g = np.where(metal[..., 0] > 0.5, np.maximum(g, 0.97), np.minimum(g, 0.93)); g = g * np.clip(0.25 + 0.95 * shade, 0, 1)
g = np.where(metal[..., 0] > 0.5, np.maximum(g, 0.95), g)
B = np.stack([root(du) * 0.5 + 0.5, root(dv) * 0.5 + 0.5, g], -1)
from scipy import ndimage
near_ = ndimage.distance_transform_edt(~known, return_distances=False, return_indices=True)
def save(x, n, q, side):
    """(Every dot nobody wears takes the colour of its nearest neighbour: no dark lines where two pieces meet, however small the picture is drawn.)"""
    x = (np.clip(x, 0, 1) * 255 + 0.5).astype(np.uint8)[near_[0], near_[1]]; im = cv2.resize(x, (side, side), interpolation=cv2.INTER_AREA if W > side else cv2.INTER_CUBIC); im = im if im.ndim == 3 else np.repeat(im[..., None], 3, 2); cv2.imwrite(os.path.join(src, n[:-5] + '.png'), im[::-1, :, ::-1]); Image.fromarray(im[::-1]).save(os.path.join(out, n), quality=q, method=6)
# (The darkest plastics a touch lighter than measured: a black console still shows its edges and seams on a small screen.)
save(a, key + (f'_{LOOK}' if LOOK else '') + '_a.webp', 88, size)
if LOOK: save(B[..., 2], f'{key}_{LOOK}_g.webp', 80, size // 2); print(key, LOOK, {n: os.path.getsize(os.path.join(out, f'{key}_{LOOK}_{n}.webp')) // 1024 for n in 'ag'}, 'KB'); sys.exit()
# The fine surface as grey pictures: a picture's colours are kept at half the fineness, and shiny plastic shows every such step.
save(B[..., 0], key + '_x.webp', 75, size); save(B[..., 1], key + '_y.webp', 75, size); save(B[..., 2], key + '_g.webp', 80, size // 2)
# Where the surface is exactly flat, kept without any loss (next to nothing in size): the two pictures above have squares there, next to every strong edge, and glass shows each of them.
m_ = ((du == 0) & (dv == 0) & known).astype(np.uint8)[near_[0], near_[1]] * 255; m_ = cv2.resize(m_, (size, size), interpolation=cv2.INTER_NEAREST)[::-1]; Image.fromarray(np.repeat(m_[..., None], 3, 2)).save(os.path.join(out, key + '_f.webp'), lossless=True, quality=90, method=6)

def far(V, N, UV, T, part, ratio):
    import meshoptimizer as mo
    v = V.astype(np.float32); i = T.astype(np.uint32).ravel(); d = np.zeros_like(i); s = float(np.max([np.ptp(v[part == p], axis=0).max() for p in np.unique(part)])) if len(np.unique(part)) > 1 else float(np.ptp(v, axis=0).max())
    k = mo.simplify(d, i, v, target_index_count=int(len(T) * ratio) * 3, target_error=1.6 / float(np.ptp(v, axis=0).max())); return V, N, UV, d[:k].reshape(-1, 3).astype(np.int64), part       # (never more than 1.6 mm away)

groups = []
for lod in (0, 1):
    v, n, u, t, p = (V, N, UV, T, part) if lod == 0 else far(V, N, UV, T, part, 0.28)
    for i in range(part.max() + 1):
        tt = t[p[t[:, 0]] == i]; use = np.unique(tt); new = np.zeros(len(v), int); new[use] = np.arange(len(use)); q = (v[use] - [700.0 * i, 0, 0]) / 1000; assert len(use) < 65500
        groups.append((lod, i, room(q), room(n[use]), u[use], new[tt]))
mid = {i: ((g[2].max(0) + g[2].min(0)) / 2) for g in groups if g[0] == 0 for i in [g[1]]}
def steps(a): return np.diff(a.astype(np.int64), axis=0, prepend=np.zeros((1,) + a.shape[1:], np.int64))
def halves(a, kind):
    """All low bytes, then all high ones, column by column: that is what the app's file squeezes best."""
    return b''.join(a[:, c].astype(kind).view(np.uint8).reshape(-1, np.dtype(kind).itemsize)[:, k].tobytes() for c in range(a.shape[1]) for k in range(np.dtype(kind).itemsize))
with open(os.path.join(out, key + '.vcm'), 'wb') as f:
    f.write(struct.pack('<4sHH', b'VCM2', size, len(groups)))
    for lod, i, q, n, u, t in groups:
        c = mid[i].copy(); c[1] = 0; q = q - c
        # Corners in the order the triangles use them, places on a grid of 65535 steps, everything as the step from the one before.
        first = np.unique(t.ravel(), return_index=True)[1]; order = t.ravel()[np.sort(first)]; new = np.zeros(len(q), np.int64); new[order] = np.arange(len(order)); q = q[order]; n = n[order]; u = u[order]; t = new[t]
        lo = q.min(0); s = q.max(0) - lo; f.write(struct.pack('<BBHI3f3f', lod, i, len(q), len(t) * 3, *s, *lo)); n = n / np.maximum(np.linalg.norm(n, axis=1), 1e-6)[:, None]
        f.write(halves(steps(np.round((q - lo) / np.maximum(s, 1e-9) * 65535)) % 65536, '<u2')); f.write(halves(steps(np.clip(np.stack([u[:, 0], 1 - u[:, 1]], 1) * 65535 + 0.5, 0, 65535).astype(np.int64)) % 65536, '<u2')); f.write(halves(steps(np.round(n * 127)) % 256, 'u1'))
        f.write(halves(steps(t.ravel()[:, None]) % 65536, '<u2'))
        print(key, 'near' if lod == 0 else 'far', 'console' if i == 0 else 'controller', len(t), 'triangles', len(q), 'corners')
print({n: os.path.getsize(os.path.join(out, key + n)) // 1024 for n in ('.vcm', '_a.webp', '_x.webp', '_y.webp', '_g.webp', '_f.webp')}, 'KB')
