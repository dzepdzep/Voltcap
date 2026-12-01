#!/bin/sh
# Popup gate in batches small enough to finish under the device script's 15-minute cap (RP Classic ~70 s / layout).
# Same steps as sb2run.sh popgate(): guard check, pop529.sh run (detached, ends its log with DONE), restore, pull, popclip, badgecheck.
# Usage (worktree root, Git Bash): sh popbatch.sh SERIAL RUN SCALE(x13|x10) "LAYOUTS" [BATCH_SIZE]
export MSYS_NO_PATHCONV=1
S=${1:?serial}; RUN=${2:?run}; SC=${3:?x13|x10}; LAYS=${4:?layouts}; N=${5:-10}
D=/data/local/tmp/vqa; OUT=qa-out/$RUN; mkdir -p "$OUT"; R="$OUT/RESULT.txt"; : > "$R"
QAF=/sdcard/Android/data/com.shelf.launcher.qa/files
sca=$([ "$SC" = x13 ] && echo "font=1.3,density=1.15" || echo off)
line() { echo "$1" >> "$R"; echo "$1"; }
rc=0
t=$(node tools/adb_mcp/guard.js check-target "$S") || { echo "STOP: guard check failed"; exit 2; }
echo "$t" | grep -q '"qaInstallAllowed":true' || { echo "STOP: $S refused by guard.js: $t"; exit 2; }
prod() { adb -s "$S" shell dumpsys package com.shelf.launcher | grep -E "versionCode=|lastUpdateTime=" | head -2 | tr -d '\r' | tr -s ' '; }
prod > "$OUT/production_before.txt"
adb -s "$S" shell dumpsys package com.shelf.launcher.qa | grep -m2 -E "versionName=|lastUpdateTime=" | tr -d '\r' > "$OUT/qa_build.txt"
waitdone() { i=0; while [ $i -lt $(( $2 * 6 )) ]; do adb -s "$S" shell "grep -q '^DONE' /sdcard/pc/$1/log.txt 2>/dev/null" && return 0; sleep 10; i=$((i + 1)); done; return 1; }
pullpc() { mkdir -p "$OUT/$1"; adb -s "$S" pull "/sdcard/pc/$1/." "$OUT/$1" > /dev/null 2>&1
  adb -s "$S" shell "ls $QAF/qa_clip/ | grep '^$1_'" | tr -d '\r' | while read -r f; do
    mkdir -p "$OUT/$1/qa_clip"; adb -s "$S" pull "$QAF/qa_clip/$f" "$OUT/$1/qa_clip/$f" > /dev/null; done; }
b=0; set -- $LAYS
while [ $# -gt 0 ]; do
  b=$((b + 1)); lays=""; k=0
  while [ $# -gt 0 ] && [ $k -lt $N ]; do lays="$lays $1"; shift; k=$((k + 1)); done
  lays=${lays# }; tg=${RUN}_pop${SC}b$b
  line "INFO  batch $b: $lays"
  # display asleep between batches: bring the QA app (QA package only) to the front, then WAKEUP (consumed by the system)
  adb -s "$S" shell dumpsys power | grep -q "mWakefulness=Awake" || { adb -s "$S" shell am start -n com.shelf.launcher.qa/com.shelf.launcher.MainActivity > /dev/null; sleep 2; adb -s "$S" shell input keyevent KEYCODE_WAKEUP; sleep 3; line "INFO  woke the display before batch $b"; }
  adb -s "$S" shell "cd $D && sh pop529.sh run $tg '$sca' '$lays' OWN"
  waitdone "$tg" 16 || { line "INFRA  popup gate $SC batch $b: no DONE within 16 min"; rc=1; }
  adb -s "$S" shell "cd $D && sh pop529.sh restore $tg"
  pullpc "$tg"; pullpc "${tg}_w"
  python3 tools/qa/tools/popclip.py "$OUT/$tg" --ledger tools/qa/builds.json --json "$OUT/${tg}_popclip.json" --md "$OUT/${tg}_popclip.md" > "$OUT/${tg}_popclip.txt" 2>&1
  e=$?; [ $e = 0 ] && line "PASS  popup gate $SC batch $b (popclip)" || { line "FAIL/INFRA (exit $e)  popup gate $SC batch $b (popclip)"; rc=1; }
  python3 tools/qa/tools/badgecheck.py "$OUT/$tg" --gap-dp 6 > "$OUT/${tg}_badgecheck.txt" 2>&1
  e=$?; [ $e = 0 ] && line "PASS  popup gate $SC batch $b: badges" || { line "FAIL/INFRA (exit $e)  popup gate $SC batch $b: badges"; rc=1; }
done
prod > "$OUT/production_after.txt"
if cmp -s "$OUT/production_before.txt" "$OUT/production_after.txt"; then line "PASS  production app unchanged (read-only check)"
else line "FAIL  production app install state changed during the run - stop and report"; rc=1; fi
line "evidence label: QA ($(tr '\n' ' ' < "$OUT/qa_build.txt")) serial $S"
exit $rc
