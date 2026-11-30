# Pinned QA APK - AutoTDP (PR #25), preserved before the CI artifact's 14 Dec 2026 expiry

The exact bytes CI built and signed - preserved because a GitHub artifact's retention can't be extended and a rebuild may not be
byte-identical (which would break the pin). QA app only (`com.shelf.launcher.qa`, pinned QA key) - never the production app.

| | |
|---|---|
| Source commit | `89c0750a2a3cc0fdb984eff65b995bd2c9dc967d` (branch `claude/autotdp-audit`, PR #25; later commits a8c55ebb / 084ccc35 are docs only) |
| CI run | https://github.com/dzepdzep/Voltcap/actions/runs/46410389283 (workflow "QA app for handhelds", success) |
| Artifact | `qa-device-apk-89c0750a2a3cc0fdb984eff65b995bd2c9dc967d`, zip digest sha256:ce164ef53d5cffdda4e0099e8f4e53d2fa92139de068c62b8665107dd7f062e2, expires 2026-12-14 |
| APK | `voltcap-qa-89c0750.apk`, SHA-256 **`1178d5459b676b6a67afdc617e8ba3903e0e29ef73db47192ebe93501ae1f8da`** (re-downloaded from the artifact and checked 30 Nov 2026) |
| Signer | 4d133dde (pinned QA key) |
| Packet | docs/claude/hw_handoffs/20261130-89c0750.md (HW-38 read-only + HW-39 simulated; HW-40 NOT included - owner's GO) |

Verify before use: `sha256sum voltcap-qa-89c0750.apk` must print the value above (also in SHA256SUMS). Install only with the guarded
tool (tools/adb_mcp `install_apk` / `install_build`), which refuses anything but the QA app.
