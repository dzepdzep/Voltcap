"""quick.py <out.png> <model:piece[,piece...]> <views> [width] [columns]: fast pictures of the sculpture on one sheet (rays straight at it, no Cycles), to compare with the photographs.
views: turn:up[:zoom[:x:y:z]],... STEP=1.6 builds it coarser."""
import sys, os, time, importlib, math
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__)), os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')]
import numpy as np, bpy, kit
from PIL import Image
from embreex import rtcore_scene as rs
from embreex.mesh_construction import TriangleMesh
from multiprocessing import get_context
out, what, views = sys.argv[1:4]; W = int(sys.argv[4]) if len(sys.argv) > 4 else 800; cols = int(sys.argv[5]) if len(sys.argv) > 5 else 2; H = int(W * 0.72); t0 = time.time()
kit.clean(); model, pieces = what.split(':'); m = importlib.import_module(model); kit.PARTS.clear()
for p in pieces.split(','): getattr(m, p)()
made = kit.finish(); bpy.context.view_layer.update(); V = []; T = []; N = []; C = []; at = 0
for o in made:
    me = o.data; me.calc_loop_triangles(); w = np.array(o.matrix_world); n = len(me.loop_triangles); c = np.empty(len(me.vertices) * 3); me.vertices.foreach_get('co', c); c = c.reshape(-1, 3) @ w[:3, :3].T + w[:3, 3]
    li = np.empty(n * 3, np.int32); me.loop_triangles.foreach_get('vertices', li); lo = np.empty(n * 3, np.int32); me.loop_triangles.foreach_get('loops', lo); q = np.empty(len(me.corner_normals) * 3, np.float32); me.corner_normals.foreach_get('vector', q); q = q.reshape(-1, 3)[lo] @ w[:3, :3].T
    if 'Col' in me.attributes:
        a = np.empty(len(c) * 3, np.float32); me.attributes['Col'].data.foreach_get('vector', a); b = np.empty(len(c) * 3, np.float32); me.attributes['Kin'].data.foreach_get('vector', b); k = np.hstack([a.reshape(-1, 3), b.reshape(-1, 3)])
    else: k = np.repeat(np.array([[*kit.lin(kit.MATS[o['mat']][0]), *kit.shine(o['mat'])]], np.float32), len(c), 0)
    V.append(c); T.append(li.reshape(-1, 3) + at); N.append(q.reshape(-1, 3, 3)); C.append(k); at += len(c)
