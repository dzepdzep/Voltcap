"""sets.py <blend folder> <bake folder> <assets folder> <set> ...: where each piece of a set stands on its table and how its lead runs, for the app (sets.json, metres, room's axes)."""
import sys, os, json
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__)), os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')]
import numpy as np, kit, scene
blend, bake, out = sys.argv[1:4]; f = os.path.join(out, 'sets.json'); all_ = json.load(open(f)) if os.path.exists(f) else {}
R = np.array([[1, 0, 0, 0], [0, 0, 1, 0], [0, -1, 0, 0], [0, 0, 0, 1.0]]); S = np.diag([0.001, 0.001, 0.001, 1.0])
SCREEN = {'thor': 'upper', 'flip2': 'screen', 'portal': 'glass', 'android': 'screen', 'rpc': 'screen', 'rpc4': 'screen', 'nova': 'screen', 'kpa': 'screen'}
for key in sys.argv[4:]:
    d = np.load(os.path.join(bake, key + '_raw.npz')); V = d['V']; part = d['part']; names = [str(n) for n in d['names']]; scene.stage(blend, key, light_=True); L = scene.LAST; places = []; P = []; TT = []; at = 0
    for i, n in enumerate(names):
        q = V[part == i] - [700.0 * i, 0, 0]; c = (q.max(0) + q.min(0)) / 2; c[2] = 0; T = np.eye(4); T[:3, 3] = c; m = R @ S @ L['places'][n] @ np.linalg.inv(d['frames'][i]) @ T @ np.linalg.inv(S) @ np.linalg.inv(R); places.append(m)
        w = (R[:3, :3] @ ((q - c) / 1000).T).T; P.append(w @ m[:3, :3].T + m[:3, 3]); new = np.zeros(len(V), int); new[part == i] = np.arange(len(q)) + at; at += len(q); tt = d['T']; TT.append(new[tt[part[tt[:, 0]] == i]])
    P = np.concatenate(P); TT = np.concatenate(TT); mid = (P.max(0) + P.min(0)) / 2; mid[1] = 0; e = {'pieces': names, 'size': [round(float(a), 4) for a in P.max(0) - P.min(0)], 'places': []}
    for m in places: m[:3, 3] -= mid; e['places'].append([round(float(a), 5) for a in m.T.ravel()])
    # The shadow it all throws on the table: looks upwards from every dot of it, as a small picture of its own.
    from embreex import rtcore_scene as rs; from embreex.mesh_construction import TriangleMesh; from PIL import Image; from scipy import ndimage
    Q = P - mid; sc = rs.EmbreeScene(); keep = TriangleMesh(sc, Q.astype(np.float32), TT.astype(np.int32)); w_ = max(e['size'][0], e['size'][2]) + 0.16; n = 160; g = (np.arange(n) + 0.5) / n * w_ - w_ / 2; X, Z = np.meshgrid(g, g); O = np.stack([X.ravel(), np.full(n * n, 0.0006), Z.ravel()], 1).astype(np.float32); A = np.zeros(n * n); rg = np.random.default_rng(1); K = 160
    for i in range(K):
        u = (i + 0.5) / K; r = np.sqrt(u); a = i * 2.399963 + rg.random(n * n) * 0.4; A += sc.run(O, np.stack([r * np.cos(a), np.full(n * n, np.sqrt(1 - u)), r * np.sin(a)], 1).astype(np.float32), dists=np.full(n * n, 0.6, np.float32), query='OCCLUDED') >= 0
    B = np.zeros(n * n)
    for i in range(24):
        to = np.array([-0.42 + ((i % 6 + 0.5) / 6 - 0.5) * 0.62, 0.86 - ((i // 6 + 0.5) / 4 - 0.5) * 0.3, 0.38 - ((i // 6 + 0.5) / 4 - 0.5) * 0.42]) - O; B += sc.run(O, to.astype(np.float32), dists=np.ones(n * n, np.float32), query='OCCLUDED') >= 0
    sh = 1 - (1 - A / K) ** 1.15 * (1 - 0.42 * B / 24); sh = ndimage.gaussian_filter(sh.reshape(n, n), 0.8); fade = np.clip((w_ / 2 - np.maximum(np.abs(X), np.abs(Z))) / 0.05, 0, 1); im = np.zeros((n, n, 4), np.uint8); im[..., 3] = np.clip(sh * fade * 235, 0, 255); Image.fromarray(im).save(os.path.join(out, key + '_s.webp'), lossless=True, exact=True); e['shadow'] = round(float(w_), 4)
    if L['wire']: p, r, mt = L['wire']; w = (R[:3, :3] @ (np.asarray(p) / 1000).T).T - mid; e['wire'] = [round(float(a), 4) for a in w.ravel()]; e['thick'] = r / 1000; e['colour'] = kit.MATS[mt][0]
    # A handheld's screen, in its first piece's own metres: middle, right, up, width, height. (The museum shows Voltcap on it, and you go back through it.)
    if key in SCREEN:
        r = scene.load(blend, names[0], True, 'screen'); o = next(o for o in r.children if o.name.split('.')[0].endswith('_' + SCREEN[key])); q = np.empty(len(o.data.vertices) * 3); o.data.vertices.foreach_get('co', q)
        q = (d['frames'][0] @ np.array(o.matrix_basis) @ np.c_[q.reshape(-1, 3), np.ones(len(q) // 3)].T).T[:, :3]; own = V[part == 0]; c = (own.max(0) + own.min(0)) / 2; c[2] = 0; q = (R[:3, :3] @ ((q - c) / 1000).T).T
        n = np.linalg.svd(q - q.mean(0), full_matrices=False)[2][2]; n = n * np.sign(n[1] * 0.5 + n[2]); right = np.array([1.0, 0, 0]); up = np.cross(n, right); a, b, out_ = q @ right, q @ up, q @ n
        m = right * (a.max() + a.min()) / 2 + up * (b.max() + b.min()) / 2 + n * out_.max(); e['screen'] = [round(float(x), 5) for x in (*m, *right, *up, np.ptp(a), np.ptp(b))]; print(key, 'screen', e['screen'])
    looks = sorted(x[len(key) + 1:-7] for x in os.listdir(out) if x.startswith(key + '_') and x.endswith('_a.webp') and x != key + '_a.webp' and not os.path.exists(os.path.join(out, x[:-7] + '.vcm')))       # (ps3_slim is a console, no colour of ps3)
    if looks: e['looks'] = looks
    all_[key] = e; print(key, e['size'], len(names), 'pieces', 'wired' if 'wire' in e else '')
import fcntl
with open(os.path.join(bake, 'sets.lock'), 'w') as lock:                # (two of these may run side by side: each puts in its own sets only)
    fcntl.flock(lock, fcntl.LOCK_EX); now = json.load(open(f)) if os.path.exists(f) else {}; now.update({k: all_[k] for k in sys.argv[4:]}); json.dump(now, open(f, 'w'), separators=(',', ':'))
