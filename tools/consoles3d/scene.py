"""The display: a wooden table in a quiet room, each console with its own controller resting beside it, wired where the real one is wired. All lengths in mm."""
import os, math
import numpy as np, bpy, mathutils
from scipy.spatial import ConvexHull
import kit

V = mathutils.Vector


def load(folder, name, light=False, tag=None):
    """The kept model as objects under one empty."""
    with bpy.data.libraries.load(os.path.join(folder, name + ('_light' if light else '') + '.blend')) as (src, dst): dst.objects = src.objects
    root = bpy.data.objects.new(tag or name, None); bpy.context.collection.objects.link(root); root.empty_display_size = 20
    for o in dst.objects: bpy.context.collection.objects.link(o); o.parent = root
    return root


def points(root, most=60000):
    """Its corners in its own frame (not the wire)."""
    out = []
    for o in root.children:
        n = len(o.data.vertices); c = np.empty(n * 3); o.data.vertices.foreach_get('co', c); c = c.reshape(-1, 3); out.append(c[::max(1, n // 4000)])
    return np.concatenate(out)


def rest(root):
    """How it really lies on a table: turned onto the face of its hull that carries its middle and looks most downwards."""
    p = points(root); h = ConvexHull(p); tri = p[h.simplices]; mid = p[h.vertices].mean(0); vol = 0; com = np.zeros(3)
    for t in tri: v = abs(np.linalg.det(t - mid)); vol += v; com += v * (t.sum(0) + mid) / 4
    com /= vol; best = None
    for t, e in zip(tri, h.equations):
        n = e[:3]; q = com - n * (n @ com + e[3]); a, b, c = t; s = [np.cross(k - j, q - j) @ np.cross(b - a, c - a) for j, k in ((a, b), (b, c), (c, a))]
        if (min(s) >= -1e-6) and n[2] < -0.5 and (best is None or n[2] < best[2]): best = n
    if best is None: return np.eye(4)
    R = np.array(V(best).rotation_difference(V((0, 0, -1))).to_matrix()); m = np.eye(4); m[:3, :3] = R; m[2, 3] = -(p @ R.T)[:, 2].min()
    return m


def put(root, x, y, turn, base=None):
    m = np.eye(4) if base is None else base
    if base is None: m = m.copy(); m[2, 3] = -points(root)[:, 2].min()
    w = kit.pose((x, y, 0), turn) @ m; root.matrix_world = mathutils.Matrix(w.tolist()); return w


def apart(a, b, ma, mb, gap=4.0):
    """Two things on the table do not touch (their shapes from above, separating lines)."""
    def flat(r, m): p = points(r); q = (p @ m[:3, :3].T + m[:3, 3])[:, :2]; return q[ConvexHull(q).vertices]
    A = flat(a, ma); B = flat(b, mb)
    for P in (A, B):
        for i in range(len(P)):
            d = P[(i + 1) % len(P)] - P[i]; n = np.array([d[1], -d[0]]); n /= np.linalg.norm(n); pa = A @ n; pb = B @ n
            if pa.min() - pb.max() > gap or pb.min() - pa.max() > gap: return True
    return False


def wood(name='wood', board=118.0, light=('#4f3524', '#8f6a49'), seams=True):
    """Oiled wood: boards along x, each with its own grain and tone."""
    m = bpy.data.materials.new(name); m.use_nodes = True; nt = m.node_tree; N = nt.nodes; L = nt.links; b = next(n for n in N if n.type == 'BSDF_PRINCIPLED')
    def node(t, **k):
        n = N.new(t)
        for a, v in k.items(): setattr(n, a, v)
        return n
    def math_(op, a, v=None, c=None):
        n = node('ShaderNodeMath', operation=op)
        for i, q in enumerate((a, v, c)):
            if q is None: continue
            if isinstance(q, (int, float)): n.inputs[i].default_value = q
            else: L.new(q, n.inputs[i])
        return n.outputs[0]
    g = node('ShaderNodeNewGeometry'); s = node('ShaderNodeSeparateXYZ'); L.new(g.outputs['Position'], s.inputs[0])
    row = math_('FLOOR', math_('DIVIDE', s.outputs[1], board)); own = node('ShaderNodeTexWhiteNoise', noise_dimensions='1D'); L.new(row, own.inputs['W'])
    c = node('ShaderNodeCombineXYZ'); L.new(math_('ADD', math_('MULTIPLY', s.outputs[0], 0.0019), math_('MULTIPLY', own.outputs['Value'], 37.0)), c.inputs[0]); L.new(math_('MULTIPLY', s.outputs[1], 0.03), c.inputs[1]); L.new(math_('ADD', math_('MULTIPLY', s.outputs[2], 0.017), row), c.inputs[2])
    bend = node('ShaderNodeTexNoise'); bend.inputs['Scale'].default_value = 1.1; bend.inputs['Detail'].default_value = 3; L.new(c.outputs[0], bend.inputs['Vector'])
    rings = math_('FRACT', math_('MULTIPLY', bend.outputs['Fac'], 9.0)); rings = math_('POWER', math_('ABSOLUTE', math_('SUBTRACT', math_('MULTIPLY', rings, 2.0), 1.0)), 1.6)
    c2 = node('ShaderNodeCombineXYZ'); L.new(math_('MULTIPLY', s.outputs[0], 0.02), c2.inputs[0]); L.new(math_('MULTIPLY', s.outputs[1], 1.25), c2.inputs[1]); L.new(math_('MULTIPLY', s.outputs[2], 0.62), c2.inputs[2])
    pores = node('ShaderNodeTexNoise'); pores.inputs['Scale'].default_value = 1.0; pores.inputs['Detail'].default_value = 4; L.new(c2.outputs[0], pores.inputs['Vector'])
    tone = math_('ADD', math_('ADD', math_('MULTIPLY', rings, 0.24), math_('MULTIPLY', pores.outputs['Fac'], 0.66)), math_('MULTIPLY', own.outputs['Value'], 0.22))
    r = node('ShaderNodeValToRGB'); L.new(tone, r.inputs[0]); r.color_ramp.elements[0].position = 0.18; r.color_ramp.elements[1].position = 0.92
    r.color_ramp.elements[0].color = (*kit.lin(light[0]), 1); r.color_ramp.elements[1].color = (*kit.lin(light[1]), 1); col = r.outputs[0]
    bump = node('ShaderNodeBump'); bump.inputs['Distance'].default_value = 0.25; bump.inputs['Strength'].default_value = 0.35
    if seams:
        f = math_('ABSOLUTE', math_('SUBTRACT', math_('FRACT', math_('DIVIDE', s.outputs[1], board)), 0.5)); seam = math_('SMOOTH_MIN', math_('MULTIPLY', math_('SUBTRACT', 0.5, f), board / 0.9), 1.0, 0.2)
        mx = node('ShaderNodeMix', data_type='RGBA'); mx.inputs[6].default_value = (0.02, 0.011, 0.006, 1); L.new(seam, mx.inputs[0]); L.new(col, mx.inputs[7]); col = mx.outputs[2]
        L.new(math_('ADD', math_('MULTIPLY', pores.outputs['Fac'], 0.5), math_('MULTIPLY', seam, 3.0)), bump.inputs['Height'])
    else: L.new(pores.outputs['Fac'], bump.inputs['Height'])
    L.new(bump.outputs[0], b.inputs['Normal']); L.new(col, b.inputs['Base Color']); L.new(math_('ADD', math_('MULTIPLY', pores.outputs['Fac'], 0.22), 0.30), b.inputs['Roughness']); b.inputs['Coat Weight'].default_value = 0.12; b.inputs['Coat Roughness'].default_value = 0.25
    return m


def block(name, lo, hi, mt, r=6.0):
    """A slab with rounded edges."""
    me = bpy.data.meshes.new(name); import bmesh; bm = bmesh.new(); bmesh.ops.create_cube(bm, size=1)
    for v in bm.verts: v.co = V([(lo[i] + hi[i]) / 2 + v.co[i] * (hi[i] - lo[i]) for i in range(3)])
    bmesh.ops.bevel(bm, geom=bm.edges[:], offset=r, segments=5, profile=0.5, affect='EDGES'); bm.to_mesh(me); bm.free(); me.shade_smooth()
    o = bpy.data.objects.new(name, me); bpy.context.collection.objects.link(o); me.materials.append(mt); return o


def room(wide=760, deep=520):
    """Table and the wall behind it."""
    block('table', (-wide / 2, -deep / 2, -34), (wide / 2, deep / 2, 0), wood(), 7)
    kit.mat('wall', '#71675e', 0.9); kit.mat('ground', '#2c241e', 0.8)
    for n, v in (('wall', [(-6000, 900, -900), (6000, 900, -900), (6000, 900, 4000), (-6000, 900, 4000)]), ('ground', [(-6000, -6000, -900), (6000, -6000, -900), (6000, 900, -900), (-6000, 900, -900)])):
        me = bpy.data.meshes.new(n); me.from_pydata(v, [], [(0, 1, 2, 3)]); o = bpy.data.objects.new(n, me); bpy.context.collection.objects.link(o); me.materials.append(kit.material(n))


def light(size, samples, strength=1.0, tall=200):
    """Evening lamp light: a big warm window from the upper left, a cool fill from the right, a strip behind for the edges, a soft pool on the wall."""
    kit.studio(size, samples, floor=None, strength=0.0); sc = bpy.context.scene
    for o in [o for o in bpy.data.objects if o.type == 'LIGHT']: bpy.data.objects.remove(o)
    w = sc.world.node_tree.nodes['Background']; w.inputs[0].default_value = (1, 0.94, 0.88, 1); w.inputs[1].default_value = 0.42 * strength
    def lamp(at, to, wide, high, watts, tint):
        l = bpy.data.lights.new('l', 'AREA'); l.shape = 'RECTANGLE'; l.size = wide; l.size_y = high; l.energy = watts * 1e6 * strength; l.color = tint
        o = bpy.data.objects.new('l', l); bpy.context.collection.objects.link(o); o.location = at; o.rotation_euler = (V(to) - V(at)).to_track_quat('-Z', 'Y').to_euler()
    lamp((-640, -420, 980), (0, 0, tall * 0.3), 760, 560, 19, (1, 0.95, 0.88)); lamp((980, -620, 520), (0, 0, tall * 0.4), 620, 820, 6.0, (0.93, 0.96, 1))
    lamp((300, 760, 900), (0, 0, tall * 0.4), 1100, 300, 10, (1, 0.97, 0.94)); lamp((-200, 300, 1300), (0, 900, 200), 900, 200, 6, (1, 0.86, 0.7))


def wire(name, pts, r, mt, sides=14):
    o = kit.Mesh(name, *_line(pts), r, sides, mt, None).object(); return o


def _line(pts, n=240):
    from scipy.interpolate import splprep, splev
    p = np.asarray(pts, float); t = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(p, axis=0), axis=1) ** 0.5)]); from scipy.interpolate import make_interp_spline
    c = make_interp_spline(t, p, k=3, bc_type='natural')(np.linspace(0, t[-1], n)); d = np.gradient(c, axis=0); d /= np.linalg.norm(d, axis=1)[:, None]
    u = np.cross(d, [0, 0, 1.0]); u /= np.maximum(np.linalg.norm(u, axis=1), 1e-6)[:, None]; return c, u, np.cross(d, u)


