# FROZEN QA APK for final hardware validation (v0.7.1 candidate: PRs #24 + #26, 791-794) - preserved before the 14 Dec 2026 expiry

| | |
|---|---|
| Source commit | `93473b9ba971199182390aa71d7a2f235a0a7fc1` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46509450873 (success); source-check on both Ubuntu images green; Verify Android update 310 green |
| APK | `voltcap-qa-93473b9.apk`, SHA-256 **`2a01932dcc35d7ceb9ab280b87cf2a1421eba0e8c1d75e23cedbbb6bb989ff52`** (downloaded from artifact `qa-device-apk-93473b9b…`, matches its SHA256SUMS; re-hashed from the pushed blob) |
| Package / key | `com.shelf.launcher.qa`, versionCode 81, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed. Never the production app |
| Tests on this code | full unit suite 5 282 tests, 0 failures; static strict PASS; QA self-tests + guard tests OK |
| Supersedes for the sessions | `statusbar2-a12d51c/` and `statusbar2-ff83bf4/` (both kept unchanged); `autotdp-89c0750/` unrelated and kept |
| Packet | docs/claude/hw_handoffs/20261130-93473b9.md on `claude/statusbar-2`; runbook docs/claude/HW_VALIDATION_RUNBOOK.md |
