# Status Bar 2.0 — audit, architecture, first prototypes (790)

> **806 (1 Dec 2026, owner): Status Bar 2.0 is no longer a preview - it replaces the original status bar in v0.7.1.** The preview switch and
> the old band are gone; see `docs/claude/STATUS_BAR_2_REPLACEMENT_806.md`. Notes below that say "preview" / "off by default" are history.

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

---

# 791: every layout, refinements, customisation (owner review of the 790 gallery, 30 Nov)

The owner approved Integrated / Floating / Contextual as the general directions, with individual attention per layout. Their notes and
what was done:
- **Arcade:** the themed LED readout is kept.
- **Bar:** the separate pills are now one smoked capsule.
- **Cardboard box:** the taped paper label became a marking printed on the carton (its own ink, a printed rule, no tape).
- **Case flow:** kept, now validated with real art.
- **Cinema:** stays floating.
- **Classic, Hero:** re-rendered fully populated.
- **Cube:** kept.
- **Memory card:** the grey type (invisible over art today) became the header's outlined white.
- **Night:** stays left.
- **Storage:** kept.
- **Spotlight:** previews added, both with its own top and with Voltcap's bar.

## Placement per layout (`HomeLayout.statusPlacement2()`, every one chosen from the populated renders)
| Layout | 2.0 | How it sits / why |
|---|---|---|
| Voltcap row (Classic) | Floating | Its games are at the bottom, so there is no top band to give back. The full-width shade is gone. |
| Tile home, Hero carousel | Floating | Art-led: a quiet corner over the picture. |
| Grid, TV room | Floating | Covers fill the top: content starts just under the measured cluster instead of a 46 dp band. |
| Dashboard | Integrated, starts under | Its "Now playing" card can't move aside. |
| Live tiles | Integrated, starts under | Narrowed, its gliding category strip cut words (rule 11). It keeps full width under the capsule instead. Pills unified into one capsule. |
| Side menu, Game shelf, Console hub, Resume, Case stacks, Console stack, Card binder, Twin icons, Record crate | Integrated | Their header / panel sits left or below: the pieces take the free top-right of their header line, in each layout's own look. |
| Layout Studio | Floating, starts under | Your own layouts put anything top-right (its big title did at x1.3): it starts under the cluster. |
| Cross menu, Hero tiles, Twin showcase, Orbit, Airy, Blades, Bubbles, Panels, Arctic, Coverflow details, Artwork library | Floating | Art-led or open space at the top. Bubbles' name pill keeps its room; a crowded bar compacts beside it. |
| Spotlight | Floating (own top by default) | Its Home menu draws its own top row (unchanged). With Voltcap's bar on, a floating corner. |
| Icon bar | Contextual | On its category tab's line; the tab keeps its width, a crowded cluster compacts. One unified capsule. |
| Arcade cabinets | Contextual | The themed LED readout hangs over the room; the room starts just under it. The sign keeps its whole width. |
| Case flow | Contextual | Essentials only over the cases. |
| Night menu | Contextual (left) | Its left corner. The giant category word is a 9 %-alpha decoration behind it. |
| Circuit board | Integrated | One clock: the bar's chip readout takes the board's clock LCD place on its category line. Today both showed a clock. |
| Library panel | Integrated | Its tab strip shares the line and ends where the pieces start. |
| Timeline | Integrated | The order button ("Last played") sits just left of the status line. |
| Disc station, Game magazine, Rental shop | Integrated / Floating, starts under | Their "Now selected" panel, spread and neon sign can't move aside. |
| Twin desk | Integrated | Printed on its paper (its own dark ink). |
| Green Core | Integrated | Its glass capsule beside the "GREEN CORE" title. |
| File select | Integrated | The capsule joins the "SELECT FILE" title line; category / page end before it. |
| Pocket camera, Terminal | Integrated | One status line of the screen itself (LCD / terminal line, not a pill per group). The terminal's title bar ends where it starts. |
| Cube menu | Integrated | The facet hangs over the library panel. |
| Memory card | Integrated | Over the game's name; the card name keeps its room. |
| Cardboard box | Integrated | Printed on the carton. |
| Storage boxes | Integrated | Tabs on the box-name line, or under it when the name would get too narrow. |
| Channel grid, Pocket Quest / classic / ribbon | Own header | No Voltcap bar. While the preview is on: battery (Channel: icon + level before the clock) and waiting notifications (Channel: a count on its bell button; Pocket: a pixel envelope and the count in their status lines). |

