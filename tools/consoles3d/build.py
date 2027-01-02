"""build.py <folder> model:piece ...: sculpts each piece once and keeps it as <model>_<piece>.blend (the fine master, editable) and as <model>_<piece>_light.blend (the
handheld version: fewer triangles, normals taken from the sculpture itself)."""
import sys, os, time, importlib, json
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__)), os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')]
import kit, bpy
out = sys.argv[1]; os.makedirs(out, exist_ok=True)
only = os.environ.get('ONLY')                  # light: only the handheld's version again; master: only the fine one (for a colour)
for what in sys.argv[2:]:
    model, piece = what.split(':'); t = time.time(); kit.clean(); m = importlib.import_module(model); f = getattr(m, piece)
    if kit.LOOK and kit.LOOK not in getattr(m, 'LOOKS', {}) and piece != 'stand': raise SystemExit(f'{model}: no colour {kit.LOOK}')
    more = {'cable': False} if 'cable' in f.__code__.co_varnames else {}
    for light in ((True,) if only == 'light' else (False,) if only == 'master' else (False, True)):
        kit.clean(); kit.MODE['plain'] = light; f(**more); n = 0
        made = kit.finish(light); n = sum(len(q.vertices) - 2 for o in made for q in o.data.polygons)
        bpy.ops.wm.save_as_mainfile(filepath=os.path.join(out, f'{model}_{piece}{"_light" if light else ""}.blend'), compress=True)
        print(what, 'light' if light else 'master', len(kit.PARTS), 'parts', n, 'triangles %.0f s' % (time.time() - t), flush=True)
