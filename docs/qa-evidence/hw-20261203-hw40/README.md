# HW-40 second attempt (3 Dec 2026) - STOPPED before any write

RP Classic MC94516AQF091001112, USB. LEVEL 2 read-only reads only; no clock, fan or setting changed.
- orig.txt: limits as the shell can read them (policy0 max 1958400, policy6 max 2400000, GPU max_pwrlevel 0 / min_pwrlevel 6;
  scaling_min_freq is root-only - not readable without the root service).
- context.txt: governor walt both clusters; thermal zones readable from the shell (cpu ~32-33 C) - thermal monitoring available.
- Independent restore: tools/qa/device/hw40/PRestore.java (dex run by app_process from adb, the handheld's PServerBinder exactly as
  RootShell calls it; restores only the six whitelisted limit files to the saved values, max before min, reads back, exit 0 only on match).
  Its first, read-only call (`id`) was refused by the session's permission policy -> restore NOT verified -> HW-40 stopped (owner's rule).
  /system/bin/pservice is the vendor daemon (socket /dev/rscom), not a client. The temp folder on the handheld was removed.
- The dedicated clock-writing test build was NOT built: it is only useful once the independent restore is verified.

## Third attempt (3 Dec 2026, 20:46-21:45) - HW-40 run on the RP Classic (owner-approved, Eco, no fan)
Evidence: **QA** test build `claude/autotdp-hwtest` d781a911 (APK 7764b408..., pinned QA signer, vc82; never merged) +
**PC-side helper** (run.sh 406fbb98..., prestore.dex f3d2142c..., originals orig.txt 8bcdd88f..., PC copy kept). Production
VoltCap (vc81) observed only (LEVEL 2): never started, stopped or touched.
- Helper: `id` root via the handheld's pservice; `snap` six values; validation ALL PASS (stock steps, min <= max, GPU 0..6).
  `restore` ran 4 times, readback OK each time - but every time the limits were already stock, so restoring FROM changed
  values was NOT demonstrated (phase C tried; see below).
- Test build gate: first build failed closed (Build.MODEL has spaces; supported=false, nothing written). Fixed build wrote only
  the six limit files at recorded steps; refused governor, devfreq, msm_performance, sched_boost, audio mixer helper, pm grant,
  dumpsys. One READ pattern (`cd /sys && for f ...`) refused - harmless, test build only.
- Eco (tier:ECO, process-only test profile): policy0 max 672000, policy6 max 960000, GPU max level 6 (340 MHz); CPU 32-36 C.
- **Phase A - crash (`am crash`), Android restarts the app: AUTOMATIC RECOVERY PASS.** The restarted QA process wrote the stock
  limits itself ~2 s after the crash (its own TdpHwTest write lines); stock for the whole 2 min (phaseA.txt).
- **Phase B - force-stop (no restart): NOT a QA-app recovery.** Stock within 2 s while the QA app was dead; production VoltCap
  (home) was in front; writer not proven from the log (phaseB.txt, phaseB2.txt). Not counted.
- **Phase C - finding:** after B, production VoltCap's own TuneService was running and re-applied its stock profile every few
  seconds while the QA test build re-applied Eco: the limits oscillated (1 s samples). Ended by turning the QA test profile off;
  stable stock after. Two tuners on one handheld fight - a test-setup conflict (QA + production), not a single-app case.
- End state: helper restore + readback = originals; ordinary QA build 99ffbdd reinstalled (supported=false, no root);
  QA app in front; /data/local/tmp/tdphw removed; the three temporary permission rules removed. No fan, governor or setting changed.

## Fourth attempt (22:21-22:38): T1 PASS, T2 FAIL (D512)
See fourth-attempt-t1-t2.txt (and t1-attempt-2221.txt for the inconclusive first try).
