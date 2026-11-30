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
- `LIFT_<model>.png`: the lift out of the game window at 15 / 45 / 80 / 100 %, current above, proposed below.

## Not covered / open
- 778: the game window's Inspect was not reached - done in 779 (above). Shelves / carousels / stacks use SolidPiece and are covered.
- Seen exactly side-on (85-90 degrees) the renderer's side "wall" is switched off for stepped paks; tiny notches can show there.
- Nothing is hardware-checked; nothing is approved. Production geometry is untouched.
- To adopt: the owner's review of these renders, model by model; then that model's numbers move from CartProto into CartShells
  (a `step` per shell) - one reviewable change per model, with the same sheets as before / after.
