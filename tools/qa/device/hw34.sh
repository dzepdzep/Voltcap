#!/system/bin/sh
. "$(dirname "$0")/qaguard.sh" 2>/dev/null || . /data/local/tmp/vqa/qaguard.sh 2>/dev/null || { echo "qaguard.sh missing - push it beside this script" >&2; exit 3; }
# HW-34 (812-art, Smart Artwork): Missing artwork As designed vs Automatic on the device - LEVEL 1, the isolated QA app ONLY.
# Hooks only (am start of com.shelf.launcher.qa); the one key ever sent is B to pass the "Who's playing?" picker, and only while the
# QA app has the focus. The display is woken when it sleeps (owner, 3 Dec 2026); a secure lock = STOP. Preview mode + settings snapshot;
# the Missing artwork setting (missing_art_777) is put back to the value the snapshot read (As designed if none),
# the library apps added for the run are removed again.
#   sh hw34.sh TAG "MODES" "ART" "SCALES" "LAYOUTS" "GAMES|..." ["APP_PKGS"]
#   MODES: AS_DESIGNED AUTOMATIC   ART: covers | wide | real | none (QaFixture, display only)   SCALES: x10 x13
#   GAMES: names the shot focuses on, '|'-separated (an app's library name, a cover-only game, a game without art)
# Out: /sdcard/pc/TAG/<LAYOUT>_<MODE>_<ART>_<SCALE>_<n>.png + qa_clip/<same>.json (QaClip), log.txt ending with DONE.
P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; TAG=$1; O=/sdcard/pc/$TAG; rm -rf $O; mkdir -p $O; L=$O/log.txt
MODES=${2:-"AS_DESIGNED AUTOMATIC"}; ART=${3:-covers}; SCALES=${4:-"x10"}
LAYS=${5:-"CLASSIC TILES GRID HERO HERO_TILES CINEMA ARCTIC DASH HUB PANELS RESUME MAGAZINE TWIN_SHOWCASE LIVE CHAN SPOT SIDE TIMELINE LIBRARY"}
GAMES=${6:-"RetroArch|Tetris|Okami"}; APPS=$7
A() { am start -n $P/com.shelf.launcher.MainActivity "$@" >/dev/null 2>&1; }
# (owner 3 Dec 2026: Claude may wake the QA handhelds itself - a non-secure lock is dismissed; a secure one = STOP, nothing pressed)
awake() { dumpsys power | grep -q mWakefulness=Awake || { input keyevent KEYCODE_WAKEUP; sleep 1; wm dismiss-keyguard; sleep 1; }
  dumpsys power | grep -q mWakefulness=Awake && [ "$(dumpsys window | grep -c isKeyguardShowing=true)" = 0 ] && return 0
  echo "$(date +%T) STOP display asleep / locked - nothing pressed" >> $L; return 1; }
fgok() { dumpsys activity activities | grep -m1 'ResumedActivity: ' | grep -q " $P/"; }
pk() { for i in 1 2 3; do grep -q '^PICKER' $F/voltcap_qa_screen 2>/dev/null || return 0; awake && fgok || return 1; input keyevent KEYCODE_BUTTON_B; sleep 1.5; done; }
clip() { rm -f $F/qa_clip/$1.json; echo $1 > $F/qa_clip_req; j=0; while [ $j -lt 25 ]; do [ -s $F/qa_clip/$1.json ] && break; sleep 0.3; j=$((j+1)); done
  mkdir -p $O/qa_clip; cp $F/qa_clip/$1.json $O/qa_clip/ 2>/dev/null; }
ma() { grep -o '"missing_art_777":"[A-Z_]*"' $F/voltcap_test_snapshot.json 2>/dev/null | sed 's/.*:"//; s/"//'; }
awake || { echo DONE >> $L; exit 1; }
touch $F/qa_nolaunch; A; sleep 4; pk || { echo DONE >> $L; exit 1; }
# (the QA build is not debuggable - no run-as: the value before comes from the app's own settings snapshot)
rm -f $F/voltcap_test_snapshot.json; A --es voltcap_test_snapshot save; sleep 2; old=$(ma)
echo "$(date +%T) start TAG=$TAG modes=[$MODES] art=$ART scales=[$SCALES] games=[$GAMES] apps=[$APPS] missing_art_before=${old:-unset}" >> $L
cp $F/voltcap_test_snapshot.json $O/snapshot_before.json 2>/dev/null
A --ez voltcap_test_preview true; sleep 1
for ap in $APPS; do A --es voltcap_test_libapp "add:$ap"; sleep 1.5; done
A --es voltcap_test_fixture "art=$ART"; sleep 3
for sc in $SCALES; do
  case $sc in x10) A --es voltcap_test_scale off;; *) A --es voltcap_test_scale "font=1.3,density=1.15";; esac; sleep 2
  for md in $MODES; do
    A --es voltcap_test_pref "missing_art_777=$md"; sleep 1.5
    for ly in $LAYS; do
      n=0; IFS='|'; set -- $GAMES; unset IFS
      for g in "$@"; do
        n=$((n+1)); awake || break 3
        A --ez voltcap_test_preview true --es voltcap_test_layout $ly --es voltcap_test_category ALL --es voltcap_test_game "$g"; sleep 3.5; pk || break 3
        fgok || { echo "$(date +%T) STOP QA app not in front - nothing more" >> $L; break 3; }
        t=${ly}_${md}_${ART}_${sc}_$n; screencap -p $O/$t.png; clip $t; echo "$t $g" >> $L
      done
    done
  done
done
# put back: the setting as it was, the apps out of the library, the fixture off, the scale off, the snapshot
A --es voltcap_test_pref "missing_art_777=${old:-AS_DESIGNED}"; sleep 1
for ap in $APPS; do A --es voltcap_test_libapp "remove:$ap"; sleep 1.5; done
A --es voltcap_test_fixture off; A --es voltcap_test_scale off; sleep 1
A --ez voltcap_test_preview false; sleep 1; A --es voltcap_test_snapshot restore; sleep 3  # the launch block stays (489c: only the final clean-up lifts it)
cp $F/voltcap_test_snapshot.json $O/snapshot_saved.json 2>/dev/null
echo "$(date +%T) restore: missing_art put back to ${old:-AS_DESIGNED}; snapshot $(cut -c1-40 $F/voltcap_test_snapshot_verify.txt 2>/dev/null); real=$(pidof com.shelf.launcher)" >> $L
echo DONE >> $L
