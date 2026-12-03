# QA APK 817e: FINAL 0.7.1 release candidate (owner-approved scope, feature freeze 3 Dec) - stabilization + Smart Artwork (Automatic) + native runtimes / Joey64 + theme-colour lights + KONKR note + D511 / D512 + AutoTDP (PR #25) with the fan unchanged from 0.7.0

| | |
|---|---|
| Source commit | `6ac96e6db5f395c9de23f2bb391d45aa5db6baa6` (branch `claude/release-0.7.1-autotdp`) |
| CI | "QA app for handhelds" run https://github.com/dzepdzep/Voltcap/actions/runs/47216955894 (success); Verify run 47216955892 success (both Linux images, full unit suite) |
| APK | `voltcap-qa-6ac96e6.apk`, SHA-256 **`60a1a8881d23e0087cfffc05b59f5a5d62dc9967a7928c8ee7edf03b5d824434`** (matches the artifact's SHA256SUMS) |
| Package / key | `com.shelf.launcher.qa`, 0.7.1-qa, versionCode 82, signer 4d133dde (pinned QA key); guard.js check-apk: QA install allowed; apk_secret_scan: none. Never the production app |
| Rollback | `release-qa-e5caa69/` (consolidated without AutoTDP), `release-qa-fb5b600/` and every older pin - kept |
| Pinned by | the cloud session, 3 Dec 2026 |
