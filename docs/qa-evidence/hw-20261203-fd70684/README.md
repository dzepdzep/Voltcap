# HW-34 Smart Artwork, 3 Dec 2026: As designed vs Automatic on the KONKR (fd70684, then 5c74711 with the D497 fix)

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence. Branch `claude/smart-art-fallback` only; not the release line.

## Setup
- **Builds:**
  - `qa-812art-fd70684`: APK `7fecd147...`, pinned `release-qa-fd70684/`.
  - `qa-815art-5c74711`: APK `49f7909a...`, pinned `release-qa-5c74711/`.
  - Both are 0.7.1-qa, versionCode 82, signer 4d133dde. guard.js check-apk allowed both; both were installed with the guarded `install_apk`.
- **Device:** KONKR `BW0306N230000845` (USB, 960x640, density 1.5).
  - The RP Classic stayed on the stabilization build for its own checks, so HW-34 on the RP Classic is NOT TESTED.
- **Production:** Voltcap vc81 was unchanged before and after every run (read-only check).
- **Input:** HOOKS only (`voltcap_test_*` intents: layout, game, pref `missing_art_777`, fixture, libapp, scale, preview, snapshot). The display was woken when it slept (owner OK, 3 Dec).
- **Restore:** after each run, the setting was put back (AS_DESIGNED, as it was), both apps removed from the library, fixture and scale off, preview off, and the Features snapshot restored (log line "snapshot OK").
- **Tools:**
  - `tools/qa/device/hw34.sh` + `tools/qa/tools/hw34run.sh` capture.
  - `tools/qa/tools/hw34cmp.py` grades the share of pixels changed below the status band, and runs clashcheck on the Automatic dumps.
  - `*_hw34cmp.txt` holds every row.
  - Galleries are in `gallery/`, one HTML per run, about 5 MB each.
- **Scope:** 19 layouts (Classic, Tiles, Grid, Hero, Hero tiles, Cinema, Arctic, Dashboard, Hub, Panels, Resume, Magazine, Twin showcase, Live, Channel, Spotlight, Side, Timeline, Library) x 4 games:
  - Dolphin and Obtainium (installed apps, added to the QA library with HOOKS).
  - Mario Kart 64 (cover only).
  - Okami (no art).

## Results
| Run | Build | Art | Scale | Result |
|---|---|---|---|---|
| k34a | fd70684 | covers (13 QA covers) | x1.0 | Automatic changes the art-less and cover-only tiles on every layout that has them, as designed; Grid, and Classic's apps, unchanged. clashcheck PASS (76 dumps) |
| k34h | fd70684 | covers | x1.0 | Hero: Dolphin / Obtainium differ 55-59 %. **Fixture artefact:** the Hero backdrop reads the fixture's art (none for the apps), while the home's background layer reads the library's real art. Automatic's app colour field covers what As designed lets show through. Same model in both modes (HeroCarousel.kt), so not a real-art change |
| k34r | fd70684 | real (QA library) | x1.0 | Only art-less and cover-only tiles change (the QA library's covers are QA placeholders); clashcheck PASS (76) |
| k34w | fd70684 | wide (every game 16:9) | x1.0 | 12 layouts unchanged (48 PASS). **7 FAIL - D497:** Arctic, Cinema, Hero tiles, Hub, Resume, Spot, Twin showcase shrink a 16:9 cover into a framed box |
| k35w | **5c74711** | wide | x1.0 | **D497 fixed in wide slots:** Arctic unchanged; Cinema 2.3-2.7 % (its backdrop ring, slow zoom timing); 12 others PASS. Library 5-25 %: a different scroll position of the grid, not art (PASS on k34w). **Owner decision:** Resume, Hub, Hero tiles, Spot and Twin showcase still show the 16:9 cover whole in their small square / portrait tiles. That is 812-art's rule: whole when a crop would cut more than 16 %. It now also catches landscape covers |
| k35c | 5c74711 | covers | x1.3 | 68 CHANGED / 8 same, as at x1.0. clashcheck: only Timeline's 'Never played' slide (D490, the same on the release line) |

## Owner decisions open
1. **Landscape covers in small square / portrait tiles (Resume, Hub, Hero tiles, Spotlight, Twin showcase):**
   - Keep "whole over its soft copy", or crop as As designed? `gallery/k35w_wide_x10`.
2. **Automatic as the default:** not before the owner approves the side-by-side galleries. As designed stays the default.

## NOT TESTED
- RP Classic HW-34.
- Thor.
- Performance on rapid selection (gfxinfo / meminfo) and long scrolling.
- Second screen.
- Physical controller.
