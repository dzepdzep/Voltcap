# Flip 2 check of qa-878-f2181fd (HW-85, HW-84, HW-83, HW-82, open parts of older ones) - 28 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 20:49 to 21:39 (50 of 60 minutes). Android 13, 1920x1080, 360 dpi (480 dp high), battery 79-80 %, 27 to 28 degrees.
APK SHA-256 fc908b9d...c735 = the one given, installed over the older QA app with `install -r`. Made-up library, covers, achievements and saves, launches blocked. **0 crashes.**
This QA app had both new switches touched in earlier rounds (Realistic cartridge shapes off, Whole covers on). For this run they were set to what a new install has (on, off) and put back afterwards.
L2 / R2 filmed at 60 frames a second, the rest at 30, looked at frame by frame. Films and most screenshots stay on the owner's PC (they show installed apps).

## HW-85
- **Days in the achievement lists: PASS.** Panels, Orbit, Pocket classic, Pocket ribbon, Live tiles, normal and largest text: every earned one says "Nov 1, 2026", whole, clear of the points; no raw date left. Timeline, Case flow and Airy too. Seen, not counted: Orbit at the largest text breaks it over two lines ("NOV 1," / "2026"). hw85_1_dates.jpg
- **Panels on a bright picture: PASS**, on a nearly white 4:3 picture set as the game's background. **Cube: PASS**, 10 cubes in one row, 120 in four rows of 30. hw85_2_3_panels_cube.jpg
- **New cartridges: PASS but for D843.** Pocket Quest, Grid, Voltcap row, TV room, Side menu, the game window, and Inspect from the front, half turned and from behind for GBA, SNES, N64, Game Boy and Genesis. hw85_4_cartridges.jpg
  **D843: a cartridge whose game has a logo that can't be loaded shows an empty white sticker first, for 1.5 s (on film, four of four: twice in Grid, twice in Pocket Quest), every time it comes on screen**, although its cover is there; then name and cover appear. With the switch off the cover is there at once. Cause by the code: `rememberLabelParts` (RealLabels.kt) takes a logo that failed for one that is still on its way and waits its 1500 ms. d843_empty_sticker.jpg
- "A fresh QA app shows them at once" (877): **NOT TESTED** on the device. The switch was touched in this app before, and it may not be uninstalled.
- Left / Right held in a row of cartridges, new shapes on and off in turn, three runs each: **PASS.** Grid 0.6 to 1.7 % janky on, 0.6 to 2.2 % off. Voltcap row, once warm, 8 to 13 % on, 6 to 8 % off; the first pass after a restart is slow with both (25 and 30 % on, 27 and 28 % off).

## HW-84
- **1 PASS (D837).** Options in TV room, Voltcap row and Panels: nine rows down and nine up, one press each; held 2 s it reaches the end and comes back. The long story still scrolls to its last line (D835, below). d837_options.jpg
- **2 PASS (D838, D839, D840).** Panels: a plain panel behind square, tall and wide covers. Pocket ribbon and Pocket classic, 24-hour clock, made-up song without a cover: time clear of the Next key, the note is there, the sliding words keep their tops (on film). d838_panels.jpg, d839_d840_pocket_song.jpg
- **3 PASS (D841, D842).** Pocket Quest and Pocket ribbon, GBA, GBC, SNES, N64, Genesis: the count is at the foot, or beside the label at the shoulder; the label's title is free of it. Rest: in Pocket ribbon the wide Nintendo 64 badge still touches the top of the title on the label. Preset "white box": the writing is whole on the flap. hw84_3_counts.jpg, hw84_3_white_box.jpg
- **4 PASS.** Side menu's player in Light and the four other colours: the note shows. Pocket camera: the clock beside its time. Cube: the facts on two lines, no dot at the line's end. hw84_4_camera_cube.jpg

## HW-83
- **1 PASS (D833).** Panels, Timeline, Grid, Airy, Case flow, Orbit, with 10 and with 120 achievements, scrolled down, then a new Order, three times each: 36 of 36 stand at the new order's first row. d833_order.jpg
- **2 PASS (D835).** Pocket Quest, TV room, Channel, Cardboard box and Airy, normal and largest text: Down scrolls to the last whole line before it goes to the keys, Up goes back to the first fact. Cover details shows the story whole. d835_story.jpg
- **3 PASS (D760).** Record flip, Right 3 s and Left 3 s: the picked game stays full size, framed, in the middle, the whole time. 3.1 % janky while held (6.6 % on 28 Dec morning). d760_record_flip.jpg
- **4 PASS, all much better, small rests** (frames of 60 a second):

| Home | Now | Before | No. |
|---|---|---|---|
| Cinema | right at once | 7 frames | D826 |
| Pocket Quest | the row stands at once, no blink, no slide; the cartridge of a game not shown before comes after 4 frames | blink, 0.4 s slide | D827 |
| Rental shop | shelves and sign stand still, the section is there at once; covers not in memory come in over 0.4 s | shelves slid in | D828 |
| Cardboard box | empty for 7 frames | 12 | D829 |
| Bubbles, Twin desk | right at once | 6 and 1 | D830 |
| Twin showcase, Storage boxes | row right at once; the big picture is the last game's for 2 and 1 frames | 3 and 1 | D830 |
| Blades | list, title and cover in one go | 11 to 15 | D832 |

  d827_pocket_quest.jpg, d829_box.jpg
