#!/bin/sh
# VoltCap QA - the release-validation fast path: one command per device (docs/claude/RELEASE_COMPLETION_CHECKLIST.md, S1-S4).
# Run on the owner's PC (Git Bash) from the project root, after the session's QA APK is installed with the guarded install_apk:
#   sh tools/qa/tools/sb2run.sh SERIAL RUN [SUITES]
# SUITES (space-separated, in one quoted argument; default "core"):
#   core     Status Bar 2.0 OFF / ON x1.0 / x1.3 / crowded on 22 layouts, G1 / G2 shots, D352 Twin icons badges   (A3, A4, G1-G4)
#            graded: runcheck --stills, statuscheck, clashcheck (810, D474), homecut (D342 on the RP family), badgecheck (D352)
#   extra    the same for the gallery-finding layouts: TV room + Magazine (G3 console name whole), Disc station ("Disc View"
#            on cartridge games, real CD-ROM / DVD-ROM kept), Green core (D399 header), Rental shop (G1)          (G1-G4, D399)
#   all1 | all2   the same over all 53 layouts in two halves (each under the 15-minute cap)                       (A3 full)
#   recheck  (800) the short re-run: Hero (D436), Twin icons (D418), Green core GAMES + MENU (D408 x1.3, D422) - stills as above
#   prefs806 (806) the QA app's own settings after the 806 install: the Status Bar 2.0 preview switch is gone, the status settings kept
#   owner    (809) the owner checks injected input / hooks reach: D252 (INJECTED touch + one D-pad press), HW-32 alignment kept
#            across a restart (HOOKS) - never reported as physical-controller results; the physical ones are listed NOT TESTED
#   cmp410   (809) D410 / D411 comparison sheets (cmpsheet.py) from this run's Library / Night stills - for the owner's look
#   long271  (805, release blocker A6 / D271) the popup gate at x1.3 with VERY long names (fixture names=long) on the 13 window
#            scenes D271 fixed (KONKR list; verified only on the Odin so far) -> popclip: every name whole, wrapped or sliding
#   pages    HW-30 pages review: Pocket camera + Pocket classic, x1.0 and x1.3 (p2review.sh) -> popclip.py      (A2)
#   fill     HW-31 Fill the row: Dashboard / Side menu / Classic, Fill on and off (fill31.sh) -> focuscheck + videos  (A2)
#   pop13 | pop10   the popup gate (HW-18 / D332): pop529.sh over the 53 layouts at x1.3 / x1.0 -> popclip, badgecheck
#   d64      D64: the idle clip on vs off, 2 x 2 min samples (weak handhelds: RP Classic)
#   cold     D24: three QA-app cold starts with the main-thread sampler (coldsample.sh)
# Example (S2): sh tools/qa/tools/sb2run.sh MC94516AQF091001112 s2rpc "core extra pages fill pop13 d64 cold"
# LEVEL 1 - the isolated QA app only. Refuses (nothing pushed, nothing pressed) unless tools/adb_mcp/guard.js check-target passes:
# a USB serial, ro.serialno matches, not a TV / Google TV Streamer, a known handheld, com.shelf.launcher.qa installed. The
# production app's install state is read before and after (read-only) and the run FAILs if it changed. Every suite saves and
# restores the QA app's settings; keys only while the QA app is resumed; never A on Play (launches blocked).
# Output: qa-out/RUN/ - RESULT.txt (one line per check, exit 0 = every check PASS), screenshots / videos for the owner's eyes.
export MSYS_NO_PATHCONV=1
S=${1:?serial}; RUN=${2:?run name}; SUITES=${3:-core}
ROOT=$(cd "$(dirname "$0")/../../.." && pwd); cd "$ROOT" || exit 2
D=/data/local/tmp/vqa; OUT=qa-out/$RUN; mkdir -p "$OUT"; R="$OUT/RESULT.txt"; : > "$R"
CORE="CLASSIC HERO CINEMA ARCADE CASEFLOW NIGHT BAR CUBE BOX STORAGE MEMCARD LIBRARY CIRCUIT FILESELECT TERMINAL TIMELINE LIVE DASH SHOP CUSTOM CHAN POCKET"
# (797, D440b: on the RP Classic the whole core list no longer fits the 15-minute cap after a fresh start - two halves, each its own
# fresh process and cap; the second skips the G / Twin shots the first took)
CORE_A="CLASSIC HERO CINEMA ARCADE CASEFLOW NIGHT BAR CUBE BOX STORAGE MEMCARD"
CORE_B="LIBRARY CIRCUIT FILESELECT TERMINAL TIMELINE LIVE DASH SHOP CUSTOM CHAN POCKET"
ALL1="CLASSIC TILES HERO GRID TV DASH LIVE SIDE CROSS SPOT BAR SHELF HUB RESUME CHAN CIRCUIT LIBRARY STACKS TIMELINE ARCADE CONSOLES DISCS HERO_TILES TWIN_DESK TWIN_ICONS TWIN_SHOWCASE"
ALL2="CRATE CARDS CUSTOM POCKET_CLASSIC POCKET_RIBBON GREENCORE POCKET CUBE MEMCARD CASEFLOW BOX STORAGE FILESELECT ORBIT AIRY NIGHT BLADES BUBBLES CAMERA PANELS MAGAZINE SHOP TERMINAL CINEMA ARCTIC COVERDETAILS ARTLIB"
rc=0
# (795, D429 - owner PC: Git Bash's `python3` was the Microsoft Store stub, so every grader failed (exit 9009 / 49). The first
# Python 3.8+ that really runs: $PYTHON, python3, py -3, python, C:/Python 3/python.exe.)
PYBIN=""; PYARG=""
try_py() { "$1" $2 -c "import sys; sys.exit(0 if sys.version_info >= (3, 8) else 1)" > /dev/null 2>&1 && { PYBIN=$1; PYARG=$2; return 0; }; return 1; }
[ -n "$PYTHON" ] && try_py "$PYTHON" "" || try_py python3 "" || try_py py -3 || try_py python "" || try_py "/c/Python 3/python.exe" "" || try_py "C:/Python 3/python.exe" "" \
  || { echo "STOP: no working Python 3.8+ (set PYTHON=/path/to/python.exe) - nothing done"; exit 2; }
