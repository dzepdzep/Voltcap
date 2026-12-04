# VoltCap QA - Status Bar 2.0 + 792 stabilisation, one sitting per device (sessions S1 / S2 / S4 in
# docs/claude/RELEASE_COMPLETION_CHECKLIST.md). On the device:  cd /data/local/tmp/vqa && sh sb2session.sh RUN [LAYOUTS]
# LEVEL 1 - the isolated QA app only (com.shelf.launcher.qa). Session-only preview (voltcap_test_preview: nothing saved);
# the settings snapshot is put back at the end. Aborts with nothing pressed if the QA app isn't the resumed activity.
# Never touches com.shelf.launcher, system settings, saves or app data. Writes only out/.
#   1. every layout in LAYOUTS with the status bar (Status Bar 2.0 - the only one since 806), x1.0 and x1.3, plus x1.3 crowded
#      -> out/RUN_<L>_on_{x10,x13,x13c}.png      (owner judges by eye; tools/runcheck.py checks the manifest)
#   2. G1 / G2: Rental shop (2.0 ON, x1.0: 3 shelves - all 12 games expected), Cardboard box, Game shelf -> out/RUN_G_*.png
#   3. D64 (weak devices, S2): 2 min idle with the background clip, clip_idle_pause on vs off -> gfxinfo + current samples
#      in out/RUN_D64_{on,off}_*.txt (only when D64=1 is set)
#   sh sb2session.sh --restore      after an aborted run: the QA app's settings snapshot back, test fakes off (QA app only)
P=com.shelf.launcher.qa
if [ "$1" = --restore ]; then A0="am start -n $P/com.shelf.launcher.MainActivity"
  $A0 --es voltcap_test_status off > /dev/null 2>&1; $A0 --es voltcap_test_scale off > /dev/null 2>&1
  $A0 --es voltcap_test_snapshot restore > /dev/null 2>&1; sleep 1; $A0 --ez voltcap_test_preview false > /dev/null 2>&1
  echo "sb2session: QA app settings restored"; exit 0; fi
