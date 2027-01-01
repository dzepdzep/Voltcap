# Check of qa-921-60c34f4 (HW-118, HW-117) - 1 Jan 2027, AYN Thor

**QA (device): every picture here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 e9486d61...68df3b = the one given, on the PC and on the device. Installed with `install -r` over qa-844; it stays installed.
Android 13, 1920x1080 and 1240x1080, clock 24 hours, text size 1.0. Made-up library and masteries, launches blocked. Battery 87 %, 25 to 27 degrees. On the device 09:07:15 to 09:21:10, 14 minutes. **0 crashes.** The Flip 2 was not connected: its points stay open.

| Point | Result |
|---|---|
| 118.1 icons beside the words | PASS: Sort games, Status, Emulators, + Add, Elements, Options. One emulator's own picker, popclip NOT TESTED |
| 118.2 pages without an account (D972) | PASS for Achievements; Profile, RomM, Steam NOT TESTED |
| 118.3 recap (D973) | PASS for month and week; "Last year" NOT TESTED |
| 118.4 Timeline (D974) | PASS |
| 118.5 lower screen while a game runs | NOT TESTED (launches blocked) |
| 118.6 | Who is playing? and Resume home PASS; What's new, a guide's chapters NOT TESTED |
| 117.1 chosen tab in view (D966) | **FAIL for What should I play?**; Settings and a home's strip PASS |
| 117.2 long popups (D967) | PASS; popclip NOT TESTED |
| 117.3 times (D968) | PASS at 24 hours |
| 117.4 Game shelf (D969) | PASS for the dark box; a scan arriving NOT TESTED |
| 117.5 popups at rest (D970) | PASS |
| 117.6 museum plaque (D971) | PASS |
| 117.7 memory, late frames (D965, D137) | not better, three runs |
| HW-115, 114, 111, 110, 109 leftovers | NOT TESTED, no time left |

## HW-118
- **1 PASS:** each line has its icon, nothing cut, the D-pad reaches the last line and comes back. hw118_icons.jpg
- **2 PASS for Achievements:** "Connect RetroAchievements" is lit when the page opens, A opens Settings, Accounts, on RetroAchievements, B goes home, no window behind. Nothing was signed in or out. d972_connect.jpg
- **3 PASS:** the empty month and week show "Last month" and "Last week", lit; A goes to December and to 21 - 27 Dec; L2 changes the stretch. The year page was opened by touch on 2026; the first A after a touch only lit the button. d973_recap.jpg
- **4 PASS:** one big row, names whole, "Never played" once; by release year the small rows as before; put back to Last played. d974_timeline.jpg
- **6:** hw118_who_resume.jpg

## HW-117
- **1 FAIL (D966):** six times R1, Travel stands whole. Closed and opened again: the page is Travel's ("Packing your bag?"), a game is lit, but the strip shows Continue Adventure to Battery Saver, Travel is out of sight. Seen twice, and the same 4.6 s after opening. d966_travel.jpg. Settings (Accounts) and the category strip of Tiles (Nintendo 64): up, down, the chosen one stays in view. hw117_strips.jpg
- **2 PASS:** Sort games filmed down to "Critic score" and back. d967_popups.jpg
- **3 PASS:** "1 Nov 2026 11:00" beside a 24-hour clock. d968_times.jpg
- **4 PASS:** fresh start, filmed: dark box for about 0.3 s, then the case; the next three games never dark. d969_shelf.jpg
- **5 PASS:** Sort open for 10 s: 1 frame. + Add in Pocket camera: 193 in 4 s and 573 in 10 s. That is the spark on the header's line (VoltageLine: 1.6 s of every 4 s, about 192 frames at 120 a second); nothing else draws. In Voltcap row the home behind it draws as well (675 in 4 s). d970_rest.jpg
- **6 PASS:** first and second picture by R1, both plaques whole; the row of buttons only at the entrance. d971_plaque.jpg
- **7 not better:** fresh start, Case stacks, All, Right held 2 s five times, a minute of rest. Three runs, a fourth did not fit into the 15 minutes. 15 holds: 79 to 99 % late, 50th 42 to 77 ms. Right after the holds 623, 567, 489 MB (average 560; qa-918 528, qa-917 517), a minute later 368, 364, 368. The case at the end is whole each time; the holds were not filmed. d965_stacks.jpg

| Build, run | When | Java Heap | Native Heap | Code | Stack | Graphics | Private Other | System | TOTAL PSS | TOTAL RSS |
|---|---|---|---|---|---|---|---|---|---|---|
| 921 A1 | start | 23 | 41 | 22 | 1 | 84 | 7 | 7 | 185 | 315 |
| 921 A1 | after | 48 | 432 | 23 | 2 | 97 | 9 | 12 | 623 | 767 |
| 921 A1 | minute | 28 | 206 | 23 | 1 | 89 | 9 | 12 | 368 | 512 |
| 921 A2 | start | 20 | 39 | 22 | 1 | 63 | 7 | 7 | 160 | 290 |
| 921 A2 | after | 43 | 374 | 22 | 2 | 107 | 8 | 10 | 567 | 701 |
| 921 A2 | minute | 30 | 204 | 22 | 1 | 87 | 8 | 10 | 364 | 498 |
| 921 A3 | start | 20 | 40 | 22 | 1 | 64 | 7 | 7 | 161 | 290 |
| 921 A3 | after | 30 | 315 | 23 | 2 | 101 | 8 | 10 | 489 | 623 |
| 921 A3 | minute | 35 | 203 | 23 | 2 | 88 | 8 | 10 | 368 | 501 |

## New
Nothing. Next free number: D975.

## Put back
All settings changed were put back and compared. Left in the test app: counters, time stamps, and a mark that the 2026 recap has been looked at. Android's settings are the same as before. The owner's Voltcap was not touched.
