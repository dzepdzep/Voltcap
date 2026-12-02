#!/bin/sh
# HW-41 touch check (LEVEL 1, QA app only): with today's bar (off) and Status Bar 2.0 (on), tap the bell and the profile picture
# on Classic and record what opens (screenshot + QaClip dump), then B back. Every input only while the QA app has the focus.
# Usage (worktree root): sh touch41.sh SERIAL OUTDIR STEP   STEP = setup | dump TAG | tap X Y TAG | back | restore
export MSYS_NO_PATHCONV=1
S=$1; O=$2; STEP=$3; P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files
A() { adb -s "$S" shell am start -n $P/com.shelf.launcher.MainActivity "$@" > /dev/null 2>&1; }
qa() { adb -s "$S" shell dumpsys window | grep -m1 mCurrentFocus | grep -q " $P/" || { echo "ABORT: QA app not focused - nothing pressed"; exit 2; }; }
shot() { mkdir -p "$O"; adb -s "$S" exec-out screencap -p > "$O/$1.png"
  adb -s "$S" shell "rm -f $F/qa_clip/touch41_$1.json; echo touch41_$1 > $F/qa_clip_req; chmod 666 $F/qa_clip_req"; sleep 2
  adb -s "$S" pull "$F/qa_clip/touch41_$1.json" "$O/$1.json" > /dev/null 2>&1; adb -s "$S" shell dumpsys window | grep -m1 mCurrentFocus > "$O/$1_focus.txt"; }
case $STEP in
setup) qa; A --es voltcap_test_snapshot save; sleep 2; A --ez voltcap_test_preview true; sleep 2
       A --es voltcap_test_layout CLASSIC; sleep 3; A --es voltcap_test_status "notes=3"; sleep 2; echo setup done ;;
v2) qa; A --es voltcap_test_pref "status_v2_preview=$4"; sleep 3; echo "status_v2_preview=$4" ;;
dump) qa; shot "$4"; echo "dumped $4" ;;
tap) qa; adb -s "$S" shell input tap "$4" "$5"; sleep 2.5; shot "$6"; cat "$O/$6_focus.txt" ;;
back) qa; adb -s "$S" shell input keyevent KEYCODE_BUTTON_B; sleep 2; adb -s "$S" shell dumpsys window | grep -m1 mCurrentFocus ;;
restore) A --es voltcap_test_status off; sleep 1; A --es voltcap_test_snapshot restore; sleep 3; A --ez voltcap_test_preview false; sleep 1
       adb -s "$S" shell "cut -c1-60 $F/voltcap_test_snapshot_verify.txt"; echo; echo restored ;;
esac
