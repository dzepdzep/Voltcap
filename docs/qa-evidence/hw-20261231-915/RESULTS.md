# Check of qa-915-9653854 (HW-110, 111, 109, 112, 113) - 31 Dec 2026

LEVEL 1, isolated QA app com.shelf.launcher.qa, USB only. APK SHA-256 3d9f1d1a...17c92b2 = the one given, on the PC and on the device.

# Retroid Flip 2: NOT RUN
It was not connected. **Everything listed for it stays open:** HW-108 2 to 4 and 6 to 9, HW-107 5 to 14, HW-101.8 (HW-100 1, 2, 7, 8), HW-101 3 to 6 and 9, HW-103 1 and 4, HW-105 4 to 6, HW-106; and HW-109 to HW-111.

# AYN Thor
Android 13, main screen 1920x1080, lower screen 1240x1080. Installed over qa-909 with `install -r`. Made-up library and covers, launches blocked. Battery 90 %, 23 to 27 degrees. On the device from 17:37:33 to 18:00:13, 23 minutes (the owner allows 60 in this session, 34 were used for qa-909). **0 crashes, 1 "isn't responding" (D956).**
"Largest text" = font 1.6, parts 1.5, by the QA hook. "PASS" has a picture, film or log; not every picture is kept here.

## First: the museum does not open (D956)
`--ei voltcap_test_museum 12`: **the museum never comes onto the screen.** The home stays there, its log runs on (`ready=true`, 10 pictures drawn), its window has a surface but stays at DRAW_PENDING and never gets the focus. The first button then goes nowhere, and Android says "Voltcap QA isn't responding" (17:41:28, "Input dispatching timed out, Application does not have a focused window").
- 6 of 6 openings: fresh start with Automatic, with Full, and changed to Light while open; another app in front and back; sleep and wake. No help from any. d956_no_window.jpg
- **It works when the same window opens without 3D:** museum as a list first, the rooms switched on in the open window. They come at once and run well. Everything under HW-111 was tested this way.
- Once more the rooms showed directly: when the text size hook rebuilt the page with the museum open. So it is about the first picture of a window that opens with the 3D view in it. What exactly holds it back is not found; a guess to start with: the window waits for the 3D view's first picture (MuseumSurface draws only when asked).
- Opened by the QA hook only; the real ways in (chip, shortcut) need masteries, NOT TESTED. They lead to the same window by the code.

## HW-110
- **1 measured (D137): not better.** Right held 2 s, made-up covers, both builds on the same day:

| Home | Category | | Frames | Janky | 90 % within |
|---|---|---|---|---|---|
| Case stacks, 5 times | All | qa-909 | 109 to 155 | 82 to 97 % | 77 to 93 ms |
| | | **qa-915** | 107 to 149 | 85 to 97 % | 81 to 97 ms |
| Case stacks, twice | Super Nintendo | **qa-915** | 325 and 374 | 19 and 14 % | 22 and 21 ms |
| Case flow, twice | All | **qa-915** | 365 and 363 | 13 and 10 % | 20 and 17 ms |

- **2 partly (D954).** The third pass over the same games is right: every case has its front. **The first pass after a start still shows many blank coloured cases** (Crazy Taxi, Golden Sun, Mario Kart 64, Metroid Fusion, Okami and more). d954_blank.jpg
- **3 measured, not a clean comparison.** TOTAL PSS after point 1: qa-909 506 MB, qa-915 576 MB, so 70 MB more instead of up to 45. But qa-915 had just been installed and also started 100 MB higher (275 against 175 MB). Measure again with both started the same way.
- **4 PASS (D955).** The third and the last one that shows: details come wholly into view, a second tap closes them. d955_details.jpg
- **5 Cube menu PASS (D947):** the first achievement is whole with its description, Down shows the next. **Pocket Quest better, not whole (D934):** the description's line is cut at its lower edge, and after one Down the lit one is cut at its top. d934_quest.jpg

