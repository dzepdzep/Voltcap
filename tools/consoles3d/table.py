"""table.py <assets folder>: the table's oiled wood as a picture for the app (1.2 x 0.6 m, 1024 x 512), the same wood as in scene.py."""
import sys, os
sys.path[:0] = [os.path.dirname(os.path.abspath(__file__))]
import bpy, kit, scene
from PIL import Image
kit.clean(); m = scene.wood(); t = m.node_tree; b = next(n for n in t.nodes if n.type == 'BSDF_PRINCIPLED'); e = t.nodes.new('ShaderNodeEmission'); t.links.new(b.inputs['Base Color'].links[0].from_socket, e.inputs[0])
t.links.new(e.outputs[0], next(n for n in t.nodes if n.type == 'OUTPUT_MATERIAL').inputs[0]); me = bpy.data.meshes.new('t'); me.from_pydata([(-600, -300, 0), (600, -300, 0), (600, 300, 0), (-600, 300, 0)], [], [(0, 1, 2, 3)]); me.materials.append(m)
bpy.context.collection.objects.link(bpy.data.objects.new('t', me)); s = bpy.context.scene; s.render.engine = 'CYCLES'; s.cycles.samples = 16; s.cycles.use_denoising = False; s.render.resolution_x = 1024; s.render.resolution_y = 512; s.render.resolution_percentage = 100
s.view_settings.view_transform = 'Standard'; s.view_settings.look = 'None'; s.view_settings.exposure = 0; c = bpy.data.cameras.new('c'); c.type = 'ORTHO'; c.ortho_scale = 1200; c.clip_end = 5000; o = bpy.data.objects.new('c', c); o.location = (0, 0, 1000); bpy.context.collection.objects.link(o); s.camera = o
p = os.path.join(sys.argv[1], 'table.png'); s.render.image_settings.file_format = 'PNG'; s.render.filepath = p; bpy.ops.render.render(write_still=True); Image.open(p).convert('RGB').save(p[:-4] + '.webp', quality=88, method=6); os.remove(p)
