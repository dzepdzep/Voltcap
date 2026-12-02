# Smart Artwork 812 - comparison gallery (CLOUD RENDER)

**Label: CLOUD RENDER** - Robolectric (`SmartArt812RoboTest`, `VOLTCAP_SHEET812=1`), 640 x 427 dp at mdpi, run locally on Windows
(2 Dec 2026, branch `claude/smart-art-fallback`). Not a device capture: no hardware claim is made here (HW-34 stays OPEN).
Every picture and icon is synthetic test art drawn by the test (no third-party artwork).

Left of each pair: **As designed** (the default, unchanged). Right: **Missing artwork › Automatic** (opt-in until the owner approves).

## Files
| File | What |
|---|---|
| `SMART_ART_812_GALLERY.html` | every pair side by side at full render size (one self-contained file, ~10 MB) - open in a browser |
| `sheet_<surface>.jpg` | contact sheets (half size): cinema, arctic, dash (Dashboard Now playing), hub (big tile), panels, resume, magazine, twin_showcase, details (overlay banner), saver (screen saver), tiles (Tile home), dock (Voltcap row) |
| `sheet_shapes.jpg` | the three apps in every slot shape: wide card with name, square, portrait, banner |
| `sheet_rows.jpg` | every other style layout once (focus on the cover-only game; each row shows all six entries) |
| `sheet_realcheck.jpg` | a library where every game has cover + wide + hero art: before / after must be identical |

## Library (each focused in turn on the hero surfaces)
Android game (icon only) · Emulator app (icon only) · Utility app (light icon) · Cover-only game · Game with no artwork ·
Game with real art (cover + wide + hero).

## Results (pixel diff, every 3rd pixel, As designed vs Automatic)
- Real-art library: **0 px** on Cinema, Arctic, Dashboard, Hub, Panels, Resume, Magazine, Twin showcase, Live, Channel, Spotlight,
  Tile home and the details overlay. The screen saver shows the same slides (its slow zoom runs on the wall clock, so its frames are
  compared by slide list, not pixels).
- The fallback entries change on every surface they appear on (`app/build/sheet812/report.txt` in the run).

## Render limits (not the design)
- The soft copy behind a presented cover is a 28 px decode scaled up. Robolectric draws it without smoothing, so here it looks blocky.
  The app asks for filtered scaling (FilterQuality.High). How it looks on a device is part of HW-34 (not checked here).
- Marquee names (Cinema's console line) are caught at whatever point of their slide the capture lands on.

Regenerate: `VOLTCAP_SHEET812=1 VOLTCAP_CLOUD=1 gradlew :app:testDebugUnitTest -PvoltcapCiWithoutDiscord=true --tests
com.shelf.launcher.ui.SmartArt812RoboTest`, then `python tools/qa/tools/smartart_gallery812.py app/build/sheet812 docs/qa-evidence/cloud-812-smartart`.
