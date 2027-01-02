"""bake.py <blend folder> <out folder> <set> console [controller] [size]: the handheld's model of one set. The light meshes get one shared picture sheet (xatlas), then the fine
sculpture is baked onto them: colour with soft room light and contact shadow + shine (sheet a), what the surface does between the corners + shade (sheet b)."""
import sys, os, time, json, struct, math
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__)), os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')]
import numpy as np, bpy, xatlas, kit, scene, cv2
from embreex import rtcore_scene as rs
from embreex.mesh_construction import TriangleMesh
from multiprocessing import get_context
folder, out, key = sys.argv[1:4]; names = [a for a in sys.argv[4:] if '_' in a]; size = int(next((a for a in sys.argv[4:] if a.isdigit()), 2048)); t0 = time.time()
LOOK = os.environ.get('LOOK', ''); SAMPLES = int(os.environ.get('SAMPLES', 48)); os.makedirs(out, exist_ok=True)
def say(*a): print(key, *a, '%.0f s' % (time.time() - t0), flush=True)
from scipy.spatial import cKDTree
def up_(n): return n == 'psp_pad' or n.endswith('_hand') or (n == names[0] and any(x.endswith('_stand') for x in names))      # held up by a stand
scene.models()
kit.clean(); fine = []; light = []; frames = []
for i, n in enumerate(names):
    off = np.array([700.0 * i, 0, 0])                                  # each piece bakes on its own spot of an empty table
    for l, keep in ((False, fine),) if LOOK else ((False, fine), (True, light)):
        r = scene.load(folder, n, l, n + ('_l' if l else '_m')); base = scene.rest(r) if '_pad' in n and n != 'psp_pad' else np.eye(4); hand = up_(n)
        if base[2, 3] == 0: base = base.copy(); base[2, 3] = -scene.points(r)[:, 2].min() + (40 if hand else 0)
        if l: base = frames[i]                                        # the same place as the fine one
        else: frames.append(base)
        w = base.copy(); w[:3, 3] += off; r.matrix_world = kit.bpy.data.objects[r.name].matrix_world.__class__(w.tolist()); keep += [(i, o) for o in r.children]
bpy.context.view_layer.update()
if LOOK:                                                             # only the paint: shape, sheet and light are those of the set itself
    raw = np.load(os.path.join(out, key + '_raw.npz')); V, N, UV, T2, part = (raw[k] for k in ('V', 'N', 'UV', 'T', 'part')); tall, wide = raw['shade'].shape
