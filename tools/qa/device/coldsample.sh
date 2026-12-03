# VoltCap QA — cold start + first category switches with QaSampler on (main-thread stalls and picture decodes with
# their stacks: D24 / D25). Leaves the hooks and the sampler file off afterwards.
# 792: LEVEL 1 - the isolated QA app only (it used to cold-start the real Voltcap, which Batch 521 forbids; guard.js refused it).
# The QA app's own process is restarted for the cold start; nothing else is touched. Aborts with nothing pressed if the QA app
# isn't the resumed activity after the start.
P=com.shelf.launcher.qa
F=/sdcard/Android/data/$P/files
n=${1:-CS}
. ./qaguard.sh   # (the 15-minute cap; and the launch-block file: Back at the QA app's root never hands the screen to the home app, D334)
pm path $P > /dev/null 2>&1 || { echo "STOP: $P not installed - nothing pressed"; exit 1; }
touch $F/qa_nolaunch
# (797, D439: the RP Classic cold start went 1271 -> ~1840 ms with no change on the Classic start path; a freshly installed APK runs
# without its ahead-of-time compilation until Android's background dexopt. Read-only: the QA app's compile state and install time,
# so two builds are only compared at the same state.)
# (800, D443 - RP Classic 1 Dec: after the first start dumpsys also lists an entry "[status=error] ... [location is error]", and the
# first status= read was that one - every later sample said "error". The whole Dexopt block goes to the file; the summary is the
# first real status, with how many error entries there were.)
dumpsys package $P | sed -n '/Dexopt state/,/^$/p' > out/${n}_art.txt
upd=$(dumpsys package $P | grep -m1 -oE "lastUpdateTime=[0-9: -]+")
st=$(grep -oE "status=[a-z-]+" out/${n}_art.txt | grep -v "status=error" | head -1)
ne=$(grep -c "status=error" out/${n}_art.txt)
art="$upd ${st:-status=unknown} (error entries: $ne)"
echo "$art" >> out/${n}_art.txt
sh vqa.sh hooks on > /dev/null; touch $F/voltcap_test_sampler
am force-stop $P; sleep 1; logcat -c
am start -W -n $P/com.shelf.launcher.MainActivity > out/${n}_start.txt 2>&1; sleep 8
case "$(dumpsys activity activities | grep -m1 'ResumedActivity: ')" in *" $P/"*) ;; *) echo "ABORT: resumed is not $P - nothing pressed"; rm -f $F/voltcap_test_sampler; exit 2;; esac
sh vqa.sh seq "B" 200; sleep 2
sh vqa.sh seq "R2 W1200 R2 W1200 R2 W1500 L2 W800 L2 W800 L2 W800" 300; sleep 2
logcat -d -s VoltcapQA > out/${n}_qa.txt
rm -f $F/voltcap_test_sampler; sh vqa.sh hooks off > /dev/null; sh vqa.sh seq "B" 200
echo "coldsample $n: $(grep -E 'TotalTime|WaitTime' out/${n}_start.txt | tr '\n' ' ')$(grep -c ' stall ' out/${n}_qa.txt) stalls, $(grep -c ' decode ' out/${n}_qa.txt) decodes; art: $art"
