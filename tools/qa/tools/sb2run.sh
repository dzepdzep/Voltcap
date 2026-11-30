#!/bin/sh
# VoltCap QA - one command per device for hardware sessions S1 / S2 / S4 (docs/claude/RELEASE_COMPLETION_CHECKLIST.md).
# Run on the owner's PC (Git Bash) from the project root, with the session's QA APK already installed via the guarded install_apk:
#   sh tools/qa/tools/sb2run.sh SERIAL RUN [set]      set = core (default, 22 layouts, ~8 min) | all1 | all2 (the 53 in two halves)
#   D64=1 sh tools/qa/tools/sb2run.sh MC94516AQF091001112 s2rpc core      (S2 RP Classic: also the D64 idle-clip on / off samples)
#   COLD=1 ...                                                               (also D24: coldsample.sh, the QA app's cold start x3)
# LEVEL 1 - the isolated QA app only. Refuses (nothing pushed, nothing pressed) unless tools/adb_mcp/guard.js check-target passes:
# a USB serial, ro.serialno matches, not a TV / Google TV Streamer, a known handheld, com.shelf.launcher.qa installed. Records the
# production app's install state before and after and fails if it changed (it is never started, stopped or touched here).
# Output: qa-out/RUN/ (screenshots + manifest + RESULT.txt). Owner: look at the screenshots; everything else is graded here.
export MSYS_NO_PATHCONV=1
S=${1:?serial}; RUN=${2:?run name}; SET=${3:-core}
ROOT=$(cd "$(dirname "$0")/../../.." && pwd); cd "$ROOT" || exit 2
D=/data/local/tmp/vqa; OUT=qa-out/$RUN; mkdir -p "$OUT"
case "$SET" in
  core) L="CLASSIC HERO CINEMA ARCADE CASEFLOW NIGHT BAR CUBE BOX STORAGE MEMCARD LIBRARY CIRCUIT FILESELECT TERMINAL TIMELINE LIVE DASH SHOP CUSTOM CHAN POCKET";;
  all1) L="CLASSIC TILES HERO GRID TV DASH LIVE SIDE CROSS SPOT BAR SHELF HUB RESUME CHAN CIRCUIT LIBRARY STACKS TIMELINE ARCADE CONSOLES DISCS HERO_TILES TWIN_DESK TWIN_ICONS TWIN_SHOWCASE";;
  all2) L="CRATE CARDS CUSTOM POCKET_CLASSIC POCKET_RIBBON GREENCORE POCKET CUBE MEMCARD CASEFLOW BOX STORAGE FILESELECT ORBIT AIRY NIGHT BLADES BUBBLES CAMERA PANELS MAGAZINE SHOP TERMINAL CINEMA ARCTIC COVERDETAILS ARTLIB";;
  *) echo "set must be core | all1 | all2"; exit 2;;
esac
# 1. the target, through the same fail-closed check the guarded install uses
t=$(node tools/adb_mcp/guard.js check-target "$S") || { echo "STOP: guard check failed to run - nothing done"; exit 2; }
echo "$t" > "$OUT/target.json"
echo "$t" | grep -q '"qaInstallAllowed":true' || { echo "STOP: $S refused by guard.js - nothing done: $t"; exit 2; }
adb -s "$S" shell pm path com.shelf.launcher.qa > /dev/null 2>&1 || { echo "STOP: com.shelf.launcher.qa is not installed on $S (install it with the guarded install_apk first)"; exit 2; }
prod() { adb -s "$S" shell dumpsys package com.shelf.launcher | grep -E "versionCode=|lastUpdateTime=" | head -2 | tr -d '\r' | tr -s ' '; }
prod > "$OUT/production_before.txt"
adb -s "$S" shell dumpsys package com.shelf.launcher.qa | grep -m2 -E "versionName=|lastUpdateTime=" | tr -d '\r' > "$OUT/qa_build.txt"
# 2. the device scripts, LF-clean, and the session
sh tools/qa/tools/pushqa.sh "$S" || exit 2
adb -s "$S" shell "rm -f $D/out/${RUN}_*"
adb -s "$S" shell "cd $D && D64=${D64:-0} sh sb2session.sh $RUN '$L'" | tee "$OUT/session_log.txt"
grep -q "^ABORT" "$OUT/session_log.txt" && echo "The run aborted (QA app lost the front). Nothing was pressed. Bring the QA app back (am start of com.shelf.launcher.qa only), then: adb -s $S shell 'cd $D && sh sb2session.sh --restore'"
if [ "${COLD:-0}" = 1 ]; then for i in 1 2 3; do adb -s "$S" shell "cd $D && sh coldsample.sh ${RUN}_cold$i" | tee -a "$OUT/session_log.txt"; done; fi
adb -s "$S" shell "ls $D/out/ | grep '^${RUN}_'" | tr -d '\r' | while read -r f; do adb -s "$S" pull "$D/out/$f" "$OUT/$f" > /dev/null; done
# 3. grading: the manifest + fresh stills (runcheck --stills), and the production app unchanged
prod > "$OUT/production_after.txt"
python3 tools/qa/tools/runcheck.py "$OUT" "$RUN" --stills --json "$OUT/runcheck.json" > "$OUT/RESULT.txt"; rc=$?
# the same frames' layout dumps: the status cluster (2.0 ON shots) and the tile badges (D352) - graded, reported separately
python3 tools/qa/tools/statuscheck.py $(ls "$OUT"/${RUN}_*_on_*.json 2>/dev/null) --json "$OUT/statuscheck.json" > "$OUT/statuscheck.txt" 2>&1; sc=$?
python3 tools/qa/tools/badgecheck.py $(ls "$OUT"/${RUN}_TWIN_ICONS_badges_*.json 2>/dev/null) --gap-dp 6 --json "$OUT/badgecheck.json" > "$OUT/badgecheck.txt" 2>&1; bc=$?
echo "statuscheck (2.0 ON dumps): exit $sc - $(tail -1 "$OUT/statuscheck.txt")" >> "$OUT/RESULT.txt"
echo "badgecheck D352 (Twin icons, 6 dp): exit $bc - $(tail -1 "$OUT/badgecheck.txt")" >> "$OUT/RESULT.txt"
if cmp -s "$OUT/production_before.txt" "$OUT/production_after.txt"; then echo "production app: unchanged (read-only check)" >> "$OUT/RESULT.txt"
else echo "FAIL: production app install state changed during the run - stop and report" >> "$OUT/RESULT.txt"; rc=1; fi
cat "$OUT/RESULT.txt"
echo "evidence label: QA ($(tr '\n' ' ' < "$OUT/qa_build.txt")) serial $S - screenshots in $OUT for the owner's visual check"
exit $rc
