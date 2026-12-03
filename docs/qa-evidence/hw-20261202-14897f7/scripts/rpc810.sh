#!/bin/sh
# 810 RP Classic follow-up (LEVEL 1, QA app only, INJECTED keys / adb swipes / HOOKS - never a physical-controller claim):
# strips (Settings, Library, Pocket Quest), Settings swipe + first press, Live / Stacks / Spotlight strips, D456 reveal; then restore.
S=MC94516AQF091001112; export W=1240; cd "$(dirname "$0")/.." || exit 2
sh tools/qa/tools/ownerprep.sh $S home > qa-out/rpc810_prep.txt 2>&1 || { echo "prep failed"; exit 2; }
for step in "strip810.sh qa-out/strip_rpc" "setswipe2.sh qa-out/setswipe_rpc" "selfirst.sh qa-out/selfirst_rpc" "strip810c.sh qa-out/strip_rpc_c" "d456reveal.sh qa-out/d456_rpc"; do
  set -- $step; date +%T; echo "== $1"
  timeout 900 sh qa-out/$1 $S $2 > $2.txt 2>&1; echo "$1 exit $?"
  grep -q "STOP" $2/log.txt 2>/dev/null && { echo "STOP seen in $1 - ending"; break; }
done
sh tools/qa/tools/ownerprep.sh $S restore > qa-out/rpc810_restore.txt 2>&1; echo "restore $?"
adb -s $S shell "rm -f /sdcard/Android/data/com.shelf.launcher.qa/files/qa_nolaunch"
date +%T; echo "RPC810 ALL DONE"