else:
    # One mesh out of all light ones, in world millimetres.
    V = []; N = []; T = []; PART = []; ZOOM = []; at = 0
    for i, o in light:
        me = o.data; me.calc_loop_triangles(); m = np.array(o.matrix_world); n = len(me.loop_triangles)
        co = np.empty(len(me.vertices) * 3); me.vertices.foreach_get('co', co); co = co.reshape(-1, 3) @ m[:3, :3].T + m[:3, 3]
        li = np.empty(n * 3, np.int32); me.loop_triangles.foreach_get('vertices', li); cn = np.empty(len(me.loops) * 3); me.corner_normals.foreach_get('vector', cn); cn = cn.reshape(-1, 3)
        lo = np.empty(n * 3, np.int32); me.loop_triangles.foreach_get('loops', lo); vn = np.zeros((len(co), 3)); vn[li] = cn[lo]; vn = vn @ m[:3, :3].T
        V.append(co); N.append(vn); T.append(li.reshape(-1, 3) + at); PART += [i] * n; at += len(co); ZOOM.append(np.full(len(co), float(o.get('zoom', 1.0))))
    V = np.concatenate(V); N = np.concatenate(N); T = np.concatenate(T); PART = np.array(PART); ZOOM = np.concatenate(ZOOM); N /= np.maximum(np.linalg.norm(N, axis=1), 1e-9)[:, None]
    a = np.linalg.norm(np.cross(V[T[:, 1]] - V[T[:, 0]], V[T[:, 2]] - V[T[:, 0]]), axis=1) > 1e-7; T = T[a]; PART = PART[a]
    # What nobody can ever see (the inside of the shell) gets no triangles and no room on the sheet: 72 looks outwards from each triangle, none of them free.
    sc0 = rs.EmbreeScene(); m0 = TriangleMesh(sc0, V.astype(np.float32), T.astype(np.int32)); k = np.arange(72) + 0.5; z = 1 - k / 72 * 0.97; r = np.sqrt(1 - z * z); g = k * 2.399963; fan = np.stack([r * np.cos(g), r * np.sin(g), z], 1)
    C = V[T].mean(1); nn = np.cross(V[T[:, 1]] - V[T[:, 0]], V[T[:, 2]] - V[T[:, 0]]); nn /= np.linalg.norm(nn, axis=1)[:, None]; seen = np.zeros(len(T), bool)
    def span(n): t = np.cross(n, np.where(np.abs(n[:, :1]) < 0.8, [[1.0, 0, 0]], [[0, 1.0, 0]])); t /= np.linalg.norm(t, axis=1)[:, None]; return t, np.cross(n, t)
    t1, t2 = span(nn)
    # (The table under it counts as well: nobody looks at the soles. Big triangles are asked at more places: a gap may show only a corner of them.)
    # (Not under what is held up by a stand: everybody sees its back.)
    m9 = [TriangleMesh(sc0, np.array([[700 * i + x, y, -0.4] for x, y in ((-350, -2e3), (350, -2e3), (350, 2e3), (-350, 2e3))], np.float32), np.array([[0, 1, 2], [0, 2, 3]], np.int32)) for i, n in enumerate(names) if not up_(n)]; side = np.linalg.norm(V[T[:, 1]] - V[T[:, 0]], axis=1).clip(1) * 1.0
    side = np.maximum(side, np.linalg.norm(V[T[:, 2]] - V[T[:, 0]], axis=1))
    for cells, which in ((3, np.arange(len(T))), (9, np.nonzero(side > 6)[0]), (24, np.nonzero(side > 40)[0])):
        for i in range(cells):
            for j in range(cells - i):
                w_ = np.array([i + 1 / 3, j + 1 / 3]) / cells; go = which[~seen[which]]
                if not len(go): break
                p = V[T[go, 0]] * (1 - w_.sum()) + V[T[go, 1]] * w_[0] + V[T[go, 2]] * w_[1]
                for q in fan: seen[go] |= sc0.run((p + nn[go] * 0.06).astype(np.float32), (t1[go] * q[0] + t2[go] * q[1] + nn[go] * q[2]).astype(np.float32), query='OCCLUDED') < 0
    say('hidden', int((~seen).sum()), 'of', len(T)); T = T[seen]; PART = PART[seen]
    # Directions of its own: every corner takes the mean of the faces round it that do not turn away more than 40 degrees, so a hard edge stays hard and the finer directions always fit on the sheet.
    fa = np.cross(V[T[:, 1]] - V[T[:, 0]], V[T[:, 2]] - V[T[:, 0]]); fu = fa / np.maximum(np.linalg.norm(fa, axis=1), 1e-12)[:, None]
    ids = np.unique(np.round(V / 0.002).astype(np.int64), axis=0, return_inverse=True)[1].ravel(); cv = ids[T].ravel(); cf = np.repeat(np.arange(len(T)), 3); o_ = np.argsort(cv, kind='stable'); starts = np.searchsorted(cv[o_], np.arange(ids.max() + 2))
    CN = np.zeros((len(T) * 3, 3))
    for a_ in range(3):
        e1 = V[T[:, (a_ + 1) % 3]] - V[T[:, a_]]; e2 = V[T[:, (a_ + 2) % 3]] - V[T[:, a_]]; ang = np.arccos(np.clip((e1 * e2).sum(1) / np.maximum(np.linalg.norm(e1, axis=1) * np.linalg.norm(e2, axis=1), 1e-9), -1, 1)); CN[np.arange(len(T)) * 3 + a_, 0] = ang
    ANG = CN[:, 0].copy()
    for k_ in range(len(starts) - 1):
        c_ = o_[starts[k_]:starts[k_ + 1]]
        if len(c_): g_ = fu[cf[c_]]; m_ = (g_ @ g_.T) > 0.766; CN[c_] = (m_ * (ANG[c_] * np.linalg.norm(fa[cf[c_]], axis=1))[None]) @ g_
        # (Where a flat face makes up most of what meets there, the corner looks exactly the way the face does: otherwise every rim of a hole sends thin creases out over the whole face.)
        if len(c_):
            w_ = np.linalg.norm(fa[cf[c_]], axis=1) * ANG[c_]; p_ = ((g_ @ g_.T) > 0.9998) * w_[None]; s_ = p_.sum(1); m2_ = m_ * s_[None]; j_ = m2_.argmax(1); own_ = s_[j_] > 0.5 * (m_ * w_[None]).sum(1)
            if own_.any(): CN[c_[own_]] = (p_ @ g_)[j_[own_]]
    CN /= np.maximum(np.linalg.norm(CN, axis=1), 1e-9)[:, None]; q_ = np.hstack([T.ravel()[:, None], np.round(CN * 200).astype(np.int64)]); _, first, inv = np.unique(q_, axis=0, return_index=True, return_inverse=True)
    V = V[T.ravel()[first]]; ZOOM = ZOOM[T.ravel()[first]]; N = CN[first]; T = inv.reshape(-1, 3)
    # The controller is what you look at closest: one and a half times as fine as the console; logos three times.
    zoom = ZOOM.copy(); zoom[np.unique(T[PART == 1])] *= 1.5
    atlas = xatlas.Atlas(); atlas.add_mesh((V * zoom[:, None]).astype(np.float32), T.astype(np.uint32), N.astype(np.float32)); co = xatlas.ChartOptions(); co.max_iterations = 4; co.max_cost = 24.0; co.normal_deviation_weight = 1.2; co.roundness_weight = 0.02; co.straightness_weight = 3.0; co.normal_seam_weight = 1.0
    po = xatlas.PackOptions(); po.resolution = size; po.padding = 5; po.bilinear = True; po.bruteForce = False
    atlas.generate(co, po); vm, T2, UV = atlas[0]; V = V[vm]; N = N[vm]; T2 = T2.astype(np.int64); part = np.zeros(len(V), int); part[T2.ravel()] = np.repeat(PART, 3)
    wide = atlas.width; tall = atlas.height; say('light', len(T2), 'triangles', len(V), 'corners', 'sheet', wide, tall, 'used %.0f%%' % (atlas.utilization * 100 if np.isscalar(atlas.utilization) else 0))
    UV = UV * np.array([1.0, 1.0])
