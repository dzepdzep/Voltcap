# 816-tdp simulated AutoTDP checks (3 Dec 2026)

Evidence: **QA** (isolated QA app `com.shelf.launcher.qa`, build autotdp-99ffbdd, versionCode 82). LEVEL 1, input = HOOKS only
(`tools/qa/device/tunesim816.sh`), simulated tuner (TuneSim, in memory). Nothing real written: the isolated QA app never reaches
the vendor root service (RootShell.lookup = null).

| Run | Device (USB) | Table | Result |
|---|---|---|---|
| t816rpc | RP Classic MC94516AQF091001112 | table:RPC (clusters=2, gpu=7) | fatal=0 |
| t816odin | Odin 2 Portal b92036fb | table:KONKR (clusters=2, gpu=null, badGpu=Mali) | fatal=0 |

- HW-36 (simulated): fan Curve duty 25 -> 50 at 60 C; temp:none -> duty 50 at ~3 s and ~8 s, 80 at ~14 s; blind=true, then false
  when readings return; global SYSTEM -> fanMode=4. **PASS.**
- HW-39 (scope): own profile -> "Own Game"/GAME/EFFICIENT; inherited -> Device/DEVICE/BALANCED; end -> Device. **PASS.** UI tiles,
  toasts, notification, overlay chips, hold-sheet popclip: **NOT TESTED**.
- Real state read before / after (read-only `cat`): RP Classic policy0 1958400, policy6 2400000, GPU max_pwrlevel 0, fan_mode 1,
  duty 15000. Odin 2 policy3 2457600, policy7 2841600, max_pwrlevel 1, fan_mode 4, duty 12000 (pre-existing caps). Unchanged.
- HW-40: ABORTED before any write (see the queue).
