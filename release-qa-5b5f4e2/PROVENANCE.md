# QA APK verified on hardware 1 Dec 2026 (804) - the final build of the S1 / S2 hardware round

| | |
|---|---|
| Source commit | `5b5f4e2c9188fad14a050bbd95606e03e45419f8` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46724174640 (success); source-check run 46724174696 (success: 6 032 tests ended, 0 failed) |
| APK | `voltcap-qa-5b5f4e2.apk`, SHA-256 **`aaec37ce15d6e77851cf42f32d4589914a2f6dae9de235cadcfbc95c300407ea`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, versionCode 81, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed. Never the production app |
| Contains | 803 + 804 (a roomy Twin tile keeps no corner chips) |
| Hardware | KONKR `recheck` all PASS; RP Classic popup gate + badges x1.0 / x1.3 on Consoles + Twin desk / icons / showcase all PASS (docs/qa-evidence/hw-20261201-5b5f4e2/); everything else verified on 801 / 803 and untouched |
| Supersedes | `release-qa-b586656/` (803) - kept, as every older pin |
| Artifact expiry | 15 Dec 2026 (this pin keeps it) |