if os.environ.get('PLAN'): np.savez(os.path.join(out, key + '_plan.npz'), UV=UV, T=T2, part=part, V=V); say('planned', atlas.chart_count, 'charts'); sys.exit()
# ---- the fine sculpture: one big list of triangles with, at every corner, its direction, colour and shine
fv = []; ft = []; fn = []; fc = []; at = 0
for i, o in fine:
    me = o.data; me.calc_loop_triangles(); m = np.array(o.matrix_world); n = len(me.loop_triangles); c = np.empty(len(me.vertices) * 3); me.vertices.foreach_get('co', c); c = c.reshape(-1, 3) @ m[:3, :3].T + m[:3, 3]
    li = np.empty(n * 3, np.int32); me.loop_triangles.foreach_get('vertices', li); lo = np.empty(n * 3, np.int32); me.loop_triangles.foreach_get('loops', lo); q = np.empty(len(me.corner_normals) * 3, np.float32); me.corner_normals.foreach_get('vector', q); q = q.reshape(-1, 3)[lo] @ m[:3, :3].T
    vn = np.zeros((len(c), 3), np.float32); vn[li] = q
    if 'Col' in me.attributes:
        a = np.empty(len(c) * 3, np.float32); me.attributes['Col'].data.foreach_get('vector', a); b = np.empty(len(c) * 3, np.float32); me.attributes['Kin'].data.foreach_get('vector', b); k = np.hstack([a.reshape(-1, 3), b.reshape(-1, 3)])
    else: k = np.repeat(np.array([[*kit.lin(kit.MATS[o['mat']][0]), *kit.shine(o['mat'])]], np.float32), len(c), 0)
    fv.append(c.astype(np.float32)); ft.append(li.reshape(-1, 3) + at); fn.append(vn); fc.append(k); at += len(c)
