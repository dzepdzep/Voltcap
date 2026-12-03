#!/bin/sh
# Owner-check automation helpers (LEVEL 1, QA app only). Source it: . oc.sh SERIAL OUTDIR
# Every key / tap goes through fgq first: the QA app must be the resumed activity, else STOP with nothing pressed.
# Never targets com.shelf.launcher; no system settings; only `am start -n com.shelf.launcher.qa/...` intents.
export MSYS_NO_PATHCONV=1
S=$1; O=$2; P=com.shelf.launcher.qa; F=/sdcard/Android/data/$P/files; D=/data/local/tmp/vqa
mkdir -p "$O"
node tools/adb_mcp/guard.js check-target "$S" | grep -q '"qaInstallAllowed":true' || { echo "STOP: guard refused $S"; return 2 2>/dev/null || exit 2; }
A() { adb -s "$S" shell "am start -n $P/com.shelf.launcher.MainActivity $* > /dev/null 2>&1"; }
fgq() { adb -s "$S" shell "dumpsys activity activities | grep -m1 'ResumedActivity: '" | grep -q " $P/" && return 0
        echo "STOP: QA app not in front on $S - nothing pressed" | tee -a "$O/log.txt"; return 1; }
wake() { adb -s "$S" shell "dumpsys power | grep -q mWakefulness=Awake || input keyevent KEYCODE_WAKEUP"; }
key() { wake; fgq || return 1; adb -s "$S" shell input ${SRC:-gamepad} keyevent "KEYCODE_$1"; echo "key ${SRC:-gamepad} $1" >> "$O/log.txt"; sleep "${2:-0.9}"; }
combo() { wake; fgq || return 1; adb -s "$S" shell input ${SRC:-gamepad} keycombination -t 300 "$@"; echo "combo $*" >> "$O/log.txt"; sleep 1; }
tap() { wake; fgq || return 1; adb -s "$S" shell input tap "$1" "$2"; echo "tap $1 $2" >> "$O/log.txt"; sleep "${3:-1}"; }
shot() { wake; adb -s "$S" exec-out screencap -p > "$O/$1.png"; echo "shot $1" >> "$O/log.txt"; }
clip() { wake; adb -s "$S" shell "rm -f $F/qa_clip/$1.json; echo $1 > $F/qa_clip_req"
         j=0; while [ $j -lt 30 ]; do adb -s "$S" shell "[ -s $F/qa_clip/$1.json ]" && break; sleep 0.3; j=$((j+1)); done
         adb -s "$S" pull "$F/qa_clip/$1.json" "$O/$1.json" > /dev/null 2>&1; }
foc() { grep -o '"focusedGame":"[^"]*"' "$O/$1.json" 2>/dev/null | head -1 | sed 's/.*\///; s/"$//'; }
picker() { for i in 1 2 3; do adb -s "$S" shell "grep -q '^PICKER' $F/voltcap_qa_screen 2>/dev/null" || break; key BUTTON_B 1.5; done; }