py() { "$PYBIN" $PYARG "$@"; }
line() { echo "$1" >> "$R"; echo "$1"; }
grade() { # grade NAME EXIT
  if [ "$2" = 0 ]; then line "PASS  $1"; else line "FAIL/INFRA (exit $2)  $1"; rc=1; fi
}
# 1. the target, through the same fail-closed check the guarded install uses
t=$(node tools/adb_mcp/guard.js check-target "$S") || { echo "STOP: guard check failed to run - nothing done"; exit 2; }
echo "$t" > "$OUT/target.json"
echo "$t" | grep -q '"qaInstallAllowed":true' || { echo "STOP: $S refused by guard.js - nothing done: $t"; exit 2; }
adb -s "$S" shell pm path com.shelf.launcher.qa > /dev/null 2>&1 || { echo "STOP: com.shelf.launcher.qa is not installed on $S (install it with the guarded install_apk first)"; exit 2; }
prod() { adb -s "$S" shell dumpsys package com.shelf.launcher | grep -E "versionCode=|lastUpdateTime=" | head -2 | tr -d '\r' | tr -s ' '; }
prod > "$OUT/production_before.txt"
adb -s "$S" shell dumpsys package com.shelf.launcher.qa | grep -m2 -E "versionName=|lastUpdateTime=" | tr -d '\r' > "$OUT/qa_build.txt"
# 2. the device scripts, LF-clean
sh tools/qa/tools/pushqa.sh "$S" || exit 2
adb -s "$S" push tools/qa/device/evidence.sh /data/local/tmp/evidence.sh > /dev/null 2>&1
QAF=/sdcard/Android/data/com.shelf.launcher.qa/files
pullrun() { adb -s "$S" shell "ls $D/out/ | grep '^$1_'" | tr -d '\r' | while read -r f; do adb -s "$S" pull "$D/out/$f" "$OUT/$f" > /dev/null; done; }
pullpc() { mkdir -p "$OUT/$1"; adb -s "$S" pull "/sdcard/pc/$1/." "$OUT/$1" > /dev/null 2>&1
  adb -s "$S" shell "ls $QAF/qa_clip/ | grep '^$1_'" | tr -d '\r' | while read -r f; do
    mkdir -p "$OUT/$1/qa_clip"; adb -s "$S" pull "$QAF/qa_clip/$f" "$OUT/$1/qa_clip/$f" > /dev/null; done; }
