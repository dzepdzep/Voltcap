#!/bin/sh
# D456 (810): the whole status bar (the contextual reveal a controller connect brings) keeps the battery percentage; the RA points drop
# first. LEVEL 1, QA app, HOOKS only (voltcap_test_status pads=1 fakes a controller connect - not Android's input-device detection).
# Arcade + Bar at x1.0 and x1.3: a frame before, at +1 s (revealed) and at +8 s (back to the short form), with QaClip dumps.
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 6; picker
for lay in ARCADE BAR; do
  for sc in x10 x13; do
    A --es voltcap_test_layout $lay; sleep 3
    case $sc in x10) A --es voltcap_test_scale off;; *) A --es voltcap_test_scale "font=1.3,density=1.15";; esac; sleep 3
    A --es voltcap_test_status off; sleep 2; clip "${lay}_${sc}_short"; shot "${lay}_${sc}_short"
    A --es voltcap_test_status "'pads=1'"; sleep 1; shot "${lay}_${sc}_reveal1"; clip "${lay}_${sc}_reveal1"
    sleep 7; shot "${lay}_${sc}_after8"
    A --es voltcap_test_status off; sleep 1
  done
done
A --es voltcap_test_scale off; sleep 1; adb -s "$S" shell "rm -f $F/qa_nolaunch"; echo "d456reveal done $S" | tee -a "$O/log.txt"
