# Hardware QA 3 Dec 2026: stabilization 815 / 815b / 815c on the KONKR and the RP Classic

**Label: QA** (isolated QA app `com.shelf.launcher.qa`, LEVEL 1). Not production evidence.

## Setup
- **Builds** (all 0.7.1-qa, versionCode 82, signer 4d133dde; guard.js check-apk allowed each; installed with the guarded `install_apk`; pinned on `claude/qa-apk-pins`):

  | Build | APK SHA-256 | Contents |
  |---|---|---|
  | `qa-815-8abbcbc` | `e8153c33...` | cloud 815 + local 815b merged, D499 |
  | `qa-815b-6650000` | `6b0d0a53...` | + Hero tiles title edge |
  | `qa-815c-fb5b600` | `f5bce953...` | + D501 |
  | `qa-814-fb4376f` | `3f1f63e4...` | baseline, used for one comparison only |

- **Devices (USB):** KONKR `BW0306N230000845` (960x640, density 1.5) and RP Classic `MC94516AQF091001112` (1240x1080 landscape). Thor not connected.
- **Production:** Voltcap vc81 was unchanged on both devices before and after every run (read-only check). It was never launched or pressed.
- **Input labels:**
  - **INJECTED** = `adb shell input` gamepad-source keys and swipes, sent only while the QA app is in front.
  - **HOOKS** = `voltcap_test_*` intents.
  - No physical controller was used.
- **Waking and restore:** the displays were woken when they slept (owner OK). QA settings were restored through the Features snapshot.
- **Infra:** `sb2run.sh` crashed Git Bash after capture both times (exit 139, D493: PYTHON was unset). The pulled dumps were graded by hand with the same graders; the `*_*.txt` files are their output.

## Results
| Item | Device / build | Result |
|---|---|---|
| **D485** Settings search hit, then RIGHT | KONKR / 8abbcbc, HOOK + INJECTED | **PASS**: after the hit the focus is on 'As designed', on screen; RIGHT -> 'Left'; DOWN -> the next row (`frames/d485_*`, `konkr/d485_keys.txt`) |
| **D486** Settings card column, the preview's chip | KONKR / 8abbcbc, INJECTED | **PASS**: DOWN from 'Hidden' -> 'Bring in a notification' in one press; UP returns (`frames/d486_*`) |
| **D496** alignment (aligncheck, all1 x1.0 / x1.3 / crowded) | KONKR / 6650000 | **PASS** (18 graded): Classic, Hub, Bar, Live and Resume 0.0 dp; Hero tiles 0.0 / 0.7 dp (814: 2.7-5.5). Channel 1.3 / 3.3 dp = the centred grid you asked to keep, reported **DELIBERATE** (`konkr/k815b_all1_aligncheck.txt`, `frames/align_konkr_*`) |
| D496 | RP Classic / 6650000 | **PASS** (19 graded): 0-1.5 dp on every graded layout; Channel DELIBERATE (`rpc/rp815b_all1_aligncheck.txt`) |
| **D456** the battery % in the controller reveal | RP Classic / 6650000, HOOKS | **PASS**: the % stays during the reveal on Arcade and Bar at x1.0 and x1.3 (`frames/d456_rpc_*`) |
| **D491** no-art name twice | RP Classic / 6650000 | **PASS**: no duplicate left in clashcheck (812: 11) |
| **D498** Pocket Quest selected chip | RP Classic / 6650000 + fb5b600, INJECTED R2 x8 | **PASS**: x1.3 'Genesis' whole (the full name doesn't fit the chip; the game panel shows 'Sega Mega Drive / Genesis'); x1.0 the full name on two lines (`frames/d498_rpc_pq_x10_x13.jpg`). **Owner approved (3 Dec):** a short name where space is limited; it follows each console key's region (ConsoleNames.short, Batch 522) and the full name stays in the game panel |
| Status Bar 2.0, sweep, clashes, cut texts (all1) | KONKR / 6650000 | runcheck, statuscheck, clashcheck and homecut **PASS**. badgecheck: no two-badge tile (exit 3, as on 812 / 815) |
| same | RP Classic / 6650000 | runcheck PASS (86); statuscheck PASS (219). clashcheck: 1 FAIL, the Consoles deck x1.3 crowded (812: 14). homecut: 1 FAIL, Timeline's peeking end tiles (812: 8). Both are D492 grader cases, checked by eye (`frames/rpc_TIMELINE_on_x13.jpg`). Timeline's focused caption is a marquee (`slides`), whole when scrolled |
| Live / Stacks / Spotlight strips | RP Classic / 6650000 | stripgrade2 **16 / 16 PASS** |
| Settings / Library strips | RP Classic / 6650000 | **D501 found** (below). Settings swipe 'focus kept (none)' = Android touch mode, a grader expectation as on 814. Library crowded x1.3 swipe 0 px = the flake seen on 814 (INFRA) |
| **D501** (regression from 815b) | RP Classic / 6650000 -> fb5b600 | **6650000:** L2 back to 'All' left it off screen, unmoved, 0.5 s after the press (3 / 3; `rpc/libl2settle_6650000.txt`). **fb5b600:** strip812 Library L2 x22 PASS (59 PASS, the 5 FAIL are the swipe expectations above). libl2settle identical to the **814 baseline** (-119 px at 0.5 s, whole at 1.0 s: the RP's own category-switch time, also on 814). KONKR fb5b600: whole at 0.5 s, 3 / 3 |
| **D494** Pocket x1.3 crowded, the category tab | RP Classic / fb5b600 (targeted re-run, Pocket / Pocket classic / Pocket ribbon x1.0 / x1.3 / crowded) | **FAIL, still open**: Pocket crowded 'Continue playing' slides in 82 px of 243 (`rpc/d494_pocket_fb5b600_clashcheck.txt`, `frames/d494_rpc_pocket_x13c_fb5b600.jpg`). Cause: the shared strip caps every unselected chip at the strip width minus both fades. Pocket classic and ribbon: runcheck, homecut and statuscheck PASS |
| HW-41 Status Bar 2.0 stays permanent | both | no regression found in statuscheck (KONKR all1 + RP all1) |

## NOT TESTED
- The Thor and the second screen.
- Physical-controller items: the reveal on a real connect, Settings with a real pad.
- all2 on 6650000 / fb5b600. 6650000 changes only the Hero tiles / Hub title edge, and all2 passed on 8abbcbc.
- RP Classic D485 / D486. The fixes are in shared Settings code, verified on the KONKR.

## Files
- `konkr/`, `rpc/`: grader output, key logs and the D501 settle tables.
- `frames/`: chosen frames as JPG. PNG originals stay in the local `qa-out/` (not pushed).
