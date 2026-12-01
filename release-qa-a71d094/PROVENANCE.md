# QA APK for the S1 / S2 RE-RUN (v0.7.1 candidate: PRs #24 + #26, 791-796 incl. 795b / 795c fixes) - preserved before the 15 Dec 2026 expiry

| | |
|---|---|
| Source commit | `a71d09488bb2184aed725f9ceb01fced9bce4851` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46590899193 (success); source-check on both Ubuntu images green |
| APK | `voltcap-qa-a71d094.apk`, SHA-256 **`8a81ec767129167133459cdbe11a1b48113c679187281c30e9c68988f6ec79da`** (from the artifact, matches its SHA256SUMS; re-hashed from the pushed blob) |
| Package / key | `com.shelf.launcher.qa`, versionCode 81, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed. Never the production app |
| Tests on this code | full unit suite 5 289 tests, 0 failures; static strict PASS; QA self-tests + guard tests OK |
| Contains | the frozen 93473b9 build + the fixes for every S1 / S2 finding (795, 795b, 795c: D408-D434, QA tooling D424-D429) |
| Supersedes for the sessions | `release-qa-fdc18e5/` (kept, as every older pin) |
| Packet | docs/claude/hw_handoffs/20261201-a71d094.md on `claude/statusbar-2` |
