# QA APK 808 - fixes for the 806 re-run's findings D445-D450 (v0.7.1 / 82): the new release-candidate QA build (re-run R0b)

| | |
|---|---|
| Source commit | `8baf13af0a601b1f005f2d64e48e0140d611430b` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46847854728 (success); source-check run 46847854731 (ubuntu-latest + ubuntu-24.04 success) |
| APK | `voltcap-qa-8baf13a.apk`, SHA-256 **`d81bd3b52f39001d6d4d3669c7c2e34129b5599d1a04729afc1df61c01b44e6c`** (from the artifact, matches its SHA256SUMS; re-hashed from the pushed blob) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Tests on this code | full unit suite 5 323 tests (1 source-pin failure fixed, re-run green; CI full suite green); static strict PASS; QA self-tests 306 OK; guard tests 101 OK |
| Contains | 806 (`8e8b677`, Status Bar 2.0 as the only status bar) + 808 (D445-D450: status bar tap targets 24 dp, no-art plate room, Green core header, Night / Storage windows, Arcade tilted-text grading) |
| Rollback | `release-qa-8e8b677/` (806) and `release-qa-5b5f4e2/` (804, the original band) - kept, as every older pin |
| Packet | docs/claude/hw_handoffs/ on `claude/statusbar-2` (the R0b re-run) |
| Artifact expiry | about 16 Dec 2026 (this pin keeps it) |
