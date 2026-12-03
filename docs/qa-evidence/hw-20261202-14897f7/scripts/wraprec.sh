#!/bin/sh
# 810 Library strip wrap, recorded (LEVEL 1, QA app, INJECTED gamepad keys): R2 from the last tab back to 'All' under screenrecord,
# then L2 the other way. Usage: sh qa-out/wraprec.sh SERIAL OUTDIR
PY=${PYTHON:-"/c/Python 3/python.exe"}
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 3; picker
A --es voltcap_test_layout LIBRARY; sleep 3; A --es voltcap_test_scale off; sleep 2; A --es voltcap_test_status off; sleep 1
n=0; while [ $n -lt 24 ]; do key BUTTON_L2 0.8 || exit 1; clip w_walk; [ "$("$PY" -X utf8 qa-out/libsel.py "$O/w_walk.json" | cut -d" " -f1)" = All ] && break; n=$((n+1)); done
key BUTTON_L2 1.5
fgq || exit 1
adb -s "$S" shell "screenrecord --time-limit 6 --bit-rate 8000000 /sdcard/wrap810.mp4" & sleep 1.5
key BUTTON_R2 2.0; key BUTTON_L2 2.0; wait
adb -s "$S" pull /sdcard/wrap810.mp4 "$O/wrap810.mp4" > /dev/null; adb -s "$S" shell rm -f /sdcard/wrap810.mp4
A --es voltcap_test_scale off; sleep 1; adb -s "$S" shell "rm -f $F/qa_nolaunch"; echo "wraprec done $S" | tee -a "$O/log.txt"
