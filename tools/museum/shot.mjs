// Pictures of the museum without a handheld (CLOUD RENDER, never hardware evidence): draws what MuseumShot911RoboTest wrote with the app's own
// shader text in a browser. 1: VOLTCAP_MUSEUM=1 gradle ... --tests '*MuseumShot911*'   2: node tools/museum/shot.mjs app/build/museum911/MIDNIGHT_full [view,...] [height]
import { createRequire } from 'module'; import fs from 'fs'; import path from 'path'; import http from 'http'
const { chromium } = createRequire('/opt/node22/lib/node_modules/x.js')('playwright')
const dir = path.resolve(process.argv[2]), only = process.argv[3]?.split(',').filter(Boolean), H = +(process.argv[4] || 540)
const server = http.createServer((q, r) => { const f = path.join(dir, path.basename(decodeURIComponent(q.url))); if (q.url === '/') { r.setHeader('content-type', 'text/html'); return r.end('<body style="margin:0"><canvas id=c></canvas>') } fs.existsSync(f) ? r.end(fs.readFileSync(f)) : (r.statusCode = 404, r.end()) }).listen(0)
const b = await chromium.launch({ args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist'] })
const p = await b.newPage(); p.on('console', m => console.log(m.text())); p.on('pageerror', e => console.log('ERR', e.message))
await p.goto(`http://127.0.0.1:${server.address().port}/`)
const views = await p.evaluate(async only => {
  const s = window.s = await (await fetch('scene.json')).json(), c = document.getElementById('c'), g = window.g = c.getContext('webgl', { antialias: true, preserveDrawingBuffer: true })
  const an = g.getExtension('EXT_texture_filter_anisotropic')
  const prog = (v, f) => { const q = g.createProgram(); for (const [t, x] of [[g.VERTEX_SHADER, v], [g.FRAGMENT_SHADER, f]]) { const h = g.createShader(t); g.shaderSource(h, x); g.compileShader(h); if (!g.getShaderParameter(h, g.COMPILE_STATUS)) throw Error(g.getShaderInfoLog(h)); g.attachShader(q, h) } ['aAt', 'aTex', 'aTone'].forEach((n, i) => g.bindAttribLocation(q, i, n)); g.linkProgram(q); if (!g.getProgramParameter(q, g.LINK_STATUS)) throw Error(g.getProgramInfoLog(q)); return q }
  window.lit = prog(s.litV, s.litF); window.metal = prog(s.metalV, s.metalF); window.model = s.modelV && prog(s.modelV, s.modelF)
  const pic = async (f, again) => { const i = await createImageBitmap(await (await fetch(f)).blob(), { premultiplyAlpha: 'premultiply' }); const t = g.createTexture(); g.bindTexture(g.TEXTURE_2D, t); g.texImage2D(g.TEXTURE_2D, 0, g.RGBA, g.RGBA, g.UNSIGNED_BYTE, i); const two = !(i.width & i.width - 1) && !(i.height & i.height - 1); const w = again && two ? g.REPEAT : g.CLAMP_TO_EDGE; g.texParameteri(g.TEXTURE_2D, g.TEXTURE_WRAP_S, w); g.texParameteri(g.TEXTURE_2D, g.TEXTURE_WRAP_T, w); g.texParameteri(g.TEXTURE_2D, g.TEXTURE_MIN_FILTER, two ? g.LINEAR_MIPMAP_LINEAR : g.LINEAR); if (two) { g.generateMipmap(g.TEXTURE_2D); if (an && s.mirror) g.texParameterf(g.TEXTURE_2D, an.TEXTURE_MAX_ANISOTROPY_EXT, 4) } return t }
  const mesh = async m => { const v = await (await fetch(m.f + '.v')).arrayBuffer(), i = await (await fetch(m.f + '.i')).arrayBuffer(); const a = g.createBuffer(), e = g.createBuffer(); g.bindBuffer(g.ARRAY_BUFFER, a); g.bufferData(g.ARRAY_BUFFER, v, g.STATIC_DRAW); g.bindBuffer(g.ELEMENT_ARRAY_BUFFER, e); g.bufferData(g.ELEMENT_ARRAY_BUFFER, i, g.STATIC_DRAW); return { ...m, a, e, n: i.byteLength / 2 } }
  window.mats = {}; await Promise.all(Object.entries(s.mats).map(async ([k, f]) => mats[k] = await pic(f, !['glass', 'voltface', 'shade'].includes(k))))
  const need = new Set(s.views.filter(v => !only?.length || only.includes(v.name)).flatMap(v => v.rooms)) // (only what is asked for: all consoles at once are too much)
  window.rooms = await Promise.all(s.rooms.map(async (r, i) => { if (!need.has(i)) return null; const pics = {}; await Promise.all(Object.entries(r.pics).map(async ([k, f]) => pics[k] = await pic(f, false))); return { pics, meshes: await Promise.all(r.meshes.map(mesh)) } }))
  window.walker = await Promise.all(s.walker.map(mesh))
  window.times = (a, b) => Array.from({ length: 16 }, (_, i) => [0, 1, 2, 3].reduce((q, k) => q + a[k * 4 + i % 4] * b[(i >> 2) * 4 + k], 0))
  window.shot = (v, h) => {
    c.height = h; c.width = Math.round(h * v.aspect); g.viewport(0, 0, c.width, h); g.clearColor(...s.mist, 1); g.depthMask(true); g.clear(g.COLOR_BUFFER_BIT | g.DEPTH_BUFFER_BIT); g.enable(g.DEPTH_TEST); g.enable(g.CULL_FACE); g.disable(g.BLEND)
    const one = [1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1], under = [1, 0, 0, 0, 0, -1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]
    const draw = (m, r, place, floor) => { const t = r?.pics[m.tex] || mats[m.tex]; if (!t) return; if (m.place) place = times(place, m.place); const q = m.look === 'METAL' ? metal : m.look === 'MODEL' ? model : lit, u = n => g.getUniformLocation(q, n); g.useProgram(q); g.uniformMatrix4fv(u('uSee'), false, v.see); g.uniformMatrix4fv(u('uPlace'), false, place); if (q === metal) g.uniformMatrix4fv(u('uLook'), false, v.look); g.uniform3f(u('uEye'), ...v.eye); g.uniform2f(u('uFog'), ...s.fog); g.uniform1f(u('uMirror'), floor); g.uniform3f(u('uMist'), ...s.mist); g.uniform1f(u('uDim'), 1); g.uniform1i(u('uTex'), 0); if (q === model) { const k = 1 / Math.hypot(place[0], place[1], place[2]); g.uniform1i(u('uFine'), 1); g.uniformMatrix3fv(u('uTurn'), false, [0, 1, 2, 4, 5, 6, 8, 9, 10].map(i => place[i] * k)); g.activeTexture(g.TEXTURE1); g.bindTexture(g.TEXTURE_2D, r.pics[m.tex + '+']); g.activeTexture(g.TEXTURE0) } g.bindTexture(g.TEXTURE_2D, t); g.bindBuffer(g.ARRAY_BUFFER, m.a); g.bindBuffer(g.ELEMENT_ARRAY_BUFFER, m.e); [0, 1, 2].forEach(i => g.enableVertexAttribArray(i)); g.vertexAttribPointer(0, 3, g.FLOAT, false, 24, 0); g.vertexAttribPointer(1, 2, g.FLOAT, false, 24, 12); g.vertexAttribPointer(2, 4, g.UNSIGNED_BYTE, true, 24, 20); g.drawElements(g.TRIANGLES, m.n, g.UNSIGNED_SHORT, 0) }
    const all = (looks, place, floor) => v.rooms.forEach(i => rooms[i].meshes.forEach(m => looks.includes(m.look) && draw(m, rooms[i], place, floor)))
    const solid = ['SOLID', 'METAL', 'MODEL']
    if (s.mirror > 0) { g.frontFace(g.CW); all(solid, under, 0); if (v.me) walker.forEach(m => draw(m, null, times(under, v.me), 0)); g.frontFace(g.CCW); g.enable(g.BLEND); g.blendFunc(g.ONE, g.ONE_MINUS_SRC_ALPHA); all(['FLOOR'], one, s.mirror); g.disable(g.BLEND) } else all(['FLOOR'], one, 0)
    all(solid, one, 0); if (v.me) walker.forEach(m => draw(m, null, v.me, 0))
    g.enable(g.BLEND); g.blendFunc(g.ONE, g.ONE_MINUS_SRC_ALPHA); g.depthMask(false); all(['BLEND'], one, 0); g.blendFunc(g.ONE, g.ONE); all(['GLOW'], one, 0); g.depthMask(true)
    return c.toDataURL('image/png')
  }
  return s.views
}, only)
fs.mkdirSync(path.join(dir, 'shots'), { recursive: true })
for (const v of views) if (!only?.length || only.includes(v.name)) fs.writeFileSync(path.join(dir, 'shots', v.name + '.png'), Buffer.from((await p.evaluate(([v, h]) => shot(v, h), [v, H])).split(',')[1], 'base64'))
await b.close(); server.close()
