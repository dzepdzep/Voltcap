# VoltCap QA - start the isolated QA app in a FRESH process on its home screen (795: D424 / D425, S1 + S2 1 Dec).
#   cd /data/local/tmp/vqa && sh qafresh.sh [LOG]      exit 0 = the QA app is in front on its HOME screen; else nothing pressed
# LEVEL 1 - com.shelf.launcher.qa only: force-stops and starts the QA package (never the owner's Voltcap), launches blocked.
# D424: a second preview session in one QA process fell back to the saved layout - every suite now starts in a new process.
# D425: a fresh start can open "Who's playing?" - passed with ONE B, only while the QA app has the focus and its own screen mark
# says PICKER (winguard.sh wg_pass_picker); anything else in front = ABORT, nothing pressed.
P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; TAG=qafresh; WG_LOG=${1:-/data/local/tmp/vqa/out/qafresh_log.txt}
pm path $P > /dev/null 2>&1 || { echo "STOP: $P not installed - nothing done"; exit 1; }
dumpsys power | grep -q "mWakefulness=Awake" || { echo "STOP: display asleep - not woken (owner rule)"; exit 3; }
dumpsys window | grep -qE "isKeyguardShowing=true|mDreamingLockscreen=true" && { echo "STOP: locked - not unlocked"; exit 3; }
. ./winguard.sh
mkdir -p $F 2>/dev/null; touch $F/qa_nolaunch
am force-stop $P; sleep 1
am start -n $P/com.shelf.launcher.MainActivity --ez voltcap_test_nolaunch true > /dev/null 2>&1
i=0; while [ $i -lt 20 ]; do m=$(wg_mark); [ "$m" = HOME ] || [ "$m" = PICKER ] && break; sleep 0.5; i=$((i + 1)); done
case "$(dumpsys activity activities | grep -m1 'ResumedActivity: ')" in *" $P/"*) ;; *) echo "ABORT: the QA app is not in front after its start - nothing pressed"; exit 2;; esac
# (797, D435 - S1 / S2 re-run 1 Dec: the app wrote PICKER before Android gave its window the focus; mCurrentFocus read null and
# wg_pass_picker aborted every suite as "nothing (asleep?)". Wait up to 5 s for the QA window's focus; nothing is pressed here.)
i=0; while [ $i -lt 10 ]; do case "$(wg_focus)" in *" $P/"*) break;; esac; sleep 0.5; i=$((i + 1)); done
# (797, D435 part 2 - KONKR, build fdc18e5: a fresh start writes HOME at ~1 s and opens the picker at ~3 s, so the loop above
# stopped on the first HOME, no B was pressed and a whole suite (115 stills) was taken on the picker. HOME must hold 6 s.)
i=0; while [ $i -lt 12 ] && [ "$(wg_mark)" = HOME ]; do sleep 0.5; i=$((i + 1)); done
i=0; while [ $i -lt 10 ]; do case "$(wg_focus)" in *" $P/"*) break;; esac; sleep 0.5; i=$((i + 1)); done
wg_pass_picker
sleep 2
[ "$(wg_mark)" = HOME ] || { echo "ABORT: the QA app shows $(wg_mark), not its home - nothing more pressed"; exit 2; }
echo "qafresh: QA app fresh on its home ($(dumpsys package $P | grep -m1 versionName | tr -d ' '))"
