# Retroid Pocket Flip 2, 25 Dec 2026, second run - qa-832-292226b (LEVEL 1, QA app only)
(As reported by the session on the owner's PC; screenshots, dumps, videos and `crash_search_field.txt` stay there - they show the owner's installed apps.)

Device 2037b27d on USB, Android 13, 1920x1080 @ 360 dpi, battery 79-80 %. APK SHA-256 0dccff29...c45b = CURRENT_TASK.md, signer 4d133dde, installed over qa-831 with
`install -r`. The owner's Voltcap (0.7.1 / 82) unchanged before and after. 13.5 minutes (limit 15). **Crashes: 1 (D597).** Launches blocked. Snapshot restore OK, device
settings as before. Stand-in library, synthetic achievements and details, drawn covers. Real presses of the built-in pad for the held buttons and the D593 / D598 check.
One slip of the test script held the R1 panel's brightness bar, which opened Android's "Modify system settings" page for the QA app: nothing was changed there.

**v0.7.2 (draft): do not publish before D597 is looked at - `main` 05e877a2 has the line that crashes. v0.7.1 (published) doesn't have it.**

| Request | Result |
|---|---|
| HW-56.1 R1 panel | **FAIL, D598.** D593 fixed: R1, R1 at once turns the page, L1 back (Classic, Tiles, Spotlight). The first tile isn't lit and the D-pad reaches nothing until L1 / R1 has turned a page. R1 held 2.2 s: the page stays; the panel came up after letting go. Opened by touch: NOT TESTED |
| HW-56.2 Arctic | PASS: ten games, "All" at y 529 ten times at x1.0, y 399 ten times at x1.3; story and console apart; the rail's clock = the status bar's, also ~1 s after a full minute |
| HW-56.3 Artwork library | PASS: ActRaiser, Crazy Taxi, Daxter, Donkey Konga read clearly at x1.0 and x1.3. New: **D600** (a console name broken inside a word at x1.3) |
| HW-56.4 Settings search | **FAIL, D597: touching the search field closes the app.** Words put in by the hook: Right from the side menu reaches the first result, A opens it; nothing lit on opening (**D599**) |
| HW-55.3 held tiles | PASS on Classic by touch: Corners, Game header, Battery watcher, Outline, Sort, Badges open their page; Look, Layout, Size, Popup, Player, Endless, Shortcuts their list. NOT TESTED: Row, Theme, Colours, Focus, Cross menu's logos, Tiles / Spotlight, holding A, device tiles |
| HW-55.4 alignment | PARTIAL: the preview moves the category row left / centre / right, As designed puts it back. The names stayed left in the preview and on the home (the name stands in the header over a wide card) |
| HW-55.5 late cover | PARTIAL: Case flow and Tiles, two games each, Play didn't move over 5 s (backdrop and accent late); a cover arriving late NOT TESTED |
| HW-55.1 / .2 rest | NOT TESTED (Steam needs the owner's sign-in; sound, A / tap to skip) |
| HW-54 | PASS for ten games each at x1.0 on Icon bar, Library panel, Cinema, Storage boxes, Resume, Arctic (x1.0, x1.3). Artwork library, Terminal, Green core, Disc station, Arcade; x1.3 on the others; game windows: NOT TESTED |
| HW-53 | Rest NOT TESTED |
| HW-52 | Arctic's clock PASS (D596). Rest NOT TESTED |
| HW-51 | PASS with words from the hook: Steam achievements, Home app, Cover light, Unlock animations land on the setting. In-game "Quick menu" not opened. Typing impossible (D597) |
| HW-50 | PARTIAL: Right held 2 s: Game shelf 0.5 % janky (p50 / 90 / 99 12 / 27 / 36 ms), Case flow 1.1 % (12 / 34 / 48); both came to rest. Other layouts NOT TESTED |
| HW-49 | Rest NOT TESTED |

- **D597 (release blocking)** touching "Search settings": `IllegalArgumentException: Cannot perform operation for Em and Sp` in `ShelfTextField`'s OutlinedTextField (label blended between bodyLarge, em, and bodySmall, sp).
- **D598** R1 panel: the D-pad does nothing until L1 / R1 has turned a page. **D599** Settings opened with a search text: nothing is lit. **D600** Artwork library x1.3: "Super Nintendo Entertainme / nt System".
