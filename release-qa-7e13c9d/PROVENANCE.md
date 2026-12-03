# QA APK Smart Artwork 816-art (the tile band for landscape covers) on top of the 815 / 815b stabilization code: HW-34 on the RP Classic

| | |
|---|---|
| Source commit | `7e13c9d3b583721d220c155e99224add55b7d137` (branch `claude/smart-art-fallback` - NOT the release line) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47134287201 (push, "[qa-apk]", success) |
| APK | `voltcap-qa-7e13c9d.apk`, SHA-256 **`e223fd13cf080641c1cd8428d89560ba3156e4581d3a98e80b4f379af7996ad4`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | 815-art (5c74711) + the stabilization head 8abbcbcb (cloud 815, local 815b, D499) + 816-art (SmartFill.tileBand: a picture that can't fill a home tile sits in a band spending the 16 % crop budget) + HW-34 performance tools |
| Rollback | `release-qa-5c74711/` (815-art), `release-qa-fd70684/` (812-art) and every older pin - kept |
| Pinned by | the local PC session (HW-34 on the RP Classic), 3 Dec 2026 |
