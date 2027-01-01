# Dual-screen check of qa-843-2f0baf8 (HW-61 step 12, then what was left) - 31 Dec 2026, AYN Thor

**QA (device): every picture here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 fd6d91ee...37b31 = the one given, on the PC and on the device; signer 4d133dde. Installed with `install -r` over qa-917.
Android 13, main screen 1920x1080, lower screen 1240x1080. Made-up library, launches blocked. Battery 89 %, 27 to 28 degrees. On the device 22:39:04 to 22:49:21, about 10 minutes. **0 crashes.** PASS has a picture, film or log.

| Point | Result |
|---|---|
| 12 D627 Sort games, Options | PASS; Options in Bubble home NOT TESTED |
| 12 D628 pale achievements | PASS (rarity words 4.5 : 1, on the lit row 3.9) |
| 12 D629 lit rows | PASS for Pocket Quest and Side panels; the other three have keys, no rows, there: see D633 |
| 12 D630 Player, Music without a song | PASS |
| 12 D631 missing cover's name | PASS |
| 12 D626 Live tiles | PASS (5.1 : 1) |
| 2 both screens together | PASS |
| 3 keys left over | PASS for those listed below |
| 6 manual, music player, Cloud | PASS but for D632; popclip.sh NOT TESTED |
| 8 second screen off | PASS (switched off in the QA app); unplugged, one-screen handheld NOT TESTED |
| 9 other layouts, theme, x1.3 | PASS but for D632 |
| 11 D625 | FAIL for a game never played |
| 11 D619, D620, D621, D624 | NOT TESTED |
| 7 battery comparison | NOT TESTED (needs the owner's time) |

## 12, the fixes
- **D627 PASS:** Sort games in Terminal, Arcade, Bubble home, Card binder has the layout's ground, writing and frame. Options: from Terminal's lower screen in the layout's window; Arcade and Card binder open them inside the game's own window, in its look. Bubble home: the script did not reach a game's window, NOT TESTED. d627_menus.jpg
- **D628 PASS:** "Rare" on Bubble home and Card binder 4.5 : 1 (was 1.8 to 2.0); on the lit, darker row 3.9 : 1, readable. The meter's outline and empty cells are clearly there. Pocket camera and the light theme Lobby the same. d628_pale.jpg
- **D629 PASS:** Pocket Quest's lit quest: dark ink, points 11.9 : 1 (was 1.4). Side panels' lit row 8.8 : 1. Circuit board's too. d629_rows.jpg. Disc station, Bubble home and Voltcap row have no list rows on their lower screen; their lit KEYS: D633.
- **D630 PASS:** Player (Cinema) and Music (Circuit board) open the music library ("Spotify isn't set up yet", nothing connected), B closes it. With a made-up song Player opens the big player. d630_music.jpg
- **D631 PASS:** Spotlight 8.7, Bubble home 11.0, Magazine 12.1, Cardboard box 10.7 : 1. **D626 PASS:** white in Live tiles 5.1 : 1. d631_d626_lower.jpg

## What was left
- **2 PASS:** both screens filmed at once with the handheld's clock on the picture (Game shelf; Right four times, R2 twice). The name changes on both within 0.02 s in the four changes compared, nothing fades. step2_both.jpg
- **3 PASS, by touch:** Cloud and Sync saves (Memory card), Saves, Options, Favorite (Terminal; the key turns to Unfavorite and back, step3_favorite.jpg), Card text (Card binder), Cloud saves (Circuit board, Blades), Play (the launch block answered), Manual and Open manual without a manual on the device ("No manual yet"). Save sync and Cloud close with one B, the lower screen stays. **By pad:** TV room (Down from the last row of games goes in, B leaves), Card binder. step3_keys.jpg
  NOT TESTED: Open manual with a manual, the back of the case by drag (text too short, and the dimmed screen took the touch), art gallery's pictures (none there), previous / pause / next of a song by touch, Terminal by pad (Down goes through its games).
- **8 PASS:** switched off, no Voltcap QA window stands on the lower screen (Android's own app page shows); on again, the companion is back. Seen in the list of windows; the picture of the owner's app page is not kept.
- **9 PASS:** Settings, Sort games, Achievements in Pocket camera, Blades, TV room, Voltcap row; theme Lobby (pale) on Voltcap row, Grid (the theme's own ground kept) and Terminal; letters at x1.3 (QA hook) in Terminal, Bubble home, Card binder, Pocket camera: words whole. The Save vault stays dark on purpose, its rim follows. step9_windows.jpg, step9_lobby_x13.jpg. NOT TESTED: a confirm dialog, more themes.
- **11, D625 FAIL in part:** Pocket Quest, a game NEVER PLAYED and without achievements: a tap on "One hour in" asks to start the game (log: "LAUNCH blocked ... startGame", 22:46:17). In the code all three rows start it while the game has no last-played time (LowerCompanions2.kt, lh-quest). A played game NOT TESTED (the made-up play time didn't reach this game). d625_quest.jpg
- D619 no log line for it, D620 no text long enough, D621 and D624 need a Steam sign-in: NOT TESTED.

## New
- **D632 (small):** "Windows follow the home layout" on: Save sync, Cloud (Google Drive) and "No manual yet" stay brown and orange in Terminal, Memory card and Game shelf. ShelfDialog follows only where `layoutAware = true`. d632_brown.jpg
- **D633 (small):** lower screen, white words on pale keys: Side panels' Play 2.1 : 1, Bubble home's Start 2.3 and lit "Surprise me" 2.5, Disc station's lit key 2.8. d633_keys.jpg
Next free number: D634.

## Put back
All settings changed were put back and compared. Left in the test app: counters and time stamps, and an empty key pair that the Spotify page writes when it is first opened (nothing signed in). `ach_place` AUTO becomes CORNER in this build, as in 842; put back after the museum build was installed. Android's settings and the owner's Voltcap were not touched.
