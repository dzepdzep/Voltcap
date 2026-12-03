# Final mandatory checks on qa-817e-6ac96e6 (4 Dec 2026) - Label: QA, LEVEL 1
APK `release-qa-6ac96e6/` SHA-256 60a1a888... (verified), guarded `install_apk`. RP Classic MC94516AQF091001112 (USB). Production Voltcap
versionCode 81 unchanged before / after every step (RP Classic, and Odin 2 Portal b92036fb where the APK was also installed).

| Check | Result |
|---|---|
| M1 RP Classic | **PASS**: guarded install over the previous QA app, start, home, Settings > Performance. Root-blocked QA app shows the "no root service" note (`m1_rpc_tuner_qa_rootblocked.jpg`, expected by QA isolation); with the QA simulator (`voltcap_test_tunesim on`) the page shows its controls - Power tier, Underclock, AutoTDP, Fan (`m1_rpc_tuner_sim.jpg`). Simulator off after; policy0/6 max 1958400 / 2400000 (stock), no clock write |
| M1 KONKR | **PENDING** (KONKR not connected; tuner files changed after every KONKR run, no reusable evidence) |
| I2 | **PASS**: As designed stored on the pinned 817 build e5caa69 (no 816b pin exists; same `missing_art_777` key), upgrade to 6ac96e6 -> still As designed (`i2_rpc_after_upgrade.jpg`) |
| I1 RP Classic x1.3 | **PASS**: hw34 run i1rpc, Automatic, Tiles / Hero tiles / Hub, focus = art in every shot, clashcheck 30 / 30 (`i1_rpc_clashcheck.txt`, `i1_d503_rpc_x13_sheet.jpg`); setting put back to As designed. Stills only - frame-by-frame flicker not measured |
| I1 KONKR band | **PENDING** (KONKR HW-34 runs fd70684 / 5c74711 predate 816-art edaf44f5 - the band itself; not reusable) |
| I3 | **NOT TESTED** (Joey64 not installed on the RP Classic) |
| I4 D494 | **PASS**: Pocket / Pocket classic / Pocket ribbon x1.0 / x1.3 / crowded - clashcheck 45 / 45, homecut 6 / 6, runcheck PASS (`d494_rpc_*`) |
| I4 D503 | **PASS**: Hero tiles, QA Case PS3 focused: the name shows (sheet, top right) |
| I7 | **PENDING** (KONKR): the root-blocked QA app finds no controller lights on the RP Classic (none) or the Odin 2 Portal (AYN light service hidden by QA isolation) |
| G5 | **PENDING** (owner, physical controller) |

Noted, not new: settings rows sometimes ignore the first tap after a scroll (D514 class).

## Signing dry run (PC, release-branch head 8c0eb29c, NOT the release build - rebuild on main after the merge, then freeze)
`assembleRelease assembleCompat` OK (needs `-Pkotlin.daemon.jvmargs=-Xmx5g`; a worktree build also needs the gitignored
`app/libs/discord` and the four `*.properties`). apkinfo: both `com.shelf.launcher` 82 / 0.7.1, signer 88ce4b67... (v0.7.0's).
apk_secret_scan exit 0, none found. Nothing frozen, merged, tagged or installed on production.

## Remaining before merge (owner present): KONKR M1 + I1 band + I7, G5. Then: merge -> build on main -> freeze_rc rc1 -> LEVEL 3 -> publish.
