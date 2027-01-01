# Dual-screen check of qa-842-b28664d (HW-61, steps 1 to 11) - 31 Dec 2026, AYN Thor

**QA (device): every picture here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 5eb5fbf2...41f8 = the one given, on the PC and on the device; signer 4d133dde. Installed with `install -r` over qa-915.
Android 13, main screen 1920x1080, lower screen 1240x1080. Made-up library, no covers on the lower screen, launches blocked. Battery 89 %, 25 to 27 degrees. On the device 20:48:55 to 21:02:18, 13.5 minutes. **0 crashes.** PASS has a picture, film or log.

| Step | Result |
|---|---|
| 1 Adaptive, 47 layouts | PASS at the normal text; largest text NOT TESTED |
| 2 Sync | in part: PASS inside the lower screen, against the upper one NOT TESTED |
| 3 Keys by touch and pad | PASS for those pressed, but for D630; the rest NOT TESTED |
| 4 Three modes | PASS |
| 5 Parts | PASS |
| 6 Popups from the lower screen | PASS for eight kinds; manual, music player, Cloud, popclip.sh NOT TESTED |
| 7 Idle, one minute | FAIL (frames are drawn at rest, with the dashboard too); battery comparison NOT TESTED (not allowed) |
| 8 Second screen off | NOT TESTED (time) |
| 9 Windows follow the layout | on: PASS for Settings and Achievements but for D628; "Sort games" FAIL (D627). off: PASS |
| 10 Seven new companions | PASS for what shows; keys in part |
| 11 The review's fixes | D622, D623 PASS; D626 in part; D619, D620, D621, D624, D625 NOT TESTED |

## 1
Every one of the 47 shows its own companion in its look, whole. step1_lower_47.jpg, step1_upper_47.jpg. Long console names slide in the top line and in the narrow right column. Largest text: the lower screen follows Android's own text size, which a check may not change. New: **D631**, for a game without a cover the white name on the pale tile is faint (Spotlight, Bubble home, Magazine 2.0 : 1, Cardboard box 2.8).
## 2
Two films of the lower screen (Game shelf; Right six times, R2 six times): name, tile, facts and count change together in one picture, nothing fades. step2_sync.jpg. The two screens were not filmed together. By touch NOT TESTED.
## 3
By touch, PASS: TV remote (search, sort, notifications, quick settings, settings, channel up, a channel from the list), Game shelf Back / Manual / Front, Disc station Options and Saves, Memory card Save vault, Record crate Side B, Arcade next, Night menu Favorites, Resume (a game in the list), Circuit board Account, Arctic hub (a row, All achievements), Magazine next page, Timeline Statistics, Live tiles Achievements, Hub Profile, Voltcap row letter E, Orbit deck Surprise me.
By pad, Down goes into the lower screen and B back: PASS in Game shelf, Voltcap row, Circuit board, Pocket Quest, Storage boxes. TV room: five times Down only went on through the games, NOT TESTED further. step3_pad.jpg
**D629:** Pocket Quest, the lit quest's points can't be read (yellow on gold, 1.4 : 1; its small line 1.9). **D630:** "Player" (Cinema) and the Music row (Circuit board) do nothing while no song plays.
NOT TESTED: TV remote next (that console had one game), Play, Sync saves, Open manual, Card binder, Terminal, Art gallery, scrolling the back by drag, media keys with a song.
**Cloud (Memory card) NOT TESTED:** the tap of this check hit the word "Cloud" in the facts, not the key.
## 4
Universal dashboard on TV room, Game shelf and Arcade; Custom: TV room its scene, Game shelf the remote, Grid the dashboard, Arcade its own; back to Adaptive. Twin desk / icons / showcase, Pocket classic / ribbon and Layout Studio are the same in all three. Set by the QA hook, the Settings page not looked at. step4_modes.jpg
## 5
Cinema, Circuit board, Game shelf: clock and battery off, music strip off, games beside it on. The companion makes room, no key falls off. Circuit board then shows two status rows fewer (Music, Settings). step5_parts.jpg
## 6
Options, save sync, notifications, quick settings, Settings, sort, statistics / profile / achievements and the Save vault open on the main screen and close with one B, the same companion below. Search opens, its keyboard covers the lower screen.
## 7
`gfxinfo`: Voltcap row untouched for 60 s: **2923 pictures drawn** (49 a second, 0.3 % late). PlayStation 2 12 s: 1442; Super Nintendo with the dashboard 12 s: 1441. So it is not the companions alone; D18 (home draws at rest, wontfix) is older. Right held 2.5 s: Voltcap row 33 % late (90th 36 ms), Record crate 19 % (20 ms), Circuit board 21 % (18 ms). No older build measured beside it.
## 9
The test app had this switch saved as off from earlier rounds, so the new default was not seen by itself; it was switched on for this step. Terminal, Arcade, Bubble home, Card binder: Settings and Achievements take ground, writing, accent and frame of the layout. step9_windows_on.jpg. **D627:** "Sort games" stays brown and orange in all four. d627_sort.jpg. **D628:** on the two pale ones "Rare" is light blue on pale (1.8 to 2.0 : 1) and the empty part of the progress meter can't be seen (1.0 to 1.1 : 1). d628_pale.jpg
Off: plain windows. step9_windows_off.jpg. NOT TESTED: the Save vault with the switch on, a confirm dialog, Pocket camera, Blades, TV room, Voltcap row, other themes, x1.3.
## 10
Battery (89 %) and storage (323 GB free of 1002.6) are real values; lists, charts and trophy shelf show the made-up library. Keys as under 3.
## 11
- D622 PASS: Arctic hub shows "Next to earn"; "every achievement earned" never came while some were open (0 of 120, 96 of 120).
- D623 PASS: the cue game shows no Size line, a single file shows its own.
- D626 in part: words are white on deep orange and readable; measured 3.9 to 4.3 : 1 in the tiles, the aim is 4.5. step1_lower_47.jpg (LIVE)
- NOT TESTED: D620 (the notes were too short to scroll), D619 (the log has no line for it), D621 (no Steam game), D625 (that quest was not on the screen), D624.

## New
D627, D628, D629, D630, D631. Next free number: D632.
**Going back:** this build doesn't know the value AUTO of `ach_place` and wrote CORNER. It was put back after the museum build was installed.

## Put back
All settings changed for this check were put back and compared; the comparison is in the museum check's results. One slip: after "Search" a tap hit the keyboard's own settings key and opened its settings page. Nothing in it was changed; the page was closed. Android's settings and the owner's Voltcap are unchanged.
