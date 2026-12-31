# Museum line: check of qa-918-fb8aefb (HW-116 first, then what was open) - 31 Dec 2026, AYN Thor

**QA (device): every picture and number here was taken on the AYN Thor, none is a cloud picture.** LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 as given for both builds, on the PC and qa-918 on the device too (932f0f08...cd622); signer 4d133dde. Installed with `install -r`: qa-917-9236b5b (22:52 to 22:59, 7 min, memory only), then qa-918-fb8aefb (22:59:13 to 23:14:05, just under 15 min). qa-918 stays installed.
Android 13, main screen 1920x1080. Made-up library beside the apps on the device, launches blocked. Battery 89 %, 28 to 30 degrees, thermal status 0. **0 crashes, 0 "isn't responding".** PASS has a picture, film or log.

| Point | Result |
|---|---|
| HW-116.1 the lit kind whole (D964) | PASS |
| HW-116.2 Case stacks' memory (D965) | **FAIL: no lower than qa-917** |
| HW-116.2 pictures | PASS |
| HW-115.1 museum911.sh as it is | PASS |
| HW-115.6 theme list, Overlays over games | PASS for what was walked; the corners NOT TESTED |
| HW-111.5 standing still, closed | PASS over 6 s and 5 s; a minute and battery NOT TESTED |
| HW-111.8 the three looks | PASS; the shortcut when off NOT TESTED |
| HW-107.6 a game's settings | the card is there; a choice kept NOT TESTED |
| D137 Case stacks' speed | not better |

## HW-116
- **1, D964 PASS:** What should I play?: R1 one by one to "Travel" and round, L1 back, then quickly (6, 3, 5, 7 presses): the lit kind stands whole in 21 of 21 pictures, "Rediscover" too. d964_kinds.jpg
  Category strips in Tiles and Grid, about 20 consoles, R2 slowly and quickly, filmed: the strip glides one way only, no jump, the lit console whole in every frame. L2 quickly: whole where it stops (picture, not filmed). Settings, L1 / R1 slowly and quickly: the lit section whole; it is a list at the side here, not a strip. d964_strips.jpg
- **2, D965 FAIL, not better.** Both builds straight after each other, four runs each, the same steps: fresh start, Case stacks, All, Right held 2 s five times, `dumpsys meminfo`, again one minute later. Run A with made-up covers from the test hook, run B with the steps of the last check. The whole App Summary, MB, PSS (last column RSS; swap 0 in every run):

  | Build, run | When | Java Heap | Native Heap | Code | Stack | Graphics | Private Other | System | TOTAL PSS | TOTAL RSS |
  |---|---|---|---|---|---|---|---|---|---|---|
  | 917 A1 | start | 22 | 42 | 22 | 1 | 76 | 7 | 7 | 178 | 308 |
  | 917 A1 | after | 19 | 214 | 23 | 2 | 123 | 8 | 12 | 403 | 546 |
  | 917 A1 | minute | 38 | 203 | 23 | 2 | 90 | 7 | 12 | 375 | 518 |
  | 917 A2 | start | 22 | 45 | 21 | 1 | 63 | 7 | 7 | 167 | 297 |
  | 917 A2 | after | 28 | 477 | 25 | 2 | 107 | 8 | 10 | 659 | 793 |
  | 917 A2 | minute | 36 | 201 | 22 | 2 | 88 | 8 | 10 | 369 | 503 |
  | 917 B1 | start | 52 | 46 | 70 | 1 | 63 | 7 | 16 | 257 | 401 |
  | 917 B1 | after | 29 | 253 | 22 | 2 | 106 | 8 | 10 | 431 | 565 |
  | 917 B1 | minute | 28 | 202 | 22 | 2 | 80 | 8 | 11 | 353 | 487 |
  | 917 B2 | start | 52 | 48 | 71 | 1 | 66 | 7 | 16 | 260 | 404 |
  | 917 B2 | after | 22 | 399 | 23 | 2 | 112 | 8 | 10 | 576 | 710 |
  | 917 B2 | minute | 27 | 204 | 23 | 2 | 79 | 8 | 11 | 354 | 488 |
  | 918 A1 | start | 22 | 47 | 22 | 1 | 75 | 7 | 9 | 183 | 322 |
  | 918 A1 | after | 51 | 453 | 23 | 2 | 127 | 9 | 12 | 677 | 820 |
  | 918 A1 | minute | 32 | 203 | 22 | 2 | 91 | 7 | 13 | 370 | 514 |
  | 918 A2 | start | 22 | 43 | 22 | 1 | 63 | 7 | 7 | 166 | 296 |
  | 918 A2 | after | 18 | 216 | 22 | 2 | 125 | 8 | 10 | 402 | 536 |
  | 918 A2 | minute | 35 | 203 | 22 | 2 | 87 | 8 | 11 | 368 | 502 |
  | 918 B1 | start | 52 | 50 | 70 | 1 | 65 | 7 | 17 | 262 | 405 |
  | 918 B1 | after | 20 | 339 | 22 | 2 | 115 | 8 | 10 | 518 | 651 |
  | 918 B1 | minute | 27 | 203 | 22 | 2 | 79 | 8 | 11 | 352 | 486 |
  | 918 B2 | start | 52 | 47 | 70 | 1 | 64 | 7 | 17 | 258 | 401 |
  | 918 B2 | after | 43 | 310 | 23 | 2 | 116 | 8 | 10 | 513 | 647 |
  | 918 B2 | minute | 36 | 205 | 23 | 1 | 79 | 8 | 11 | 362 | 496 |

  | Straight after the holds | lowest | average | highest |
  |---|---|---|---|
  | qa-917, 4 runs | 403 | 517 | 659 |
  | qa-918, 4 runs | 402 | 528 | 677 |

  - The two builds can't be told apart. One and the same build differs by more than 250 MB from run to run, so single numbers (the 113 MB between qa-909 and qa-917 in D965) say nothing: only several runs of each do.
  - What swings is Native Heap: 214 to 477 MB in qa-917, 216 to 453 in qa-918, about 45 at the start. That is where Android 13 keeps pictures. A minute later it is 201 to 205 MB in all eight runs (TOTAL 352 to 375): pictures waiting to be cleared away, not a leak that grows.
  - What 918 gives back at once is only the big front made for a small copy (`smallOnly` in RealMedia.kt) and the stand-in front. By the code alone, not measured: in the same place the picture `f` it is painted from isn't given back, and the fronts near the middle (not `smallOnly`) aren't either.
