#!/bin/sh
# Library x1.0 touch swipe inside the strip's own room (left of the status cluster). LEVEL 1, QA app, INJECTED touch.
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 3; picker
A --es voltcap_test_layout LIBRARY; sleep 3; A --es voltcap_test_scale off; sleep 2; A --es voltcap_test_status off; sleep 1
clip lib_x10_0; shot lib_x10_0
y=$("${PYTHON:-/c/Python 3/python.exe}" -X utf8 qa-out/stripgrade.py --ylib "$O/lib_x10_0.json")
[ -n "$y" ] && { wake; fgq && adb -s "$S" shell input swipe $X1 $y $X2 $y 350; echo "swipe lib x10 $X1->$X2 y$y" >> "$O/log.txt"; sleep 1.5; clip lib_x10_swipe; shot lib_x10_swipe; }
adb -s "$S" shell "rm -f $F/qa_nolaunch"; echo "libswipe done"
