# Owner visual review of the 808 gallery: reproduced and classified (2 Dec 2026)

**Label: QA** (QA build `qa-808-8baf13a`). Claude checked each finding in the 808 frames and QaClip dumps:
- `qa-out/s1konkr11` is the KONKR (960x640);
- `qa-out/s2rpc11` is the RP Classic (1240x1080);
- each was checked at x1.0, x1.3 and x1.3 crowded.

Each sheet here holds one layout on both devices at all three scales.

Classes:
- **GENUINE:** an app defect, to be fixed.
- **MARQUEE:** a scrolling name, existing intended behaviour.
- **GRADER:** a false positive in the QA tools.

| ID | Layout | Class | What | Sheet |
|---|---|---|---|---|
| D457 | Hub | GENUINE | The 2.0 cluster sits over the Hub's own top icons (KONKR, all scales) | HUB.jpg |
| D458 | Stacks | GENUINE | The cluster covers the right end of the shortcut toolbar | STACKS.jpg |
| D459 | Cover Details | GENUINE | The "All games" chip is drawn over the title at every scale | COVERDETAILS.jpg |
| D460 | Airy | GENUINE | At x1.3 the preview panel covers the title's end ("Colossu") | AIRY.jpg |
| D461 | Disc Station | GENUINE | RP Classic x1.3: Play collapses to a narrow pill | DISCS.jpg |
| D462 | Live Tiles | GENUINE | RP Classic x1.3: the "+3 >" counter sits over the "Game Boy" tab | LIVE.jpg |
| D463 | Twin Showcase, Live (KONKR), Channel, Hub | GENUINE, shared | Duplicate titles: the plate name plus a caption, or the title drawn twice. Same in two captures, so not transient | TWIN_SHOWCASE / LIVE / CHAN / HUB |
| D464 | Pocket Classic | GENUINE | x1.3: real overflow (Achievements 159>121, clock 97>77, date, title 443>250, ...). Calendar cells 38>36. Panel drawn at 0.71 scale | POCKET_CLASSIC.jpg |
| D465 | Pocket Ribbon | GENUINE | x1.3: marquees in boxes far too small, also cut vertically. The clock reads "11" | POCKET_RIBBON.jpg |
| D466 | Pocket Quest | GENUINE | Category chips 22 px wide: "G" (RP Classic x1.3), a bar or icon only when crowded, "Game Boy" on 2 lines at x1.0. Also has +N counters | POCKET.jpg |
| D467 | Resume | GENUINE | x1.3: "Achieveme". The "All games" title floats over the tiles | RESUME.jpg |
| D468 | Circuit | GENUINE | KONKR x1.3: SETTINGS / DETAILS cramped, cut to "SETTINC" | CIRCUIT.jpg |
| D469 | Hero | GENUINE | KONKR side list uses an ellipsis (rule 11). RP Classic: the big title is missing in the right panel | HERO.jpg |
| D470 | Night | GENUINE | "SNES" badge is a 62 px marquee box (reads "SNI"). KONKR x1.3 preview name cut at the left | NIGHT.jpg |
| D471 | Timeline | GENUINE (room) | Header 73 px for 396 px of text. RP Classic category 93 px for 246. Marquees, but unreadable | TIMELINE.jpg |
| D472 / D410 | Library | GENUINE + GRADER | x1.0 strip shows only "All" and "+20" with empty room: tabs under the cluster are hidden, not laid out in the space left. statuscheck counted those hidden tabs and the off-screen captions | LIBRARY_top_konkr_x10_x13.jpg |
| D473 | Light bars | GENUINE | Crowded trophy count is pale on cream (Airy, Twin Desk, Magazine, Cardboard Box). Score is low-contrast on Memory Card | CONTRAST_crowded.jpg |
| D411 | Night | GRADER | Watermark approved by the owner. statuscheck must accept it | NIGHT.jpg |
| - | Hero, Cinema (RP Classic) | MARQUEE | Console names scroll (needW 772 > 539 and 901 > 511). Intended | HERO / CINEMA |
| - | Terminal | MARQUEE | Header path, "Directory of", selected row. Intended | TERMINAL.jpg |
| - | Night list, Timeline "Never played" | MARQUEE | Intended | NIGHT / TIMELINE |
| D445 | Bar (RP Classic) | GENUINE (open) | "WWE SmackDown" plate is one line, clipped | ../frames/D445_rpc_BAR_on_x13_WWE_plate.jpg |

Themed bars stay as the owner decided: Memory Card, Cardboard Box, Twin Desk, Magazine.

Do not redesign unaffected layouts.
