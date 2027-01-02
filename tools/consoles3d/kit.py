"""
958: the sculpting kit for Voltcap's console miniatures (run with Blender's own Python, `pip install bpy scikit-image scipy`).

A body is described as a smooth field (millimetres; below 0 = inside), not as boxes: shells follow a curved surface, controllers are blown up
from the real outline with measured sections, parts melt into each other, seams and slots are cut with rounded edges. It becomes a fine mesh
(the master), and from the same field a light mesh for the handheld whose normals are still the field's own, so it stays round.

Console: x to the right, y to the back, z up, standing on z = 0. Controller: x to the right, y away from the player, z out of its face.
"""
import math
import os
import numpy as np
import bpy
from scipy import ndimage
from scipy.interpolate import RBFInterpolator, splprep, splev
from skimage.measure import marching_cubes

F = np.float32


# ---------------------------------------------------------------- fields

def length(*v):
    s = v[0] * v[0]
    for a in v[1:]: s = s + a * a
    return np.sqrt(s)


def union(a, b, k=0.0):
    """Melted together over [k] mm (0 = hard)."""
    if k <= 0: return np.minimum(a, b)
    h = np.maximum(k - np.abs(a - b), 0) / k
    return np.minimum(a, b) - h * h * k * 0.25


def cut(a, b, k=0.0):
    """[a] without [b], the edge rounded by [k]."""
    return -union(-a, b, k)


def both(a, b, k=0.0):
    return -union(-a, -b, k)


def box(x, y, z, c, s, r=1.0):
    """A box round its middle [c], whole sizes [s], edges rounded by [r]."""
    qx = np.abs(x - c[0]) - s[0] / 2 + r; qy = np.abs(y - c[1]) - s[1] / 2 + r; qz = np.abs(z - c[2]) - s[2] / 2 + r
    return length(np.maximum(qx, 0), np.maximum(qy, 0), np.maximum(qz, 0)) + np.minimum(np.maximum(qx, np.maximum(qy, qz)), 0) - r


def rod(x, y, z, c, r, h, axis=2, e=0.5):
    """A round disc or rod round its middle [c], radius [r], whole height [h], edges rounded by [e]."""
    p = [x - c[0], y - c[1], z - c[2]]; up = p.pop(axis)
    a = length(p[0], p[1]) - r + e; b = np.abs(up) - h / 2 + e
    return length(np.maximum(a, 0), np.maximum(b, 0)) + np.minimum(np.maximum(a, b), 0) - e


def cone(x, y, z, c, r0, r1, h, axis=2, e=0.5):
    """A rod that is [r0] at its foot and [r1] at its top."""
    p = [x - c[0], y - c[1], z - c[2]]; up = p.pop(axis); t = np.clip(up / h + 0.5, 0, 1)
    a = (length(p[0], p[1]) - (r0 + (r1 - r0) * t)) * math.cos(math.atan2(abs(r0 - r1), h)) + e; b = np.abs(up) - h / 2 + e
    return length(np.maximum(a, 0), np.maximum(b, 0)) + np.minimum(np.maximum(a, b), 0) - e


def ball(x, y, z, c, r):
    """A ball, or an egg with three radii."""
    if np.isscalar(r): return length(x - c[0], y - c[1], z - c[2]) - r
    k = length((x - c[0]) / r[0], (y - c[1]) / r[1], (z - c[2]) / r[2])
    return (k - 1) * min(r)


def ring(x, y, z, c, R, r, axis=2):
    p = [x - c[0], y - c[1], z - c[2]]; up = p.pop(axis)
    return length(length(p[0], p[1]) - R, up) - r


def turned(x, y, a, c=(0, 0)):
    """The point seen from something turned by [a] degrees round [c]."""
    a = math.radians(a); X = x - c[0]; Y = y - c[1]
    return X * math.cos(a) + Y * math.sin(a), -X * math.sin(a) + Y * math.cos(a)


def rim(d, up, r):
    """A flat shape [d] (2D distance) as a plate: [up] = how far over its own half thickness; edges rounded by [r]."""
    a = d + r; b = up + r
    return length(np.maximum(a, 0), np.maximum(b, 0)) + np.minimum(np.maximum(a, b), 0) - r


class Flat:
    """The distance to a closed outline in the plane, kept as a picture: as fast for a traced outline of 400 points as for a circle."""
    def __init__(self, pts, step=0.25, pad=14.0, soft=0.0):
        pts = np.asarray(pts, float); self.pts = pts; self.step = step
        self.lo = pts.min(0) - pad; n = np.ceil((pts.max(0) + pad - self.lo) / step).astype(int) + 1
        from PIL import Image, ImageDraw
        k = 4; im = Image.new('L', (int(n[0]) * k, int(n[1]) * k)); q = (pts - self.lo) / step * k + k / 2 - 0.5
        ImageDraw.Draw(im).polygon([tuple(p) for p in q], fill=255)
        m = np.asarray(im) > 127
        d = (ndimage.distance_transform_edt(~m) - ndimage.distance_transform_edt(m)) * step / k
        d = d.reshape(n[1], k, n[0], k).mean((1, 3))
        self.raw = d.astype(F); self.d = ndimage.gaussian_filter(d, max(soft, 0.35) / step).astype(F)

    def __call__(self, x, y): return self.at(self.d, x, y)

    def at(self, picture, x, y):
        u = (x - self.lo[0]) / self.step; v = (y - self.lo[1]) / self.step
        out = np.maximum(np.maximum(-u, u - picture.shape[1] + 1), np.maximum(-v, v - picture.shape[0] + 1)).clip(0) * self.step
        return ndimage.map_coordinates(picture, [np.clip(v, 0, picture.shape[0] - 1), np.clip(u, 0, picture.shape[1] - 1)], order=1, mode='nearest').astype(F) + out.astype(F)

    def grid(self):
        h, w = self.d.shape
        return np.meshgrid(self.lo[0] + np.arange(w) * self.step, self.lo[1] + np.arange(h) * self.step)


def curve(pts, n=240, closed=True, smooth=0.0):
    """A smooth line through [pts]."""
    p = np.asarray(pts, float)
    if closed: p = np.vstack([p, p[:1]])
    t, _ = splprep(p.T, s=smooth, per=closed, k=3)
    return np.array(splev(np.linspace(0, 1, n, endpoint=not closed), t)).T


def rounded(w, h, r, c=(0, 0), n=10):
    """A rectangle's outline with round corners ([r]: one, or four from the top right, counter-clockwise)."""
    r = [r] * 4 if np.isscalar(r) else r; out = []
    for k, (sx, sy) in enumerate([(1, 1), (-1, 1), (-1, -1), (1, -1)]):
        q = max(r[k], 1e-3); cx = c[0] + sx * (w / 2 - q); cy = c[1] + sy * (h / 2 - q)
        for i in range(n + 1):
            a = math.radians(k * 90 + 90 * i / n); out.append((cx + q * math.cos(a), cy + q * math.sin(a)))
    return out


def sheet(points, smooth=0.0):
    """A smooth surface through (u, v, value) points: a thin plate bent as little as possible."""
    p = np.asarray(points, float); m = p[:, :2].mean(0); s = p[:, :2].std() + 1e-6
    f = RBFInterpolator((p[:, :2] - m) / s, p[:, 2], kernel='thin_plate_spline', smoothing=smooth)
    lo = p[:, :2].min(0); hi = p[:, :2].max(0); e = (hi - lo) * 0.15 + 4; lo = lo - e; hi = hi + e; n = 220
    U, V = np.meshgrid(np.linspace(lo[0], hi[0], n), np.linspace(lo[1], hi[1], n))
    Z = f(np.c_[(U.ravel() - m[0]) / s, (V.ravel() - m[1]) / s]).reshape(n, n)
    def at(u, v):
        a = (v - lo[1]) / (hi[1] - lo[1]) * (n - 1); b = (u - lo[0]) / (hi[0] - lo[0]) * (n - 1)
        return ndimage.map_coordinates(Z, [a, b], order=1, mode='nearest').astype(F)
    return at


