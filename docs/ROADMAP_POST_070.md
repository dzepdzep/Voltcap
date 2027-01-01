# VoltCap roadmap after v0.7.0 (29 Nov 2026)

Built from CLAUDE.md, docs/MASTER_BACKLOG.md (sections 000000000 - 0), docs/REQUEST_COVERAGE_529.md, REQUESTS_CHECKLIST.md /
ROADMAP_070.md (history), docs/REQUIREMENTS_MATRIX.md, docs/claude/HARDWARE_QA_QUEUE.md, tools/qa/defects.json and every remote
branch, checked against the code on `main` (= v0.7.0, db44e5c) and `claude/beautiful-edison-au83l0`. **This file replaces the
"what next" parts of those documents; they stay as history.**

Status words (kept apart, never merged): **IMPL** code exists · **AUTO** automated test / CI / cloud render · **EMU** emulator
· **HW** real handheld (QA app) · **OWNER** visually / functionally approved by the owner · **REL** in a published release.
A feature is never "done" on IMPL alone.

## Working rules (owner 29 Nov)
- One coordinated cloud workflow (docs/claude/LOCAL_ADB_HANDOFF.md). The old hourly task is **paused**; its branch and history stay.
- Visual stabilisation is the primary track (PR [dzepdzep/Voltcap#24](https://github.com/dzepdzep/Voltcap/pull/24), draft).
  Integrations live on their own branches and never enter that PR.
- No merge, tag or release without the owner's GO. Hardware steps go to the HW queue (Level 1 QA app only).

## Priority order
| # | Workstream | Why now | Next concrete step | Blocked by |
|---|---|---|---|---|
| 1 | **V. Visual stabilisation + navigation regressions** (PR #24) | owner's primary track; Fill-mode bounce is a functional regression | finish the layout sweep below; HW-30 / HW-31 when the PC is on | owner review, PC |
| 2 | **D403 pixel font metrics** (`claude/pixel-font-descent-exp`) | root cause of touching lines on 6 pixel layouts | owner reviews the before / after gallery | owner GO |
| 3 | **E. Performance** (Arcade B, page-change frame, RP Classic glide) | owner P2 "performance first" (23 Nov) | rebase `claude/exp-arcadeb-focus` on PR #24, re-measure on HW | PC + owner decision |
| 4 | **A/B/C. Switch runtimes** (`claude/native-runtimes`) | requested 25 Nov; code + tests exist | re-verify the launch contracts (below), rebase on main, HW launch test with an owned game | runtime installed + prepared game |
| 5 | **D. PXPlay per-game PS5 entries** | requested 29 Nov | spike: host PXPlay's per-game widgets / pinned shortcuts (documented Android surfaces only) | PXPlay 9.x installed on a QA handheld |
| 6 | **F. Remaining backlog** (Save Sync two-device, Thor dual-screen, play-anchor rule, etc.) | open owner requests | per item below | mostly HW / owner |

## V. Visual stabilisation (primary)
State on PR #24: 770a (Pocket camera ALBUM, Pocket classic MEDALS, "Order: Set" on ~40 pages) - IMPL + AUTO, HW-30 OPEN;
772a Fill-mode bounce (Dashboard / Side menu) - IMPL + AUTO + CI green (2c110ba), HW-31 OPEN; 773a/b Pocket classic / ribbon page
keys and Records order key at x1.3 - IMPL + AUTO, HW in the consolidated packet.
- **Sweep method (cloud):** PageSheetRoboTest renders every game window page at KONKR (640 x 427 dp) and RP Classic size, x1.0 /
  x1.3 (`VOLTCAP_SHEET`), the H16 word / parent-clip guards (WindowWordsSurvey682Test, 53 / 53 layouts), AchFirstRow, and the new
  FillWalk772aRoboTest (`VOLTCAP_FILLWALK=ALL`) for navigation. Findings get a test that fails on the old code, then a fix.
- **Order (owner's H16 list, continued):** Pocket ribbon, Night, Pocket (Quest), Bar, then Hero, Hero tiles, Live, Cross, Hub,
  Resume, Channel, Twin icons, Twin showcase, Memory card, Bubbles, Panels, Cinema, then the remaining layouts.
- **772a walk coverage (correction 29 Nov):** the walk measures a layout only where its highlight carries the QA mark
  (QaClip.Lit). MEASURED (28): Airy, Arctic, Art library, Bar, Blades, Card binder, Case flow, Cinema, Circuit, Console stack,
  Record crate, Cross, Cube, Layout Studio, Dashboard, Hub, Library, Live tiles, Night, Panels, Pocket, Game shelf, Side menu,
  Spot, Stacks, Tiles, Timeline + Classic. NOT MEASURED (19, highlight unmarked - "0 problems" there meant nothing seen): Arcade,
  Cardboard box, Bubbles, Pocket camera, Channel, Coverflow details, Disc station, File select, Green core, Magazine, Memory card,
  Orbit, Pocket classic, Resume, Rental shop, Storage, Terminal, Twin desk, Twin icons. 774d marked 8 of them (Arcade, Cardboard
  box, Bubbles, Pocket camera, Terminal, Green core, File select, Channel): no strip bounce found (grids / pages / a box / a listing
  by design; Arcade, Camera continuous); Green core and Resume still unseen; Coverflow details, Disc station, Magazine, Memory card,
  Orbit, Pocket classic, Rental shop, Storage, Twin desk, Twin icons still to mark. **775c: all marked** (Green core's mark fixed,
  the walk opens its Games page); a step without the highlight now FAILS. `VOLTCAP_FILLWALK=ALL`: 47 / 47 walked layouts show
  the highlight on every step, names checked inside it on 34 (the others draw art only: Airy, Arcade, Box, Camera, Case flow,
  Memory card, Night, Orbit, Pocket, Rental shop, Game shelf, Stacks, Storage, Terminal - position only). Grids (Memory card,
  Storage, Twin icons, Rental shop) are checked for presence + right game, not direction. Rows with problems = the known
  by-design / owner-call list below plus Bubbles, Channel, File select, Box, Terminal, Cards (grids, pages, a box, a listing -
  the wrap returns to the start) - none newly found to bounce inside a row. The 6 layouts outside the walk are those Endless
  does not apply to. **777b (owner: identify the selected game, no false PASS):** the lit element now says which game it draws
  (QaClip.LitGame, test-only) on the 14 art-only layouts (Airy, Arcade, Box, Camera, Case flow, Memory card, Night, Orbit, Pocket,
  Rental shop, Game shelf, Stacks, Storage, Terminal); a layout where neither a name nor the game can be read fails as NOT MEASURED.
  Full walk: 47 / 47 lit every step, 14 / 14 art-only layouts identified on every step, 0 NOT MEASURED; WRONG GAME only on two
  long wraps that settle later than 0.64 s (D407, right game with a longer settle).
- **Fill ON, the other layouts (owner 29 Nov: continuous where the layout supports it, no forced loop where it looks unnatural):**
  Hero carousel - goes round from 2 games whatever Fill says (copies by drawnOnce): continuous, no change. Grid and TV room's case
  grid - 2-D grids; with few games every game is on screen and the wrap goes to the first card (top left); repeating rows of the
  same covers under them would be the unnatural result - left as is. TV room spine shelf and Game shelf - physical shelves (the
  game you're on pulled out of its spine row); filling a shelf of 5 with 30 repeated spines is the unnatural case - left as is,
  owner's call. Timeline - a chronology with two ends: left as is. Arctic hub - multi-row; the cursor's side changes at the wrap
  (both Fill modes) - needs a closer look on hardware before any change. Every game stays reachable in all of them (the focus
  steps through every index; walk paths for 2 / 5 / 20 / 100 games).
- **Fill / Endless findings still open (772a walk, both Fill modes, need the owner's call or a design):**
  Game shelf (a bookcase shows every spine; the wrap goes back to the first spine), Timeline (a chronology with two ends),
  Arctic hub (multi-row: the cursor's side changes at the wrap), Library / Circuit / Live tiles (2-D grids - next row by
  design). Each game once (Fill off) on Dashboard / Side menu with fewer games than the screen: wrap returns to the first card
  by design (update 174 / 226).
- **Not covered by cloud renders:** home screens (no render harness yet - candidate tool), 3D cases / discs / cartridges in
  motion, pickup / return animations, frame pacing. Those need HW recordings (vqa.sh, popclip, catswitch).
- **Not visually approved:** nothing in this track is owner-approved yet.

## Approved recommendations - tracker (owner 29 Nov: keep tracked; do not restart or duplicate existing infrastructure)
| Item | Builds on (existing) | State / next step |
|---|---|---|
| Appearance customization (per-layout overrides) | LayoutOnly "Save changes for: Only this layout", Features prefs, 774a alignment, 777 Missing wide artwork | incremental per layout; next: audit which layouts' own text areas can honour alignment (Night / Bar keep their design - checked 778) |
| Automatic visual regression QA + failure gallery | Robolectric review sheets (PageSheet, PixelSheet773, SmartArtGallery777, GbGeometry778, NightBar778), H16 word / clip survey, FillWalk | next: one runner that collects every sheet into a dated gallery with PASS / FINDING per image |
| Favorite layouts and saved appearance presets | data/LayoutPresetStore.kt, data/LayoutPresets.kt, ui/PresetsCard.kt, ui/PresetPreview.kt (existing) | extend these - not a new store; next: "favourite" flag + quick switch |
| QA-only in-app diagnostics, exportable reports | ui/DiagnosticsContent.kt, ui/PerfDiag.kt, QA hooks (TestHooks, QaClip) | extend; export to the QA app's files only |
| Performance (measured) | section E below (D379 / D386 / D387 / D389), static GLIDE / THEME / SNAP checks | measure on hardware first (HW queue) |
| Peanuts Native, Banana Native, alt Switch runtimes, PXPlay, integrations | sections A-D below, branch claude/native-runtimes | unchanged; re-verify contracts before any rebase |

## D403 pixel font (experiment, not in PR #24)
`volt_pixel.ttf` declares descent 0 while its glyphs reach -374/1000. Branch `claude/pixel-font-descent-exp`: descent = 374
(hhea + OS/2 typo; outlines and advance widths byte-identical), the 770a Pocket classic spacer removed (the font now carries it).
Gallery: docs/qa-evidence/pixel-font-exp/ (6 layouts x pages x 2 screens x 2 scales). Owner decides; merging reflows every pixel
layout (Pocket classic / ribbon / quest, Pocket camera, Terminal, Arcade, the pixel status-bar look and the "pixel UI" style).

## A. Nintendo Switch 1 - alternative runtimes
| Item | State | Evidence / next |
|---|---|---|
| Eden + builds (Eden, Optimized, Legacy, Nightly, Nightly New), Eden Duo (+ Dev) | REL (update 326) | EmulatorCatalog Switch entries; Thor-verified boot through the game's folder (update 326). Keep unchanged. |
| Peanuts Native (`dev.nxnative.android.peanuts`, `dev.peanuts.launch.LaunchActivity`, extra `game` = path) | IMPL + AUTO on `claude/native-runtimes` (NativeRuntimesTest 6/6) | **Re-verify the contract first**: the project's frontend doc is now `android/FRONTENDS.md` (was `peanuts/docs/LAUNCHERS.md` on 25 Nov); the NeoStation frontend PR #876 adds a "Standalone Peanuts Native" player for Switch with `.nup`. Then rebase on main, HW launch with an owned, prepared game. Its own notes said Switch 1 only. |
| Per-game runtime choice | IMPL (existing Game settings › Emulator, update 326) | no new UI needed |
| `.nup` scanning (rank 45: never replaces the dump's record) | IMPL + AUTO on the branch | HW: a folder with both .nsp and .nup shows one record |
| Compatibility filter (only offer a native runtime for games that can run) | NOT STARTED | needs a reliable signal (a `.nup` beside the dump / a prepared folder); never guess |

## B. Nintendo Switch 2 (platform already on main)
| Item | State | Next |
|---|---|---|
| Switch 2 platform, categories, artwork | REL | extend, never duplicate |
| Banana Native (`dev.bananative.android`, `dev.bananative.android.Launch`, extra `game`) | IMPL + AUTO on `claude/native-runtimes` | re-verify FRONTENDS.md / NUP.md at git.eden-emu.dev/moceure/BananaNative (the project calls itself a temporary home); test packages `dev.nxnative.android` are ambiguous and stay out |
| "Switch 2" folder spellings get Switch2's emulators | IMPL + AUTO on the branch (suggestions only, nothing renamed) | HW scan check |

## C. Peanuts / Banana Native - shared
- **Re-checked 2 Dec 2026** against the projects' own docs (Peanuts `peanuts/docs/LAUNCHERS.md`; Banana `android/FRONTENDS.md`, the
  repository now at git.eden-emu.dev/Wick3dPhant0m/BananaNative): the branch's components are still valid
  (`dev.nxnative.android.peanuts/dev.peanuts.launch.LaunchActivity`, `dev.bananative.android/dev.bananative.android.Launch`). New since
  25 Nov: `.nutshell` per-game entry files (frontends list them beside `.nup`), the extra `title_id`, and Peanuts' own title-ID pinned
  shortcuts. All to fold into the branch after 0.7.1 (see `docs/claude/VOLTCAP_COMPLETION_CHECKLIST.md` section 2).
- Launch: explicit component + extra `game` (absolute path) - "the most reliable form" per both projects (25 Nov); VIEW with
  file:// / SAF URI also documented. Anything that needs the user (Prepare, shaders, All files access) opens the runtime's Home.
- Never claim a game launches without HW proof; the picker shows the runtime's own message for unprepared games.
- Branch: `claude/native-runtimes` (1 commit, 502bb65, based before v0.7.0) - rebase on main as its own PR.

## D. PXPlay - individual PS5 games
Facts (29 Nov search, to re-check against the app): PXPlay (package `psplay.grill.com`, already in GameClients / Continue
playing) added in Android **v9.0.0 per-game home-screen widgets** ("launches the selected console and game directly from the
widget") and direct launch from recent game cards. No documented Android intent / deep link / extra for a title was found; a
`--title-id` launch option exists in the PC build only.
Plan (documented surfaces only, no coordinate automation, no private APIs):
1. **Pinned shortcuts:** VoltCap is a home app and already accepts `CONFIRM_PIN_SHORTCUT` (PinShortcutActivity, PinnedShortcuts:
   `shortcut:<pkg>/<id>`, started with LauncherApps.startShortcut). If PXPlay offers "Add to home screen" for a game, it can land
   in VoltCap as a game entry today - check on a QA handheld (read-only first).
2. **Per-game widgets:** VoltCap hosts third-party widgets (second-screen Hub, update 386). A PXPlay game widget can be bound
   through AppWidgetHost and its click PendingIntent sent on A - one controller action, the widget's own documented action.
   Spike: list PXPlay's AppWidgetProviderInfo on a QA handheld (dumpsys appwidget), bind one in the QA app, fire it.
3. Show each pinned PXPlay game as a PS5 game (existing PS5 platform, artwork, category) - one record per game, the PXPlay app
   entry and existing PS5 entries kept.
**State 1 Jan 2027: BUILT in update 931 (owner asked again), by way 2, NOT TESTED with a real PXPlay (HW-127).** Earlier: NOT STARTED (research only; re-checked 2 Dec 2026: the 9.0.0 notes confirm per-game widgets that open the game on the selected
console and "improved widget launch handling"; still no documented Android intent). Needs PXPlay 9.x on a QA handheld and the owner's
console pairing (owner step).

## E. Performance
| Item | State | Next |
|---|---|---|
| D379 Arcade navigation (24 % slow frames, fair 30-game baseline) | OPEN | `claude/exp-arcadeb-focus` (682ay: focus save no longer rebuilds the home; isoab A/B grader) - rebase on PR #24, HW A/B on RP Classic |
| D386 native page change: one 50-140 ms frame (all layouts; Cinema worst) | OPEN | profile StableFullText / layout in the cloud (Robolectric can count recompositions, not time) - HW traces for timing |
| D387 RP Classic: home moves one 65-85 ms frame, no glide (17 Nov build glided) | OPEN | bisect 17 -> 23 Nov builds on the RP Classic (HW) |
| D389 120 achievements 1031 -> 132 ms | PARTIAL | lazy rows without visible staggering; 0 / 1 / 10 / 120 |
| AutoTDP, per-game tuning, Heat Guard, manual Underclock Off, R1 controls, profile restoration from Recents | REL (v0.7.0, AUDIT_0.7.0) | protected: every perf change runs TuneOverride682bdTest / HeatGuard682bdTest; real clocks on AYN / Retroid NOT TESTED (QA app never uses root) |

## F. Other unfinished work
| Item | State | Next |
|---|---|---|
| Save Sync: real two-device Drive end-to-end (A1) | AUTO + owner's own test "worked" (15 Nov, flow unknown) - not HW-verified by QA | owner step: two handhelds, one game, scripted conflict / mid-game / restore |
| AYN Thor dual-screen (H13 / HW-19: Android Home on the lower screen after a top-screen launch; HW-26 Volt second screen text) | OPEN, Thor not with the owner (17 Nov) | when the Thor is back |
| Physical-media pickup / return as one object (14 / 14 implemented) | IMPL, owner review pending; D322 0.10-0.14 s A-to-motion | HW recordings, owner eye |
| Play / category-chip anchor rule (682e) | IMPL on `claude/v0674-play-anchor` (10 unmerged commits), owner decision pending | owner decision, then rebase |
| Pixel font 62.5 % with readable minimums (owner B1 option B) | IMPL on `claude/v0674-pixel-font` / `pixel-font-small` | owner comparison; combine with D403 decision |
| Badge styles (Classic + compact default, Top Clip, Hanging Bottom) | plan on `claude/v0674-badges` | implementation not started |
| Recomps category (Task 3, 724a) | **REL v0.7.0** + HW (723a-725a QA, KONKR + RP Classic, x1.0 / x1.3: PASS) | done - only APK-update persistence NOT TESTED; no rebuild |
| START > Categories: an app / Android game in several categories (Task 4, 725a, data/AppCategories.kt) | **REL v0.7.0** + HW PASS (same run) | done - same record, no duplicates; no rebuild |
| R1 Focus position (Task 2, 723a, ui/FocusPosTile723.kt) | **REL v0.7.0** + HW PASS: offered on the 2 layouts with a horizontal focus anchor (Voltcap row, Tile home); the other 51 NOT OFFERED by design (docs/claude/R1_FOCUS_POSITION_723.md) | done - not to be added to all 53 |
| Row placement / Edit Home (Task 1: 714a-722a) | REL v0.7.0 in code + AUTO (TileRowPlaceSpots714a, HeaderReachDirection715a, RowColumnUnderBar716a, RowCombo719a, PlayReach720a ...); **HW NOT TESTED** (HW-24 714a with row714.sh) | hardware only |
| v0.7.1 findings: R1 tile labels crowd at x1.3 (RP Classic), D399 / D400 / D336 / D404 / D405 | D400 fixed (770a), D336 stale-fixed, D404 / D405 fixed in code (774b/c); others OPEN | next polish batches |
| Name / category alignment (owner 29 Nov) | IMPL + AUTO 774a (Voltcap row names; shared category bar on Voltcap row, Tile home, Grid, Layout Studio; As designed default; per layout via Only this layout) | HW-32; more layouts only where a clear name area exists |
| Hardware queue | HW-30, HW-31 (new) + HW-28, 26, 25, 24, 22, 21, 19, 18, 16, 15, 14, 13, 9, 8, 7, 6 open | one batched KONKR + RP Classic session; Thor items when it is back |
| Branches with history only (pre-0.6.72 fix/*, feature/*, review/*, artwork/*, qa-pass-1) | superseded by releases | leave untouched; owner may archive |
| `claude/v0674-screen-shortcut`, `claude/qa-apk-workflow`, `claude/charge-loop-674i` | patch-ids differ from main (mostly CI / handoff commits already carried in other forms) | owner triage before any merge |

## G. Coverless / fallback artwork (owner 2 Dec 2026 - after 0.7.1; must not derail the release)
Owner: "I still want VoltCap to handle entries without proper cover art much better, especially in layouts that depend on wide capsules,
hero cards, banners or large featured artwork." Reuse `claude/smart-art-fallback` (776-780) and the 0.7.1 pieces; do not start over.
| Item | State | Next |
|---|---|---|
| Failed pictures show the name / title (StyleArtFailed); whole names on tiny no-art tiles; one name per tile (nameOnPicture / showPlate) | IMPL + AUTO, in 0.7.1 (810) | HW via the 0.7.1 re-run |
| Smart Artwork 776-780: "Missing wide artwork" setting, cover-only games whole on wide cards, sharp app icons, console-coloured plates (>= 4.5:1), icon-only wide cards, hero carousel no-art backdrop | IMPL + AUTO + cloud gallery; HW-34 OPEN; "As designed" default | rebase on 0.7.1 (47 commits ahead of main), re-render, HW-34, owner side-by-side before any default changes |
| Wide-capsule fallback (Voltcap row, Channel, Hero tiles, Bar ...) | partly (776 / 777) | one shared presentation: cover centred on a blurred / colour-field ground, or an icon composition - never a stretched cover |
| Hero / featured-card / banner fallback (Hero, Spotlight, Cinema, Magazine, Twin showcase) | partly (780 hero carousel) | the same shared ground + a proper title block (logo, else the name set large), no empty frame |
| Consistent coverless tiles, cards and lists in every layout | partly (plates, 809 / 810 rules) | audit all 53 layouts with the PlateRule / clashcheck graders on a no-art library |
| Icon-based fallback art for Android apps, emulators, utilities, native runtimes, PXPlay entries, other non-standard records | partly (sharp app icons 776) | icon at real resolution on a ground drawn from its own colours, centred with room; a record type badge where useful (runtime / PXPlay) |
| Nicer backgrounds, spacing and title placement; no stretched icons, empty placeholders or weak generic blocks | OPEN | design pass with before / after renders on KONKR + RP Classic, x1.0 / x1.3, then HW |
| Low-risk part in 0.7.1 | done: only the failure / duplicate / tiny-tile fixes above | nothing more before the release |
