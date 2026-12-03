# QA APK 814 (Classic: one shared content inset, D495) on top of the 812 / 813 stabilization code: hardware alignment check

| | |
|---|---|
| Source commit | `fb4376fc1e9f7cae5fd180de8ef997119aff8a3f` (branch `claude/statusbar-2`) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47113147409 (push, "[qa-apk]", success) |
| APK | `voltcap-qa-fb4376f.apk`, SHA-256 **`3f1f63e484a880cf78b37e32b626018a37e7f2b96832580731aa969ebf2641b7`** (from the artifact, matches its SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: no credential fields. Never the production app |
| Contains | 812 stabilization (529913e) + 813 docs + 814 (HomeInset.kt: header, category strip, game row on one left edge; strip gap 8 dp above / below) |
| Rollback | `release-qa-529913e/` (812 stabilization) and every older pin - kept |
| Pinned by | the local PC session (812 hardware re-run / 814 alignment), 3 Dec 2026 |
