#!/bin/sh
# Settings opened the user's way (Select on the home), then ONE D-pad RIGHT: does the focus move one tab? x1.0 and x1.3, 2 rounds each.
# LEVEL 1, QA app, INJECTED keys (gamepad source). A is never pressed; qa_nolaunch set.
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 6; picker
for sc in x10 x13; do
  case $sc in x10) A --es voltcap_test_scale off;; *) A --es voltcap_test_scale "font=1.3,density=1.15";; esac; sleep 3
  for r in 1 2; do
    key BUTTON_SELECT 2.5; clip sel_${sc}_${r}_open; shot sel_${sc}_${r}_open
    key DPAD_RIGHT 0.8; clip sel_${sc}_${r}_first
    key DPAD_RIGHT 0.8; clip sel_${sc}_${r}_second
    key BUTTON_B 2; picker
  done
done
A --es voltcap_test_scale off; sleep 1; adb -s "$S" shell "rm -f $F/qa_nolaunch"; echo "selfirst done"
