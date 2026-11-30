# AutoTDP and Heat Guard safety audit (779, branch claude/autotdp-audit from main = v0.7.0)

Owner (30 Nov): "a high-priority independent workstream ... keep tuning changes separate, require evidence, do not activate
invasive real-clock testing without explicit approval. Continue safe, independently testable improvements in the cloud."

Scope: `device/tune/*` (AutoTdpController, HeatGuard, Tuner, TuneService, TuneHardware, TuneSim), the R1 Heat guard sheet, the
tuner page and the in-game notification. Method: source review against safety properties, then deterministic tests on the QA
simulator (TuneSim: three clusters, an Adreno-style GPU, thermal zones, optionally a fan - nothing real is touched). Earlier
audits kept as they are: update 429 / 430 (AutoTDP rules, AutoTdp429Test 27 tests), 682bd (Heat Guard presets / hysteresis,
HeatGuard682bdTest, TuneOverride682bdTest). **No hardware was used; no real clock, fan or thermal file was written.**

## Safety properties checked
| # | Property | Verdict | Evidence |
|---|---|---|---|
| 1 | Voltcap never writes the firmware's thermal control (zones, trip points, cooling devices) | OK | HeatGuard682bdTest.theFirmwaresThermalControlIsNeverWritten (source scan) |
| 2 | Heat Guard only ever LOWERS Voltcap's own caps (CPU and GPU) | OK | Tuner.computeAt: the cut multiplies the cap already chosen, `maxOf(minKhz, ...)`; `heatGpuLevel` returns `maxOf(level, ...)` (higher level = slower) |
| 3 | A small Heat Guard step is never rounded away on a coarse frequency table | OK | `TuneHardware.snap` snaps DOWN (`freqs.filter { it <= khz }.max()`), so every step lands on a slower entry unless already at the lowest |
| 4 | AutoTDP cannot cancel the Heat Guard | OK | the cut is applied after AutoTDP's level (level <= 1, the cut on top), so a raise by AutoTDP still meets the guard's cap |
| 5 | Heat Guard limit stays under the firmware's first passive trip | OK | HeatGuard.maxLimitFor(trip) = trip - 5, never over 95 °C (HeatGuard682bdTest.limitsStayUnderTheFirmwaresOwnTrip) |
| 6 | Spikes are not heat; recovery has hysteresis; a new game starts fresh | OK | HeatGuard682bdTest (synthetic traces) |
| 7 | min <= max on every CPU policy; GPU min level >= max level | OK | computeAt: `min = minOf(floor, khz)`; `gpuMin = maxOf(..., maxLevel)` |
| 8 | Wrong power readings (charging current, whole-handheld draw while plugged) are never used as power | OK | TdpSignals.from + AutoTdp429Test |
| 9 | **Fan in Curve / Hold temp keeps cooling when the temperature can't be read** | **FIXED 779** (was a gap) | see F1 |
| 10 | **The fan goes back to the handheld when the service that drives it stops** | **FIXED 779** (was a gap) | see F2 |
| 11 | **Heat Guard says when it can't read a temperature** | **FIXED 779** (was misleading) | see F3 |
| 12 | Restore after game exit / Restore button / process restart | OK (from 429 1.12) | onGameEnded: heat reset, level 1, global profile applied; restoreStock: stock caps + stock fan mode |
| 13 | Temperature readings sanity | OK, noted | `socTempC`: millidegrees / 1000, keeps 5-130 °C, max of CPU / GPU / SoC zones ("socd" excluded). A zone reporting deci-degrees (100-1000) is dropped, not mis-read: conservative |
| 14 | Clock writes that don't hold are reported, not assumed | OK (201) | "a cap that didn't hold says so" in the notification |

