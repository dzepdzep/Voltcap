# VoltCap - definitive completion checklist (every requested feature, not only 0.7.1)

Owner, 2 Dec 2026: "my overall goal is to finish VoltCap, including previously requested integrations ... I do not want previously
approved or requested functionality to be forgotten simply because it was deferred from v0.7.1." This file is the one list of
EVERYTHING still to finish. It links, never copies: 0.7.1 detail lives in `RELEASE_COMPLETION_CHECKLIST.md` / `RELEASE_0.7.1_PLAN.md`,
post-0.7.0 detail in `docs/ROADMAP_POST_070.md`, defects in `tools/qa/defects.json`, hardware steps in `HARDWARE_QA_QUEUE.md`.

Status words:
- **REL:** shipped.
- **IMPL:** code exists.
- **AUTO:** unit / cloud tests.
- **SIM:** simulated.
- **HW:** verified on a handheld (QA app).
- **OWNER:** approved.
- **NOT STARTED.**

**Done** means IMPL + AUTO + HW, plus OWNER where it's a look or behaviour choice.

Rules for all post-0.7.1 work:
- Each feature on its own branch, kept off the release line until it is validated on its own.
- Existing code is reused; existing emulator integrations stay as they are.
- No launch is claimed without hardware proof.
- Documented interfaces only (no coordinate automation, no private APIs).

## 1. v0.7.1 - the stable release (in progress; nothing else starts before it is out)
| Item | State | Next |
|---|---|---|
| Status Bar 2.0 as the only status bar (53 layouts) | IMPL + AUTO + HW (806 / 808 runs) | stays; never the legacy bar or a preview toggle |
| 809 / 810 / 812 stabilisation: D445-D489 (shared strip, top rows vs status, one label per thing, whole names, x1.3 text, Pocket lines, chip-row D-pad, contrast, Settings) | IMPL + AUTO (812); 810 HW run done | KONKR + RP Classic re-run of the 812 QA build (packet R0d); only PASS counts |
| Owner checks R1 (`OWNER_CHECKS.md`), D452 / D456 / Pocket text-scale decisions | open | owner |
| 815 / 815b / 815c / 816 stabilisation (3 Dec): D485 D486 D456 D491 D496 D498 D501 verified on KONKR + RP Classic (QA, INJECTED / HOOKS); D502 Windows CRLF tests fixed; D494 (Pocket crowded tab) and D503 (Hero tiles title when the logo fails) fixed in code 816b | IMPL + AUTO; D494 / D503 hardware NOT TESTED (QA build from the 816b push) | re-run `clashcheck` on Pocket x1.3 crowded + a Hero tiles shot of QA Case PS3 on the RP Classic with the 816b QA APK |
| **Owner physical-controller checks (real pad, QA app; injected input only so far):** (1) connect a controller on Home (Arcade / Bar): reveal plays, battery % stays; (2) Settings search hit, then RIGHT: focus moves along the row, on screen; (3) Settings card column: one DOWN from 'Hidden' reaches 'Bring in a notification', UP returns; (4) touch, then one D-pad press: the first press moves (D252); (5) Pocket + Library L2 / R2 through every category, both ends: the selected tab whole within ~0.5 s; (6) Missing artwork = Automatic, browse Tiles / Hero tiles / Hub: no flicker, focus and art agree | open | owner |
| Release steps: PR #24 + PR #26 merge, version 0.7.1, RC build, notes, `PRE_RELEASE_CHECKLIST.md` | prepared (`RELEASE_0.7.1_PLAN.md`) | owner's explicit approval for every merge / release step |

## 2. Native runtimes for Switch / Switch 2 - branch `claude/native-runtimes` (1 commit, 502bb65, based before v0.7.0)
Launch contract re-checked against the projects' own docs on 2 Dec 2026:
- **Peanuts:** `peanuts/docs/LAUNCHERS.md`.
- **Banana:** `android/FRONTENDS.md`; the repository moved to `git.eden-emu.dev/Wick3dPhant0m/BananaNative`.

