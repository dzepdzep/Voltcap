# D408 Green core header on a longer category (802 re-run finding) - LEVEL 1, the QA app only.
# Device side:  cd /data/local/tmp/vqa && sh g4disc.sh TAG
# Disc station (session-only preview, settings snapshot restored) with a Game Boy cartridge game, a PS1 game and the PS2 game in
# front, each by the QA game hook (no key); a screenshot + QaClip dump per game. Aborts with nothing pressed if the QA app isn't
# the resumed activity. Never touches com.shelf.launcher.
P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; A="am start -n $P/com.shelf.launcher.MainActivity"
TAG=${1:?tag}; O=/data/local/tmp/vqa/out; mkdir -p $O
dumpsys power | grep -q mWakefulness=Awake || { echo "STOP: display asleep - nothing done"; exit 3; }
dumpsys window | grep -qE "isKeyguardShowing=true" && { echo "STOP: locked - nothing done"; exit 3; }
restore() { $A --es voltcap_test_scale off > /dev/null 2>&1; $A --es voltcap_test_snapshot restore > /dev/null 2>&1; sleep 1; $A --ez voltcap_test_preview false > /dev/null 2>&1; sleep 1
  sh vqa.sh hooks off > /dev/null 2>&1; echo "restored: snapshot back, preview off, hooks paused"; }
fgq() { case "$(dumpsys activity activities | grep -m1 'ResumedActivity: ')" in *" $P/"*) ;; *) echo "ABORT: the QA app is not in front - nothing pressed"; restore; exit 2;; esac; }
touch $F/qa_nolaunch
sh vqa.sh hooks on > /dev/null 2>&1
sh qafresh.sh || { echo "ABORT: no fresh QA app on its home - nothing more pressed"; restore; exit 2; }
fgq
$A --es voltcap_test_snapshot save > /dev/null 2>&1; sleep 1
$A --ez voltcap_test_preview true > /dev/null 2>&1; sleep 2
$A --es voltcap_test_layout GREENCORE > /dev/null 2>&1; sleep 4; $A --es voltcap_test_gcpage GAMES > /dev/null 2>&1; sleep 2
for g in "Tetris_(World)"; do
  fgq
  $A --es voltcap_test_game "$g" > /dev/null 2>&1; sleep 5; $A --es voltcap_test_scale "font=1.3,density=1.15" > /dev/null 2>&1; sleep 3
  fgq
  n=${TAG}_$(echo "$g" | cut -d_ -f1)
  screencap -p $O/$n.png
  rm -f $F/qa_clip/$n.json; echo "$n" > $F/qa_clip_req; chmod 666 $F/qa_clip_req
  i=0; while [ ! -s $F/qa_clip/$n.json ] && [ $i -lt 40 ]; do sleep 0.25; i=$((i + 1)); done
  cp $F/qa_clip/$n.json $O/ 2>/dev/null && echo "shot $n" || echo "shot $n (no dump)"
done
restore
