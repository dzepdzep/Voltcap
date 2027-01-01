#!/system/bin/sh
# Update 925 (D137 / D965): WHERE the time of a late frame goes with Right held - isolated QA app ONLY (com.shelf.launcher.qa).
# One thing switched off at a time, nothing saved (the settings are put back from the snapshot taken first). Keys only while the QA app is
# in front (vqa.sh). About 3 minutes.
#   sh held925.sh TAG ["MODES"]  -> /sdcard/pc/TAG/<MODE>_framestats.txt, <MODE>_mem.txt, log.txt (ends DONE)
#   on the PC: pull the folder, then `python3 tools/qa/tools/framestats.py --stages FOLDER` - one line per mode, the slowest stage named.
# MODES: all (Case stacks, All), one (Super Nintendo), nomirror, nodepth, nowarm (no fronts made ahead), flat (Cases in 3D off), flow (Case flow, All), all2;
#   929: nogpu (the finished case sides and fronts NOT handed to the graphics memory, as before update 929)
P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; TAG=$1; OUT=/sdcard/pc/$TAG; L=$OUT/log.txt; D=$(dirname "$0")
MODES=${2:-"all one nomirror nodepth nowarm flat flow all2"}
[ -n "$TAG" ] || { echo "usage: held925.sh TAG [MODES]"; exit 2; }
mkdir -p $OUT; : > $L
QA_MAX_S=${QA_MAX_S:-420}; . $D/qaguard.sh
log() { echo "$(date +%T) $*" >> $L; }
A() { am start -n $P/com.shelf.launcher.MainActivity "$@" > /dev/null 2>&1; }
dumpsys power | grep -q "mWakefulness=Awake" || { log "STOP asleep - not woken"; log DONE; exit 3; }
pm path $P > /dev/null 2>&1 || { log "STOP $P not installed"; log DONE; exit 3; }
touch $F/qa_nolaunch $F/voltcap_test_hooks
A --es voltcap_test_snapshot save; sleep 2
for m in $MODES; do
  A --es voltcap_test_snapshot restore; sleep 1; A --es voltcap_test_warm on; sleep 0.5
  LAY=STACKS; CAT=ALL
  case $m in
    one) CAT=SNES;; flow) LAY=CASEFLOW;; nowarm) A --es voltcap_test_warm off;; nogpu) A --es voltcap_test_warm nogpu;;
    nomirror) A --es voltcap_test_pref "stacks_mirror=false";; nodepth) A --es voltcap_test_pref "stacks_depth=false";;
    flat) A --es voltcap_test_pref "stacks_3d=false";;
  esac
  sleep 1; A --ez voltcap_test_preview true --es voltcap_test_layout $LAY; sleep 1; A --es voltcap_test_category $CAT; sleep 4
  dumpsys gfxinfo $P reset > /dev/null 2>&1
  VQA_OUT=$OUT sh $D/vqa.sh hold R 2000 >> $L 2>&1 || { log "STOP $m: the QA app was not in front"; break; }
  dumpsys gfxinfo $P framestats > $OUT/${m}_framestats.txt; dumpsys meminfo $P > $OUT/${m}_mem.txt
  log "$m: $(grep -E 'Janky frames:|50th percentile|90th percentile|Slow bitmap|Slow UI|Slow issue' $OUT/${m}_framestats.txt | head -6 | tr -s ' ' | tr '\n' ' ') PSS $(grep -m1 -oE 'TOTAL PSS: *[0-9]+' $OUT/${m}_mem.txt | tr -dc 0-9) KB"
  sleep 2
done
A --es voltcap_test_warm on; A --ez voltcap_test_preview false; sleep 1; A --es voltcap_test_snapshot restore; sleep 3
log "restore verify: $(cut -c1-60 $F/voltcap_test_snapshot_verify.txt 2>/dev/null)"; log DONE; cat $L
