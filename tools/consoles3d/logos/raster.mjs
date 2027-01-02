// node raster.mjs <out folder> name=path.svg ... : vector logos as large transparent pictures (longest side 1600) for kit.art()
import { createRequire } from 'module'; import fs from 'fs'; import path from 'path'
const { chromium } = createRequire('/opt/node22/lib/node_modules/x.js')('playwright'); const out = process.argv[2]; fs.mkdirSync(out, { recursive: true })
const b = await chromium.launch(); const p = await b.newPage({ viewport: { width: 1700, height: 1700 } })
for (const a of process.argv.slice(3)) { const [n, f] = a.split('='); const svg = fs.readFileSync(f, 'utf8'); const url = 'data:image/svg+xml;base64,' + Buffer.from(svg).toString('base64')
  await p.setContent(`<body style="margin:0;background:transparent"><img id=i src="${url}"></body>`); const s = await p.evaluate(async () => { const i = document.getElementById('i'); await i.decode(); const w = i.naturalWidth || 300, h = i.naturalHeight || 150, k = 1600 / Math.max(w, h); i.style.width = w * k + 'px'; i.style.height = h * k + 'px'; return [w * k, h * k] })
  await p.locator('#i').screenshot({ path: path.join(out, n + '.png'), omitBackground: true }) }
await b.close()
