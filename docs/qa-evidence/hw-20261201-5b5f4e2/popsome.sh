#!/bin/sh
# One targeted popup-gate batch (sb2run's popgate, for chosen layouts) - LEVEL 1, QA app only.
#   sh popsome.sh SERIAL RUN "x10 x13" "LAYOUTS"      (project root, Git Bash; the QA APK already installed)
# Same device scripts and graders as tools/qa/tools/sb2run.sh popgate: guard check, pushqa, qafresh per batch,
# pop529.sh run / restore, popclip.py + badgecheck.py. Production install state read before and after.
export MSYS_NO_PATHCONV=1
S=${1:?serial}; RUN=${2:?run}; SCALES=${3:?scales}; LAYS=${4:?layouts}
D=/data/local/tmp/vqa; OUT=qa-out/$RUN; mkdir -p "$OUT"; R="$OUT/RESULT.txt"; : > "$R"; QAF=/sdcard/Android/data/com.shelf.launcher.qa/files
PY="/c/Python 3/python.exe"; rc=0
line() { echo "$1" >> "$R"; echo "$1"; }
grade() { if [ "$2" = 0 ]; then line "PASS  $1"; else line "FAIL/INFRA (exit $2)  $1"; rc=1; fi; }
node tools/adb_mcp/guard.js check-target "$S" | grep -q '"qaInstallAllowed":true' || { echo "STOP: guard refused $S"; exit 2; }
prod() { adb -s "$S" shell dumpsys package com.shelf.launcher | grep -E "versionCode=|lastUpdateTime=" | head -2 | tr -d '\r' | tr -s ' '; }
prod > "$OUT/production_before.txt"
sh tools/qa/tools/pushqa.sh "$S" || exit 2
pullpc() { mkdir -p "$OUT/$1"; adb -s "$S" pull "/sdcard/pc/$1/." "$OUT/$1" > /dev/null 2>&1
  adb -s "$S" shell "ls $QAF/qa_clip/ | grep '^$1_'" | tr -d '\r' | while read -r f; do
    mkdir -p "$OUT/$1/qa_clip"; adb -s "$S" pull "$QAF/qa_clip/$f" "$OUT/$1/qa_clip/$f" > /dev/null; done; }
waitdone() { i=0; while [ $i -lt $(( $2 * 6 )) ]; do adb -s "$S" shell "grep -q '^DONE' /sdcard/pc/$1/log.txt 2>/dev/null" && return 0; sleep 10; i=$((i + 1)); done; return 1; }
for sx in $SCALES; do
  sc=$([ $sx = x13 ] && echo "font=1.3,density=1.15" || echo off)
  tg=${RUN}_pop$sx
  adb -s "$S" shell "cd $D && sh qafresh.sh" > "$OUT/fresh_$sx.txt" 2>&1 || { line "INFRA  $sx: the QA app could not be started fresh"; rc=1; continue; }
  adb -s "$S" shell "cd $D && sh pop529.sh run $tg '$sc' '$LAYS' OWN"
  waitdone "$tg" 15 || line "INFRA  popup gate $sx: no DONE within 15 min"
  adb -s "$S" shell "cd $D && sh pop529.sh restore $tg"
  pullpc "$tg"; pullpc "${tg}_w"
  "$PY" tools/qa/tools/popclip.py "$OUT/$tg" --ledger tools/qa/builds.json --json "$OUT/${tg}_popclip.json" --md "$OUT/${tg}_popclip.md" > "$OUT/${tg}_popclip.txt" 2>&1; grade "popup gate $sx ($LAYS ) (popclip)" $?
  "$PY" tools/qa/tools/badgecheck.py "$OUT/$tg" --gap-dp 6 > "$OUT/${tg}_badgecheck.txt" 2>&1; grade "popup gate $sx: badges (badgecheck)" $?
done
prod > "$OUT/production_after.txt"
if cmp -s "$OUT/production_before.txt" "$OUT/production_after.txt"; then line "PASS  production app unchanged (read-only check)"; else line "FAIL  production app install state changed"; rc=1; fi
exit $rc
