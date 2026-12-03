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
