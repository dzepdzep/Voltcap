# QA APK 812 - the 810 hardware findings fixed at the shared layout rules (v0.7.1 / 82): re-run R0d

| | |
|---|---|
| Source commit | `529913ecacbe30192728ddeff202a0d33dc10750` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46968334073 (success) |
| APK | `voltcap-qa-529913e.apk`, SHA-256 **`72db42b66238a8d33e8d6fe44e945a8ff0688dbd237e15a2addd0433f00f6d0b`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | 810 + 812 (one label per thing, x1.3 text floor, whole no-art names, Pocket one-line labels, strips snap / keep the selected tab, battery % before RA points, ChipFlow exit rule, search jump focus, Alignment preview = Classic row) - SUMMARY 812 |
| Rollback | `release-qa-14897f7/` (810), `release-qa-8baf13a/` (808), `release-qa-8e8b677/` (806) - kept, as every older pin |
| Pinned by | the local PC session (812 hardware re-run), 2 Dec 2026 |
| Artifact expiry | about 16 Dec 2026 (this pin keeps it) |
