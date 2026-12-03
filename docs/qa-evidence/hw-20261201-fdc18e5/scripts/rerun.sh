#!/bin/sh
# S1 / S2 re-run driver (LEVEL 1, QA app only): one sb2run per suite (run PREFIX_suite), each preceded by a guard check,
# `am start` of the QA package and a wake if the display slept (no keyguard). pushqa (sed -i in the shared tree) is serialised
# across the parallel device runs with a mkdir lock held until sb2run prints its "pushqa:" line.
# Usage (worktree root): sh rerun.sh SERIAL PREFIX "suite suite ..."
export MSYS_NO_PATHCONV=1 PYTHON="/c/Python 3/python.exe"
S=$1; PFX=$2; SUITES=$3; P=com.shelf.launcher.qa; L=qa-out/.pushlock; mkdir -p qa-out
for su in $SUITES; do
  node tools/adb_mcp/guard.js check-target "$S" > /dev/null 2>&1 || { echo "[$PFX] GUARD REFUSED $S - stop"; exit 2; }
  adb -s "$S" shell "dumpsys window | grep -qE 'isKeyguardShowing=true' && echo LOCKED" | grep -q LOCKED && { echo "[$PFX] locked - stop"; exit 3; }
  adb -s "$S" shell "am start -n $P/com.shelf.launcher.MainActivity > /dev/null 2>&1; sleep 2; dumpsys power | grep -q mWakefulness=Awake || input keyevent KEYCODE_WAKEUP"
  sleep 2
  n=0; until mkdir "$L" 2> /dev/null; do sleep 2; n=$((n+1)); [ $n -gt 300 ] && { echo "[$PFX] lock timeout"; exit 2; }; done
  log=qa-out/${PFX}_${su}_console.txt
  echo "[$PFX] $(date +%H:%M:%S) start $su"
  sh tools/qa/tools/sb2run.sh "$S" "${PFX}_$su" "$su" > "$log" 2>&1 &
  pid=$!; n=0
  until grep -q "pushqa:\|STOP\|push failed\|CR still" "$log" 2> /dev/null || ! kill -0 $pid 2> /dev/null || [ $n -gt 120 ]; do sleep 1; n=$((n+1)); done
  rmdir "$L"
  # KONKR screen timeout is 60 s: until qafresh has run (fresh_<suite>.txt written), wake the display if it fell asleep
  n=0; until [ -s "qa-out/${PFX}_$su/fresh_$su.txt" ] || ! kill -0 $pid 2> /dev/null || [ $n -gt 90 ]; do
    adb -s "$S" shell "dumpsys power | grep -q mWakefulness=Awake || input keyevent KEYCODE_WAKEUP" 2> /dev/null; sleep 1; n=$((n+1)); done
  wait $pid; e=$?
  echo "[$PFX] $(date +%H:%M:%S) end $su exit=$e :: $(grep -c '^PASS' qa-out/${PFX}_$su/RESULT.txt 2> /dev/null) PASS / $(grep -vc '^PASS' qa-out/${PFX}_$su/RESULT.txt 2> /dev/null) other"
done
adb -s "$S" shell "dumpsys package com.shelf.launcher | grep -m2 -E 'versionCode|lastUpdateTime'"
echo "[$PFX] ALL DONE"
