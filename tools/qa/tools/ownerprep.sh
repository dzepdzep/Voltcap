#!/bin/sh
# VoltCap QA (801) - put the isolated QA app in the state one of the owner's hands-on checks needs, so the owner only connects the
# pad / presses / looks (docs/qa-evidence/hw-20261201-ca32d9a/OWNER_CHECKS.md). From the project root, Git Bash:
#   sh tools/qa/tools/ownerprep.sh SERIAL d252              Classic home, test hooks off (the real first-press path)
#   sh tools/qa/tools/ownerprep.sh SERIAL hw41 [LAYOUT]     Status Bar 2.0 ON on LAYOUT (ARCADE default; CASEFLOW, NIGHT, BAR)
#   sh tools/qa/tools/ownerprep.sh SERIAL home              Classic home, hooks off (HW-32 alignment, D67 big logo)
#   sh tools/qa/tools/ownerprep.sh SERIAL restore           the QA app's settings as they were before the first prep
# LEVEL 1: guard.js check-target first; then only intents to com.shelf.launcher.qa (its test hooks, its own settings snapshot) -
# never a key into an app, never the owner's Voltcap, no system setting. The first prep saves the QA app's settings snapshot once
# (a marker file keeps later preps from overwriting it); 'restore' puts it back and leaves the QA app in front with hooks off.
export MSYS_NO_PATHCONV=1
S=${1:?serial}; C=${2:?check}; L=${3:-ARCADE}
P=com.shelf.launcher.qa; D=/data/local/tmp/vqa; F=/sdcard/Android/data/$P/files
cd "$(dirname "$0")/../../.." || exit 2
node tools/adb_mcp/guard.js check-target "$S" | grep -q '"qaInstallAllowed":true' || { echo "STOP: $S refused by guard.js - nothing done"; exit 2; }
adb -s "$S" shell pm path $P > /dev/null 2>&1 || { echo "STOP: $P not installed on $S - nothing done"; exit 2; }
case "$C" in d252|hw41|home|restore) ;; *) echo "usage: ownerprep.sh SERIAL d252|hw41 [LAYOUT]|home|restore"; exit 2;; esac
case "$L" in *[!A-Z_]*) echo "STOP: layout '$L' is not a layout name"; exit 2;; esac
sh tools/qa/tools/pushqa.sh "$S" > /dev/null || exit 2
A="am start -n $P/com.shelf.launcher.MainActivity"
# (the display: woken only when asleep - the KONKR sleeps after 60 s; a locked device stops here)
adb -s "$S" shell "dumpsys power | grep -q mWakefulness=Awake || input keyevent KEYCODE_WAKEUP"
adb -s "$S" shell "dumpsys window | grep -q isKeyguardShowing=true" && { echo "STOP: $S is locked - unlock it, then run this again"; exit 3; }
# the QA app fresh with its hooks on (qafresh: in front on its home, else it stops with nothing pressed)
adb -s "$S" shell "cd $D && sh vqa.sh hooks on > /dev/null 2>&1; sh qafresh.sh" | grep -E "qafresh:|STOP|ABORT" || true
adb -s "$S" shell "dumpsys activity activities | grep -m1 'ResumedActivity: '" | grep -q " $P/" || { echo "STOP: the QA app is not in front - nothing done"; exit 2; }
if [ "$C" = restore ]; then
  adb -s "$S" shell "$A --es voltcap_test_snapshot restore > /dev/null 2>&1; sleep 1; $A --ez voltcap_test_preview false > /dev/null 2>&1; rm -f $F/ownerprep_snapshot"
else
  adb -s "$S" shell "[ -f $F/ownerprep_snapshot ] || { $A --es voltcap_test_snapshot save > /dev/null 2>&1; sleep 1; touch $F/ownerprep_snapshot; }"
  case "$C" in
    d252|home) adb -s "$S" shell "$A --es voltcap_test_layout CLASSIC > /dev/null 2>&1" ;;
    hw41) adb -s "$S" shell "$A --es voltcap_test_pref status_v2_preview=true > /dev/null 2>&1; sleep 1; $A --es voltcap_test_layout $L > /dev/null 2>&1" ;;
  esac
fi
sleep 2
# hooks off again: the check runs on the app's own code paths (restarts the QA app on its home)
adb -s "$S" shell "cd $D && sh vqa.sh hooks off > /dev/null 2>&1; sleep 2; $A > /dev/null 2>&1"
sleep 3
what="the QA app in front"; [ "$C" = hw41 ] && what="$what, Status Bar 2.0 ON, layout $L"
adb -s "$S" shell "dumpsys activity activities | grep -m1 'ResumedActivity: '" | grep -q " $P/" && echo "ownerprep: $C ready on $S - $what" \
  || { echo "ownerprep: done, but the QA app is not in front - start it from the app drawer (Voltcap QA)"; exit 1; }
