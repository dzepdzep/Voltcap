# Flip 2 check of qa-849-0958137 (HW-70, open parts of HW-58 to HW-62) - 27 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa on the owner's Retroid Flip 2, USB only, 08:06 to 08:58 and later the same day for Steam (59 of the 60 minutes the owner allowed for this session). Android 13,
1920x1080 @ 360 dpi, screen at 60 Hz, battery 79-80 %, 24 degrees. APK SHA-256 91a9def7...58ba = CURRENT_TASK.md, signer 4d133dde, installed over qa-842 with `install -r`.
Made-up library, covers and achievements, launches blocked. Screenshots, dumps and recordings are on the owner's PC only (they show installed apps).
Films were looked at frame by frame at 30 a second.

## HW-70 A
- **1 PASS.** Five cold starts, TotalTime 333 / 347 / 312 / 270 / 291 ms (to "Who's playing?"; qa-842 class: 830 to 960 ms). All 51 settings files and 990 keys the same before and after,
  but for the app's own run times. 0 crashes, 0 ANR. This QA app has no real accounts, so signed-in accounts are only covered by "nothing changed".
- **2 PASS, one new small thing.** R1 by button, then a tap: counted from 0.27 s after the press on, on both pages (Save Vault, Battery watcher). A tap or Right within about 0.2 s of the press does nothing (the panel isn't up yet).
  Battery saver held by touch: nothing lit, the first Down lights Close (**D719 fixed**). A game's window > More by touch: nothing lit, Down lights Play. By pad: Play lit.
  **New, D744:** a Settings page opened by touch: Down lights Home in the side menu, not the page's first control (three pages of three).
- **3 In part.** Right held 2 s (`gfxinfo`, no recording):

| Home | Janky, each run | p99 |
|---|---|---|
| Voltcap row, 1st / 2nd pair | 26.0, 24.5 / **8.5, 10.9 %** | 150, 101 / 85, 61 ms |
| Voltcap row on qa-842 | 14.4 % | 101 ms |
| Hero, Down held | 0, 0, 0 % | 22, 18, 14 ms |
| Tile home "Big cover" | **24.6, 25.8 %** | 113, 121 ms |
| Channel grid | 2.8 % | 44 ms |
| Consoles | 0.6, 0.6 % | 38, 32 ms |

  Single steps: nothing jumps, blinks or is cut in all five. Hero, Channel grid, Consoles held: clean. **FAIL held in Voltcap row and Big cover, D741:** the row loses covers while it runs. Voltcap row shows empty places
  beside or at the picked game for about 0.7 s of the 1 s filmed; Big cover's row runs empty from the left until one cover is left at the edge (about 0.2 s), then the covers are back in one frame.
  L2 / R2, 12 homes: there in the next frame, but for **Consoles, D742:** the new category's covers stand there whole for one frame under the old game's name, are gone for about 0.1 s, then open (settled after 0.25 s). Seen at three of four changes.
  HW-66: Channel grid and Hero tiles past the last column glide; File select, Bubbles, Cards, five quick steps: nothing blinks or snaps (D732 to D735 fixed). Voltcap row, a game without a cover: its console glides (D731 fixed). File select's page is nearly empty for two frames when pages follow at once.
  Hero tiles: a dark stand-in for one or two frames before the big picture (seen, no number).
  Big cover by touch, at x1.3 text, L2 / R2: PASS, pill clear of the status bar. A folder: NOT TESTED (none in the made-up library).
- **4 PASS.** Grid, Library, Timeline, Consoles, Dashboard, Record crate, Cards: soft picture, names read on a blue and a white picture, no edge in the shade. Blur 0: sharp again; 100: softer; put back to 35.
  Right held 2 s, janky: Grid 0.6, Library 4.0, Timeline 1.1, Consoles 0.6, Dashboard 1.1, Record crate 1.1, Cards 1.1 %; Spotlight without blur 3.4 %.
- **5 PASS but for Tile home, D743.** R1's tile says "Achievements Auto", its window offers Automatic first; Settings has "Where on the game". Automatic: at the foot in Grid, Library, Spotlight. **Tile home keeps the count at the top right, over a printed title.**
  Bottom left picked in the R1 window: still there after a restart (settings file and Grid), then put back. This QA app had the old default saved as a choice ("ach_place" CORNER), so it only follows Automatic after picking it: people whose old default was once written down stay at the top right too.
- **6 NOT TESTED.** The isolated QA app stops every start before the animation (`TestHooks.interceptLaunch`), so the flying cover can't be seen in this build at all. It needs a hook that plays the animation without starting anything.
- HW-65.3 golden frame, HW-65.4 podium name: NOT TESTED (no mastered game, no play time in the made-up library).

## HW-70 B
- **7 PASS.** Consoles: covers beside the picked one solid and darker, the Game Boy Advance logo white, the units glide (0.6 % janky; the flash at a change is D742). Hub, Side menu, Spotlight: one achievements frame, no empty strip.
  Hero names the category once. Icon bar names the game once with its name; with a logo picture: NOT TESTED (none in the made-up library).
- **8 In part: 65 of 126 presets, 24 of 52 layouts, each applied by touch in Settings > Home > Layout & presets and looked at on the home.** All of Voltcap row, Tile home, Hero, Grid, TV room, Dashboard, Side menu, Spotlight, Icon bar,
  Game shelf, Hub, Circuit, Green Core, Library, Case stacks, File select, Arcade, Cinema, Arctic, Coverflow details, Artwork library and the three Pocket homes. Each could be picked and looks like its text.
  **Undo PASS:** Tile home "Big cover, calm", then Undo: picture and settings files exactly as before. Undo goes one step back (after two presets you get the first one).
  Seen, no number: a game without a logo picture has its name twice on Voltcap row's logo presets (arch, receding, disc row); Cinema's and Arctic's achievements / news panel lies on the game's cover when that stands there for want of a wide picture;
  Side menu "turned row": the cases cover the menu's lower lines while you are on the games. The other 28 layouts, a part moved by hand, Left / Right with a logo part: NOT TESTED.
- **9 PASS.** Right held 2 s, three runs:

| Home | Janky | p99 |
|---|---|---|
| Case stacks | 5.3 / 0.5 / 2.9 % (qa-842: 13.6 / 8.3 / 1.7) | 61 / 40 / 46 ms (69 / 69 / 53) |
| Arcade | 7.7 / 5.1 / 2.3 % | 85 / 89 / 57 ms |
| Hero tiles | 1.1 / 1.1 / 1.1 % | 46 / 32 / 36 ms |
| Library | 2.3 / 3.4 / 3.5 % | 42 / 48 / 46 ms |
| Icon bar | 1.7 / 2.3 / 2.2 % | 40 / 48 / 44 ms |
| Circuit | 1.7 / 0.6 / 1.7 % (qa-842: 1.1) | 34 / 31 / 38 ms |
| Cardboard box | 2.3 / 2.8 / 1.7 % | 48 / 31 / 34 ms |
| Game shelf | 1.7 / 1.7 / 2.2 % (qa-842: 0.6) | 32 / 38 / 32 ms (26) |

  Case stacks is smooth now (D137). Cardboard box, categories not seen before, filmed: the box is empty for one frame, then the spines are there. Settings from the home fades in within three frames, complete at once; the time from the press and from R1: NOT TESTED.
- **10 PASS.** Light picture in Voltcap row, Tile home, Hero, Library, Dashboard: every name reads; "Darken bright pictures" off: bright again, on again. Bubbles and Memory card with 1, 3 and 6 games in the middle, then a full category.
  A game without a cover in Case flow, Case stacks, Game shelf, Coverflow details, Rental shop: console's colours, picture and the whole name; "Console look ..." off: the plain case, on again. File select with eight files, Coverflow details, Tile home "Big tiles", Green Core's games page: nothing overlaps (D737 fixed as far as seen).
- **11 PASS.** Terminal's list and game window by pad: 39 and 15 words, none moved or changed size when the pick moves (D736); opened by touch: NOT TESTED. At rest, one second after a press / after 45 s without one: Grid 32 / 4.5 %, TV room 38 / 4.2 %, Voltcap row 32 / 0.5 %,
  Arctic 26 / 0.5 %, Bubbles 47 / 2.7 % of one core, and 0 or 1 frame in 13 s instead of about 257 in 13 s (D717). Full Game Boy Advance stickers on: the whole cover fills the sticker; off: as before.

## HW-58 to HW-62, what was open
- HW-58: Case stacks smooth now, see HW-70.9. Nothing open.
- HW-59: a 4:3 handheld: NOT TESTED (only the Flip 2 is here).
- HW-60.1 Working in the background and 60.4: NOT TESTED (need a real artwork search and an artwork account). 60.3: NOT TESTED, the QA app stops every start before the file is looked for. 60.6: NOT TESTED (the owner's account).
- HW-61.1, .3, .5, .6, .9, .11, .12 and RetroArch's core in .10: NOT TESTED (app games, the owner's accounts or server, a phone, RetroArch isn't installed).
- HW-62.2 Steam: **NOT TESTED in qa-849** (no Steam profile was entered in the QA app). With the owner's OK looked at in the owner's own Voltcap 0.7.2 instead, look only, Steam connected there: Dead Cells and a second Steam game one after the other, 121 and 139 achievements,
  each list complete with unlock rates in the first picture after the tap, 1.5 s later. That is the state before 839, which rewrote how Steam is asked: it doesn't count for 849, it is the time to compare with. A third game wasn't in the library.
- HW-62.5 Peanuts: NOT TESTED (the owner has to choose the game and connect Drive). Peanuts Native is installed.

## New
- **D741** (medium): Voltcap row and Tile home "Big cover", Right held: covers are missing while the row runs. Likely cause for Big cover, TileBig.kt "settled = geo.visible(v)": only the covers around the game picked last are made, the row's own place (`place.value`) is still far behind.
- **D742** (medium): Consoles, a category change: the new covers stand there whole for one frame under the old game's name, then nothing for about 0.1 s, then they open.
- **D743** (low): Tile home under "Automatic" keeps the achievement count at the top right, over a printed title (TileHome.kt places it by the corner only, `achChipAlign(look.trophyCorner)`; its console badge has the foot).
- **D744** (low): a Settings page opened by touch: the first Down goes to Home in the side menu instead of the page's first control.
- **D745** (low; seen in 0.7.2, the same lines are in 849's code, not looked at in the QA app): on a pale theme with no game to show, "No games match ..." is white on cream and can't be read (LauncherScreen.kt, `EmptyShelf.text` in `Color.White`, the row and Tile home, and other homes). Hero tiles has it right since 158.
- **D746** (low; seen in 0.7.2, same line in 849's code): the achievement list on a pale theme: "Common - 86.0%" is light grey (0xFF9AA3AE, AchievementViews.kt `AchRarity`) on beige, contrast about 1.7 to 1.
- For the QA app: a hook that plays the start animation without starting anything (HW-70.6 can't be checked otherwise).

## Restored
"restore verify: OK"; the settings files at the end against the start: only the app's own counters and caches, seven new switches written down with their default values, and an empty list of own presets. Font 1.0, brightness 161, timeout 1800000, rotation 1, Wi-Fi 1,
Do not disturb and Bluetooth as before; the owner's Voltcap untouched (0.7.2 / 83, same install time) and in front; the check's own files (pictures, five made-up games, scripts, recordings, dumps) removed. Battery 79 %, 25 degrees at the end, never above.
After the Steam part: the three Steam games added to the QA app removed again, only its own counters differ; the owner's Voltcap was only looked at (no setting, favourite or game start) and is back on the same category and game; 0 crashes; the check's files removed.
