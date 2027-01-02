#!/system/bin/sh
# Update 911: Volt Museum in the REAL app with its own OpenGL ES - isolated QA app ONLY (com.shelf.launcher.qa), made-up masteries
# (voltcap_test_museum), launches blocked, nothing saved. For the emulator and for a USB handheld alike. Never wakes / unlocks a
# device; keys only while the QA app has the focus. The leave-and-come-back step (Home) runs on an emulator only.
#   sh museum911.sh run TAG [N]     -> /sdcard/pc/TAG (pictures, qalog.txt with the pace; log.txt ends DONE)
#   sh museum911.sh restore TAG
P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; MODE=$1; TAG=$2; N=${3:-12}; OUT=/sdcard/pc/$TAG; L=$OUT/log.txt
D=$(dirname "$0")
A() { am start -n $P/com.shelf.launcher.MainActivity "$@" > /dev/null 2>&1; }
log() { echo "$(date +%T) $*" >> $L; }
if [ "$MODE" = restore ]; then
  A --ei voltcap_test_museum 0 --es voltcap_test_museum_quality off; sleep 1; A --es voltcap_test_fixture off --es voltcap_test_artfix off; sleep 1; A --ez voltcap_test_preview false; sleep 1
  A --es voltcap_test_snapshot restore; sleep 3
  log "restore verify: $(cut -c1-60 $F/voltcap_test_snapshot_verify.txt 2>/dev/null)"; exit 0
fi
rm -rf $OUT; mkdir -p $OUT
QA_MAX_S=${QA_MAX_S:-300}; . $D/qaguard.sh
fail() { log "STOP $*"; log DONE; exit 3; }
fg() { for w in 1 2 3 4; do case "$(dumpsys window | grep mCurrentFocus | tail -1)" in *com.shelf.launcher.qa*) return 0;; esac; sleep 0.7; done; fail "the QA app lost the focus - nothing more pressed"; }
k() { fg; input keyevent KEYCODE_$1; sleep ${2:-0.35}; }
shot() { screencap -p $OUT/$1.png; }
last() { logcat -d -s VoltcapQA | grep "museum room=" | tail -1 | sed 's/.*museum room/room/'; }
sheet() { logcat -d -s VoltcapQA | grep "museum sheet=" | tail -1 | sed 's/.*museum sheet/sheet/'; }
drawn() { last | sed 's/.*drawn=\([0-9]*\).*/\1/'; }
dumpsys power | grep -q "mWakefulness=Awake" || fail "asleep - not woken"
pm path $P > /dev/null 2>&1 || fail "$P not installed"
touch $F/qa_nolaunch $F/voltcap_test_hooks
si=$(sh $D/standins.sh); log "$si"
A --ez voltcap_test_fixture_roms true --ez voltcap_test_nolaunch true; sleep 6
A --es voltcap_test_snapshot save; sleep 2
A --es voltcap_test_artfix "delay=0"; sleep 2
A --es voltcap_test_fixture "names=real,art=${QA_ART:-covers},meta=real"; sleep 2
A --ez voltcap_test_preview true; sleep 1
fg
A --ei voltcap_test_museum $N; sleep 9; shot 1in
log "opened: $(last) $(sheet)"
[ -n "$(last)" ] || fail "the museum did not open"
# (917: the first picture was one flat colour once and the run still passed. Nothing pressed, a few seconds on: the room must stand there by itself.)
sleep 4; date +%T.%N > $OUT/opening.txt; shot 1still; logcat -d -v time -s VoltcapQA | grep museum | head -8 >> $OUT/opening.txt
log "left alone: $(last)"
s=$(wm size | tail -1 | sed 's/.*: //'); a=${s%x*}; b=${s#*x}; if [ $a -gt $b ]; then W=$a; H=$b; else W=$b; H=$a; fi
fg; input swipe $((W * 6 / 10)) $((H / 2)) $((W * 4 / 10)) $((H / 2)) 900; sleep 1; shot 2turned
for i in 1 2 3; do k BUTTON_R1 2.4; done; shot 3third
log "after three R1: $(last)"
k BUTTON_A 1.6; shot 4card; log "A: $(sheet)"; k BUTTON_B 1.4
k BUTTON_Y 1.6; shot 5volt; k BUTTON_Y 1
k BUTTON_X 1.4; shot 6map; log "X: $(sheet)"; k BUTTON_B 1.2
# 955: the last room of the map (your consoles), then back into the wing of finished and most played games.
k BUTTON_X 1.4; i=0; while [ $i -lt 14 ]; do k DPAD_DOWN 0.2; i=$((i + 1)); done; shot 6rooms; k DPAD_CENTER 3; shot 8consoles; log "last room: $(last) $(sheet)"
k BUTTON_R1 2.4; shot 8console; k BUTTON_A 1.6; shot 8consolecard; log "A: $(sheet)"; k BUTTON_B 1.4
i=0; while [ $i -lt 3 ]; do k BUTTON_L1 2.6; i=$((i + 1)); done; shot 8finished; log "three L1: $(last)"
k BUTTON_X 1.4; i=0; while [ $i -lt 14 ]; do k DPAD_UP 0.2; i=$((i + 1)); done; k DPAD_DOWN 0.3; k DPAD_CENTER 3; log "first hall: $(last) $(sheet)"
i=0; while [ $i -lt 5 ]; do k BUTTON_R1 1.1; i=$((i + 1)); done
log "moving: $(last)"
fg; input keyevent --longpress KEYCODE_DPAD_UP; sleep 2.2; log "D-pad up held: $(last)"
for q in LIGHT FULL; do
  A --es voltcap_test_museum_quality $q; sleep 5; shot 9$q
  i=0; while [ $i -lt 4 ]; do k BUTTON_L1 1.2; i=$((i + 1)); done; log "$q: $(last)"
  i=0; while [ $i -lt 4 ]; do k BUTTON_R1 1.2; i=$((i + 1)); done
done
A --es voltcap_test_museum_quality off; sleep 4
sleep 4; r1=$(drawn); sleep 6; r2=$(drawn); log "rest: drawn $r1 -> $r2 in 6 s"
if [ "$(getprop ro.kernel.qemu)" = 1 ] || [ "$(getprop ro.boot.qemu)" = 1 ]; then
  fg; input keyevent KEYCODE_HOME; sleep 3; A; sleep 4; shot 7back; log "back from Home: $(last)"
fi
log "memory: $(dumpsys meminfo $P | grep -m1 'TOTAL PSS' | tr -s ' ')"
k BUTTON_B 2; shot 8closed
c1=$(logcat -d -s VoltcapQA | grep -c "museum room="); sleep 5; c2=$(logcat -d -s VoltcapQA | grep -c "museum room=")
log "closed: lines $c1 -> $c2"
logcat -d -s VoltcapQA | grep "museum" > $OUT/qalog.txt
log "run done fatal=$(logcat -d -b crash | grep -c 'FATAL EXCEPTION')"
echo DONE >> $L
