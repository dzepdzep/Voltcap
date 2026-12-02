#!/bin/sh
# 810 Library strip wrap timing (LEVEL 1, QA app, INJECTED gamepad keys): the D-pad wrap from the last tab to 'All' -
# where is the 'All' tab 0.2 / 0.6 / 1.2 / 2.5 s after the press? Usage: sh qa-out/wrapcheck.sh SERIAL OUTDIR
PY=${PYTHON:-"/c/Python 3/python.exe"}
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 3; picker
A --es voltcap_test_layout LIBRARY; sleep 3; A --es voltcap_test_scale off; sleep 2; A --es voltcap_test_status off; sleep 1
clip w_start; shot w_start
for i in 1 2 3; do
  # walk to 'All' with L2 (no wrap), then one more L2 = the wrap to the last tab, then R2 = the wrap back to 'All'
  n=0; while [ $n -lt 24 ]; do key BUTTON_L2 0.8 || exit 1; clip "w${i}_walk"; [ "$("$PY" -X utf8 qa-out/libsel.py "$O/w${i}_walk.json" | cut -d" " -f1)" = All ] && break; n=$((n+1)); done
  key BUTTON_L2 1.5; clip "w${i}_last"; shot "w${i}_last"
  key BUTTON_R2 0.1; for t in a b c d; do clip "w${i}_back_$t"; shot "w${i}_back_$t"; done
done
A --es voltcap_test_scale off; sleep 1; adb -s "$S" shell "rm -f $F/qa_nolaunch"; echo "wrapcheck done $S" | tee -a "$O/log.txt"
