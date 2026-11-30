# Defect audit 792 (30 Nov 2026) - the defects not closed at the start of the stabilisation phase

Owner: "Classify each as fixed, verified, genuinely open, hardware-dependent, duplicate, unreproducible or consciously deferred with justification. Do not close defects solely because automated checks pass when real hardware evidence is still required." Every entry also carries `audit_792` in tools/qa/defects.json; **no status was closed by this audit**.

| Class | Count |
|---|---|
| FIXED | 39 |
| HARDWARE-DEPENDENT | 15 |
| DEFERRED with PR #25 | 8 |
| DEFERRED | 6 |
| FIXED in QA tooling | 6 |
| OPEN | 0 (D399 partly fixed: its remaining part is located on hardware) |
| UNREPRODUCIBLE in the cloud | 3 |
| UNREPRODUCIBLE | 3 |
| VERIFIED on hardware | 1 |
| NOT A DEFECT | 1 |
| UNREPRODUCIBLE / third-party | 1 |
| OWNER DECISION | 1 |
| PARTLY FIXED | 1 |
| **Total** | **85** |

| ID | Severity | Class | Why / next |
|---|---|---|---|
| D185 | low | DEFERRED - GB / physical-model track | the Game Boy family prototype (not approved, not in v0.7.1); D195 also needs reference photos (R25) |
| D191 | medium | DEFERRED - GB / physical-model track | the Game Boy family prototype (not approved, not in v0.7.1); D195 also needs reference photos (R25) |
| D195 | low | DEFERRED - GB / physical-model track | the Game Boy family prototype (not approved, not in v0.7.1); D195 also needs reference photos (R25) |
| D196 | low | DEFERRED - GB / physical-model track | the Game Boy family prototype (not approved, not in v0.7.1); D195 also needs reference photos (R25) |
| D218 | low | DEFERRED - GB / physical-model track | the Game Boy family prototype (not approved, not in v0.7.1); D195 also needs reference photos (R25) |
| D60 | med | DEFERRED - third-party | Thor accessibility service forces semantics every frame - outside Voltcap; documented |
| D113 | high | DEFERRED with PR #25 (AutoTDP) | fixed in code + simulated; ships with AutoTDP after HW-38 / 39 / 40 (owner: kept, not abandoned) |
| D114 | high | DEFERRED with PR #25 (AutoTDP) | fixed in code + simulated; ships with AutoTDP after HW-38 / 39 / 40 (owner: kept, not abandoned) |
| D115 | high | DEFERRED with PR #25 (AutoTDP) | fixed in code + simulated; ships with AutoTDP after HW-38 / 39 / 40 (owner: kept, not abandoned) |
| D116 | med | DEFERRED with PR #25 (AutoTDP) | fixed in code + simulated; ships with AutoTDP after HW-38 / 39 / 40 (owner: kept, not abandoned) |
| D117 | med | DEFERRED with PR #25 (AutoTDP) | fixed in code + simulated; ships with AutoTDP after HW-38 / 39 / 40 (owner: kept, not abandoned) |
| D118 | med | DEFERRED with PR #25 (AutoTDP) | fixed in code + simulated; ships with AutoTDP after HW-38 / 39 / 40 (owner: kept, not abandoned) |
| D119 | med | DEFERRED with PR #25 (AutoTDP) | fixed in code + simulated; ships with AutoTDP after HW-38 / 39 / 40 (owner: kept, not abandoned) |
| D124 | med | DEFERRED with PR #25 (AutoTDP) | fixed in code + simulated; ships with AutoTDP after HW-38 / 39 / 40 (owner: kept, not abandoned) |
| D64 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D86 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D107 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D252 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D257 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D261 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D268 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D271 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D272 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D273 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D274 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D276 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D277 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D278 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D279 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D284 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D291 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D298 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D335 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D342 | high | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D347 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D353 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D367 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D371 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D372 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D373 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D374 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D375 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D376 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D377 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D378 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D400 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D404 | low | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D405 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D406 | medium | FIXED - awaiting hardware verification | fixed in code; the status names the device evidence still missing - S1-S4 (never closed on cloud checks alone) |
| D71 | low | FIXED - cloud | 15 unread settings removed / tidied (built, unit-tested); no device behaviour to verify |
| D275 | medium | FIXED - cloud-verified, device check optional | offline render check passed; the test devices have no GBA / Sega CD logo case to show it |
| D38 | low | FIXED in QA tooling | QA tool fixes (not app defects); confirmed on the next tool run |
| D42 | low | FIXED in QA tooling | QA tool fixes (not app defects); confirmed on the next tool run |
| D269 | low | FIXED in QA tooling | QA tool fixes (not app defects); confirmed on the next tool run |
| D357 | low | FIXED in QA tooling | QA tool fixes (not app defects); confirmed on the next tool run |
| D361 | medium | FIXED in QA tooling | QA tool fixes (not app defects); confirmed on the next tool run |
| D169 | low | HARDWARE-DEPENDENT | aPS3e drawn as an android-apps cartridge with unrelated art - needs the app installed |
| D207 | medium | HARDWARE-DEPENDENT | Twin windows first touch: Odin PASS, KONKR "tap on Play does nothing" (D211) - needs the KONKR touch trace (S1) |
| D332 | medium | HARDWARE-DEPENDENT | Flip 2 x1.3 popup gate 45 / 53 - session S4 |
| D407 | low | HARDWARE-DEPENDENT | walk identity on long wraps: right game, later settle - hardware feel (S1) |
| D73 | low | HARDWARE-DEPENDENT (QA coverage) | settings explorer coverage on the RP Classic (time limit) - finish in S2 |
| D270 | low | HARDWARE-DEPENDENT (dual screen) | Pocket ribbon title on both screens - partial code; Thor session S3 |
| D12 | medium | HARDWARE-DEPENDENT (performance) | needs gfxinfo / frame traces on the device (performance track E; S2 RP Classic first) |
| D13 | medium | HARDWARE-DEPENDENT (performance) | needs gfxinfo / frame traces on the device (performance track E; S2 RP Classic first) |
| D61 | med | HARDWARE-DEPENDENT (performance) | needs gfxinfo / frame traces on the device (performance track E; S2 RP Classic first) |
| D109 | medium | HARDWARE-DEPENDENT (performance) | Box cold load 0.5-1.4 s measured on device; Case3D composition + spine decode - re-measure in S2 before any change |
| D165 | low | HARDWARE-DEPENDENT (performance) | needs gfxinfo / frame traces on the device (performance track E; S2 RP Classic first) |
| D172 | med | HARDWARE-DEPENDENT (performance) | needs gfxinfo / frame traces on the device (performance track E; S2 RP Classic first) |
| D379 | medium | HARDWARE-DEPENDENT (performance) | needs gfxinfo / frame traces on the device (performance track E; S2 RP Classic first) |
| D386 | medium | HARDWARE-DEPENDENT (performance) | needs gfxinfo / frame traces on the device (performance track E; S2 RP Classic first) |
| D297 | low | NOT A DEFECT (QA checker false positive) | the screenshot shows no overlap; the checker read hidden back-sleeve titles |
| D138 | low | FIXED in QA tooling (792) | Arctic / Cinema focus lines now carry the row position; focuscheck.py checks the column within a row (selftest). Device run of `vqa.sh onepress` on Arctic to confirm |
| D24 | medium | HARDWARE-DEPENDENT | cold start 830-960 ms: three cloud fixes were measured on hardware and reverted, so the next step is a device sample: `coldsample.sh` (792: now the QA app - it used to cold-start the real Voltcap) x3 in S1 / S2 (`sb2run.sh ... COLD=1`) |
| D67 | low | FIXED (359 + 794), awaiting HW | a placed logo shrinks, and since 794 also lifts, to stay clear of the games row (DockFitD67Test) |
| D352 | low | FIXED (794), awaiting HW | cause: Twin halves drawn scaled (0.73); the lane now keeps 6 dp as drawn (BadgeGap352RoboTest: 4.4 dp before, 0 under 6 now); badgecheck in S1 |
| D399 | low | PARTLY FIXED (794) | Green core header whole or category-only (no slide); the Details key slide (rule-11 compliant) is located by S2's popup gate |
| D322 | low | OWNER DECISION | pickup 0.10-0.14 s from A to first motion (shared by every pickup since 0.6.71) - acceptable or tune |
| D319 | medium | UNREPRODUCIBLE | not reproduced in 56 traced rounds |
| D330 | low | UNREPRODUCIBLE (flaky test environment) | one-off unit-test failures, not reproduced in later full suites (5 272 / 5 272 twice, 30 Nov) |
| D358 | low | UNREPRODUCIBLE (flaky test environment) | one-off unit-test failures, not reproduced in later full suites (5 272 / 5 272 twice, 30 Nov) |
| D134 | low | UNREPRODUCIBLE / third-party | Dolphin's own screen sliding in after rapid A / B - the emulator's, not reproduced since |
| D96 | low | UNREPRODUCIBLE in the cloud | Cover details long title: HomeCut342RoboTest (all scales, long real names) finds no cut - recheck with that exact title on the device |
| D91 | medium | UNREPRODUCIBLE in the cloud (asset-specific) | tied to one game's own scans / a ROM hack's art - needs that game's data on the device |
| D168 | low | UNREPRODUCIBLE in the cloud (asset-specific) | tied to one game's own scans / a ROM hack's art - needs that game's data on the device |
| D350 | medium | VERIFIED on hardware | KONKR 678r (17 Nov) - can be closed |

Unclassified: none
