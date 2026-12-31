# Check of qa-917-9236b5b (HW-115, HW-114, rest of HW-109 to HW-111) - 31 Dec 2026, AYN Thor

LEVEL 1, QA (device), isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 75fe8279...3f9d5 = the one given, on the PC and on the device; signer 4d133dde. Installed with `install -r` over qa-842-b28664d (dual-screen build, checked first the same evening). The Flip 2 was not part of this check: **everything listed for it stays open.**
Android 13, main screen 1920x1080, lower screen 1240x1080. Made-up library, made-up masteries (`voltcap_test_museum`), launches blocked. Battery 89 %, 27 to 29 degrees. On the device 21:03:39 to 21:14:26 and 21:19:13 to 21:21:34, about 13 minutes. **0 crashes, 0 "isn't responding".** PASS has a picture, film or log; not every picture is kept here.

## HW-115
- **1 PASS (D956 fixed).** Opened directly with the rooms 5 of 5 times: fresh start twice, after another app, after sleep and wake, quality Full. The rooms stand there with nothing pressed, L1 / R1 works at once, no "isn't responding" in the log. Also from the Museum chip on the achievements page and from the lower screen's dock. d956_opens.jpg
  `museum911.sh` itself was NOT RUN; its steps were done by scripts of this check, except X map, Y behind Volt, quality Light and D-pad held: NOT TESTED in this build.
- **2 PASS (D957, D958 fixed).** No stripes near, further back or from the side (screenshots; distance not measured). d957_no_stripes.jpg. Automatic: `full=true`, 16.7 ms while walking with 12 and with 60 masteries (worst line 16.7), the same with Full. Seen from further away the smallest line on a sign is broken up; not counted as a defect.
- **3 PASS (D959 fixed).** List on, list off, A on a picture, B: the card closes, you stay in the room. A tap on the floor walks there (hall, through the doorway, on) and stopped 0.3 m before the bench (z -7.91, bench from -8.22 by the code). A tap towards a wall NOT TESTED. d959_list_floor.jpg
- **4 PASS (D960 fixed).** L1 / R1 to a kind without games: the light stays on that kind. New, small: **D964**, "Rediscover" is lit but half under the fade at the right edge. d960_d964_iq.jpg
- **5, picture: PASS (D954).** Case stacks, All, app fresh, Right held at once, filmed (30 pictures a second looked at): no empty colour, the console is on every case. On the first pass many cases have no name and no printed edge yet, on the way back they have. d954_cases.jpg
- **5, speed: not better (D137).** Right held 2 s, five times: 88 to 97 % late frames, half of them slower than 42 to 69 ms (before 86 to 98 %).
- **5, memory: more than allowed (D965).** TOTAL PSS 171 MB after the start, 619 MB after the five holds. qa-909 went from 175 to 506 MB, so 113 MB more, 45 were expected. The two were measured on the same day in separate rounds, not side by side.
- **6 in part.** Screensaver's theme list: 24 steps down the first column, each theme lit in turn, none skipped; the other two columns and the end of the list NOT TESTED. hw115_themes.jpg. The Overlay settings page by D-pad: the first eight rows reached. **The window "Overlays over games" NOT TESTED:** the test app's R1 panel showed no Overlay tile to hold.

## HW-114
- **1 PASS:** Text size offers Small and Normal only. With 140 % put in by the QA hook the home looks the same as at Normal. Which of the two keys is lit then: NOT TESTED.
- **2 PASS:** Easy to see on: white frame round the lit game and menu row, brighter small text and lines, heavier letters in Settings; the letters no bigger. Off again as before. hw114_easy_to_see.jpg

## What was still open on the Thor
- **HW-111.8, off: PASS** for the chip on the achievements page (gone when off, back when on). The shortcut when off, and every look: NOT TESTED in this build.
- **HW-111.9 PASS:** Volt Museum put in the lower screen's dock, a touch opens it on the main screen; the lower screen stays usable (its page turned while the museum stood there). hw111_off_lower.jpg
- **HW-111.6 measured:** museum open with 60 masteries 414 MB TOTAL PSS (361 in qa-915, different start).
- **HW-111.5 battery and gfxinfo NOT TESTED.**
- **HW-109.4 PASS:** Volt IQ off: the plain three picks, without Volt and without kinds. d960_d964_iq.jpg, last picture. HW-109.3 NOT TESTED (needs a real game).
- **NOT TESTED:** HW-107.1 with a game, HW-107.6, HW-106.7 and .10, HW-105.3, HW-102.5 and .6, HW-90.5.

## New
D964 (small), D965 (medium). Next free number: D966.

## Put back
Test app: settings compared with those written down before the dual-screen check. Back as they were, `ach_place` AUTO included (the dual-screen build had turned it into CORNER). Left over: counters and times, four time stamps of the Save Vault's picture search, and four new second-screen keys the dual-screen build wrote with their default values. Made-up games, hook files and this check's folders are gone. Android's settings, volume, brightness and the owner's Voltcap 0.7.2 are unchanged, and it is in front. qa-917-9236b5b stays installed and starts.