fv = np.concatenate(fv); ft = np.concatenate(ft).astype(np.int32); fn = np.concatenate(fn); fc = np.concatenate(fc); sc1 = rs.EmbreeScene(); m1 = TriangleMesh(sc1, fv, ft); sc1.run(np.zeros((1, 3), np.float32), np.ones((1, 3), np.float32)); say('fine', len(ft), 'triangles')
# ---- where every dot of the sheet lies on the light mesh
def spread(W, H, dx_=0.0, dy_=0.0):
    P = np.zeros((H, W, 3), np.float32); M = np.zeros((H, W, 3), np.float32); own = np.full((H, W), -1, np.int16); U = UV * [W, H] - 0.5 - [dx_, dy_]
    for s, (a, b, c) in enumerate(T2):
        p = U[[a, b, c]]; x0, y0 = np.floor(p.min(0)).astype(int) - 2; x1, y1 = np.ceil(p.max(0)).astype(int) + 3; x0 = max(x0, 0); y0 = max(y0, 0); x1 = min(x1, W); y1 = min(y1, H)
        m = p[1:] - p[0]; e = m[0, 0] * m[1, 1] - m[1, 0] * m[0, 1]
        if abs(e) < 1e-9: continue
        X, Y = np.meshgrid(np.arange(x0, x1), np.arange(y0, y1)); dx = X - p[0, 0]; dy = Y - p[0, 1]; u = (dx * m[1, 1] - dy * m[1, 0]) / e; v = (-dx * m[0, 1] + dy * m[0, 0]) / e
        q = (u >= -1e-4) & (v >= -1e-4) & (u + v <= 1 + 1e-4); far = ~q & (own[y0:y1, x0:x1] < 0)
        # The edge a few dots on, so nothing foreign bleeds in.
        uu = np.clip(u, 0, 1); vv = np.clip(v, 0, 1); k = np.maximum(uu + vv, 1); uu = uu / k; vv = vv / k; near = far & (np.hypot((u - uu) * np.hypot(*m[0]), (v - vv) * np.hypot(*m[1])) < 2.6)
        for g, o in ((near, -1), (q, part[a])):
            if g.any(): w = np.stack([1 - uu - vv, uu, vv], -1)[g]; P[y0:y1, x0:x1][g] = w @ V[[a, b, c]]; M[y0:y1, x0:x1][g] = w @ N[[a, b, c]]; own[y0:y1, x0:x1][g] = o
    return P, M
