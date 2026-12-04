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

## 780 - practical audit (owner, after Batch 779: "real-world behaviour, not just safety")
CLOUD, SIMULATED. Dense Snapdragon 8 Gen 2-class frequency tables (TuneSim.denseTables - ESTIMATED from public kernel tables, NOT
read from the handhelds; HW-38 reads the real ones), the real Tuner.compute, the real AutoTdpController and AutoUnderclock driven
exactly as TuneService drives them, against MODELLED games (share of the fast cores / GPU each needs for its frame cap; a whole-
handheld power model). The game and power numbers are assumptions; what is measured is what the real code does with them.
Evidence: docs/qa-evidence/cloud-780-autotdp (matrix.md: 144 cap rows + Heat guard; loop.md / loop.json: 70 + 5 game sessions).

### Findings
| # | Finding | Evidence | Severity | Action |
|---|---|---|---|---|
| P1 | **Target detection locked low.** The first target came from readings at the session's start level (0.85, and the style's starting underclock). A game that runs 60 at full clocks read ~52 there, snapped to 45, and AutoTDP then held 45 for good - it never showed 60 again. | 6 / 70 sessions STARVED (PS2-class on Max 70 %, Balanced tier, Stock / Max / Smooth at the edge, all at 74-76 % of 60); with the target fixed at 60 every reachable game held it | high (everyday) | FIXED on this branch (below) |
| P2 | **Efficient's starting underclock (Medium) blocked detection entirely**: a higher level changed nothing (Tuner refuses useless raises), so the level stayed at 0.85, no target was found, and AutoUnderclock had no target to lift its ceiling for. | after P1's first fix: 2 / 70 still STARVED (Efficient, PS2 at the edge / Switch, 76-78 %, target never found) | high | FIXED on this branch (below) |
| P3 | The compounding (tier x power target x level, then the underclock ceiling, then the heat cut) reaches 18-35 % of the fast cores. Only light games get there: AutoTDP lowers only while the frame rate holds. | matrix: 78 rows under 40 % on full-speed tiers; loop: 2D at level 0.35 / PS1 at 0.50 at 100 % of their frame rate | info | no clamp - not justified by the runs |
| P4 | **Power target with AutoTDP double-limits**: AutoTDP can't go above the power target, so a PS2-class game on Max 70 % can't reach 60 at all. Not AutoTDP's fault, but not obvious from the settings. | loop: "Max 70 % + AutoTDP" PS2 at the edge 52 % (profile-limited) | medium (UX) | the line now shows "Power 70 %"; a hint on the tuner page proposed |
| P5 | Efficient's 7 W budget (whole handheld) on battery holds PS2 / Switch-class games at 72-78 % of their target - by design (POWER_LIMITED), but practically aggressive for those games. | loop: 2 budget-limited rows | medium | recommend: Balanced (9 W) as the suggested style for PS2+ consoles; owner decision |
| P6 | Heat guard on top: Aggressive's deepest cut (40 %) at full level leaves ~51 % of the fast cores - the guard can't be undone by AutoTDP (by design: heat first). | matrix, Heat guard table | info | unchanged |
| L1 | The line hid a tier below Max under AutoTDP ("AutoTDP Balanced" on the Eco tier) and "Balanced" read as the tier. | label test | medium | FIXED: "Eco tier + AutoTDP Balanced" |
| L2 | AutoTDP's own live reduction was never shown (the heat guard's was). | label test | medium | FIXED: "AutoTDP −40 % now" |
| L3 | A power target below 100 % was never shown. | label test | low | FIXED: "Power 70 %" |
| R1 | The R1 AutoTDP tile showed (and cycles) the device-wide profile even while a game's own profile was in charge, and no live cut. | R1 tile test | medium | FIXED (display): the profile in charge + "−30 % now". OPEN (owner): should the tile's cycle edit the game's profile while one is in charge? |

### The P1 / P2 fix (branch only, not merged, owner approval needed)
- AutoTdpController: while the target is unknown, a reliable reading lifts the level (+0.05 / s) to the profile's own caps; the
  first target is taken only from readings at level >= 0.97 (or where a ceiling refused the raise); over the budget, as before.
- `underclockTarget`: while the target is still being found, AutoTDP's own underclock aims for the screen's rate, so a style that
  starts deep lifts its ceiling when the game falls short. TuneService passes it to autoUnderclockTick.
