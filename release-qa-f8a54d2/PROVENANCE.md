# QA APK Smart Artwork 816-art + failed-picture fix: HW-34 on the RP Classic (black cover-only Tiles under Automatic)

| | |
|---|---|
| Source commit | `f8a54d2df7a0e18450177f3c31050606f6dfb6fe` (branch `claude/smart-art-fallback` - NOT the release line) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47142856001 (push, "[qa-apk]", success) |
| APK | `voltcap-qa-f8a54d2.apk`, SHA-256 **`50ee5fcedd507590f3b9306d3617108298e955558f93aff1bad053bf8fc2b9a2`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | 7e13c9d (816-art tile band + HW-34 perf tools) + 2fe5d222 (a picture that fails to load shows the caller's no-art look; Tiles sends a failed cover to its console plate) + the stabilization head 6650000e (Hero tiles edge, D496) |
| Rollback | `release-qa-7e13c9d/`, `release-qa-5c74711/` and every older pin - kept |
| Pinned by | the local PC session (HW-34 on the RP Classic), 3 Dec 2026 |
