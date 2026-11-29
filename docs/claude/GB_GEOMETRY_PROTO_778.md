# Game Boy family geometry PROTOTYPE (778, branch claude/gb-geometry-proto) - CLOUD RENDER, not in the app

Owner (29 Nov): "do not leave this indefinitely blocked on a photograph ... build an isolated geometry prototype ... Check the
stepped GBA finger grip and varying side thickness. Investigate GB and GBC shells separately ... Render current versus proposed
... Do not alter the production cartridge geometry until I've reviewed the comparisons. Clearly mark any dimensions that are
estimated rather than independently verified."

## Isolation
`ui/CartProto.kt`: `CartProto.on` is a test-only switch - not a setting, never set by the app. Off, every cartridge is drawn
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

## Not covered / open
- The game window's Inspect (the pak lifted and turned by hand - the "pickup") draws with its own renderer (SlabSide in
  MediaInspectView); the prototype does not reach it yet. Shelves / carousels / stacks use SolidPiece and are covered.
- Seen exactly side-on (85-90 degrees) the renderer's side "wall" is switched off for stepped paks; tiny notches can show there.
- Nothing is hardware-checked; nothing is approved. Production geometry is untouched.
- To adopt: the owner's review of these renders; then the numbers move from CartProto into CartShells (a `step` per shell) and the
  Inspect renderer gets the same step - one reviewable change, with the same sheets as before / after.
