"""bake.py <blend folder> <out folder> <set> console [controller] [size]: the handheld's model of one set. The light meshes get one shared picture sheet (xatlas), then the fine
sculpture is baked onto them: colour with soft room light and contact shadow + shine (sheet a), what the surface does between the corners + shade (sheet b)."""
import sys, os, time, json, struct, math
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__)), os.path.join(os.path.dirname(os.path.abspath(__file__)), 'models')]
import numpy as np, bpy, xatlas, kit, scene
from PIL import Image
folder, out, key = sys.argv[1:4]; names = [a for a in sys.argv[4:] if '_' in a]; size = int(next((a for a in sys.argv[4:] if a.isdigit()), 2048)); t0 = time.time()
SAMPLES = int(os.environ.get('SAMPLES', 48)); os.makedirs(out, exist_ok=True)
def say(*a): print(key, *a, '%.0f s' % (time.time() - t0), flush=True)
import importlib
for m in ('ps5', 'dualsense', 'ps3', 'dualshock3', 'xbox', 'duke', 'dreamcast', 'psp', 'series_s'): importlib.import_module(m)
kit.clean(); fine = []; light = []; frames = []
for i, n in enumerate(names):
    off = np.array([700.0 * i, 0, 0])                                  # each piece bakes on its own spot of an empty table
    for l, keep in ((False, fine), (True, light)):
        r = scene.load(folder, n, l, n + ('_l' if l else '_m')); base = scene.rest(r) if '_pad' in n and n != 'psp_pad' else np.eye(4)
        if base[2, 3] == 0: base = base.copy(); base[2, 3] = -scene.points(r)[:, 2].min() + (40 if n == 'psp_pad' else 0)
        if l: base = frames[i]                                        # the same place as the fine one
        else: frames.append(base)
        w = base.copy(); w[:3, 3] += off; r.matrix_world = kit.bpy.data.objects[r.name].matrix_world.__class__(w.tolist()); keep += [(i, o) for o in r.children]
bpy.context.view_layer.update()
# One mesh out of all light ones, in world millimetres.
V = []; N = []; T = []; PART = []; at = 0
for i, o in light:
    me = o.data; me.calc_loop_triangles(); m = np.array(o.matrix_world); n = len(me.loop_triangles)
    co = np.empty(len(me.vertices) * 3); me.vertices.foreach_get('co', co); co = co.reshape(-1, 3) @ m[:3, :3].T + m[:3, 3]
    li = np.empty(n * 3, np.int32); me.loop_triangles.foreach_get('vertices', li); cn = np.empty(len(me.loops) * 3); me.corner_normals.foreach_get('vector', cn); cn = cn.reshape(-1, 3)
    lo = np.empty(n * 3, np.int32); me.loop_triangles.foreach_get('loops', lo); vn = np.zeros((len(co), 3)); vn[li] = cn[lo]; vn = vn @ m[:3, :3].T
    V.append(co); N.append(vn); T.append(li.reshape(-1, 3) + at); PART += [i] * n; at += len(co)
V = np.concatenate(V); N = np.concatenate(N); T = np.concatenate(T); PART = np.array(PART); N /= np.maximum(np.linalg.norm(N, axis=1), 1e-9)[:, None]
a = np.linalg.norm(np.cross(V[T[:, 1]] - V[T[:, 0]], V[T[:, 2]] - V[T[:, 0]]), axis=1) > 1e-7; T = T[a]; PART = PART[a]
atlas = xatlas.Atlas(); atlas.add_mesh(V.astype(np.float32), T.astype(np.uint32), N.astype(np.float32)); co = xatlas.ChartOptions(); co.max_iterations = 2; co.max_cost = 4.0; po = xatlas.PackOptions(); po.resolution = size; po.padding = 5; po.create_image = False; po.bruteForce = False
atlas.generate(co, po); vm, T2, UV = atlas[0]; V = V[vm]; N = N[vm]; T2 = T2.astype(np.int64); part = np.zeros(len(V), int); part[T2.ravel()] = np.repeat(PART, 3)
wide = atlas.width; tall = atlas.height; say('light', len(T2), 'triangles', len(V), 'corners', 'sheet', wide, tall, 'used %.0f%%' % (atlas.utilization * 100 if np.isscalar(atlas.utilization) else 0))
UV = UV * np.array([1.0, 1.0])
me = bpy.data.meshes.new('low'); me.from_pydata(V.tolist(), [], T2.tolist()); uv = me.uv_layers.new(name='uv'); uv.data.foreach_set('uv', UV[T2.ravel()].astype(np.float32).ravel()); me.shade_smooth(); me.normals_split_custom_set_from_vertices(N.tolist())
low = bpy.data.objects.new('low', me); bpy.context.collection.objects.link(low)
for _, o in light: bpy.data.objects.remove(o)
# The light: a soft ceiling, a little warmth from the left, and the table below for the contact shadow.
kit.studio((64, 64), SAMPLES, floor=None, strength=0.0); sc = bpy.context.scene
for o in [o for o in bpy.data.objects if o.type == 'LIGHT']: bpy.data.objects.remove(o)
w = sc.world.node_tree.nodes['Background']; w.inputs[0].default_value = (1, 0.97, 0.93, 1); w.inputs[1].default_value = 0.62
def lamp(at, to, a, b, watts, tint):
    l = bpy.data.lights.new('l', 'AREA'); l.shape = 'RECTANGLE'; l.size = a; l.size_y = b; l.energy = watts * 1e6; l.color = tint; o = bpy.data.objects.new('l', l); bpy.context.collection.objects.link(o); o.location = at; o.rotation_euler = (scene.V(to) - scene.V(at)).to_track_quat('-Z', 'Y').to_euler()
