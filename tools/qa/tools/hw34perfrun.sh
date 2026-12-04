#!/bin/sh
# HW-34 performance (816-art) PC runner - LEVEL 1, the isolated QA app only. Pushes hw34perf.sh (+ qaguard.sh), starts it detached,
# waits for DONE (max 20 min), pulls /sdcard/pc/TAG to OUTDIR/TAG and prints perf.txt. Production checked read-only before / after.
#   sh tools/qa/tools/hw34perfrun.sh SERIAL OUTDIR TAG "MODES" ART "LAYOUTS" PRESSES ["APP_PKGS"]
export MSYS_NO_PATHCONV=1
S=$1; OUT=$2; TAG=$3; D=/data/local/tmp/vqa
node tools/adb_mcp/guard.js check-target "$S" | grep -q '"qaInstallAllowed":true' || { echo "STOP: guard refused $S"; exit 2; }
adb -s "$S" shell "dumpsys power | grep -q mWakefulness=Awake || input keyevent KEYCODE_WAKEUP" # (owner 3 Dec: waking allowed)
mkdir -p "$OUT"
adb -s "$S" shell "dumpsys package com.shelf.launcher | grep -m2 -E 'versionCode|lastUpdateTime'" > "$OUT/${TAG}_production_before.txt" 2>/dev/null
for f in hw34perf.sh qaguard.sh; do tr -d '\r' < tools/qa/device/$f > "$OUT/.push_$f"; adb -s "$S" push "$OUT/.push_$f" $D/$f > /dev/null; rm -f "$OUT/.push_$f"; done
adb -s "$S" shell "cd $D && nohup sh hw34perf.sh '$TAG' '$4' '$5' '$6' '$7' '$8' > /dev/null 2>&1 &"
i=0; while [ $i -lt 120 ]; do adb -s "$S" shell "grep -q '^DONE' /sdcard/pc/$TAG/log.txt 2>/dev/null" && break; sleep 10; i=$((i+1)); done
[ $i -ge 120 ] && echo "INFRA  $TAG: no DONE within 20 min"
adb -s "$S" pull "/sdcard/pc/$TAG" "$OUT/" > /dev/null 2>&1
adb -s "$S" shell "dumpsys package com.shelf.launcher | grep -m2 -E 'versionCode|lastUpdateTime'" > "$OUT/${TAG}_production_after.txt" 2>/dev/null
cmp -s "$OUT/${TAG}_production_before.txt" "$OUT/${TAG}_production_after.txt" && echo "PASS  production app unchanged (read-only check)" || echo "FAIL  production app changed?"
grep -E "STOP|ABORT|restore" "$OUT/$TAG/log.txt"
cat "$OUT/$TAG/perf.txt" 2>/dev/null || echo "INFRA  $TAG: no perf.txt"
