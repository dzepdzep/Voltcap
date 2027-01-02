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
base = d['base']; base = base + 0.021 * np.exp(-base / 0.035); kind = d['kind']; light = d['light']
metal = kind[..., 1:2]; glow = kind[..., 2:3]; shade = np.clip(d['shade'], 0, 1)
col = light * base * (1 - metal) + base * metal * (0.25 + 0.35 * shade[..., None]) + base * np.minimum(glow, 1.6) * 0.6
col = np.clip(col * 0.86, 0, 1); a = np.sqrt(col); g = kind[..., 0]; g = np.where(metal[..., 0] > 0.5, np.maximum(g, 0.97), np.minimum(g, 0.93)); g = g * np.clip(0.25 + 0.95 * shade, 0, 1)
g = np.where(metal[..., 0] > 0.5, np.maximum(g, 0.95), g)
B = np.stack([du / RANGE * 0.5 + 0.5, dv / RANGE * 0.5 + 0.5, g], -1)
from scipy import ndimage
near_ = ndimage.distance_transform_edt(~known, return_distances=False, return_indices=True)
def save(x, n, q, side):
    """(Every dot nobody wears takes the colour of its nearest neighbour: no dark lines where two pieces meet, however small the picture is drawn.)"""
    x = (np.clip(x, 0, 1) * 255 + 0.5).astype(np.uint8)[near_[0], near_[1]]; im = cv2.resize(x, (side, side), interpolation=cv2.INTER_AREA if W > side else cv2.INTER_CUBIC); im = im if im.ndim == 3 else np.repeat(im[..., None], 3, 2); Image.fromarray(im[::-1]).save(os.path.join(out, n), quality=q, method=6)
# (The darkest plastics a touch lighter than measured: a black console still shows its edges and seams on a small screen.)
save(a, key + '_a.webp', 88, size)
# The fine surface as grey pictures: a picture's colours are kept at half the fineness, and shiny plastic shows every such step.
save(B[..., 0], key + '_x.webp', 75, size); save(B[..., 1], key + '_y.webp', 75, size); save(B[..., 2], key + '_g.webp', 80, size // 2)

def far(V, N, UV, T, part, ratio):
    import bpy
    bpy.ops.wm.read_factory_settings(use_empty=True); me = bpy.data.meshes.new('m'); me.from_pydata(V.tolist(), [], T.tolist()); u = me.uv_layers.new(name='uv'); u.data.foreach_set('uv', UV[T.ravel()].astype(np.float32).ravel())
    o = bpy.data.objects.new('m', me); bpy.context.collection.objects.link(o); m = o.modifiers.new('d', 'DECIMATE'); m.ratio = ratio; m.use_collapse_triangulate = True; dg = bpy.context.evaluated_depsgraph_get(); q = bpy.data.meshes.new_from_object(o.evaluated_get(dg))
    q.calc_loop_triangles(); n = len(q.vertices); co = np.empty(n * 3); q.vertices.foreach_get('co', co); co = co.reshape(-1, 3); tr = np.array([t.vertices[:] for t in q.loop_triangles]); lo = np.array([t.loops[:] for t in q.loop_triangles]); uv = np.empty(len(q.loops) * 2); q.uv_layers[0].data.foreach_get('uv', uv); uv = uv.reshape(-1, 2)
    from scipy.spatial import cKDTree
    near = cKDTree(V).query(co)[1]; return co, N[near], np.array([uv[lo[tr == i][0]] if (tr == i).any() else (0, 0) for i in range(n)]), tr, part[near]

groups = []
for lod in (0, 1):
    v, n, u, t, p = (V, N, UV, T, part) if lod == 0 else far(V, N, UV, T, part, 0.28)
    for i in range(part.max() + 1):
        tt = t[p[t[:, 0]] == i]; use = np.unique(tt); new = np.zeros(len(v), int); new[use] = np.arange(len(use)); q = (v[use] - [700.0 * i, 0, 0]) / 1000; assert len(use) < 65500
        groups.append((lod, i, room(q), room(n[use]), u[use], new[tt]))
mid = {i: ((g[2].max(0) + g[2].min(0)) / 2) for g in groups if g[0] == 0 for i in [g[1]]}
with open(os.path.join(out, key + '.vcm'), 'wb') as f:
    f.write(struct.pack('<4sHH', b'VCM1', size, len(groups)))
    for lod, i, q, n, u, t in groups:
        c = mid[i].copy(); c[1] = 0; q = q - c; s = q.max(0) - q.min(0); f.write(struct.pack('<BBHI3f', lod, i, len(q), len(t) * 3, *s))
        n = n / np.maximum(np.linalg.norm(n, axis=1), 1e-6)[:, None]; r = np.zeros(len(q), dtype=[('p', '<f4', 3), ('u', '<u2', 2), ('n', 'i1', 3), ('_', 'u1')]); r['p'] = q; r['u'] = np.clip(np.stack([u[:, 0], 1 - u[:, 1]], 1) * 65535 + 0.5, 0, 65535); r['n'] = np.round(n * 127); f.write(r.tobytes()); f.write(t.astype('<u2').tobytes())
        print(key, 'near' if lod == 0 else 'far', 'console' if i == 0 else 'controller', len(t), 'triangles', len(q), 'corners')
print({n: os.path.getsize(os.path.join(out, key + n)) // 1024 for n in ('.vcm', '_a.webp', '_x.webp', '_y.webp', '_g.webp')}, 'KB')
