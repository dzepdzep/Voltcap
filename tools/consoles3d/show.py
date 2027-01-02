"""show.py <model> <piece> <out prefix> [views] [width] [samples]: pictures of the master. views: name:turn:up[:far[:x:y:z]],..."""
import sys, os, time, importlib
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__)), os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')]
import kit
model, piece, out = sys.argv[1:4]; views = sys.argv[4] if len(sys.argv) > 4 else 'q:-30:28'
width = int(sys.argv[5]) if len(sys.argv) > 5 else 1000; samples = int(sys.argv[6]) if len(sys.argv) > 6 else 24
kit.clean(); m = importlib.import_module(model); t = time.time(); getattr(m, piece)()
tris = 0
for p in kit.PARTS: o = p.object(); tris += sum(len(f.vertices) - 2 for f in o.data.polygons)
print('MODEL', model, piece, len(kit.PARTS), 'parts', tris, 'triangles in %.0f s' % (time.time() - t), flush=True)
import bpy, numpy as np
bpy.context.view_layer.update()
pts = np.array([o.matrix_world @ __import__('mathutils').Vector(c) for o in bpy.context.collection.objects if o.type == 'MESH' and o.name != 'floor' for c in o.bound_box])
kit.studio((width, int(width * 0.75)), samples, floor=float(pts[:, 2].min()) - 0.1)
mid = (pts.min(0) + pts.max(0)) / 2; size = np.linalg.norm(pts.max(0) - pts.min(0))
for v in views.split(','):
    a = v.split(':'); far = size * 2.62 * (float(a[3]) if len(a) > 3 and a[3] else 1); to = [float(q) for q in a[4:7]] if len(a) > 6 else mid
    kit.shoot(f'{out}{a[0]}.png', kit.around(to, far, float(a[1]), float(a[2])), to); print('SHOT', a[0], '%.0f s' % (time.time() - t), flush=True)
