# Game Boy family cartridge audit (776, 29 Nov 2026) - CLOUD RENDER, no hardware

Owner request (29 Nov): audit GB, GBC and GBA separately against reliable physical references; fix thickness, silhouette,
bevels, label position, side geometry, perspective and shading only where a reference shows an error; front / side /
three-quarter before / after for approval. Rule R25: no reference -> BLOCKED / APPROXIMATE, never a guess.

Evidence: `docs/qa-evidence/cloud-776-gb/GB_FAMILY_CURRENT.png` - the four drawn shells as they are today (gb, gbc_dual,
gbc clear, gba) at 0 / 35 / 80 / 180 degrees, each turned as a solid piece through the home screens' own path (PieceTurn ->
PhysicalMedia -> CartShellArt). Tool: `GbFamilySheet776RoboTest` (`VOLTCAP_GBSHEET=1`). Real scans are not touched by
anything here (no model change in 776).

## Reference sources found this session (text sources - no photographs were measured in 776)
| Source | GB (DMG) | GBA | Licence / use |
|---|---|---|---|
| [Wikipedia: Game Boy Game Pak](https://en.wikipedia.org/wiki/Game_Boy_Game_Pak) | 65.5 x 57 x 7.5 mm | 35 x 57 x 7.5 mm | text facts only |
| [ConsoleMods: Dimensions for Game Cartridges](https://consolemods.org/wiki/Dimensions_for_Game_Cartridges) | 65 x 57 x 7.8 mm | (table) | text facts only |
| [iFixit: Nintendo Game Cartridge](https://www.ifixit.com/Device/Nintendo_Game_Cartridge) | 65.5 x 57 x 9 mm | - | text facts only |
| [Lemmy: Game Cartridge Dimensions](https://lemmy.world/post/241714) | - | top 60 x 35 x 9, bottom 57 x 35 x 6 mm | forum post - weak |
| [GameRascal: cartridge types](https://www.gamerascal.co.uk/cartridgetypes.php) | - | ~60 x 35, ~6 mm | hobby site - weak |
Earlier measured work kept as is: update 424 (GB front off the Pokemon Silver scan), 466-469 (GB / GBC side photos: 7.8 mm,
seam and clear walls), 240 (GBA sticker 43 x 22, ConsoleMods test-fitted), 300 (black dual-mode pak = GB shell).

## Per model
| Model | Drawn now | Agrees with | Open / disagreement | Status |
|---|---|---|---|---|
| gb (grey DMG) | 57 x 65 x 7.8, sticker 42.6 x 38.5 from 18.5 mm, top recess + grip ridges, foot arrow; notch on the back | ConsoleMods 65 x 57 x 7.8; width all sources | height 65 vs Wikipedia / iFixit 65.5 (0.8 %); thickness 7.5 / 7.8 / 9 by source - 7.8 was measured off side photos (468) | MEASURED (front, side); back APPROXIMATE |
| gbc_dual (black dual-mode) | the GB shell in black (Game Verifying, 300) | same mould as DMG | none new | MEASURED as gb |
| gbc (clear Color-only) | 57 x 65.5 x 7.8, board inside, contacts through the shell | side photos (468) | 0.5 mm taller than the gb shell - the same mould per most sources; whether the Color-only pak's top / power-lock shape differs is NOT verified here | APPROXIMATE (top shape) |
| gba | 60-wide grip 8 mm tall over a 57-wide body, 35 tall, one 8 mm thickness, sticker 43 x 22 | width 60 / 57 and height 35 (all sources) | the real pak is stepped: a thicker top grip (~9) over a thinner body (~6) - the model has one thickness, so its 80 deg side reads as an even slab; GbSide has no GBA side (no side reference) | BLOCKED: needs a measured side photo |

## Findings
1. No clear geometry error was found that a reference proves and a fix could correct today: footprints, sticker sizes and the
   GB / GBC sides already come from earlier measured work.
2. GBA side profile (the one visible gap): a stepped thickness needs (a) a side / three-quarter photograph with a scale, (b) a
   CartShell field for a second thickness band (reusable for other stepped paks), (c) GbSide / SlabSide drawing it. Proposed as
   its own branch after the owner supplies or approves a reference photo. Until then: APPROXIMATE, unchanged.
3. GB vs GBC clear height (65 vs 65.5): left unchanged - the 65.5 came from the 468 side photos; harmonising needs one
   straight-on measurement of both.
4. Pickup / return animations, shelves, carousels, stacks and popups use the same shells (CartShellArt / PieceTurn), so a
   model change propagates; none was made in 776.

## Not done (needs references or the owner)
- No photographs were downloaded or measured in this cloud session (rule R25: no bundling third-party photos; a measurement
  needs a straight-on and a side photo with a known scale). Next step: owner-approved reference photos (own cartridges on a
  ruler are ideal), then the GBA stepped side as a reviewable branch with before / after from this same sheet.
- Nothing here is hardware-verified; nothing is owner-approved.
