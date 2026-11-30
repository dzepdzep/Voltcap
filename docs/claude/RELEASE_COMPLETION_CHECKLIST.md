# VoltCap - completion checklist to a stable release (target: before 14 Dec 2026, only if quality allows)

Owner, 30 Nov 2026: "final development and stabilization phase ... finish the launcher, not keep expanding its scope ... completing and
polishing existing functionality over new features ... Do not compromise safety, performance or quality to meet that date."

This is the single list that decides "finished". Sources:
- `tools/qa/defects.json`: 402 entries, 85 not closed (open / suspect / fixed but not hardware-verified);
- `docs/claude/HARDWARE_QA_QUEUE.md`;
- `docs/ROADMAP_POST_070.md`;
- `tools/release/PRE_RELEASE_CHECKLIST.md`;
- the open PRs.

Status words:
- IMPL: code exists.
- AUTO: automated tests / CI / cloud render.
- HW: verified on a handheld (QA app).
- OWNER: approved by the owner.

Keep this file current. DEV_HANDOVER.md links here.

## Proposed scope of the release (v0.7.1) - decision for the owner
| Track | In the release? | Why |
|---|---|---|
| PR #24 visual stabilisation (770a-779) | **Yes**, after HW-30..35 PASS + owner look | Polish and fixes of existing layouts. Green CI. |
| PR #26 Status Bar 2.0 | **Yes, switched OFF** (preview), after HW-41 BAND-regression check | Off by default: today's bar is byte-for-byte the same path; anyone can try 2.0. Default-on needs owner approval + HW-41 full PASS. |
| PR #25 AutoTDP / one performance scope | **No** - unless HW-40 is resolved | HW-40 (real-clock recovery after process death) is release-blocking and needs the owner's separate GO for real-clock testing. Tuner frozen. |
| Smart Artwork (`claude/smart-art-fallback`) | Owner decision | As designed stays default; the branch needs a rebase on PR #24 + HW-34. |
| D403 pixel font, play-anchor rule, pixel font 62.5 %, badges, GBA / GB geometry prototype | **No** (future) | Experiments / not approved; each reflows many layouts. |
| Switch runtimes, PXPlay | **No** (future) | New integrations - out of the stabilisation scope. |