## HW-111 (opened by way of the list, see above)
`museum911.sh` itself was not run: it saves and restores a snapshot of its own over the one of this check. Its steps were done one by one.
- **1 PASS but for D957.** Walls, floor, signs, frames, cups, Volt: nothing black or torn. **Pictures seen from further away or from the side have stripes across them**, as if picture and frame lay in the same place. Close up they are clean. hw111_museum.jpg, d957_stripes.jpg
- **2 PASS.** Left and right stick, both at once, D-pad, L1 / R1, A, X, Y. Against a wall you stop and slide along it, never through, never stuck. Up close a picture fills the whole screen with plain blue. hw111_walk_touch.jpg
- **2, B: D959.** After "list" is switched to rooms in the open museum, B behaves as in the list: it leaves at once, or goes from a card to the list. Likely cause: `rememberUpdatedState(::back)` keeps the first function, as Kotlin takes two references to the same local function as equal.
- **3 PASS but for one line of the text.** Dragging looks, the left part of the screen walks, a tap on an exhibit opens it. **A tap on the floor does nothing**; by the code nothing else is planned, so the check's text or the museum is to be changed.
- **4 measured (D958), 60 masteries, walking 24 s each:** Full 16.7 ms steady (60 a second, with mirror), Light 33.4, **Automatic 33.3: it picks Light on the Thor**, though Full holds 60. By the code MemoryBudget.small: Android gives an app 256 MB there, the handheld has 16 GB. With 12 masteries Automatic the same 33.4. 25 degrees, not warm. gfxinfo not taken.
- **5 PASS.** Still for a minute: `drawn` stays at 11. Closed: no more lines. Battery use not measured.
- **6 measured, TOTAL PSS:** home 194 MB, open with 12 264 MB, with 60 361 MB, 20 s after closing 217 MB.
- **7 PASS.** Another app and back, sleep and wake, Achievements and the 3D view from a card and back: the same place, no black screen.
- **8 PASS in part.** Midnight, Marble, Old gallery, Volt off, the list. The museum switched off (chip, shortcut): NOT TESTED.
- **9 PASS in part.** The lower screen stays usable, and the stick works on above after a touch below. Opened from the lower screen: NOT TESTED.
- **10 NOT TESTED.** The QA hook for the text size does not reach the museum's window.
- **11 PASS in part.** Hero: the pages' names in one line, readable over the picture. Details only; the first achievement was not looked at. hw112_windows.jpg

## HW-109
"What should I play?" is not in the L1 panel of a fresh app (it has only apps); it was opened from the round buttons of Tiles.
- **1 PASS by pad, but for D960.** The first game is lit, L1 / R1 go through all seven kinds and round, X through the times, Y shows others, A opens the game's window. **By touch** time and "Something else" PASS; a kind by touch NOT TESTED (my tap missed). **Largest text:** a game is whole and readable. hw109_iq.jpg
- **D960:** in a kind without games the light stays on "Anything" while another kind is chosen, and at the largest text the hint "Try another kind above" is cut. d960_iq_light.jpg
- **2 PASS.** "You haven't started it yet" everywhere, no times, no battery use claimed; Battery Saver says it hasn't measured yet. To look at: Travel says "I checked these for you" above games marked "No emulator is set".
- **3 NOT TESTED** (a real game, the owner).
- **4 in part.** Volt's words off: no Volt, PASS. Volt IQ off: NOT TESTED, the window didn't open in the one try and the time was up; look at it first next time.

## HW-112, largest text
**Update 916 (after this build) took Voltcap's bigger text sizes out**, and HW-112 and HW-113 are not needed any more. What follows can now only be met with a large text size in Android itself.
- **1 PASS.** Magazine: Play whole, the other keys reachable. Live tiles: name whole. Artwork library: a real picture. Disc station: top line whole. Case flow: name whole; the line under it ("Never played") is cut. hw112_windows.jpg
- **2 NOT TESTED.**
- **3 in part.** Live tiles and Memory card PASS: the lit one whole; one with a very long text only its start. **Storage menu FAIL (D962):** after Down the lit achievement is cut away but for its description. d962_storage.jpg Arcade, Twin desk, Terminal, an earned one's date and held Down: NOT TESTED.
- **4 Night PASS:** opens on the console. The other five NOT TESTED.
- **5 NOT TESTED.**

## HW-113, largest text
- **2 Wall PASS. Cinema, Stage, Drawers, Vault, Constellation FAIL (D961),** Super Nintendo: Cinema's name lies under the tiles; Stage's short name and all of Drawers' labels are cut in half; Vault's long name slides and the line under it is cut away; Constellation shows no name; "Random game" is cut in four of them. d961_category_pages.jpg Channel menu and normal text: NOT TESTED.
- **1 and 3 NOT TESTED:** my way to the Music page led to Performance. There **D963:** the CPU number is cut (247 of four digits). d963_performance.jpg

## New
D956 (first, serious), D957, D958, D959, D960. Only at the largest text, so hardly met since 916: D961, D962, D963.

## Not reached
HW-107.6, HW-107.1 with a game, HW-106.7 and .10, HW-105.3, HW-102.5 and .6, HW-90.5. HW-104.4 and HW-19 are LEVEL 2 and wait.

## Put back
- Settings compared with the start: nothing you would notice differs; what does are counters, time stamps, facts about the made-up games, and the museum's and Volt IQ's switches, now written down at their defaults.
- Made-up games, covers and all my files are gone; the test app's 6 files of before are there.
- Brightness, screen timeout, rotation, font size, density, Wi-Fi, Bluetooth and do not disturb as before.
- Production Voltcap was not opened for a test and is in front again.
