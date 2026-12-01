# QA APK 806 - Status Bar 2.0 as the only status bar + v0.7.1 (82): the release candidate's QA build (re-run R0)

| | |
|---|---|
| Source commit | `8e8b6772dbe0a7bebcc0839b0079c6a2a06880a3` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46759897843 (success); source-check run 46759897844 (ubuntu-latest success on attempt 1; ubuntu-24.04 success on attempt 2 - attempt 1 lost its NDK download, no code ran) |
| APK | `voltcap-qa-8e8b677.apk`, SHA-256 **`dc147014f8214d242933b9349f544799aafbd1840dba5f2a46ac02a2e3dd11ee`** (from the artifact, matches its SHA256SUMS; re-hashed from the pushed blob) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Tests on this code | full unit suite 5 316 tests, 0 failures (cloud); static strict PASS; QA self-tests 304 OK; guard tests 101 OK |
| Contains | 804 (`5b5f4e2`) + 805 (version 0.7.1 / 82, release docs, long271) + 806 (Status Bar 2.0 replaces the original status bar; settings migrated) |
| Rollback | `release-qa-5b5f4e2/` (804, the original band) - kept, as every older pin |
| Packet | docs/claude/hw_handoffs/ on `claude/statusbar-2` (the R0 re-run) |
| Artifact expiry | 15 Dec 2026 (this pin keeps it) |
