# QA APK 816-tdp: PR #25 rebased on the 0.7.1 candidate (claude/autotdp-071)

| | |
|---|---|
| Source commit | `99ffbdddd52c5be57c369288c778f5a9f21d358a` (branch `claude/autotdp-071`, on statusbar-2 f7a8860d) |
| CI | QA app run https://github.com/dzepdzep/Voltcap/actions/runs/47173243942 (success); Verify 47173243992 (success) |
| APK | `voltcap-qa-99ffbdd.apk`, SHA-256 **`e831450de90501976650339a53660179a6935acd7a6330635f080f65a0a0af33`** (matches the artifact's SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk allowed; apk_secret_scan clean. The isolated QA app never reaches the vendor root service |
| Rollback | `autotdp-89c0750/`, `release-qa-71b94e4/` and every older pin - kept |
| Pinned by | the local PC session, 3 Dec 2026 |
