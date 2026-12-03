# 812 cloud gallery - CLOUD RENDER (Robolectric, KONKR size), not hardware

StatusAudit790RoboTest (`VOLTCAP_SBAUDIT=1`) at x1.0 / x1.3 / x1.3 crowded, the layouts 812 touches. Reviewed by Claude, frame by frame:

| Layout | 810 finding | What the frames show |
|---|---|---|
| Resume | D477 'All games' twice; 'Achievements' slid | one category label beside the player at every scale; 'Achievements' whole |
| Cover details | D459 chip over the title | 'All games' on its own line above 'Chrono Trigger'; nothing overlaps |
| Live tiles | D489 selected tab pushed off | 'All' whole after the long 'Super Nintendo Entertainment System' (the word before shown in the room left) |
| Library | D488 | tabs whole; the grid's captions fade at rest - owner-approved D405 behaviour, unchanged |
| Pocket classic / ribbon | D464 / D465 / D481 | footer 'No music playing' + clock whole, the date + time whole, both scales |
| Pocket camera | D487 | 'POCKET CAMERA' whole; found in this review and fixed before the build: the console line ended in '...' at x1.3 (FitText's last resort) - now 'SNES' where the official name doesn't fit (re-rendered) |
| Dashboard | D484 | 'Chrono Trigger' in Now playing at every scale |
| Bar | D445 | 'The Legend of Zelda: The Minish Cap' whole on 4 lines on the tiny tile; crowded: the % stays, the points go first (D456) |
| Memory card | D473 | the points in the header's white with its shadow |
| Hero | D469 | renders empty in this harness (known limit since 810) - the hardware re-run decides |

The long-name / narrow-screen / RP Classic cases are in PlateRule809RoboTest (every style layout x KONKR / RP Classic x 1.0 / 1.3 /
display-only 1.3: 0 cut), the strip wrap / rapid R2-L2 case in Strips812RoboTest, the Settings D-pad in SettingsFocus812RoboTest (INJECTED).
