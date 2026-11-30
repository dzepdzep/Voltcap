# Status Bar 2.0 — audit, architecture, first prototypes (790)

Branch `claude/statusbar-2` (from PR #24's head b6fb9b5c). **Preview only:** `Features.statusV2` ("Status bar 2.0 (preview)" in
Appearance › Status bar) is **off by default**, so nothing changes for anyone until they switch it on. Production v0.7.0 is untouched.
All pictures are **CLOUD RENDERS** (Robolectric, KONKR-size 640 x 427 dp, x1.0 and x1.3). They are not hardware evidence.

## 1. Audit of the current bar (measured, `StatusAudit790RoboTest`, all 53 layouts)

How it works today: one shared `StatusBar` row (HomeChrome.kt) across the top. Each layout changes only its *dress* (StatusLooks.kt:
the backing, ink, font, separators). LauncherScreen then starts every style home at a fixed `max(46 dp, bar + 4 dp)`.

| Finding | Measured |
|---|---|
| Layouts showing Voltcap's bar | 46 of 53 (7 draw their own header: Channel, Spotlight's own top, Hero tiles, Twin showcase, the three Pocket layouts) |
| Reserved band on every style home | **46 dp at x1.0 and x1.3**, the full screen width (11 % of a 427 dp screen) |
| What the bar itself needs | 28 – 40 dp high; the cluster is 180 – 290 dp wide at x1.0, which is 30 – 45 % of the width |
| Band beyond the bar | 6 – 16 dp of empty band under the bar (mean 10.5 dp), plus everything left of the cluster |
| Crowded (x1.3, 2 pads, 3 notifications, trophy, 12345 points) | 386 – 480 dp wide (60 – 75 % of the width) |
| Collisions today | 0 overlaps between the bar's words and the layout's words. The 46 dp band is what keeps them apart, and that band is the cost. |
| Same treatment everywhere | Looks: NONE 13, SHADE 7, CAPSULE 6, LABEL 6, SEGMENTS 5, TOOLBAR 3, LCD 3, UNDERLINE 1, FACET 1, NONE/left 1. Every one is the same row in the same place. |
| Repeated outlined pills | SEGMENTS (Live, Bar, Storage, Camera, Terminal) puts each group in its own outlined box, so 4 – 5 pills sit in a row. CAPSULE does the same on 6 more layouts. |
| Duplicates | Clock and avatar duplicates are already guarded (`OwnClock`, `OwnProfile`, `TileSwitch.hideBarAvatar`). None found. |
| Unrelated controls | The search icon is the only control. There is no sort or anything else unrelated. |

Hardcoded top margins tied to the bar (LauncherScreen.kt):
- style homes: `max(46 dp, bar + 4 dp)` (top padding and Cinema / Arctic `statusInset`);
- TV room: `max(46, bar + 4)` (padding and room bleed);
- Grid: `max(46, bar + 4)`;
- corner visualizers: `max(48, bar + 6)`;
- corner shortcuts: `max(44, bar + 6)`;
- the bottom-dock shortcut band: `max(30, bar + 6)`;
- `styleTopFree` 56 / 12 dp.

## 2. Architecture

Three placements, chosen **per layout** (`HomeLayout.statusPlacement2()`), plus BAND, which is today's bar:

- **INTEGRATED**: the pieces join the layout's own header line.
  - The header publishes its line (`Modifier.statusHeaderLine()`) and the cluster sits on it (a measured offset, no constant).
  - The header ends where the cluster starts (`clearOfStatus()`).
  - If that would leave the header narrower than a readable width, it starts just under the cluster instead (`besideStatus(available, minWidth)`, rule 11).
  - The layout's own material stays: label, facet, tabs.
- **FLOATING**: a small cluster in the corner over the art.
  - There is no band. A soft shade sits behind the cluster only (`statusFloatShade`): dark under light type, pale under dark type, gone at its edges.
  - The layout and its art start at the top.
