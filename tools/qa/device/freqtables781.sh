#!/usr/bin/env bash
# 781 (owner: "Prepare a read-only hardware check for actual CPU/GPU frequency tables when devices are available"). HW-38.
# READ-ONLY: only `cat` / `getprop` over USB ADB. Nothing is installed, started, written or changed - no app, no clock, no setting,
# no thermal control. Run on the owner's PC (Git Bash) with the handheld on USB:
#   bash tools/qa/device/freqtables781.sh <serial>
# Writes docs/qa-evidence/hw-<date>-freqtables/<serial>.txt, the input for rerunning the AutoTDP practical audit on real tables
# (TuneSim gets a table per handheld from it; the 780 audit used ESTIMATED Snapdragon 8 Gen 2-class tables).
set -euo pipefail
S="${1:-}"
[ -n "$S" ] || { echo "usage: $0 <usb-serial>"; exit 2; }
# USB only (CLAUDE.md, device authorization): a wireless / network serial is refused.
case "$S" in *:*|*_adb-tls-connect*|*._tcp*) echo "REFUSED: $S is a wireless / network ADB serial - USB only"; exit 3;; esac
adb devices -l | grep -E "^$S[[:space:]]+device" | grep -q "usb:" || { echo "REFUSED: $S is not an authorised USB device in 'adb devices -l'"; exit 3; }
OUT="docs/qa-evidence/hw-$(date +%Y%m%d)-freqtables"; mkdir -p "$OUT"; F="$OUT/$S.txt"
sh_() { adb -s "$S" shell "$1" 2>/dev/null | tr -d '\r' || true; }
{
  echo "# READ-ONLY frequency tables - serial $S - $(date -u +%Y-%m-%dT%H:%M:%SZ)"
  echo "model: $(sh_ 'getprop ro.product.model')  soc: $(sh_ 'getprop ro.soc.model')  android: $(sh_ 'getprop ro.build.version.release')"
  for pol in $(sh_ 'ls /sys/devices/system/cpu/cpufreq' | grep '^policy'); do
    d="/sys/devices/system/cpu/cpufreq/$pol"
    echo "[$pol] cpus: $(sh_ "cat $d/related_cpus")"
    echo "  available: $(sh_ "cat $d/scaling_available_frequencies")"
    echo "  cpuinfo_min/max: $(sh_ "cat $d/cpuinfo_min_freq") / $(sh_ "cat $d/cpuinfo_max_freq")"
    echo "  scaling_min/max now: $(sh_ "cat $d/scaling_min_freq") / $(sh_ "cat $d/scaling_max_freq")  governor: $(sh_ "cat $d/scaling_governor")"
  done
  g=/sys/class/kgsl/kgsl-3d0
  echo "[gpu] available: $(sh_ "cat $g/gpu_available_frequencies")"
  echo "  num_pwrlevels: $(sh_ "cat $g/num_pwrlevels")  min/max_pwrlevel now: $(sh_ "cat $g/min_pwrlevel") / $(sh_ "cat $g/max_pwrlevel")"
} > "$F"
echo "wrote $F (read-only; nothing on the device was changed)"
