"""bent.py <folder of a set> model:piece ...: does the handheld version still have its shape? For every part: how much of its surface lies further from the sculpture than it may."""
import sys, os, importlib
import numpy as np
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__)), os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')]
import kit, bpy
for what in sys.argv[2:]:
    model, piece = what.split(':'); blend = os.path.join(sys.argv[1], f'{model}_{piece}_light.blend')
    if not os.path.exists(blend) or os.path.getsize(blend) == 0: print('no file', blend); continue
    kit.clean(); kit.MODE['plain'] = True; f = getattr(importlib.import_module(model), piece); f(**({'cable': False} if 'cable' in f.__code__.co_varnames else {})); parts = sorted(kit.PARTS, key=lambda q: hasattr(q, 'late'))
    with bpy.data.libraries.load(blend) as (a, b): b.objects = list(a.objects)
    for o in b.objects:
        if o is None or o.type != 'MESH' or not o.name[:2].isdigit(): continue
        p = parts[int(o.name.split('_')[0])]
        if not isinstance(p, kit.Part): continue
        co = np.empty(len(o.data.vertices) * 3); o.data.vertices.foreach_get('co', co); co = co.reshape(-1, 3); size = float(np.linalg.norm(co.max(0) - co.min(0))); tol = min(max(size * 0.006, 0.1), 0.35); far = p.off(o.data, tol * 1.5)
        if far > 0.05: print(f'BENT {what} {o.name} {size:.0f} mm, {len(o.data.polygons)} triangles (may have {p.light}): {far:.0%} of it', flush=True)