class Blown:
    """
    A controller's body: the real outline seen from the front, blown up like a hand-sized cushion. How thick it is at its fattest ([front] and
    [back]: surfaces over the outline) and how far in its roundness reaches ([reach] mm) come from measured sections.
    """
    def __init__(self, outline, front, back, reach=14.0, power=2.0, flat=0.0):
        self.o = outline; self.front = front; self.back = back; self.reach = reach; self.power = power; self.flat = flat

    def grow(self, x, y):
        t = np.clip(-self.o(x, y) / (self.reach(x, y) if callable(self.reach) else self.reach), 0, 1)
        return np.power(np.clip(1 - np.power(1 - t, self.power), 0, 1), 1 / self.power)

    def top(self, x, y): return self.middle(x, y) + (self.front(x, y) - self.middle(x, y)) * self.grow(x, y)

    def low(self, x, y): return self.middle(x, y) + (self.back(x, y) - self.middle(x, y)) * self.grow(x, y)

    def middle(self, x, y): return (self.front(x, y) * 0.5 + self.back(x, y) * 0.5)

    def __call__(self, x, y, z):
        d = self.o(x, y); g = self.grow(x, y); m = self.middle(x, y); f = self.front(x, y) - m; b = m - self.back(x, y)
        half = np.where(z > m, f, b); u = np.abs(z - m)
        # Inside the outline: how far under its skin; the slope near the edge is steep, so the nearer one of the two counts.
        slope = np.sqrt(1 + np.square(half / (self.reach(x, y) if callable(self.reach) else self.reach) * np.clip(1.6 * (1 - g), 0, 2.5)))
        inside = (u - half * g) / slope
        return np.where(d > 0, length(np.maximum(d, 0), np.maximum(u - 0.0, 0)), inside).astype(F)


# ---------------------------------------------------------------- meshes

def slope(f, p, e=0.08):
    x, y, z = p[:, 0], p[:, 1], p[:, 2]
    g = np.stack([f(x + e, y, z) - f(x - e, y, z), f(x, y + e, z) - f(x, y - e, z), f(x, y, z + e) - f(x, y, z - e)], 1) / (2 * e)
    return g


def polish(f, p, n=3, most=0.6):
    """The corners pulled onto the field's own surface."""
    for _ in range(n):
        g = slope(f, p); q = np.maximum((g * g).sum(1), 1e-4); s = f(p[:, 0], p[:, 1], p[:, 2]) / q
        p = p - g * np.clip(s, -most / np.sqrt(q), most / np.sqrt(q))[:, None]
    return p


def carve(f, lo, hi, step=0.8, block=6):
    """Marching cubes, worked out finely only near the surface. Returns corners and triangles."""
    lo = np.asarray(lo, float); H = step * block; n = np.ceil((np.asarray(hi, float) - lo) / H).astype(int) + 1
    ax = [lo[i] + np.arange(n[i]) * H for i in range(3)]
    C = np.empty(tuple(n), F)
    for i in range(n[0]):
        Y, Z = np.meshgrid(ax[1], ax[2], indexing='ij'); C[i] = f(np.full(Y.size, ax[0][i], F), Y.ravel().astype(F), Z.ravel().astype(F)).reshape(Y.shape)
    near = np.abs(C) < H * 2.2; sgn = np.sign(C)
    cell = np.zeros(tuple(n - 1), bool); mix = np.zeros(tuple(n - 1), F)
    for a in (0, 1):
        for b in (0, 1):
            for c in (0, 1):
                s = (slice(a, n[0] - 1 + a), slice(b, n[1] - 1 + b), slice(c, n[2] - 1 + c)); cell |= near[s]; mix += sgn[s]
    V = np.empty(tuple((n - 1) * block + 1), F)
    V[:] = H
    full = np.repeat(np.repeat(np.repeat(np.where(mix < 0, -H, H).astype(F), block, 0), block, 1), block, 2); V[:-1, :-1, :-1] = full
    idx = np.argwhere(cell); k = np.arange(block + 1); K = np.stack(np.meshgrid(k, k, k, indexing='ij'), -1).reshape(-1, 3)
    for s in range(0, len(idx), 3000):
        I = (idx[s:s + 3000, None, :] * block + K[None]).reshape(-1, 3); P = (lo + I * step).astype(F)
        V[I[:, 0], I[:, 1], I[:, 2]] = f(P[:, 0], P[:, 1], P[:, 2])
    v, t, _, _ = marching_cubes(V, 0.0, spacing=(step,) * 3)
    return v + lo, t


def weld(v, t, near=2e-3):
    """A flat side lying exactly on the grid leaves triangles without any size, and those hold up every later simplifying: their corners become one."""
    _, first, to = np.unique(np.round(v / near).astype(np.int64), axis=0, return_index=True, return_inverse=True); t = to.ravel()[t]
    t = t[(t[:, 0] != t[:, 1]) & (t[:, 1] != t[:, 2]) & (t[:, 2] != t[:, 0])]
    _, one, n = np.unique(np.sort(t, axis=1), axis=0, return_index=True, return_counts=True); return v[first], t[np.sort(one[n == 1])]


PARTS = []
MODE = {'plain': False}                       # plain: the handheld's shapes, without pinholes, hairlines and printed signs (those are baked into its pictures)
SIGNS = ('letter', 'mark', 'sign', 'ejectsign', 'keyring', 'guidering', 'lamp', 'line', 'pins')


def fine(d): return np.full_like(np.asarray(d, F), 99) if MODE['plain'] else d


def _carve(i): return PARTS[i].carved()


def carve_all():
    """Every waiting piece cut out of its field, four at a time."""
    from multiprocessing import get_context
    todo = [i for i, p in enumerate(PARTS) if isinstance(p, Part) and p.v is None]
    todo.sort(key=lambda i: -np.prod((np.array(PARTS[i].hi, float) - PARTS[i].lo) / PARTS[i].step))
    if not todo: return
    with get_context('fork').Pool(min(4, len(todo))) as pool:
        for i, (v, t) in zip(todo, pool.imap(_carve, todo, chunksize=1)): PARTS[i].v = v; PARTS[i].t = t


BASE = [None]


def _on(at):
    """Where a piece stands when a whole machine is set on another one (see on())."""
    return at if BASE[0] is None else BASE[0] if at is None else BASE[0] @ at


def on(move, make, *a, **k):
    """Builds another machine's pieces moved by [move]: an add-on with the console it belongs to."""
    BASE[0] = pose(move); make(*a, **k); BASE[0] = None