TREE = None
def look(P, M):
    """From the light mesh straight onto the fine one: place, direction, colour and shine there."""
    k = np.linalg.norm(M, axis=-1) > 0.1; n = M[k]; n = n / np.linalg.norm(n, axis=1)[:, None]; p = P[k]; out_ = 1.3; r = sc1.run((p + n * out_).astype(np.float32), -n.astype(np.float32), dists=None, output=1); hit = (r['primID'] >= 0) & (r['tfar'] < 4.5); i = np.where(hit, r['primID'], 0); u = r['u'][:, None]; v = r['v'][:, None]; t = ft[i]
    lost = np.nonzero(~hit)[0]                                          # (what the look straight down missed takes the nearest dot of the sculpture that faces the same way)
    if len(lost):
        global TREE
        if TREE is None: TREE = cKDTree(fv)
        d, j = TREE.query(p[lost], k=10, workers=4); w = (fn[j] * n[lost][:, None]).sum(-1) > 0.2; d = np.where(w, d, 1e3); a_ = d.argmin(1); near = d[np.arange(len(lost)), a_] < 9; lost = lost[near]; j = j[np.arange(len(j)), a_][near]
        print(key, 'missed %.2f%%, still %.2f%%' % (100 * (~hit).mean(), 100 * ((~hit).sum() - len(lost)) / len(hit)), flush=True)
    def mix(a): return a[t[:, 0]] * (1 - u - v) + a[t[:, 1]] * u + a[t[:, 2]] * v
    nn = mix(fn); nn /= np.maximum(np.linalg.norm(nn, axis=1), 1e-6)[:, None]; bad = ~hit | ((nn * n).sum(1) < -0.2); nn[bad] = n[bad]; q = np.where(hit[:, None], p + n * (out_ - r['tfar'][:, None]), p); col = np.where(hit[:, None], mix(fc), 0.02)
    if len(lost): nn[lost] = fn[j] / np.maximum(np.linalg.norm(fn[j], axis=1), 1e-6)[:, None]; col[lost] = fc[j]; q[lost] = fv[j]
    return k, q.astype(np.float32), nn.astype(np.float32), col.astype(np.float32), n.astype(np.float32)
P, M = spread(wide, tall); known, q, n, c, flatn = look(P, M); say('looked', known.sum())
def full(v): a = np.zeros((tall, wide, v.shape[1]), np.float32); a[known] = v; return a
nor = full(n); own_ = full(c); flat = full(flatn)
# (Every dot is the mean of four looks within it: a seam or a letter thinner than a dot stays an even line instead of a row of dashes.)
sum_ = np.zeros((tall, wide, 9), np.float32); many = np.zeros((tall, wide, 1), np.float32)
for dx_, dy_ in ((-0.25, -0.125), (0.125, -0.25), (0.25, 0.125), (-0.125, 0.25)):
    k4, _, n4, c4, _ = look(*spread(wide, tall, dx_, dy_)); sum_[k4] += np.hstack([n4, c4]); many[k4] += 1
k4 = known & (many[..., 0] > 0); sum_ /= np.maximum(many, 1); own_[k4] = sum_[k4][:, 3:]; l_ = np.linalg.norm(sum_[..., :3], axis=-1); k4 &= l_ > 0.2; nor[k4] = sum_[k4][:, :3] / l_[k4][:, None]; del sum_, many; say('four looks')
if LOOK: np.savez(os.path.join(out, key + '_look.npz'), base=own_[..., :3], kind=own_[..., 3:6]); say('painted', LOOK); sys.exit()
# ---- the light, at half the fineness: open sky (brighter above), one large warm lamp, and a little light thrown back by what stands in the way
# (Four looks here as well, a quarter of the rays each: the light in a groove thinner than such a dot is the mean of it, not a row of dashes.)
hw = wide // 2; hh = tall // 2; LOOKS = [look(*spread(hw, hh, a_, b_))[:3] for a_, b_ in ((-0.25, -0.125), (0.125, -0.25), (0.25, 0.125), (-0.125, 0.25))]; ends = np.cumsum([0] + [len(l[1]) for l in LOOKS]); q2 = np.concatenate([l[1] for l in LOOKS]); n2 = np.concatenate([l[2] for l in LOOKS])
RAYS = int(os.environ.get('RAYS', 96)) // 4; LAMP = 6; rng = np.random.default_rng(4)
def sky(d): z = d[..., 2]; return 0.46 + 0.42 * np.clip(z, -0.2, 1) + 0.10 * np.clip(-d[..., 0], 0, 1)
def table(o, d):
    """Does it meet the table (z = 0)?"""
    return d[:, 2] < -1e-4
