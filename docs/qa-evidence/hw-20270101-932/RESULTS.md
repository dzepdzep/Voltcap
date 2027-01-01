# Check of qa-932-7eebdff (HW-126, HW-127, HW-123, HW-125) - 1 Jan 2027, AYN Thor

**QA (device): every picture here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 15c446f4...be5fae4a = the one given, on the PC and on the device. Installed with `install -r` over qa-846.
Android 13, 1920x1080 and 1240x1080, text size 1.0. Made-up library, play time and masteries, launches blocked. Battery 86 %, 26 to 27 degrees. On the device 13:59:24 to 14:12:53, 13.5 minutes, and a second time for HW-127 with the owner at the Thor, 14:27:56 to 14:41:09, 13 minutes. **0 crashes.** The Flip 2 was not connected: its points stay open.

| Point | Result |
|---|---|
| 126.1 Case stacks, Right held, all against nogpu (D137, D965) | measured, three turns: **no difference between the two, and both are fast: 24 to 37 % late, sync+upload 0.5 to 0.7 ms. qa-924 had 99 % and 18.4 ms** |
| 126.2 cases in Case stacks, Case flow, Game shelf | PASS: after Settings and back and after another theme as before |
| 126.3 play calendar | PASS by pad and by touch, empty page too; popclip NOT TESTED |
| 126.4 "Play streak" on the home screen | Voltcap row PASS. **Tile home FAIL (D999).** Found on the way: **D998** |
| 126.5 calendar on the lower screen's widget board | PASS, three sizes, a press opens it, taken off again |
| 126.6 Stats (D995) | NOT TESTED: the card is further down than my picture |
| 126.6 lower screen, Music with nothing playing (D996) | PASS |
| 127.1 PXPlay: "Which widget?", Android's question, PXPlay's own page | PASS, the owner allowed it and picked a PS5 game |
| 127.2 "Is this the game?", the game in the library, its window | PASS; **its own cover and story: NOT TESTED** (the made-up ones stood in their place) |
| 127.3 Play, blocked | PXPlay is not started: PASS. **The key it would press: NOT TESTED, the log line never comes (D1000)** |
| 127.4 cancel in PXPlay's page, B on the cards | PASS, nothing left behind |
| 127.5 a widget for the board (D997) | PASS: cancelled leaves nothing, a clock lands on the board. **Found on the way: D1001, the clock stayed empty once** |
| 127.6 PXPlay in the calendar | NOT TESTED: not asked of the owner |
| 123.1 a search that fits nothing | PASS in five homes; Twin desk has one line instead of the card |
| 123.2 an empty category | PASS |
| 123.3 | NOT TESTED: the library is not empty |
| 123.4 badges, Panels | PASS |
| 125.1 "More" | PASS by pad and by touch; Cube menu: see the note |
| 125.2 Move & resize | PASS |

## HW-126.1: all against nogpu
`held925.sh` as it is in the branch, made-up covers, category All, Right held 2 s, modes `all` and `nogpu` in the order all nogpu, nogpu all, all nogpu. The games do move (looked at once by itself). From `framestats.py --stages`, milliseconds per picture; the six framestats files are here.

| Turn | Mode | Pictures | Late | Picture | wait | compose | sync+upload | draw commands | show | slow uploads | PSS MB |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | all | 233 | 36.9 % | 21.2 | 6.8 | 4.5 | **0.5** | 2.5 | 2.5 | 0 | 404 |
| 1 | nogpu | 251 | 27.1 % | 18.0 | 5.2 | 2.2 | **0.6** | 2.2 | 2.4 | 2 | 475 |
| 2 | nogpu | 260 | 23.9 % | 17.2 | 4.3 | 2.2 | **0.6** | 2.3 | 2.4 | 0 | 435 |
| 2 | all | 264 | 24.6 % | 16.2 | 4.5 | 2.0 | **0.5** | 2.2 | 2.4 | 0 | 424 |
| 3 | all | 265 | 24.5 % | 15.1 | 2.6 | 1.9 | **0.5** | 2.3 | 2.5 | 0 | 522 |
| 3 | nogpu | 266 | 25.2 % | 15.8 | 4.5 | 1.9 | **0.7** | 2.3 | 2.4 | 3 | 394 |

