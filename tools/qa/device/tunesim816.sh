#!/system/bin/sh
. "$(dirname "$0")/qaguard.sh" 2>/dev/null || . /data/local/tmp/vqa/qaguard.sh 2>/dev/null || { echo "qaguard.sh missing" >&2; exit 3; }
# 816 (owner 3 Dec 2026: "Complete HW-39 and the simulated HW-36 fail-safe checks first"): LEVEL 1, the isolated QA app ONLY, on its
# SIMULATED tuner (TuneSim - in memory). Nothing real is written: the isolated QA app never reaches the vendor root service
# (RootShell.lookup = null, update 500), so no clock, fan, thermal file or Android setting can change. Hooks only - no key is pressed.
#   sh tunesim816.sh run TAG [RPC|KONKR]     ~2 minutes; /sdcard/pc/TAG/{log.txt,qa_tunesim.log}; the PC grades qa_tunesim.log.
# HW-38 tables: the handheld's real table (table:RPC / table:KONKR). HW-36: fan Curve with the reading lost (temp:none) - the
# simulated fan goes to >= 80 % after the 6 s grace, the guard says blind after 10 s; the profile back to System hands the fan back.
# HW-39 (profile scope): own profile / inherited / device-wide sources while a simulated game runs, and the session ends with the game.
P=com.shelf.launcher.qa; TAG=$2; HH=${3:-RPC}; O=/sdcard/pc/$TAG; rm -rf $O; mkdir -p $O; L=$O/log.txt
F=/sdcard/Android/data/$P/files
log() { echo "$(date +%T) $*" >> $L; }
A() { am start -n $P/com.shelf.launcher.MainActivity "$@" >/dev/null 2>&1; }
S() { A --es voltcap_test_tunesim "$1"; sleep ${2:-1.5}; log "S $1"; }
[ "$1" = run ] || { echo "usage: sh tunesim816.sh run TAG [RPC|KONKR]"; exit 2; }
rm -f $F/qa_tunesim.log
S on 3; S "table:$HH" 2; S fan 1
S reset 2; S on 3; S "table:$HH" 2; S fan 1            # (reset clears the QA app's tuner store; the sim model starts fresh)
# --- HW-36: fan Curve, then the reading lost
S "global:OFF|none|CURVE" 2; S "heat:on|BALANCED|85" 1
S "launch:com.qa.tunegame|Tune Game|com.qa.tunegame" 5
S temp:60 6; S temp:60 2                               # a reading: the curve's own speed
S temp:none 3; S temp:none 5; S temp:none 6            # 3 / 8 / 14 s without a reading: grace, safe speed, blind
S temp:55 6                                            # readings back
S "global:OFF|none|SYSTEM" 4                           # the fan handed back to the handheld's mode
S end 3
# --- HW-39: scope of the active game's profile
S "global:OFF|BALANCED" 2
S "own:com.qa.owngame|OFF|EFFICIENT" 1
S "launch:com.qa.owngame|Own Game|com.qa.owngame" 5    # its own profile
S end 3
S "launch:com.qa.inherit|Inherit Game|com.qa.inherit" 5 # the device-wide one, inherited
S end 3                                                # back home: device-wide
S reset 2; S off 2
cp $F/qa_tunesim.log $O/qa_tunesim.log 2>/dev/null; rm -f $F/qa_tunesim.log
log "fatal=$(logcat -d -b crash | grep -c 'FATAL EXCEPTION')"
echo DONE >> $L
