#!/bin/sh
# 810 category-strip check (D475 Settings, D472 Library, D466 Pocket Quest) - LEVEL 1, QA app only, INJECTED input (gamepad-source
# keys + `input swipe`), never a physical-controller claim. Every key goes through oc.sh's fgq (QA app resumed, else STOP, nothing
# pressed). qa_nolaunch is set for the run (Back at the root never hands the screen to the home app; A is never pressed).
# Usage (worktree root): sh qa-out/strip810.sh SERIAL OUTDIR "x10 x13"
SC_LIST=${3:-"x10 x13"}; PYTHON=${PYTHON:-"/c/Python 3/python.exe"}; W=${W:?screen width}
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 3; picker
scale() { case $1 in x10) A --es voltcap_test_scale off;; *) A --es voltcap_test_scale "font=1.3,density=1.15";; esac; sleep 2
          case $1 in x13c) A --es voltcap_test_status "'notes=3,pads=2,points=12345,trophy=2,batt=14,wifi=1'"; sleep 1;; *) A --es voltcap_test_status off;; esac; }
seq_keys() { # seq_keys TAG KEY N  - N presses, a dump after each
  i=1; while [ $i -le $3 ]; do key "$2" 0.5 || return 1; clip "$1_$i"; i=$((i+1)); done; }
for sc in $SC_LIST; do
  # Settings > Home: the category strip under the page title (focus starts on its first tab)
  scale $sc; A --es voltcap_test_settings Home; sleep 3; clip "set_${sc}_0"; shot "set_${sc}_0"
  seq_keys "set_${sc}_R" DPAD_RIGHT 14; shot "set_${sc}_Rend"
  seq_keys "set_${sc}_L" DPAD_LEFT 14; shot "set_${sc}_Lend"
  seq_keys "set_${sc}_R1" BUTTON_R1 3; seq_keys "set_${sc}_L1" BUTTON_L1 3
  # touch: swipe the strip right-to-left at the focused tab's height
  y=$("$PYTHON" -X utf8 qa-out/stripgrade.py --y "$O/set_${sc}_0.json")
  if [ -n "$y" ]; then wake; fgq && adb -s "$S" shell input swipe $((W*8/10)) $y $((W*2/10)) $y 350; echo "swipe $y" >> "$O/log.txt"
    sleep 1.5; clip "set_${sc}_swipe"; shot "set_${sc}_swipe"
    fgq && adb -s "$S" shell input swipe $((W*2/10)) $y $((W*8/10)) $y 350; sleep 1.5; clip "set_${sc}_swipeback"; fi
  key BUTTON_B 1.5; picker
done
[ "$ONLY" = set ] || for sc in $SC_LIST x13c; do
  A --es voltcap_test_layout LIBRARY; sleep 3; scale $sc; clip "lib_${sc}_0"; shot "lib_${sc}_0"
  seq_keys "lib_${sc}_R2" BUTTON_R2 22; shot "lib_${sc}_R2end"
  seq_keys "lib_${sc}_L2" BUTTON_L2 22
  y=$("$PYTHON" -X utf8 qa-out/stripgrade.py --ylib "$O/lib_${sc}_0.json")
  if [ -n "$y" ]; then wake; fgq && adb -s "$S" shell input swipe $((W*8/10)) $y $((W*2/10)) $y 350; echo "swipe lib $y" >> "$O/log.txt"
    sleep 1.5; clip "lib_${sc}_swipe"; shot "lib_${sc}_swipe"; fi
done
[ "$ONLY" = set ] || for sc in $SC_LIST; do
  A --es voltcap_test_layout POCKET; sleep 3; scale $sc; clip "pq_${sc}_0"; shot "pq_${sc}_0"
  seq_keys "pq_${sc}_R2" BUTTON_R2 8; shot "pq_${sc}_R2end"; seq_keys "pq_${sc}_L2" BUTTON_L2 8
done
A --es voltcap_test_status off; A --es voltcap_test_scale off; sleep 1
adb -s "$S" shell "rm -f $F/qa_nolaunch"
echo "strip810 done $S" | tee -a "$O/log.txt"