- **5 PASS for D831 and D836, D834 not fixed.** Badge: at the foot on the Voltcap row's small square and wide cards; the short one on Live tiles' big tile. Record crate at Text size Larger: the keys stay where they are with More open, by pad and by touch (set in Settings, put back). d831_badge.jpg, d836_crate.jpg
  **D834: L1 in the Save Vault still leaves the console's heading out of view (five presses with 3 s to settle: right once, and three times the save itself is cut at its top too).** R1 is right 9 of 9. d834_vault_heading.jpg
- **6 PASS for the recap.** `playfix on`: 80 sessions. Week, month, year: first screen whole (time, comparison, four numbers, podium with whole names), then to the end with the pad: days / calendar / months, most played with covers, consoles; nothing cut. Right after opening Left, Left, Right, then R2 and L2, on film: never empty, title and numbers change together. X opens Remove apps, B closes it, B again the recap. hw73_recap.jpg, hw73_recap_larger.jpg
  Seen, not counted: the podium's covers fall in across the heading, so for about 0.2 s each the date is covered. At Text size Larger (set in Settings, put back): whole, nothing cut.
  **Golden frame: NOT TESTED.** `playfix` adds play time only, no made-up game is mastered (Stats: Mastered 0). Wish for the next build: one fixture game with the award "mastered".

## HW-82
- **1 PASS but for D846.** Whole covers off; tall, square, wide and no cover side by side in Voltcap row, Tiles, Grid, Side menu, Spotlight, Dashboard, Library, Arctic: every game in a row has the same size, no blurred picture behind a cover; the windows still show the cover whole. In Arctic's wide tiles a tall cover stands whole on a plain ground. hw82_1_rows.jpg
  **Small, D846: in the square tiles of Tiles and Spotlight an ordinary 2:3 cover does not fill its tile: a dark strip of about 10 px stays on both sides** (it would lose 33 %, `TILE_CUT` allows 30 %). d846_square_tile.jpg
- **2 PASS.** Hero, by touch: right, right, left turns the pages 1, 2, 3, 2. hw82_2_hero_arrows.jpg
- **3 PASS but for D843 and D844.** Grid and TV room, GBA, GB, GBC, SNES, N64, Genesis: the sticker is filled to its edges, no small cover between blurred sides, the name on it readable. With pictures 900 ms late it is filled once and does not change again (on film). A made-up photo of a real cartridge is shown unchanged, at home and in Inspect. hw82_3_stickers.jpg
  **Small, D844: the white name sticker of a game without a cover prints the file's tags: "Pokemon Emerald (USA)", "Tetris (World)".** d844_name_tags.jpg
  **Small, D845, found with that photo: a picture of your own that is removed again stays on screen until the app is restarted** (seen four minutes later; for a game without scraped scans). d845_removed_picture.jpg
  Master System: **NOT TESTED**, the made-up library has no such game.

## Older open parts
- **HW-71 8, presets not looked at one by one before: 57 presets of 27 homes PASS but for D847.** Each applied by touch in Settings > Home > Layout & presets, with its own background where the page offers one, and its home looked at: all in use, 0 crashes, names whole, nothing over anything else. Bubbles 1 to 4, Pocket camera 1 to 3, Panels 1 to 3, Magazine 1 to 3, Rental shop 1 to 3, Storage 1 and 2, Cube 2, Terminal 1 to 4, Memory card 2 and 3, Discs 1 and 2, Record crate 1, Hero with tiles 1 to 3, Cross menu 2 to 4, Live tiles 2 and 3, Cardboard box 3 and 4, Case flow 1 to 3, Orbit 1 and 2, Airy 1 and 2, Night 1 and 2, Twin desk, Twin icons and Twin showcase 1, Blades 1 and 2, Trading cards 2, Resume 2, Channel grid 2 and 3, Timeline 2. hw71_presets_1.jpg, hw71_presets_2.jpg
  **Small, D847: Magazine, all three presets: the fifth achievement badge is squeezed to a sliver** (five of 24 dp need 132 dp, the box has 116). d847_magazine_badges.jpg
  Seen, no number: in Orbit the picked game's name touches the lower rim of its disc (readable).
- HW-73 1, the recap with made-up play time: PASS, see HW-83 6.
- **NOT TESTED:** the player's bar and buttons (needs real music), Steam sign-in and Peanuts (the owner's), a long name on the podium (the made-up games with play time all have short ones).

## Put back
Test app's settings put back from the snapshot of the start and compared entry by entry (1032 before, 1033 now): 16 differ, all counters, time stamps, the last page of Settings, and the presets' own notes ("in use" mark and "Undo"). The one entry more is `real_labels` = on, the app's default, now written down. `lit_carts` is off and `whole_covers` on again, as before the run. Its files: the same 85 as before (some earlier readouts in qa_clip were written over by new ones of the same name); the 41 I had added are gone, and so are my folders on the device.
Brightness, screen timeout, rotation, font size, Wi-Fi, Bluetooth, do not disturb and density as before. Production Voltcap 0.7.2 (installed 26 Dec 08:03) never opened for a test, in front again as at the start.
One trace, in the QA app only: "Undo" and the "in use" mark of the home presets now name the last preset tried (Trading cards).