def lying(c, r):
    """A lead lies on the table, never in it: a dip of the curve becomes a stretch that rests."""
    c = c.copy(); z = np.maximum(c[:, 2], r); w = np.pad(z, 2, mode='edge'); soft = (w[:-4] + 2 * w[1:-3] + 3 * w[2:-2] + 2 * w[3:-1] + w[4:]) / 9; z[2:-2] = np.maximum(soft, r)[2:-2]; c[:, 2] = z; return c


def coiled(c, turns, R, a=0.2, b=0.8, each=8):
    """A curly lead: the middle line [c] wound round itself between [a] and [b] of its length, lying on the table."""
    s = np.concatenate([[0], np.cumsum(np.linalg.norm(np.diff(c, axis=0), axis=1))]); s /= s[-1]; t = np.unique(np.concatenate([np.linspace(0, a, 12), np.linspace(a, b, int(turns * each)), np.linspace(b, 1, 12)])); p = np.stack([np.interp(t, s, c[:, i]) for i in range(3)], 1); d = np.gradient(p, axis=0); d /= np.linalg.norm(d, axis=1)[:, None]
    u = np.cross(d, [0, 0, 1.0]); u /= np.maximum(np.linalg.norm(u, axis=1), 1e-6)[:, None]; v = np.cross(u, d); k = np.clip(np.minimum(t - a, b - t) / (1.2 / turns), 0, 1); q = np.clip((t - a) / (b - a), 0, 1) * turns * 2 * np.pi; r = (R * k)[:, None]
    return p + r * (np.sin(q)[:, None] * u - np.cos(q)[:, None] * v) + np.array([0, 0, 1.0]) * r


