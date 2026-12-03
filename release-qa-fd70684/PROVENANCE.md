# QA APK Smart Artwork 812-art (+ the 812 / 813 stabilization code merged in): hardware run HW-34

| | |
|---|---|
| Source commit | `fd706842a1be15db47cf099735e82ecd48d57c64` (branch `claude/smart-art-fallback` - NOT in the stabilization release) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47107269374 (workflow_dispatch, success); "Verify Android update 310" run 47094048827 on the same commit: success |
| APK | `voltcap-qa-fd70684.apk`, SHA-256 **`7fecd147de33adea8aef834ce92d5589e33b7bd64356e5a73543437bfd845a93`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | 812 stabilization code (529913e) + 813 docs + Smart Artwork 811b / 812-art (Missing artwork: As designed default, Automatic / Crop opt-in) |
| Rollback | `release-qa-529913e/` (812 stabilization) and every older pin - kept |
| Pinned by | the local PC session (812 hardware re-run / HW-34), 3 Dec 2026 |
| Artifact expiry | about 17 Dec 2026 (this pin keeps it) |
