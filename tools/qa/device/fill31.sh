# VoltCap QA - HW-31 (release blocker A2): Fill the row on Dashboard / Side menu (the 772a fix) and Classic (control).
# LEVEL 1 - the isolated QA app only (com.shelf.launcher.qa). On the device:  cd /data/local/tmp/vqa && sh fill31.sh RUN [LAYOUTS]
# Fixture library, category ALL, Endless on (its default) with Fill the row ON (endless_fill_v2, saved for the run; the settings
# snapshot puts the owner's QA-app values back). Per layout: one press per key, rested (R23), L past the first game x5 then R x12,
# with a short screen recording for the owner (the highlight stays put, the games slide round, never a jump back) and the app's
# focus log graded on the PC (focuscheck.py --size = the row's game count from the QaClip dump). Then Fill OFF the same, as the
# control (few games wrap to the first card by design). Keys only while the QA app is resumed (vqa.sh qa_front); never A.
run=${1:?run name}; LAYS=${2:-"DASH SIDE CLASSIC"}
. ./guard.sh
. ./qaguard.sh
P=com.shelf.launcher.qa; QF=/sdcard/Android/data/$P/files
A() { am start -n $P/com.shelf.launcher.MainActivity "$@" > /dev/null 2>&1; }
pm path $P > /dev/null 2>&1 || { echo "STOP: $P not installed - nothing done"; exit 1; }
touch $QF/qa_nolaunch
dumpsys power | grep -q "mWakefulness=Awake" || { echo "STOP: display asleep - not woken"; exit 3; }
man_start $run
for L in $LAYS; do for f in on off; do man_expect $run ${L}_fill$f; done; done
# (795, D425: after another suite force-stopped the QA app, a fresh start opened "Who's playing?" and every case was skipped -
# qafresh.sh passes it with one guarded B, or stops with nothing pressed)
[ "$(cut -d' ' -f1 /sdcard/Android/data/com.shelf.launcher.qa/files/voltcap_qa_screen 2>/dev/null)" = PICKER ] && { sh qafresh.sh || { echo "ABORT: picker not passed - nothing pressed"; exit 2; }; }
A --ez voltcap_test_fixture_roms true --ez voltcap_test_nolaunch true; sleep 5
A --es voltcap_test_snapshot save; sleep 2
A --ez voltcap_test_preview true; sleep 1
for f in on off; do
  A --es voltcap_test_pref "endless_fill_v2=$([ $f = on ] && echo true || echo false)"; sleep 1
  for L in $LAYS; do
    n=${L}_fill$f
    [ "$(date +%s)" -lt "$QA_T_END" ] || { man_skip $run $n "15-minute cap reached"; continue; }
    A --es voltcap_test_layout $L --es voltcap_test_category ALL; sleep 4
    man_screen $run $n
    [ "$(screen_state)" = HOME ] || { man_skip $run $n "not on the home screen ($(screen_state))"; continue; }
    rm -f $QF/qa_clip/${run}_$n.json; echo "${run}_$n" > $QF/qa_clip_req; chmod 666 $QF/qa_clip_req; sleep 1.5
    cp $QF/qa_clip/${run}_$n.json out/ 2>/dev/null
    logcat -c; log -p e -t VoltcapQA "MARK layout $n"
    screenrecord --time-limit 26 out/${run}_$n.mp4 & rp=$!
    sleep 1
    NOREADY=1 sh vqa.sh onepress "L L L L L R R R R R R R R R R R R" 1200 > out/${run}_${n}_op.txt 2>&1; rc=$?
    wait $rp 2>/dev/null
    logcat -d -s VoltcapQA > out/${run}_${n}_qa.txt
    screencap -p out/${run}_$n.png
    [ $rc = 0 ] && man_done $run $n || man_skip $run $n "onepress stopped (rc=$rc: $(tail -1 out/${run}_${n}_op.txt))"
  done
done
man_end $run
A --es voltcap_test_snapshot restore; sleep 2
A --ez voltcap_test_preview false
echo "fill31 $run finished"