def _frame(c):
    d = np.gradient(c, axis=0); d /= np.linalg.norm(d, axis=1)[:, None]; u = np.cross(d, [0, 0, 1.0]); u /= np.maximum(np.linalg.norm(u, axis=1), 1e-6)[:, None]; return c, u, np.cross(d, u)


def spot(m, p): return (m @ np.array([*p, 1.0]))[:3]
def way(m, d): return m[:3, :3] @ np.array(d, float)


# [face]: degrees the plug is turned (0 from the front, 180 from behind), [mouth]: where its lead starts.
# console, where, turn; controller, where, turn; camera (turn, up, farther), and the wire: from the port, by way of (table points), to the pad
LAST = {}
SETS = {
    'ps5': dict(console=('ps5_console', -75, 30, 26), pad=('dualsense_pad', 95, -70, -14), cam=(-4, 27, 1.0)),
    'ps3': dict(console=('ps3_console', -10, 60, 18), pad=('dualshock3_pad', 70, -150, -12), cam=(0, 30, 1.0)),
    'xbox': dict(console=('xbox_console', 20, 75, 14), pad=('duke_pad', -120, -185, -16), cam=(4, 30, 1.0), plug='duke_plug', port=(-93.6, None, 22.5), out=((0, 40, -15), (0, 1, 0)), r=2.4, mt='dk_wire', via=[(-90, -95), (-30, -120), (-28, -150), (-60, -120)]),
    'dreamcast': dict(console=('dreamcast_console', -55, 60, -16), pad=('dreamcast_pad', 95, -115, 14), cam=(-6, 27, 1.0), plug='dreamcast_plug', port=(46, None, None), out=((0, -98, -15.5), (0, -1, 0)), r=2.3, mt='dc_wire', via=[(-35, -150), (-60, -215), (40, -228)]),
    'psp': dict(console=('psp_pad', 0, 0, 0), hand=(74, 23), stand='psp_stand', pad=None, cam=(-20, 18, 1.0)),
    'xboxseries_s': dict(console=('series_s_console', -60, 35, 42), pad=('series_s_pad', 85, -75, -14), cam=(-2, 26, 1.0)),
}


