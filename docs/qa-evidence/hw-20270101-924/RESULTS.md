# Check of qa-924-c4f3442 (HW-124, HW-121, HW-122, HW-120, HW-119) - 1 Jan 2027, AYN Thor

**QA (device): every picture here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 5afede67...8853bd3 = the one given, on the PC and on the device. Installed with `install -r` over qa-921.
Android 13, 1920x1080 and 1240x1080, clock 24 hours, text size 1.0. Made-up library and masteries, launches blocked. Battery 87 %, 27 to 30 degrees. On the device 12:15:19 to 12:28:07, 13 minutes. **0 crashes.** The Flip 2 was not connected (looked again at the end): its points stay open.

| Point | Result |
|---|---|
| 124 why the handheld wakes at 80 % | Thor: no wake at 80 % in its records, the charger stays plugged. Reading only, PRODUCTION, its own part below. Flip 2 NOT TESTED |
| 121.1 Travel in view (D966) | **PASS**, three times by pad, three times by touch |
| 121.2 (4:3) | NOT TESTED, not for the Thor |
| 122 Case stacks, Right held (D137, D965) | measured: **sync+upload is the slow stage; without the mirror or without the depth it is gone** |
| 120.1 twelve backgrounds | PASS: all twelve are the scene, none the plain fallback. Straight cuts: none seen, but the home blurs them, so D982 to D984 are not proven. Eight move at rest, three more with a song, Mountains forming not seen moving |
| 120.2 long song name | NOT TESTED: the test song's name is short |
| 120.3 File select | PASS; popclip NOT TESTED |
| 120.4 four homes | PASS; the name in Orbit deck stood on one line |
| 119.1 Options in six layouts | PASS; popclip NOT TESTED |
| 119.2 first page | PASS |
| 119.3 lower screen | PASS but for Music (D996); the taps on a folder and a music app NOT TESTED |
| 119.4 Timeline with News at its foot (D975) | NOT TESTED: no News came to the foot |
| 119.5 Coverflow details (D981), Stats | D981 PASS, the numbers on one line PASS but for D995 |
| 119.6 large text | NOT TESTED, not set |
| 118.3 "Last year" | PASS, with a note |
| 117.4 a scan arriving | NOT TESTED: nothing visible came on the front of the case in the film |
| 111.5 a minute in the museum | 36 s in a row without one drawn picture; one movement in the middle, see below |
| 118 1, 2, 5, 6; 117.2; 115; 111.8; 109.3; 107; 106; 105; 102; 90.5 | NOT TESTED, no time left |

## HW-122: where the time of a late picture goes (D137, D965)
`held925.sh` as it is in the branch, made-up covers, one run. vqa.sh's hat on the Thor's pad moves the games (looked at once by itself). Case stacks, category All, Right held 2 s; one = Super Nintendo; flow = Case flow, All. Milliseconds per picture, from `framestats.py --stages`:

| Mode | Pictures drawn | Late | Picture | wait | compose | record | queue | **sync+upload** | draw commands | show | slowest | PSS MB |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| all | 95 | 98.95 % | 64.8 | 28.6 | 2.5 | 0.4 | 0.5 | **18.4** | 2.3 | 2.7 | sync+upload | 426 |
| one | 250 | 22.8 % | 12.7 | 0.3 | 2.2 | 0.8 | 0.1 | 0.4 | 1.9 | 2.9 | show | 407 |
| nomirror | 199 | 40.7 % | 17.6 | 3.3 | 1.7 | 0.3 | 0.2 | **0.4** | 1.9 | 2.5 | show | 481 |
| nodepth | 265 | 25.7 % | 17.9 | 2.8 | 1.7 | 0.7 | 0.1 | **0.5** | 4.0 | 3.0 | draw commands | 383 |
| nowarm | 94 | 98.94 % | 61.1 | 27.0 | 2.8 | 0.8 | 0.5 | 18.6 | 2.9 | 2.6 | sync+upload | 400 |
| flat | 143 | 58.0 % | 29.4 | 13.5 | 1.5 | 0.2 | 0.2 | 0.6 | 2.1 | 2.6 | show | 408 |
| flow | 294 | 15.3 % | 9.6 | 0.2 | 1.3 | 1.0 | 0.1 | 0.4 | 1.9 | 2.9 | show | 531 |
| all2 | 93 | 97.85 % | 60.5 | 28.5 | 1.9 | 0.6 | 0.5 | **18.7** | 2.6 | 2.6 | sync+upload | 510 |

