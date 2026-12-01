# QA APK for the S1 / S2 re-run (v0.7.1 candidate: PRs #24 + #26, 791-796) - preserved before the 15 Dec 2026 expiry

| | |
|---|---|
| Source commit | `fdc18e5b017558b15427c1f9c6da12db9455ffea` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46573522265 (success); source-check on both Ubuntu images and "Verify Android update 310" green |
| APK | `voltcap-qa-fdc18e5.apk`, SHA-256 **`fc86cc9b6791342be4e5797ddaddc6e316825efa8345b59ddfa418cd01c4b1e4`** (from artifact `qa-device-apk-fdc18e5b…`, matches its SHA256SUMS; re-hashed from the pushed blob) |
| Package / key | `com.shelf.launcher.qa`, versionCode 81, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed. Never the production app |
| Tests on this code | full unit suite 5 288 tests, 0 failures; static strict PASS; QA self-tests + guard tests OK |
| Contains | the frozen 93473b9 build + the fixes for the S1 / S2 hardware findings (796: D408-D431, QA tooling D424-D429) |
| Supersedes for the sessions | `release-qa-93473b9/` (kept unchanged, as every older pin) |
| Packet | docs/claude/hw_handoffs/20261201-fdc18e5.md on `claude/statusbar-2`; runbook docs/claude/HW_VALIDATION_RUNBOOK.md |
