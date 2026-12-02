# Hardware validation runbook - for Claude Code running locally on the owner's Windows PC (v0.7.1, final phase)

**Audience:** the local Claude Code session with adb and `tools/adb_mcp`. The owner only connects each handheld by USB and
does the few checks marked **OWNER** below. Everything else is automated and graded here.
**Build:** the frozen QA APK named in the newest packet in `docs/claude/hw_handoffs/`. One install per device, nothing else.

## Hard rules (CLAUDE.md "Hardware QA levels"; owner, 30 Nov 2026)
- **LEVEL 1, the QA app `com.shelf.launcher.qa` only.**
  - Never install, update, clear, start, stop or press anything in the owner's Voltcap (`com.shelf.launcher`).
  - Never change Android system settings.
  - USB only: no wireless / `ip:port` / `_adb-tls-connect` serials.
  - **Never the Google TV Streamer.**
- **Preserve production data.** Every suite saves and restores the QA app's own settings. `sb2run.sh` FAILs if the production app's install state changed.
- **AutoTDP stays separate** (PR #25):
  - only HW-38 (read-only) and HW-39 (simulated) with the pinned AutoTDP APK;
  - **no HW-40 / real-clock, fan or thermal testing**.
- **No merge, no release, no production install** without the owner's explicit approval.
- Evidence is labelled QA + build id. Cloud renders are never hardware evidence.

## Steps per device (repeat for each connected handheld)
1. `adb devices -l`: the serial is listed as `device` with `usb:` (not tcp / tls).
2. Check the device:
   ```bash
   node tools/adb_mcp/guard.js check-target <serial>
   ```
   Expect `"qaInstallAllowed":true`.
3. Install the frozen APK with the guarded `install_apk` tool (it refuses anything but the QA app). Verify the hash first:
   ```bash
   sha256sum qa-apk/<short>/*.apk
   ```
   It must equal the packet's SHA-256.
4. Run the session's suites (from the project root, Git Bash). They need no input:

   | Device | Command |
   |---|---|
   | KONKR `BW0306N230000845` (S1) | `sh tools/qa/tools/sb2run.sh BW0306N230000845 s1konkr "core extra pages fill cold"` |
   | RP Classic `MC94516AQF091001112` (S2) | `sh tools/qa/tools/sb2run.sh MC94516AQF091001112 s2rpc "core extra pages fill pop13 d64 cold"` |
   | RP Nova `d3641c41` (S2, if connected) | `sh tools/qa/tools/sb2run.sh d3641c41 s2nova core` |
   | Thor `3140972f` (S3) | `sh tools/qa/tools/sb2run.sh 3140972f s3thor core`, then the guided dual-screen steps below |
   | Flip 2 `2037b27d` (S4) | `sh tools/qa/tools/sb2run.sh 2037b27d s4flip "core pop13"` |
   | Odin 2 Portal `b92036fb` (S4) | `sh tools/qa/tools/sb2run.sh b92036fb s4odin core` |
   | KONKR, all 53 layouts (when time allows) | `sh tools/qa/tools/sb2run.sh BW0306N230000845 s1konkr53 "all1 all2"` |

   - Each suite stops itself at 15 minutes.
   - A suite can be run alone, e.g. `... s2rpc pop13`.
5. Read `qa-out/<run>/RESULT.txt`:
   - one line per check;
   - exit 0 = every check PASS;
   - FAIL / INFRA lines name their evidence file.
   - Never report a PASS that isn't in that file.
6. Ask the owner for the **OWNER** checks below, with the files to look at.
7. Record the results:
   - the evidence folder `docs/qa-evidence/hw-<date>-<sha7>/` (screenshots, RESULT.txt, graded JSON);
   - a `SUMMARY.md` entry;
   - `tools/qa/defects.json`: verified only with this device evidence;
   - `docs/claude/RELEASE_COMPLETION_CHECKLIST.md` (A2-A5 rows, measurable progress).

## Lessons from S1 / S2 (1 Dec, 795) - now handled by the tools
- Every suite starts in a **fresh QA-app process** (`qafresh.sh`): a second preview in one process used to fall back to Classic (D424). runcheck now FAILs any still whose dump shows another layout.
- **"Who's playing?"** after a restart is passed with one guarded B (D425).
- The **popup gate** runs in batches of 10 layouts (D427). On the RP Classic a full x1.3 gate is ~60-70 min of device time.
- **Python on the PC:** sb2run finds `py -3` / `C:/Python 3/python.exe` itself. If it stops, set `PYTHON=` to a real python.exe (D429).
- **Android's "Use USB for" dialog** (RP Classic, after the USB connection re-enumerates) takes the focus, and the guards stop with nothing pressed (D423). **Before a run, and if a suite reports INFRA "could not be started fresh":** tap **CANCEL** on that dialog on the handheld, then re-run the suite. Never change the USB setting itself.

## Lessons from the S1 / S2 re-run (1 Dec, 797) - handled by the tools
- **`core` runs as two halves** (`core` + `core2`), each in a fresh QA-app process with its own 15-minute cap: on the RP Classic the whole list no longer fitted after the fresh start (D440b). Both halves are graded; the G / Twin shots are taken once, in the first half.
- **The cold suite pulls its stall stacks** (D439 evidence was missing) and records the QA app's ART compile state per sample (`<run>_cold<i>_art.txt`, also at the end of each `coldsample` line).
- **test_qa.py on Windows:** the device-script test classes need a POSIX `sh` and are skipped on Windows (D440a). The full self-test run is the cloud / Linux one.
- **statuscheck** no longer calls a cluster drawn uniformly smaller (the D409 last-resort fit) "cut" (D438).

## Lessons from re-run 2 (1 Dec, 799) - handled by the tools (800)
- **Check out the commit the packet names** - since 800 that is the build's pin / ledger commit, not the build commit itself, so popclip finds the APK in `tools/qa/builds.json` (D443). The APK still comes from the build commit's artifact or `claude/qa-apk-pins`.
- **Short re-run suite `recheck`:** Hero, Twin icons, Green core GAMES + MENU (x1.0 / x1.3, 2.0 off / on) - graded like `core`.
- **homecut** now also FAILs a no-art tile name or an app-marked label that slides at rest (D442) - such a line names its text and "shows N of M px".
- **cold:** the `art:` part reads the first real compile status and the number of error entries (D443).

## D439 cold-start A/B (S2, RP Classic `MC94516AQF091001112`, LEVEL 1, ~12 min; only if the `cold` suite is still slow)
The 796 build's cold start (1814-1856 ms) was sampled minutes after its install; 93473b9's (1271-1291 ms) after a longer time on
the device. A fresh install runs without its ahead-of-time compilation until Android's background dexopt, so first compare at the
same compile state:
1. Read the `art:` part of the three `coldsample` lines in `qa-out/<run>/cold_log.txt`.
   - `status=speed-profile` (or `speed`) and still > 1500 ms: a real regression - go to step 3.
   - `verify` / `quicken` / `run-from-apk`: not comparable yet - step 2.
2. Compile the **QA package only** (never the owner's Voltcap, never a system-wide job; **owner-approved 1 Dec 2026 for `com.shelf.launcher.qa` only** - no need to ask again), then sample again:
   ```bash
   adb -s MC94516AQF091001112 shell cmd package compile -m speed-profile -f com.shelf.launcher.qa
   ```
   ```bash
   sh tools/qa/tools/sb2run.sh MC94516AQF091001112 s2rpcA cold
   ```
   Under 1500 ms now: D439 = install-time compile state, not the app. Record it and stop here.
3. Only if still slow: the same steps on the previous pinned QA build, then back. Guarded installs of the QA app only:
   1. install `claude/qa-apk-pins` / `release-qa-93473b9/` with `install_apk` (hash checked against its SHA256SUMS);
   2. the compile command from step 2, then `sb2run.sh MC94516AQF091001112 s2rpcB cold`;
   3. reinstall the frozen QA APK, the compile command again, then `sb2run.sh MC94516AQF091001112 s2rpcC cold`.
   Compare B against C (same device, same library, same compile state); attach the three `cold_log.txt` and the pulled stall stacks.

## OWNER checks (only what needs eyes or a physical controller)
| When | What | Time |
|---|---|---|
| after each `core` / `extra` run | Open `qa-out/<run>/`. **(1)** Per layout: `*_on_*` is the status bar (Status Bar 2.0, the only one since 806 - approved designs); `CHAN_bar_on_*`: Channel with its own "Status bar" option on (a corner cluster, the grid under it). **(2)** `*_G_SHOP.png`: Rental shop with 3 shelves and its cases. **(3)** `*_G_BOX` / `*_G_SHELF`: the cases visible (G1 / G2). **(4)** TV room / Magazine: the console name whole, never cut (G3). **(5)** Disc station: a cartridge game's chip says **Disc View**, a PS1 / PS2 game keeps CD-ROM / DVD-ROM (G4). **(6)** Green core header whole (D399) | ~6 min |
| S1, physical controller | **(1)** A5 / D252: touch the screen once, then press the D-pad - the first press moves the selection. **(2)** On Arcade / Case flow / Night / Bar (Status Bar 2.0 is always on since 806): connect the pad - the whole cluster shows ~4 s, then the essentials. **(3)** Bind "Show the whole status bar" to a Select combo, press it. **(4)** Settings > Home > Extras > "Status bar on <layout>" card by D-pad: focus starts on the first chip, every chip reachable, B leaves | ~3 min |
| S1 | HW-32: Settings > Home > Name & logo > Alignment - each choice by D-pad (A cycles); the live preview follows; "Only this layout" keeps Classic's choice while Tile home stays As designed; restart the QA app - choices stay; then set them back to As designed | ~3 min |
| S1 / S2 `fill` | Watch `qa-out/<run>/*_fillon.mp4`: the highlight stays in place and the games slide round - never a jump back to the first card | ~1 min |
| S2 | D67: in the QA app, Edit Home > add a big game logo low on the screen, leave edit mode - the logo stays clear of the games row's name line; Undo / remove it afterwards | ~1 min |
| S3 Thor | HW-19: Android Home on the lower screen; HW-26: Volt second-screen text whole; a 2.0 layout on top with the second screen's own header unchanged. Then, if the owner wants AutoTDP evidence: install the pinned AutoTDP APK (`claude/qa-apk-pins` / `autotdp-89c0750/`, SHA-256 1178d545...) for HW-38 (read-only) and HW-39 (simulated) only, then reinstall the frozen QA APK | ~4 min (+ AutoTDP) |

## If something goes wrong
- `STOP` / `ABORT` in the output: nothing more was pressed. Then:
  1. bring the QA app back: `adb -s <serial> shell am start -n com.shelf.launcher.qa/com.shelf.launcher.MainActivity` (the QA package only);
  2. put its values back: `adb -s <serial> shell 'cd /data/local/tmp/vqa && sh sb2session.sh --restore'`.
- The production app shows up in front:
  - press nothing;
  - record it as a defect (D334 pattern);
  - bring the QA app back as above.
- INFRA lines are not failures of the app. They mean the evidence is missing (asleep display, wrong screen, a dump not written). Re-run that suite once. If it repeats, report it as INFRA; never as PASS.
