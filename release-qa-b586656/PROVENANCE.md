# QA APK verified on hardware 1 Dec 2026 (803) - the build after S1 / S2 re-run 2 and its short re-runs

| | |
|---|---|
| Source commit | `b586656e` (branch `claude/statusbar-2`, PR #26, built on PR #24): 803 `6db2103e` merged with the cloud's 802 docs |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46704523168 (success); source-check run 46704523095 (success: 6 032 tests ended, 0 failed) |
| APK | `voltcap-qa-b586656.apk`, SHA-256 **`f45ca69b36045e8f0d137a0c82a9e7fd9707ebc6a36d1ab2f8e36f4e814c7094`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, versionCode 81, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed. Never the production app |
| Contains | ca32d9a + 800 (cloud) + 801 + 802 (D418 Twin tray tiles) + 803 (D408 Green core header) |
| Hardware | KONKR + RP Classic `recheck` all PASS on this build (docs/qa-evidence/hw-20261201-b586656/); `pages` (D441) PASS on 801, untouched since |
| Supersedes | `release-qa-5dd805b/` (801) - kept, as every older pin |
| Artifact expiry | 15 Dec 2026 (this pin keeps it) |
