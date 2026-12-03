#!/bin/sh
# Settings strip: first D-pad press (ONEPRESS) + touch swipe both ways, x1.0 / x1.3. LEVEL 1, QA app, INJECTED input.
. "$(dirname "$0")/oc.sh" "$1" "$2" || exit 2
PY=${PYTHON:-/c/Python 3/python.exe}
adb -s "$S" shell "touch $F/qa_nolaunch; cd $D && sh vqa.sh hooks on > /dev/null 2>&1"; sleep 2; A; sleep 6; picker
for sc in x10 x13; do
  case $sc in x10) A --es voltcap_test_scale off;; *) A --es voltcap_test_scale "font=1.3,density=1.15";; esac; sleep 2
  A --es voltcap_test_settings Home; sleep 5; clip set_${sc}_open; shot set_${sc}_open
  key DPAD_RIGHT 0.6; clip set_${sc}_first
  y=$("$PY" -X utf8 - "$O/set_${sc}_open.json" <<'P'
import json, sys
d = json.load(open(sys.argv[1], encoding='utf-8'))
for w in d['windows']:
    if w.get('focus'):
        f = [n for n in w['nodes'] if n.get('focused') and n.get('label')]
        if f: print(round(f[0]['shown'][1] + f[0]['shown'][3] / 2))
P
)
  if [ -n "$y" ]; then
    wake; fgq && adb -s "$S" shell input swipe $((W*8/10)) $y $((W*2/10)) $y 350; echo "swipe $sc y$y" >> "$O/log.txt"; sleep 1.5; clip set_${sc}_swipe; shot set_${sc}_swipe
    wake; fgq && adb -s "$S" shell input swipe $((W*2/10)) $y $((W*8/10)) $y 350; sleep 1.5; clip set_${sc}_swipeback; shot set_${sc}_swipeback
  else echo "no strip y for $sc" >> "$O/log.txt"; fi
  key BUTTON_B 1.5; picker
done
A --es voltcap_test_scale off; sleep 1; adb -s "$S" shell "rm -f $F/qa_nolaunch"; echo "setswipe done"
