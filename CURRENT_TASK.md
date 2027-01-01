# AYN THOR: the dual-screen build 846 - START HERE for this branch
**RUN on 1 Jan 2027 with qa-846-21596cd on the AYN Thor (docs/qa-evidence/hw-20270101-846, QA device), 0 crashes, 13 minutes. HW-61 step 15 PASS: D647, D648, D649 verified; D645 only seen blurred behind the Voltcap row, nothing wrong. Step 14: Options in five layouts, D638, D640 (six layouts), D641 (eight), the dashboard's Games PASS. New: **D650 first** (Library panel: the game's name is missing when its logo can't be loaded; the museum branch's LogoElseName is not here), D651 (Voltcap row: a hole under the name), D652 (File select: the story stops in the middle of a sentence), D653 (dashboard's Music with nothing playing is almost empty), D654 (dashboard's Art on plain black when a picture fails). Left: see HW-61. The owner's request for a play calendar stands below. Your next free number: D655.**
**RUN on 1 Jan 2027 with qa-844-d93f33e on the AYN Thor (docs/qa-evidence/hw-20270101-844, QA device), 0 crashes, 13 minutes. HW-61 step 13 PASS for the 14 pairs and everything a library without play history can show: D625, D632, D633, D635, D636 verified, D634's popup opens at once. Options in Bubble home and Terminal's lower screen by pad PASS. At rest: Bubble home 37 pictures a second above and 23 below, Night menu 37 and 0 (49 in 842). New: D637 (Edit Home, + Add: 'Done' cut in half in Bubble home, Pocket camera, Card binder, Terminal), D638 (Side panels, lower screen: the lit row's first word 1.8 : 1). Left: see HW-61. Your next free number: D639.**
**Build: qa-846-21596cd** (`voltcap-qa-21596cd.apk` from the chat, or `gh run download 53124725864`; APK SHA-256 `6793f09e5361424f8174575b32e8385d0f4c5fa05ee330e53e9b5ecb87290e18`; full check: run 53124725861, success)**.** Rules as in the qa-842 block below (USB serial 3140972f, Level 1, `install -r` only, 15 minutes, everything put back). Order: HW-61 step 15, then 14, then what step 13 lists as "Left". Don't repeat what passed. Results as `thor-results-dual-846.md` and `.patch`; new defects from **D650** in this branch's `tools/qa/defects.json` (the two you called D637 and D638 are D648 and D649 here). No merge, no pull request, no release.

## OWNER'S REQUEST, 1 Jan 2027 (not started, nothing decided but this): a play calendar
Owner's words: "Maybe also add a calendar to the app with like a hot streak of playing games and on which day what I did; it can be previewed either as a 2nd screen thing or a new thing like a widget or like a thing like Save Vault", then: "Or just write it in the handoff or the md".
- **What it is:** a month with a mark on every day something was played, a flame with the days in a row; a day chosen (D-pad and touch) shows what was played that day and how long.
- **Where (the owner left it open, ask before choosing):** a page of its own like Save Vault, a page of the second screen, a widget on the Widgets page. Suggestion: one page of its own first, then the same month small as a widget and on the second screen.
- **Already there:** `PlaytimeStore.loadSessions()` has game, start and length of each session (the newest 3000, so old days can be missing: say so, never show them as "not played"); `YearRecap` and the Stats page count days in a row; `StatsExclusions` and the recap's hidden games must be left out here too; other handhelds' sessions come in by `OtherDevices` / recapOtherDevices. Achievements have their own dates and could stand on the day.
- **Mind:** sessions over midnight, the clock format and first day of the week as Android has them, the year change, an empty month (EmptyState), single-screen handhelds, x1.3 text; nothing made up for days without data. Made-up days for QA: `voltcap_test_playfix on`.

# AYN THOR: the dual-screen build after 843 (history)
**RUN on 31 Dec 2026 with qa-843-2f0baf8 on the AYN Thor (docs/qa-evidence/hw-20261231-843, QA device), 0 crashes, 10 minutes. HW-61 step 12 PASS: D626 to D631 verified. PASS too: both screens change together, the second screen off, windows in four more layouts, theme Lobby, x1.3. FAIL: D625, a game never played is started by a tap on 'One hour in'. New: D632 (Save sync, Cloud, No manual yet don't follow the layout), D633 (white words on pale keys). Left: see HW-61. Your next free number: D634.**
**Build: qa-843-2f0baf8** (`voltcap-qa-2f0baf8.apk` from the chat, or `gh run download 53035892876`; APK SHA-256 `fd6d91ee342cbeb7cba7f5b32bf1b3dcb78195aecd220717777a12e46c637b31`; full check green, run 53035892930)**.** Rules as in the block below (USB serial 3140972f, Level 1, `install -r` only, 15 minutes, everything put back). Order: HW-61 step 12 first (the fixes), then what HW-61 lists as "Left". Don't repeat what passed. Results as `thor-results-dual-843.md` and `.patch`; new defects from **D632**.

# (history) the dual-screen check of qa-842, HW-61 steps 1 to 11 (31 Dec 2026)
**RUN on 31 Dec 2026 on the AYN Thor (docs/qa-evidence/hw-20261231-842, QA device), 0 crashes, 13.5 minutes. PASS: all 47 companions at the normal text, the three modes, the parts, windows from the lower screen, D622, D623. FAIL: frames drawn at rest (49 a second; with the dashboard too, compare D18). New: D627 (Sort games doesn't follow the layout), D628 (pale windows: Rare and the empty meter faint), D629 (Pocket Quest: the lit quest's points can't be read), D630 (Player / Music do nothing without a song), D631 (name on a missing cover faint on pale layouts). Going back to a museum build: this build turns `ach_place` AUTO into CORNER. Left: see HW-61. Your next free number: D632.**
**Build: qa-842-b28664d** (`voltcap-qa-b28664d.apk` in the owner's Downloads, or `gh run download 53023804102`; APK SHA-256 `5eb5fbf24d03a44b6fab832cd447b903e3f207e22168c7fdc9172bc5be4aa1f8`, tools/qa/builds.json; full check of the same commit green, run 53023804044). Owner's words: "Hardware review on the AYN Thor (USB, serial 3140972f), Level 1 only: the isolated QA app com.shelf.launcher.qa, never the real Voltcap." Do not merge, release or open a pull request.
1. `git fetch origin claude/sleepy-darwin-fo12qy`; look at local changes first, never overwrite them. Read CLAUDE.md, the top entries of SUMMARY.md (842, 841) and HW-61 in docs/claude/HARDWARE_QA_QUEUE.md.
2. `adb devices -l`: serial 3140972f on USB (not `ip:port`, not `_adb-tls-connect`). Check the APK's SHA-256, package `com.shelf.launcher.qa` and signer 4d133dde, then `adb -s 3140972f install -r`. It has the same version number as the museum builds (qa-915, qa-917), so it goes over them and they go back over it; never uninstall, never clear data, never `-d`. A refusal to install: stop and write it down.
3. Write down every setting before you change it; run HW-61 in the order it gives; at most 15 minutes on the device; keys and taps only while the QA app is in front.
4. Put everything back. Evidence labelled QA (device), never mixed with CLOUD RENDER. PASS only with a screenshot or a log; the rest NOT TESTED.
5. Results as `thor-results-dual.md` (under each step: PASS / FAIL / NOT TESTED) and one `thor-results-dual.patch`; new defects from **D627** in this branch's `tools/qa/defects.json`. The PC can't push: the owner carries both files to the cloud chat.

# LOCAL SESSION ON THE OWNER'S PC: Retroid Flip 2 (owner, 25 Dec 2026: "flip 2 is connected", "you check all yourself") - START HERE
**RUN three times on 25 Dec 2026 on the Flip 2 (qa-831, -832, -833; docs/qa-evidence/hw-20261225-831 to -833). HW-57 PASS: 0 crashes, D597 to D600 fixed. Update 834 fixes the small ones it found (D601 to D606). Next session: **HW-58**, then what the -833 RESULTS.md lists as NOT TESTED; the steps below as before.**
**Cloud, 31 Dec 2026 - Updates 839 + 840 on `claude/sleepy-darwin-fo12qy` (same request; NOT merged / released - waiting for the owner's review):** 839 - general windows (Settings, shared dialogs, the Save vault) follow EVERY layout when "Windows follow the home layout" is on (`WindowLook.Style.LAYOUT`, made from the layout's own game window; 841: ON by default by the owner's decision, and theme-wearing layouts keep the theme's grounds). 840 - seven more companions (`ui/LowerCompanions3.kt`: fact sheet, collections, top charts, sleeve notes, up next, system status, trophy shelf): 23 companions for 47 layouts, none shared by more than four. SIMULATOR ONLY; hardware = HW-61 (steps 9, 10 added). NEXT (not done): a companion that is only its own for the 13 kinds still shared; composition / motion of general windows per layout; performance and everything on hardware.

**Cloud, 31 Dec 2026 - Update 838 on `claude/sleepy-darwin-fo12qy` (owner: "Unified dual-screen experience"; NOT merged / released - waiting for the owner's review): stage 1 done - a functional COMPANION for every layout's lower screen (`ui/LowerCompanions*.kt`: 16 kinds - remote, case + back cover + manual, media drive, arcade deck + high scores, save vault, magazine pages, media controls, play history, live widgets, quest log, card binder, command line, system menu, art gallery, A-Z index, pick for me) and three modes (Adaptive / Universal dashboard / Custom per layout) + parts. Simulator-checked only (`Companion838RoboTest`). NEXT: layout-aware general windows for every layout (WindowLook has 17), own companion variants for the layouts that share one, paired previews of secondary windows, hardware (HW-61). See SUMMARY 838.**

**Cloud, 31 Dec 2026 - Update 837 on `claude/sleepy-darwin-fo12qy` (owner: "make the layout-specific scenes too, like the tv room console ... keep it all in the same style"): all 47 halves are dressed as their layout (`ui/LowerScenes.kt`: a stage for the picture - the TV set and console, the record and crate, the arcade cabinet ... - and faint still backdrops), drawn in the half's own look, nothing animated; the header says "5 / 12". Cloud render and tests only: **HW-60** (now with step 9) blocks 836 + 837.**
**Cloud, 31 Dec 2026 - Update 836 on `claude/sleepy-darwin-fo12qy` (owner: "Do many more than just those" - second-screen styles): every layout without a two-screen design draws its own lower half on the second screen (`ui/LowerHalf.kt`, 47 layouts, four arrangements, each in its game window's look; Settings > Screens > "Second screen matches the layout", on by default). NOTHING of it has run on a second screen: **HW-60** (Thor) is release blocking for it. Next where the owner wants more: a layout-specific scene per half (TV room's console, the crate's sleeve).**
**Cloud, 31 Dec 2026 - Update 835 on `claude/sleepy-darwin-fo12qy` (whole-UI review, D607-D617; not merged, not in v0.7.2): a picture that can't be loaded no longer leaves an empty tile, the Side menu's facts are readable, Settings wording. Its hardware check is **HW-59** (after HW-58). Owner, 31 Dec: "use favorite and fix the rest too" - D610 (one spelling: Favorite), D611 (a case without a cover shows the game's name), D612-D617 (Settings header, Arctic's double clock, achievement descriptions on two lines, the side menu's long entry, Circuit labels, Record crate's track list) are fixed on the branch too.**
The owner has asked for this check and isn't a coder: do it yourself, explain in plain words, ask only for what needs a hand.
**LEVEL 1 only** (CLAUDE.md "Hardware QA levels"): the QA app `com.shelf.launcher.qa`, never the owner's Voltcap; USB only; max 15 minutes on the device; put everything back.
1. `git fetch origin claude/beautiful-edison-au83l0` and use that branch (look at local changes first, never overwrite them).
2. `adb devices -l`: exactly the Flip 2, on USB (not `ip:port`, not `_adb-tls-connect`). Note its serial, Android version, screen size, free space, battery. "unauthorized": ask the owner to tap Allow on the Flip 2.
3. **Ready: qa-833-328546c** (`voltcap-qa-328546c.apk` in the owner's Downloads, or `gh run download 51840573603`; APK SHA-256 `851cf43c379dd95cce2f6298a2cc5996df15c05d7a55f494d87715e19c9c237e`, tools/qa/builds.json). Installs over qa-832 with `install -r`, nothing to remove. In general: the artifact `qa-device-apk-<sha>` of the newest successful run of `qa-device-apk.yml` on this branch (`gh run list --workflow qa-device-apk.yml --branch claude/beautiful-edison-au83l0`,
   `gh run download <id>`). Check `SHA256SUMS`, package `com.shelf.launcher.qa` and signer 4d133dde before `adb -s <serial> install -r`. An existing QA app signed otherwise: stop, never uninstall.
4. Evidence folder, `adb logcat` for the QA app, then `docs/claude/HARDWARE_QA_QUEUE.md`: **HW-58** first, then HW-55, HW-54, HW-53, HW-52, HW-51, HW-50, HW-49 as far as the 15 minutes go. PASS only with a screenshot or log;
   everything else NOT TESTED. A real Steam sign-in is the owner's to type; without it mark Steam NOT TESTED.
5. Also look for anything odd the list doesn't name (jumps, cut words, a press that does nothing, slow scrolling: `dumpsys gfxinfo com.shelf.launcher.qa`).
6. Write the results under each HW entry, new defects from D607 in `tools/qa/defects.json`, commit and push to this branch, and tell the owner in a few plain lines. No merge, no publishing, no fix pushed without its test.

# NOW (25 Dec 2026): v0.7.2 (83) is built, signed and a DRAFT (release 497037232, `main` 05e877a2, run 51650400290) - v0.7.1 is PUBLISHED, everything below this block is history
**DO NOT PUBLISH this v0.7.2 draft: touching any text field closes the app (D597, found on the Flip 2, `main` 05e877a2 has it; v0.7.1 doesn't).** **Owner, 25 Dec 2026: "Everything in v0.7.2"** - the whole branch (825 - 833) and 834 go into a new v0.7.2 build; HW-57 PASSED on the Flip 2 on 25 Dec 2026: pull request, merge, signed build (the owner's tap), new draft. Publishing still waits for their yes.
**Publishing v0.7.2 waits for the owner's clear yes** (they can't test on a handheld this week). Open hardware checks: HW-44 to HW-55 (owner connects a Retroid Flip 2).
Branch `claude/beautiful-edison-au83l0` now carries the NEXT version (825 R1 captions, 826 movement in every home layout, 827 Settings polish and tidy, 828 the look through everything, 831 achievements / Steam / R1 tiles, 830 nothing jumps from game to game, 829 no empty pictures and sharp covers). A signed build needs the owner's tap; never approve it for them.

# RELEASE NOW (owner, 3 Dec, at 99 % usage): ALL FOUR GATES AUTHORIZED, conditional on the mandatory checks below passing
Owner's words: "I authorize all four release gates, conditional on the mandatory safety and hardware checks passing ... Do not publish
if a mandatory check fails. Leave the existing fan behavior unchanged ... Only interrupt me for an essential manual action or a
release-blocking failure." Candidate: `claude/release-0.7.1-autotdp` (app code 6ac96e6d; later commits are docs), QA pin
`release-qa-6ac96e6/` (APK 60a1a888...). No new development.
Sequence (stop at the first FAIL, publish nothing, tell the owner the one failing item):
1. Local: the mandatory checks in "FINAL" below (items 1-2; G5 = the owner's ~10 min on the pad - the one manual action to ask for).
2. Local -> Cloud message "mandatory checks PASS" -> Cloud opens the PR `claude/release-0.7.1-autotdp` -> `main` and merges it
   (merge commit; main is an ancestor, no conflicts). If Cloud is unavailable, Local may do the same with `gh api` (REST).
3. Local (PC, keys stay there): RELEASE_0.7.1_PLAN.md section 5 steps 1-6 on main - assembleRelease + assembleCompat, apkinfo =
   com.shelf.launcher / 82 / 0.7.1 / signer 88ce4b67... (v0.7.0's), secret scan exit 0, freeze_rc.py 0.7.1 rc1 + --verify.
4. Local, LEVEL 3 (authorized): `adb install -r` the frozen release APK over 0.7.0 on ONE handheld (never uninstall); before / after:
   layouts, profiles, categories, games, artwork choice, lights colour unchanged; app starts, a game launches, Settings opens.
   Rollback: reinstall v0.7.0's APK with `-r -d`.
5. Local: publish per PLAN section 6 - tag v0.7.1 on main's merge commit, release "Voltcap 0.7.1", text = the GitHub block in
   RELEASE_0.7.1_NOTES.md, assets compat APK, APK, .dm profiles (frozen copies, hashes checked), mapping.txt archived.

# FINAL (3 Dec late, owner: feature FREEZE; release 0.7.1 incl. validated AutoTDP, fan unchanged) - local session
**Final QA build: `qa-817e-6ac96e6`, APK SHA-256 `60a1a8881d23e0087cfffc05b59f5a5d62dc9967a7928c8ee7edf03b5d824434`, pinned
`claude/qa-apk-pins` `release-qa-6ac96e6/`; branch `claude/release-0.7.1-autotdp` (CI verify 47216955892 + QA 47216955894 green).**
Reuse evidence (owner): app code since qa-817-e5caa69 changed ONLY the tuner / performance files (device/tune/*, DeviceControls,
TunerContent, R1Extras, QuickSettings, PerfOverlayService, OverlayControlActivity, TestHooks). So I1 / I2 / I3 / I4 / I7 results on
e5caa69 or 1ae00664 stay valid - do not repeat them. Mandatory only:
1. Any of I1 I2 I3 I4 I7 not yet run on e5caa69 / 1ae00664: run it once on 6ac96e6 (no others).
2. M1 (6ac96e6, KONKR + RP Classic, LEVEL 1): guarded install over the previous QA app, start, home, Settings > Performance (tuner page:
   KONKR shows the Mali note, no GPU controls; RP Classic shows its controls), close. No clock writes (QA app is root-blocked).
3. HW-38 / HW-39 core / HW-40 / D511 / D512 hardware evidence (claude/autotdp-071 5f4d0e6d) is reused; the 779 fan changes are OFF in
   this build (TuneFailSafe.FAN_CHANGES_ENABLED = false), HW-36 not needed.
4. Owner: G5 physical controller (~10 min, QA app).
Then the owner's release gates (RC checklist "FINAL PATH"): merge -> signed build on the PC -> LEVEL 3 upgrade over 0.7.0 -> publish.

# NOW (3 Dec, owner: release 0.7.1 today if the required checks pass) - local session, LEVEL 1, QA app only
Scope APPROVED by the owner (3 Dec): stabilization + Smart Artwork (Automatic) + native runtimes / Joey64 + theme-colour lights. AutoTDP's
remaining changes EXCLUDED (not in 0.7.1). **QA build: `qa-817-e5caa69`, APK SHA-256 `961eabe8...`, pinned `claude/qa-apk-pins`
`release-qa-e5caa69/`** (packet `docs/claude/hw_handoffs/20261203-e5caa69.md`). Plan: `docs/claude/RELEASE_0.7.1_INTEGRATION_PLAN.md`.
**KONKR information-only patch (owner: coordinate with Local):** Local writes it (KONKR: no PServerBinder, Mali GPU - the tuner shows the
facts and offers no clock / GPU control there; no AutoTDP code). Push it as ONE commit on top of `claude/release-0.7.1` (fetch + merge,
never force) with `[qa-apk]` and its unit test; the cloud then pins that APK and the checks below that it touches are re-run on it
(the tuner screen on the KONKR); everything else stays valid on e5caa69. If it isn't ready, 0.7.1 ships without it.
Final hardware checks - only these:
- I1 Missing wide artwork = Automatic default: one walk Tiles / Hero tiles / Hub - RP Classic x1.3 + KONKR band (no flicker, focus = art).
- I2 Install over the 816b QA app with a stored "As designed" -> still As designed after the upgrade.
- I3 HW-42 Joey64 + Peanuts planned-launch log (owner-present `am start` replay only if the emulator is installed; else NOT TESTED).
- I4 D494 Pocket x1.3 crowded clashcheck + D503 Hero tiles QA Case PS3 shot.
- I7 Controller lights popup (Quick settings > Lights > Theme colour): popclip gate; the two sliders step with the D-pad; the sticks
  change once a value settles (no flicker while dragging); a picked colour unchanged.
- G5 physical controller (owner, ~10 min). AutoTDP: `claude/autotdp-071` merged last only if HW-36/38/39/40 PASS (HW-40 owner GO).

**Current task (2 Dec 2026, update 812):** v0.7.1 = PR #24 + PR #26 (`claude/statusbar-2`, draft) with **Status Bar 2.0 as the permanent and
only status bar** (no preview toggle, no legacy bar - never restore them). PR #25 AutoTDP stays separate (HW-40 not approved).
**LOCAL SESSION (owner's PC) - next step, no need to ask the owner again:** run the newest packet `docs/claude/hw_handoffs/20261202-529913e.md`
(QA build 812, APK `72db42b6...`, pinned `release-qa-529913e/` - you pinned it, commit 803c5116): guarded install on the KONKR and the RP
Classic only, the R0d commands it lists (unattended; clashcheck now also fails one label drawn twice on a line), then push the evidence
(qa-evidence + RESULT.txt) to `claude/statusbar-2`. D486 was not reproduced in the cloud - record what DOWN does, don't grade it.
LEVEL 1 only (QA app); nothing on `com.shelf.launcher`; no Thor / Google TV Streamer / wireless ADB; never report an injected-input result
as a physical-controller one. Nothing is merged or released without the owner's explicit approval.
**Everything still to finish, also past 0.7.1 (native runtimes, PXPlay, AutoTDP, fallback artwork): `docs/claude/VOLTCAP_COMPLETION_CHECKLIST.md`.**
Full state: `docs/claude/DEV_HANDOVER.md`, `docs/claude/RELEASE_0.7.1_PLAN.md`.
(810's packet `20261202-14897f7.md` is done - its evidence is `docs/qa-evidence/hw-20261202-14897f7/`.)
**3 Dec (local PC session): 812's packet is DONE on the KONKR + RP Classic and 814 (Classic shared content inset, D495) is verified on both -
`docs/qa-evidence/hw-20261203-529913e/README.md`.** Open for 0.7.1: D485 (search hit focus), D486 (Settings card column), D456 (Arcade reveal
drops the %), D498 (Pocket Quest x1.3 chip cut), D491 (no-art name twice when the picture failed), D496 (Hub / Bar / Hero tiles alignment).

**IN PROGRESS (update 514, staging only, checkpoint 38, FEATURE FREEZE — STOP for the owner's approvals):** focused stabilization done: "Who's playing?" fills the RP Classic (edge to edge), wide covers on 3D cases fixed (stand-in check + wrap bound), Case Flow title ghost, Side drawer and art-pack sheet fixed on 4:3, Classic Shelf pacing measured (even, GPU-bound, no change); patch 75e70fc1, release APK b6c72313. Next (owner): KONKR, backups P2–P7 (P7 sync off), Part B one step at a time, merge go.
**IN PROGRESS (update 513, staging only, checkpoint 37, FEATURE FREEZE — STOP for the owner's approvals):** Ken Burns kept smooth (511, measured); Game shelf flash fixed (Nova 8→0, Classic 7→0); Camera / Night / Panels narrow-screen words fixed; "Who's playing?" settles when idle; Retroid Classic + Nova QA done; backup plan DATA_BACKUP_513.md; patch b0d1b0d8, release APK 50eb3b30. Next (owner): KONKR, backups P2–P7 (P7 sync off), Part B one step at a time, merge go.
**IN PROGRESS (update 512, staging only, checkpoint 36, FEATURE FREEZE — STOP for the owner's release approval):** 0.6.68 / vc 75 staged (release APK ac387697…), release ignores the hooks file, Thor hooks file removed after backup, Ken Burns sub-pixel steps (CPU down, frames slower — owner judges), recovery = roll forward. Next (owner): KONKR, Part B step by step, merge go.
**IN PROGRESS (update 511, staging only, checkpoint 35, FEATURE FREEZE — waiting for the owner's release decision):** idle effects settle at 10 s (verified Thor + GT78), Part A done, rollback tested on the QA app, release plan in docs/RELEASE_PLAN_511.md. Next (owner): approve versionCode 75 + merge; Thor hooks file; KONKR regression; Part B one step at a time.
**IN PROGRESS (update 510, staging only, checkpoint 34, FEATURE FREEZE):** Game shelf bob settles after 10 s idle (verified Thor + GT78), stabilization pass, release prep (REAL_INSTALL_510.md). Next: owner approvals — KONKR regression when connected, supervised real install (Part B steps one by one), merge decision (versionCode).
**IN PROGRESS (update 509, staging only, checkpoint 33):** first-frame latency measured on the GT78 (no pre-warm kept — dialog composition dominates), SFC / Famicom Classic Mini CD assets no longer used, master backlog + release blockers. KONKR pending (not connected). Next: owner decisions (stabilization batch scope, SFC / Famicom CD, Shelf idle bob), KONKR regression, supervised sync regression.
**IN PROGRESS (update 508, staging only, checkpoint 32):** popup batch 508 done (case trip on Game shelf / Case stacks, Tile type on small screens, printed card front, cube light, undated timeline node, real colour logos on custom CDs + regional keys; GT78 first A = profile picker, not a bug), checked on Thor / GT78 (VOLTCAP_508_BEFORE_AFTER.pdf). Next: owner review; window first-frame pre-warm on the GT78; KONKR.
**IN PROGRESS (update 507, staging only, checkpoint 31):** popup batch 507 done (Popup windows setting Follow layout / Instant; P1 families: Game shelf / Case stacks case flight, Console stack, Cover details, Tile / Grid, Twin clamshell + second-screen shade, Card binder turn-over, Cube, Hub, Timeline; Cinema title line; Channels key; custom CD band + colour logos), checked on Thor / GT78 (VOLTCAP_507_BEFORE_AFTER.pdf). Next: owner review; then remaining families' motion audit (Hero / Pocket / rest), KONKR.
**IN PROGRESS (update 506, staging only, checkpoint 30):** popup batch 506 P0 done (Layout Studio window, Disc station beside its player, Case Flow name band, Channel grid / Cinema colours, window-owned dim + motion, Motion Off immediate), checked on Thor / GT78 with before/after stills + motion (VOLTCAP_506_BEFORE_AFTER.pdf). Next: owner review; then P1 families (INDEX_CARD, TILE_CARD, TWIN_HINGE, Card binder, Cube, Hub, Timeline) and their motion; owner decision on 'The game's info: Just appear' gating popup motion.
**IN PROGRESS (update 505, staging only, checkpoint 29):** batch 505 done and checked on Thor / GT78 (8 popups in home colours incl. custom per-layout colours, Case Flow entrance, File select turn-over confirmed, spine and Hero side names whole, printed test disc: spin pauses / resumes). Open: owner pinch/pan test, owner look approvals, Case Flow window under Motion Off, KONKR, v0.6.68 freeze list in MASTER_BACKLOG.
**IN PROGRESS (update 504, staging only, checkpoint 28):** Inspect pause/settle/resume verified on the Thor with one finger (case, disc, N64 box, cartridge; case-step resume bug found + fixed); Disc Station / Circuit popups in layout colours (Thor screenshot); popup matrix + docs/MASTER_BACKLOG.md. Open: owner pinch/pan finger test, batch 505 popup palettes (8 scenes) + 2 entrance animations, owner look approvals, v0.6.68 freeze list in MASTER_BACKLOG.
**IN PROGRESS (update 503, staging only, checkpoint 27):** badges one panel (Thor A/B), logo title blank fixed (Thor Arctic), Case Stacks spine depth (owner look decision), layout-aware Settings follows a custom accent. Open: owner approval of the stacks look; spine/wheel text cut; Inspect pinch; real Pokémon Brown / RP Classic / KONKR; v0.6.68 freeze list in SUMMARY 503.
**IN PROGRESS (update 502, staging only, checkpoint 26):** case tops (Thor, cardboard/plastic), overlay tabs at ×1.6 (GT78), Pokémon Brown-path pak + memory-card fixtures verified. Open: Inspect pinch (owner), real Pokémon Brown / RP Classic / KONKR, badge preload, title jumps, layout-aware window polish, case tops in Case Stacks.
**IN PROGRESS (update 501, staging only, checkpoint 25):** 3 fixes verified on hardware in Voltcap QA (shelf shadow, coverless names, compact menu sheet). Open: Inspect pinch (owner fingers), cartridge / memory-card fixtures, case thickness / packing, KONKR check.
**IN PROGRESS (update 500, staging only, checkpoint 24):** Voltcap QA (isolated package) built and verified isolated on the Thor; Inspect pinch needs a finger test (insp500.sh); physical-media realism + focus/clipping repros still open. Owner: switch the Thor Drive switches back on.
**IN PROGRESS (update 499, staging only, checkpoint 23):** staging patch moved to staging_local (off main); Save Vault family colours, stale in-between art, shelf contact shadow (Thor-verified, owner look); Thor QA under option C, Drive switches left OFF for the owner. Next: owner re-enables Thor sync; focus/clipping/badges/title jumps need repros.
**IN PROGRESS (update 498, staging only, checkpoint 22):** Batch C/D safe parts done (Inspect pinch/pan/reset, fixture sheet, QA procedure); visual 3D / shelf / Cover Details / sounds / R1 extra tiles pending hardware or owner. Next: owner prepares a device (option C), then supervised QA of 497/498.
**IN PROGRESS (update 497, staging only, checkpoint 21):** D295 remaining Drive paths gated (auto-backup, last-played, Drive-only saves) + restore-sync BLOCKER (owner: a/b/c); Channel windows in the layout's real colours; families Arctic / Cinema / Desk / Shelf (opt-in); D294 ×1.6 panel fit (unit). Next: owner decision on D295 restore, then device screenshots (default vs custom colours), in-game overlay check, Batch C/D.
**IN PROGRESS (update 496, staging only, checkpoint 20):** windows phase 3 (Material tones in Channel window, Save Vault frame only; opt-in) — owner to approve windows496_comparison.jpg; D293 follow-up LayoutLookGate (Thor + KONKR snapshot = base); D294 overlay panel fit (fixture; ×1.6 still tall); D295 QA sessions no longer run Drive sync (CloudSync.qaPaused); charging light draw-only verified. Next: owner review; in-game overlay when a game run is approved.
**IN PROGRESS (update 495, staging only):** D293 fixed (preview-time setting writes held; setguard495.sh); overlay titles whole (unit only); Channel grid windows light (Thor verified); charging light still-state. Next: owner review of Channel grid window + battery; Save Vault window style; overlay on a device when a game run is approved.
**IN PROGRESS (update 494, staging only):** D137 carousel box 20–27 → 2 runs/move (frames unchanged: render-bound, stopped); D292 fixed; plain charging battery animated (KONKR verified); pinned comments scroll (unit only); Layout-aware windows phase 1 (Settings + Achievements, Channel grid / Cross menu, opt-in; Thor Settings verified). Next: owner review (window look, battery), D293 trace, overlay rule-11 titles, windows phase 2.
**IN PROGRESS (update 493, staging only):** D137 cause confirmed (Material LocalColorScheme, static, new each move while colours follow the art) + minimal fix (scheme handed on after 900 ms of still colours): CarouselItem 33 → 3–4.5 per move, janky warm 30 → 19 %; final 3D QA on staging (Inspect scan/silver/pack/cc, home poses, Save Vault clear + opaque 30/60/80/90) passed on the Thor; Brown / light cart / RP Classic / pinned comments on device NOT TESTED. Next: owner review; charging animation and Layout-Aware Windows later.
**IN PROGRESS (update 492, staging only):** 3D faces fixed (D289 seam order, D290 connector slot lines, D291 clear sides) — owner visual check on the video device / RP Classic; D137 measured: CarouselItem re-runs 33/move with unchanged inputs, modifier hypothesis disproven + reverted — next step needs approval; Game Spacing checked on 4 layouts; pinned comments sized as the list.
**IN PROGRESS (update 491, staging only):** R0 order kept (new tiles last), R1 Layout options (tile + list), R2 Game spacing tile (5 layouts), search jump lands on the exact group (KONKR fixed), layout list actions whole (Thor); D137 measured: not GPU, per-move recomposition — next step needs approval. Next: owner review.
**IN PROGRESS (update 490, staging only):** K4 measured fixed on Thor + KONKR (owner visual check); Settings S1 group headers; search index 627 → 872; colour source readout; R1 plan docs/R1_PLAN_490.md. Next: owner review; R0/R1/R2 need approval.
**IN PROGRESS (update 489d, staging only):** D287 QA launch block fail-safe (every launch path; verified KONKR); D285 KONKR regression clean (no ANR, popclip 6/6); K4 A/B nameless 90 → 0 (owner check); K2 before/after image ready; Settings proposal docs/SETTINGS_PROPOSAL_489.md (read-only). Next: owner review of K2 / K4 / proposal.
**IN PROGRESS (update 489, staging only):** D285 Panels ANR fixed + verified (flatTextFor3d on turned layers; reproduced on v0.6.67); D286 = QA artefact; K4 spines made ahead (first appearance 95 → 11); K1 Case stacks spacing works (carousel view); Save Vault KONKR read-only check (nothing changed today). QA incident D287 (a game launched ~18 s). Next: K1 other layouts, KONKR checks of 489, owner checks K2/K4.
**IN PROGRESS (update 488, staging only):** D284 fixed + verified (Thor / KONKR), touch areas measured; K3 verified; K4 reproduced, returning spines keep their name (first view still open); K1 Voltcap row / Tiles / Shelf / Cover details checked, Case stacks open; K2 still owner check; D285 Panels ANR found (pre-existing, high). Next: D285, K4 spines ahead of the scroll, K1 remaining layouts, owner checks K2/K4, photos for E1/E2, D2/D4 after launch OK.
**IN PROGRESS (update 487, staging only):** E7 owner-approved changes built and checked on the Thor / KONKR (Cover details paged story D263/D281, Twin pages D265, Play hierarchy, touch boxes, Cinema row); K2 layering and K3 Save Vault fixed; K4 not reproduced (guard added); K1 started (Game shelf, Cover details); E1/E2 photo list. Next: K1 other layouts, owner checks K2/K4, photos for E1/E2, D2/D4 after launch OK.
**IN PROGRESS (update 486, staging only):** E7 review page published for the owner (D263, D265, popup hierarchy, tiny controls, secondary buttons — A/B/C options, nothing implemented); D281 found (Thor Cover details drops the story); backlog K1–K5 in ROADMAP_070. Thor back on v0.6.67, settings identical. Next: owner E7 choices, K2/K4 repro details, D2/D4 launch OK.
**IN PROGRESS (update 485, staging only):** master request toward v0.7.0 — `ROADMAP_070.md` + SUMMARY 485 (checkpoint 9). Done: A2, B1, B4, D3 (Thor), E3 (KONKR), E5, E6, D257, D276–D280, C2 walk, A5 picker; partial: A1, A3–A5 (Sega CD), B2, B3, B5, C1, C2, D1 (BLOCKED), D4, E4. Next: D2 (owner OK to open an app on the Thor top screen), B2 clips on the KONKR, owner items, E1 / E2, QA tiers.
**DONE (update 467, staging only):** Stadium 2 / Case flow clipped action row fixed; popup geometry gate (R26) on 53×6 × KONKR + Odin, controller + touch, KONKR font 1.3; 13 popup defects fixed (D197–D209). **Next:** owner — D212 choices; D210 / D211 / Storage tab tap; density + Odin 1.3 + content variations NOT TESTED.
**DONE (update 466, staging only):** Plain colour default, Paper Mario colour fix, Snap front checked (RC-only D173), clear GBC + Famicom backs; SFC back blocked. **Next:** owner review of qa466_backs.png / qa466_box_colours.png, then batch 4 NES geometry; batch 5 regression.
**DONE (update 465, staging only):** batches 1-2 — box-face trace (N64 sides generated because no side scans exist) + "Plain colour from the box art" option (default FILL). **Next:** owner picks the default from qa465_box_sides_v2; batch 3 backs (clear GBC, SFC/PAL, Famicom), batch 4 NES geometry, batch 5 regression; Sega photos need a Sega library.
**DONE (update 464, staging only):** real cartridge scans proven unchanged RC vs staging (Silver / Crystal / Gold pixel diffs, REAL_SCANS_464.md) + RealScans464Test guards. **Next:** owner choice — NES shell re-measure, clear GBC / SFC / Famicom backs, Sega photos; popup animations; D137.
**DONE (update 463, staging only):** PhotoShells for every real cartridge / card console (matrix tools/qa/PHOTOSHELLS_463.md, sheets qa463_sheet_a/b); NES not photo-made (drawn NES sticker doesn't match the photos). **Next:** owner decision on re-measuring the NES shell; Sega photos (scan a Sega library); popup animations; D137; RP Settings slide.
**DONE (update 462b, staging only):** PhotoShells verified on the home screen (trace), turned sides / back now from the photo's plastic, sheet qa462b_cart_sheet.png (Silver real = PhotoShells). **Next:** owner OK on the sheet → extend PhotoShells to N64 / SNES / NES / Sega / DS / 3DS / Switch; popup animations; D137; RP Settings slide.
**DONE (update 462, staging only):** controller contract on all 53 layouts (Select = Settings everywhere, PQ fixed, 53/53 KONKR simulated input), themed category pickers (PQ / Green Core / Pocket classic own pages, Channel Menu / Cinema / Arctic Panes looks), photo-made GB / GBC / GBA paks from the library's own cartridge photos (contact sheet qa462, +12 MB). **Next:** owner look at qa462_cart_sheet.png + pickers462.png; physical-controller check; drawn rear / 90° side and GBA hack label still differ; extend photo shells to N64 / NES / SNES / Sega / DS / 3DS / Switch; popup animations / More; D137; RP Classic Settings slide.
**DONE (update 461, staging only):** D173 compiled + hardened (KONKR), Case stacks decoding ahead removed after A/B (D137 still open, render-bound), popup audit 318/318 on hardware + D183 shade fix, Brown option D printed Game Boy label (approval pending), D184 hacks no longer wear the base game's label. **Next:** owner approval of option D (Brown mock) and a GBA printed design; popup animations / More button recordings; SNES/NES/DS/3DS/Switch/Sega label checks on a device that has those games; RP Classic Settings slide; Case stacks render cost.
**DONE (update 460b, staging only):** D173 fixed (scans shared between internal / SD copies of the same file; KONKR verified), Case stacks measured (render-bound), Brown fallback options A/B/C sent. **Next:** owner's Brown pick; popup audit matrix; SNES / NES / DS / 3DS / Switch / Vita label captures; Case stacks fix; RP Settings slide.
**DONE (update 460, staging only):** real label scans first (459 designs off; QA hook fixed to show them), Labels folder, Cube hub name jump, KONKR Cube-tab crash, case layouts decoded ahead, D173 narrowed. **Next:** owner verdict on qa460 sheet + Brown fallback; D173 log build; RP Classic Settings slide + Thor checks when connected; other consoles' label audit; D137 on the KONKR.
**DONE (update 459, staging only):** generated cartridge labels per platform on the unchanged shells (real header codes only, FAN-MADE / HOMEBREW), moulded GAME BOY independent of the backs setting, Settings category slide (Thor smooth; RP directional but steppy). D175 perf re-measured = RC. **Next:** owner look at qa459/evidence/labels_459.png; 3DS / Switch / Vita / Sega / NES / CustomCarts captures; RP slide first-frame cost; controller L1/R1 path on the RP; D173 / D137 with the KONKR.
**DONE (update 458, staging only):** D175 GBA sides fixed (vanish at 90°, saw-tooth, striped column; Thor home + Inspect, other carts checked). D174 drawn Game Boy pak: full sticker, moulded GAME BOY, grain, softer light (RP Classic). D172 frame drops measured, still open (per-press UI frame). **Next:** owner look at D174 (crop cuts the box foot); D172 per-press recomposition trace; re-measure Thor GBA row on staging; D173 / D137 with the KONKR Pocket.
**DONE (update 457, staging only):** D172 Settings rows no longer pop in at the bottom edge (look-ahead focus scroll, RP Classic + Thor) and the window is flat; panel decoration cost measured (look unchanged). D173 seen on the KONKR Pocket — blocked until it is connected. D174 / D175 reproduced, causes narrowed, not fixed. **Next:** D173 on the KONKR Pocket; D174 shell/sticker; D175 side picture.
**DONE (update 456, staging only):** background hold under drawer + Settings incl. the home's own motion (D171: RP Settings home window 60/s -> 0), Pocket Quest long tab names (D170, RP + Thor), frozen RC archive (D176). **Open:** D172 Settings window own cost, D173 Stadium / Snap packaging, D174 generated carts, D175 GBA side lines. **Deferred:** D137 (KONKR), AutoTDP, D168/D169 (owner: skip).
**DONE (update 455, staging only):** Pocket Ribbon top: media-sized piece + title / "platform · year · played" caption (Thor: 6 platforms, long title, rapid nav, window reopen). Background pause NOT done — drawer / Settings leave the home visible; owner to choose. Exact frozen RC APK file no longer on the PC (rebuild of unchanged source installed). **Next:** owner answer on background pause; D137 when the KONKR is on USB; physical controller; Odin restore.
**DONE (update 454, staging only):** perf measured (D64 background / D165 Settings window documented, no change), D164 preview fixed → D102 closed, D83 text, popup modes 15 layouts x 6 styles, D167 Pocket classic Classic-style launch fixed, D166 ANR = QA artefact. **Next:** owner decision on the D64 proposal; D137 when the KONKR is on USB; physical controller; Odin restore when on USB.
**DONE (update 453, staging only):** D157 rapid A/B re-open, D158 category pill parity, D159 drawer focus, D160 Classic window fit, D161 Switch names verified on hardware; D162 / D163 unit-tested. Checklist: REQUESTS_CHECKLIST.md. **Next:** owner approval to publish 0.6.66; D137 when the KONKR is on USB; P7 measurements; physical controller; Case stacks arrangements.
**DONE (update 452, staging only):** D156 More checked on all 20 window types (RP Classic 26 layouts + Thor), VoltPanel keys clipped with More open → fixed; D137 measured, experiment reverted (root recomposition); D153 not a bug; D155 verified; D136 fixed. **Next:** owner approval to publish 0.6.66; D156 touch / long title / physical controller; LIVE/DASH rapid A/B; D137 state hoisting.
**DONE (update 451, staging only):** Continue playing checked on screen + D152/D154/D155 fixed; QA view-state verified restore; charging wake lock trimmed; game-window More (D156) in 22 layouts. **Next:** owner approval to publish 0.6.66; apply next/0.6.67; D137 (home recomposition per move), D124 gameplay run (needs owner OK), D153, remaining popup audit items; Odin restore check (USB).
**DONE (update 450, staging only):** D148 fixed + verified on the RP Classic (fast charger, screen on/off → 80 %); PXPlay / Asobi opt-in Continue playing + outside-Voltcap detection (D151, Thor). **Next:** owner approval to publish 0.6.66; apply next/0.6.67; Odin restore check (USB).
**DONE (update 449, staging only):** D147 verified on the final build; gesture pill D149/D150 fixed + AYN note; D148 left low. **Next:** owner approval to publish 0.6.66; D148 option decision; apply next/0.6.67.
**DONE (update 448, staging only):** D147 controller path to the dashboard on all five two-screen layouts (Thor); profile check; RP Classic battery diagnosis (D148). **Next:** owner approval to publish 0.6.66; D148 decision; apply next/0.6.67.
**DONE (update 447, staging only):** dual-screen return button (D146) + picker default / D144 tested on Thor + GT78; RC re-verified. **Next:** owner approval to publish 0.6.66 (publish_release 0.6.66); then apply next/0.6.67, D147, Odin restore check.
**DONE (update 446, staging only):** v0.6.67 "Who's playing?" looks built, tested on GT78 + Odin, staged in next/0.6.67/ (RC untouched). **Next:** owner approval to publish 0.6.66; then apply next/0.6.67, fix D144, Thor check.
**DONE (update 445):** v0.6.66 RC frozen (CI green, both APKs verified, regression PASS on GT78 + Odin). **Next:** owner approval to publish; v0.6.67 profile picker looks in next/0.6.67/.
**DONE (update 444, NOT published):** popup polish — Twin desk hinge rebuilt, Channel grid Row reveal action panel, rapid A/B (D143), Cinema / Banner details; D137 re-measured. **Next:** owner approval for the v0.6.66 RC; D137 refactor, D124, Thor.
**DONE (update 443, NOT published):** popup visual review + PDF; D140 / D141 fixed + verified; D137 partly. **Next:** D142, D137 video, D124.
**DONE (update 442, NOT published):** D123 colour check verified; D137 partly (colour recomposition fixed, idle redraw remains); D139 crash = Android framework + QA tool. **Next:** D137, D124.
**DONE (update 441, NOT published):** batch 4 controller / category-switch QA PASS on GT78 + Odin; frame drops separated (D137 GT78 Case stacks). **Next:** D137, D124 gameplay run, D123 colour check.
**DONE (update 440, v0.6.66, NOT published):** D135 fixed + verified on GT78 + Odin (Shared move GlanceWindow; QA launch interception), D123 Android 12 scenes (unverified colours). **Next:** batch 4 controller QA + frame drops, D124 gameplay re-run, D123 colour check.
**DONE (update 439, v0.6.66, NOT published):** popup audit with recordings — D132 / D133 (rapid input started games) fixed + verified on Odin + GT78; D125 / D128 fixed + verified; D130 not reproduced. **Next:** D135 (GT78 Cross + Shared still launches), batch 4 controller QA + D124, D123 owner decision.
**DONE (update 438, v0.6.66 in progress, NOT published):** D131 fixed + verified on Odin + GT78 (`ui/ShortcutCorner.kt`: whole-screen layouts keep the picked side in the top band; open row scrolls inside the band). **Next:** batch 2 popup audit with recordings, then D130 / D125 / D123 / D128, controller QA, D124 re-run — see COWORK_HANDOFF top block.
**DONE (update 434, 0.6.65 RC, NOT published):** D126 / D127 verified on GT78 + Odin, popup smoke on the Odin, changelog corrected. **Next:** owner approval → release.ps1; then the open list in COWORK_HANDOFF 434.
**DONE (update 433, NOT released, 0.6.65 prepared):** D111 / D121 verified, GT78 53/53 layouts captured, D124 CPU-bound guard. **Next:** D126 / D127 width-based fixes, D125, popup audit, then the release gate (CI + release list check by the owner). See COWORK_HANDOFF 433.
**DONE (update 432 / 432b, NOT released):** themes on Odin + GT78 (D112 verified, D111 re-fixed), 53 layouts on the Odin + 16 on the GT78, D120 verified, D121, AutoTDP 5-mode run on the Odin (plugged, light content), D124 underclock loading fix. **Next:** see COWORK_HANDOFF 432 block.
**DONE (update 431, NOT released):** USB device rule; Odin 2 Portal AutoTDP run (Efficient 59.7 fps vs Stock 59.4, clocks far lower; no power data while plugged); D119 per-session controller. **Next:** unplugged power comparison, more modes in real gameplay, then matrix priorities 2–6 on GT78 / Odin / Thor.
**DONE (update 429, NOT released):** AutoTDP / underclock audit — power over budget no longer crashes the level with frames below target, charging current / screen refresh no longer used as readings, unverified panel counters guarded, unreadable load not idle, faster recovery without sawtooth (D113–D118, 18 unit tests, PC green; NO hardware). **Next:** Thor controlled comparison (Stock / manual UC / AutoTDP) when the battery is healthy, then the COWORK_HANDOFF 429 matrix priorities 2–6.
**DONE (update 416, NOT released, v0.6.61 latest):** mixed-size Box packing verified (unit + Classic), D110 warm-revisit dark slab fixed, D109 measured (release cold 0.5-1.4 s, warm 0.2 s; prewarm benefit not proven), D108 closed on the Classic (Box / Shelf / Stacks / Cover details), Wii popup light + dark PASS, 507 unit tests + QA selftest + static checks green, both APKs verified. **Next:** Thor cold start + checklist for a v0.6.62 release, D97 / D107 / D102 / D86 / D96, physical case faces N64 / Switch, missing-art Box on the new gate, touch; see SUMMARY 416.
**DONE (update 415, NOT released, v0.6.61 latest):** Cardboard Box Order (Original / Grouped by size) + dividers, neighbour spine prewarm (unmeasured), Classic checked. **Next:** measure prewarm with a real L2/R2, divider + Lite + rapid A/B on the grouped box, P2 mixed consoles, P3 list (D108 other layouts, Wii dark, D97, D98, D107, D102, D86, D96), release only after validation; see SUMMARY 415.
**DONE (update 414, NOT released, v0.6.61 latest):** Cardboard Box opens without dark slabs / cascading cases (BoxReveal gate, sliced composition, faces only near the focus), D108 reopen goes through the Box pick, Wii popup PASS on the Pocket Classic. **Next:** D108 Shelf / Stacks / Cover details, D97 / D98 faces, D107, D102, D86, D96, P4 backlog, pre-warm next category; see SUMMARY 414.
**DONE (update 413, NOT released, v0.6.61 latest):** A pressed while the game window flies back re-opens it (D108, code + unit test, not yet on hardware). Thor was not connected, so P1-P4 are untouched. **Next:** with Thor connected: verify D108 on hardware, then P1 D97/D98 Lite, P2 Wii popup, P3 D107/D102/D86/D96, P4 backlog. See SUMMARY 413.
**DONE (update 412, release 0.6.61 if the tag exists):** rapid A B A no longer launches the game from a closing window (D108), Box / Shelf / Stacks / Cover details checked on Thor, both APKs verified. **Next:** Lite / animations-off frame capture, Wii popup dark / touch / small screen, A during return flight = re-open, D102, D107, D86 / D91 / D96, Artwork Library Endless, Pocket Quest, Disc Station, dual screen; see SUMMARY 412.
**DONE (update 411, NOT released, v0.6.60 latest):** Box resting case = the real Case3D (no GameSpine swap, no peek, no BoxCaseSides/Ends/Sheen), Wii Channel popup compact (440x330 dp). **Next:** D97 / D98 on SHELF / STACKS / COVERDETAILS, rapid A/B + rapid selection + Lite frame capture, Wii dark / touch, D107, D102, D86 / D91 / D96, then release 0.6.61 (both APKs). See SUMMARY 411.
**DONE (update 410, NOT released, v0.6.60 latest):** Box case bodies / ends / sides in each spine's colour (D97 improved in the Box only, still OPEN: Game shelf, Case stacks, Cover details, bottom / top / rear angles not captured), full (`Voltcap-X.apk`) vs compat (`-compat.apk`) variants with variant-aware updater (`UpdateVariant`, `requestSwitch`), both APKs built, same key. **Next:** capture D97 on SHELF / STACKS / COVERDETAILS (layout preview intent is blocked while the category screen is open: press B first), D98 recheck, D107, Wii popup variants, P4 backlog; run static_checks / test_qa where Python exists; release 0.6.61 only after D97 is verified (release.ps1 builds both APKs). See SUMMARY 410.
**DONE (update 409, release 0.6.60 if the tag exists):** D105 per-layout popup style (`PopupStyle`, `Features.popupStyleByLayout`), D106 scanner no longer hides real dot-named games, D97 Box thin rectangle fixed + Thor-verified, popup audit `docs/POPUP_AUDIT_409.md`. **Next:** 407 batch 2 (catswitch BOX COVERDETAILS SHELF STACKS, Lite, first / last / single), D98 recheck, D107 (Cinema / Arctic popup scroll), Wii popup long title / touch / small screen, D102 CROSS, D86 / D96 / D91; see SUMMARY 409.
**DONE (update 407, NOT released, v0.6.59 latest):** notification audit + decision (docs/PLAY_PROTECT_406.md: other apps' notifications / now-playing need the optional notify build, no companion app, UI texts fixed), D101 = INFRA (hooks paused + profile picker; `onepress` guard, `onepress_all.sh`), one-press sweep of 54 layouts PASS / by design (D102 CROSS L/R open). **Next (Thor budget reset per task):** batch 2 = per-layout category-change / rapid reversal / first-last-single / Lite on BOX COVERDETAILS SHELF STACKS (`catswitch.sh`, 5-8 layouts per run), then D86 / D96 / D91, category screens + R1 audit, dual screen on Thor + emulator-5554, Artwork Library Endless; see SUMMARY 407 NOT done list.
**DONE (update 408, NOT released, v0.6.59 latest):** `.trashed-*` files no longer scanned / indexed (D104), Channel grid has its own Wii Channel preview window again (`WinScenesWii.kt`, OWN default), real HomeLayout count = 53, popup audit + D105 (popup style global), Box end faces darker (D97 partial). **Next:** D105 per-layout popup style, scenes for the plain-row layouts, dark Wii variant + touch on Thor, then the 407 NOT-done list (catswitch batch 2, Lite, D102 CROSS, D86 / D96 / D91); see SUMMARY 408.
**DONE (update 406 continuation, v0.6.59):** Play Protect install of the corrected standard APK passed on ONE affected device (user, file manager); v0.6.59 published with the standard APK + optional notify APK (not verified vs Play Protect); updater skips notify (D100). **Next:** resumable full-app QA batches on Thor 3140972f / emulator-5554 only: Batch A home layouts (BOX, COVERDETAILS, shelf, stacks, tiles, hero), Batch B R1 / controller audit, Batch C categories, Batch D dual screen, Batch E physical cases, Batch F Artwork Library, Batch G open defects (D86, D91, D96); see COWORK_HANDOFF.
**DONE (update 406, NOT released):** Play Protect block cause = notification-listener service in the standard APK; moved to optional `notify` build, docs/PLAY_PROTECT_406.md. **Next:** user retest on the blocking handheld (EXTERNAL), then release 0.6.59 (standard + notify APKs); then Phases 1-6 of the 406 prompt.
**DONE (update 405, NOT released):** Cardboard box side faces cut to a thin attached rim (D97), Cover details flight is one continuous lift-out-of-slot curve with the slot as the same object (D98); Thor frames in qa_reference_update405. **Next:** same one-curve flight + side audit for Game shelf / Case stacks, rapid reversal / Lite / touch on hardware, then the 404 list; see SUMMARY 405.
**DONE (update 404, v0.6.58):** Cover details: the new big case flies out of its own shelf slot and the old one back into its slot (D95, `CoverFlight`, Thor frames incl. rapid reversals on the final APK); SUMMARY reconciled (status header, 403 = 81c2da9, 398 / 399 order); the ten category looks of 350-352 are IMPLEMENTED in code, System Grid / Side Banner / Retro Timeline / Compact List are ABSENT (`qa_reference_update403/Update404_StatusMatrix.md`); Box Rows 1 / Auto / 3 checked on the Thor. **Next:** D91 PS2 Yu-Gi-Oh (needs a real scan or the user's override), N64 raw-scan check + NES..Switch fit audit + Switch cartridge, Cover details reference parity (back / perspective), Box 1-3 games / empty, Lite / touch for the Cover details flight, idle wait before the pickup flight, D96 title check, then the backlog table in `qa_reference_update403/Update403_Backlog.md`; see SUMMARY 404.
**DONE (update 403, NOT released):** Cardboard box slabs removed (row-wide sheen / contact bands and near-black sides replaced by per-case, material-toned ones: D92), window veil follows the flight (D93), Cover details spine + top visible without clipping (D94), tests `Physical403Test` / `CoverDetails403Test`. **Next:** one continuous row-to-featured curve in Shelf / Stacks / Cover details (D95), Box 1 / 3 rows + 1-3 games + empty on the Thor, N64 raw-scan check + NES..Switch fit audit, PS2 Yu-Gi-Oh override path (D91), idle wait before the flight; backlog table in `qa_reference_update403/Update403_Backlog.md`; see SUMMARY 403.
**DONE (update 402, NOT released):** Cardboard box pickup is one continuous flight (no 900 ms in-box rise, no vanish frame, card returns only as the piece lands; Thor-framed), dark slot / white outline / flat row tint removed from the Box (D88, D89), portrait covers on landscape faces (N64) shown whole instead of a 47 % slice (D90, Thor N64 Cover details only), PS2 Yu-Gi-Oh doubled band traced to the source picture (343x480, no template drawn: D91 suspect, NOT fixed), tests `Case402Test`. **Next:** true 3D Cover details (reference image; not done, a yaw/pitch increase was reverted), frame-check Cover details / Box closing / 1-2-3 rows, D90 on NES SNES DS GBA Switch mixed, D86 with the original sequence; see SUMMARY 402.
**DONE (update 401, NOT released):** Cardboard box shading + selection cleanup, Pocket ribbon top screen = one centred cartridge (no blur / panel) with a directional slide and no Endless, D86 fix (`MediaInspect.hold`, fixed-unverified), tests Aspect401 / Ribbon401 / Hold401. **Next:** stretched artwork root cause (PS2 Yu-Gi-Oh; template frame vs `case3dAspect`, repro on the Thor first), D86 with the original `D A B A B A B` sequence, Cover details true 3D (reference), N64 / Switch mapping, visual regression tests for Box shadow / pickup frames, GBC / 3DS / N64 Box pickup check; see SUMMARY 401.
**DONE (update 400, v0.6.57):** shared pickup transitions (owner bug: the picked case vanished and the popup appeared at once; cause: flight tied to Info animation = Just appear): fixed + Thor-framed in Cardboard box / Case stacks / Game shelf, Cardboard box Rows Auto / 1 / 2 / 3 (BoxRows.kt, Thor-checked DS / 3DS / GBA / NES / All), Cover details perspective follows Spine depth. **Next:** D86 (rapid re-open shows two cases), Artwork library Endless / rail / touch, 3D geometry vs the reference (spine / back mapping N64 / Switch, per-console sizes), 3-row edge cases on hardware (1-3 games, empty, portrait, second screen); see SUMMARY 400.
# CURRENT_TASK - 29 Oct 2026
**DONE (update 404, v0.6.58):** Cover details: the new big case flies out of its own shelf slot and the old one back into its slot (D95, `CoverFlight`, Thor frames incl. rapid reversals on the final APK); SUMMARY reconciled (status header, 403 = 81c2da9, 398 / 399 order); the ten category looks of 350-352 are IMPLEMENTED in code, System Grid / Side Banner / Retro Timeline / Compact List are ABSENT (`qa_reference_update403/Update404_StatusMatrix.md`); Box Rows 1 / Auto / 3 checked on the Thor. **Next:** D91 PS2 Yu-Gi-Oh (needs a real scan or the user's override), N64 raw-scan check + NES..Switch fit audit + Switch cartridge, Cover details reference parity (back / perspective), Box 1-3 games / empty, Lite / touch for the Cover details flight, idle wait before the pickup flight, D96 title check, then the backlog table in `qa_reference_update403/Update403_Backlog.md`; see SUMMARY 404.
**DONE (update 399):** release v0.6.56 published from updates 393-398 (build + unit tests green, Thor smoke PASS). **NEXT (all still open, see SUMMARY 399 NOT DONE list):** real 3D box geometry vs the owner's reference image (provide `reference-cover-details.png`), Artwork library Endless / 1-3 games / touch / rail on hardware, Pocket Quest FPS + Disc Station labels frame check, TWIN_* / HERO_TILES, N64 / Switch media mapping audit, the remaining ~30 layouts catswitch.
**DONE (update 398):** no artwork spawning (shared `HeldImage` + `warmHeld`, `quietSwap`), Cover details spine top faces + bigger case / shelf (Thor-checked); **Next:** verify Pocket Quest / Disc Station frames, Artwork library + Box hardware list, size audit of other physical layouts; see SUMMARY 398.
**DONE (update 397):** `setFocus` ends the category window on any real game move (touch, jump, pick); File Select flagged frame = benign swap frame; catswitch PASS POCKET_RIBBON GREENCORE TWIN_DESK POCKET_CLASSIC DISCS (PRE=A) POCKET (open D-pocket: 1-frame old/new info overlap, pre-existing). **Next:** Artwork library Endless ON / 1-3 games / rail closing, Box Neat / Messy, dual-screen TWIN_ICONS TWIN_SHOWCASE HERO_TILES, the remaining ~30 layouts; see SUMMARY 397.
**DONE (update 396):** the category window ends at the first game move (`CategorySlide.endChange`), Artwork library rail labels no longer wrap / jump while opening (fixed-width label + fade), CRLF fixed (`pushqa.sh`, self-test), category-switch PASS HERO DASH ARCADE CRATE CARDS STORAGE FILESELECT (STORAGE / FILESELECT need `catswitch.sh RUN LIST A`). **Next:** `catswitch.sh` on the remaining ~36 layouts (list in coverage CS-03), immediate game navigation after L2 / R2 on hardware, Artwork library Endless ON / small categories, Box Neat / Messy on hardware, rail closing + L2 / R2 with the rail open.
**DONE (update 395):** Artwork library list starts at the top with Endless off (`artLibRowTop`, no empty space at either end), better text contrast; Cardboard box case side faces (`BoxCaseSides`); category-switch run C3 Thor PASS: ARTLIB, ARCTIC, SHELF, SIDE, STACKS, BOX. **Next:** run `catswitch.sh` on HERO DASH ARCADE CRATE CARDS STORAGE FILESELECT POCKET DISCS TWIN_*; check the 600 ms justChanged guard + rapid reversal sync; Artwork library Endless ON / few games on hardware.
**DONE (update 394):** a category change never reloads a layout (CLAUDE.md rule 14): shell slides / category-keyed fades removed, every game-info swap immediate on a category change (`CategorySlide.justChanged`), Thor prefs set to Just appear / Just change / Just swaps / Games slide in OFF, `catswitch.sh` + CATSHELL + `CategoryStable394Test`. Thor PASS: Cinema, Cover details, Cardboard box, Voltcap row, Tile home; **48 layouts NOT TESTED on hardware (run `catswitch.sh` in batches of 5-8, 3-4 min each)**, empty / mixed / missing-art / per-category layouts / dual screen NOT TESTED.
**DONE (update 393):** spine / case thickness from one source (`ui/CaseThickness.kt`: shelf, Cardboard box, Cover details, as Case3D), entrance animations default to Just appear / Just change (saved prefs kept; the Thor still has FADE / SLIDE saved). Open: TV room / Case stacks thickness, depth Off / Realistic side by side.
**DONE (update 392):** top space cut in Cinema, Arctic hub and Cover details (per layout via `LocalStyleTopInset`, not global), Artwork library 391 change verified; Thor before / after in SUMMARY 392.

**DONE (update 381): Endless navigation.** Dashboard's unreachable last-game card = ◀ on the first game entered the menu instead of wrapping (fixed, Thor-verified, `EndlessNav381Test`).
**Update 382 (29 Oct):** one-press QA rule R23 + tools; Dashboard 'second press' report not reproduced on the Thor (D77, ask the owner for category / game count / options). Uncommitted second-screen work still preserved.
**Update 383 (29 Oct):** D77 fixed: `FollowFocus` (`ui/EndlessRow.kt`) left an in-view card where it was, so the row showed two games left of the selection and moved a press late; now one fixed place (`followTarget`), `FollowFocus383Test`, Thor-checked on the Dashboard. CLAUDE.md rule 13 (start-of-task reading) added.
**DONE (update 385): D79** Now Playing title / artist wrap-shrink-slide, no "…", Thor-verified.
**DONE (update 386):** third-party widgets in the Hub verified on the Thor (home, in-game, after returning home); Hub controller routing found (keys on display 0) and two controller defects fixed (D82 A / B dead, D81 Widget Board unreachable); D80 reproduced and fixed (Wall "0 Games").
**Update 384 (29 Oct):** second-screen in-game fixes (379) verified on the Thor for Now Playing / Music and committed.
**DONE (update 387): D84** profile-selector screensaver timer fixed, Thor-verified.
**DONE (update 388): D77 again** highlight stayed in slot 3 while the row glided; fixed in FollowFocus (highlight follows the slot), Dashboard + Side menu Thor-verified frame by frame.
**DONE (update 389): D77 third time** the highlight is a crossfade by the row position (388 handed it over half-way and the frame swung a slot, found by a per-frame geometry trace); Dashboard + Side menu settled slot verified Endless on / off; other layouts see SUMMARY 389 (untested list).
**DONE (update 391):** spine depth Off / Subtle / Realistic 3D (`Features.spineDepth`, `ui/SpineDepth.kt`, default Subtle), custom spine names never slide (`SpineName` measured shrink + wrap, `SpineTitleFit` for bitmap spines, no "…"), Artwork library top space cut, "Game you're on" labels unified; Thor-checked (SUMMARY 391). Open: Realistic on Case stacks / Cardboard box / TV room, Artwork library selection audit, Middle / Right on other row layouts.
**DONE (update 390):** Dashboard + Side menu row: "Game you're on" Left / Middle / Right (default As designed = second card), Thor-verified; row audit now has a selection check for every layout (13 layouts PASS, Channel grid / Live tiles by design). **Open: Thor sessions S2-S4 (37 layouts untested, list in SUMMARY 390 / COVERAGE RA-03), Hero carousel needs a trace.**
**NEXT PRIORITY: (1) Side menu FollowFocus on hardware, Endless on / off; (2) D83 more "…"; then priority 3 (quick page switcher and controller navigation).**
**Afterwards:** second-screen work continues (in-game widget reliability first), then the rest of the priority list in `COWORK_HANDOFF.md` ("UNFINISHED PRIORITIES"). Everything below is history.

# (history) status 28 Oct 2026, update 369 (device-free, 0.6.54 release still pending)

**Update 378 (28 Oct 2026, Thor ~12.5 min):** D76 not reproduced in 4 recordings (before and after), hardened in `GameCard.kt` (wide art shows whole while the cover under the Roll-out isn't drawn; `RollReveal76Test`). Only-first-wide PASS on the Thor (set through Settings › Home › Layout options, restored to Wide capsule): normal, rapid, reversals, last-to-first and first-to-last wrap, art / title / focus aligned. R1 picker: choosing a layout (A) now moves the focus to Apply, D-pad Apply PASS on the Thor (2 A presses). v0.6.55 release: see SUMMARY.md top.

**Update 377 (28 Oct 2026, Thor ~10.5 min):** final QA, NO RELEASE (v0.6.54 latest, v0.6.55 unused), no code changed. R1 hold picker (preview / choose / cancel / apply / tap-cycle) PASS, per-category assignment + Follow default survive an app restart PASS, Wide Capsules Slides in clean except one 3-frame black bar in the capsule (defect D76, suspect, unfixed); Only-first-wide NOT VERIFIED. Thor left clean. Details: SUMMARY.md top.

**Update 376 (28 Oct 2026, Thor ~15 min):** 374 / 375 checked on the real Thor (Coverflow details, Artwork library, status bars, per-category manager Apply / Cancel / Follow default PASS). NOT checked: Wide Capsules, R1 hold, restart persistence, light / warm themes, dual screen -> **no release; v0.6.54 stays latest** (next tag v0.6.55). Three small fixes (ArtLib mixed row height, one-line slim-spine name, own preset mocks) unverified on hardware. Cinema black band = shared status-bar space: SCREENSHOT NEEDED. Details: SUMMARY.md top.

**Update 373 (28 Oct 2026, Thor ~4 min):** Thor crash fixed at the source: `TuneStore.edits` is a StateFlow (no snapshot state), `Tuner.supportedState` + `probeSupported()` keep the blocking root probe off composition (mechanism proven by unit test; exact app path not reproduced). L1 icons: extracted symbol / initials fallback, never full colour; `shortcut_themed_icons` default on and switched on on the Thor (12 L1 icons PASS; ARMSX2 not installed). Wide capsule: the fixed slot now only for Fades in / Just appears, default Slides in = continuous row; portrait-only art shown whole. Wide motion NOT TESTED on hardware. 336 unit tests, debug build, strict static checks OK. See SUMMARY top. 0.6.54 still unpublished.

**Update 370 (28 Oct 2026, Thor session, see SUMMARY.md top):** 369 verified on the Thor for Tile home (PASS: centred at x=960, even, no drift) and one-down-stays on the category screen; NOT TESTED on hardware: second-down hand-over, custom spines, the 13 carousel modes. New: `ui/QaGeom.kt` geometry trace (`--ez voltcap_test_geom true`, `geomcheck.py LOG --logcat`), PerfPage sub line two lines (second-screen 'No game r…' was cut). 0.6.54 still unpublished; no release prepared until B / C / A are verified on the Thor (physical QA budget ~15 min per run). Thor left clean: hooks paused, snapshot restored, no recorder.

**Read COWORK_HANDOFF.md first (section 2d).** Update 369 (SUMMARY.md): category-screen second-screen gate, own-spine flicker, Tile home drift, Case Stacks audit, geomcheck.py. No device touched; hardware verification NOT TESTED and needs the user's separate permission.

# CURRENT_TASK — status 28 Oct 2026, update 368 (0.6.54, release pending)

**Read COWORK_HANDOFF.md first.** Update 368 (SUMMARY.md): an empty collection was a stop / tab but no tile -> fixed (`CategoryStopsTest`, 12 tests); combination matrix (`tools/qa/combos.json`, `COMBOS.md`, `device/combos.sh`, `combocheck.py`); 12 Thor runs PASS (Voltcap row, Tile home, Cinema, Arctic); version 0.6.54. Next: see "Recommended for Sunday 1 Nov" in COWORK_HANDOFF.md.

# CURRENT_TASK — status 28 Oct 2026, update 367 (0.6.53)

**Read COWORK_HANDOFF.md first.** Update 367 (SUMMARY.md): one category list (`data/CategoryStops.kt`) for L2 / R2, tabs, category screen and warm-up; 4 confirmed inconsistencies fixed, `CategoryStopsTest` (9 tests); exact user symptom not reproduced on the Thor; released 0.6.53 (tag on f7d9a13). Next: see "Recommended for Sunday 1 Nov" in COWORK_HANDOFF.md.

# CURRENT_TASK — status 28 Oct 2026, update 366 (0.6.52)

**Read COWORK_HANDOFF.md first.** Update 366 (SUMMARY.md): picker.sh / pop.sh false pass fixed, 46 self-tests, first real Thor sweep: 51/51 layouts
recorded and validated, stress on Cinema / Arctic PASS, version 0.6.52. Next for Cowork (from 1 Nov): the 9 Settings categories, R1 quick-menu
options, second screen / portrait / other aspect ratios, missing-artwork fixtures, Cinema / Arctic controller walk, per-frame title check.

# CURRENT_TASK — status 28 Oct 2026 (after 0.6.51 + the QA overhaul)

**Read COWORK_HANDOFF.md first** (the current state, what is done, what is open). The text below is the older history and may be out of date.

- 0.6.51 is released. After it: the QA overhaul (tools only, update 365, SUMMARY.md): QA tools can no longer pass on missing evidence,
  frames.py repaired, self-tests + GitHub Actions (qa.yml), coverage matrix `tools/qa/COVERAGE.md`.
- Next (priority): (1) run a real sweep on the Thor with the new manifest (`layouts.sh` then `runcheck.py`); (2) record the 5 never-recorded
  layouts; (3) stress + controller walk on Cinema / Arctic; (4) second screen and portrait; (5) decide on the open perf findings (D64, STACKS / ARCADE / SHELF janky %).

# CURRENT_TASK — updated 6 Oct 2026 (after update 57)

## Done
- Updates 20, 21 (themes) and 22 (the user's list of 5 Oct evening + pixel UI reach, Volt): see SUMMARY.md.
- Update 22 answers from the user: "Sync recently played" = games (same as last-played sync); Save Vault "spawn
  infinitely" = endless scrolling grid; Thor 2nd-screen swipe = flip Voltcap pages.

- Update 23: in-game overlay panel (tile long-press / notification tap), free overlay dragging, visible blurred cover
  on the music overlay, home header / corner visualizer clean-up.

- Update 24: Volt design system (VoltUi.kt: glass panels, accent focus glow, voltage line, pill switches, edge
  cards, underline tabs), applied to all shared components, settings, R1 sheet, notifications; second screen header /
  achievements board / "Cartridge + details" art / Games page; library view grid / list (GameBrowser.kt); Volt
  companion (perch on focused card, roam the background); picture tiles for visual choices + group icons.
  Constraint from the user: don't break the game rows (classic / tiles / hero) — new things layer on top.

- Update 25: Volt pieces in the theme palette (accent → secondary), Grid home layout (GridHome.kt), drawn
  cartridges / discs with label (PhysicalMedia.kt, ScreenScraper support-texture), soft glow / electric redone.

- Update 26: VoltTour.kt (spotlight tour of the real home screen after setup / Mascot › Show me around; targets
  via Modifier.tourTarget(id)), cleaned 10 mascot PNGs (project_copy res/drawable-nodpi).

- Update 27: UiStyle Glass / Energy capsule / 32-bit console / Classic (VoltUi capsuleSurface, pixelSurface), pixel
  artwork in dp + dither, category slide / cover light / charge gauge (HomeExtras.kt).

- Update 28: Pixel Volt set (res volt_*.png, generator tools/mascot), Features.mascotArt; soft blur behind the
  games (Features.rowBlur, SoftRowBlur in HomeExtras.kt).

- Update 29: original Volt default again (code-drawn sets not good enough; user prefers their art), UiStyle +
  Memory card / CRT / Neon sign / Cartridge, HomeLayout.TV (TvRoomHome.kt: TV with clip/screenshots/music OSD,
  console sticker, cases with spines / covers / shelf of spines, info bar).

- Update 30: per-console MediaShell (N64, Switch, Vita, HuCard, GBC, Atari, Game Gear, disc variants PS1/PS2/
  Saturn/GD/Wii, GC mini at real size + Features.bigGcDiscs).

- Update 31: physical media as rendered templates (res media_*.png from tools/media, label window behind).

- Update 32: new Volt sheet → mascot_*.png (27 poses incl. stretch/loaf/prowl/idea/gaming + 9 faces), blink frames
  (MascotPose.blinkRes), per-pose animations in MascotSprite (pop on pose change, music sway, hops, prowl...);
  "Waterfall cliffs" animated theme (ThemeMotif.PIXEL_FALLS, FramesScene.kt, scene_falls.png 8×560×272 strip);
  UMD redone as the real pick-shaped shell with a round window (label clipped by CircleShape).
- Update 33: gesture pill — GestureHint.immersiveState ("Hide navigation bar", default on) + SystemBars.kt
  (window, every Dialog via ImmersiveDialogWindow(), re-hide after IME); "Force-hide gesture hint" switch
  (Shizuku / WRITE_SECURE_SETTINGS, keys navigation_bar_gesture_hint / hide_gesture_line, restore on onStop).

- Update 34: bug check — unique lazy keys (gameKeys), BackHandler for library / tour / details / category screen,
  library Close button, blink stuck fix, showcase shadow, second-screen focus outline. FEATURES.md written.
- Update 35: second bug check — launcher-data merge no longer wipes on unreadable/missing Drive file, last-played
  skip on unreadable file, scan keeps selection, web remote lockout, nearby transfer PIN limit, overlay tile restarts
  the overlay service mid-game (GameMode.active), video Surface release.
- Update 36: full bug check of all 180 files, nothing skipped (user: "dont skip anything in the future"). 88 files
  fixed: Drive download swap, SAF partial file cleanup, duplicate lazy keys (category row, 2nd-screen apps),
  clock-change crash, safe JSON in RA social / Steam, borrowed emulator package names, manuals for apps,
  CUE/GDI tracks, stale touch callbacks (rememberUpdatedState), per-frame wakeups / recompositions, main-thread I/O.
  Google Drive for everyone = publish the OAuth consent screen (drive.file) + release-key Android client.
- Update 37: Shizuku removed (user doesn't want to run it): GestureHint uses RootShell (PServer) + self-grant of
  WRITE_SECURE_SETTINGS, else the adb command. Underclock (TuneProfile.underclock / underclockKhz / underclockGpuMhz,
  Tuner.underclockKhz/GpuLevel/cycleUnderclock) with R1 tile (DeviceControl.UNDERCLOCK), QS tile
  (UnderclockTileService), in-game panel chip. Tiles mid-game now apply to games on the device-wide profile.
- Update 38: per-game "For this game" quick card (underclock / fan / buttons; first pick creates the own profile),
  GameExtras restore persisted (prefs game_extras, INTERNAL) so buttons go back after Voltcap was killed mid-game.
- Update 39: console profiles ("plat:<platform>" in TuneStore per_game; Tuner.resolve own → pkg → plat → global;
  onGameLaunch gets platform + console name), heat guard (Tuner.heatTick, heatCeiling, TuneStore.heatGuard/heatGuardC),
  copy to all console games (TuneStore.setForKeys), measurements (TuneStore.stats/addStat, ProfileStat, Tuner
  measureStart/Sample/End, TuneService.batteryPower). Toggles: consoleProfiles, heatGuard, measure.
  Next ideas offered to the user (not started): see the chat for update 39.
- Update 40: SystemSync (ContentObservers on shade settings, display listener, Wi-Fi/BT/DND/volume broadcasts,
  prefs listeners on tuner/perf_settings/charge_limit/mixer → version StateFlow; screens re-read). Tuner adopts
  outside fan_mode (onSystemFanMode, lastFanWritten); GameExtras.onSystemChange drops restore of Hz / buttons
  changed in the shade. Volume mixer: MixerHelper (app_process via PServer: IAudioService
  getActivePlaybackConfigurations → getClientUid / getPlayerProxy().setVolume; modes list / daemon),
  AppMixer (prefs "mixer", pkill/pgrep 'voltcap_mix[d]'), MixerActivity card, MixerTileService, R1 tile.
- Update 41: AppearanceSettings.secondPageTitleOnly → SecondScreenOptions.pageTitleOnly; PageSwitcher (SecondScreenHome)
  with quiet chevrons, VoltSecondHeader(titleOnly, onStep); switch in Screens › While you're in Voltcap.

- Update 42 (user's 26-point list, part 1): CategorySlide.tick (slide only on L2/R2), GameDock loop tracker keeps its
  place on list refresh, SecondScreenShown + FLAG_NOT_FOCUSABLE Presentation (keys forwarded), details as the second
  screen's "Game" page (gameWindow / onCloseGameWindow, AppearanceSettings.secondDetails), achievements inline detail
  (narrow), MusicPlayer(artBackdrop), FitText uses LocalTextStyle, MascotSprite(sameScale) + BODY_POSES, Volt off
  (Features.migrate42), mixer one-line list + dumpsys fallback, SystemLights (AYN RGB keys held off), all multi-intensity
  LEDs, theme-colour lights at 45 %, music fx on the second screen (musicFxSecond, fxOverlay), visualizer cover toggle
  (secondVisualizerArt, COVER_MOTIFS), second-screen saver BLACK (key second_screen_v42), SaverStyle.VOLT_SLEEP,
  removed: GameBrowser / LIBRARY_VIEW / library prefs / Game clients card / SecondPage.LIBRARY (enum kept for old
  values) / NIGHT_DRIVE; Retro TV = MusicCrtRoom (CRT room shader with the cover).

- Update 43: template pack → res tpl_*.webp + ui/MediaTemplates.kt (generated, tools/media_templates), TemplateMedia
  (mask DstIn in the window) + Box3D (setPolyToPoly front/spine, glass overlay, rotationY sway) in ui/RealMedia.kt;
  PhysicalMedia(platform, labelIsScan) uses them; typedArtFor(platform) keeps only the 2D box when box3d; Features.box3d;
  CaseDetailsPage (ui/SecondScreenDetails.kt, flip open, secondDetailsCase); Features.uiFont (NORMAL / PIXEL),
  headingFont(), uiFontStyle() (font-only merge), Density fontScale 0.84 for pixel; m43 migration of pixelUi; PixelStyleCard
  in Interface style; cardArtByLayout / hiddenMediaByLayout + cardArtFor() + LocalHiddenMedia/artForGame; PinnedShortcuts
  + PinShortcutActivity (CONFIRM_PIN_SHORTCUT, LauncherApps.startShortcut). User rule: every update lists files to delete with full paths.

- Update 44: shaders get playing clocks uPlayT / uBassT / uMidT / uHighT (_reactive.agsl, NowPlayingScene MusicShader integrates
  them; replaced every t * (a + b * level) spin), HOLO_COVER perspective card + uLabel name strip (songLabel(clean = true),
  640 x 170, bilinear), RECORD_SHELF rebuilt (wallSleeve / crate helpers), cube silhouette AA; ThemeMotif.lyrics +
  ThemeGroup.LYRICS, LYRIC_KARAOKE / LYRIC_SHEET (lyric_cloud scene) / LYRIC_NEON in ui/LyricThemes.kt (LyricStageLayer,
  largestFreeBand, Features.lyricNextLine / karaokeBall); TvRoomHome PadGlyph confetti per console + cabinet TV (Canvas,
  rotationY -5, channel param). gen.py: NIGHT_DRIVE out, ALSO map (PIXEL_FALLS); check_uniforms.py handles shared cases;
  tools/themes/shoot_frame.py renders a still. FitText.kt (uiFontStyle) had been left out of update 43's copy: delivered in 44.

- Update 45: mixer rework — MixerHelper one marked line (VOLTCAP_MIX), launch VARIANTS remembered, players carry sessions;
  MixerEffects.kt (DynamicsProcessing per session, AudioReport: DUMP self-grant via root / adb, dumpAsync of "audio",
  root dumpsys joined with tr); AppMixer Method AUTO / HELPER / EFFECT, Status, per-game volume (onGameLaunch /
  onGameEnded from the VM), pinned apps, amplitude = p²; MixerActivity redesign + Mixer check report; Hotkey VOLUME_MIXER.
  QsTiles.kt + QsTilesCard.kt (Settings › Device fold "dev_tiles", FirstRun finishing touches; requestAddTileService
  API 33+, root sysui_qs_tiles add-all, tiles mark onTileAdded/Removed; res ic_tile_*). Visual sweep of every ui/ file:
  ChipFlow rows, ShelfDialog FlowRow footer, PercentSlider valueText, LegendThree in ControlBar, statusBarDp insets,
  SecondScreenHome headerEndInset (CompanionHub timer pill), 76 Ellipsis adds (/tmp ellip.py). SettingsScopes: mixer_games /
  mixer_meta DEVICE, qs_tiles INTERNAL. Not compiled (PC run stopped after generateDebugRFile; jar type-check not run). verify-src-copy.bat in the project root
  sets JAVA_HOME to Android Studio's jbr and runs the verify-src-copy.gradle build.
  User: work on the app files, not by driving the PC (no computer use).

- Update 46: VoltageLine shared clock (VOLT_SPARK_CYCLE); TvRoomBackdrop (room, stand, lamp, screen glow) + CRT flicker /
  roll / phosphor; CaseGrid centred row (padV contentPadding) + free media; isFreeMedia / mediaFloorGlow (PhysicalMedia.kt),
  FrontBox + rememberBoxFace (RealMedia.kt) in GameCard / GridHome / TileHome / TV, GameDock bannerFree slot width;
  MediaVariants (GBC Black / Grey / Clear, Features.gbcCart, res tpl_cart(l)_gbc_black); FocusedLine vertical hug +
  GameDock categoryBelow; SecondScreenOptions.artType limited (HERO / SCREENSHOTS), SecondHomeGame.shots; DockBacking
  header switch + rowBlur / nameBlur sliders (nameTextStyle scales shadow); CloudSync.perGameSaveFilesAll + SaveCapsules
  disk cache; FloatingSaveField, MemoryCardSky own clock, CapsuleCrack before open, MemCardShape; music never paused while
  playing (NowPlayingScene / CodeScene musicOn / Lyric* / CornerVisualizers), scene scale ≥ 0.9, secondScreenQuality = main;
  ScreensaverLyrics fit ladder; Underclock.AUTO + effectiveUnderclock (migration flag uc_with_power); LidPause
  (Features.pauseOnClose); hero retry + HeroLayers refresh on resume. Not compiled.
- Update 47: settings search (SettingsSearchResults + generated SettingsIndex.kt, tools/settings_index/gen.py; jumps via
  subpageMemory / openFold / category); second-screen FullMusicScreen inside SecondPage.MUSIC (no takeover); TV music OSD
  off, Features.tvRoomNames; FrontBox draws the template overlay warped to the front quad (setPolyToPoly), case media no
  longer gated by Features.box3d; FocusedLine wrap under the row; AudioReport session regex ("session ID:") + diagnose
  checks; softBandBrush / SoftBandBlur (HomeExtras.kt) for Game-UI blur + dim + SoftRowBlur (hero fades right, grid full,
  tiles from artTop). Not compiled.
- Update 48: 47 build fix (TvRoomHome OSD block removed); ANR on Thor = hwui text-blob cache under perspective
  (GrTextBlobRedrawCoordinator) → flatTextFor3d() (Offscreen compositing when rotationX/Y != 0) on every 3D layer;
  real compile check in the cloud (tools/compile_check, jars from the user's Gradle cache, granted read access). 0 errors.

## Open / next
- Update 45 needs a build + device test (mixer effect method, tile prompts, Thor lower screen).
- 26-point list done. Maybe: 3D boxes in the TV room's cases.
- See FEATURES.md › "Not done yet" for the full list.
- Possible next: more pictograms (focus effect, other-games look, positions); Volt reacting to game launch / unlock
  toasts.
- Update 56: all brief themes done (+ 18 pixel types, Trophy vault, Badge constellations); Gaming room = the user's
  painting (res/drawable-nodpi/gaming_room.webp, a showcase: uRoom + uShot, monitor at uFocusY = middle of the open
  space from LocalSceneAvoid); ⊘/◐ own-colour marks (color_check.py). Compiled, 0 errors. Needs a device test.
- Update 57: Trophy vault reads RA (TrophyShelf: mastered games + recent badges → uTrophies atlas, spinning frames);
  Gaming room poster = cover (uPoster), clip on the monitor (VideoBackdrop over roomMonitorRect, Showcase.video);
  Steam achievements without a key (community ?xml=1 pages). "Make the hero be…" dropped by the user.
- DroidDeck / PXPlay: needs the installed apps' exported intents (dumpsys package) to go further than update 20.
- Device checks pending (see SUMMARY update 22 "not tested").

## How it's checked
- Before shipping: tools/compile_check/check.sh in the cloud (see its README) — must be 0 errors.
Cloud session without a shell on the PC: stage src_copy (7 calls of 50 files) + jars from ~/.gradle/caches
(compose ui/foundation/animation/runtime 1.10.4, material3 1.4.0, icons 1.7.8, lifecycle 2.9.4, activity 1.10.1,
core 1.16.0, coil 2.7.0, gson 2.11, okhttp 4.12, retrofit 2.11, okio 3.9) and android-36 android.jar; Kotlin 2.2.10
from GitHub (Maven is blocked) with its compose-compiler-plugin.jar. Baseline: 544 errors (was 389 earlier) on untouched sources
(missing WorkManager, Play services, R...). Compare error lists without line numbers.
Commit back with expectedMtimeMs from the staging result.