- Result: 0 / 70 STARVED; light games still go to the floor (2D 0.35, PS1 0.50 at 100 % of their rate); the 429 / 430 / 431 rules
  (no-signal, unverified counter, budget) unchanged - every existing AutoTDP / tuner test passes.
- Cost: the first seconds of a session run at the profile's own caps (about 3 s from 0.85 to 1.0) before AutoTDP starts saving.
- Hardware: HW-38 (read-only clock tables) and HW-36 (real clocks, owner approval) decide whether the modelled numbers hold.

## 781 - owner decisions after 780 (target fix approved for the development PR / QA; not for merge or release)
### Target fix, verified (SIMULATED: real controller / Tuner / AutoUnderclock, MODELLED games; docs/qa-evidence/cloud-781-autotdp)
| Case | Target | fps % | Note |
|---|---|---|---|
| 30 fps game on 60 Hz / 120 Hz | 30 / 30 | 100 / 100 | saves to level 0.58 |
| 60 fps game starting near 45 (auto / fixed 60 / learned start 0.35) | 60 | 99 | |
| Efficient / Balanced / Smooth | 60 | 99 | |
| on battery, Efficient budget, all along | 45 | 72 | INTENTIONAL limit (budget), not a false target - the hint says so |
| battery 120 s, then the charger | 60 | 99 | 781: a target found under the budget is found again once it lifts |
| hot at the start (heat guard cutting), then cool | 60 | 99 | 781: same for a target found under a heat / thermal restriction |
| frame-rate reading lost 20 s | 60 | 100 | held, nothing lowered while blind |
| no frame-rate reading at all | none | 91 | holds the start level, never lowers |
| unverified panel counter (60 Hz) | 60 | 99 | 781: the detection raise also on panel readings (else no target ever) |
| switching games / back from Recents | new session | - | fresh controller; a session-only R1 change is dropped |
781 changes to the fix: the raise goes straight to the profile's caps (a learned start of 0.45 took 11 s in 0.05 steps; now ~5 s
from any start); a target found while over the budget or under a restriction (heat guard cut, the handheld's own limit) is looked
for again after 10 s without it. This does NOT claim every starvation is solved: the budget limits (Efficient on battery: 72 %)
and the profile's own caps (a power target, a low tier) remain - they are choices, now named by the hint.

### R1 AutoTDP tile (approved design, implemented)
- A game's / Android app's OWN profile in charge: the press cycles AutoTDP / style in that saved profile; every other field kept.
- An inherited profile (console, emulator, device-wide) or a QA test profile: a SESSION-ONLY change - nothing written; it ends with
  the session (game end, another game, Recents). "Save for this game" (hold the tile) keeps it as the game's own profile; never for
  a QA test profile.
- No game: the device-wide profile, as before.
- Feedback: a toast after each press - "AutoTDP Balanced · saved in Doom's profile" / "... · this session only (PS2 profile unchanged)
  · hold to save or undo" / "... · device-wide"; the tile shows the profile in charge ("Smooth −30 % now · session"); the hold sheet
  says which profile the tile changes, the hint, Undo and Save. Undo puts back exactly what the last press / save changed (a session
  undo never reaches into the next game).
- The tile reads the profile Tuner applied (a game on the device-wide profile reports "Device" as its source too - the tile showed
  the stored device-wide profile instead of the session's change; fixed and tested).
- Tests: AutoTdpR1781Test - game, app, console, emulator / device-wide, no game, QA profile; undo; save; Underclock Off kept; the
  tile agrees with the profile in charge after every step.
### Hint (owner: "when Efficient mode or an explicit power target is preventing a game from reaching its FPS target")
- On the tuner page and in the expanded notification: the style's budget holding the clocks down right now ("Efficient's 7 W budget
  is holding this game below its full speed - Balanced suits demanding games (PS2, GameCube, Switch)"), or AutoTDP at the ceiling
  of a power target under 100 %. Never changes the mode. No hint for the heat guard (temporary, said apart).
### Still hardware-only (not claimed)
- The real frequency tables (HW-38, read-only script ready) - the audit's cap numbers use ESTIMATED tables.
- Whether the modelled game loads match real emulators (PCSX2 / Dolphin / Yuzu-class) - frame-rate readers, the panel counter's
  behaviour on each handheld, the power reading on battery.
- The ~5 s at full clocks at each session start: heat / battery cost on the device.
- Real clocks / fan / thermal: NOT touched without the owner's separate approval (HW-36).
### Own code review of PR #25 (781b)
- FIXED: a target found under the battery BUDGET was looked for again whenever the draw dipped under the budget's band - on battery
  that re-detected every ~15 s, each time a jump to full clocks (14 jumps in 400 s in AutoTdpR1781Test.aBudgetTargetIsNotReDetected-
  OnBattery on the old logic, 0 now). Now: under the budget -> only once the charger is in (no battery reading); under a heat /
  thermal restriction -> once it has gone and no budget binds.
- FIXED: a session-only R1 change wrote the game's learned level / underclock step at game end - it learns nothing now (only what the
  player saved is kept). Test: aSessionOnlyChangeLearnsNothing.
- Checked, no change needed: unrelated fields (Underclock Off, tier, power target) survive every R1 press and save; nothing writes the
  device-wide profile while a game runs (asserted in the console / emulator / device-wide tests); Heat guard steps survive an R1
  re-apply (apply resets them only when the guard is off or no game runs); a QA test profile can't be saved; undo never crosses
  into the next session.
- OPEN (owner decision - tuning UX, not changed): the OTHER quick controls still edit the DEVICE-WIDE profile mid-game, as before -
  the Quick Settings tiles (TunerTileService, UnderclockTileService), the notification's "power" action and the overlay's controls
  (Tuner.cycleTile / cycleUnderclock), and the R1 CPU-cap / Underclock tiles (cycleTier / cycleUnderclock). The same active-game rule
  could apply to them; not done without the owner's GO.

## 782 - one scope for every performance control (owner: "Make the other performance-related controls follow the same rules")
- ONE action system: `Tuner.perfAction(control)` for the Power tier, AutoTDP, Underclock and the power cycle (Quick Settings /
  notification / overlay). `Tuner.perfStep` is each control's pure step - only its own fields (tier / AutoTDP + style / underclock);
  never the governor, power target, floors, fan, refresh rate or an underclock it isn't about. Scope, the same for every control:
  the recognised game's OWN saved profile (game / Android app) -> saved there; an inherited profile (console, emulator, device-wide)
  or a QA test profile -> this session only, as a field patch over it (`PerfPatch`) - never written; no recognised game -> the
  device-wide profile with each control's old behaviour (cycleTier / cycleAutoTdp / cycleUnderclock / cycleTile).
- Entry points, all through it: R1 Power / AutoTDP / Underclock tiles (DeviceControls.next), the Quick Settings Power and Underclock
  tiles, the notification's power action (GameNotification.handle), the overlay panel's Power / Underclock chips (perfPress).
- Display = action: every one of them reads the profile Tuner applied (`perfShown` / DeviceControls.perfProfile) and says the scope -
  R1 tile values end "· session" during a session change; the Quick Settings tiles' subtitles and the overlay panel say "this game" /
  "this session" / "device-wide"; the toast after each press names the profile and saved / this session / device-wide.
- Save for this game and Undo: the R1 hold sheet of each of the three tiles (PerfScopePopup) and the overlay panel. Undo is tied to
  the session (and so the game) it was made in - never another game's; a session's changes end with it (game end, another game,
  Recents switch; a crash ends the process and them with it).
- Unrecognised game: no session is made (only library games named by their package are recognised - Tuner.onForeground); the scope
  then reads "device-wide" before the press and the toast says device-wide - never a guess.
- Kept apart: Heat guard, charge limit and the handheld's own settings (fan mode tile, refresh rate, controller) are not profile
  controls and are unchanged.
- Tests: PerfControls782Test - every control x every entry point x game / app own profile, console / emulator / device-wide inherited,
  QA test, no game, unrecognised app; session changes add up, save together, end with the session; undo tied to the session; the
  steps touch only their own fields; every display agrees with the profile in charge.
### 782 edge cases (owner, before the hardware handoff)
1. Process death / service restart - APP STATE vs CLOCKS kept apart:
   - App state: a session's changes (PerfPatch) and the undo record live only in memory; nothing of them is written (no profile, no
     learned level - PerfControls782Test.aSessionChangeIsNeverPersisted compares the whole "tuner" store before / after). A new
     process starts without them: nothing can restore them.
   - Clocks: the kernel keeps what was last written. The app's start (Tuner.start -> applyGlobal) writes the device-wide profile;
     but Android restarting only the sticky TuneService in a fresh process applied nothing until Voltcap's screen opened again -
     the session's caps stayed on the chip with no session behind them. FIXED: TuneService.onStartCommand starts the tuner too
     (device-wide profile applied; the stock record survives via its boot-stamped "dirty" file, update 254). If a game is still in
     front then, it runs on the device-wide profile until it is launched from Voltcap again (its own profile is not guessed).
     HARDWARE-ONLY: that a restarted service really writes on the handheld (root service availability at that moment).
