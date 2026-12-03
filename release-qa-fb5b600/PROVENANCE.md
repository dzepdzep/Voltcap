# QA APK 815c stabilization: D501 (a growing selected tab no longer holds the strip's glide back) on top of 6650000

| | |
|---|---|
| Source commit | `fb5b60062ecaa33549da74938037ca0913f3b47c` (branch `claude/statusbar-2`) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47152632742 (push, "[qa-apk]", success) |
| APK | `voltcap-qa-fb5b600.apk`, SHA-256 **`f5bce9537032d50a8fc786ab8bf9b4f752426cb149de1715482185d8b3848801`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | 6650000e (815 / 815b + Hero tiles edge, D499) + D501 (WholeChipRow follows the kept chip's width inside one run) + aligncheck's Channel DELIBERATE (QA tool only) |
| Rollback | `release-qa-6650000/`, `release-qa-8abbcbc/` and every older pin - kept |
| Pinned by | the local PC session, 3 Dec 2026 |