def models():
    """Every model's script once (they name their materials)."""
    import importlib, sys; d = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')
    if d not in sys.path: sys.path.insert(0, d)
    for f in sorted(os.listdir(d)):
        if f.endswith('.py'): SETS.update(getattr(importlib.import_module(f[:-3]), 'SETS', {}))


def stage(folder, key, size=(1600, 1200), samples=48, light_=False, solo=None):
    """Builds the whole picture of one system; gives back where the camera should look and how big it all is."""
    kit.clean(); models()
    s = SETS[key]; name, x, y, t = s['console']; kit.mat('stand', '#2a2b2e', 0.35, 0.02)
    c = load(folder, name, light_)
    if 'hand' in s:                                                                   # a handheld leans in its little stand
        mc = put(c, x, y, t, kit.held(*s['hand'])); g = load(folder, s['stand'], light_); ms = put(g, x, y, t)
    else: mc = put(c, x, y, t)
    roots = [c]; LAST.clear(); LAST.update(places={s['console'][0]: mc}, wire=None)
    if 'hand' in s: LAST['places'][s['stand']] = ms
    if s['pad']:
        name, x, y, t = s['pad']; p = load(folder, name, light_); mp = put(p, x, y, t, rest(p)); roots.append(p); LAST['places'][name] = mp
        if not apart(c, p, mc, mp): print('!! console and controller touch', key)
        e0 = None
        if s.get('plug'):
            import duke, dreamcast
            g = load(folder, s['plug'], light_); px, py, pz = s['port']
            if key == 'dreamcast' and py is None: py = 8.5 * (px / 95) ** 2 + 1.0; pz = 29.5
            elif py is None: py = float(_front(c, px, pz))
            m = mc @ kit.pose((px, py, pz), s.get('face', 0)); g.matrix_world = mathutils.Matrix(m.tolist()); LAST['places'][s['plug']] = m
            q_ = s.get('mouth', -36); e0 = spot(m, q_ if isinstance(q_, tuple) else (0, q_, 0)); d0 = way(m, s.get('way', (0, -1, 0)))
        elif s.get('start'): e0 = spot(mc, s['start'][0]); d0 = way(mc, s['start'][1])              # a lead that leaves the console itself
        if e0 is not None:
            o, d = s['out']; e1 = spot(mp, o); d1 = way(mp, d); r = s['r']
            a = e0 + d0 * 26 + np.array([0, 0, -9]); b = e1 + d1 * 30; b[2] = max(r, b[2] * 0.35); pts = [e0, e0 + d0 * 8, a]
            pts += [spot(mc, q[1:]) if q[0] == 'c' else np.array([*q, r]) for q in s['via']] + [b, e1 + d1 * 9, e1]; c_ = lying(_line(pts, 72)[0], r)
            if s.get('coil'): c_ = coiled(_line(pts, 400)[0], *s['coil']); kit.Mesh('wire', *_frame(c_), r, 10, s['mt'], None).object()
            else: kit.Mesh('wire', *_frame(lying(_line(pts)[0], r)), r, 14, s['mt'], None).object()
            LAST['wire'] = (c_, r, s['mt'])
    return roots, mc


