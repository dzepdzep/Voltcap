# VoltCap 810 hardware QA galleries (QA build qa-810-14897f7)

Label: **QA** - the isolated QA app `com.shelf.launcher.qa` (LEVEL 1), APK SHA-256 23125c6d... (= ledger qa-810-14897f7),
KONKR (BW0306N230000845, 960x640) and RP Classic (MC94516AQF091001112, 1240x1080), 2 Dec 2026. Input INJECTED / HOOKS only.

Self-contained HTML: every screenshot is embedded (JPEG q82 at the device's full pixel size; click a frame to open it alone).
Download a file and open it in a browser (GitHub does not render HTML).

| File | What |
|---|---|
| `gallery_810_affected_KONKR.html` | the 26 layouts 810 touched: 808 before / 810 after, x1.0 / x1.3 / x1.3 crowded, grader FAIL lines, Claude's notes |
| `gallery_810_affected_RPClassic.html` | the same on the RP Classic |
| `gallery_810_indirect_KONKR.html` | the 29 layouts reached only through shared components (status bar, strip, text) |
| `gallery_810_indirect_RPClassic.html` | the same on the RP Classic |
| `gallery_810_interactions.html` | Settings / Library / Pocket Quest / Live / Stacks / Spotlight strips (D-pad + swipe), first press, D488 wrap recording frames, D452-D456 |

Results and defects: branch `claude/statusbar-2`, `docs/qa-evidence/hw-20261202-14897f7/README.md`; hashes there in `GALLERIES.sha256`.
This branch holds only these files; it is not meant to be merged.
