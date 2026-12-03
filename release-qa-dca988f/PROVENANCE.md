# QA APK 815 - the 812 re-run's app findings + 814's Classic alignment (v0.7.1 / 82) - SUPERSEDED, do not test

> **Superseded (3 Dec 2026):** the local PC session merged this cloud 815 with its own 815b (D486 root cause - the Status Bar 2.0
> preview's real controller chip; D496; D498 shared strip) at `2a7a7180`; that build is the one to test and record. No packet,
> ledger row or CURRENT_TASK was written for this pin. Kept only as a record.

| | |
|---|---|
| Source commit | `dca988fd` (branch `claude/statusbar-2`, PR #26) - merge of 814-HW (local session: 814 Classic inset verified, D497 / D498 logged, ledger qa-814) with 815 (`4a04a235`) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47130708814 (success) |
| APK | `voltcap-qa-dca988f.apk`, SHA-256 **`5f8f6ff5122d326f2070ff3d97114d61ae7eed8b4c3fa52ad636dc4f3df4b530`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Tests on this code | 815 full unit suite 5 478 / 5 478 before its last change (D498; those tests + strips / plates re-run 52 / 52); the merged tree's 814 + 815 + 812 + Settings-window tests 37 / 37; QA self-tests OK; static strict PASS |
| Contains | 814 (Classic: one shared content inset, D495) + 815 (D491 failed-art name once, D485 search jump onto a heading, D456 % kept, D490 Timeline dates, D494 / D498 Pocket tabs) - SUMMARY 815 / 814 |
| Rollback | `release-qa-fb4376f/` (814), `release-qa-529913e/` (812), `release-qa-14897f7/` (810) - kept |
| Packet | none - superseded by `2a7a7180` |
| Artifact expiry | about 17 Dec 2026 (this pin keeps it) |
