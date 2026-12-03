# QA APK Smart Artwork 815-art (D497 fix) - HW-34 re-check

| | |
|---|---|
| Source commit | `5c74711e94655f24f31e25eb5fad1ede2059ec32` (branch `claude/smart-art-fallback` - NOT in the stabilization release) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47119866954 (push, "[qa-apk]", success) |
| APK | `voltcap-qa-5c74711.apk`, SHA-256 **`49f7909a6d9fd1188b1ff6f5c49ea0269c8c6113cd4dd2e77e18e41839984f96`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | fd70684 (812-art + 812 / 813 stabilization) + 815-art: a cover that already fills a wide slot is drawn filling it (D497) |
| Rollback | `release-qa-fd70684/`, `release-qa-529913e/` and every older pin - kept |
| Pinned by | the local PC session (HW-34), 3 Dec 2026 |
