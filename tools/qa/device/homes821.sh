#!/system/bin/sh
# Update 821 (owner 24 Dec: "I can't test anything now, automate what you can"): a picture tour of the REAL app - isolated QA app
# ONLY (com.shelf.launcher.qa), stand-in library, launches blocked, preview only (nothing saved). Made for the emulator at a
# handheld's own screen (Retroid Pocket Nova 1280x960), works the same on a USB handheld.
# Per layout: the first game, a few games on, two rows down, the last game (Endless off), a console with one game, the game
# window; each with QaClip's own dump. Never wakes / unlocks a device; keys only while the QA app has the focus.
#   sh homes821.sh run TAG SCALE "LAYOUTS"      SCALE: off | font=1.3,density=1.15        -> /sdcard/pc/TAG (log.txt ends DONE)
#   sh homes821.sh restore TAG
P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; MODE=$1; TAG=$2; OUT=/sdcard/pc/$TAG; L=$OUT/log.txt
D=$(dirname "$0")
A() { am start -n $P/com.shelf.launcher.MainActivity "$@" > /dev/null 2>&1; }
log() { echo "$(date +%T) $*" >> $L; }
if [ "$MODE" = restore ]; then
  A --es voltcap_test_scale off --es voltcap_test_fixture off --es voltcap_test_artfix off; sleep 1.5
  A --ez voltcap_test_preview false; sleep 1; A --es voltcap_test_snapshot restore; sleep 3
  log "restore verify: $(cut -c1-60 $F/voltcap_test_snapshot_verify.txt 2>/dev/null)"; exit 0
fi
SC=$3; LAYS=$4
rm -rf $OUT; mkdir -p $OUT
QA_MAX_S=${QA_MAX_S:-900}; . $D/qaguard.sh
fail() { log "STOP $*"; log DONE; exit 3; }
fg() { for w in 1 2 3 4; do case "$(dumpsys window | grep mCurrentFocus | tail -1)" in *com.shelf.launcher.qa*) return 0;; esac; sleep 0.7; done; fail "the QA app lost the focus - nothing more pressed"; }
k() { fg; input keyevent KEYCODE_$1; sleep ${2:-0.35}; }
shot() { screencap -p $OUT/$1.png; echo "${TAG}_$1" > $F/qa_clip_req; chmod 666 $F/qa_clip_req; i=0
  while [ ! -s $F/qa_clip/${TAG}_$1.json ] && [ $i -lt 25 ]; do sleep 0.2; i=$((i + 1)); done; }
dumpsys power | grep -q "mWakefulness=Awake" || fail "asleep - not woken"
pm path $P > /dev/null 2>&1 || fail "$P not installed"
touch $F/qa_nolaunch
si=$(sh $D/standins.sh); log "$si"
case "$si" in standins=0*) fail "INFRA: no stand-in library";; esac
A --ez voltcap_test_fixture_roms true --ez voltcap_test_nolaunch true; sleep 6
A --es voltcap_test_snapshot save; sleep 2
A --es voltcap_test_artfix "delay=0"; sleep 3
A --es voltcap_test_fixture "names=real,art=${QA_ART:-covers},meta=real"; sleep 2
A --es voltcap_test_scale "$SC"; sleep 2
A --ez voltcap_test_preview true; A --es voltcap_test_loop false; sleep 1
log "setup done scale=$SC layouts=$(echo $LAYS | wc -w) size=$(wm size | tr '\n' ' ') density=$(wm density | tr '\n' ' ')"
for lay in $LAYS; do
  # LAYOUT@LOOK: the layout in one card art (voltcap_test_look), e.g. CLASSIC@DISC
  n=$(echo $lay | tr '@' '_'); base=${lay%@*}
  [ "$(date +%s)" -lt $((QA_T_END - 30)) ] || { log "time limit - $lay and later NOT TESTED"; break; }
  A --ez voltcap_test_preview true
  A --es voltcap_test_layout $base; sleep 2.5
  [ "$lay" = "$base" ] || { A --es voltcap_test_look "${lay#*@}"; sleep 1.5; }
  A --es voltcap_test_category ALL; sleep 1.5
  shot ${n}_1first
  k DPAD_RIGHT; k DPAD_RIGHT; k DPAD_RIGHT; k DPAD_RIGHT; sleep 1; shot ${n}_2mid
  k DPAD_DOWN; k DPAD_DOWN; sleep 1; shot ${n}_3down
  A --es voltcap_test_game "Crazy Taxi"; sleep 2; shot ${n}_4one
  A --es voltcap_test_category ALL; sleep 1; A --ez voltcap_test_window true; sleep 2.2; shot ${n}_5win
  k BUTTON_B 0.9
  log "$lay done"
done
cp $F/qa_clip/${TAG}_* $OUT/ 2>/dev/null
log "run done fatal=$(logcat -d -b crash | grep -c 'FATAL EXCEPTION')"
echo DONE >> $L
