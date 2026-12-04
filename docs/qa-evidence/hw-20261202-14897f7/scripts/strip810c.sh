#!/bin/sh
# 810 shared strip on the other screens D475 names (Live tiles, Stacks, Spotlight) - LEVEL 1, QA app only, INJECTED gamepad keys
# through oc.sh's fgq (QA app resumed, else STOP). R2 x8 then L2 x8 per layout and scale, a QaClip dump after every press.
# Usage (worktree root): W=<screen width> sh qa-out/strip810c.sh SERIAL OUTDIR "x10 x13 x13c"
SC_LIST=${3:-"x10 x13 x13c"}; PYTHON=${PYTHON:-"/c/Python 3/python.exe"}
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 3; picker
scale() { case $1 in x10) A --es voltcap_test_scale off;; *) A --es voltcap_test_scale "font=1.3,density=1.15";; esac; sleep 2
          case $1 in x13c) A --es voltcap_test_status "'notes=3,pads=2,points=12345,trophy=2,batt=14,wifi=1'"; sleep 1;; *) A --es voltcap_test_status off;; esac; }
seq_keys() { i=1; while [ $i -le $3 ]; do key "$2" 0.5 || return 1; clip "$1_$i"; i=$((i+1)); done; }
for lay in LIVE STACKS SPOT; do
  for sc in $SC_LIST; do
    A --es voltcap_test_layout $lay; sleep 3; scale $sc; clip "${lay}_${sc}_0"; shot "${lay}_${sc}_0"
    seq_keys "${lay}_${sc}_R2" BUTTON_R2 8; shot "${lay}_${sc}_R2end"; seq_keys "${lay}_${sc}_L2" BUTTON_L2 8; shot "${lay}_${sc}_L2end"
  done
done
A --es voltcap_test_status off; A --es voltcap_test_scale off; sleep 1
adb -s "$S" shell "rm -f $F/qa_nolaunch"
echo "strip810c done $S" | tee -a "$O/log.txt"
