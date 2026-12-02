# QA APK 810 - the D457-D475 batch (owner's 808 gallery review) + D445 / D448 / D451-D456 (v0.7.1 / 82): re-run R0c

| | |
|---|---|
| Source commit | `14897f7a677862a1c0318dafa14ca1a9277a4e05` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46906400000 (success) |
| APK | `voltcap-qa-14897f7.apk`, SHA-256 **`23125c6dd841df80f79cee1721d745321bc6707cac9b089a2b5e6267f96f0b2d`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Tests on this code | full unit suite 5 447 tests (4 stale pins / frame-rule failures updated, those classes re-run green); static strict PASS; QA self-tests 317 OK; guard tests 101 OK |
| Contains | 809 (D445-D450 rules) + 810 (one scrolling category strip, top rows clear of the status, failed pictures show names, one name per tile, tiny-tile names whole, Pocket text at x1.3, x1.3 boxes, contrast, Settings items, graders) - SUMMARY 810 |
| Rollback | `release-qa-8baf13a/` (808), `release-qa-8e8b677/` (806), `release-qa-5b5f4e2/` (804) - kept, as every older pin |
| Packet | docs/claude/hw_handoffs/ on `claude/statusbar-2` (the R0c re-run) |
| Artifact expiry | about 16 Dec 2026 (this pin keeps it) |
