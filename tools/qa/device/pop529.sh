#!/system/bin/sh
# Update 529 (master sprint, Phase 4): popup regression on the final source - isolated QA app ONLY (com.shelf.launcher.qa).
# Never wakes / unlocks the handheld; keys only while the QA app is in front (popclip.sh's own guard). Launches blocked.
#   sh pop529.sh run TAG SCALE "LAYOUTS" "STYLES" [GAME]   setup (owner snapshot kept, stand-ins (standins.sh), fixture library + art + achievements, real
#                                                        covers where a name matches; SCALE: off | font=1.3,density=1.15 as the 523z gates),
#                                                        then popclip.sh TAG LAYOUTS STYLES GAME (setsid, detached; DONE in its log)
#   sh pop529.sh restore TAG                             fixture / scale off, preview off, owner snapshot back, compared
P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; MODE=$1; TAG=$2; O=/sdcard/pc/${TAG}_w; mkdir -p $O; L=$O/log.txt
D=$(dirname "$0")
A() { am start -n $P/com.shelf.launcher.MainActivity "$@" >/dev/null 2>&1; }
log() { echo "$(date +%T) $*" >> $L; }
case $MODE in
run)
  SC=$3; LAYS=$4; STYLES=$5; GAME=${6:-Shadow of the Colossus}
  dumpsys power | grep -q "mWakefulness=Awake" || { log "STOP asleep - not woken"; exit 3; }
  dumpsys window | grep -qE "isKeyguardShowing=true|mDreamingLockscreen=true" && { log "STOP locked"; exit 3; }
  [ -d $O/snapbak ] || { mkdir -p $O/snapbak; cp $F/voltcap_test_snapshot* $O/snapbak/ 2>/dev/null; log "owner snapshot files kept"; }
  # (678l, H6: the stand-in library is made here every run - the RP Classic's freshly installed QA app had none, so setup
  # stopped "no game matches". The app is started once first so its own files folder exists (Android 11+, as the trial).)
  [ -d $F ] || { A --ez voltcap_test_nolaunch true; sleep 5; }
  si=$(sh $D/standins.sh); log "$si"
  case "$si" in standins=0*) log "STOP INFRA: QA fixture library empty (shell and run-as both refused) - nothing graded"; exit 4;; esac
  A --ez voltcap_test_fixture_roms true --ez voltcap_test_nolaunch true; sleep 5
  A --es voltcap_test_snapshot save; sleep 2
  # (as the 523z gates: fixture art + achievements (artfix), then the real covers QA pushed (art=covers) where a name matches)
  A --es voltcap_test_artfix "delay=0"; sleep 3
  # (805, A6 / D271: QA_FIXTURE overrides the drawn content for one run - e.g. names=long for the very-long-name window check;
  # display only, the games keep their keys, so GAME still opens by its real name)
  A --es voltcap_test_fixture "${QA_FIXTURE:-names=real,art=covers,meta=real}"; sleep 2
  A --es voltcap_test_scale "$SC"; sleep 2
  # (677p: QA_PREF="key=value" - one QA-app setting for this run, e.g. ui_font=PIXEL for the pixel-font review; the snapshot
  # saved above puts it back on restore.)
  [ -n "$QA_PREF" ] && { A --es voltcap_test_pref "$QA_PREF"; sleep 3; log "pref $QA_PREF"; }
  log "setup done scale=$SC game=$GAME layouts=$(echo $LAYS | wc -w) styles=$STYLES pref=${QA_PREF:-none} fixture=${QA_FIXTURE:-names=real,art=covers,meta=real}"
  POP_EXTRA=1 QA_CONTENT="${QA_FIXTURE:-real-covers} scale=$SC pref=${QA_PREF:-none}" setsid sh $D/popclip.sh "$TAG" "$LAYS" "$STYLES" "$GAME" > /dev/null 2>&1 < /dev/null &
  log "popclip started" ;;
restore)
  A --es voltcap_test_scale off --es voltcap_test_fixture off --es voltcap_test_artfix off; sleep 1.5
  A --ez voltcap_test_preview false; sleep 1; A --es voltcap_test_snapshot restore; sleep 3
  log "restore verify: $(cut -c1-60 $F/voltcap_test_snapshot_verify.txt 2>/dev/null)"
  # (529t: an empty snapbak - a fresh install had no owner snapshot files (the emulator) - was reported as diff=1 with cp / cmp errors.)
  if [ -d $O/snapbak ] && [ -n "$(ls $O/snapbak 2>/dev/null)" ]; then cp $O/snapbak/* $F/; n=0; for f in $O/snapbak/*; do cmp -s $f $F/$(basename $f) || n=1; done; log "owner snapshot files back: diff=$n"
  elif [ -d $O/snapbak ]; then log "owner snapshot files: none were there before (nothing to put back)"; fi
  log "fatal=$(logcat -d -b crash | grep -c 'FATAL EXCEPTION')" ;;
esac
