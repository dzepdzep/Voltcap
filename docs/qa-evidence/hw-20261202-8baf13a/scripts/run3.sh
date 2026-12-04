#!/bin/sh
# S1 / S2 re-run 2 driver (LEVEL 1, QA app only): ONE sb2run with the packet's exact run name and suites.
# Before: guard check, keyguard check, `am start` of the QA package only, a wake if the display slept.
# pushqa (sed -i in the shared tree) is serialised across the two devices with a mkdir lock held until "pushqa:".
# During the run: KEYCODE_WAKEUP only while the display is asleep (KONKR screen timeout 60 s) - no other key.
# Usage (worktree root): sh run3.sh SERIAL RUN "suite suite ..."
export MSYS_NO_PATHCONV=1 PYTHON="/c/Python 3/python.exe"
S=$1; RUN=$2; SUITES=$3; P=com.shelf.launcher.qa; L=qa-out/.pushlock; mkdir -p qa-out
node tools/adb_mcp/guard.js check-target "$S" > /dev/null 2>&1 || { echo "[$RUN] GUARD REFUSED $S - stop"; exit 2; }
adb -s "$S" shell "dumpsys window | grep -qE 'isKeyguardShowing=true' && echo LOCKED" | grep -q LOCKED && { echo "[$RUN] locked - stop"; exit 3; }
adb -s "$S" shell "dumpsys power | grep -q mWakefulness=Awake || input keyevent KEYCODE_WAKEUP; sleep 1; am start -n $P/com.shelf.launcher.MainActivity > /dev/null 2>&1"
sleep 3
n=0; until mkdir "$L" 2> /dev/null; do sleep 2; n=$((n+1)); [ $n -gt 300 ] && { echo "[$RUN] lock timeout"; exit 2; }; done
log=qa-out/${RUN}_console.txt
echo "[$RUN] $(date +%H:%M:%S) start: $SUITES"
sh tools/qa/tools/sb2run.sh "$S" "$RUN" "$SUITES" > "$log" 2>&1 &
pid=$!; n=0
until grep -q "pushqa:\|STOP\|push failed\|CR still" "$log" 2> /dev/null || ! kill -0 $pid 2> /dev/null || [ $n -gt 120 ]; do sleep 1; n=$((n+1)); done
rmdir "$L"
while kill -0 $pid 2> /dev/null; do
  adb -s "$S" shell "dumpsys power | grep -q mWakefulness=Awake || input keyevent KEYCODE_WAKEUP" 2> /dev/null; sleep 3
done
wait $pid; e=$?
echo "[$RUN] $(date +%H:%M:%S) end exit=$e :: $(grep -c '^PASS' qa-out/$RUN/RESULT.txt 2> /dev/null) PASS / $(grep -vc '^PASS' qa-out/$RUN/RESULT.txt 2> /dev/null) other"
adb -s "$S" shell "dumpsys package com.shelf.launcher | grep -m2 -E 'versionCode|lastUpdateTime'"
echo "[$RUN] ALL DONE"
