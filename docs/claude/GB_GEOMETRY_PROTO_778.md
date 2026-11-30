# Game Boy family geometry PROTOTYPE (778, branch claude/gb-geometry-proto) - CLOUD RENDER, not in the app

Owner (29 Nov): "do not leave this indefinitely blocked on a photograph ... build an isolated geometry prototype ... Check the
stepped GBA finger grip and varying side thickness. Investigate GB and GBC shells separately ... Render current versus proposed
... Do not alter the production cartridge geometry until I've reviewed the comparisons. Clearly mark any dimensions that are
estimated rather than independently verified."

## Isolation
`ui/CartProto.kt`: `CartProto.models` (779: per model - was one `on` for all) is a test-only switch - not a setting, never set by
the app. Empty, every cartridge is drawn
exactly as before (GbGeometry778Test.offIsProduction: same depth, no step, for gb / gbc_dual / gbc / gba). The renderer
(SolidPiece) only does anything new when a SolidSpec carries a `step`, which only CartProto gives.

## References used (text; no photo was downloaded or bundled)
| Source | What it says | Weight |
|---|---|---|
| [ConsoleMods: Dimensions for Game Cartridges](https://consolemods.org/wiki/Dimensions_for_Game_Cartridges) | GB 65 x 57 x 7.8; GBC 65.5 x 57 x 9 (Reddit-sourced); GBA 60 x 35 x 9 (Reddit-confirmed); notes a Color-only difference at the top corner (the power-lock notch / ridge) | measured by contributors |
| [Wikipedia: Game Boy Game Pak](https://en.wikipedia.org/wiki/Game_Boy_Game_Pak) | GBA 6-9 mm thick (body vs grip); 35 x 57 x 7.5 elsewhere | secondary |
| [iFixit: Nintendo Game Cartridge](https://www.ifixit.com/Device/Nintendo_Game_Cartridge) | GBA about 0.25 in (6.35 mm) thick | secondary |
| [GameRascal](https://www.gamerascal.co.uk/cartridgetypes.php) | GBA about 60 x 35, about 6 mm | hobby site |
| Earlier measured work in this repo | GB front (424), GB / GBC sides 7.8 mm + seam + board (468 / 469), rear photos with the ledge lines (CartBacks, 466: GB 54.5 mm, GBC 55 mm, GBA 22.5 mm from the top) | measured off photos |
| gaming.stackexchange.com/questions/261086 (owner's link) | NOT READ - fetching pages is blocked in this session and search does not index it | - |

## Proposed (prototype) per model
| Model | Current (production) | Proposed | Measured | ESTIMATED |
|---|---|---|---|---|
| gba | one 8 mm slab | 9 mm above 22.5 mm from the top, 6 mm below (the back steps in) | 9 (ConsoleMods / Wikipedia max), 6 (Wikipedia min, GameRascal, iFixit ~6.35) | the step's height (22.5 - the rear photo's ledge line) and that the step is on the back |
| gb (grey) | one 7.8 mm slab | 7.8 mm above 54.5 mm, 6.6 mm below (above the contacts the back shell stops) | 7.8 (ConsoleMods, 468) | 6.6 (7.8 minus the 1.2 mm of back shell behind the board, 469) and the line at 54.5 (CartBacks) |
| gbc_dual (black) | as gb | as gb, line at 55 | 7.8 (the Game Boy mould) | as gb |
| gbc (clear) | 7.8 slab, 65.5 tall | as gb, line at 55 | 7.8 from 468's side photos | **CONFLICT: ConsoleMods says 9 mm** - kept 7.8 until one is measured; the Color-only top corner shape (ConsoleMods' note) is NOT modelled |
Silhouettes from the front are unchanged (they are already measured: GB rectangle, GBA's 60 mm grip over the 57 mm body); the
power-lock notch stays on the GB / dual backs and off the clear pak (update 240).

## Renders (docs/qa-evidence/cloud-778-gb-proto)
- `CAMERAS_CURRENT_vs_PROPOSED.png`: gb, gbc_dual, gbc, gba at 0 / 35 / 80 / 145 / 180 degrees, the same cameras, current above,
  proposed below (each turned through the home screens' own path - PieceTurn -> PhysicalMedia -> SolidPiece).
- `SIDE_REAR_ZOOM.png`: GB and GBA at 80 and 145 degrees, 2x - the step is visible there (GBA: the thick top over the thinner body;
  GB: the back steps in above the contacts).
- `HOME_CAROUSEL_REST_AND_MOVE.png`: Green core's cartridge carousel (GBA / GB games) at rest and two frames of a move (the next
  pak coming forward, the last going back). At these angles (fronts toward you, +-30 degrees) the difference is 1-2 px.

## 779 (owner, Batch 778 review)
Owner: "Resolve GBC 7.8 vs 9 mm using independently verifiable references; check whether the values refer to different shell
variants or measurement locations ... Do not alter all Game Boy-family cartridges based on one unverified geometry assumption."

### GBC 7.8 vs 9 mm - what the references actually measure
| Reference | GB (DMG) pak | GBC (clear / Color-only) pak | Where it measures | Independent? |
|---|---|---|---|---|
| Update 468: Wikimedia Commons side photos (Mitch Mastroni, CC BY-SA 4.0), scaled by the 58 mm face width | 7.7-7.8 | 7.7-7.8 (front half 5.8 + back half 2.0) | the body's side, below the grip | yes - photographs, measurable again by anyone |
| ConsoleMods "Dimensions for Game Cartridges" | 65 x 57 x 7.8 | 65.5 x 57 x **9** (marked Reddit-sourced) | not stated | no - one contributor's caliper reading, unspecified point |
| iFixit "Nintendo Game Cartridge" (779 search) | about 9 mm (0.35 in) for the DMG pak | - | not stated | secondary; gives 9 for a pak ConsoleMods gives 7.8 |

Finding: the 9 mm and the 7.8 mm do **not** separate the Game Boy from the Game Boy Color pak - the same 9 mm appears for the
DMG pak (iFixit) that ConsoleMods measures at 7.8, and the CC BY-SA side photos show the Color pak's body at 7.8 like the
DMG's. Both paks share one mould for the body (the clear GBC pak differs at the top: the power-lock notch is replaced by a ridge -
ConsoleMods' own note, update 240). The most consistent reading is a **measurement location** difference: 7.8 mm is the body's
thickness, ~9 mm the maximum over the raised top grip ribs / ridge. **Status: HYPOTHESIS (ESTIMATED)** - no reference states
where it measured; it is settled by one caliper reading of a real pak at the body and over the grip (HARDWARE_QA_QUEUE HW-37,
owner, optional). Until then: GBC body 7.8 mm (measured), 9 mm not used anywhere.

### Per model, never all at once
`CartProto.models` takes the models one by one (GbGeometryPerModel779Test: GBA on leaves gb / gbc / gbc_dual exactly as
production; the clear dual pak is its own model). Adopting any model's step later is one reviewable change per model.

### Inspect (the game window) now draws the step too
MediaInspectView's InspectSlab (the pak lifted out and turned by hand): with a model on, the slices behind the thin part's back
plane are cut to the grip's rows, the back is drawn on two planes, and the clear pak's board lies on the thin part's back. Its
depth is the model's full thickness (CartProto.depth). Off (the app): unchanged - the old order loop became
`slabSliceOrder` (pure, tested: Batch492Test now checks the real function, not the loop's source text).
Known gap: the connector-end underside (CartUndersides) is still drawn at the full depth on a stepped pak.

### Renders (docs/qa-evidence/cloud-779-gb-proto)
- `INSPECT_<model>.png`: current above, proposed below; 55 / 90 / 125 degrees and 70 degrees from below, the game window's own
  renderer at about 3x the shelf size.
- ~~`LIFT_<model>.png`~~ (779 correction: the first lift sheets were BLANK - the piece only draws once `InspectMotion.open` runs; they are
  replaced by the genuine pickup / return sheets below).

## Not covered / open
- 778: the game window's Inspect was not reached - done in 779 (above). Shelves / carousels / stacks use SolidPiece and are covered.
- Seen exactly side-on (85-90 degrees) the renderer's side "wall" is switched off for stepped paks; tiny notches can show there.
- Nothing is hardware-checked; nothing is approved. Production geometry is untouched.
- To adopt: the owner's review of these renders, model by model; then that model's numbers move from CartProto into CartShells
  (a `step` per shell) - one reviewable change per model, with the same sheets as before / after.

## 779b - GBA model review (owner: "NOT APPROVED YET ... almost indistinguishable from production ... a thin, dark rectangular slab")
### References (photographs; none bundled in the app or the repo - linked, with their licences)
| Photo | Licence | What it shows | Used for |
|---|---|---|---|
| [Nintendo-Game-Boy-Advance-Cartridge.jpg](https://commons.wikimedia.org/wiki/File:Nintendo-Game-Boy-Advance-Cartridge.jpg) (Evan-Amos) | Public domain | front three-quarter, grey OEM shell | shoulder notch at the top corners, the arched recess with the embossed logo above the label, the side groove (seam), the side latch recess, the thinner connector end |
| [Grand_Theft_Auto_Advance_Cartridge.jpg](https://commons.wikimedia.org/wiki/File:Grand_Theft_Auto_Advance_Cartridge.jpg) | Public domain | front, near straight-on, dark shell | top : body width 0.96 (60 : 57.5 mm - production's outline agrees); the wide top's height reads 5.9-7.6 mm (perspective; production 8, ESTIMATED) |
| [Gameboy_advance_sp_cartridge.jpg](https://commons.wikimedia.org/wiki/File:Gameboy_advance_sp_cartridge.jpg) (JWolfie98) | CC BY-SA 4.0 | opened shells, the back half from inside / outside | the back steps in at ~23.3 mm of 35 from the top (CartBacks' 22.5 agrees) - the step is on the back |
No public photo found shows a true side profile (90 degrees); the side close-ups are judged against the three-quarter photo.

### Measured vs estimated (GBA)
| Value | Status | Source |
|---|---|---|
| width 60 (top) / 57.5 (body), height 35 | measured | production (ConsoleMods), GTA photo ratio 0.96 |
| full thickness 9 mm, thin part 6 mm | measured by others, not by us | ConsoleMods / Wikipedia 6-9 / iFixit 0.25 in / GameRascal ~6 |
| the step on the back at 22.5 mm from the top | measured off photos | CartBacks rear photo; JWolfie98's back shell 23.3 |
| seam 3.5 mm from the front | ESTIMATED | the side groove in the PD three-quarter photo, by eye |
| edge radius 0.5 mm | ESTIMATED | as the GB family's (side photos of the GBC pak) |
| wide top 8 mm tall | ESTIMATED | GTA photo reads 5.9-7.6 (perspective) - not changed |

### What changed in the prototype (Inspect renderer; gated, off in the app)
- The GBA gets the measured-shell side path: rounded edges (slices within 0.5 mm of a face drawn inset), the shell seam at 3.5 mm.
- Material: the stepped pak's sides under a neutral key light (side light 0.56-0.86 instead of 0.42-0.64) and a lit copy on the
  rounded edges' slices and on the ledge's lip - the black plastic's form reads without a gloss.
- The connector end (CartUndersides) at the thin part's depth (`zScale`): the full-depth underside stuck out past the thinner back.
- Review sheets (CLOUD RENDER, docs/qa-evidence/cloud-779-gb-proto): `GBA_<pose>.png` - one pak large on a neutral mid-grey, the same
  six cameras current / proposed (front three-quarter 35, side 90, shoulder 78 / -24, rear three-quarter 145, from above 60 / 30,
  rear 180); `PICKUP_<model>.png` - the genuine InspectMotion.open / close: flight frames 4 / 12 / 22 / 44, turned in the hand,
  return frames 8 / 18; the carousel sheets (778) with the models on.

### Found, not changed (production, needs its own reviewed change)
- The drawn GBA front has four horizontal ridges across the top band (`rid(4, 1, 52, 5, 4)`); the reference photos show an arched
  recess with the embossed "GAME BOY ADVANCE" logo there and no ridges. Front-face detail is outside this geometry prototype.
- The real grey OEM shell is lighter than production's "Dark grey" 0xFF4A4A50 reads under the home lighting; colour unchanged.

## 780 - GBA front face (owner, after 779: "the front face is still not convincing enough ... arched recess, embossed / shaped GAME
BOY ADVANCE area, front-face detailing that better matches real cartridges"). NOT APPROVED; production untouched.
- `ui/GbaFrontProto.kt`, behind its own test-only switch `CartProto.fronts` (separate from the thickness `models`): the four
  horizontal ridges are replaced by an ARCHED RECESS above the label window (a shallow arc from shoulder to shoulder, its floor one
  step down, shaded under its top wall, a lit lip at its floor), the console's name MOULDED in it (raised letters in the shell's
  plastic, lit from above; plain bold-italic sans - no logo typeface copied), and the small debossed INSERTION TRIANGLE under the
  window. Measured: the face (60 x 35, label window 43 x 22 at 8.5 / 9 - production). ESTIMATED (by eye from the PD three-quarter
  and front photos): the arc's ends (x 3.5 / 56.5) and top (y 2.2), the name's size and place (cap 2.1 mm, centred x 33, baseline
  7.4), the triangle (4.0 x 1.5 mm at y 32.3).
- It draws wherever the drawn shell's face is used: the game window's Inspect (pickup, hold, return) and the home screens with the
  drawn shells ("3D cartridges: Real"). NOT reached: the DEFAULT cartridge look, which draws the GBA from its template picture
  (`res/drawable-nodpi/tpl_cart_gba`, ridges baked in) - if the face is approved, that template is a separate, reviewed asset change.
- GBC thickness (owner): 7.8 mm body stays the working value; the 9 mm figure possibly the top ridge - NOT settled (HW-37).
- Renders (CLOUD RENDER, docs/qa-evidence/cloud-780-gb-front): GBA_<pose>.png - seven identical cameras, current vs proposed
  (thickness + face); PICKUP_gba.png - the genuine pickup over the Green core home, held side / three-quarter, return;
  CAROUSEL_gba.png - the carousel with the drawn shells.