run=${1:?run name}; LAYOUTS=${2:-"CLASSIC HERO CINEMA ARCADE CASEFLOW NIGHT BAR CUBE BOX STORAGE MEMCARD LIBRARY CIRCUIT FILESELECT TERMINAL TIMELINE LIVE DASH SHOP CUSTOM CHAN POCKET"}
. ./guard.sh
. ./qaguard.sh   # (15-minute cap from here; QA_MAX_S may shorten it)
P=com.shelf.launcher.qa
pm path $P > /dev/null 2>&1 || { echo "STOP: $P not installed - nothing done"; exit 1; }
QF=/sdcard/Android/data/$P/files
touch $QF/qa_nolaunch   # (D334: Back at the QA root never hands the screen to the home app)
echo "target: serial=$(getprop ro.serialno) model=$(getprop ro.product.model) package=$P $(dumpsys package $P | grep -m1 versionName | tr -d ' ')"
A="am start -n $P/com.shelf.launcher.MainActivity"
fgq() { r=$(dumpsys activity activities | grep -m1 "ResumedActivity: "); case "$r" in *" $P/"*) ;; *) echo "ABORT: resumed is not $P - nothing pressed. Put the QA app's values back with: sh sb2session.sh --restore"; man_end $run; exit 2;; esac; }
CROWD="notes=3,pads=2,points=12345,trophy=2,batt=14,wifi=1"
man_start $run
# (806: Status Bar 2.0 is the only status bar - no "off" (today's band) stills any more; the "on" names stay for the graders)
for L in $LAYOUTS; do for m in on_x10 on_x13 on_x13c; do man_expect $run ${L}_$m; done; done
# (800, D422: the GREENCORE stills above are its GAMES page (D408) - its MENU page (the panel label / sub D422 fixed) as well)
case " $LAYOUTS " in *" GREENCORE "*) for m in menu_on_x10 menu_on_x13; do man_expect $run GREENCORE_$m; done;; esac
# (806: Channel with its own "Status bar" option on - it no longer takes the old band; the 2.0 cluster floats, the grid starts under it)
case " $LAYOUTS " in *" CHAN "*) for m in bar_on_x10 bar_on_x13 bar_on_x13c; do man_expect $run CHAN_$m; done;; esac
# (797, D440b: NOEXTRA=1 - the second half of a split suite skips the G1 / G2 and Twin icons shots the first half took)
[ "$NOEXTRA" = 1 ] || for g in SHOP BOX SHELF; do man_expect $run G_$g; done
[ "$NOEXTRA" = 1 ] || for s in x10 x13; do man_expect $run TWIN_ICONS_badges_$s; done
$A --es voltcap_test_snapshot save > /dev/null 2>&1; sleep 1
$A --ez voltcap_test_preview true > /dev/null 2>&1; sleep 2
# (795, D425: after another suite force-stopped the QA app, a fresh start opened "Who's playing?" and every case was skipped -
# qafresh.sh passes it with one guarded B, or stops with nothing pressed)
[ "$(cut -d' ' -f1 /sdcard/Android/data/com.shelf.launcher.qa/files/voltcap_qa_screen 2>/dev/null)" = PICKER ] && { sh qafresh.sh || { echo "ABORT: picker not passed - nothing pressed"; exit 2; }; }
fgq
shot() { # shot NAME   (past the run's deadline: the rest is skipped - an honest INFRA / SKIP, never a silent PASS)
  [ "$(date +%s)" -lt "$QA_T_END" ] || { man_skip $run $1 "15-minute cap reached"; return; }
  fgq; man_screen $run $1
  [ "$(screen_state)" = HOME ] || { man_skip $run $1 "not on the home screen ($(screen_state))"; return; }
  screencap -p out/${run}_$1.png
  # (792: the app's own layout dump of the same frame - statuscheck.py (cluster fit, no squeezed text) and badgecheck.py (D352:
  # badge gaps) grade it on the PC. A request file, never an intent, so nothing on screen changes.)
  rm -f $QF/qa_clip/${run}_$1.json; echo "${run}_$1" > $QF/qa_clip_req; chmod 666 $QF/qa_clip_req
  i=0; while [ ! -s $QF/qa_clip/${run}_$1.json ] && [ $i -lt 15 ]; do sleep 0.2; i=$((i + 1)); done
  cp $QF/qa_clip/${run}_$1.json out/ 2>/dev/null
  man_done $run $1
}
for L in $LAYOUTS; do
  $A --es voltcap_test_layout $L > /dev/null 2>&1; sleep 3
  # (797, D408: a fresh QA process opens Green core on its MENU page - the GAMES page's header is the one the 2.0 cluster met)
  [ "$L" = GREENCORE ] && { $A --es voltcap_test_gcpage GAMES > /dev/null 2>&1; sleep 2; }
  $A --es voltcap_test_scale off > /dev/null 2>&1; sleep 2; shot ${L}_on_x10
  $A --es voltcap_test_scale "font=1.3,density=1.15" > /dev/null 2>&1; sleep 2; shot ${L}_on_x13
  $A --es voltcap_test_status "$CROWD" > /dev/null 2>&1; sleep 2; shot ${L}_on_x13c
  $A --es voltcap_test_status off > /dev/null 2>&1
  $A --es voltcap_test_scale off > /dev/null 2>&1
  # (806: Channel with Voltcap's status bar switched on in its layout options - the floating cluster; put back off after)
  if [ "$L" = CHAN ]; then
    $A --es voltcap_test_pref "chan_status_bar=true" > /dev/null 2>&1; sleep 2; shot CHAN_bar_on_x10
    $A --es voltcap_test_scale "font=1.3,density=1.15" > /dev/null 2>&1; sleep 2; shot CHAN_bar_on_x13
    $A --es voltcap_test_status "$CROWD" > /dev/null 2>&1; sleep 2; shot CHAN_bar_on_x13c
    $A --es voltcap_test_status off > /dev/null 2>&1; $A --es voltcap_test_scale off > /dev/null 2>&1
    $A --es voltcap_test_pref "chan_status_bar=false" > /dev/null 2>&1; sleep 1
  fi
  # (800, D422: Green core's MENU page - x1.0 (the owner's glance at the sub line) and x1.3)
  if [ "$L" = GREENCORE ]; then
    $A --es voltcap_test_gcpage MENU > /dev/null 2>&1; sleep 2; shot GREENCORE_menu_on_x10
    $A --es voltcap_test_scale "font=1.3,density=1.15" > /dev/null 2>&1; sleep 2; shot GREENCORE_menu_on_x13
    $A --es voltcap_test_scale off > /dev/null 2>&1
  fi
  echo "$L done"
