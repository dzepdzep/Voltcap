# QA APK 815 + 815b (stabilization): the cloud 815 (D491, D485, D456, D490, D494, D498) merged with the local 815b (D486 root cause, D496 Hub / Bar / Hero tiles, D498 shared strip) + D499 (CI watchdog on Windows, tools only)

| | |
|---|---|
| Source commit | `8abbcbcb743609712d23d37fa569349ee521806f` (branch `claude/statusbar-2`; app code = merge 2a7a7180, 8abbcbcb adds tools/ci/watchdog.py + records only) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47134081541 (workflow_dispatch - the push run of 2a7a7180 was cancelled by the next push's concurrency group; success) |
| APK | `voltcap-qa-8abbcbc.apk`, SHA-256 **`e8153c33c3968e89d8fe8595daf5fbdf7596a3f790cb262ac0bc508f46760ef6`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Supersedes | `release-qa-dca988f/` (cloud 815 alone) for testing |
| Rollback | `release-qa-fb4376f/` (814), `release-qa-529913e/` (812) and every older pin - kept |
| Pinned by | the local PC session (815 / 815b hardware verification), 3 Dec 2026 |
