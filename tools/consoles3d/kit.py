"""
958: the sculpting kit for Voltcap's console miniatures (run with Blender's own Python, `pip install bpy scikit-image scipy`).

A body is described as a smooth field (millimetres; below 0 = inside), not as boxes: shells follow a curved surface, controllers are blown up
from the real outline with measured sections, parts melt into each other, seams and slots are cut with rounded edges. It becomes a fine mesh
(the master), and from the same field a light mesh for the handheld whose normals are still the field's own, so it stays round.

Console: x to the right, y to the back, z up, standing on z = 0. Controller: x to the right, y away from the player, z out of its face.
"""
import math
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


PARTS = []
MODE = {'plain': False}                       # plain: the handheld's shapes, without pinholes, hairlines and printed signs (those are baked into its pictures)
SIGNS = ('letter', 'mark', 'sign', 'ejectsign', 'keyring', 'guidering', 'lamp', 'line', 'pins')


def fine(d): return np.full_like(np.asarray(d, F), 99) if MODE['plain'] else d


class Part:
    """One piece of one material: its field, its fine mesh, and how many triangles it may have on a handheld."""
    def __init__(self, name, f, lo, hi, mat, step=0.8, light=800, at=None):
        if MODE['plain'] and name in SIGNS: return
        if MODE['plain']: step = min(step * 1.25, 1.0)
        self.name = name; self.f = f; self.mat = mat; self.light = light
        v, t = carve(f, lo, hi, step)
        if len(t) == 0: raise ValueError(name + ' is empty')
        v = polish(f, v.astype(np.float64))
        self.v = v; self.t = t; self.at = at
        PARTS.append(self)

    def object(self, tris=None):
        """As a Blender object: the whole mesh, or brought down to [tris] triangles with the field's own normals."""
        me = bpy.data.meshes.new(self.name); me.from_pydata(self.v.tolist(), [], self.t.tolist()); me.update()
        ob = bpy.data.objects.new(self.name, me); bpy.context.collection.objects.link(ob)
        if tris and len(self.t) > tris:
            m = ob.modifiers.new('d', 'DECIMATE'); m.ratio = tris / len(self.t); m.use_collapse_triangulate = True
            dg = bpy.context.evaluated_depsgraph_get(); new = bpy.data.meshes.new_from_object(ob.evaluated_get(dg)); ob.modifiers.clear(); ob.data = new; me = new
        n = len(me.vertices); co = np.empty(n * 3); me.vertices.foreach_get('co', co); co = co.reshape(-1, 3)
        g = slope(self.f, co, 0.25 if tris else 0.1); g /= np.maximum(np.linalg.norm(g, axis=1), 1e-9)[:, None]
        me.shade_smooth(); me.normals_split_custom_set_from_vertices(g.tolist())
        if self.at is not None: place(ob, self.at)
        ob.data.materials.append(material(self.mat)); ob['mat'] = self.mat
        return ob


def place(ob, at):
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
        self.name = name; self.mat = mt; self.at = at; self.raw = (c, u, w, r, sides); PARTS.append(self)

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