def _front(c, x, z):
    """Where the front of the console is at x, z (its own frame)."""
    p = points(c, 0); q = p[(np.abs(p[:, 0] - x) < 14) & (np.abs(p[:, 2] - z) < 12)]; return q[:, 1].min() + 2.2


if __name__ == '__main__':
    import sys, time
    sys.path[:0] = [os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')]
    folder, key, out, w, samples = sys.argv[1], sys.argv[2], sys.argv[3], int(sys.argv[4]), int(sys.argv[5]); light_ = 'light' in sys.argv[6:]; t0 = time.time()
    roots, mc = stage(folder, key, light_=light_); bpy.context.view_layer.update()
    each = [(points(r) @ np.array(r.matrix_world)[:3, :3].T + np.array(r.matrix_world)[:3, 3]) for r in roots]; P = np.concatenate(each); lo, hi = P.min(0), P.max(0); mid = (lo + hi) / 2
    deep = hi[1] - lo[1] + 120; room(1500, deep); tab = bpy.data.objects['table']; tab.location = (mid[0], mid[1] - 2, 0)
    size = (w, w * 3 // 4); light(size, samples, tall=hi[2]); turn, up, more = SETS[key]['cam']
    turner = bpy.data.objects.new('turner', None); bpy.context.collection.objects.link(turner)
    for o in bpy.data.objects:
        if o.type == 'LIGHT' or o.name == 'wall': o.parent = turner
    views = [a for a in sys.argv[6:] if ':' in a] or [f'a:{turn}:{up}:{more}']
    for v in views:
        n, a, b, m, *to = v.split(':'); P = each[1] if n.startswith('pad') else each[0] if n.startswith('con') else np.concatenate(each); own = (P.min(0) + P.max(0)) / 2
        to = np.array([float(q) for q in to]) if to else own * [1, 1, 0.9]; turner.rotation_euler[2] = math.radians(float(a)) if abs(float(a)) > 70 else 0
        # As near as the whole thing fits.
        import math as M
        dist = 900.0
        for _ in range(12):
            eye = np.array(kit.around(to, dist, float(a), float(b))); f = to - eye; f /= np.linalg.norm(f); rt = np.cross(f, [0, 0, 1.0]); rt /= np.linalg.norm(rt); upv = np.cross(rt, f); q = P - eye; z = q @ f
            k = max((np.abs(q @ rt) / z).max() / (18 / 85), (np.abs(q @ upv) / z).max() / (13.5 / 85)); dist *= k ** 0.9
        if len(roots) > 1:                                                            # from behind the console would stand before its controller
            for q in [roots[0], *roots[0].children_recursive]: q.hide_render = n.startswith('padback')
        kit.shoot(f'{out}{n}.png', kit.around(to, dist * 1.10 * float(m), float(a), float(b)), to); print('SHOT', key, n, '%.0f s' % (time.time() - t0), flush=True)
