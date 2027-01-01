# Check of qa-846-21596cd (HW-61 steps 15, 14, 13) - 1 Jan 2027, AYN Thor

**QA (device): every picture here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 6793f09e...290e18 = the one given, on the PC and on the device. Installed with `install -r` over qa-924; it stays installed.
Android 13, 1920x1080 and 1240x1080, text size 1.0. Made-up library and masteries, launches blocked. Battery 87 to 86 %, 30 to 32 degrees. On the device 12:29:22 to 12:42:09, 13 minutes. **0 crashes.** The Flip 2 was not connected.

"Windows follow the home layout" was off in the test app (the museum build, run before, saves it as off; here it is on by default). Everything that depends on it was run again with it on; the pictures of windows and the R1 panel are from that second run. It was put back to off.

| Step | Result |
|---|---|
| 15 + Add, "Done" (D648, my D637) | **PASS** in Bubble home, Terminal, Pocket camera |
| 15 Side panels, lit row (D649, my D638) | **PASS**, both words 9.0 : 1 |
| 15 four backgrounds (D645) | PASS for the scene; no straight cut seen, but the home blurs them (D645 not proven); Cover tunnel stands still without a song |
| 15 File select, yellow file (D647) | PASS for the colours; its story: D652 |
| 14 Options in five layouts | PASS |
| 14 first page | **D650** (Library panel: no name), **D651** (Voltcap row: a hole), **D652** (File select: the story cut) |
| 14 Coverflow details > More (D638) | PASS |
| 14 six layouts' own windows (D640) | **PASS** |
| 14 R1 panel (D641) | **PASS** |
| 14 File select, Memory card without a save | NOT TESTED: the dashboard was on the lower screen when they were opened |
| 14 dashboard | Games PASS, **Music and Art FAIL: D653, D654** |
| 13 left | NOT TESTED, see the end |

## Step 15
- **D648:** "Done" stands whole at 862 to 948 of 1080. Down goes line by line to it, B closes the popup and Edit Home stays. The popup wears each layout's own paper. d648_done.jpg
- **D649:** Account, Cloud saves, Notifications, Music: dark on light green. d649_lit_row.jpg
- **D645:** d645_backgrounds.jpg. Mountains forming, no song: the same picture 5 s later. VOLT was put back.
- **D647:** d647_files.jpg

## Step 14
- **Options** in Voltcap row, Case stacks, Bubble home, Library panel, Disc station: a sign before every line (Voltcap row: its switches), nothing cut, down to the last line. step14_options.jpg
- **D638:** d638_more.jpg. **D640:** Settings, Sort games and Achievements in Rental shop, Cardboard box, Record crate, Storage boxes, Disc station, Game shelf. d640_windows.jpg
- **D641:** those six, and Terminal, Bubble home, Pocket camera but for Disc station: the same look, first press, R1 and L1 as before. d641_r1.jpg
- **Dashboard:** Games, Performance, Widgets, Details, Video, Guide filled. step14_dashboard.jpg

## New
The test library has pictures that can't be loaded (an address is known, no picture comes). D650, D651 and D654 show up there.
- **D650 (medium):** Library panel, a game's window, first page and Options: **the game's name is missing**, the banner is empty. The same after 6 s and without the made-up facts. Super Metroid, without such a logo, has its name. `WinScenesHomes2.kt`, LibraryPage: `ctx.logo?.let { SlotImage } ?: name` has nothing for a logo that fails. The museum branch has `LogoElseName` for this (871, D809); this branch has none. The same game on the museum build shows its name. d650_no_name.jpg
- **D651 (small):** Voltcap row, a game's window: a hole of about 86 px between the name and the console, for both games tried, the same after 6 s. The museum build has none. d651_gap.jpg
- **D652 (small):** File select, a game's window: the story stops in the middle of a sentence ("Synthetic text in the isolated QA"), with room for more below. Three games of three with a longer story. `WinScenes.kt`, FileCardBack: a plain Text with maxLines; the museum branch uses `StoryPreview` with whole sentences. d652_story.jpg
- **D653 (small):** dashboard, Music with nothing playing: one faint line in a large dark page, the record and the own music apps of 845 never come. The music layout is "Lyrics stage", the default: `SecondScreenHome.kt` draws LyricsStage for it, only the other layouts reach `MusicNothingYet`. The museum branch has the same (D996 there). d653_d654_dashboard.jpg
- **D654 (small):** dashboard, Art, the same game: its name on plain black, not on its console's colour; the same after 3.5 s. Achievements show no sign where a badge can't be loaded. `ArtPage` takes the picture without asking whether it failed; the museum branch leaves failed ones out (`StyleArtFailed`, 884, D868) and shows the console there. d653_d654_dashboard.jpg

Next free number: D655.

Seen once, not again: in File select, right after eleven touches at the right edge of the lower screen, Right on the D-pad did not move the files (four presses). Two later tries, one with a touch on the lower screen before, were fine.

## Step 13: what is still left
NOT TESTED: step 14's free slots, played games (this build has no `playfix`: lists, "started last", four picks, D624, D625 with a played game), a game with several pictures (the library has one each), a song's keys by touch (the made-up song doesn't reach the lower screen: "Nothing is playing"), Open manual with a manual, the guide pick in Bubble home in full (it opens; "Loading guide..." after 1.4 s), the folder icon, ten games in more layouts, D634 at rest in Pocket camera, the lower screen at the largest text, popclip.sh, the battery comparison (20 minutes) and the dashboard's rest, a confirm dialog and more themes, D619, D620, D621.

## The owner's request (1 Jan 2027, in the chat): a play calendar. NOT STARTED
Owner's words: "Maybe also add a calendar to the app with like a hot streak of playing games and on which day what I did; it can be previewed either as a 2nd screen thing or a new thing like a widget or like a thing like Save Vault", then: "Or just write it in the handoff or the md".
- **What it is:** a month with a mark on every day something was played, a flame with the days in a row; a day chosen (D-pad and touch) shows what was played that day and how long.
- **Where (the owner left it open, ask before choosing):** a page of its own like Save Vault, a page of the second screen, a widget on the Widgets page. Suggestion: one page of its own first, then the same month small as a widget and on the second screen.
- **Already there:** `PlaytimeStore.loadSessions()` has game, start and length of each session (the newest 3000, so old days can be missing: say so, never show them as "not played"); `YearRecap` and the Stats page count days in a row; `StatsExclusions` and the recap's hidden games must be left out here too; other handhelds' sessions come in by `OtherDevices` / recapOtherDevices. Achievements have their own dates and could stand on the day.
- **Mind:** sessions over midnight, the clock format and first day of the week as Android has them, the year change, an empty month (EmptyState), single-screen handhelds, x1.3 text; nothing made up for days without data. Made-up days for QA: `voltcap_test_playfix on`.

## Put back
All settings changed were put back and compared with the very first state before the museum build. Left in the test app: counters, time stamps, which Settings page was open last, and `ach_place`, which this build turns from AUTO into CORNER (known since qa-842; set to AUTO again, it becomes CORNER again). Android's settings are the same as before. The owner's Voltcap was not touched.