(input and layout are 0.0 everywhere.)
- **Slowest stage in `all`: sync+upload, 18.4 ms.** The 28.6 ms of wait are the picture waiting for the ones before it.
- **Clearly better: nodepth (26 % late) and nomirror (41 %), then flat, that is "Cases in 3D" off (58 %).** In all three sync+upload falls to 0.4 to 0.6 ms. Android counts slow picture uploads as well: 65 of 95 in all, 3 of 265 in nodepth, 27 of 199 in nomirror, 37 of 143 in flat, 0 in one and flow.
- **nowarm changes nothing:** the fronts made ahead are not the cause.
- **all and all2 do not differ** (99 and 98 %, 64.8 and 60.5 ms), so the order of the modes doesn't explain it. The memory does: 426 MB, then 510 MB.
- One run of each mode. No fix tried, no guess at the cause.

## HW-121 and the others
- **121.1 PASS (D966):** six times R1, closed, opened again: Travel stands whole at 1455 to 1598 of 1920 and is underlined, each of the six times; L1 goes back to Battery Saver. Moved away by a finger, the strip stays there, also 2.5 s later. Settings (Accounts), Library and Live tiles (Mega Drive): up, down, the chosen one stays. d966_travel.jpg, hw121_strips.jpg
- **120.1:** each background twice, 1 s apart, behind the Voltcap row, which blurs them. 20 s at rest: Summer festival 444 pictures, 0 late, 50th 7 ms; Cover tunnel 414, 0 late, 50th 5 ms. Cover tunnel, 16-bit cartridge and Handheld stand still without a song and move with the made-up one. Mountains forming: the same picture 1 s later (and 5 s later with qa-846, no song), though its text says it "forms and erodes slowly by itself": not looked at with a song. VOLT was put back. hw120_backgrounds.jpg
- **120.3:** the yellow file dark writing, the green one white, Details and Options readable. hw120_files.jpg. **120.4:** hw120_homes.jpg
- **119.1:** a sign before every line (Voltcap row: its switches), down to the last line and up again in all six; A on "Status" opened Status. hw119_options.jpg, hw119_open.jpg
- **119.2:** the story ends with a whole sentence in all six; a game without one shows none.
- **119.3:** Games, Details, Performance, Widgets, Art, Video and Guide filled. hw119_lower.jpg
- **119.5:** More open in Coverflow details: the name stays above the keys. d981_more.jpg. Stats shows four numbers here (the fifth needs a game marked as finished), on one line.
- **118.3 PASS:** "Last year" opens 2026, "The year before" goes to 2025 and 2024. Note: opened by touch, the first A changes nothing on the screen (the pictures before and after are the same), only the second one lights and presses the button. hw118_last_year.jpg
- **111.5:** `drawn` 19 from 12:26:33 to 12:26:49, then 287, then 287 until 12:27:33. At about 12:26:51 the view turned and moved a little for some 5 s. No command of this test ran then; whether a hand or the stick did it is not known. hw111_still.jpg

