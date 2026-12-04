#!/bin/sh
# Settings category strip, touch: opened the user's way (Select on the home, focus on its first tab), then swipe right-to-left at the
# strip's height and back. x1.0 / x1.3 (SC_LIST). LEVEL 1, QA app, INJECTED keys + adb swipes; A is never pressed; qa_nolaunch set.
SC_LIST=${3:-"x10 x13"}; PY=${PYTHON:-"/c/Python 3/python.exe"}; W=${W:?screen width}
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 6; picker
for sc in $SC_LIST; do
  case $sc in x10) A --es voltcap_test_scale off;; *) A --es voltcap_test_scale "font=1.3,density=1.15";; esac; sleep 3
  key BUTTON_SELECT 2.5; clip set_${sc}_open; shot set_${sc}_open
  y=$("$PY" -X utf8 qa-out/stripgrade.py --y "$O/set_${sc}_open.json")
  if [ -n "$y" ]; then
    wake; fgq && adb -s "$S" shell input swipe $((W*8/10)) $y $((W*2/10)) $y 350; echo "swipe $sc y$y" >> "$O/log.txt"; sleep 1.5; clip set_${sc}_swipe; shot set_${sc}_swipe
    wake; fgq && adb -s "$S" shell input swipe $((W*2/10)) $y $((W*8/10)) $y 350; sleep 1.5; clip set_${sc}_swipeback; shot set_${sc}_swipeback
  else echo "no strip y for $sc" >> "$O/log.txt"; fi
  key BUTTON_B 2; picker
done
A --es voltcap_test_scale off; sleep 1; adb -s "$S" shell "rm -f $F/qa_nolaunch"; echo "setswipe2 done $S" | tee -a "$O/log.txt"