## Findings fixed on this branch (cloud-tested, not hardware-verified)
**F1 - fan stuck at its last speed without temperature readings (severity: medium, thermal).** With Fan curve / Hold temp,
Voltcap puts the fan in its manual mode (vendor mode 6) and sets the duty every second from the temperature. A tick with no
reading wrote nothing, so the fan stayed at whatever it was - as low as the curve's 25 % from a cool menu - for as long as the
readings were missing (root shell hiccup, no readable zone), with the handheld's own curve switched off. Only the firmware's
throttling still protected the chip. Now (`TuneFailSafe.fanPercent`, TuneService): after 6 s without a reading the fan is held at
80 % or more (never slowed) until readings return; the tuner page and the notification say "no temperature reading: held at a
safe speed". Tests: TuneFailSafeRules779Test.

**F2 - a manual fan left without its driver (severity: medium, thermal).** `TuneService.onDestroy` released nothing: if the
system stopped the service while a Curve / Hold-temp fan was Voltcap's, the fan stayed in manual mode at its last duty with nobody
updating it. Now `Tuner.releaseManualFan()` from onDestroy hands the fan back to the mode it had before Voltcap took it (stock
fan mode). A whole-process kill can't run code; the next start applies the profiles again (as before). Tests:
ManualFanRelease779Test (simulator with a fan: manual mode 6 while the curve runs, the handheld's mode after release, a "System"
fan untouched).

**F3 - a blind Heat Guard looked like a cool one (severity: low, transparency).** With no temperature reading the guard can't
act, and the Heat guard sheet said "Now: not restricting". Now after 10 s without a reading during a game it says "no chip
temperature can be read, so the heat guard can't act ... The handheld's own thermal protection still applies" (and that it keeps
any step it holds). Cleared by a reading or the game's end. Tests: HeatGuardBlind779Test (simulator).

## Open (not changed - evidence or a decision needed)
- **O1 Compounded limits** (from 429 1.7 / 1.8): tier x power target x AutoTDP level multiply (0.35 x Eco 30 % GPU reaches the
  slowest GPU step). Safe thermally; a performance question - device table of effective caps per combination (HW).
  779 (cloud, SIMULATED hardware): TuneCaps779Test runs all 64 combinations (Max / Balanced / Saver / Eco x target 100 / 70 / 50 / 30
  x level 1 / 0.7 / 0.5 / 0.35) through the real Tuner.compute: 0 problems - every cap a real speed in range, no floor above its
  cap, a lower level or target never faster, profile floors hold. Table: docs/qa-evidence/cloud-779-autotdp/EFFECTIVE_CAPS_SIMULATED.md.
  What it shows: the compounding reaches the chip's bottom quickly - Max at 100 % with AutoTDP at its floor (0.35) caps Big at
  499 MHz and Prime at 595 MHz (Little stays at 691, faster than Big there); at target 70 % the floor is reached from level 0.5.
  Thermally safe; it is O4's starvation risk in numbers. No change made - a change to MIN_LEVEL or the multiplication is a tuning
  decision for the owner, to be measured on the device (HW-36).
- **O2 A stuck-low sensor** (reads plausibly but frozen) is not detected: the guard would never act. Detecting it needs real
  traces from each handheld (frozen value vs genuinely steady temperature) - collect in a read-only hardware session.
- **O3 Fail-safe values** (6 s grace, 80 %, 10 s blind) are conservative choices, not measured; to be confirmed on the Thor /
  RP Classic with the fan audible (Level 1, QA app, the simulator first).
- **O4 AutoTDP's MIN_LEVEL 0.35** with Eco tiers: very low clocks are thermally safe but can starve a game; covered by 429's
  "frames below target come first" rule; real-game verification still BLOCKED (owner approval for real clocks).

## Hardware (pending the owner's approval of real-clock tests)
Nothing here needs real clocks to check first: the QA app's simulator (TuneSim, `voltcap_test_tunesim`) runs these paths on a
handheld without touching hardware. Real-clock / real-fan confirmation of F1-F3 is a separate, explicitly approved step (HW queue
entry HW-36, not run).
