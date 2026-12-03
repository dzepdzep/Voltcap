# QA APK 815b-2 (stabilization): 8abbcbc + Hero tiles' category title on the panel's edge (D496, KONKR x1.3) + the cloud's Fixes809Test pin

| | |
|---|---|
| Source commit | `6650000e` (branch `claude/statusbar-2`) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47141820466 (push, "[qa-apk]", success) |
| APK | `voltcap-qa-6650000.apk`, SHA-256 **`6b0d0a5319dd3c8cc7737406eb74974d9001f5e4cf11abd1d308da9ec3ac8701`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | 8abbcbc (cloud 815 + local 815b + D499) + HomeInset.contentEdge for Hero tiles (the title at the panel's edge; an edge: key, never a region it avoids) |
| Rollback | `release-qa-8abbcbc/`, `release-qa-fb4376f/` (814), `release-qa-529913e/` (812) and every older pin - kept |
| Pinned by | the local PC session (815b hardware verification), 3 Dec 2026 |
