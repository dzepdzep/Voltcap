# QA APK for the short targeted re-run (801) - the consolidated build after S1 / S2 re-run 2

| | |
|---|---|
| Source commit | `5dd805bf6708b6ee71ca8ff3d8d76c395344e615` (branch `claude/statusbar-2`, PR #26, built on PR #24) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/46684437462 (success); source-check run 46684436711 (success: 6 028 tests ended, 0 failed, both jobs) |
| APK | `voltcap-qa-5dd805b.apk`, SHA-256 **`224e324b1cea7baed3f646d66cbc3f00a89e3031ac58a3187badd8c63fced28d`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, versionCode 81, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed. Never the production app |
| Contains | ca32d9a + the cloud's 800 (4cc5f39a: D441, D436, D418, D408 x1.3, D422 stills, QA tooling D442 / D443) + 801 (D418 owner's "More room", D436 last step, D441 all meters, D434 badgecheck) |
| Supersedes for the sessions | `release-qa-ca32d9a/` (kept, as every older pin). 800 (4cc5f39a) was never pinned - the owner chose one consolidated build |
| Packet | docs/claude/hw_handoffs/20261201-5dd805b.md on `claude/statusbar-2` |
| Artifact expiry | 90 days from 1 Dec 2026 (this pin keeps it) |
