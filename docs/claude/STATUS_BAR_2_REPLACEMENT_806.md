# Status Bar 2.0 replaces the original status bar (806, v0.7.1)

Owner, 1 Dec 2026: "Status Bar 2.0 is intended to completely replace the original status bar in v0.7.1, not coexist as an optional
preview ... Do not maintain two competing status bar systems permanently. Keep Git history and previous APKs available for rollback."

## What changed
- **One status bar.** Every layout places the status the 2.0 way (`StatusLooks.statusPlacement2`: Integrated, Floating or Contextual).
  The 790 preview switch (`status_v2_preview`) is gone - from the code, from Settings and from saved settings (`Features.migrateStatusBar2`,
  run at every start, removes the key once; nothing else is touched).
- **The old band** (`StatusPlacement.BAND` across the top with its fixed max(46 dp, bar + 4 dp) room) is no longer drawn on any layout.
  `BAND` remains only as the name for "no Voltcap bar here": the layouts that draw their own header (Channel, Pocket, Pocket classic,
  Pocket ribbon - battery and alerts go into that header) and a home with the status bar hidden.
- **Channel with its own "Status bar" option on** took the old band; it now gets the floating cluster, and the grid starts just under
  it (`statusPlacementOf`, `statusStartsBelow` - the same pattern as Dashboard, Disc station, Magazine).
- **Settings:** the "Status bar 2.0 (preview)" switch is removed; the card "Status bar on <layout>" (placement here, contextual reveal
  time, live preview) is always in Settings › Home › Extras.
- **Code removed:** every `Features.statusV2` branch (StatusLooks placement gate, the lane's glide guard, the native-header alert count,
  Circuit's clock readout, Channel's native battery, Memory card's header shade, the Settings switch and its condition). No resources were
  tied to the old band (it is the same composable), so none needed removing.

## Settings kept (migration leaves every value as it was)
| Setting | Key | After 806 |
|---|---|---|
| Status bar shown / hidden | `show_status_bar` (appearance) | unchanged |
| Follow layout / Always / Minimal | `status_mode` | unchanged - Follow: each layout's design (Contextual shows the essentials); Always: every piece in the layout's placement; Minimal: clock and battery |
| Matches the layout / plain everywhere | `status_matches_layout` | unchanged (the look is placed the 2.0 way) |
| Per-layout placement overrides | `status_v2_over` | unchanged |
| Contextual reveal time | `status_v2_reveal` | unchanged (default 4 s) |
| Channel / Hero tiles / Twin showcase / Spotlight "Status bar" options | `chan_status_bar`, ... | unchanged (Channel's now floats, see above) |
| Preview switch | `status_v2_preview` | **removed** (its value no longer means anything) |

## Nothing lost - piece by piece
The original band and 2.0 are the **same composable** (`HomeChrome.StatusBar`): 2.0 changes where the cluster sits and what is behind it,
not what it contains. Under every placement:
| Piece / behaviour | Kept | How |
|---|---|---|
| Clock (12 / 24 h, date), battery (%, charging, low colour), Wi-Fi, controllers / accessories, notification bell + count, trophy, RA points, profile picture | yes | same cluster; StatusFit compacts it step by step instead of cutting (677f / D409) |
| Search button | yes | in the cluster; on a Contextual layout under Follow layout it is in the reveal / R1 panel (owner-approved design) |
| Background work line + progress text (scraping, art saves, RA matching) | yes | same bar code |
| Mini music player in the bar (top left) | yes | same bar code |
| Round shortcuts' ☰ in the bar's slot | yes | same `menuSlot` |
| Bar at the bottom when the games row is at the top | yes | `atBottom` path, unchanged |
| Edit Home: move / resize / hide the clock, battery & icons | yes | same `editablePart("status")` |
| Hidden status bar, Minimal, Follow layout, Always | yes | unchanged settings and code |
| Layout-styled vs plain look | yes | `statusLookFor` -> `placed()` -> `refined2()` |
| Controller reveal, "Show the whole status bar" hotkey (Contextual) | yes | 791, unchanged |
| A layout's own controls / focus stops | yes | StatusAudit790RoboTest: identical with the bar hidden and shown; overrides add no focus stop |

## Rollback
- Git: the last commits with the original band as the default are `5b5f4e2` (QA build 804) and `e90389b` (PR #26 before 805 / 806).
- APKs: every earlier QA build stays pinned on `claude/qa-apk-pins` (804 = `release-qa-5b5f4e2/`, SHA-256 aaec37ce...); the published v0.7.0
  release is untouched.
- Data: a rollback needs no migration - 804 reads `status_v2_preview` as "off" when the key is missing, i.e. today's band.

## Validation
- Cloud: full unit suite, strict static checks, QA self-tests (numbers in `SUMMARY.md` 806); `StatusBar2Replace806Test` (migration on real
  SharedPreferences, every layout's placement without a switch, no switch / second bar left in the sources); StatusAudit790RoboTest now
  runs for both scales on every build (no longer gated behind the preview).
- Hardware: a new QA build and the targeted re-run in the newest packet (`docs/claude/hw_handoffs/`): stills + statuscheck + homecut on all
  53 layouts (KONKR) and core / extra (RP Classic), Channel with its bar on, the popup gate at x1.3 on the RP Classic, Fill, and the
  owner's controller checks (reveal, hotkey, Settings card).