def work(j):
    a, b = j; p = q2[a:b]; n = n2[a:b]; o = (p + n * 0.05).astype(np.float32); t1, t2 = span(n); m = len(p); E = np.zeros(m, np.float32); O = np.zeros(m, np.float32); turn = rng.random(m) * 6.283; r = np.random.default_rng(a)
    for i in range(RAYS):
        u = (i + 0.5) / RAYS; s = math.sqrt(u); w = i * 2.399963 + turn; d = (t1 * (s * np.cos(w))[:, None] + t2 * (s * np.sin(w))[:, None] + n * math.sqrt(1 - u)).astype(np.float32); h = sc1.run(o, d, query='DISTANCE', dists=np.full(m, 1e6, np.float32)); free = h > 9e5; floor = free & (d[:, 2] < -1e-3); z = o[:, 2] / np.maximum(-d[:, 2], 1e-3)
        # (The table gives warm light back, less of it close to where the console stands on it.)
        E += np.where(floor, 0.16 * np.clip(z / 60, 0.15, 1), np.where(free, sky(d), 0.05)); O += np.where(free, 1.0, np.clip(h / 60, 0, 1) * 0.6)
    D = np.zeros(m, np.float32); off = np.round(p[:, 0] / 700.0) * 700.0
    for i in range(LAMP):
        a_ = (i + r.random(m)) / LAMP - 0.5; b_ = (r.random(m) + (i % 2)) / 2 - 0.5; L = np.stack([-420 + off + a_ * 620, -380 + b_ * 420, 860 - b_ * 300], 1) - p; l = np.linalg.norm(L, axis=1); L /= l[:, None]; g = (L * n).sum(1); D += np.where(g > 0, g, 0) * (sc1.run(o, L.astype(np.float32), query='OCCLUDED') < 0)
    return E / RAYS, O / RAYS, D / LAMP
if __name__ == '__main__':
    jobs = [(a, min(a + 20000, len(q2))) for a in range(0, len(q2), 20000)]
    with get_context('fork').Pool(4) as pool: res = pool.map(work, jobs, chunksize=1)
    E, O, D = (np.concatenate([r[i] for r in res]) for i in range(3)); say('lit')
    def up(v, soft):
        a = np.zeros((hh, hw), np.float32); w = np.zeros((hh, hw), np.float32)
        for (k_, _, _), b_, e_ in zip(LOOKS, ends, ends[1:]): a[k_] += v[b_:e_]; w[k_] += 1
        k2 = w > 0; a /= np.maximum(w, 1); w = k2.astype(np.float32); g = cv2.GaussianBlur(a, (0, 0), 2); f = cv2.GaussianBlur(w, (0, 0), 2); a = np.where(k2, a, g / np.maximum(f, 1e-4)); a = cv2.bilateralFilter(a.astype(np.float32), 7, soft, 2.0); return cv2.resize(a, (wide, tall), interpolation=cv2.INTER_LINEAR)
    E = up(E, 0.10); O = up(O, 0.10); D = up(D, 0.14); light = (E * 0.80)[..., None] * np.array([1.0, 0.985, 0.965]) + (D * 0.74)[..., None] * np.array([1.0, 0.965, 0.90])
    base = own_[..., :3]; kind = own_[..., 3:6]
    np.savez(os.path.join(out, key + '_raw.npz'), lit=(light * base).astype(np.float32), shade=O, nor=nor, flat=flat, kind=kind, base=base, light=light.astype(np.float32), V=V, N=N, UV=UV, T=T2, part=part, frames=np.array(frames), names=names); say('kept')