done
# G1 / G2: the 3D cases on the device (the cloud renderer can't draw them inside translated layers - Case3DIsolation792RoboTest)
if [ "$NOEXTRA" != 1 ]; then
for g in SHOP BOX SHELF; do $A --es voltcap_test_layout $g > /dev/null 2>&1; sleep 4; shot G_$g; done
# D352: Twin icons tiles' console / progress badges (badgecheck.py --gap-dp 6 on the dumps), x1.0 and x1.3
$A --es voltcap_test_layout TWIN_ICONS > /dev/null 2>&1; sleep 4
shot TWIN_ICONS_badges_x10
$A --es voltcap_test_scale "font=1.3,density=1.15" > /dev/null 2>&1; sleep 2; shot TWIN_ICONS_badges_x13
fi
$A --es voltcap_test_scale off > /dev/null 2>&1
# 2.0 glide frame pacing (GLIDE=1, S2 RP Classic - the weakest GPU): Bar with 2.0 ON, the status cluster changed 8 times (a
# notification count, a pad, battery) while gfxinfo records; the summary is read on the PC (janky % / 90th percentile).
if [ "$GLIDE" = 1 ]; then
  fgq; $A --es voltcap_test_layout BAR > /dev/null 2>&1; sleep 3
  sh vqa.sh perf_reset > /dev/null
  for v in "notes=1" "notes=2,pads=1" "notes=3,pads=2,batt=40" "notes=3,pads=2,batt=14,wifi=1" "notes=2" "pads=1" "batt=60" off; do
    $A --es voltcap_test_status "$v" > /dev/null 2>&1; sleep 1
  done
  sh vqa.sh perf_dump ${run}_glide > /dev/null
fi
# D64: the idle clip on vs off (S2, RP Classic). Read-only samples: gfxinfo + battery current (no system setting changed).
if [ "$D64" = 1 ]; then
  for v in on off; do
    fgq; $A --es voltcap_test_pref "clip_idle_pause=$([ $v = on ] && echo true || echo false)" > /dev/null 2>&1
    $A --es voltcap_test_layout CLASSIC > /dev/null 2>&1; sleep 3
    sh vqa.sh perf_reset > /dev/null; : > out/${run}_D64_${v}_current.txt
    for s in $(seq 1 24); do cat /sys/class/power_supply/battery/current_now >> out/${run}_D64_${v}_current.txt 2>/dev/null; sleep 5; done
    sh vqa.sh perf_dump ${run}_D64_$v > /dev/null
  done
fi
man_end $run
$A --es voltcap_test_status off > /dev/null 2>&1; $A --es voltcap_test_scale off > /dev/null 2>&1
$A --es voltcap_test_snapshot restore > /dev/null 2>&1; sleep 1
$A --ez voltcap_test_preview false > /dev/null 2>&1
echo "sb2session $run finished - pull out/ and run: python3 tools/qa/tools/runcheck.py <dir> $run --stills"
