# HW-36 real-fan fail-safe - approval packet (NOT approved, nothing run)

Already PASS (reused, not repeated): the simulated fail-safes on autotdp-99ffbdd (RP Classic table:RPC + Odin 2 table:KONKR):
Curve 25 -> 50 % at 60 C; reading lost -> 50 % at ~3 / ~8 s, 80 % at ~14 s; blind reported and cleared; System -> fan_mode 4.
What only real hardware can show: that the handheld's own fan really follows Voltcap's safe speed when the temperature reading
fails, and is handed back to the handheld when the tuner stops.

## What would run (RP Classic MC94516AQF091001112 only, USB; LEVEL 1, the QA test build; clocks stay Stock)
1. Read-only first: `fan_mode` (now 1), `/sys/class/gpio5_pwm2/{duty,period}`, CPU / battery temperature. Abort above 70 C.
2. QA test profile: Stock clocks + fan Curve (process-only hook, nothing saved).
3. Simulate a lost temperature reading on the real path: the test build refuses the thermal-zone reads while a flag file exists.
   Expected: within ~6 s Voltcap reports "blind" and sets the fan to >= 80 % (louder, never slower than the handheld's own).
4. Remove the flag: readings return, blind clears, the curve's own speed resumes.
5. Stop the tuner (`voltcap_test_tune off`): `fan_mode` back to 1 (the handheld's mode), duty no longer driven by Voltcap.
6. Restore + check: fan_mode 1, original duty; independent of the app via the PC helper.

## What it needs (one more test build, ~1 CI cycle; not built yet)
- TdpHwTest: allow ONLY `settings put system fan_mode` 1/4/5/6 and `echo N > /sys/class/gpio5_pwm2/duty` with N between the
  recorded original and 100 % of period (fan can only go FASTER than recorded); the flag-file refusal of thermal reads.
- PRestore v3: also restores `fan_mode` and `duty` from the recorded originals, with readback.
- The three helper permission rules again, and the owner's written approval of real fan changes on the RP Classic.

## Risks / limits
Only fan speed changes (more noise / battery for ~2 minutes); never below the handheld's own speed; no clock, voltage,
thermal-limit or trip-point change; the handheld's own thermal protection stays in charge. Abort: temperature > 70 C, any
fan value below the recorded original, the QA app losing focus, any helper readback DIFF.
