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
  A --ei voltcap_test_museum 0; sleep 1; A --ez voltcap_test_preview false; sleep 1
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
drawn() { last | sed 's/.*drawn=\([0-9]*\).*/\1/'; }
dumpsys power | grep -q "mWakefulness=Awake" || fail "asleep - not woken"
pm path $P > /dev/null 2>&1 || fail "$P not installed"
touch $F/qa_nolaunch $F/voltcap_test_hooks
A --ez voltcap_test_nolaunch true; sleep 1
A --es voltcap_test_snapshot save; sleep 2
A --ez voltcap_test_preview true; sleep 1
fg
A --ei voltcap_test_museum $N; sleep 9; shot 1in
log "opened: $(last)"
[ -n "$(last)" ] || fail "the museum did not open"
s=$(wm size | tail -1 | sed 's/.*: //'); a=${s%x*}; b=${s#*x}; if [ $a -gt $b ]; then W=$a; H=$b; else W=$b; H=$a; fi
fg; input swipe $((W * 6 / 10)) $((H / 2)) $((W * 4 / 10)) $((H / 2)) 900; sleep 1; shot 2turned
for i in 1 2 3; do k BUTTON_R1 2.4; done; shot 3third
log "after three R1: $(last)"
k BUTTON_A 1.6; shot 4card; k BUTTON_B 1.4
k BUTTON_Y 1.6; shot 5volt; k BUTTON_Y 1
k BUTTON_X 1.4; shot 6map; k BUTTON_B 1.2
i=0; while [ $i -lt 5 ]; do k BUTTON_R1 1.1; i=$((i + 1)); done
log "moving: $(last)"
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