- **CONTEXTUAL**: the essentials only. That means time, battery, your picture, and anything waiting (notifications, the last game's trophy), plus Wi-Fi only when it is off.
  - Search, controllers and RA points live in the R1 panel.
  - When something changes (a controller connects, a notification arrives) the whole cluster shows for 4 s, then settles.

Shared rules:
- **Measured space.** LauncherScreen measures the cluster (`onCluster` bounds) into `LocalStatusLane(placement, side, width, height)`, and layouts use that instead of `max(46 dp, …)`.
  - A 2.0 layout starts at 12 dp.
  - x1.3 type and a crowded bar move only the header next to them, by exactly what they take.
- **A header that keeps its width** (`statusHeaderLine(keepWidth = true)`, e.g. Bar's category tab): the cluster gets the room right of it and compacts with its existing levels (StatusFit), so it never lies over the tab.
- **Follow layout / Always / Minimal** are reused unchanged.
  - Follow uses the layout's placement and content.
  - Always shows every piece in the layout's placement.
  - Minimal shows clock + battery.
- **The avatar** stays in the cluster's end corner, once (the existing guards are untouched).
- **Performance.** Nothing new animates. The peek is a single 4 s state change. The lane and header line are layout reads (onGloballyPositioned), written only when they change.
- **BAND** (preview off, or a layout not designed yet) is byte-for-byte today's path. `StatusBar2Preview790Test` locks the default and the mapping.

## 3. First prototypes: one representative set per family

| Family (owner's direction) | Layouts | Placement | What changes |
|---|---|---|---|
| Classic: cleaner | Classic | FLOATING | No full-width shade, just the cluster's soft local shade |
| Cinema / Hero / Spotlight: subtle floating | Hero, Spotlight (when it shows Voltcap's bar), Cinema | FLOATING | Content and art start at 12 dp (Cinema's title rises by the same) |
| Arcade / Case flow: minimal | Arcade, Case flow | CONTEXTUAL | Essentials only. Arcade's LED readout hangs over the room; the room starts just under it, so its sign keeps its whole width |
| Night / Bar: don't disturb their titles | Night (left), Bar | CONTEXTUAL | Night: essentials in its left corner. Bar: on its category tab's line, compacting before it would touch the tab |
| Cube: no fragmented blocks | Cube | INTEGRATED | One facet panel hanging from the corner (676i), the library panel directly under it, no band |
| Physical media | Cardboard box, Storage boxes, Memory card | INTEGRATED | Box: the taped label on the box's rim. Storage: its tabs on the box-name line, and the name frame ends where they start (or goes under them at x1.3 / crowded). Memory card: the status line over the game's name |
| Channel / Pocket: native | Channel, Pocket x3 | (own header, unchanged) | They already draw their own header with a clock. Next: battery and alerts in it |

**Checks (CI, every push):**
- `StatusAudit790RoboTest` (v2 pass) covers the 12 designed layouts at x1.0 and x1.3, plain and crowded.
  - It asserts that no status piece overlaps the layout's words and nothing leaves the screen.
  - Night's 120 sp, 9 %-alpha category word is a background decoration and is the one named exception.
- `StatusBar2Preview790Test` locks: off by default, BAND unchanged, the designed-layout map, and no band outside BAND.
- Result: **0 collisions, 0 pieces off screen**.

## 4. Not done yet (waiting for the owner's direction)
- The other 41 layouts (after approval of these directions).
- A per-layout placement override and a live preview in Settings. Today's per-layout tools still apply: Edit Home moves / resizes / hides the status part.
- Channel / Pocket native-header additions.
- Theme variants beyond the default theme. The renders use a bright-sky-to-dark synthetic artwork backdrop to test contrast.
- Hardware: KONKR, RP Classic, Flip 2, Odin, Thor and dual screen at x1.0 / x1.3. These are queued, not run (cloud renders only).
