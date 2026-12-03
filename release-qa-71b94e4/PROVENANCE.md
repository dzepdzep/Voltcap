# QA APK 816art: Smart Artwork consolidated with the statusbar-2 stabilization (815c)

| | |
|---|---|
| Source commit | `71b94e44a62abb9093ca6df44da006911d46f535` (branch `claude/smart-art-fallback`, merge of `claude/statusbar-2` fb5b600 / bac9d0ac) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47157660549 (success) |
| APK | `voltcap-qa-71b94e4.apk`, SHA-256 **`96fe28b3d3a700e200cd49f36360271e0deba052d5ee7ed8256d4c2fc7df3b1e`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | Smart Artwork (f8a54d2: D497, D500) + 815 / 815b / 815c stabilization (D485, D486, D456, D491, D496, D498, D499, D501). Missing-art default still "As designed" |
| Rollback | `release-qa-f8a54d2/`, `release-qa-fb5b600/` and every older pin - kept |
| Pinned by | the local PC session, 3 Dec 2026 |