## Behaviour
- **Room:**
  - measured from the cluster's bounds (`LocalStatusLane`: width, height, contentTop / reach);
  - `statusStartsBelow()` for layouts whose top can't move aside;
  - `clearOfStatus`, `besideStatus`, `belowStatus`, `statusHeaderLine(keepWidth, align)` for the rest.
- **Crowding degrades gracefully:**
  - the cluster never takes more than 58 % of the bar;
  - it never lies over a header that keeps its width;
  - it compacts with its existing StatusFit levels: separators, %, search / controllers, Wi-Fi, points.
- **No sudden shifts:**
  - the cluster grows / shrinks over 240 ms from its screen-side edge (SmoothCluster);
  - a header beside it eases its room in the layout phase (no recomposition per frame; the first measurement snaps, so nothing slides in when a home appears);
  - animations off: both instant;
  - category changes don't touch it (rule 14).
- **Contrast:**
  - floating / contextual clusters get a soft local shade (dark under light type, pale under dark type) instead of a full-width band;
  - layouts with their own material keep it.
- **Contextual reveal:**
  - when controllers / notifications / a trophy change, the whole cluster shows for `Features.statusV2Reveal` seconds (default 4; 2 / 4 / 6 / 10 or Never);
  - manual reveal: the hotkey action **"Show the whole status bar"**, unbound by default.
  - Why a hotkey: every home button already has a job (Select menu, Select+X hotkeys, L3 quick-jump, R3 controls card, Start options, L1 / R1 panels), so an unbound action you assign is the only conflict-free option.

## Customisation (Appearance › Status bar, while the preview is on)
- Follow layout / Always / Minimal: unchanged.
- **Placement here:**
  - "Layout's design" or the placements the layout allows (Integrated / Floating / Contextual; Classic, Tiles and Hero have no header, so Floating / Contextual);
  - stored per layout in `Features.statusV2Over`;
  - "Use every layout's design" clears them all.
- **Contextual: show everything for:** Never / 2 / 4 / 6 / 10 s.
- **Live preview:**
  - the real StatusBar, dressed and placed for the layout you're on, over a picture with a stand-in header;
  - "Bring in a notification" / "Connect a controller" / "Clear" demonstrate the reveal and the crowded bar;
  - every control is a Chip (D-pad / A and touch).
- All of it is behind the preview switch (off by default). Preferences live in `voltcap_features` (backed up).

## Today's bar problems found by the populated renders
These are fixed in 2.0; today's bar is untouched while the preview is off.
Verified on the renders with the style homes' own back layer (a first baseline without that layer wrongly suggested Airy and Memory card
were unreadable too - corrected).
- **Twin desk:** its dark instrument ink sits over the art above its paper panels; only "1234 P" reads.
  - 2.0: a slip of the desk's paper behind it.
- **Circuit board:** shows two clocks and two batteries with the bar on.
  - 2.0: one, on the board's own line.
