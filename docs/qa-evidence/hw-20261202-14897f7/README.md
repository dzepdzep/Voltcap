# 810 hardware QA - QA build qa-810-14897f7 (branch claude/statusbar-2), 2 Dec 2026

**Label: QA** - the isolated QA app `com.shelf.launcher.qa` only (LEVEL 1). APK SHA-256 `23125c6d…`, matches the build ledger
`qa-810-14897f7` (`tools/qa/builds.json`) in full. Installed on the **KONKR** (BW0306N230000845, USB, 960x640) and the
**RP Classic** (MC94516AQF091001112, USB, 1240x1080) only. No other device (the Odin2 Portal stayed untouched), no AutoTDP,
no real clocks. Production `com.shelf.launcher` (vc81) checked read-only before and after: unchanged on both.

**Input labels.** Every key press here is INJECTED (`input keyevent` with the gamepad source) and every touch an adb swipe / tap;
settings were opened / searched with the QA HOOKS. **No physical-controller claim is made anywhere.** "Claude" lines are Claude's own
look at the screenshots, not a grader.

## Where things are
| What | Path |
|---|---|
| Suites (stills, statuscheck, clashcheck, homecut, badgecheck, popclip, long names, D252, HW-32) | `s1konkr12/`, `s2rpc12/` (RESULT.txt, grader txt / json, QaClip dumps; PNGs stay on the owner's PC, hashes in `ORIGINALS.sha256`) |
| Strips, swipes, first press, owner checks (KONKR) | `interact_konkr/` |
| The same on the RP Classic | `interact_rpc/` |
| Claude's inspection sheets (3 scales side by side) | `inspect/konkr_affected`, `konkr_indirect`, `rpc_affected`, `rpc_indirect`; crops in `inspect/` |
| Scripts used (copies of the qa-out working scripts) | `scripts/` |
| **Galleries** (self-contained HTML, every frame embedded at its full pixel size, 808 before / 810 after) | branch `claude/qa-gallery-14897f7`, folder `galleries/`: `gallery_810_affected_KONKR.html`, `..._affected_RPClassic.html`, `..._indirect_KONKR.html`, `..._indirect_RPClassic.html`, `gallery_810_interactions.html` (26-35 MB each, too big for this branch) |

## Results against the packet's "What the re-run must show"
| Finding | KONKR | RP Classic |
|---|---|---|
| D457 Hub icons | **PASS** (statuscheck; frames) | **PASS** |
| D458 Stacks tools | **PASS** | **PASS** |
| D459 Cover details chip over the title | **FAIL** x1.0 / x1.3 / crowded - 'All games' over 'Shadow Of The Colossus' (clashcheck + Claude) | **FAIL** x1.0 - 'Game Boy' over 'Tetris'; x1.3 OK |
| D462 Live / Spotlight '+N' | **PASS** - no '+N' anywhere (24 / 24 dump checks over R2 x8 / L2 x8 at three scales) | **FAIL - D489:** no '+N' (153 dumps), but Live tiles park the previous tab at the left: after R2 x8 'Nintendo Entertainment System' fills the strip and the selected 'PlayStation' shows 89 px (x1.0) / 3 px (x1.3, crowded) over PlayStation tiles. Spotlight PASS |
| D467 Resume | **FAIL (new regression D477)** - the category name drawn twice ('All gamesAll games'); clashcheck misses it (D478) | **FAIL** - 'Game Boy' over 'Game Boy' at x1.3; 'Achievements' 152 of 168 px (clashcheck) |
| D475 / D472 / D466 strips | **PASS** - Settings RIGHT x14 / LEFT x14 one tab per press, focused tab whole every press; Select-open first RIGHT moves (4 / 4); swipe moves the strip (x1.0 901 px, x1.3 868 px); Library R2 / L2 x22 and Pocket Quest x8 whole every press; no '+N' | **PASS** with exceptions - Settings RIGHT / LEFT x14 whole every press; Select-open first press 4 / 4; swipe x1.0 1169 px and back, x1.3 1114 px; Library R2 / L2 x22 whole except the wrap (**D488**, ~720 ms with no tab selected); Pocket Quest no '+N' but the x1.3 chip slides (D466) |
| D463 duplicate names (CHAN, CHAN_bar, HUB, LIVE, TWIN_SHOWCASE, MAGAZINE) | **PASS** (clashcheck `no duplicate`; frames) | **PASS** |
| D451 Dashboard no-art names | **PASS** except the x1.3 'Now playing' card with no title (D484, also on 808) | **PASS** |
| D469 Hero | PARTLY - KONKR x1.3 side-list 'Super Mar' clipped by its parent with no slide (Claude) | **PASS** - the big title is back |
| D464 Pocket classic | PARTLY - text readable; footer 'No music playin' cut by the clock (D481) | PARTLY - 'Achievements' 140 of 145 px at x1.0 (clashcheck); D481 |
| D465 Pocket ribbon | PARTLY - date 189 of 195 px at x1.3 | PARTLY - date 252 of 259 px, top-right clock cut at x1.3 |
| D466 Pocket Quest | **PASS** (strip test) | **FAIL** x1.3 - the selected 'Game Boy' chip slides in 134 px (x1.3) / 82 px (crowded) |
| D445 tiny no-art plates | **PASS** (homecut every suite) | **FAIL** core - Bar 'The Legend Of Zelda Ocarina Of Time' 101 of 388 px ('The Leger', `inspect/D445_rpc_BAR_x13_zelda.png`) |
| D460 Airy / D461 Discs / D468 Circuit / D470 Night / D471 Timeline | **PASS** (Timeline: 'Never played' slides in 118 of 129 px at x1.3 - clashcheck) | **PASS** (Timeline caption slides at x1.3) |
| D473 contrast on light bars | **PASS** Airy / Twin desk / Magazine / Box; **FAIL** Memory card crowded (orange score on grey) | **FAIL** Memory card x1.0 / x1.3 |
| D448 Storage 'Save sync' | **PASS** (long271 batch 1 + 2) | not in the packet |
| D452 preview = home | **FAIL** - preview puts the name right, Classic home left (`interact_konkr/oc810_konkr/al_*`) | NOT TESTED (KONKR answers it) |
| D453 search 'Alignment' | **PASS** | - |
| D454 accent-chip focus ring | **PASS** | - |
| D455 RIGHT stays in a chip row | **FAIL** - RIGHT leaves the Status bar 2.0 card for the other column | - |
| D456 battery % outlasts the points | crowded bar drops the RA score before the battery % (D480 - owner to confirm) | **PARTLY** - short bar keeps the % (PASS); the whole-bar reveal still drops the % first (Arcade x1.0, Bar x1.3 show '3508' without %; Arcade x1.3 neither) |
| HW-32 name alignment across a restart (HOOKS) | **PASS** after the grader fix D476 (the dump writes typed values `s:CENTER`) | - |
| D252 first D-pad press after a touch (INJECTED) | **PASS** | - |
| Popup gate x1.3 (popclip, 53 layouts) | (KONKR not re-run: popups unchanged since 808) | **PASS** batches 1-6 |
| Badges (badgecheck) | NOT TESTED - no tile with two badges in this library | NOT TESTED (same) |
| Status Bar 2.0 cluster fit (statuscheck) | **PASS** every suite | **PASS** every suite |

**Pocket screens readable (owner question).** 810 keeps Pocket text the same size at x1.3 (it follows the pocket screen, not the
text-size setting). Claude: readable on both devices at every scale; the remaining cuts are D464 / D465 / D466 / D481 above.

## Found in this run (tools/qa/defects.json)
D476 hw32 grader compared the type prefix (fixed + selftest) · D477 Resume category name drawn twice (regression) · D478 clashcheck
misses identical texts touching · D479 Cards clashcheck false positive (fanned cards) · D480 crowded bar drops the score (D456
design) · D481 Pocket footer 'No music playin' · D482 Settings opened by hook has no focus (QA-only) · D483 TV room art with
trademark-like characters · D484 Dashboard x1.3 Now playing no title (pre-existing) · D485 search pick leaves focus on the
off-screen back arrow · D486 Extras DOWN from 'Hidden' jumps to the search box · D487 RP Classic Camera header 'POCKET CAMNo.001'
(no grader sees it) · **D488** Library wrap: ~720 ms with no tab selected and the old panel for 433 ms (screen recording) · **D489** Live strip hides the selected tab after a long previous name.

## RP Classic interaction (strips, swipe, first press, Live / Stacks / Spotlight, D456 reveal)
Everything INJECTED (gamepad-source keys, adb swipes) or HOOKS; `interact_rpc/`. Run 19:07-19:25 (18 min, five sub-suites - over the
15-minute guide; the two follow-up checks below added 5 min), then restored.
| Check | Result |
|---|---|
| Settings strip RIGHT x14 / LEFT x14, R1 / L1 x3 (x1.0, x1.3) | **PASS** - one tab per press, the focused tab whole every press, no '+N' (`strip_rpc/grade.txt`) |
| Settings opened with Select, first press (x1.0, x1.3, twice each) | **PASS 4 / 4** - focus on Home, RIGHT -> Game look -> Theme |
| Settings touch swipe | x1.0 **PASS** (1169 px, back within 23 px); x1.3 swipe **PASS** (1114 px); x1.3 swipe back **INFRA** - started at x 248, the strip starts at 252 |
| Settings opened by the test hook at x1.3 | no focused tab at the start (D482, QA hook only - Select-open is fine) |
| Library R2 / L2 x22 (x1.0, x1.3, crowded) | **PASS** except the wrap: **D488** - re-check 3 / 3 and a 6 s recording (`wrap_rpc2/wrap810.mp4`, `wrap_frames*.jpg`) |
| Library swipe | x1.0 / x1.3 **PASS** (strip moved up to 1122 px); crowded NOT TESTED (the strip kept the previous swipe's scroll, so the start dump had no selected tab to aim at - the next R2 brought it back) |
| Pocket Quest R2 / L2 x8 | no '+N', a whole chip every press; selected chip at x1.3 slides (D466, clashcheck) |
| Live / Stacks / Spotlight R2 / L2 x8 | no '+N' in 153 dumps; Stacks + Spotlight **PASS** (frames); Live **FAIL D489** (`strip_rpc_c/sheet_LIVE.jpg`) |
| D456 reveal (Arcade, Bar; x1.0, x1.3) | short bar **PASS**; reveal **FAIL** (see the table) - `d456_rpc/sheet.jpg` |

## Not tested
Physical controller (every item above is INJECTED); Thor / Flip 2 / Odin (not in this session); badges (no tile with two badges);
the KONKR popup gate (unchanged since 808, not repeated).

## Restore
Both devices: ownerprep restore (layout, scale, status hooks back), `qa_nolaunch` removed, QA app in front; production untouched.
