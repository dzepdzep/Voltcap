#!/bin/sh
# 815b recheck: Library x1.0 - after L2 back to 'All', is 'All' whole once the strip settles? R2 x6 then L2 x6; dumps 0.5 / 1.0 / 2.0 s after the press.
# LEVEL 1, QA app only, INJECTED gamepad keys through oc812.sh's fgq (QA app resumed, else STOP). 3 tries.
. "$(dirname "$0")/oc812.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 3; picker
A --es voltcap_test_scale off; A --es voltcap_test_status off; sleep 1
A --es voltcap_test_layout LIBRARY; sleep 3; clip "l_0"
for t in 1 2 3; do
  for k in 1 2 3 4 5 6; do key BUTTON_R2 0.6 || exit 1; done; for k in 1 2 3 4 5; do key BUTTON_L2 0.6 || exit 1; done; clip "l_${t}_pre"
  key BUTTON_L2 0.5 || exit 1; clip "l_${t}_05"; sleep 0.5; clip "l_${t}_10"; sleep 1; clip "l_${t}_20"; shot "l_${t}_20"
done
echo "libl2settle done $S" | tee -a "$O/log.txt"