- **Memory card:** its white header ("All / 12 Games", the game's name) sits on the pale browser grey with little contrast.
  - 2.0: a soft shade from the top behind the header only, and the status in the header's outlined white.

## Review fixes after the first full 2.0 gallery (791 critical pass)
- **File select (x1.3 crowded):** the header was squeezed until "PAGE 1" stacked a letter per line and "SELECT FILE" was lost.
  - Fix: besideStatus(330 dp) - under the cluster when it can't keep that.
- **Library (x1.3 crowded):** the tab strip was squeezed to one icon and "+5".
  - Fix: besideStatus(300 dp).
- **Live tiles:** narrowed, its gliding category strip cut the previous word ("uper Nintendo").
  - Fix: full width, starting under the capsule.
- **Cardboard box:** the transparent printed marking ran off the carton onto the dark beyond its edge.
  - Fix: a kraft ground in the carton's colour, the printed rule kept, no tape.
- **Header-line layouts** (Library, Live tiles, Circuit, File select, Terminal): the cluster's box rendered EMPTY. The header-line offset moved the pieces, not the box, and the new smooth-resize clip hid them.
  - Fix: the offset is first in the chain, the cluster's space grows by it, and the resize keeps a 12 dp margin for the soft shade.
  - The overlap check couldn't see this (it reads words, not pixels). It was caught by looking.

## Checks
- **`StatusAudit790RoboTest`** v2 pass (CI, every push):
  - covers all 49 designed layouts at x1.0 / x1.3, plain / crowded;
  - fails if a status piece covers a layout word **visible on screen** (bounds clipped by every ancestor; a tab a strip has scrolled out of sight is not on screen) or leaves the screen;
  - result: **0 / 0**.
- **`StatusBar2Preview790Test`:**
  - off by default; BAND unchanged; every layout has a design;
  - the owner's notes are pinned;
  - overrides stay within what a layout allows; reveal default 4 s.
- **`StatusGallery791RoboTest`** (on request):
  - the approval gallery with REAL RETAIL ARTWORK (libretro-thumbnails via `tools/qa/tools/fetch_realart.py`, build output only, never committed);
  - all 53 layouts before / after, x1.0 and x1.3 crowded;
  - variants on 12 representative layouts: themes Cobalt / Matcha / Mono, x0.85 and x1.5, RP Classic / Flip 2 / Odin / Thor-bottom sizes, charging, low battery with Wi-Fi off, dark / bright art, Always / Minimal, every placement override.
  - Classic, Tiles, Hero, Grid and TV room are rebuilt from their real parts (backdrop art + GameDock / TileHomeRow / HeroCarousel / HomeGameGrid / TvRoomHome), not the whole LauncherScreen, which needs the app's view model.

**Not tested (hardware, HW-41):**
- real devices and real dual screen (the gallery's Thor-bottom size is only a size);
- notification / controller transitions in motion;
- frame pacing on weak handhelds.


## Motion and override safety (791, owner: "Ensure per-layout overrides cannot introduce overlaps or broken navigation"; "Verify that the 240 ms animations do not cause visible content jitter or unnecessary performance overhead")
- **`StatusMotion791RoboTest`** (CI) measures a notification arriving, frame by frame, on Timeline, Icon bar (a contextual reveal) and Storage. Measured on the final code:
  - the cluster's visible edge moves one way only (Timeline 358 -> 322, Icon bar 480 -> 362, Storage 383 -> 356 px);
  - settled within 0.3 s;
  - no frame with a piece over the layout's words;
  - the home recomposes **1-2 times per change** (not per frame).
- The test found three real problems on the way, all fixed:
  1. The measured cluster used clipped bounds, so the home's lane followed the resize clip and the home re-laid out about 7 times per change. Now the cluster reports where it ENDS UP (the bar's fixed edge minus its width): one change.
  2. The resize pinned the pieces to the screen edge, so a piece added mid-row made the clock jump behind the clip and wipe back in (the edge stepped back once on Icon bar). Now the pieces are pinned to the cluster's inner edge and the whole row glides.
  3. Pinned inside, the pieces moved each frame and the measured cluster did too (12-16 recompositions). Fixed by (1).
- **Override sweep in `StatusAudit790RoboTest`** (CI): every layout x every placement it allows x (x1.0, x1.3, x1.3 crowded). Checked:
  - no piece over the layout's visible words;
  - none off screen;
  - the layout's tap / A targets identical to today's bar;
  - no focus stop added by the bar (only placed nodes count: StatusFit's measuring probes are composed, never placed).
  - Found: Layout Studio's big title under the cluster at x1.3. Fixed (starts under).
  - Result on the final code: **0 problems**.
- What the cloud can't show: frame pacing of the glide on real handhelds (RP Classic is the weakest). That is HW-41.
