# Check of qa-893-00a60a9 on the AYN Thor (HW-100, HW-96, HW-90, HW-89, HW-88, HW-26) - 30 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 ecf7fe53...5d82 = the one given, signer 4d133dde.

# Retroid Flip 2: NOT RUN
It was not connected. **HW-100 points 1 to 4, 7 and 8 stay open for it.** 1 to 4 were tried on the Thor as an extra, see below; that does not replace the Flip 2.

# AYN Thor
Android 13, main screen 1920x1080 at 389 dpi, lower screen 1240x1080 at 369 dpi. On the device from 08:23:48 to 08:54:39, about 31 minutes with putting back. Battery 62 to 76 % (charging), 18 to 26 degrees. Installed over the old QA app (0.6.72-qa, same signer) with `install -r`, checksum on the device the same. Made-up library and covers, "Who's playing?" passed, launches blocked. **0 crashes.**
The owner's apps show in some pictures; those stay on the owner's PC. Another program on the PC restarted the adb server every minute or so; the steps ran on the device itself, and any step that was hit was finished or run again.

## HW-100
- **5 PASS in part (D902).** Art page, showcase look: Metroid Fusion's logo can't be loaded, its name stands there; eight games looked at, every one has a logo or a name. Wall: the count is whole at the normal text size. **Wall at large text: NOT TESTED.** The lower screen follows Android's own text size, not Voltcap's (SUMMARY says so), Voltcap's largest text changes nothing there, and a check may not change Android's settings. hw100_5_art_wall.jpg
- **6** see the older points below.
- **7 NOT TESTED (D513).** Settings > Performance says the tuner can't work here ("needs the handheld's own root service"), so the QA app shows no CPU floor on the Thor. hw100_7_tuner.jpg
- **8 PASS on the Thor:** 0 crashes.

## Older points for the Thor
- **HW-89.1 PASS (D852 verified).** Showcase look, all eleven pages over a busy picture: nothing under the arrows, words readable; with the player on the Art page the logo is above, the player below. hw89_1_pages.jpg
- **HW-89.2 PASS.** A game without any picture: the console's picture and colours; Achievements, Guide and Video say in one note that there is nothing yet. hw89_2_no_pictures.jpg
- **HW-89.3 PASS with a short title (D853 verified).** All four players: title and artist together, Stage's status line clear of text and keys, "Turn on lyrics" not tight under the play key. **A long title: NOT TESTED** (the made-up song has one fixed title). hw89_3_players.jpg
- **HW-89.4 PASS in part (D856 verified).** All three keys whole; the pad lights each. **That they work: NOT TESTED**, this build can't control music. hw89_4_widget_keys.jpg
- **HW-89.5 PASS (D855 verified) but for D904.** Theme Lobby, both looks, all eleven pages. hw89_5_lobby.jpg
- **HW-90.5 NOT TESTED.** That page only comes with a started game, which the QA app blocks. The Performance page had every reading, so there was no "Why n/a?" to open.
- **HW-96.5 PASS on the lower screen.** Twin icons up and down, Twin showcase left and right: the choice follows the finger, the upper screen shows the same game. On film. hw96_5_twin.jpg
- **HW-88.1 PASS.** Ten starts with Right or Left held at once, Case sides on: Case flow 4, Case stacks 3, Game shelf 3.
- **HW-26 PASS at x1.0**, but D905. Clock whole beside the page name; very long game names, console lines, filter labels and list titles never end in an ellipsis; the four folder looks with a long name and no cover neither; a tap picks the game on the upper screen. hw26_long_names.jpg. **NOT TESTED:** x1.3 (as for the Wall), a picked achievement's own page, picking a game in a folder by pad.
- **HW-19 NOT TESTED.** It needs games started in the owner's real Voltcap.

## Extra, on the Thor only
- **HW-100.1 FAIL by touch (D906).** "Continue playing" is empty. It opens and says so in Cube menu's Classic look (pad), Pocket Quest and Artwork library (touch), Library (pad). **A tap on it in Library, Live tiles, Console stack and Cross menu lands in Nintendo 3DS.** R2 passes over it in all three homes tried. Hub look not tried.
- **HW-100.2 PASS for the swipes.** Left = next, right = last headline, no browser. The card also turns by itself every few seconds. A tap was not tried (it opens a web page). No picture: it shows other people's headlines.
- **HW-100.3 FAIL (D907).** Ten windows, very long name. Fine: Bar, Custom, Game shelf, Grid. d907_windows.jpg
- **HW-100.4 FAIL (D908).** Fine: Green Core's key hints, Rental shop, File select. d908_homes.jpg

## New
- **D904, small.** Lower screen, look with tabs and bar, theme Lobby, Details: the console's name is dark blue on the dark picture, measured 1.8 : 1 (5.9 : 1 in the showcase look). d904_details_lobby.jpg
- **D905, medium.** Lower screen by pad: Down on the last row that shows goes to the bottom bar. Only the first 4 of 120 achievements can be reached, in both looks, three runs of three. On the Games page the folders then scroll while the highlight stays on the bar. d905_pad_leaves_list.jpg
- **D906, small.** D899 by touch, see HW-100.1. Library three taps of three, the other homes one each. d906_empty_by_touch.jpg
- **D907, small.** Largest text, windows on the Thor. Rental shop: the key says "RENT &", the Achievements page has no list. Hero: no list, "achieveme" cut. Night: "EARN / ED". Timeline: the console line cut in half. Airy and Discs: half a line of the list.
- **D908, small.** Largest text, homes on the Thor. Memory card: console name and game name run into each other. Panels and Green Core: "next channel" and "GAMES" under the status bar. Channel grid: the name plate covers the clock.

A wish: a QA hook for the lower screen's text size (WithTestScale inside its window) would open HW-100.5's Wall and HW-26 at x1.3.

## Put back
- The 757 Voltcap settings of the start compared with the end: no value differs. The put-back writes every one down, also those that had only been a default before. What else differs are counters, time stamps, the last open Settings page, where the Cube menu was last, and lookups the app made about the made-up games.
- The 32 made-up games, covers and all my other files are gone from the test app and the device; the test app's 6 files of before are there (its charge log has new lines, its screen note is new).
- Brightness, screen timeout, rotation, font size, density, Wi-Fi, Bluetooth, do not disturb and volume (4) as before.
- The QA app is now 0.7.2-qa instead of 0.6.72-qa.
- Production Voltcap 0.7.2 was not opened for a test and is in front again.