- **The pair shows no difference in late pictures.** The one thing that always points the same way is small: slow uploads 0, 0, 0 with the new way, 2, 0, 3 with nogpu. Memory goes both ways. The very first run after the start (turn 1, all) is the slowest, in composing.
- **Against qa-924, the same script, the same made-up library and the same day, it is much better:** `all` there 95 pictures in the 2 s, 98.95 % late, 64.8 ms, sync+upload 18.4 ms; here 233 to 265 pictures.
- Why nogpu is fast too, as far as the code tells: `nogpu` only switches off `gpuPicture`. Update 929's other half, the narrower buffers in `StyleCaseStacks.kt` (as wide as the spine, not the whole case), stays on in both modes. So nogpu is not the whole old way, and the gain most likely comes from the buffers. Not proven by itself: a mode with the old width would do that.

## The rest of HW-126
- **126.2:** Super Nintendo in the three layouts: at once, after Settings > Theme and back, after the theme Terra type, one game further. Cases, spines and names the same each time; no blur, no wrong colour, no blank spine. Case stacks with nogpu looks the same. hw126_cases.jpg
- **126.3 by pad (made-up play time):** Left a day (1 January to 31 December, the month follows), Up a week, L1 and L2 a month back, R1 a month on, Y today, R1 in the newest month stays. October: "Not known, Voltcap's notes begin on October 25, 2026". A goes into the day's games, Down to the next, A opens the game's window, B comes back step by step. hw126_calendar_pad.jpg
- **By touch:** Stats > "2 days in a row" opens it, B goes back to Stats with that card lit. A swipe changes the month, a tap picks a day, a tap on a game opens its window. hw126_calendar_touch.jpg
- **Without play time:** "No streak yet", "Nothing here yet", "No play this month"; Stats the same. hw126_calendar_empty.jpg
- **126.4 Voltcap row:** the part stands whole at the upper right, on no other writing; a tap opens the calendar; the red cross takes it off. hw126_streak_row.jpg
- **D999 (new), Tile home:** + Add ticks "Play streak" and Edit Home shows it, but over the console names (Sega Saturn, Nintendo Wii, Xbox 360). After Done it isn't on the home screen at all, looked at twice. In `LauncherScreen.kt` a part that finds no free place (`part !in autoHere || part in spots`) is drawn only while editing. So you add it, see it, and it is gone without a word. d999_tile_home.jpg
- **D998 (new):** Start ends Edit Home as its hint says, but the same press also opens the lit game's Options. Every time it was tried: Voltcap row, Tile home, and Edit Home with nothing changed. From the code: Edit Home saves on the press, the home screen then acts on the release (`LauncherScreen.kt`, `Key.ButtonStart`). Whether older builds do it was not looked at. d998_start.jpg
- **126.5:** Compact (flame and seven days), Normal and Expanded (with the month), whole in each. It is added at the end of the board, below what you see: after + Play calendar nothing seems to happen until you scroll. A press opens the calendar on the main screen. hw126_widget.jpg
- **126.6 D996:** the record, the sign, the line and the music key. hw126_music.jpg

## HW-127: PXPlay 9.0.0 is on this Thor
- Reading only: two widgets, `PxPlayConsoleWidgetReceiver` and `PxPlayGameWidgetReceiver`; none of them in use before.
- Settings > Library > "PXPlay games" > card "Which widget?": **"Console Remote Play" and "Start PS5 game"; the second is the one for a game.** The first one is lit when the card opens.
- B on the card: back in Library, nothing added.
- "Start PS5 game" > Android asks "Create widget and allow access?" for Voltcap QA, with a box "Always allow". Sent away with Back; CREATE was not pressed. Afterwards the QA app holds no widget in `dumpsys appwidget`, here and at the end. hw127_pxplay.jpg

