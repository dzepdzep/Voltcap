# Check 6 - baseline equivalence (today's status bar, 2.0 OFF, x1.0): ca32d9a vs fdc18e5

Measured on the original device PNGs (qa-out/), the status strip (top 9 %) left out, 160 px wide. **mean** = mean absolute
difference (0-255); **changed** = share of pixels that moved by more than 24. Same layout, same fixture, same focused game.
Rough reading: mean < 3 and changed < 3 % = the same picture (glow / animation phase); larger = look at it.

| Device | Layout | mean | changed | note |
|---|---|---|---|---|
| KONKR | ARCADE | 0.0 | 0.0 % |  |
| KONKR | BAR | 0.1 | 0.2 % |  |
| KONKR | BOX | 0.0 | 0.0 % |  |
| KONKR | CASEFLOW | 0.0 | 0.0 % |  |
| KONKR | CHAN | 1.7 | 2.8 % |  |
| KONKR | CINEMA | 0.0 | 0.0 % |  |
| KONKR | CIRCUIT | 0.1 | 0.2 % |  |
| KONKR | CLASSIC | 0.0 | 0.0 % |  |
| KONKR | CUBE | 0.0 | 0.0 % |  |
| KONKR | CUSTOM | 0.2 | 0.2 % |  |
| KONKR | DASH | 0.0 | 0.0 % |  |
| KONKR | DISCS | 0.2 | 0.2 % |  |
| KONKR | FILESELECT | 0.0 | 0.0 % |  |
| KONKR | GREENCORE | 18.2 | 34.3 % |  |
| KONKR | HERO | 0.4 | 0.4 % |  |
| KONKR | LIBRARY | 0.4 | 0.5 % |  |
| KONKR | LIVE | 0.0 | 0.0 % |  |
| KONKR | MAGAZINE | 0.0 | 0.0 % |  |
| KONKR | MEMCARD | 0.2 | 0.2 % |  |
| KONKR | NIGHT | 0.0 | 0.0 % |  |
| KONKR | POCKET | 0.2 | 0.4 % |  |
| KONKR | SHOP | 0.0 | 0.0 % |  |
| KONKR | STORAGE | 0.0 | 0.0 % |  |
| KONKR | TERMINAL | 0.0 | 0.0 % |  |
| KONKR | TIMELINE | 0.0 | 0.0 % |  |
| KONKR | TV | 0.0 | 0.0 % |  |
| RP Classic | ARCADE | 0.0 | 0.0 % |  |
| RP Classic | BAR | 0.0 | 0.0 % |  |
| RP Classic | BOX | 0.0 | 0.0 % |  |
| RP Classic | CASEFLOW | 0.0 | 0.0 % |  |
| RP Classic | CHAN | 0.7 | 1.1 % |  |
| RP Classic | CINEMA | 0.0 | 0.0 % |  |
| RP Classic | CIRCUIT | 0.1 | 0.2 % |  |
| RP Classic | CLASSIC | 0.0 | 0.0 % |  |
| RP Classic | CUBE | 0.0 | 0.0 % |  |
| RP Classic | CUSTOM | 0.5 | 0.7 % |  |
| RP Classic | DASH | 0.0 | 0.0 % |  |
| RP Classic | DISCS | 0.3 | 0.3 % |  |
| RP Classic | FILESELECT | 0.0 | 0.0 % |  |
| RP Classic | GREENCORE | 20.0 | 35.5 % |  |
| RP Classic | HERO | 0.0 | 0.0 % |  |
| RP Classic | LIBRARY | 2.6 | 2.3 % |  |
| RP Classic | LIVE | 0.0 | 0.0 % |  |
| RP Classic | MAGAZINE | 0.0 | 0.0 % |  |
| RP Classic | MEMCARD | 0.1 | 0.1 % |  |
| RP Classic | NIGHT | 0.0 | 0.0 % |  |
| RP Classic | POCKET | 0.0 | 0.0 % |  |
| RP Classic | SHOP | 0.0 | 0.0 % |  |
| RP Classic | STORAGE | 0.0 | 0.0 % |  |
| RP Classic | TERMINAL | 0.0 | 0.0 % |  |
| RP Classic | TIMELINE | 0.0 | 0.0 % |  |
| RP Classic | TV | 0.0 | 0.0 % |  |

**Reading:** 50 / 52 match (mean < 3, under 3 % of pixels changed). The two above the line are **GREENCORE on both devices**: fdc18e5 took
its stills on the MENU page (a fresh process opens there), ca32d9a on the GAMES page (798, D408 - `voltcap_test_gcpage GAMES`). A
different page, not a changed look. Label: QA (qa-798-ca32d9a vs qa-796-fdc18e5).