for i in range(len(names)): lamp((-520 + 700 * i, -420, 980), (700 * i, 0, 60), 900, 700, 12, (1, 0.96, 0.9))
kit.mat('bench', '#6b4c33', 0.9); scene.block('bench', (-500, -500, -20), (700 * len(names), 500, 0), kit.material('bench'), 2)
mt = bpy.data.materials.new('low'); mt.use_nodes = True; me.materials.append(mt); nt = mt.node_tree; node = nt.nodes.new('ShaderNodeTexImage'); nt.nodes.active = node
bk = sc.render.bake; bk.use_selected_to_active = True; bk.margin = 6; bk.margin_type = 'EXTEND'; bk.use_clear = True; bk.cage_extrusion = 1.3; bk.max_ray_distance = 4.5
def bake(kind, name, fill=(0, 0, 0, 0), **k):
    im = bpy.data.images.new(name, wide, tall, alpha=True, float_buffer=True, is_data=True); im.generated_color = fill; node.image = im
    bpy.ops.object.select_all(action='DESELECT')
    for _, o in fine: o.select_set(True)
    low.select_set(True); bpy.context.view_layer.objects.active = low; bpy.ops.object.bake(type=kind, **k); p = np.empty(wide * tall * 4, np.float32); im.pixels.foreach_get(p); say('baked', name); return p.reshape(tall, wide, 4)
bk.use_pass_direct = True; bk.use_pass_indirect = True; bk.use_pass_color = True; lit = bake('DIFFUSE', 'lit')
sc.cycles.samples = 16; shade = bake('AO', 'shade')[..., 0]; sc.cycles.samples = 1; nor = bake('NORMAL', 'normal', normal_space='OBJECT')[..., :3] * 2 - 1
# Shine, glow and metal, as plain colours.
for m in bpy.data.materials:
    if m.name not in kit.MATS or m.name == 'bench': continue
    c, rough, grain, coat, metal, glow, clear = kit.MATS[m.name]; gloss = max(1 - rough, 0.93 * min(1, coat * 1.3) if coat else 0); n = m.node_tree; out_ = next(q for q in n.nodes if q.type == 'OUTPUT_MATERIAL'); e = n.nodes.new('ShaderNodeEmission'); e.inputs[0].default_value = (gloss, metal, min(glow, 4) / 4, 1); n.links.new(e.outputs[0], out_.inputs[0])
kind = bake('EMIT', 'kind'); col = {m: kit.lin(v[0]) for m, v in kit.MATS.items()}
for m in bpy.data.materials:
    if m.name in kit.MATS and m.name != 'bench':
        n = m.node_tree; e = next(q for q in n.nodes if q.type == 'EMISSION'); e.inputs[0].default_value = (*kit.lin(kit.MATS[m.name][0]), 1)
base = bake('EMIT', 'base'); hit = lit[..., 3:4] > 0.5
np.savez(os.path.join(out, key + '_raw.npz'), lit=lit, shade=shade, nor=nor, kind=kind, base=base, V=V, N=N, UV=UV, T=T2, part=part, frames=np.array(frames), names=names); say('kept')