**Second time, the owner at the Thor.** Names of their games and their PXPlay profile are left out here and covered in the pictures.
- **127.1:** the owner pressed CREATE in Android's question. PXPlay's own page "PXPlay Game Widget" follows: profile, console, "Choose a game" (their games with covers), what a tap does, Save. Then Voltcap's card. From the second time on Android no longer asks: the QA app then stood in the list of permissions of `dumpsys appwidget`.
- **127.2:** after Save the card "Is this the game?" shows the right name by itself, PlayStation 5 chosen, "Add" lit (read by me with a second game; the first one the owner added). The added game is in the library under "PlayStation 5" and was announced as "New arrival". Its window: no "Emulator for", no "Achievement matching", "Remove shortcut" is there. Cover, story, year and trophies in the pictures are the QA app's made-up ones, they came back with the made-up pictures switched off too: whether the real ones are found is open. Small: "App settings" says "Android's page for its emulator", this game has none. hw127_game.jpg
- **"Remove shortcut"** asks for a second A, then the game and its widget are gone. In the QA app its "first seen" and the made-up cover and match stay written down under its key.
- **127.3, D1000:** Play pressed in two home screens: "LAUNCH blocked (isolated QA app) startGame widget:..." and PXPlay stays closed, but never "LAUNCH planned widget". By the code: that line is written in `GameLauncher.launch`, and `startGame` (LauncherScreen.kt), `vm.launch` and `vm.launchNow` (LauncherViewModel.kt) end before it in the isolated QA app. So the step can't be done with this build.
- **127.4:** Back in PXPlay's page (the owner), B on "Is this the game?" (me, after Save): no second widget in `dumpsys appwidget`, still one game under "PlayStation 5".
- **127.5, D997:** Second screen tools > "Add a widget from another app...": my tap opened PXPlay's widget for the console (the neighbour of the one for a game), its settings page came up, Back: nothing added. Then "Digital clock": lands last on the Widget Board. d997_board.jpg
- **D1001, seen once in two tries:** added at 14:35:05, the clock's card was still empty at 14:36:27; opening Edit drew it, and it stayed drawn after Done and on other pages and back. Added a second time it was drawn when I came to the page. The cause is not known.

## HW-123 and HW-125
- **123.1:** "zzz": Hero, Grid, Panels, Dashboard: the card with the magnifying glass, "No games match", whole. Twin desk says it in its line at the foot, without a card. B brings the games back (seen in Twin desk). hw123_no_match.jpg
- **123.2:** Favorites with its only favourite taken away: "Nothing in this category yet. L2 and R2 take you to the next category." R2 goes on. The favourite was made and removed for this. hw123_empty.jpg
- **123.4:** Look: Badges: "10 % - 5 pts" directly under the name. Panels: "Systems" reads (about 6 : 1). hw123_badges.jpg
- **125.1:** Arcade cabinets, Cube menu, Case stacks: Down reaches More, A opens it, the page stays where it is, Down goes to the first option, by touch one tap. Note: in Cube menu a paragraph of six lines about the Hub look still stands above the short one. hw125_more.jpg
- **125.2:** by pad the buttons as small pictures, whole; after a touch they are gone. hw125_move.jpg

## Put back
Every setting back to the state before, compared one by one; the streak part, the calendar widget and the favourite taken off again, the made-up library and my files removed, Android's settings unchanged. **One trace:** the QA app now has the theme written down as VOLT where nothing stood before. VOLT is what it uses without that entry, so nothing looks different. The real Voltcap 0.7.2 was not touched, its date is the same. Afterwards qa-847 was installed for its own check.
After the second time: game, clock and the widget permission taken back (`appwidget revokebind`, for the QA app only; before, it had none), files and Android's settings compared: as at the start. The QA app keeps three entries under the removed game's key (see 127.2). **On the Thor now: qa-932-7eebdff.**