- **Pictures PASS:** filmed on a fresh start, Right, Left, Right held: no empty, torn or black case. As in qa-917, going by the first time some show the console without a name, on the way back every name is there. d965_cases.jpg
- **D137, not better:** All, Right held 2 s: 80 to 99 % late frames in qa-917, 81 to 99 % in qa-918, 50th 40 to 77 ms and 42 to 73 ms.

## What was still open
- **HW-115.1 PASS:** `museum911.sh run`, unchanged, then its restore. It opens by itself, `full=true` on Automatic, 16.7 ms a picture while walking (60 a second); Light 33.4 ms, Full 16.7; card, map, Volt from behind, D-pad held; at rest drawn 14 -> 14 in 6 s; closed 46 -> 46 lines; fatal=0; TOTAL PSS 441 MB with the museum open. The masteries are made up. hw115_museum911.jpg
- **HW-115.6:** Screensaver theme list by D-pad, second and third column, 30 rows each: every press goes on by one theme, none skipped. The rows after the 30th NOT TESTED. Overlays over games: Stats, Music, Trophies, Size, Opacity, Fold arrows, Done, Close all reached. The corners can't be lit while Stats, Music and Trophies are off (made so, `enabled = on`): NOT TESTED; "Drag to move in games" beside Fold arrows NOT TESTED. hw115_overlays_themes.jpg
- **HW-111.8:** Midnight, Marble, Wood, all three drawn whole. hw111_looks.jpg
- **HW-107.6:** a game's settings has "Buttons and screen while playing"; the QA app offers only the 80 % charge limit there. Not pressed: it belongs to the handheld.
- **NOT TESTED:** HW-111.10 (the big sizes are gone since 916), HW-109.3, HW-107.1 with a game, HW-106.7 and .10, HW-105.3, HW-102.5 and .6, HW-90.5 (they need a started game, an account, or more time). The Flip 2 was not part of this: everything for it stays open.

No new defects. Next free number: D970 (update 919 came while this ran and used D966 to D969; nothing of 919 is in the builds measured here).

## Put back
All settings of the test app compared with those from before both checks: the same, but for counters, time stamps, the places some layouts remember, and an empty key pair the Spotify page wrote when it was first opened (nothing signed in). Two things my own steps had changed were put back by hand: a favorite (X on the home marks one) and the screensaver's kind (opening the theme list picks "A theme or visualizer"). Android's settings are the same; Wi-Fi and Bluetooth go off and on with the Thor's own sleep. The owner's Voltcap was not touched.
