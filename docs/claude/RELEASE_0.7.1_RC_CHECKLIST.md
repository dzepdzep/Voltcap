# Voltcap 0.7.1 - final release-candidate checklist (3 Dec 2026; NOTHING merged, tagged or published - owner approval for every step)

Supersedes the open-items table in `RELEASE_0.7.1_PLAN.md` section 1 (its build / merge / publish steps, sections 4-6, still apply).

## The candidate
| | |
|---|---|
| Code | `claude/statusbar-2` (PR #26, draft, on top of PR #24) at the 815c stabilization: app code of `fb5b6006`; `bac9d0ac` / `6bcb8760` add only evidence and test-file CRLF tolerance (D502) |
| QA build | `qa-815c-fb5b600` - APK SHA-256 `f5bce953...`, pinned `claude/qa-apk-pins` / `release-qa-fb5b600/` (rollback: `release-qa-6650000/` 815b, `release-qa-fb4376f/` 814) |
| Version | `0.7.1` / versionCode 82 (`app/build.gradle.kts`) |
| Scope | PR #24 (polish since 0.7.0) + PR #26 (Status Bar 2.0 as the only status bar + stabilization 808-815c). **Not in:** PR #25 AutoTDP, Smart Artwork (`claude/smart-art-fallback`), native runtimes, PXPlay, pixel font, GB geometry |
| Notes | `docs/claude/RELEASE_0.7.1_NOTES.md` (updated for 808-815c) |

## Gate (each must be DONE or have an owner decision before the merge)
| # | Item | State (3 Dec) | Evidence / next |
|---|---|---|---|
| G1 | CI verify (full unit suite on 2 Linux images) on the candidate commit | **see the last line of this file** | `6bcb8760` run 47160413961 (`bac9d0ac`'s run 47156961252 was cancelled by that push); `6650000e` (all fixes but D501) green |
| G2 | Stabilization defects D445-D501 | **DONE on hardware** apart from the rows below - reconciled in `tools/qa/defects.json` (`recon_816`) | 808-815c evidence: `docs/qa-evidence/hw-20261202-*`, `hw-20261203-529913e`, `hw-20261203-815b` |
| G3 | D494 Pocket 'Continue playing' at x1.3 crowded | **OPEN - OWNER DECISION** (re-run on fb5b600: text slides, 82 px of 243; nothing cut, rule 11 met by the slide) | proposed Pocket-only opt-in for whole-width chips is not implemented. Recommendation for a fast release: ship 0.7.1 with the slide (only x1.3 + crowded bar), fix in 0.7.2 |
| G4 | Owner glances (look, not grading) | **OWNER** | D498 short name 'Genesis' at x1.3 (`hw-20261203-815b/frames/d498_rpc_pq_x10_x13.jpg`); D480 crowded bar drops points before % (approved behaviour - confirm the look); D481 Pocket footer, D484 Dashboard Now playing x1.3 (frames in the 815b run) |
| G5 | Physical controller (R1) | **OWNER** | D252 first press after touch; Settings: search pick (D485), ▼ from 'Hidden' (D486), ▶ at a chip row's end (D455); status bar reveal hotkey (HW-41) - all PASS with INJECTED keys only |
| G6 | Thor (R3: cold start + top screen) | **OWNER DECISION** | the Thor has not been with the owner since 17 Nov; second-screen / start-up / manifest code unchanged since 0.7.0 - release without it only by an explicit owner decision |
| G7 | D483 TV room art (shipped since update 144 / 0.7.0) | **OWNER DECISION** | owner repaints in ChatGPT (`docs/qa-evidence/d483/README.md` - geometry to keep); options: ship 0.7.1 as 0.7.0 did and replace in 0.7.2, or block on the new art |
| G8 | Open, not release-blocking | documented | D444 slide-at-rest triage, D492 grader false positives, D493 Windows py launcher (workaround), D497 (Smart Artwork only) |
| G9 | Release build on the owner's PC (R4) | after the merges | PLAN section 5: R8 + Discord SDK, release signer = v0.7.0's (88ce4b67...), secret scan with real values, `freeze_rc.py 0.7.1 rc1` |
| G10 | Install over 0.7.0 + smoke test (R5, LEVEL 3) | owner's explicit approval of that step | PLAN section 5 step 7 |
| G11 | Merge PR #26 -> PR #24 -> main (merge commits), then publish | owner's explicit approval | PLAN sections 4 and 6 |

## Not repeated (passed, unchanged since)
prefs806 migration, Fill 6 / 6, HW-30 pages, popup gate 53 / 53, D439 cold start, G1-G4 gallery items, long271 (D448), the 806 R0 checks,
814 Classic alignment, 815b Hub / Bar / Hero tiles alignment, 815c D501.

## CI on the candidate
(updated by the cloud session when run 47160413961 on `6bcb8760` finishes)

## Fastest path to the release (owner)
1. Decide G3 (ship with the slide), G6 (release without the Thor), G7 (ship the 0.7.0 TV room art, replace in 0.7.2).
2. Glance G4 and press the G5 keys once on a pad (about 10 minutes).
3. Approve the merges (G11), build the release on the PC (G9), approve the install over 0.7.0 (G10), then publish.