## A. Release blockers (all must be done; none may be waived silently)
| # | Item | State | Next action | Who |
|---|---|---|---|---|
| A1 | Owner GO for the scope above (merge order PR #26 -> PR #24 -> main) | open | owner decision | owner |
| A2 | HW-30, 31, 32, 33, 35: PR #24's changes on KONKR + RP Classic, x1.0 / x1.3 | open (packet `20261130-3a71646.md`, QA APK 0748fb0a) | one hardware session, then the next | owner + PC |
| A3 | HW-41 (Status Bar 2.0) - cloud: all 53 designed, overlap / override / navigation / motion / home-cut checks PASS, CI green ff83bf4; at least the **preview-OFF regression** (today's bar unchanged on 5 layouts) and the settings card's controller navigation | open | same session as A2 | owner + PC |
| A4 | D342 (high): home texts cut in height at x1.3 (RP Nova r676x13) | **IMPL + AUTO (791)**: HomeCut342RoboTest 0 / 720 cases (all style homes x 2 screens x 4 scales); 2 fixes (File select x1.5, Arcade far marquee) | RP-family homecut recheck in S2 | HW |
| A5 | D252 (medium): after a touch, the first D-pad press is lost | fixed in staging 477b, KONKR ADB-verified; **physical controller NOT TESTED** | 1-minute check with a physical controller | HW |
| A6 | D271 (medium): very long game names in about a dozen windows | partial | cloud: PageSheet survey of the remaining windows; finish | cloud |
| A7 | Full unit suite + strict static checks + QA self-tests green on the release commit | **791: 5 272 / 5 272 pass (0 fail), static strict PASS, QA self-tests 284 OK** on the PR #26 code; CI on push | rerun on the RC commit | cloud / CI |
| A8 | `PRE_RELEASE_CHECKLIST.md` (versionCode, signing on the owner's PC, R8 release build, secret scan, `freeze_rc.py`) | not started | after A1-A7 | owner + PC |
| A9 | HW-40 | release-blocking **only if** PR #25 ships | not approved for testing | owner |

## B. Functional issues (fix or consciously defer, each with a reason)
| Item | Severity | State | Plan |
|---|---|---|---|
| D207 Twin windows: first touch on Play after opening with A taken as the A release | medium | partly fixed | cloud fix + test, HW touch check |
| D109 Cardboard box: cold category shows an empty box first | medium | open | cloud investigation (render harness can show the first frames) |
| D24 Cold start 830-960 ms (encrypted stores on the main thread) | medium | open | measure; move store opening off the critical path if safe |
| D64 RP Classic: idle gameplay clip keeps the GPU at ~30 fps forever | medium | open | pause rule exists (clipIdlePause, off by default) - owner: default on for weak devices? |
| D172 / D165 Settings frames expensive / first-open stall on RP Classic | medium / low | open | profile on HW, then targeted fix |
| D61 Case stacks / Arcade render-bound (25-30 % slow frames) | medium | open | performance track E (HW measurement first) |
| D60 Thor: always-on accessibility service -> semantics every frame | medium | finding | document; third-party cause |
| D12 / D13 render / composition spikes on focus move | medium | suspect | re-measure on HW before any change |
| D332 Flip 2 x1.3 popup gate 45 / 53 | medium | open | Flip 2 session |
| D319, D134, D330, D358 | low | intermittent / flaky | re-run; close as not reproduced or fix |
| HW-13 / 14 / 15 / 16 rule-11 text checks (Save Vault, Settings, Save-sync prompts, Category screen) | - | in progress | finish in the A2 sessions |
| HW-19 / HW-26 Thor dual-screen (Android Home on the lower screen; Volt second screen text) | - | open (Thor) | Thor session |
| Save Sync two-device end-to-end (A1 of the roadmap) | - | owner test "worked", not QA-verified | owner's two-device script |
| Fixed-unverified AutoTDP D113-D124 | high / med | fixed in code, simulated | ship only with PR #25 (not in v0.7.1) |

## C. Visual polish (finish what's started; nothing new)
| Item | State | Plan |
|---|---|---|
| Status Bar 2.0 per-layout designs (53) | IMPL + AUTO, gallery | owner approval; then HW-41 full |
| D399 Green core x1.3 header slides / D400 Pocket camera key / D404 / D405 / D406 | fixed in code or minor | HW in A2 |
| D352 Twin icons badge spacing 4 vs 6 dp | open, low | small cloud fix |
| D185 / D196 / D218 / D191 GB family drawn paks | open / in progress | stays with the GB prototype (not in v0.7.1) |
| D322 pickup 0.10-0.14 s to first motion | measured | owner call: acceptable or tune |
| D96 / D168 / D169 / D91 art / title suspects | suspect | verify with real art in the render harness, close or fix |
| D298 Airy fallback title white on white | fixed-unverified | render check |
| D407 walk identity on long wraps | hardware feel | HW |

## D. Optional future improvements (after the release - not started now)
- Switch runtimes, PXPlay per-game entries, Peanuts / Banana Native.
- D403 pixel font descent, pixel font 62.5 %, badge styles, play / category anchor rule.
- GBA / GB physical-model prototype (not approved), Smart Artwork Automatic as default.
- AutoTDP release (after HW-38 / 39 / 40 evidence).
- Status Bar 2.0 on by default (after owner approval + HW-41).
- Favourite layouts / presets quick switch, exportable QA diagnostics (approved recommendations tracker).

## Measurable progress (update every session)
| Measure | 30 Nov 2026 |
|---|---|
| Release blockers done | 0 / 9 fully. Cloud parts done: A4 (D342 fixed, HW recheck left), A7 (full suite 5 276 tests on the 792 code, its one failure - a new diagnostic test - fixed and rerun green; CI green on a12d51c). Waiting on hardware: A2, A3, A5. Waiting on the owner: A1, A8 (RC), A9 (only if PR #25 ships) |
| Defects not closed (`defects.json`) | 85 of 402 at the start of 30 Nov. **Audit 792 (`docs/claude/DEFECT_AUDIT_792.md`):** 37 fixed awaiting hardware, 15 hardware-dependent (D24 moved here: it needs a device cold-start sample), 14 deferred (8 with AutoTDP, 6 GB track / third-party), 6 fixed in QA tooling (D138 added in 792), 3 genuinely open (D67, D352, D399 - all low), 7 unreproducible, 1 verified on hardware (D350), 1 not a defect (D297), 1 owner decision (D322). None closed on cloud checks alone. |
| Hardware requests open (HW queue) | 21 (HW-41, 35, 33, 32, 31, 30, 28, 26, 25, 24, 22, 21, 19, 18, 16, 15, 14, 13, 9, 8, 7; HW-3 blocked) |
| PRs open for the release | 2 (#24, #26), both draft, CI green |
| Hardware sessions needed (estimate) | KONKR + RP Classic: 2 x 15 min; Thor: 1 x 15 min; Flip 2: 1 x 15 min. **793: S1 / S2 / S4 are one command each (`sb2run.sh`, ~9-14 min unattended); owner time per device ~5 min screenshots + ~3 min controller (S1)** |
| QA APK installs needed | **1 per device** (a12d51c consolidates 791-793) |

## Is 14 December realistic?
Yes for v0.7.1 = PR #24 + Status Bar 2.0 (off), **if**:
- the hardware sessions for A2 / A3 / A5 happen by about 7 Dec;
- the owner approves the scope (A1).

The cloud items A4 / A6 fit in the cloud days before that. Not realistic for AutoTDP (A9 needs approved real-clock testing) - it
should follow in a later release.

## Hardware validation - grouped into the fewest sessions (Level 1, QA app only, USB, never the Google TV Streamer)
One QA APK covers PRs #24 and #26 (PR #26's branch is built on PR #24's) and **consolidates every cloud fix to date (791 + 792 +
793)**: **`voltcap-qa-a12d51c.apk`, SHA-256 `7204951ea33db0e9b76e8c00b5168a3fee7f606ef82bef2ee33c5a94b8267e1e`**, CI run
46496574439 (artifact expires 14 Dec; also pinned on `claude/qa-apk-pins` / `statusbar2-a12d51c/`). Packet:
**`docs/claude/hw_handoffs/20261130-a12d51c.md`** (supersedes 20261130-ff83bf4.md; the ff83bf4 pin is kept).

| Session | Device(s) | Build | What (all in one sitting, <= 15 min per device) | Covers |
|---|---|---|---|---|
| **S1** | KONKR (GT78, BW0306N230000845) | a12d51c QA APK | screenshots (automated, `vqa.sh` / screencap in the QA app) of Rental shop with 2.0 ON at x1.0 (3 shelves, all 12 games expected), Cardboard box, Game shelf - G1 / G2 confirmation; the HW-30..33 + HW-35 packet steps; HW-41: preview OFF on 5 layouts (today's bar unchanged), preview ON walk of the 12 representative layouts x1.0 / x1.3, settings card by D-pad, the "Show the whole status bar" hotkey, notification / controller transitions; D252 with a physical controller (one tap, then D-pad) | A2, A3, A5, HW-41 part |
| **S2** | RP Classic (+ RP Nova if available) | same APK | the same packet at 620 x 540 dp; D342 homecut on the RP family (after the cloud fix); HW-18 popup gate; frame pacing of the 2.0 glide (weakest GPU) | A2, A4, HW-18, HW-41 part |
| **S3** | AYN Thor (3140972f) | same APK, then the pinned AutoTDP APK (`claude/qa-apk-pins`, SHA-256 1178d545...) | dual screen: HW-19 (Android Home on the lower screen), HW-26 (Volt second-screen text), HW-41 with a 2.0 layout on top; then install the AutoTDP APK for HW-38 (read-only) + HW-39 (simulated) | HW-19, HW-26, HW-41 dual, HW-38 / 39 |
| **S4** | Flip 2 / Odin 2 Portal / Odin 3 (whichever is connected) | a12d51c QA APK | D332 Flip 2 x1.3 popup gate; HW-41 smoke on each; HW-6 Flip 2 | D332, HW-41 coverage |

### Running S1 / S2 / S4 with minimal manual work (792)
Everything safe is automated; the owner only looks at screenshots and uses a physical controller. One command per device, from
the project root in Git Bash, after the session APK is installed with the guarded `install_apk` (tools/adb_mcp):

| Step | Who | Command / action | Time |
|---|---|---|---|
| 1 | auto | `sh tools/qa/tools/sb2run.sh BW0306N230000845 s1konkr core` (S1). Add `COLD=1` in front for D24's three QA-app cold starts | ~9 min |
| 2 | auto | `D64=1 COLD=1 sh tools/qa/tools/sb2run.sh MC94516AQF091001112 s2rpc core` (S2: + the D64 idle-clip on / off samples, 2 x 2 min) | ~14 min |
| 3 | auto | S4: `sh tools/qa/tools/sb2run.sh 2037b27d s4flip core` (and `b92036fb` for the Odin 2 Portal) | ~8 min each |
| 4 | auto | KONKR's all-53 pass when time allows: the same command with `all1`, then `all2` (two runs, each under the 15-minute cap) | 2 x ~11 min |
| 5 | owner | open `qa-out/<run>/` and judge the screenshots: per layout `off_x10` (today's bar, must look as before) vs `on_x10` / `on_x13` / `on_x13c` (2.0, crowded); `G_SHOP` = 3 shelves with all 12 cases, `G_BOX` / `G_SHELF` = cases visible (G1 / G2) | ~5 min |
| 6 | owner | physical controller, ~3 min: D252 (one tap, then D-pad); on Arcade / Case flow / Night / Bar with 2.0 ON, connect the pad - the whole cluster shows ~4 s; bind "Show the whole status bar" to a Select combo and press it; Settings > Status bar 2.0 card by D-pad (focus on the first chip, B leaves) | ~3 min |

What `sb2run.sh` does on its own: guard.js `check-target` (USB serial, ro.serialno, not a TV / Google TV Streamer, a known
handheld) and the QA app installed - else nothing happens; LF-clean push; the session in the QA app only (settings snapshot
saved and restored, session-only preview, no key presses - only `am start` intents to the QA app); aborts with nothing pressed if
the QA app loses the front (then `sb2session.sh --restore`); the 15-minute cap; pull; `runcheck.py --stills` grading (start
screen HOME + a fresh screenshot per name; a skipped or missing shot is SKIP / INFRA, never PASS); the production app's install
state read before and after (read-only) and a FAIL if it changed. Results: `qa-out/<run>/RESULT.txt` (exit 0 = all PASS).
S3 (Thor) stays a guided session: dual screen and the AutoTDP APK need the owner's eyes and the pinned-APK install step.
Dry run in the cloud (stubbed Android tools): 13 / 13 PASS; production in front -> ABORT, nothing pressed, graded INFRA.

Not in any session without a separate owner GO: HW-40 (real clocks), anything on the production app.


## Owner gallery findings 30 Nov (evening) - investigation log
| Finding | State | Evidence so far |
|---|---|---|
| G1 Rental shop x1.0: 3 games on 3 shelves | **Harness (renderer) artefact - evidence below; the shelf-count change is real and approved** | Status Bar 2.0 gives KONKR x1.0 12 dp more height, so the shop uses 3 shelves (`maxHeight >= 380 dp`, as on Odin / RP Classic today). The missing cases are a renderer artefact. `Case3DIsolation792RoboTest` (VOLTCAP_CASEDIAG): 12 real-art Case3D cases placed by a **layout offset** all draw (806-1 712 lit px each). The same cases moved by a **graphics-layer translation** (the shop / box / shelf code - it keeps the camera glide off the layout pass) draw only the untranslated one. Robolectric's software canvas drops Case3D's perspective drawing (setPolyToPoly on the native canvas) inside a translated layer. Also ruled out: the harness's throwaway render, Coil's cache size, cache eviction. Device records show these cases drawn (D86: two copies of a Box case for a few frames; D109: Box cases timed loading on the Pocket Classic). **No app change.** Hardware confirmation in S1 (screenshots below). |
| G2 Cardboard box / Game shelf without game objects | **Same renderer artefact as G1** | Box: the cases' shadows (plain draws) show, their perspective bodies don't. Shelf: the same. Populated previews need the device: S1 screenshots. |
| G3 TV room / Magazine console name clipped | **fixed in code (792)** | it was a rule-11 slide caught mid-way in a still frame. Now Night's 779 pattern: the whole name where it fits, else the console's short name, whole and still; the full name stays the accessible name. TV sticker + Magazine kicker. |
| G4 Disc station: Chrono Trigger as a "Super Nintendo CD" | **audited - deliberate abstraction; one wording proposal for the owner** | The layout's design (update 147) is one disc player: "a plain CD with its label for cartridge games and apps". Update 159 already never prints a cartridge's photo on a disc (it prints the cover). The only inaccuracy is the chip "On CD" for cartridge consoles (`discKind`). Proposal: say the real medium ("Cartridge", "Game card") while the player keeps its disc metaphor. Not changed - owner decision. |
| Box marking border | **done (792)**: rule alpha 0.26, 1 dp | |
| Live tiles category contrast | **fixed in code (792)** | neighbouring category words and the "+N" hint 38 % -> 60 % of the ink (~2:1 -> ~4:1 on the pale backdrop) |
| D64 idle video pause on weak devices | **fixed in code (792)**, measure in S2 | default ON only while no choice is saved, on weak handhelds (MemoryBudget.small or a Retroid Pocket Classic); explicit choices untouched; the same MediaPlayer is paused and resumed (no decoder recreated); stronger devices unchanged. WeakClipsD64Test. S2: gfxinfo + battery over 2 min idle, on vs off |