V = np.concatenate(V).astype(np.float32); T = np.concatenate(T).astype(np.int32); N = np.concatenate(N); C = np.concatenate(C).astype(np.float32); lo = V.min(0); hi = V.max(0); print('MODEL', what, len(made), 'pieces', len(T), 'triangles', 'size', np.round(hi - lo, 1), '%.0f s' % (time.time() - t0), flush=True)
z0 = float(lo[2]) - 0.05 - (5000 if ':-' in views else 0); big = 4000.0; sc = rs.EmbreeScene(); a1 = TriangleMesh(sc, V, T); a2 = TriangleMesh(sc, np.array([[-big, -big, z0], [big, -big, z0], [big, big, z0], [-big, big, z0]], np.float32), np.array([[0, 1, 2], [0, 2, 3]], np.int32)); sc.run(np.zeros((1, 3), np.float32), np.ones((1, 3), np.float32))
mid = (lo + hi) / 2; size = float(np.linalg.norm(hi - lo)); s_ = size / 420.0
def span(n): t = np.cross(n, np.where(np.abs(n[:, :1]) < 0.8, [[1.0, 0, 0]], [[0, 1.0, 0]])); t /= np.linalg.norm(t, axis=1)[:, None]; return t, np.cross(n, t)
def sky(d): return 0.5 + 0.45 * np.clip(d[:, 2], -0.3, 1)
def strip(j):
    v, y0, y1 = j; a = views.split(',')[v].split(':'); turn = math.radians(float(a[0])); up = math.radians(float(a[1])); zoom = float(a[2]) if len(a) > 2 and a[2] else 1.0; to = np.array([float(q) for q in a[3:6]]) if len(a) > 5 else mid; rg = np.random.default_rng(y0 + v * 999)
    d = np.array([math.sin(turn) * math.cos(up), -math.cos(turn) * math.cos(up), math.sin(up)]); eye = to + d * size * 2.6; f = -d; r = np.cross(f, [0, 0, 1.0]); r /= np.linalg.norm(r); u = np.cross(r, f); h = 0.205 / zoom * 1.15
    Y, X = np.meshgrid(np.arange(y0, y1), np.arange(W), indexing='ij'); px = (X.ravel() + 0.5 - W / 2) / (W / 2) * h; py = (H / 2 - Y.ravel() - 0.5) / (W / 2) * h; D = (f + px[:, None] * r + py[:, None] * u); D /= np.linalg.norm(D, axis=1)[:, None]; n = len(D); O = np.repeat(eye[None], n, 0).astype(np.float32); q = sc.run(O, D.astype(np.float32).copy(), output=1); hit = q['primID'] >= 0; own = hit & (q['geomID'] == 0); i = np.where(own, q['primID'], 0); b1 = q['u'][:, None]; b2 = q['v'][:, None]
    P = O + D * np.where(hit, q['tfar'], 1e4)[:, None]; nn = N[i, 0] * (1 - b1 - b2) + N[i, 1] * b1 + N[i, 2] * b2; nn /= np.maximum(np.linalg.norm(nn, axis=1), 1e-6)[:, None]; c = C[T[i, 0]] * (1 - b1 - b2) + C[T[i, 1]] * b1 + C[T[i, 2]] * b2; nn[~own] = [0, 0, 1]; c[~own] = [0.42, 0.42, 0.43, 0.2, 0, 0]
    bad = (nn * D).sum(1) > 0; nn[bad] -= 2 * D[bad] * (nn[bad] * D[bad]).sum(1)[:, None] * 0.5; t1, t2 = span(nn); o = (P + nn * 0.05 * max(s_, 0.3)).astype(np.float32); E = np.zeros(n); K = 20; w = rg.random(n) * 6.283
    for k in range(K): g = (k + rg.random(n)) / K; rr = np.sqrt(g); a_ = k * 2.399963 + w; dd = t1 * (rr * np.cos(a_))[:, None] + t2 * (rr * np.sin(a_))[:, None] + nn * np.sqrt(1 - g)[:, None]; occ = sc.run(o, dd.astype(np.float32), dists=np.full(n, 600 * s_, np.float32), query='OCCLUDED') >= 0; E += np.where(occ, 0.06, sky(dd))
    L0 = np.zeros(n)
    for k in range(5): L = mid + np.array([-420 + (rg.random(n) - 0.5) * 420, -380 + (rg.random(n) - 0.5) * 300, 860 + (rg.random(n) - 0.5) * 200]).T * s_ - P; L /= np.linalg.norm(L, axis=1)[:, None]; L0 += np.clip((L * nn).sum(1), 0, 1) * (sc.run(o, L.astype(np.float32), query='OCCLUDED') < 0)
    R = D - 2 * (D * nn).sum(1)[:, None] * nn; gl = c[:, 3]; soft = 0.06 + (1 - gl) * 1.0; L = np.array([-0.413, -0.373, 0.831]); u1 = np.array([0.67, -0.742, 0]); u2 = np.cross(L, u1); dl = np.maximum((R * L).sum(1), 0.02); pa = np.abs((R * u1).sum(1)) / dl; pb = np.abs((R * u2).sum(1)) / dl
    def ss(a, e0, e1): x = np.clip((a - e0) / (e1 - e0), 0, 1); return x * x * (3 - 2 * x)
    lamp = 5.0 * ss(pa, 0.44 + soft, 0.44 - soft) * ss(pb, 0.34 + soft, 0.34 - soft) * (dl > 0.021); env = np.where(R[:, 2] > 0, 0.28 + 0.1 * R[:, 2], 0.2); nv = np.clip(-(D * nn).sum(1), 0.03, 1); f0 = np.where(c[:, 4] > 0.5, 0.65, 0.045); fr = f0 + (1 - f0) * (1 - nv) ** 5 * gl; ao = E / K / 0.7
    col = c[:, :3] * (1 - c[:, 4:5]) * (E / K * 0.85 + L0 / 5 * 0.75)[:, None] + c[:, :3] * c[:, 4:5] * 0.35 * ao[:, None] + ((env + lamp) * fr * gl * gl * np.clip(ao, 0, 1))[:, None] * np.where(c[:, 4:5] > 0.5, np.maximum(c[:, :3], 0.3), 1) + c[:, :3] * c[:, 5:6] * 0.6
    col[~hit] = 0.3; return v, y0, (np.sqrt(np.clip(col, 0, 1)) * 255).astype(np.uint8).reshape(y1 - y0, W, 3)
if __name__ == '__main__':
    n = len(views.split(',')); rows = (n + cols - 1) // cols; im = np.zeros((H * rows, W * cols, 3), np.uint8)
    with get_context('fork').Pool(4) as pool:
        for v, y, a in pool.imap_unordered(strip, [(v, y, min(y + 60, H)) for v in range(n) for y in range(0, H, 60)]): im[v // cols * H + y:v // cols * H + y + a.shape[0], v % cols * W:(v % cols + 1) * W] = a
    Image.fromarray(im).save(out); print('drawn %.0f s' % (time.time() - t0))
