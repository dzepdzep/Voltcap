# S1 / S2 hardware validation - frozen QA build 93473b9 (30 Nov 23:26 - 1 Dec 2026, local PC session)

**Evidence label: QA** - isolated QA app `com.shelf.launcher.qa` only (LEVEL 1), build `qa-794-93473b9`
(commit 93473b9b, APK `voltcap-qa-93473b9.apk` from `claude/qa-apk-pins/release-qa-93473b9/`,
SHA-256 `2a01932dcc35d7ceb9ab280b87cf2a1421eba0e8c1d75e23cedbbb6bb989ff52`, signer 4d133dde, versionName 0.7.0-qa).
Installed with the guarded `install_apk` on both devices (guard.js check-target `qaInstallAllowed:true`, USB serials).

| Device | Serial | Screen | Session |
|---|---|---|---|
| KONKR (GT78-VN, Android 12) | `BW0306N230000845` | 960x640 @ 240 dpi | S1 |
| Retroid Pocket Classic (Android 14) | `MC94516AQF091001112` | 1080x1240 @ 320 dpi | S2 |

The Flip 2 (`2037b27d`) was also connected and was **not touched**. No Google TV Streamer, no AutoTDP, no real-clock test.
**Production app `com.shelf.launcher`: install state read before / after every run - unchanged on both devices**
(KONKR vc81 2026-11-26 08:21:41, RP Classic vc81 2026-11-27 10:53:40). QA-app settings restored on both (snapshot verify OK,
owner snapshot files diff=0, 0 crashes).

## What is here
- `<run>/RESULT.txt` - one PASS / FAIL / INFRA line per check (sb2run.sh / popbatch). Only exit 0 / PASS counts.
- `<run>/*_runcheck|statuscheck|homecut|badgecheck|popclip.*` - the graders' verdicts; `*.json` - the app's own QaClip dumps
  (re-gradable in the cloud); `*.mp4` - re-encoded walk / Fill videos.
