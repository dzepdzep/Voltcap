# QA APK for the S1 / S2 RE-RUN 2 (v0.7.1 candidate: PRs #24 + #26, 791-798) - the frozen hardware-validation build

| | |
|---|---|
| Source commit | `ca32d9a2362f38aa7e5f2b33e8b060a5956a45d2` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46625298530 (success); source-check run 46625298513 |
| APK | `voltcap-qa-ca32d9a.apk`, SHA-256 **`3aecdf4669b612715551cb7d42af403a3a3aaf72fcc6fcbf55aa8d26c879b54d`** (from the artifact, matches its SHA256SUMS; re-hashed from the pushed blob) |
| Package / key | `com.shelf.launcher.qa`, versionCode 81, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed. Never the production app |
| Tests on this code | full unit suite 5 291 tests, 0 failures; static strict PASS; QA self-tests 295 OK; guard tests 101 OK |
| Contains | a71d094 + the fixes for the 797 re-run findings (798: D414, D418, D421, D422, D436, D437, D408 reachability; QA tooling D435, D438, D439, D440) |
| Supersedes for the sessions | `release-qa-a71d094/` (kept, as every older pin) |
| Packet | docs/claude/hw_handoffs/20261201-ca32d9a.md on `claude/statusbar-2` |
| Artifact expiry | 15 Dec 2026 (this pin keeps it) |