| Feature | State | Evidence | Next (in order) |
|---|---|---|---|
| **Peanuts Native** (Switch): `dev.nxnative.android.peanuts/dev.peanuts.launch.LaunchActivity`, extra `game` = path | IMPL + AUTO (NativeRuntimesTest 6/6, NutshellEntries813Test 5/5) | contract re-read 3 Dec (LAUNCHERS.md / FRONTENDS.md); `.nutshell` entries scanned, deduped by title ID and opened by their own app (813, e7365d5a) | rebase on main after 0.7.1; HW launch with an owned, prepared game |
| **Banana Native** (Switch 2): `dev.bananative.android/dev.bananative.android.Launch`, extra `game` | IMPL + AUTO | contract unchanged 2 Dec; test package `dev.nxnative.android` stays out (ambiguous) | same as Peanuts; HW on a device that runs it (needs 12-16 GB RAM per press reports) |
| **Alternative Switch runtimes** (Eden + its builds, Eden Duo) | REL (update 326) + HW (Thor) | EmulatorCatalog | keep unchanged; native runtimes are added next to them, never replacing |
| **Alternative Switch 2 runtimes** | Banana IMPL; others NOT STARTED | press: a Switch 2 emulator (Hokkaido) now builds Banana Native ports | research each runtime's documented frontend entry before adding; one catalog entry each |
| **Per-game runtime selection** | IMPL (existing Game settings › Emulator, per console or per game) | update 326 + branch | HW: pick Peanuts for one game, Eden for another, both launch |
| **Compatibility filtering** (offer a native runtime only where it can run) | IMPL + AUTO on the branch (813) | NutshellEntries813Test | from the files only: opens (.nup / folder / .nup beside), prepares first (a plain dump: the runtime opens its Home with it - documented), or an entry that always opens in its own app; shown in Game settings › Emulator. HW: owner look |
| **NUP scanning + duplicate prevention** (a `.nup` beside a dump never makes a second record) | IMPL + AUTO on the branch (`.nutshell` too, 813: by title ID, in any folder) | rank 45 / 46 in RomScanner; NutshellEntries813Test | HW: a folder with .nsp + .nup + .nutshell shows one record |
| Peanuts' own pinned shortcuts ("Add to home screen", title-ID based) | not handled specially | VoltCap already accepts pinned shortcuts (PinShortcutActivity) | check one lands as a Switch game entry, not an app tile; no duplicate with the scanned record |

## 3. PXPlay - individual PS5 games (`psplay.grill.com`, already in GameClients / Continue playing)
Facts, re-checked 2 Dec 2026:
- PXPlay for Android 9.0.0 added per-game home-screen widgets: tapping one opens that game directly on the selected console. The release notes also mention improved widget launch handling.
- There is no documented Android intent, deep link or title extra; the PC build's direct launch / Steam shortcuts don't exist on Android.