waitdone() { # waitdone LOGDIR MAXMIN - a detached run's log ends with DONE
  i=0; while [ $i -lt $(( $2 * 6 )) ]; do adb -s "$S" shell "grep -q '^DONE' /sdcard/pc/$1/log.txt 2>/dev/null" && return 0; sleep 10; i=$((i + 1)); done; return 1; }
aborted() { grep -q "^ABORT\|^STOP" "$1" 2>/dev/null && line "      (a script stopped - nothing more was pressed; QA-app values back: adb -s $S shell 'cd $D && sh sb2session.sh --restore')"; }

stills() { # stills NAME LAYOUTS [D64+GLIDE] [NOEXTRA]
  n=${RUN}_$1
  adb -s "$S" shell "rm -f $D/out/${n}_*; cd $D && D64=${3:-0} GLIDE=${3:-0} NOEXTRA=${4:-0} sh sb2session.sh $n '$2'" | tee "$OUT/${n}_log.txt"; aborted "$OUT/${n}_log.txt"
  pullrun "$n"
  py tools/qa/tools/runcheck.py "$OUT" "$n" --stills --json "$OUT/${n}_runcheck.json" > "$OUT/${n}_runcheck.txt"; grade "$1: screenshots complete and fresh (runcheck --stills)" $?
  py tools/qa/tools/statuscheck.py $(ls "$OUT"/${n}_*_on_*.json 2>/dev/null) --json "$OUT/${n}_statuscheck.json" > "$OUT/${n}_statuscheck.txt" 2>&1; grade "$1: Status Bar 2.0 cluster fit (statuscheck)" $?
  # (810, D474: controls under the cluster, the same words twice side by side, collapsed controls, short labels / tiny boxes sliding)
  py tools/qa/tools/clashcheck.py $(ls "$OUT"/${n}_*_on_*.json 2>/dev/null) --json "$OUT/${n}_clashcheck.json" > "$OUT/${n}_clashcheck.txt" 2>&1; grade "$1: layout clashes (clashcheck)" $?
  py tools/qa/tools/homecut.py $(ls "$OUT"/${n}_*_x13*.json 2>/dev/null) --json "$OUT/${n}_homecut.json" > "$OUT/${n}_homecut.txt" 2>&1; grade "$1: home texts not cut at x1.3 (homecut, D342 / A4)" $?
  if ls "$OUT"/${n}_TWIN_ICONS_badges_*.json > /dev/null 2>&1; then
    py tools/qa/tools/badgecheck.py "$OUT"/${n}_TWIN_ICONS_badges_*.json --gap-dp 6 --json "$OUT/${n}_badgecheck.json" > "$OUT/${n}_badgecheck.txt" 2>&1; grade "$1: Twin icons badges 6 dp apart (badgecheck, D352)" $?
  fi
  line "      owner: $OUT/${n}_*.png - the status bar (2.0) at x1.0 / x1.3 / crowded; G_SHOP 3 shelves with 12 cases; G_BOX / G_SHELF cases"
}
popgate() { # popgate x13|x10 - the 53 layouts in batches of <= 10 (795, D427: an RP Classic half of 26-27 layouts at ~70 s each
  # hit the 15-minute cap and was graded nothing); each batch a detached popclip run that ends its log with DONE
  sc=$([ $1 = x13 ] && echo "font=1.3,density=1.15" || echo off)
  set -- $1 $ALL1 $ALL2; sx=$1; shift; b=0
  while [ $# -gt 0 ]; do
    b=$((b + 1)); lays=""; k=0; while [ $# -gt 0 ] && [ $k -lt 10 ]; do lays="$lays $1"; shift; k=$((k + 1)); done
    tg=${RUN}_pop${sx}b$b
    [ $b -gt 1 ] && { fresh "pop${sx}b$b" || continue; }
    adb -s "$S" shell "cd $D && sh pop529.sh run $tg '$sc' '$lays' OWN"
    waitdone "$tg" 15 || line "INFRA  popup gate $sx batch $b: no DONE within 15 min"
    adb -s "$S" shell "cd $D && sh pop529.sh restore $tg"
    pullpc "$tg"; pullpc "${tg}_w"
    py tools/qa/tools/popclip.py "$OUT/$tg" --ledger tools/qa/builds.json --json "$OUT/${tg}_popclip.json" --md "$OUT/${tg}_popclip.md" > "$OUT/${tg}_popclip.txt" 2>&1; grade "popup gate $sx batch $b ($lays ) (popclip, HW-18 / D332)" $?
    py tools/qa/tools/badgecheck.py "$OUT/$tg" --gap-dp 6 > "$OUT/${tg}_badgecheck.txt" 2>&1; grade "popup gate $sx batch $b: badges (badgecheck)" $?
  done
}
# (805, A6 / D271: the window scenes whose names were cut at a line limit - update 477 KONKR list + Orbit)
L271="ARCADE BOX CAMERA CUSTOM FILESELECT MAGAZINE NIGHT PANELS SHOP STORAGE TERMINAL TV ORBIT"
long271() { # two batches (<= 10 layouts each, the 15-minute cap), x1.3, very long names; graded like the popup gate
  set -- $L271; b=0
  while [ $# -gt 0 ]; do
    b=$((b + 1)); lays=""; k=0; while [ $# -gt 0 ] && [ $k -lt 7 ]; do lays="$lays $1"; shift; k=$((k + 1)); done
    tg=${RUN}_long271b$b
    [ $b -gt 1 ] && { fresh "long271b$b" || continue; }
    adb -s "$S" shell "cd $D && QA_FIXTURE='names=long,art=covers,meta=real' sh pop529.sh run $tg 'font=1.3,density=1.15' '$lays' OWN"
    waitdone "$tg" 15 || line "INFRA  D271 long names batch $b: no DONE within 15 min"
    adb -s "$S" shell "cd $D && sh pop529.sh restore $tg"
    pullpc "$tg"; pullpc "${tg}_w"
    py tools/qa/tools/popclip.py "$OUT/$tg" --ledger tools/qa/builds.json --json "$OUT/${tg}_popclip.json" --md "$OUT/${tg}_popclip.md" > "$OUT/${tg}_popclip.txt" 2>&1; grade "A6 / D271 very long names x1.3 batch $b ($lays ) (popclip)" $?
  done
}
owner() { # 809: the owner checks injected input / the QA app's hooks can reach - evidence INJECTED / HOOKS, never "physical"
  A="am start -n com.shelf.launcher.qa/com.shelf.launcher.MainActivity"
  fg() { adb -s "$S" shell "dumpsys window | grep -m1 mCurrentFocus" | grep -q "com.shelf.launcher.qa/"; }
  clip() { adb -s "$S" shell "rm -f $QAF/qa_clip/$1.json; $A --es voltcap_test_clip $1 > /dev/null 2>&1"
    i=0; while [ $i -lt 20 ]; do adb -s "$S" shell "[ -s $QAF/qa_clip/$1.json ]" && break; sleep 0.5; i=$((i + 1)); done
    adb -s "$S" pull "$QAF/qa_clip/$1.json" "$OUT/$1.json" > /dev/null 2>&1; }
  adb -s "$S" shell "cd $D && sh vqa.sh hooks on > /dev/null 2>&1; sh qafresh.sh" | grep -E "qafresh:|STOP|ABORT" || true
  fg || { line "INFRA  owner checks: the QA app is not in front - nothing pressed"; rc=1; return; }
  adb -s "$S" shell "$A --es voltcap_test_snapshot save > /dev/null 2>&1"; sleep 1
  # D252 (owner check 1): Classic home, a touch on an empty spot, then ONE D-pad right - the selection must move on that press
  adb -s "$S" shell "$A --es voltcap_test_layout CLASSIC > /dev/null 2>&1"; sleep 3
  clip "${RUN}_d252_a"
  xy=$(py tools/qa/tools/ownerauto.py tap "$OUT/${RUN}_d252_a.json")
  if [ $? -ne 0 ]; then line "INFRA  D252 (INJECTED): no empty spot to touch in the home's dump"; rc=1
  elif fg; then
    adb -s "$S" shell "input tap $xy"; sleep 0.6
    if fg; then adb -s "$S" shell "input keyevent KEYCODE_DPAD_RIGHT"; sleep 1; clip "${RUN}_d252_b"
      py tools/qa/tools/ownerauto.py d252 "$OUT/${RUN}_d252_a.json" "$OUT/${RUN}_d252_b.json" > "$OUT/${RUN}_d252.txt" 2>&1
      grade "D252 first D-pad press after a touch - INJECTED touch + key, not a physical controller (ownerauto d252)" $?
    else line "INFRA  D252: the QA app lost the focus after the touch - no key pressed"; rc=1; fi
  else line "INFRA  D252: the QA app is not in front - nothing pressed"; rc=1; fi
  # HW-32 (owner check 3, the part hooks reach): the name alignment is kept across a restart of the QA app
  adb -s "$S" shell "$A --es voltcap_test_pref name_align_774=CENTER > /dev/null 2>&1"; sleep 1
  adb -s "$S" shell "cd $D && sh qafresh.sh" | grep -E "STOP|ABORT" || true
  adb -s "$S" shell "$A --es voltcap_test_prefsdump ${RUN}_hw32 > /dev/null 2>&1"; sleep 4
  adb -s "$S" pull "$QAF/prefsdump/${RUN}_hw32.json" "$OUT/${RUN}_hw32_prefs.json" > /dev/null 2>&1
  py tools/qa/tools/ownerauto.py hw32 "$OUT/${RUN}_hw32_prefs.json" CENTER > "$OUT/${RUN}_hw32.txt" 2>&1
  grade "HW-32 name alignment kept across a restart - HOOKS (ownerauto hw32)" $?
  adb -s "$S" shell "$A --es voltcap_test_pref name_align_774=AS_DESIGNED > /dev/null 2>&1; sleep 1; $A --es voltcap_test_snapshot restore > /dev/null 2>&1"; sleep 1
  adb -s "$S" shell "cd $D && sh vqa.sh hooks off > /dev/null 2>&1; sleep 2; $A > /dev/null 2>&1"
  line "NOT TESTED (owner, physical): HW-41 reveal on a controller connect, the Select hotkey on a pad, the Settings card with a pad; D67 big logo (Edit Home)"
}
cmp410() { # 809 (D410 / D411): comparison sheets from THIS run's stills - the flagged boxes on the frame + a zoom (owner glance)
  py tools/qa/tools/cmpsheet.py --run "$OUT" > "$OUT/cmp410.txt" 2>&1
  [ $? = 0 ] && line "PASS  D410 / D411 comparison sheets for the owner: $(tail -1 "$OUT/cmp410.txt") (qa-out/$RUN/*_cmp.png - a look, not a grade)" \
    || { line "INFRA  D410 / D411 sheets: no Library / Night still with its dump in this run (run core first)"; rc=1; }
}
pages() { # HW-30: p2review runs inline and ends its log with DONE
  for sc in off "font=1.3,density=1.15"; do
    [ "$sc" = off ] || { fresh pagesx13 || continue; }
    tg=${RUN}_pages$([ "$sc" = off ] && echo x10 || echo x13)
    adb -s "$S" shell "cd $D && sh p2review.sh run $tg '$sc' 'CAMERA POCKET_CLASSIC'"
    waitdone "$tg" 14 || line "INFRA  pages $sc: no DONE within 14 min"
    adb -s "$S" shell "cd $D && sh p2review.sh restore $tg"
    pullpc "$tg"
    # (795, D426: p2review writes no evidence manifest, so popclip.py graded every pages run INFRA - the walk's own grader)
    py tools/qa/tools/p2grade.py "$OUT/$tg" "CAMERA POCKET_CLASSIC" --json "$OUT/${tg}_p2grade.json" > "$OUT/${tg}_p2grade.txt" 2>&1; grade "HW-30 pages $sc: the review walk complete (p2grade; the look is the owner's)" $?
    line "      owner: $OUT/$tg/*.png - Pocket camera ALBUM 'ORDER SET' whole, entries on separate lines; Pocket classic MEDALS 'ORDER: SET'"
  done
}
fill() { # HW-31
  n=${RUN}_fill
  adb -s "$S" shell "rm -f $D/out/${n}_*; cd $D && sh fill31.sh $n" | tee "$OUT/${n}_log.txt"; aborted "$OUT/${n}_log.txt"
  pullrun "$n"
  for q in "$OUT"/${n}_*_qa.txt; do
    [ -f "$q" ] || { line "INFRA  HW-31: no focus logs pulled"; rc=1; continue; }
    b=${q%_qa.txt}; sz=$(py -c "import json,sys;print(json.load(open(sys.argv[1])).get('gameCount',-1))" "$b.json" 2>/dev/null || echo -1)
    if [ "${sz:--1}" -gt 0 ] 2>/dev/null; then py tools/qa/tools/focuscheck.py "$q" --size "$sz" > "${b}_focus.txt" 2>&1; grade "HW-31 $(basename "$b"): one game per press, round the ends (focuscheck, $sz games)" $?
    else line "INFRA  HW-31 $(basename "$b"): no game count in the dump"; rc=1; fi
  done
  line "      owner: watch $OUT/${n}_*_fillon.mp4 (the highlight stays, the games slide round - never a jump back to the first card)"
}

fresh() { # (795, D424 / D425) every suite starts in a fresh QA-app process on its home screen; else the suite is not run
  if adb -s "$S" shell "cd $D && sh qafresh.sh" > "$OUT/fresh_$1.txt" 2>&1; then return 0; fi
  line "INFRA  $1: the QA app could not be started fresh on its home - suite not run ($(tail -1 "$OUT/fresh_$1.txt"))"; rc=1; return 1; }

for s in $SUITES; do fresh "$s" || continue; case $s in
  core) stills core "$CORE_A"; fresh core2 && stills core2 "$CORE_B" 0 1 ;;
  extra) stills extra "TV MAGAZINE DISCS GREENCORE SHOP" ;;
  recheck) stills recheck "HERO TWIN_ICONS GREENCORE" 0 1 ;;
  all1) stills all1 "$ALL1" ;;
  all2) stills all2 "$ALL2" ;;
  d64) stills d64 "CLASSIC" 1; line "      D64 samples: $OUT/${RUN}_d64_D64_{on,off}_* (gfxinfo + battery current, on vs off)"
       line "INFO  2.0 glide frame pacing (8 cluster changes on Bar): $(grep -hE 'Total frames|Janky|90th' "$OUT"/${RUN}_d64_glide_summary.txt 2>/dev/null | tr -s ' ' | tr '\n' ' ')" ;;
  cold) for i in 1 2 3; do adb -s "$S" shell "cd $D && sh coldsample.sh ${RUN}_cold$i" | tee -a "$OUT/cold_log.txt"; done; aborted "$OUT/cold_log.txt"
        # (797, D439 / D440: the stall stacks were never pulled - pullrun matched '<run>_cold_' but the files are '<run>_cold1_...')
        for i in 1 2 3; do pullrun "${RUN}_cold$i"; done
        line "INFO  D24 cold start: $(grep -h 'coldsample' "$OUT/cold_log.txt" | tr '\n' ' ')" ;;
  pages) pages ;;
  fill) fill ;;
  pop13) popgate x13 ;;
  pop10) popgate x10 ;;
  long271) long271 ;;
  owner) owner ;;
  cmp410) cmp410 ;;
  prefs806) adb -s "$S" shell "am start -n com.shelf.launcher.qa/com.shelf.launcher.MainActivity --es voltcap_test_prefsdump ${RUN}_prefs > /dev/null 2>&1"; sleep 4
        adb -s "$S" pull "$QAF/prefsdump/${RUN}_prefs.json" "$OUT/${RUN}_prefs.json" > /dev/null 2>&1
        py tools/qa/tools/prefs806.py "$OUT/${RUN}_prefs.json" --json "$OUT/${RUN}_prefs806.json" > "$OUT/${RUN}_prefs806.txt" 2>&1; grade "806 settings migration (no preview switch; status settings kept) (prefs806)" $? ;;
  *) line "INFRA  unknown suite '$s' (core extra recheck all1 all2 pages fill pop13 pop10 long271 prefs806 owner cmp410 d64 cold)"; rc=1 ;;
esac; done

prod > "$OUT/production_after.txt"
if cmp -s "$OUT/production_before.txt" "$OUT/production_after.txt"; then line "PASS  production app unchanged (read-only check)"
else line "FAIL  production app install state changed during the run - stop and report"; rc=1; fi
line "evidence label: QA ($(tr '\n' ' ' < "$OUT/qa_build.txt")) serial $S"
exit $rc