class Part:
    """One piece of one material: its field, its fine mesh, and how many triangles it may have on a handheld."""
    def __init__(self, name, f, lo, hi, mat, step=0.8, light=800, at=None):
        if MODE['plain'] and name in SIGNS: return
        if MODE['plain']: step = min(step * 1.25, 1.0)
        self.name = name; self.f = f; self.mat = mat; self.light = light; self.lo = lo; self.hi = hi; self.step = step * (float(os.environ.get('STEP', 1)) if step > 0.25 else 1); self.v = self.t = None; self.at = _on(at)
        PARTS.append(self)

    def carved(self):
        for k in (1, 0.5, 0.25):                                       # (something thinner than the grid is looked for with a finer one)
            try: v, t = carve(self.f, self.lo, self.hi, self.step * k); break
            except ValueError as e:
                if k == 0.25: raise ValueError(f'{self.name} {self.lo} {self.hi} step {self.step}: {e}')
        if len(t) == 0: raise ValueError(self.name + ' is empty')
        return weld(polish(self.f, v.astype(np.float64)), t)

    def off(self, me, tol):
        """How much of a light mesh's surface lies more than [tol] away from the sculpture itself."""
        co = np.empty(len(me.vertices) * 3); me.vertices.foreach_get('co', co); co = co.reshape(-1, 3); me.calc_loop_triangles(); t = np.empty(len(me.loop_triangles) * 3, np.int32); me.loop_triangles.foreach_get('vertices', t); t = co[t.reshape(-1, 3)]
        w = np.linalg.norm(np.cross(t[:, 1] - t[:, 0], t[:, 2] - t[:, 0]), axis=1); far = 0.0; k = [(a, b, 1 - a - b) for a in np.linspace(0.06, 0.88, 6) for b in np.linspace(0.06, 0.88, 6) if a + b < 0.96]
        for a in k: p = (t * np.array(a)[None, :, None]).sum(1).astype(F); far += (w * (np.abs(self.f(p[:, 0], p[:, 1], p[:, 2])) > tol)).sum()
        return far / max(w.sum() * len(k), 1e-9)

    def ends(self, tol):
        """How much of the sculpture itself lies off its own field: the plain ends where its box cuts it, always hidden inside something."""
        w = self.v[self.t]; c = w.mean(1).astype(F); a = np.linalg.norm(np.cross(w[:, 1] - w[:, 0], w[:, 2] - w[:, 0]), axis=1); return float((a * (np.abs(self.f(c[:, 0], c[:, 1], c[:, 2])) > tol)).sum() / max(a.sum(), 1e-9))

    def thin(self, ob, want):
        """Brought down to about [want] triangles: more where that would bend its shape (a flat shell full of holes), fewer where nobody could tell."""
        size = float(np.linalg.norm(self.v.max(0) - self.v.min(0))); tol = min(max(size * 0.006, 0.1), 0.35)
        def cut(n):
            m = ob.modifiers.new('d', 'DECIMATE'); m.ratio = min(1.0, n / len(ob.data.loop_triangles or ob.data.polygons)); m.use_collapse_triangulate = True; new = bpy.data.meshes.new_from_object(ob.evaluated_get(bpy.context.evaluated_depsgraph_get())); ob.modifiers.clear(); return new
        most = want * 14
        if len(self.t) > most * 1.3: ob.data = cut(most)
        best = None; least = self.off(ob.data, tol); ok = lambda q, k=1.0: self.off(q, tol * k) < least + 0.012
        n = want
        while n < most:
            q = cut(n)
            if ok(q): best = q; break
            n = int(n * 1.45) + 1
        while best is not None and n > 24:                              # (fewer, as long as it stays much closer than it has to)
            q = cut(int(n * 0.65))
            if not ok(q, 0.45): break
            best = q; n = int(n * 0.65)
        if best is not None: ob.data = best
        if self.off(ob.data, tol * 1.5) > 0.03 + self.ends(tol * 1.5):                        # (a wide flat plate may sink in like a tent: then by another way, which only ever keeps dots of the sculpture)
            import meshoptimizer as mo
            v = self.v.astype(np.float32); i = self.t.astype(np.uint32).ravel(); old = self.off(ob.data, tol * 1.5); n = want
            while n < most * 2:
                d = np.zeros_like(i); k = mo.simplify(d, i, v, target_index_count=n * 3, target_error=min(tol * 0.6, size) / float(np.ptp(v, axis=0).max())); q = bpy.data.meshes.new(self.name); use, j = np.unique(d[:k], return_inverse=True)
                q.from_pydata(v[use].tolist(), [], j.reshape(-1, 3).tolist()); q.update(); far = self.off(q, tol * 1.5)
                if far < old: ob.data = q; old = far
                if far < 0.01 + self.ends(tol * 1.5): break
                n = int(n * 1.6) + 1
            print('  straightened', self.name, len(ob.data.polygons), 'triangles, %.1f%% off' % (old * 100), flush=True)
        if len(ob.data.polygons) > want * 1.5: print('  more', self.name, want, '->', len(ob.data.polygons), flush=True)
        return ob.data

    def object(self, tris=None):
        """As a Blender object: the whole mesh, or brought down to [tris] triangles with the field's own normals."""
        me = bpy.data.meshes.new(self.name); me.from_pydata(self.v.tolist(), [], self.t.tolist()); me.update()
        ob = bpy.data.objects.new(self.name, me); bpy.context.collection.objects.link(ob)
        if tris and len(self.t) > tris: me = self.thin(ob, tris)
        n = len(me.vertices); co = np.empty(n * 3); me.vertices.foreach_get('co', co); co = co.reshape(-1, 3)
        g = slope(self.f, co, 0.25 if tris else 0.1); g /= np.maximum(np.linalg.norm(g, axis=1), 1e-9)[:, None]
        me.shade_smooth(); me.normals_split_custom_set_from_vertices(g.tolist())
        if self.at is not None: place(ob, self.at)
        if self.mat in COATS and not tris:
            for k, v in (('Col', COATS[self.mat](co, g)), ('Kin', np.repeat(np.array([shine(self.mat)]), n, 0))): a = me.attributes.new(k, 'FLOAT_VECTOR', 'POINT'); a.data.foreach_set('vector', v.astype(F).ravel())
            ob.data.materials.append(decal()); ob['mat'] = self.mat; return ob
        ob.data.materials.append(material(self.mat)); ob['mat'] = self.mat
        return ob


def place(ob, at):
    ob['frame'] = _key(at)
    """[at]: a 4 x 4 matrix (mm): a controller beside its console."""
    import mathutils
    ob.matrix_world = mathutils.Matrix(at.tolist())


def pose(move=(0, 0, 0), turn=0.0, tip=0.0, roll=0.0):
    """Turned round z by [turn], tipped back by [tip] (round x), rolled by [roll] (round y), then moved."""
    a, b, c = (math.radians(q) for q in (turn, tip, roll))
    Rz = np.array([[math.cos(a), -math.sin(a), 0], [math.sin(a), math.cos(a), 0], [0, 0, 1]])
    Rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
    Ry = np.array([[math.cos(c), 0, math.sin(c)], [0, 1, 0], [-math.sin(c), 0, math.cos(c)]])
    m = np.eye(4); m[:3, :3] = Rz @ Rx @ Ry; m[:3, 3] = move
    return m


# ---------------------------------------------------------------- materials: colour (sRGB), roughness, grain height (mm), clear coat

MATS = {
    # name: (colour, roughness, grain, coat, metal)
}


def mat(name, colour, rough=0.45, grain=0.0, coat=0.0, metal=0.0, glow=0.0, clear=0.0):
    MATS[name] = (colour, rough, grain, coat, metal, glow, clear)
    return name


# Another official colour of the same machine: LOOK=<name> while it is built. A model says what changes (materials by name, inks by theirs).
LOOK = os.environ.get('LOOK', ''); INKS = {}; COATS = {}


def wear(looks):
    """[looks]: {name: {material: '#colour' | ('#colour', rough, ...) | ('clear', edge, deep) | ('two', front, back, z), ink name: '#colour'}}. Gives back ink(name, usual)."""
    for k, v in looks.get(LOOK, {}).items():
        if k not in MATS: INKS[k] = v; continue
        old = MATS[k]
        if isinstance(v, str): MATS[k] = (v, *old[1:])
        elif v[0] == 'clear': MATS[k] = (v[2], 0.16, 0, 0.7, 0, 0, 0); COATS[k] = lambda p, n, v=v: inside(p, n, v[1], v[2])
        elif v[0] == 'two': MATS[k] = (v[1], *old[1:]); COATS[k] = lambda p, n, v=v: np.where(p[:, 2:3] > v[3], lin(v[1])[None], lin(v[2])[None])
        else: MATS[k] = (*v, *old[len(v):])
    # (Another model's colour: this one stays as it is. build.py stops when the model it builds has no such colour.)
    return lambda name, usual: INKS.get(name, usual)


