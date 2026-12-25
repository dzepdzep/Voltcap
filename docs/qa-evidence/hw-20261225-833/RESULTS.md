# Retroid Pocket Flip 2, 25 Dec 2026, third run - qa-833-328546c (LEVEL 1, QA app only)
Device on USB, Android 13, 1920x1080 @ 360 dpi, battery 79-80 %. APK SHA-256 851cf43c...237e = CURRENT_TASK.md, signer 4d133dde,
installed over qa-832 with `install -r`. The owner's Voltcap (0.7.1 / 82) unchanged before and after. 14 minutes on the device (limit 15).
**Crashes: 0** (the crash log holds only the old one of qa-832, 20:26). Launches blocked, snapshot restore OK, device settings as before.
Stand-in library, synthetic achievements and details. Typed only made-up words ("qa", "alignment", "corners"), connected and saved nothing.
Full screenshots, dumps and videos stay on the owner's PC (they show the owner's installed apps).

**HW-57: D597, D598, D599, D600 are fixed. The release-blocking crash is gone in every field tried.** Four new small ones: D601 - D604.

| Request | Result |
|---|---|
| HW-57.1 text fields (D597) | **PASS, 0 crashes.** Settings search by touch and with A, x1.0 (touch also at x1.3); RetroAchievements name and key; Steam profile; ScreenScraper developer ID, developer password, user name; Search apps; a new collection's name; a profile's name: each opens, takes letters, B folds it with the text kept. In landscape Android shows its full-screen keyboard over the app. Not opened: ScreenScraper's account password, the other sign-ins (IGDB, RAWG, TheGamesDB, SteamGridDB, RomM, Spotify) |
| HW-57.2 R1 panel (D598) | **PASS.** Classic, Tiles, Spotlight at x1.0 and x1.3: the first tile is lit on opening, the first Right moves, R1 / L1 turn the page and light the first tile. After touching the screen first, with the real pad (x1.0): the same |
| HW-57.3 settings search (D599) | Opened by the hook: **PASS** (first result lit at x1.0 and x1.3, Down the next, A lands on Alignment). Typed by hand with the pad, ended by B or by the keyboard's tick: PASS, Down goes to the results. **Field opened by touch: FAIL, D601** |
| HW-57.4 whole words (D600) | **PASS** at x1.3: "Super Nintendo Entertainment System", "WonderSwan Color"; Dashboard "PWR" on one line. New there: **D603** |
| HW-55.3 held tiles | PASS, Classic by touch: Row, Theme, Colours open their setting, Focus its choice; Cross menu's folders / logos tile opens Cross menu options; Name A-Z held with A on the pad opens Sort games by. NOT TESTED: tiles on Tiles / Spotlight, presses of device tiles |
| HW-55.5 late cover | NOT TESTED: the stand-in covers didn't load in this run (script), so no cover could come in |
| HW-54 nothing jumps | PASS for the homes: ten games at x1.0 on Artwork library, Terminal, Green core, Disc station, Arcade, and at x1.3 on those five + Icon bar, Library panel, Storage boxes, Cinema, Resume: buttons and facts at one place (with Arctic and the x1.0 walks of qa-832 all eleven are done at both sizes). Green core x1.0 has nine games (the first stop was its menu); Terminal turns pages with Right, so only 4 / 6 different games there. Details or facts arriving late, game windows: NOT TESTED |
| HW-53 no cover | PASS by eye at x1.0 on 32 of 33 layouts with Ocarina of Time: console picture or logo there, name whole or sliding. Handheld ribbon: **D604**. x1.3, real covers, recap, second screen, 30-game speed: NOT TESTED |
| HW-51 | "Quick menu": the second result opens Overlay > In-game Quick menu (PASS; the first is the Dashboard's menu) |
| HW-50 held 2 s on the pad | PARTIAL: eight homes walked and came to rest, frame times below; motion not judged frame by frame. Arctic NOT TESTED (time) |
| HW-49, HW-52, Steam list | NOT TESTED (AutoTDP toast, first touch; Rental shop / Live tiles / Panels and Crate at x1.3; Steam needs the owner's sign-in) |

## Frame times, Right held 2 s (Cross menu: Down), one run each
| Home | janky | p50 / p90 / p99 ms |
|---|---|---|
| Cross menu | 0.0 % | 12 / 29 / 36 |
| Cube hub | 0.7 % | 23 / 32 / 44 |
| Orbit deck | 1.0 % | 21 / 27 / 34 |
| **Case stacks** | **7.0 %** | 22 / 53 / 77 |
| File select | 1.0 % | 12 / 23 / 46 |
| Bubbles | 1.0 % | 20 / 28 / 53 |
| Rental shop | 1.3 % | 14 / 24 / 34 |
| Cinema | 0.7 % | 19 / 26 / 32 |

Case stacks is the slow one; one run while recording, so a hint and not yet a defect.

## New defects (none release blocking)
- **D601** Settings search opened by touch and typed by hand: after B or the keyboard's tick nothing is lit, and Down goes to the side menu, not
  to the results (2 of 2; with the pad 2 of 2 fine). Most other fields opened by touch have nothing lit after B either. Likely cause (code, not
  proven): `ShelfTextField` asks for the focus on its box while the window is still in touch mode. `search_typed_by_hand.jpg` (typed; pad; touch)
- **D602** Editing a name that is already there: the cursor stands before it, so typed letters land in front ("qa" + old name). Seen once, in the
  profile's name, opened by touch.
- **D603** Dashboard at x1.3, right column: "Library" and "Network" are cut to "Librar" and "Netw", "On this device" to "On this".
  `dashboard_x13_cut_words.jpg`
- **D604** Handheld ribbon, no cover: the achievements badge (8/10) lies over the first line of the name on the cartridge.
  `ribbon_badge_over_name.jpg`

## Seen afterwards in the same pictures (cloud session)
- The same as D604 on Cross menu (the wide tile) and Pocket Quest (the small cartridge in the row); on the ribbon the console's own badge covers the first line too.
- **D605** a folder named as ES-DE does ("wonderswancolor") shows under that raw name, and is cut on the badge ("WONDERSWANC").

All five are fixed in update 834 (cloud verified); on a handheld: HW-58.