| Feature | State | Next |
|---|---|---|
| PXPlay app entry, Continue playing, opened-app handling | REL (update 450 / 451) | keep |
| **Per-game widgets** (bind PXPlay's game widget, fire its own click on A) | BUILT (931), not tested with a real PXPlay (HW-127) | spike in the QA app: list PXPlay's AppWidgetProviderInfo (`dumpsys appwidget`, read-only), bind through VoltCap's existing AppWidgetHost (second-screen Hub, update 386), send the widget's own PendingIntent |
| **Pinned shortcuts** (if PXPlay offers "Add to home screen" per game) | BUILT (931), not tested with a real PXPlay (HW-127) | VoltCap is a home app and accepts `CONFIRM_PIN_SHORTCUT` already: check on a QA handheld |
| **Individual PS5 game entries with artwork + direct launch** | BUILT (931), not tested with a real PXPlay (HW-127) | each bound widget / pinned shortcut becomes one PS5 game record (existing PS5 platform, artwork lookup, categories); the PXPlay app entry and existing PS5 entries kept; no duplicates |
| Owner steps | - | PXPlay 9.x on a QA handheld + console pairing |

## 4. AutoTDP / performance - PR #25 (`claude/autotdp-audit`, kept separate)
| Feature | State | Next |
|---|---|---|
| AutoTDP, per-game tuning, Heat Guard, Underclock, R1 controls, Recents restore | REL (v0.7.0) | protected by TuneOverride682bdTest / HeatGuard682bdTest |
| 779-782 improvements (first target at caps, one performance scope, budget re-detect on charger, session-only R1) | IMPL + AUTO + SIM | HW-38 (read-only clock tables) and HW-39 (simulated controls): packets exist, OPEN |
| Fail-safes HW-36, **real-clock crash recovery HW-40** | BLOCKED: needs the owner's separate GO for real clocks / fan | release-blocking for PR #25 only; never part of a release without it |

## 5. Coverless / fallback artwork (owner 2 Dec: keep on the roadmap, do not derail 0.7.1)
| Piece | State | Where |
|---|---|---|
| A picture that fails to load shows the name / title, never a blank tile (StyleArtFailed) | IMPL + AUTO - **in 0.7.1 (810)** | `claude/statusbar-2` |
| No-art plates: whole names on tiny tiles, one name per tile (nameOnPicture, showPlate), Twin showcase / Magazine | IMPL + AUTO - in 0.7.1 (809 / 810) | same |
| Smart Artwork 776-780 (setting "Missing wide artwork"; cover-only games whole on wide cards; sharp app icons at real resolution; console-coloured plates >= 4.5:1; icon-only wide cards; hero carousel backdrop for no-art games) | IMPL + AUTO + HW-34 AUTOMATED PASS (KONKR fd70684, RP Classic 7e13c9d / f8a54d2, consolidated 71b94e4 3 Dec); "As designed" default. **Owner approvals open:** (a) the As designed / Automatic galleries (`hw-20261203-71b94e4/gallery`, band cases `hw-20261203-7e13c9d/gallery`), (b) then Automatic as the default for users who never chose (stored choices kept) | `claude/smart-art-fallback` (47 commits ahead of main: needs a rebase on 0.7.1) |
| Remaining scope | NOT STARTED | ROADMAP_POST_070 section G: wide capsule fallback, hero / featured cards, banners, consistent tiles / cards / lists, icon-based art for Android apps / emulators / utilities / native runtimes / PXPlay entries, backgrounds / spacing / title placement, no stretched icons / empty placeholders / generic blocks |

## 6. Other requested work still open (detail: ROADMAP_POST_070 E / F)
| Item | State |
|---|---|
| Save Sync two-device end-to-end (A1) | AUTO + owner's own test; QA HW not done - owner step |
| AYN Thor dual-screen (HW-19 / HW-26) | OPEN until the Thor is back |
| Physical-media pickup / return as one object | IMPL, owner review pending |
| Play / category-chip anchor rule (`claude/v0674-play-anchor`) | IMPL, owner decision |
| Pixel font 62.5 % / D403 (`claude/v0674-pixel-font`, `pixel-font-small`) | IMPL, owner comparison |
| Badge styles (Top Clip, Hanging Bottom) | plan only (`claude/v0674-badges`) |
| GB / GBA physical-model prototype (`claude/gb-geometry-proto`) | IMPL, not approved - owner |
| Row placement / Edit Home (Task 1) | REL + AUTO, HW NOT TESTED (HW-24) |
| Performance D379 (`claude/exp-arcadeb-focus`), D386, D387, D389 | OPEN / PARTIAL |
| Hardware queue items not in the 0.7.1 re-run | see HARDWARE_QA_QUEUE.md |

## Order after 0.7.1 (each validated on its own before it touches the release line)
1. Coverless / fallback artwork: rebase `claude/smart-art-fallback`, then section G - the most visible gap.
2. Native runtimes: rebase `claude/native-runtimes`, add `.nutshell` / `title_id`, compatibility filter, then HW launch proof.
3. PXPlay: the read-only widget / shortcut spike on a QA handheld, then per-game PS5 entries.
4. AutoTDP: HW-38 / HW-39 now; HW-40 only with the owner's GO.
5. Section 6 items as the owner decides.
