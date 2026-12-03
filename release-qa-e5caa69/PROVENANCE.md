# QA APK 817: consolidated 0.7.1 candidate (owner-approved scope, 3 Dec) - stabilization + Smart Artwork (Automatic default) + native runtimes (Peanuts / Banana Native, NUP / Nutshell, Joey64) + softer theme-colour lights. AutoTDP NOT included.

| | |
|---|---|
| Source commit | `e5caa69e7314d05baf0300acadc4299b19243a43` (branch `claude/release-0.7.1`); the next commit only corrects a unit test (SmartArt776Test pinned the old default) - app code identical |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47182652493 (push, "[qa-apk]", success). Verify run 47182652436: 5547 tests, 1 failure = that stale test (fixed in the next commit) |
| APK | `voltcap-qa-e5caa69.apk`, SHA-256 **`961eabe8979efc4f6be5cd68ad971c815cb5d428ef058c15d7c718b429ecbcd1`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Rollback | `release-qa-fb5b600/` (815c) and every older pin - kept |
| Pinned by | the cloud session, 3 Dec 2026 |
