#!/bin/sh
# HW-34 (812-art) PC runner - LEVEL 1, the isolated QA app only. Pushes hw34.sh (+ qaguard.sh), starts it detached on the device,
# waits for DONE (max 16 min), pulls /sdcard/pc/TAG to OUTDIR/TAG and compares As designed / Automatic (hw34cmp.py).
#   sh tools/qa/tools/hw34run.sh SERIAL OUTDIR TAG "MODES" ART "SCALES" "LAYOUTS" "GAMES|..." ["APP_PKGS"]
# The device script wakes the display when it sleeps (owner, 3 Dec 2026) and puts the setting, apps, fixture, scale and snapshot back.
export MSYS_NO_PATHCONV=1
S=$1; OUT=$2; TAG=$3; PY=${PYTHON:-"/c/Python 3/python.exe"}; D=/data/local/tmp/vqa
node tools/adb_mcp/guard.js check-target "$S" | grep -q '"qaInstallAllowed":true' || { echo "STOP: guard refused $S"; exit 2; }
adb -s "$S" shell "dumpsys power | grep -q mWakefulness=Awake || input keyevent KEYCODE_WAKEUP" # (owner 3 Dec: waking allowed)
mkdir -p "$OUT"
adb -s "$S" shell "dumpsys package com.shelf.launcher | grep -m2 -E 'versionCode|lastUpdateTime'" > "$OUT/${TAG}_production_before.txt" 2>/dev/null
for f in hw34.sh qaguard.sh; do tr -d '\r' < tools/qa/device/$f > "$OUT/.push_$f"; adb -s "$S" push "$OUT/.push_$f" $D/$f > /dev/null; rm -f "$OUT/.push_$f"; done
adb -s "$S" shell "cd $D && nohup sh hw34.sh '$TAG' '$4' '$5' '$6' '$7' '$8' '$9' > /dev/null 2>&1 &"
i=0; while [ $i -lt 96 ]; do adb -s "$S" shell "grep -q '^DONE' /sdcard/pc/$TAG/log.txt 2>/dev/null" && break; sleep 10; i=$((i+1)); done
[ $i -ge 96 ] && echo "INFRA  $TAG: no DONE within 16 min"
adb -s "$S" pull "/sdcard/pc/$TAG" "$OUT/" > /dev/null 2>&1
adb -s "$S" shell "dumpsys package com.shelf.launcher | grep -m2 -E 'versionCode|lastUpdateTime'" > "$OUT/${TAG}_production_after.txt" 2>/dev/null
cmp -s "$OUT/${TAG}_production_before.txt" "$OUT/${TAG}_production_after.txt" && echo "PASS  production app unchanged (read-only check)" || echo "FAIL  production app changed?"
grep -E "STOP|ABORT|restore" "$OUT/$TAG/log.txt"
"$PY" -X utf8 tools/qa/tools/hw34cmp.py "$OUT/$TAG"
