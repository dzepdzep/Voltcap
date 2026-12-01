#!/bin/sh
# Fresh QA-app process, then one sb2run suite. QA package only: force-stop + start com.shelf.launcher.qa, clear the
# "Who's playing?" picker with B (Keep Player - changes nothing) only while the QA app has the focus; else stop with nothing pressed.
# Usage (worktree root): sh fresh.sh SERIAL RUN "SUITES"
export MSYS_NO_PATHCONV=1
S=$1; RUN=$2; SUITES=$3; P=com.shelf.launcher.qa
export PATH="/c/Users/User/AppData/Local/Temp/claude/0d3bfc10779adf49/ad414237-9733-492a-9587-bd02e0ef77dc/scratchpad/bin:$PATH"
node tools/adb_mcp/guard.js check-target "$S" | grep -q '"qaInstallAllowed":true' || { echo "STOP: guard refused $S"; exit 2; }
adb -s "$S" shell dumpsys window | grep -qE "isKeyguardShowing=true" && { echo "STOP: $S locked - nothing pressed"; exit 3; }
adb -s "$S" shell am force-stop $P
adb -s "$S" shell am start -n $P/com.shelf.launcher.MainActivity > /dev/null; sleep 2
# a sleeping display (60 s timeout on the KONKR): WAKEUP only while asleep - it is consumed by the system, never sent to an app
adb -s "$S" shell dumpsys power | grep -q "mWakefulness=Awake" || { adb -s "$S" shell input keyevent KEYCODE_WAKEUP; echo "woke $S"; }
sleep 5
adb -s "$S" shell dumpsys power | grep -q "mWakefulness=Awake" || { echo "STOP: $S display still asleep - nothing pressed"; exit 3; }
for i in 1 2; do
  st=$(adb -s "$S" shell 'cd /data/local/tmp/vqa && sh ./picker.sh 2>/dev/null' | tr -d '\r')
  [ "$st" = HOME ] && break
  foc=$(adb -s "$S" shell dumpsys window | grep -m1 mCurrentFocus)
  case "$st:$foc" in PICKER*" $P/"*) adb -s "$S" shell input keyevent KEYCODE_BUTTON_B; sleep 3;;
    *) echo "STOP: $S not on the QA home ($st; $foc) - nothing pressed"; exit 3;; esac
done
[ "$st" = HOME ] || { echo "STOP: $S still not HOME ($st)"; exit 3; }
echo "fresh QA process on $S, HOME"
sh tools/qa/tools/sb2run.sh "$S" "$RUN" "$SUITES"