## HW-124, AYN Thor: PRODUCTION evidence (the published Voltcap 0.7.2), READING ONLY
Nothing was changed, started, stopped or cleared. This part is not QA-app evidence.
1. Android: plugged in (AC), status 4 (not charging), 87 %. Android lights the screen on every plugging and unplugging (mWakeUpWhenPluggedOrUnpluggedConfig=true). logcat reached back to the last screen-off only.
2. Battery history, from 31 Dec 18:55: the level stayed between 90 and 87 %, so **78 to 82 % is not in it**. Wakes it names: `android.server.power:PLUGGED:false` twice (the cable pulled), `android.policy:KEY` three times, `android.policy:LID` once. About 2 minutes after each plugging-in the status goes charging, then not charging, with no unplugging and no screen change.
3. Switches: `battery/input_suspend`, `battery_charging_enabled`, `charge_control_end_threshold` do not exist here. `usb/online` 1, `qcom-battery/restrict_chg` 1, `restrict_cur` 1000, `charge_control_limit` 17 of 17. AYN's own 80 % limit is off.
4. Voltcap's own charge log (from 30 Dec 08:20) has the level reaching 80 % three times that day:

| Time | Screen | What happened |
|---|---|---|
| 09:02 | off in every row from 09:25 on | stopped, current 0, "charger" the whole time until the cable was pulled at 12:34 |
| 13:49 | on, in use | the same |
| 19:19, fast charging | off in every row until 19:59 | the same |

**Result:** on the Thor the stop leaves the charger plugged in, so the Flip 2's loop (`input_suspend`, "not plugged", screen on) is not there. In the two recorded stops with the screen off no wake is found (the log has one row a minute; the screen's own time-out is 30 minutes). **What woke the owner's Thor at 80 % is not explained by these records.** Noted only: the log has no rows for 13 hours after 30 Dec 19:59, and the level stood at 90 % the next morning.
**Flip 2: not connected, not read.**

## New
- **D995 (small):** Stats, nothing played: the card "Play something and it shows up here" touches the row of numbers above it, no gap. Every other card there has 12 dp above it; `StatsContent.kt` has no Spacer before `if (nothing) ShelfCard`. d995_stats.jpg
- **D996 (small):** lower screen, Music with nothing playing: a note and one line in a large dark page; the record and the own music apps of update 922 never come. The music layout is "Lyrics stage", which is the default: `SecondScreenHome.kt` draws LyricsStage for it, and only the other layouts reach `MusicNothingYet`. hw119_lower.jpg (second picture)

Next free number: D997.

## The owner's request (1 Jan 2027, in the chat): a play calendar. NOT STARTED
Owner's words: "Maybe also add a calendar to the app with like a hot streak of playing games and on which day what I did; it can be previewed either as a 2nd screen thing or a new thing like a widget or like a thing like Save Vault", then: "Or just write it in the handoff or the md".
- **What it is:** a month with a mark on every day something was played, a flame with the days in a row; a day chosen (D-pad and touch) shows what was played that day and how long.
- **Where (the owner left it open, ask before choosing):** a page of its own like Save Vault, a page of the second screen, a widget on the Widgets page. Suggestion: one page of its own first, then the same month small as a widget and on the second screen.
- **Already there:** `PlaytimeStore.loadSessions()` has game, start and length of each session (the newest 3000, so old days can be missing: say so, never show them as "not played"); `YearRecap` and the Stats page count days in a row; `StatsExclusions` and the recap's hidden games must be left out here too; other handhelds' sessions come in by `OtherDevices` / recapOtherDevices. Achievements have their own dates and could stand on the day.
- **Mind:** sessions over midnight, the clock format and first day of the week as Android has them, the year change, an empty month (EmptyState), single-screen handhelds, x1.3 text; nothing made up for days without data. Made-up days for QA: `voltcap_test_playfix on`.

## Put back
All settings changed were put back and compared. Left in the test app: counters, time stamps and which Settings page was open last. Android's settings at the end as at the start (`is_show_floatingIcon` was 1 for a while: AYN's own com.odin.gameassistant; back to 0 by itself). The owner's Voltcap was read for HW-124 and not changed.
