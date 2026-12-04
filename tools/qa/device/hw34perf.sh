#!/system/bin/sh
. "$(dirname "$0")/qaguard.sh" 2>/dev/null || . /data/local/tmp/vqa/qaguard.sh 2>/dev/null || { echo "qaguard.sh missing - push it beside this script" >&2; exit 3; }
# HW-34 performance (816-art, Smart Artwork): As designed vs Automatic - rapid selection and a long scroll, frame times
# (dumpsys gfxinfo) and memory (dumpsys meminfo) - LEVEL 1, the isolated QA app ONLY (com.shelf.launcher.qa).
# Input: hooks (am start of the QA package) + INJECTED D-pad keys (gamepad source), sent only while the QA app has the focus;
# the run stops with nothing more pressed when it loses it. The display is woken when it sleeps (owner, 3 Dec 2026).
# Restore as hw34.sh: Missing artwork back to the snapshot's value, apps out of the library, fixture / scale / preview off, snapshot.
#   sh hw34perf.sh TAG "MODES" ART "LAYOUTS" PRESSES ["APP_PKGS"]
# Out: /sdcard/pc/TAG/perf.txt (one line per layout x mode), <LAYOUT>_<MODE>_end.png + qa_clip, gfx_<LAYOUT>_<MODE>.txt, log.txt ending DONE.
P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; TAG=$1; O=/sdcard/pc/$TAG; rm -rf $O; mkdir -p $O; L=$O/log.txt; R=$O/perf.txt
MODES=${2:-"AS_DESIGNED AUTOMATIC"}; ART=${3:-covers}; LAYS=${4:-"HUB RESUME HERO_TILES TILES LIVE LIBRARY"}; N=${5:-40}; APPS=$6
A() { am start -n $P/com.shelf.launcher.MainActivity "$@" >/dev/null 2>&1; }
awake() { dumpsys power | grep -q mWakefulness=Awake || { input keyevent KEYCODE_WAKEUP; sleep 1; wm dismiss-keyguard; sleep 1; }
  dumpsys power | grep -q mWakefulness=Awake && [ "$(dumpsys window | grep -c isKeyguardShowing=true)" = 0 ] && return 0
  echo "$(date +%T) STOP display asleep / locked - nothing pressed" >> $L; return 1; }
fgok() { dumpsys activity activities | grep -m1 'ResumedActivity: ' | grep -q " $P/"; }
pk() { for i in 1 2 3; do grep -q '^PICKER' $F/voltcap_qa_screen 2>/dev/null || return 0; awake && fgok || return 1; input keyevent KEYCODE_BUTTON_B; sleep 1.5; done; }
clip() { rm -f $F/qa_clip/$1.json; echo $1 > $F/qa_clip_req; j=0; while [ $j -lt 25 ]; do [ -s $F/qa_clip/$1.json ] && break; sleep 0.3; j=$((j+1)); done
  mkdir -p $O/qa_clip; cp $F/qa_clip/$1.json $O/qa_clip/ 2>/dev/null; }
ma() { grep -o '"missing_art_777":"[A-Z_]*"' $F/voltcap_test_snapshot.json 2>/dev/null | sed 's/.*:"//; s/"//'; }
# presses KEY n times, 0.12 s apart; checks the focus every 5 presses; 1 = stopped (focus lost)
run() { k=0; while [ $k -lt $2 ]; do
    if [ $((k % 5)) = 0 ]; then fgok || { echo "$(date +%T) STOP QA app lost the focus - nothing more pressed" >> $L; return 1; }; fi
    input keyevent --source gamepad $1 2>/dev/null || input keyevent $1; sleep 0.12; k=$((k+1)); done; return 0; }
pss() { dumpsys meminfo $P | grep -m1 -E 'TOTAL PSS:|^ *TOTAL ' | awk '{for(i=1;i<=NF;i++) if($i ~ /^[0-9]+$/){print $i; exit}}'; }
gfx() { dumpsys gfxinfo $P > $O/gfx_$1.txt; t=$(grep -m1 'Total frames rendered' $O/gfx_$1.txt | awk '{print $4}')
  j=$(grep -m1 'Janky frames:' $O/gfx_$1.txt | awk '{print $3, $4}'); p=$(grep -m4 -E '^(50|90|95|99)th percentile' $O/gfx_$1.txt | awk '{printf "%s=%s ", $1, $3}')
  echo "frames=$t janky=$j $p"; }
awake || { echo DONE >> $L; exit 1; }
touch $F/qa_nolaunch; A; sleep 4; pk || { echo DONE >> $L; exit 1; }
rm -f $F/voltcap_test_snapshot.json; A --es voltcap_test_snapshot save; sleep 2; old=$(ma)
echo "$(date +%T) start TAG=$TAG modes=[$MODES] art=$ART layouts=[$LAYS] presses=$N apps=[$APPS] missing_art_before=${old:-unset}" >> $L
cp $F/voltcap_test_snapshot.json $O/snapshot_before.json 2>/dev/null
A --ez voltcap_test_preview true; sleep 1
for ap in $APPS; do A --es voltcap_test_libapp "add:$ap"; sleep 1.5; done
A --es voltcap_test_fixture "art=$ART"; sleep 3; A --es voltcap_test_scale off; sleep 2
for md in $MODES; do
  A --es voltcap_test_pref "missing_art_777=$md"; sleep 1.5
  for ly in $LAYS; do
    awake || break 2
    A --ez voltcap_test_preview true --es voltcap_test_layout $ly --es voltcap_test_category ALL; sleep 4; pk || break 2
    fgok || { echo "$(date +%T) STOP QA app not in front - nothing more" >> $L; break 2; }
    m0=$(pss); dumpsys gfxinfo $P reset > /dev/null
    # rapid selection: N presses right, then N back left (the long scroll through the library and back)
    run KEYCODE_DPAD_RIGHT $N || break 2; run KEYCODE_DPAD_LEFT $N || break 2; sleep 1.5
    g=$(gfx ${ly}_$md); m1=$(pss)
    t=${ly}_${md}_end; screencap -p $O/$t.png; clip $t
    echo "$ly $md presses=$((N * 2)) $g pss_kB_before=$m0 pss_kB_after=$m1" >> $R; echo "$(date +%T) $ly $md done" >> $L
  done
done
A --es voltcap_test_pref "missing_art_777=${old:-AS_DESIGNED}"; sleep 1
for ap in $APPS; do A --es voltcap_test_libapp "remove:$ap"; sleep 1.5; done
A --es voltcap_test_fixture off; A --es voltcap_test_scale off; sleep 1
A --ez voltcap_test_preview false; sleep 1; A --es voltcap_test_snapshot restore; sleep 3  # the launch block stays (489c: only the final clean-up lifts it)
echo "$(date +%T) restore: missing_art put back to ${old:-AS_DESIGNED}; snapshot $(cut -c1-40 $F/voltcap_test_snapshot_verify.txt 2>/dev/null); real=$(pidof com.shelf.launcher)" >> $L
echo DONE >> $L
