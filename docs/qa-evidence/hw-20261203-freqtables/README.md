# HW-38 real clock / GPU tables, 3 Dec 2026 - LEVEL 2 READ-ONLY (cat / getprop / ls over USB adb; nothing installed, written or changed)

Read through the guarded `voltcap-adb` shell tool (the same reads as `tools/qa/device/freqtables781.sh`; that script refuses every
device on Windows because Windows adb prints no `usb:` field in `adb devices -l` - left unchanged, recorded as D504). Thor not connected;
the Retroid Pocket Flip2 is connected but not authorised for this work and was not touched.

| Handheld | SoC | CPU tables | GPU table | Result |
|---|---|---|---|---|
| RP Classic `MC94516AQF091001112` | SG4250P (Snapdragon), Android 14 | policy0 (cpu0-5) 10 steps 499.2 MHz-1.958 GHz; policy6 (cpu6-7) 12 steps 691.2 MHz-2.4 GHz; governor walt | kgsl: 7 levels 340-1010 MHz (num_pwrlevels 7, now 6 / 0) | **PASS (recorded)** |
| KONKR `BW0306N230000845` | MT6785V/CC (MediaTek Helio G95-class), Android 12 | policy0 (cpu0-5) 16 steps 500 MHz-2.0 GHz; policy6 (cpu6-7) 16 steps 774 MHz-2.05 GHz; scaling_max = max; min / governor not readable without root | **none in kgsl**: Mali GPU (`/sys/class/misc/mali0`, `/proc/gpufreq`, `/sys/kernel/ged` present) | **PASS (recorded) - finding below** |

**Finding:** the tuner (`device/tune`) only knows Adreno / kgsl GPU levels; there is no Mali / gpufreq / GED path. On the KONKR, AutoTDP's GPU
caps cannot act (CPU caps only, and only where root allows the writes). Its estimated tables (TuneSim.denseTables, Snapdragon 8 Gen 2-class)
don't match either handheld: the RP Classic's top clusters are 1.96 / 2.4 GHz with 7 GPU levels.

**NOT TESTED:** the cloud step (TuneSim fed these tables, AutoTdpPractical780Test rerun). Thor tables (not connected).