def inside(p, n, edge, deep):
    """A see-through shell: bright at its rim and where you look along it, smoky over what lies inside: two or three boards with a few chips and lines, ribs along the wall, screw posts (a fixed throw of the dice,
    the same on every build)."""
    m = np.abs(n); ax = m.argmax(1); uv = np.where((ax == 2)[:, None], p[:, [0, 1]], np.where((ax == 1)[:, None], p[:, [0, 2]], p[:, [1, 2]])).astype(F); up = n[np.arange(len(n)), ax] > 0; tone = np.full(len(p), 0.7, F)
    def soft(d, s=0.3): return np.clip(0.5 - d / s, 0, 1)
    def rect(q, c, s, r): a = np.abs(q - c) - np.asarray(s) / 2 + r; return np.hypot(np.maximum(a[:, 0], 0), np.maximum(a[:, 1], 0)) + np.minimum(a.max(1), 0) - r
    for side in range(6):
        w = np.nonzero((ax == side // 2) & (up == bool(side % 2)))[0]
        if not len(w): continue
        q = uv[w]; r = np.random.default_rng(11 + side); lo = q.min(0); hi = q.max(0); size = hi - lo; mid = (lo + hi) / 2; d = rect(q, mid, size, 5.0); t = 0.62 + 0.10 * np.sin(q[:, 0] / 23 + side) * np.cos(q[:, 1] / 17)
        if size.min() > 30:
            for i in range(3):                                          # the boards, with what sits on them
                s = size * r.uniform([0.28, 0.34], [0.46, 0.62]); c = lo + s / 2 + 5 + r.random(2) * np.maximum(size - s - 10, 0); b = soft(rect(q, c, s, 1.5), 0.5); t = t * (1 - b) + b * (0.40 + 0.05 * i)
                for j in range(int(s[0] * s[1] / 160)): k = r.uniform(1.6, 7.5) * np.array([1, r.uniform(0.5, 1.0)])[::r.choice([1, -1])]; z = c + (r.random(2) - 0.5) * np.maximum(s - k - 3, 0); a = soft(rect(q, z, k, 0.3), 0.2); t = t * (1 - a) + a * r.choice([0.17, 0.24, 0.30, 0.62], p=[0.35, 0.3, 0.2, 0.15])
                for j in range(int(s[0] * s[1] / 130)): v = int(r.integers(2)); k = np.full(2, 0.28); k[v] = r.uniform(4, 15); z = c + (r.random(2) - 0.5) * np.maximum(s - k - 3, 0); a = soft(rect(q, z, k, 0.1), 0.2) * 0.35; t = t * (1 - a) + a * 0.75
            for sx in (-1, 1):
                for sy in (-1, 1): h = np.hypot(q[:, 0] - mid[0] - sx * (size[0] / 2 - 6.5), q[:, 1] - mid[1] - sy * (size[1] / 2 - 6.5)); a = soft(np.abs(h - 2.3) - 0.4) * 0.8; t = t * (1 - a) + a * 1.5; a = soft(h - 1.1); t = t * (1 - a) + a * 0.18
            a = soft(np.abs(d + 3.4) - 0.35, 0.4) * 0.55; t = t * (1 - a) + a * 1.35
        t = t * (1 + 1.1 * np.exp(-np.maximum(-d, 0) / 1.7)); tone[w] = t
    e = np.clip((1 - m.max(1)) * 2.4, 0, 1)[:, None]; e = np.maximum(e, 0.25 * (ax != 2)[:, None]); return lin(deep)[None] * tone[:, None] * (1 - e) + lin(edge)[None] * e


def lin(c):
    c = np.array([int(c[i:i + 2], 16) for i in (1, 3, 5)]) / 255.0
    return np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4)


def material(name):
    if name in bpy.data.materials: return bpy.data.materials[name]
    colour, rough, grain, coat, metal, glow, clear = MATS[name]
    m = bpy.data.materials.new(name); m.use_nodes = True; nt = m.node_tree; b = next(n for n in nt.nodes if n.type == 'BSDF_PRINCIPLED')
    b.inputs['Base Color'].default_value = (*lin(colour), 1); b.inputs['Roughness'].default_value = rough; b.inputs['Metallic'].default_value = metal
    b.inputs['Coat Weight'].default_value = coat; b.inputs['Coat Roughness'].default_value = 0.06; b.inputs['IOR'].default_value = 1.5
    if glow: b.inputs['Emission Color'].default_value = (*lin(colour), 1); b.inputs['Emission Strength'].default_value = glow
    if clear: b.inputs['Transmission Weight'].default_value = clear
    if grain:
        tc = nt.nodes.new('ShaderNodeTexCoord'); no = nt.nodes.new('ShaderNodeTexNoise'); bu = nt.nodes.new('ShaderNodeBump')
        no.inputs['Scale'].default_value = 1.6; no.inputs['Detail'].default_value = 2.0
        bu.inputs['Distance'].default_value = grain; bu.inputs['Strength'].default_value = 0.6
        nt.links.new(tc.outputs['Object'], no.inputs['Vector']); nt.links.new(no.outputs['Fac'], bu.inputs['Height']); nt.links.new(bu.outputs['Normal'], b.inputs['Normal'])
        # A little unevenness in the shine, as on moulded plastic.
        n2 = nt.nodes.new('ShaderNodeTexNoise'); n2.inputs['Scale'].default_value = 0.035; n2.inputs['Detail'].default_value = 5.0
        mr = nt.nodes.new('ShaderNodeMapRange'); mr.inputs['To Min'].default_value = max(0.02, rough - 0.06); mr.inputs['To Max'].default_value = min(1, rough + 0.08)
        nt.links.new(tc.outputs['Object'], n2.inputs['Vector']); nt.links.new(n2.outputs['Fac'], mr.inputs['Value']); nt.links.new(mr.outputs['Result'], b.inputs['Roughness'])
    return m


def tube(name, pts, r, mt, n=60, sides=10, light=None, at=None):
    """A cable: a round line through [pts]."""
    c = curve(pts, n, closed=False); t = np.gradient(c, axis=0); t /= np.linalg.norm(t, axis=1)[:, None]
    u = np.cross(t, [0, 0, 1.0]); bad = np.linalg.norm(u, axis=1) < 1e-3; u[bad] = [1, 0, 0]; u /= np.linalg.norm(u, axis=1)[:, None]; w = np.cross(t, u)
    return Mesh(name, c, u, w, r, sides, mt, at)


class Mesh:
    """A swept tube as a part (no field)."""
    def __init__(self, name, c, u, w, r, sides, mt, at):
        self.name = name; self.mat = mt; self.at = _on(at); self.raw = (c, u, w, r, sides); PARTS.append(self)

    def object(self, tris=None):
        c, u, w, r, sides = self.raw
        if tris: k = max(1, len(c) // 22); c, u, w = c[::k], u[::k], w[::k]; sides = 5
        n = len(c); v = []; q = []; ns = []
        for i in range(n):
            for s in range(sides):
                a = 2 * math.pi * s / sides; d = u[i] * math.cos(a) + w[i] * math.sin(a); v.append(c[i] + d * r); ns.append(d)
        for i in range(n - 1):
            for s in range(sides):
                a = i * sides + s; b = i * sides + (s + 1) % sides; q.append((a, b, b + sides, a + sides))
        me = bpy.data.meshes.new(self.name); me.from_pydata([tuple(p) for p in v], [], q); me.update(); me.shade_smooth()
        ob = bpy.data.objects.new(self.name, me); bpy.context.collection.objects.link(ob)
        if self.at is not None: place(ob, self.at)
        me.materials.append(material(self.mat)); ob['mat'] = self.mat
        return ob


# ---------------------------------------------------------------- pictures

def clean():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    PARTS.clear()


def studio(size=(1600, 1200), samples=48, paper='#8d9097', floor=0.0, strength=1.0):
    """A product photographer's table: one large soft lamp from above left, a weaker one from the right, a strip behind for the edges."""
    sc = bpy.context.scene; sc.render.engine = 'CYCLES'; sc.cycles.device = 'CPU'; sc.cycles.samples = samples; sc.cycles.use_denoising = True
    sc.cycles.max_bounces = 6; sc.render.resolution_x, sc.render.resolution_y = size; sc.render.resolution_percentage = 100
    sc.view_settings.view_transform = 'AgX'; sc.view_settings.look = 'AgX - Medium High Contrast' if 'AgX - Medium High Contrast' in [l.name for l in sc.view_settings.bl_rna.properties['look'].enum_items] else 'None'
    w = bpy.data.worlds.new('w'); sc.world = w; w.use_nodes = True; w.node_tree.nodes['Background'].inputs[0].default_value = (0.75, 0.82, 1, 1); w.node_tree.nodes['Background'].inputs[1].default_value = 0.35 * strength

    def lamp(name, at, to, wide, tall, power, tint=(1, 1, 1)):
        import mathutils
        l = bpy.data.lights.new(name, 'AREA'); l.shape = 'RECTANGLE'; l.size = wide; l.size_y = tall; l.energy = power * strength; l.color = tint
        o = bpy.data.objects.new(name, l); bpy.context.collection.objects.link(o); o.location = at
        o.rotation_euler = (mathutils.Vector(to) - mathutils.Vector(at)).to_track_quat('-Z', 'Y').to_euler()
    u = 1e6
    lamp('key', (-620, -520, 900), (0, 0, 80), 700, 500, 13 * u, (1, 0.97, 0.92))
    lamp('fill', (900, -500, 420), (0, 0, 80), 500, 700, 4.0 * u, (0.9, 0.95, 1))
    lamp('edge', (250, 900, 620), (0, 0, 100), 900, 260, 9 * u)
    if floor is not None:
        mat('paper', paper, 0.75)
        me = bpy.data.meshes.new('floor'); n = 24; v = []; q = []
        # A paper roll: flat, then up in a wide bend.
        prof = [(-3000, 0), (700, 0)] + [(700 + 700 * math.sin(a), 700 - 700 * math.cos(a)) for a in np.linspace(0.1, math.pi / 2, 16)] + [(1400, 4000)]
        for y, z in prof: v += [(-5000, y, z), (5000, y, z)]
        for i in range(len(prof) - 1): q.append((2 * i, 2 * i + 1, 2 * i + 3, 2 * i + 2))
        me.from_pydata(v, [], q); me.shade_smooth(); o = bpy.data.objects.new('floor', me); o.location.z = floor; bpy.context.collection.objects.link(o); me.materials.append(material('paper'))
    return sc


def shoot(path, eye, to, lens=85.0):
    import mathutils
    sc = bpy.context.scene; f = bpy.data.objects.get('floor')
    if f: f.rotation_euler[2] = math.atan2(eye[0] - to[0], to[1] - eye[1])       # the paper always behind it
    c = bpy.data.cameras.new('c'); c.lens = lens; c.clip_end = 20000; c.clip_start = 5
    o = bpy.data.objects.new('c', c); bpy.context.collection.objects.link(o); o.location = eye
    o.rotation_euler = (mathutils.Vector(to) - mathutils.Vector(eye)).to_track_quat('-Z', 'Y').to_euler()
    sc.camera = o; sc.render.filepath = path; sc.render.image_settings.file_format = 'PNG'
    bpy.ops.render.render(write_still=True)
    bpy.data.objects.remove(o)


def around(to, far, turn, up):
    """The eye [far] mm from [to], [turn] degrees round it (0 = from the front), [up] degrees over it."""
    a = math.radians(turn); b = math.radians(up)
    return (to[0] + far * math.sin(a) * math.cos(b), to[1] - far * math.cos(a) * math.cos(b), to[2] + far * math.sin(b))


_GLYPH = {}


def glyph(text, tall, font='DejaVuSans-Bold'):
    """A letter as a flat shape (distance, mm), [tall] mm high, round its middle."""
    k = (text, tall, font)
    if k not in _GLYPH:
        from PIL import Image, ImageDraw, ImageFont
        f = ImageFont.truetype(f'/usr/share/fonts/truetype/dejavu/{font}.ttf', 200); b = f.getbbox(text); h = b[3] - b[1]; w = b[2] - b[0]
        im = Image.new('L', (w + 120, h + 120)); ImageDraw.Draw(im).text((60 - b[0], 60 - b[1]), text, font=f, fill=255); m = np.asarray(im)[::-1] > 127; s = tall / h
        d = ((ndimage.distance_transform_edt(~m) - ndimage.distance_transform_edt(m)) * s).astype(F); cx = m.shape[1] / 2; cy = m.shape[0] / 2
        def at(x, y):
            u = x / s + cx; v = y / s + cy; o = np.maximum(np.maximum(-u, u - m.shape[1] + 1), np.maximum(-v, v - m.shape[0] + 1)).clip(0) * s
            return ndimage.map_coordinates(d, [np.clip(v, 0, m.shape[0] - 1), np.clip(u, 0, m.shape[1] - 1)], order=1, mode='nearest').astype(F) + o.astype(F)
        _GLYPH[k] = at
    return _GLYPH[k]


# ---------------------------------------------------------------- logos and printed signs

import os
LOGOS = os.environ.get('LOGOS', os.path.join(os.path.dirname(os.path.abspath(__file__)), 'logos', 'png'))


def art(name, crop=None, colour=None, keep=None, grow=0):
    """A logo as colours + cover (0..1, rows from the top), trimmed. [crop]: left, top, right, bottom (0..1 of the picture). [colour]: one colour for all of it.
    [keep]: a function of (r, g, b) 0..1 saying what belongs to it (a logo out of a coloured plate)."""
    from PIL import Image
    im = Image.open(os.path.join(LOGOS, name + '.png')).convert('RGBA')
    if crop: w, h = im.size; im = im.crop((int(crop[0] * w), int(crop[1] * h), int(crop[2] * w), int(crop[3] * h)))
    a = np.asarray(im).astype(F) / 255
    if keep is not None: a = a.copy(); a[..., 3] *= keep(a[..., 0], a[..., 1], a[..., 2])
    return _trim(a, colour)


def _trim(a, colour=None):
    ys, xs = np.nonzero(a[..., 3] > 0.3); a = a[ys.min():ys.max() + 1, xs.min():xs.max() + 1].copy()
    if colour: a[..., :3] = np.array([int(colour[i:i + 2], 16) for i in (1, 3, 5)]) / 255
    return a


FONTS = {'helv': '/usr/share/fonts/truetype/freefont/FreeSans.ttf', 'helvb': '/usr/share/fonts/truetype/freefont/FreeSansBold.ttf', 'helvi': '/usr/share/fonts/truetype/freefont/FreeSansBoldOblique.ttf', 'inter': '/usr/share/fonts/opentype/inter/Inter-Medium.otf', **{k: os.path.join(os.path.dirname(os.path.abspath(__file__)), 'fonts', v + '.ttf') for k, v in {'jost': 'jost-600', 'jostb': 'jost-700', 'jostl': 'jost-400', 'frank': 'libre-franklin-600', 'mich': 'michroma-400', 'marc': 'marcellus-400'}.items()}}


def words(text, font='helvb', colour='#ffffff', wide=1.0, space=0.0):
    """Printed words (the small signs beside buttons and ports). [wide]: the letters drawn out sideways; [space]: room between them, in letter heights."""
    from PIL import Image, ImageDraw, ImageFont
    f = ImageFont.truetype(FONTS.get(font, font), 220); x = 40; im = Image.new('L', (400 + 260 * len(text), 420 * (1 + text.count('\n')))); d = ImageDraw.Draw(im); y = 60
    for line in text.split('\n'):
        x = 40
        for c in line: d.text((x, y), c, font=f, fill=255); x += f.getlength(c) + space * 220
        y += 260
    m = np.asarray(im).astype(F) / 255; a = np.ones((*m.shape, 4), F); a[..., 3] = m; a = _trim(a, colour)
    if wide != 1.0: im = Image.fromarray((a * 255).astype(np.uint8)); a = np.asarray(im.resize((int(im.width * wide), im.height))).astype(F) / 255
    return a


def drawn(f, w, h, colour, px=900):
    """A sign drawn by a field f(x, y) < 0 in millimetres round its middle, [w] x [h]."""
    n = px; m = max(2, int(px * h / w)); X, Y = np.meshgrid((np.arange(n) + 0.5) / n * w - w / 2, h / 2 - (np.arange(m) + 0.5) / m * h); d = f(X.astype(F), Y.astype(F)); a = np.ones((m, n, 4), F); a[..., 3] = np.clip(0.5 - d / (w / n), 0, 1)
    a[..., :3] = np.array([int(colour[i:i + 2], 16) for i in (1, 3, 5)]) / 255; return a


def outlined(a, by, colour, inner=None):
    """The same sign with a line round it, [by] of its height thick."""
    r = by * a.shape[0]; p = int(r + 3); A = np.pad(a, ((p, p), (p, p), (0, 0))); m = A[..., 3] > 0.5; d = ndimage.distance_transform_edt(~m); o = np.clip(r + 0.5 - d, 0, 1); out = A.copy(); c = np.array([int(colour[i:i + 2], 16) for i in (1, 3, 5)]) / 255
    k = A[..., 3:4]; out[..., :3] = A[..., :3] * k + c * (1 - k); out[..., 3] = np.maximum(o, A[..., 3]); return out


def power_sign(colour='#ffffff'):
    """The power symbol (IEC 5009)."""
    def f(x, y): q = np.abs(length(x, y) - 1.0) - 0.13; gap = np.maximum(np.abs(x) - 0.42, -y); return np.minimum(np.maximum(q, -gap), np.maximum(np.abs(x) - 0.13, np.abs(y - 0.72) - 0.62))
    return drawn(f, 2.8, 2.8, colour)


def ps_sign(n, colour, thick=0.2):
    """The four face symbols (0 triangle, 1 cross, 2 circle, 3 square), line [thick] of half their size."""
    def f(x, y):
        if n == 0: return np.abs(np.maximum(-y - 0.62, np.abs(x) * 0.866 + y * 0.5 - 0.62)) - thick / 2
        if n == 1: return np.maximum(np.minimum(np.abs(x - y), np.abs(x + y)) * 0.707 - thick / 2, np.maximum(np.abs(x), np.abs(y)) - 0.9)
        if n == 2: return np.abs(length(x, y) - 0.98) - thick / 2
        return np.abs(np.maximum(np.abs(x), np.abs(y)) - 0.84) - thick / 2
    return drawn(f, 2.6, 2.9, colour)


def eject_sign(colour='#ffffff'):
    return drawn(lambda x, y: np.minimum(np.maximum(-0.05 - y, np.abs(x) * 0.77 + y * 0.64 - 0.72), np.maximum(np.abs(x) - 1.0, np.abs(y + 0.6) - 0.2)), 2.4, 2.6, colour)


def beside(*arts, gap=0.3, heights=None, align='middle'):
    """Several signs in a row, [gap] of the first one's height apart."""
    from PIL import Image
    H = 500; hs = heights or [1] * len(arts); ims = [Image.fromarray((a * 255).astype(np.uint8)).resize((max(1, int(a.shape[1] * H * k / a.shape[0])), int(H * k))) for a, k in zip(arts, hs)]; T = max(i.height for i in ims); out = Image.new('RGBA', (sum(i.width for i in ims) + int(gap * H) * (len(ims) - 1), T)); x = 0
    for i in ims: out.paste(i, (x, {'middle': (T - i.height) // 2, 'top': 0, 'bottom': T - i.height}[align])); x += i.width + int(gap * H)
    return np.asarray(out).astype(F) / 255


def shine(name):
    c, rough, grain, coat, metal, glow, clear = MATS[name]; return max(1 - rough, 0.93 * min(1, coat * 1.3) if coat else 0), metal, glow


def _key(at): return '' if at is None else str(np.round(np.asarray(at, float), 3).tolist())


def on_plate(a, colour, more=(0.45, 0.3), r=None):
    """A sign on its own printed plate, one picture: [more]: how far the plate goes on beyond it (in heights of the sign), [r]: its corners (in heights, None: round ends)."""
    h, w = a.shape[:2]; mx, my = int(more[0] * h), int(more[1] * h); H_, W_ = h + 2 * my, w + 2 * mx; rr = min(H_, W_) / 2 if r is None else r * h; Y, X = np.mgrid[0:H_, 0:W_].astype(F); d = rounded2(X + 0.5 - W_ / 2, Y + 0.5 - H_ / 2, W_, H_, rr)
    out = np.zeros((H_, W_, 4), F); out[..., :3] = np.array([int(colour[i:i + 2], 16) for i in (1, 3, 5)]) / 255; out[..., 3] = np.clip(0.5 - d, 0, 1); k = np.zeros((H_, W_, 1), F); k[my:my + h, mx:mx + w] = a[..., 3:4]; A = np.zeros((H_, W_, 3), F); A[my:my + h, mx:mx + w] = a[..., :3]; out[..., :3] = out[..., :3] * (1 - k) + A * k; return out


class Badge:
    """A real logo or sign laid onto the finished model, looking down its own normal: [how] print (flat ink), raised, sunk or plate (its whole shape stands out as one piece).
    [at]: a point near the surface; [right], [up]: its directions; [wide]: millimetres. The handheld's version is a small patch with finer picture dots, its look baked from this one."""
    def __init__(self, a, at, right, up, wide, how='print', deep=0.35, gloss=None, metal=0.0, glow=0.0, name='badge', reach=14.0, frame=None, bend=None, patch=True, body=None, lift=0.03):
        if MODE['plain'] and not patch: return
        self.a = a; self.o = np.array(at, float); self.r = np.array(right, float); self.r /= np.linalg.norm(self.r); u = np.array(up, float); u -= self.r * (u @ self.r); self.u = u / np.linalg.norm(u); self.w = wide; self.h = wide * a.shape[0] / a.shape[1]
        self.how = how; self.deep = deep; self.gloss = gloss; self.metal = metal; self.glow = glow; self.name = name; self.reach = reach; self.at = _on(frame); self.bend = bend; self.mat = 'decal'; self.body = body; self.lift = lift; self.late = True; PARTS.append(self)

    def _down(self, made, U, W):
        """Where the surface is under each point of the patch, its direction and its piece."""
        from embreex import rtcore_scene as rs; from embreex.mesh_construction import TriangleMesh
        V = []; T = []; NO = []; own = []; k = 0
        for j, ob in enumerate(made):
            if ob.get('badge') or ob.get('frame', '') != _key(self.at): continue
            me = ob.data; me.calc_loop_triangles(); c = np.empty(len(me.vertices) * 3); me.vertices.foreach_get('co', c); t = np.empty(len(me.loop_triangles) * 3, np.int32); me.loop_triangles.foreach_get('vertices', t); q = np.empty(len(me.corner_normals) * 3); me.corner_normals.foreach_get('vector', q)
            lo = np.empty(len(t), np.int32); me.loop_triangles.foreach_get('loops', lo); V.append(c.reshape(-1, 3)); T.append(t.reshape(-1, 3) + k); k += len(me.vertices); NO.append(q.reshape(-1, 3)[lo].reshape(-1, 3, 3)); own += [j] * (len(t) // 3)
        V = np.concatenate(V).astype(F); T = np.concatenate(T).astype(np.int32); NO = np.concatenate(NO); own = np.array(own); sc = rs.EmbreeScene(); keep = TriangleMesh(sc, V, T); n = np.cross(self.r, self.u); P = self.o + U[:, None] * self.r + W[:, None] * self.u
        if self.bend is not None: P, D = self.bend(P, n)
        else: D = np.repeat(-n[None], len(P), 0)
        O = (P - D * self.reach).astype(F); r = sc.run(O, D.astype(F).copy(), output=1); hit = r['primID'] >= 0; pid = np.where(hit, r['primID'], 0); u = r['u'][:, None]; v = r['v'][:, None]; N = NO[pid, 0] * (1 - u - v) + NO[pid, 1] * u + NO[pid, 2] * v; N /= np.maximum(np.linalg.norm(N, axis=1), 1e-6)[:, None]
        Q = O + D * np.where(hit, r['tfar'], self.reach)[:, None]; return Q, np.where(hit[:, None], N, -D), np.where(hit, own[pid], -1)

    def object(self, tris=None, made=()):
        light = bool(tris); edge = 0.0 if not light else 0.6
        if light: nu = max(2, min(24, int(self.w / 3))); nv = max(2, min(16, int(self.h / 3)))
        else: s = max(self.w / 720, self.h / 720, 0.035); s = min(s, self.w / 40); nu = int(self.w / s) + 7; nv = int(self.h / s) + 7
        gx = np.linspace(-self.w / 2 - edge, self.w / 2 + edge, nu + 1) if light else (np.arange(nu + 1) - nu / 2) * s; gy = np.linspace(-self.h / 2 - edge, self.h / 2 + edge, nv + 1) if light else (np.arange(nv + 1) - nv / 2) * s
        U, W = np.meshgrid(gx, gy); sh = U.shape; Q, N, own = self._down(made, U.ravel(), W.ravel()); i = np.arange((nu) * (nv)); a = (i // nu) * (nu + 1) + i % nu; quads = np.stack([a, a + 1, a + nu + 2, a + nu + 1], 1)
        me = bpy.data.meshes.new(self.name)
        if light:
            good = (own[quads] >= 0).all(1); quads = quads[good]; use = np.unique(quads); new = np.zeros(len(Q), int); new[use] = np.arange(len(use)); quads = new[quads]; Q = Q[use] + N[use] * 0.16; N = N[use]; me.from_pydata(Q.tolist(), [], quads.tolist()); me.shade_smooth(); me.normals_split_custom_set_from_vertices(N.tolist())
            ob = bpy.data.objects.new(self.name, me); bpy.context.collection.objects.link(ob); mt = made[0]['mat']; me.materials.append(material(mt)); ob['mat'] = mt; ob['badge'] = 1; ob['zoom'] = 3.0
            if self.at is not None: place(ob, self.at)
            return ob
        A = self.a; px = ((U.ravel() / self.w + 0.5) * A.shape[1] - 0.5); py = ((0.5 - W.ravel() / self.h) * A.shape[0] - 0.5); sm = max(0.0, 0.45 * s / (self.w / A.shape[1])); B = A.copy(); B[..., :3] *= A[..., 3:4]
        if sm > 0.5: B = np.stack([ndimage.gaussian_filter(B[..., k], sm) for k in range(4)], -1)
        S = np.stack([ndimage.map_coordinates(B[..., k], [py, px], order=1, mode='constant') for k in range(4)], -1); cov = S[:, 3]; col = S[:, :3] / np.maximum(cov, 1e-4)[:, None]; col = np.where(col <= 0.04045, col / 12.92, ((col + 0.055) / 1.055) ** 2.4)
        names = [ob['mat'] for ob in made]; und = np.array([[*lin(MATS[m][0]), *shine(m)] if m in MATS else [0.1] * 3 + [0.5, 0, 0] for m in names] + [[0.1, 0.1, 0.1, 0.5, 0, 0]])[own]
        for j, m in enumerate(names):
            if m in COATS and (own == j).any(): und[own == j, :3] = COATS[m](Q[own == j], N[own == j])
        if self.how == 'plate': cov2 = ndimage.binary_fill_holes((cov.reshape(sh) > 0.5)).astype(F).ravel()
        g = und[:, 3] if self.gloss is None else np.full(len(Q), self.gloss); own_ = np.column_stack([col, g, np.full(len(Q), self.metal), np.full(len(Q), self.glow)])
        if self.body == 'same': own_[:, :3] = und[:, :3]
        c = np.clip(cov, 0, 1)[:, None]; K = und * (1 - c) + own_ * c; H = np.full(len(Q), self.lift)
        if self.how in ('raised', 'sunk', 'plate'):
            m = (cov if self.how != 'plate' else cov2).reshape(sh); soft = max(1.0, 0.16 / s); hh = np.clip(ndimage.gaussian_filter(m, soft) * 1.5 - 0.25, 0, 1); hh = hh * hh * (3 - 2 * hh); gyy, gxx = np.gradient(hh * self.deep, s)
            if self.how == 'sunk': k = 1.0; K[:, :3] *= (1 - 0.45 * np.clip(ndimage.gaussian_filter(m, soft * 1.6) - 0.15, 0, 1).ravel() * (1 - 0.5 * hh.ravel()))[:, None]
            else: k = -1.0; H = H + hh.ravel() * self.deep
            e1 = np.repeat(self.r[None], len(Q), 0); e1 = e1 - N * (e1 * N).sum(1)[:, None]; e1 /= np.maximum(np.linalg.norm(e1, axis=1), 1e-6)[:, None]; e2 = np.cross(N, e1); N2 = N + k * (e1 * gxx.ravel()[:, None] + e2 * gyy.ravel()[:, None]); N2 /= np.linalg.norm(N2, axis=1)[:, None]
            there = ndimage.binary_dilation(m > 0.02, iterations=int(soft * 3) + 1).ravel()
        else: N2 = N; there = ndimage.binary_dilation((cov > 0.01).reshape(sh), iterations=1).ravel()
        good = (own[quads] >= 0).all(1) & there[quads].any(1); quads = quads[good]; use = np.unique(quads); new = np.zeros(len(Q), int); new[use] = np.arange(len(use)); quads = new[quads]; P = (Q + N * H[:, None])[use]
        if not len(quads): raise ValueError(f'{self.name}: lies on nothing')
        me.from_pydata(P.tolist(), [], quads.tolist()); me.shade_smooth(); me.normals_split_custom_set_from_vertices(N2[use].tolist())
        for n, v in (('Col', K[use, :3]), ('Kin', K[use, 3:6])): at = me.attributes.new(n, 'FLOAT_VECTOR', 'POINT'); at.data.foreach_set('vector', v.astype(F).ravel())
        ob = bpy.data.objects.new(self.name, me); bpy.context.collection.objects.link(ob); me.materials.append(decal()); ob['mat'] = 'decal'; ob['badge'] = 1
        if self.at is not None: place(ob, self.at)
        return ob


def decal():
    if 'decal' in bpy.data.materials: return bpy.data.materials['decal']
    m = bpy.data.materials.new('decal'); m.use_nodes = True; nt = m.node_tree; b = next(n for n in nt.nodes if n.type == 'BSDF_PRINCIPLED'); c = nt.nodes.new('ShaderNodeAttribute'); c.attribute_name = 'Col'; k = nt.nodes.new('ShaderNodeAttribute'); k.attribute_name = 'Kin'; s = nt.nodes.new('ShaderNodeSeparateXYZ'); i = nt.nodes.new('ShaderNodeMath'); i.operation = 'SUBTRACT'; i.inputs[0].default_value = 1.0
    nt.links.new(c.outputs['Vector'], b.inputs['Base Color']); nt.links.new(k.outputs['Vector'], s.inputs[0]); nt.links.new(s.outputs[0], i.inputs[1]); nt.links.new(i.outputs[0], b.inputs['Roughness']); nt.links.new(s.outputs[1], b.inputs['Metallic']); nt.links.new(c.outputs['Vector'], b.inputs['Emission Color']); nt.links.new(s.outputs[2], b.inputs['Emission Strength']); return m


def finish(light=False):
    """Every piece as an object, the logos last (they look for the surface under them)."""
    carve_all(); made = []
    for i, p in enumerate(sorted(PARTS, key=lambda q: hasattr(q, 'late'))):
        if hasattr(p, 'late'): bpy.context.view_layer.update(); o = p.object(light, made)
        else: o = p.object(p.light if light and hasattr(p, 'light') else (1 if light else None))
        o.name = '%02d_%s' % (i, p.name); made.append(o)
    return made


def seat(field, cx, cy, top=12.0, low=-30.0, lean=1.0):
    """Stands a control square on a curved shell: gives a function (x, y, z) -> (u, v, w) whose origin lies on the shell at cx, cy and whose w is the shell's own normal."""
    zs = np.arange(low, top, 0.04, dtype=F); v = field(np.full_like(zs, cx), np.full_like(zs, cy), zs); z0 = float(zs[v < 0][-1]); e = 1.6
    def at(dx, dy, dz): return float(field(np.array([cx + dx], F), np.array([cy + dy], F), np.array([z0 + dz], F))[0])
    n = np.array([at(e, 0, 0) - at(-e, 0, 0), at(0, e, 0) - at(0, -e, 0), at(0, 0, e) - at(0, 0, -e)]); n = n / np.linalg.norm(n); n = n * lean + np.array([0, 0, 1 - lean]); n = n / np.linalg.norm(n)
    u = np.array([1.0, 0, 0]) - n * n[0]; u /= np.linalg.norm(u); w = np.cross(n, u)
    def local(x, y, z):
        X = x - cx; Y = y - cy; Z = z - z0
        return X * u[0] + Y * u[1] + Z * u[2], X * w[0] + Y * w[1] + Z * w[2], X * n[0] + Y * n[1] + Z * n[2]
    local.z = z0; local.n = n
    return local


# ---------------------------------------------------------------- shorthands for the many consoles

FACES = {'up': ((1, 0, 0), (0, 1, 0)), 'front': ((1, 0, 0), (0, 0, 1)), 'back': ((-1, 0, 0), (0, 0, 1)), 'right': ((0, 1, 0), (0, 0, 1)), 'left': ((0, -1, 0), (0, 0, 1)), 'down': ((-1, 0, 0), (0, 1, 0))}


def put(a, at, wide, face='up', how='print', deep=0.3, turn=0.0, lean=0.0, **k):
    """A sign on one of the six sides; [turn]: degrees round its own middle, [lean]: degrees its top tips backwards (a slanted panel)."""
    r, u = (np.array(v, float) for v in FACES[face]); n = np.cross(r, u)
    if lean: q = math.radians(lean); u = u * math.cos(q) - n * math.sin(q); n = np.cross(r, u)
    if turn: q = math.radians(turn); r, u = r * math.cos(q) + u * math.sin(q), u * math.cos(q) - r * math.sin(q)
    return Badge(a, at, r, u, wide, how, deep, **k)


def block(name, c, s, mat, r=1.0, step=None, light=None, at=None):
    m = max(1.0, r); return Part(name, lambda x, y, z: box(x, y, z, c, s, min(r, min(s) / 2 - 0.01)), [c[i] - s[i] / 2 - m for i in range(3)], [c[i] + s[i] / 2 + m for i in range(3)], mat, min(step or max(0.25, min(0.8, min(s) / 5)), max(0.2, min(s) * 0.6)), light or (60 if r > 0.6 else 12), at)


def knob(name, c, r, h, mat, axis=2, e=0.5, step=None, light=100, at=None, dish=0.0):
    """A round key: [dish] > 0 hollowed towards +axis (axis 2) by that much, < 0 domed."""
    s = [r + 1.5] * 3; s[axis] = h / 2 + 1.5 + abs(dish)
    def f(x, y, z):
        a = rod(x, y, z, c, r, h, axis, e)
        if dish > 0: R = (r * r + dish * dish) / (2 * dish); a = cut(a, length(x - c[0], y - c[1], z - c[2] - h / 2 - R + dish) - R, 0.25)
        if dish < 0: q = -dish; R = (r * r + q * q) / (2 * q); a = both(a, length(x - c[0], y - c[1], z - c[2] - h / 2 + R) - R, 0.3)
        return a
    return Part(name, f, [c[i] - s[i] for i in range(3)], [c[i] + s[i] for i in range(3)], mat, step or max(0.22, min(0.6, r / 14)), light, at)


mat('k_black', '#0c0d0e', 0.6); mat('k_steel', '#a7abaf', 0.35, 0, 0, 0.9); mat('k_gold', '#c9a24a', 0.35, 0, 0, 0.9); mat('k_red', '#c2231f', 0.4); mat('k_white', '#e6e6e2', 0.4); mat('k_yellow', '#e5b31c', 0.4); mat('k_rubber', '#17181a', 0.85); mat('k_blue', '#2b57b8', 0.4); mat('k_green', '#2d9a4b', 0.4); mat('k_deep', '#050506', 0.9)


def socket(kind, x, z, y, out=1, mat='k_black', wide=12, tall=6):
    """A connector on a back (out = 1) or front (out = -1) wall lying at [y]: rca:<colour>, din, svideo, mains, jack, slot (a dark opening [wide] x [tall] with its contact tongue), hdmi, usb, lan, av."""
    k, _, col = kind.partition(':'); o = out
    if k == 'rca':
        knob('rca', (x, y + o * 1.2, z), 4.6, 2.6, 'k_' + col, 1, 0.4); knob('rcapin', (x, y + o * 3.4, z), 3.1, 7.0, 'k_steel', 1, 0.3, light=60); knob('rcahole', (x, y + o * 6.85, z), 1.4, 0.4, 'k_deep', 1, 0.1, light=30)
    elif k in ('din', 'svideo'):
        r = 7.5 if k == 'din' else 5.5; knob('dinring', (x, y + o * 0.6, z), r, 1.8, 'k_black', 1, 0.5); knob('dinin', (x, y + o * 1.45, z), r - 1.4, 0.3, 'k_steel' if k == 'svideo' else 'k_deep', 1, 0.1, 0.25, light=40)
        for i in range(5): a = math.radians(-30 + i * 60); knob('pins', (x + math.cos(a) * r * 0.5, y + o * 1.7, z + math.sin(a) * r * 0.5), 0.6, 0.3, 'k_gold' if k == 'din' else 'k_deep', 1, 0.05, 0.2, 12)
    elif k == 'mains':
        Part('mains', lambda X, Y, Z: cut(rim(length(np.maximum(np.abs(X - x) - 5.5, 0), Z - z) - 7.2, np.abs(Y - y) - 1.2, 0.5), rim(length(np.maximum(np.abs(X - x) - 4.2, 0), Z - z) - 4.6, np.abs(Y - y) - 5, 0.1), 0.3), (x - 15, y - 2.5, z - 9), (x + 15, y + 2.5, z + 9), 'k_black', 0.45, 160)
        block('mainsin', (x, y - o * 0.5, z), (17.6, 0.6, 9.0), 'k_deep', 0.1)
        for s in (-1, 1): knob('pins', (x + s * 4.2, y + o * 0.2, z), 1.2, 2.0, 'k_steel', 1, 0.3, 0.25, 30)
    elif k == 'jack': knob('jack', (x, y + o * 0.5, z), 3.6, 1.4, 'k_steel' if col == 'steel' else 'k_black', 1, 0.3, light=60); knob('jackhole', (x, y + o * 1.15, z), 1.9, 0.3, 'k_deep', 1, 0.05, light=30)
    elif k == 'lan': block('lan', (x, y, z), (15.5, 1.8, 13), 'k_steel' if not col else 'k_' + col, 0.4); block('lanin', (x, y + o * 0.85, z - 0.6), (12, 0.4, 8.6), 'k_deep', 0.1); block('lanin', (x, y + o * 0.85, z + 4.4), (5, 0.4, 3), 'k_deep', 0.1)
    elif k in ('hdmi', 'usb', 'slot', 'av'):
        w, t = {'hdmi': (15, 5.5), 'usb': (13.5, 6), 'slot': (wide, tall), 'av': (wide, tall)}[k]; m_ = 'k_steel' if k in ('hdmi', 'usb') else mat
        Part('port', lambda X, Y, Z: cut(box(X, Y, Z, (x, y, z), (w, 1.8, t), 0.6), box(X, Y, Z, (x, y + o * 0.7, z), (w - 1.6, 1.6, t - 1.6), 0.3), 0.15), (x - w / 2 - 1, y - 2, z - t / 2 - 1), (x + w / 2 + 1, y + 2, z + t / 2 + 1), m_, 0.3, 90)
        block('portin', (x, y + o * 0.0, z), (w - 1.4, 0.5, t - 1.4), 'k_deep', 0.1); block('tongue', (x, y + o * 0.5, z + (0.2 if k != 'usb' else 0.9)), (w - 4, 0.8, max(0.9, t * 0.22)), 'k_black' if not col else 'k_' + col, 0.15)


def vents(x, y, z, at, step, wide, axis=0):
    """A comb of slots across [axis], each [wide], every [step], counted from [at]."""
    p = (x, y, z)[axis]; return np.abs((p - at + step / 2) % step - step / 2) - wide / 2


mat('cradle', '#232326', 0.38, 0.02)


def cradle(w, h, t, lean=66.0):
    """A handheld's stand, leaning like it: a J of one bent plate on a flat foot. Its frame is the table's, its origin under the handheld's own origin. See held()."""
    M = held(h, t, lean); R_ = M[:3, :3]; up = M[2, 3]
    def f(x, y, z):
        Y = R_[1, 1] * y + R_[2, 1] * (z - up); Z = R_[1, 2] * y + R_[2, 2] * (z - up); lo = -h / 2
        back = rim(rounded2(x, Y - (lo + h * 0.22 - 2), w * 0.34, h * 0.56 + 8, 6), np.abs(Z + t + 2.6) - 2.0, 1.0)
        lip = rim(rounded2(x, Z + (t - 3) / 2, w * 0.34, t + 10, 3), np.abs(Y - lo + 2.4) - 2.0, 1.0); nose = rim(rounded2(x, Y - lo - 0.4, w * 0.34, 9.4, 3), np.abs(Z - 2.9) - 1.6, 1.0)
        d0 = -t * 0.35; foot = rim(rounded2(x, y - foot_y, w * 0.44, 62, 10), np.abs(z - 2.5) - 2.5, 1.2)
        return union(union(union(back, lip, 2.0), nose, 2.0), foot, 5.0)
    foot_y = float(R_[1, 1] * (-h / 2) + R_[1, 2] * (-t * 0.5)) + 6
    return Part('cradle', f, (-w * 0.24, foot_y - 34, -1), (w * 0.24, foot_y + 60 + h * 0.3, up + h * 0.3), 'cradle', 0.5, 700)


def rounded2(x, y, w, h, r):
    qx = np.abs(x) - w / 2 + r; qy = np.abs(y) - h / 2 + r; return length(np.maximum(qx, 0), np.maximum(qy, 0)) + np.minimum(np.maximum(qx, qy), 0) - r


def held(h, t, lean=66.0):
    """Where a handheld of this height and thickness hangs over its stand's origin."""
    M = pose((0, 0, 0), 0, lean); low = min(M[2, 1] * (-h / 2 - 4.4) + M[2, 2] * z for z in (-t - 4.6, 4.5)); M = M.copy(); M[2, 3] = 2.5 - low; return M


def canvas(w, h, paint, px=12):
    """A printed panel of several colours, [w] x [h] mm round its middle: [paint](pen) gets a pen that draws in millimetres (y up)."""
    from PIL import Image, ImageDraw, ImageFont
    k = px * 3; im = Image.new('RGBA', (int(w * k), int(h * k)), (0, 0, 0, 0)); dr = ImageDraw.Draw(im)
    def P(p): return [((x + w / 2) * k, (h / 2 - y) * k) for x, y in p]
    class Pen:
        def box(s, x, y, a, b, fill=None, line=None, t=0.3, r=0.0): q = P([(x - a / 2, y + b / 2), (x + a / 2, y - b / 2)]); dr.rounded_rectangle(q[0] + q[1], radius=r * k, fill=fill, outline=line, width=max(1, int(t * k)) if line else 0)
        def line(s, p, c, t=0.3): dr.line(P(p), fill=c, width=max(1, int(t * k)), joint='curve')
        def poly(s, p, fill): dr.polygon(P(p), fill=fill)
        def oval(s, x, y, a, b, fill=None, line=None, t=0.3): q = P([(x - a / 2, y + b / 2), (x + a / 2, y - b / 2)]); dr.ellipse(q[0] + q[1], fill=fill, outline=line, width=max(1, int(t * k)) if line else 0)
        def sign(s, a, x, y, wide, turn=0.0):
            m = Image.fromarray((np.clip(a, 0, 1) * 255).astype(np.uint8)); m = m.resize((max(1, int(wide * k)), max(1, int(wide * k * m.height / m.width))), Image.LANCZOS)
            if turn: m = m.rotate(turn, Image.BICUBIC, expand=True)
            c = P([(x, y)])[0]; im.alpha_composite(m, (int(c[0] - m.width / 2), int(c[1] - m.height / 2)))
    paint(Pen()); return np.asarray(im.resize((int(w * px), int(h * px)), Image.LANCZOS)).astype(F) / 255


def wood(w, h, dark, light, seed=1, px=10, rough=1.0):
    """A strip of wood-grain foil, [w] x [h] mm, the grain running along it."""
    r = np.random.default_rng(seed); W, H = int(w * px), int(h * px)
    def n(a, b): return ndimage.zoom(r.normal(size=(max(3, int(H / a)) + 3, max(3, int(W / b)) + 3)), (a, b), order=3)[:H, :W].astype(F)
    def s(a): return (a - a.mean()) / a.std()
    y = np.arange(H)[:, None] / px + 0.9 * s(n(max(2, H // 3), W // 5)) ; rings = np.sin(y * 2.3 + 1.6 * s(n(max(2, H // 4), W // 7))); fib = s(n(2, W // 9)); pore = np.clip(s(n(1, 60 if W > 900 else 20)) - 1.5, 0, 2)
    t = np.clip(0.52 + 0.16 * rings + 0.10 * fib * rough + 0.10 * s(n(max(2, H // 2), W // 4)) - 0.22 * pore, 0, 1)[..., None]; c0, c1 = (np.array([int(c[i:i + 2], 16) for i in (1, 3, 5)]) / 255 for c in (dark, light))
    return np.concatenate([c0 + (c1 - c0) * t, np.ones_like(t)], -1).astype(F)
