# Dual-screen check of qa-844-d93f33e (HW-61 step 13, then what was left) - 1 Jan 2027, AYN Thor

**QA (device): every picture here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 677433ae...600ad = the one given, on the PC and on the device. Installed with `install -r` over qa-918.
Android 13, main screen 1920x1080, lower screen 1240x1080. Made-up library, launches blocked, no game ever played. Battery 87 %, 22 to 25 degrees. On the device 08:52:07 to 09:05:11, 13 minutes. **0 crashes.** PASS has a picture, film or log.

| Point | Result |
|---|---|
| 13 both screens together, 14 layouts | PASS (D635) |
| 13 ten games stepped | PASS in Magazine; other layouts NOT TESTED |
| 13 covers in lists, pictures on keys, console logos, "started last" | logos and pictures on keys PASS; covers in lists, "started last" NOT TESTED (nothing played) |
| 13 a press on a row goes to its game | PASS for the picks; list rows NOT TESTED |
| 13 Terminal, "Rare" on the lit row | PASS, 4.3 : 1 (D636) |
| 13 by touch | PASS: category keys, Inside / Back / Manual, two picks. Next picture, dots, gallery strip NOT TESTED (no game with several pictures) |
| 13 by pad | PASS: category key, picture and keys light up, A on Back turns the case over; A on a category key NOT TESTED |
| 13 Record crate | PASS, notes and track list side by side |
| 13 a game without pictures | PASS, its cartridge or disc |
| 13 a minute untouched | measured, see below |
| 13 popups (D632, D634) | PASS but for D637; folder icon, guide pick in Bubble home NOT TESTED |
| 13 D625 quests | PASS for a game never played |
| 13 D633 Play reads | PASS; the lit ROW in Side panels FAIL: D638 |
| 12 Options in Bubble home | PASS |
| 3 Terminal's lower screen by pad | PASS |
| 1 largest text | main screen at x1.3 PASS in five layouts; the lower screen does not follow the QA hook: NOT TESTED |
| 3 song's keys by touch, Open manual with a manual | NOT TESTED (the keys are there) |
| 6 popclip.sh, 9 confirm dialog and more themes, 11 D619, D620, D621, D624, 7 battery | NOT TESTED |

## Step 13
- **Pairs PASS (D635):** Bubble home, Pocket Quest, Night menu, Pocket camera, Terminal, Rental shop, Cardboard box, TV room, Live tiles, Airy home, Voltcap row, Hero carousel, Magazine, Cinema. The lower ground is the layout's own; no game name as a title, no cover twice, no clock, battery or "3 / 12" below. The cartridge below carries its own label with the name. step13_pairs_1.jpg, step13_pairs_2.jpg; 14 more lower screens in step13_lower_more.jpg; with made-up covers step13_covers.jpg
- **Ten games PASS in Magazine:** filmed at 12 pictures a second; the picture follows each time, no black or white flash. A cartridge whose cover address has no picture behind it (made so in the QA library) shows an empty label for about a second, then the name. step13_ten_games.jpg
- **Touch PASS:** the key "Sega Saturn" goes there and its neighbours become Super Nintendo and Nintendo Wii; the key back works. "Surprise me" and "Never played" bring their game up on the main screen. Only these two picks are there while nothing was played. step13_keys.jpg
- **Pad PASS:** Disc station, Game shelf and Terminal (Down past the ninth line goes to the lower screen, Right moves there). step13_pad.jpg
- **D636 PASS:** "Rare" 4.3 : 1 on the lit row. d636_rare.jpg
- **D625 PASS, never played:** "One hour in" and "Seasoned", twice each, start nothing; with no window open they open the game's window (each once). "First steps" asks for the start (log: "LAUNCH blocked ... startGame", 08:53:39). With that window open, a tap on the lower screen only closes it (twice). A played game NOT TESTED. d625_quest.jpg
- **D632 PASS:** Save sync and Cloud in Bubble home, Card binder, Pocket camera, Terminal; "No manual yet" in Terminal and 18 more layouts. One B closes each. d632_popups.jpg
- **D633 PASS:** Side panels' Play 8.8 : 1, Bubble home's Start 7.0 : 1, Disc station's lit key in dark ink. d633_keys.jpg
- **D634, opening PASS, rest not settled:** + Add in Pocket camera stands 0.5 s after the press. Frames with it open: 481 in 4 s the first time, 0 in 2.5 s the second time; Card binder 0 in 4 s. In Bubble home and Terminal the home behind it draws by itself (Terminal's home alone: 302 in 2.5 s).
- **A minute untouched (gfxinfo):** Bubble home 2230 frames on the main screen (37 a second) and 1377 on the lower one (23), 3 late; Night menu 2233 (37) and 0, 1 late. qa-842 had 49 a second. The dashboard was not measured.

## New
- **D637 (small):** Edit Home, + Add: the button "Done" at the foot is cut, only the upper half of its word shows. Bubble home, Pocket camera, Card binder, Terminal; normal text. The museum branch's new popup (921) has it whole. d637_done.jpg
- **D638 (small):** Side panels, lower screen, "System status": on the lit row the first word (Account, Cloud saves, Notifications, Music) stays pale on light green, 1.8 : 1; the second one is dark, 8.8 : 1. d638_lit_row.jpg
Next free number: D639.

## Put back
All settings changed were put back and compared; what differs are counters and time stamps. Android's settings are the same as before. The owner's Voltcap was not touched.
