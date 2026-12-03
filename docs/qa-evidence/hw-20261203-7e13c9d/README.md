# HW-34 Smart Artwork, 3 Dec 2026: the RP Classic (7e13c9d, then f8a54d2 with the failed-picture fix)

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence. Branch `claude/smart-art-fallback` only; not the release line.

## Setup
- **Builds:**
  - `qa-816art-7e13c9d`: APK `e223fd13...`, pinned `release-qa-7e13c9d/` (the 816 tile band + HW-34 performance tools).
  - `qa-816art-f8a54d2`: APK `50ee5fce...`, pinned `release-qa-f8a54d2/` (+ a picture that fails to load is no picture).
  - Both are 0.7.1-qa, versionCode 82, signer 4d133dde. guard.js check-apk allowed both; both were installed with the guarded `install_apk`.
- **Device:** RP Classic `MC94516AQF091001112` (USB, 1080x1240).
- **Production:** Voltcap vc81 (last update 27 Nov) was unchanged before and after every run (read-only check, `*_production_*.txt`).
- **Input:**
  - HOOKS only for the captures (layout, game, `missing_art_777`, fixture, libapp, scale, preview, snapshot).
  - The performance pass used INJECTED gamepad-source D-pad keys (`input keyevent`), never a physical controller. Each key was sent only while the QA app had the focus (checked every 5 keys).
  - The display was woken when it slept (owner OK, 3 Dec).
- **Restore:** after every run the setting was put back to As designed (as it was), the apps were removed from the library, fixture / scale / preview were turned off, and the Features snapshot was restored ("snapshot OK").

## Results
| Run | Build | What | Result |
|---|---|---|---|
| r36w | 7e13c9d | wide-cover fixture, 19 layouts x 4 games, x1.0 | **D497 check: landscape covers are kept whole.** The covers that already filled their slot stay unchanged (Arctic and the rest: 0 %). Changes only where intended: the owner-approved band in square tiles (Hero tiles 9 %, Hub 6 %, Resume 12 %, Spotlight 6 %, Twin showcase 10 %); Cinema's backdrop ring ~3 % and Dash 1.5 % (as on the KONKR); Grid 46 % on one shot = the row scrolled to a different position, not art. The grader exits 1 by its rule "real art unchanged by Automatic" (49 / 76): the band is an intended change under Automatic, so this needs the owner's **visual approval of the gallery**, not a PASS. clashcheck PASS (76) |
| r36r | 7e13c9d | real QA library, 19 layouts, report mode | **Real app icons PASS:** Obtainium / Dolphin are sharp icons on their own colour field. **Found:** cover-only games whose cover link fails stayed **black squares** on Tiles under Automatic. clashcheck PASS (76) |
| r37r | f8a54d2 | real library, Tiles / Hero tiles / Hub | **Fix confirmed:** Crazy Taxi, Daxter, Final Fantasy VII, Golden Sun now show their console plate and name (`tiles_fix_r36r_vs_r37r.jpg`: left old, right new). Hub and Hero tiles show no black tile either (`r37r_hub_hero.jpg`). clashcheck PASS (12) |
| r36p | 7e13c9d | **performance:** 7 layouts x 2 modes, 40 x RIGHT then 40 x LEFT (injected), covers fixture | See the table below |

### Performance (r36p, `r36p_perf.txt`; gfxinfo over 80 presses, dumpsys meminfo total PSS)
| Layout | Janky As designed | Janky Automatic | p90 AD / Auto | p99 AD / Auto |
|---|---|---|---|---|
| Hub | 4.97 % | 3.98 % | 42 / 40 ms | 53 / 48 ms |
| Resume | 10.36 % | 10.18 % | 53 / 57 ms | 77 / 77 ms |
| Hero tiles | 8.64 % | 8.26 % | 42 / 42 ms | 61 / 61 ms |
| Tiles | 1.25 % | 1.12 % | 38 / 44 ms | 48 / 46 ms |
| Twin showcase | 12.41 % | 13.85 % | 53 / 57 ms | 150 / 200 ms |
| Live | 12.61 % | 11.77 % | 38 / 40 ms | 85 / 85 ms |
| Library | 10.25 % | 8.81 % | 48 / 48 ms | 77 / 89 ms |

- **Scrolling:** Automatic is within run-to-run noise of As designed on every layout. Janky frames are lower on 6 of 7 layouts. Twin showcase is the slowest layout in both modes; its p95/p99 spikes (150-200 ms) appear in both modes, so they are the layout's own cost, not Smart Artwork's (cause not investigated).
- **Memory:**
  - The As designed pass ran first and the Automatic pass second, in one process, so the absolute PSS between modes is confounded by run order. The As designed pass ended at 204 MB after Library and the Automatic pass started at 203 MB.
  - Within the Automatic pass PSS stays flat (197-208 MB on six layouts). Library adds ~18-19 MB in both modes alike.
  - No growth trend from Automatic; no leak seen over 14 x 80 presses.
- **Background smoothing:** the band sits over the soft (blurred, dimmed) copy of the same cover, with a hairline rim on the band's long edges. No hard bars, no black wells (`cmp_HERO_TILES_1.jpg`, `cmp_HUB_1.jpg`, `cmp_RESUME_1.jpg`, `cmp_TWIN_SHOWCASE_3.jpg`; end-of-scroll frames `perf_end_*.jpg`).

## Files
- `r36w_hw34cmp.txt`, `r36r_hw34cmp.txt`, `r37r_hw34cmp.txt`: every graded row.
- `r36p_perf.txt`: the performance figures.
- `gallery/`: As designed | Automatic, one HTML per run, each under 25 MB.
- `cmp_*.jpg` / `cmpr_*.jpg`: chosen side-by-sides (wide / real).

## NOT TESTED
- The second screen (Thor not connected).
- A physical controller (the perf pass is injected input).
- x1.3 on the RP Classic (KONKR covered x1.3).
- 2 / 5 / 100-game categories.

## Status
- As designed stays the default.
- Automatic becomes the default only after the owner approves the band gallery (`gallery/HW34_RP_Classic_qa_7e13c9d_r36w_part1.html`, and the KONKR galleries in `hw-20261203-fd70684/`).