- `contact/<run>.jpg` - every layout x {off_x10, off_x13, on_x10, on_x13, on_x13c} as thumbnails (off = today's bar, on = 2.0).
- `findings/` - full-size frames behind each finding. Other stills are kept on the owner's PC (`qa-out/`); every original PNG / MP4
  is listed with its SHA-256 in `ORIGINALS.sha256`.
- `*_console.txt` - the PC-side console of each run.
- `scripts/` - this session's helper scripts (not repo tools): `popbatch.sh` (popup gate in batches of <= 10, D427), `fresh.sh`
  (each suite in a fresh QA process, D424 work-around), `touch41.sh` (HW-41 touch check). Paths inside point at the session's scratchpad.

## Runs
| Run | Device | Suites | Valid? |
|---|---|---|---|
| s1konkr | KONKR | core extra pages fill cold | core VALID; **extra INVALID** (see T1); pages INFRA-graded (T3); fill INFRA (T2); cold VALID |
| s1konkr_fill2 | KONKR | fill (re-run) | VALID - 6/6 PASS |
| s1konkr_extra2 | KONKR | extra (re-run in a fresh QA process) | VALID |
| s1konkr53a / 53b | KONKR | all1 / all2 (53 layouts) | VALID (264 stills, 0 on a wrong layout) |
| s2rpc | RP Classic | core extra pages fill pop13 d64 cold | core VALID; extra / d64 INVALID (T1); pages INFRA-graded (T3); fill INFRA (T2); pop13 halves INFRA (T4); cold VALID |
| s2rpc_fill2 / s2rpc_extra2 / s2rpc_d64b | RP Classic | re-runs in fresh QA processes | VALID |
| s2rpc_pop13 / s2rpc_pop13r / s2rpc_pop13p | RP Classic | popup gate x1.3 in batches of <= 10 (popbatch) | see "Popup gate" |

## Results by request
| Request | KONKR (S1) | RP Classic (S2) |
|---|---|---|
| **HW-41 / A3 Status Bar 2.0** | 53 layouts x 5 modes captured. statuscheck FAIL: Library (cluster over hidden category words x1.0; 'Donkey Konga 2' 3 lines x1.3), Night (avatar place over the 'ALL' watermark), **Bubbles crowded x1.3: cluster + avatar cut at the right screen edge**. Gallery layouts (TV, Magazine, Discs, Green core, Shop) PASS. Controller reveal / hotkey / settings card: **NOT TESTED (owner away)** | 22 core + gallery layouts captured. statuscheck FAIL: Library (captions on 2 lines), Night (watermark), **Green core: the 2.0 cluster covers the GAMES page header ('ALL', '11 / 34', L2 / R2 / SORT / SEARCH) at x1.0; at x1.3 today's bar collides too**. Glide pacing (Bar, 8 cluster changes, valid re-run): 533 frames, 1.69 % janky, 90th 29 ms |
| **A4 / D342 home texts x1.3** | **FAIL**: Arcade cabinet title (61 px needed, 8-10), Cardboard box note 'Colossu/s', Resume 'Achievements' broken, Bubbles 'Pokemo/n', Art library + Card binder console names cut in height | **FAIL**: Arcade DETAILS key ('DETAIL!') + 'MARIO KART 64' height, Bar small tile names cut in height ('Mario / Kart', 'Poken'). Gallery layouts PASS |
| **D352 Twin icons badges** | no gap under 6 dp reported, but **CONSOLE badge clipped 34x19 -> 30x16 px** and the coverless tile's name cut at its bottom (x1.0) | NOT TESTED - no tile with two badges in this library |
| **G1 / G2 cases** | Rental shop: 3 shelves, cases drawn; Cardboard box / Game shelf cases drawn (owner glance pending) | same, captured |
| **G3 console name** | TV room sticker 'PlayStation 2' and Magazine 'FEATURE PLAYSTATION 2' whole at x1.3 | captured (contact sheet) |
| **G4 Disc station** | PS2 game: 'PlayStation 2 · DVD-ROM' (real format kept); cartridge game not in the stills (NOT TESTED) | Android app: 'Other apps · Disc View' |
| **D399 Green core header** | 'GREEN CORE / 32 TITLES ONLINE · 19 SYSTEMS' whole at x1.3 (MENU page) | GAMES page header covered by the status bar (see HW-41) |
| **HW-30 pages** | x1.0 + x1.3: Pocket camera 'ORDER SET' whole, entries on separate lines, open entry with time; Pocket classic 'ORDER: SET' whole (visual review; popclip grading INFRA - T3) | **x1.3 FAIL**: Pocket camera ORDER key slides ('ORDE' / 'RDER', never whole), closed entry text cut at the right, 'TIME NEVER / PLAYED' with a blank line, Game Boy cover blank. Pocket classic MEDALS OK |
| **HW-31 Fill** | **6/6 PASS** (Dashboard / Side menu / Classic, Fill on + off, 32 games, focuscheck). Owner video watch NOT TESTED. 2 / 5 / 100-game categories and x1.3 NOT TESTED (fill31 covers category All only) | **6/6 PASS** (34 games) |
| **HW-32 alignment** | NOT TESTED (owner away) | - |
| **HW-33 / HW-35 stills** | in the core / all stills (contact sheets); Night / Bar names: no homecut FAIL on Night / Bar on the KONKR | Bar x1.3 FAIL (above) |
| **A5 / D252** | NOT TESTED (physical controller, owner away) | - |
| **D67** | - | NOT TESTED (owner away) |
| **D24 cold start** | 397 / 408 / 416 ms, 2-3 main-thread stalls | **1271 / 1273 / 1291 ms, 6-9 stalls** - still open on the RP Classic |
| **D64 idle clip** | - | **INCONCLUSIVE**: the QA fixture has no gameplay clip; pause ON 419 frames / -269 mA vs OFF 2 frames / -207 mA (inverted = nothing playing) |
| **HW-18 popup gate** | - | **x1.3 48 / 53 PASS** (FAIL Side, Cube, Cardboard box, Panels, Cinema; Grid badge); **x1.0 51 / 53** (FAIL Hub, Cinema; Hub + Consoles badges) |
| **HW-41 touch** | **PASS** - Classic + Bar, today's bar vs 2.0: the bell opens the notification panel and the picture opens Profile in both (run s1konkr_touch41, findings/classic_taps_grid.png, bar_taps_grid.png); sync chip NOT TESTED (save sync not set up in the QA app) | - |
| **HW-30 773a / 773b** | 'Full details' / 'Full list' whole inside the key; **Start differs in size / place from Info (D432)**; Pocket ribbon NOT TESTED | same (D432) |

## Popup gate (RP Classic x1.3, HW-18)
Run `s2rpc_pop13` (popbatch: pop529.sh in batches of 10, popclip.py + badgecheck.py re-graded on the PC with real Python - T6):

| Batch | Layouts | popclip | badgecheck |
|---|---|---|---|
| b1 | CLASSIC TILES HERO GRID TV DASH LIVE SIDE CROSS SPOT | **9 / 10 PASS - SIDE FAIL** (geometry + settle: the window's page text 'PS2' cut inside its own box, 1 line, 32 of 129 px) | **FAIL 8 / 16** - Grid: the PROGRESS badge covers the coverless tile's title 'Shadow Of The Colossus' (every Grid dump) |
| b2 | BAR SHELF HUB RESUME CHAN CIRCUIT LIBRARY STACKS TIMELINE ARCADE | **10 / 10 PASS** | 8 / 8 PASS |
| b3 | CONSOLES DISCS HERO_TILES TWIN_DESK TWIN_ICONS TWIN_SHOWCASE CRATE CARDS CUSTOM POCKET_CLASSIC | **10 / 10 PASS** | 8 / 8 PASS |
| b4 | POCKET_RIBBON GREENCORE POCKET ... | **INFRA** - aborted at POCKET (focus lost, nothing pressed); POCKET_RIBBON / GREENCORE walked but the run is incomplete | - |
| s2rpc_pop13r b1 | (re-run of the rest) | **INFRA** - aborted at start, same focus loss | - |

**b4 / first re-run aborts:** Android's "Use USB for" dialog (`com.rp.settings`, `findings/s2rpc__USB_dialog_blocks_qa_0320.jpg`) took the
focus after the USB connection re-enumerated (D423). At the owner's explicit request (1 Dec, by message, owner away) Claude tapped
**CANCEL** on it (USB mode unchanged: 'No data transfer'); then the remaining 23 layouts ran:

| Run / batch | Layouts | popclip | badgecheck |
|---|---|---|---|
| s2rpc_pop13s b1 | POCKET_RIBBON GREENCORE CUBE MEMCARD CASEFLOW BOX STORAGE FILESELECT | **6 / 8** - **CUBE** ('PS2' cut, D420), **BOX** ('Save sync is not set up' cut, D430) | 8 / 8 PASS |
| s2rpc_pop13s b2 | ORBIT AIRY NIGHT BLADES BUBBLES CAMERA PANELS MAGAZINE | **7 / 8** - **PANELS** ('Save sync is not set up' cut, D430) | PASS |
| s2rpc_pop13s b3 | SHOP TERMINAL CINEMA ARCTIC COVERDETAILS ARTLIB | **5 / 6** - **CINEMA** readability ('PLAYSTATION 2' fact not shown, low contrast, D431) | NOT TESTED (no tile with two badges) |
| s2rpc_pop13t | POCKET (alone) | **1 / 1 PASS** | PASS |

**RP Classic popup gate x1.3 total: 48 / 53 layouts PASS; FAIL: SIDE, CUBE (D420), BOX, PANELS (D430), CINEMA (D431); badges FAIL on
GRID (D419).** Production unchanged; QA app restored after every batch (owner snapshot diff=0, 0 crashes).

**x1.0 (run s2rpc_pop10, 6 batches): 51 / 53 PASS** - FAIL **HUB** (name and progress pill drawn over each other, D433) and **CINEMA** (D431); badges FAIL on HUB (D433) and CONSOLES (labels under badges, D434); batch 6 badges NOT TESTED (no tile with two badges).
The first-pass halves `s2rpc_popx13h1/h2` (in `s2rpc/`) are INFRA (T4) - superseded by the batches; their dumps are kept.

## Test-infrastructure findings (T1-T6) - why some first-pass lines are INFRA / invalid
- **T1 (high - false PASS risk):** a second `voltcap_test_preview` session in the same QA-app process falls back to the saved layout
  (Classic) at the first scale / pref change. In sb2run, every suite after `core` (`extra`, `d64`) therefore captured Classic for 4 of
  5 frames per layout, and runcheck / statuscheck / homecut still said PASS. Re-run in a fresh process (force-stop + start of the QA
  package) = valid. runcheck should check `homeLayout` in the dump; sb2run should restart the QA process between suites.
- **T2:** `p2review.sh restore` force-stops the QA app, so `fill31.sh` (next suite) starts on "Who's playing?" and skips all 6 cases
  (nothing pressed). fill31 has no picker handling.
- **T3:** sb2run grades `pages` with popclip.py, but p2review writes no evidence manifest -> always INFRA ("run not bound to a build").
- **T4:** RP Classic ~70 s per layout: a 26-27-layout popup-gate half hits the device script's 15-minute cap, is "interrupted" and
  popclip (correctly) grades nothing. Batches of <= 10 layouts finish.
- **T5:** Terminal `on_x10` reads as screen UNKNOWN on the KONKR (picker.sh) -> SKIP in core and all2.
- **T6 (PC):** Git Bash `python3` is the Microsoft Store stub on the owner's PC -> every grader fails (exit 9009 / 49). A shim to
  `C:\Python 3\python.exe` was used for this session (no system change).
- **Safety event (D334 pattern):** RP Classic popup batch 4, Pocket layout: a Retroid system window `com.rp.settings` took focus;
  popclip aborted with nothing more pressed. Afterwards the production Voltcap (the home app) was in front. Nothing was pressed in
  it; the QA app was brought back with `am start` of the QA package only; production install unchanged.