2. Save for this game: never writes the inherited profile (console / emulator / device-wide - tests); it keeps exactly what runs now.
   FIXED: from a DEVICE-WIDE-inherited session it carried the device-wide profile's per-game extras (screen rate, button layout,
   charge limit) into the game's own profile - they never applied to that game, and saving would have switched them on. Left out
   now; from a console / emulator profile they were in force and stay. (A game's own profile replaces its inheritance as a whole,
   so later edits of the inherited profile no longer reach it - said in the Save row.)
3. Undo: before a save it removes the session change; FIXED: undoing a Save removed the saved profile but also dropped the session's
   changes - it now returns to exactly the state before the save (no own profile, the session changes in force). One undo per
   change; never across sessions or games (tests).
- Also FIXED (found in this review): TuneService's Recents check ran only when the profile's source wasn't "Device" - a game on the
  device-wide profile was never checked, so a Recents switch from it to another library game kept its session changes. Now: whenever
  a game session runs.
### 782 - the whole process killed and the tuner service NOT restarted (owner: "do not claim hardware caps are restored ... unless
there is an actual mechanism proving it")
- App state: gone with the process - the session's changes, the undo record, the running game; nothing of them was ever written.
- Clocks: NOT restored by Voltcap. The kernel keeps the caps last written (a game's, a session's or the device-wide profile's) and
  no Voltcap code runs until one of these, none of which is guaranteed to come soon:
  - the player goes Home: Voltcap is the home app, Android starts it again, and its start (LauncherViewModel -> Tuner.start ->
    applyGlobal) writes the device-wide profile;
  - the tuner service is started again (by Voltcap, or Android restarting it - START_STICKY is a request, not a promise): since 782
    it applies the device-wide profile itself;
  - a reboot: the kernel's own defaults; with "Apply on boot" on, the device-wide profile again (ChargeLimitService);
  - the handheld's own software: AYN's root service puts its clocks back every 10 s in some performance modes (update 201) - the
    handheld's behaviour, not Voltcap's, and the RP Classic's software never does (update 254).
  There is no watchdog, alarm or job for the tuner, and none was added (a background job that writes clocks with nobody in charge
  of the session is the risky kind of workaround). The stock record survives (boot-stamped "dirty" file, update 254), so whatever
  next applies a profile does it from the true stock clocks.
- HARDWARE-VALIDATION LIMITATION (HW-39 notes it; a real-clock check needs the owner's separate GO): how long caps stay after a
  kill with a game in front on each handheld, and whether the vendor software resets them.
- Service restart while the game still runs, the same process: the session stays exactly as it was - nothing saved, no learned
  level, no other game's profile (PerfControls782Test.aServiceRestartMidGameSavesNothingAndAppliesNoOtherGame). In a new process:
  no session exists, the device-wide profile is applied, nothing is saved; the Recents check only runs while a game session runs,
  so no library game's profile is applied by guessing.

### RELEASE BLOCKERS for the PR #25 tuner changes (owner, 30 Nov 2026 - tuner scope frozen here)
1. Real-clock crash recovery (above): RELEASE-BLOCKING until device evidence (HW-40, owner's separate GO) or an accepted documented
   mitigation. No untested watchdog.
2. HW-38 (read-only clock tables) and HW-39 (the controls on the QA app's SIMULATED tuner) not yet run.
3. HW-36 (real fan / clocks fail-safes) and the AutoTDP behaviour on real games (loads, frame-rate readers, battery readings): need
   the owner's GO for real clocks.
4. The owner's GO for merge / release (PR #25 stays draft).
