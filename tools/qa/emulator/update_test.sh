#!/usr/bin/env bash
# 823 - does the release really install over the version before it, start, and keep what the user set? The REAL signed files, on a throwaway
# emulator only (it refuses anything else: the owner's devices are never touched by this). Evidence label: EMULATOR.
#   update_test.sh OLD.apk NEW.apk OUT      -> OUT/verdict.txt ("VERDICT: PASS" or "VERDICT: FAIL"), OUT/summary.md, pictures
set -u
OLD=$1; NEW=$2; OUT=$3; P=com.shelf.launcher; D=/data/data/$P; mkdir -p "$OUT"; bad=0
note() { echo "$*" | tee -a "$OUT/summary.md"; }
check() { if [ "$2" = 0 ]; then note "PASS  $1"; else note "FAIL  $1"; bad=1; fi; }
end() { [ "$bad" = 0 ] && echo "VERDICT: PASS" > "$OUT/verdict.txt" || echo "VERDICT: FAIL" > "$OUT/verdict.txt"; cat "$OUT/summary.md" >> "$OUT/verdict.txt"; exit 0; }
note "EMULATOR update test: $(basename "$OLD") -> $(basename "$NEW")"
timeout 300 adb wait-for-device
[ "$(adb shell getprop ro.kernel.qemu | tr -d '\r')$(adb shell getprop ro.boot.qemu | tr -d '\r')" != "" ] || { note "not an emulator - nothing done"; bad=1; end; }
for _ in $(seq 60); do [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = 1 ] && break; sleep 3; done
adb root; sleep 3; timeout 60 adb wait-for-device
note "abis: $(adb shell getprop ro.product.cpu.abilist | tr -d '\r'), Android $(adb shell getprop ro.build.version.release | tr -d '\r')"
adb shell settings put secure lockscreen.disabled 1; adb shell wm dismiss-keyguard; adb shell svc power stayon true
adb shell wm density "${QA_DENSITY:-400}"; adb shell settings put global hide_error_dialogs 1
if adb shell pm path $P | grep -q package:; then note "Voltcap is on this emulator already - nothing done"; bad=1; end; fi
start() { adb shell am start -n $P/.MainActivity > /dev/null 2>&1; }
shot() { adb exec-out screencap -p > "$OUT/$1.png"; }
version() { adb shell dumpsys package $P | tr -d '\r' | sed -n 's/.*versionCode=\([0-9]*\).*/\1/p' | head -1; }
crashes() { adb logcat -d -b crash | grep -cE "Process: $P|>>> $P <<<"; }
anrs() { adb logcat -d -b events | grep -c "am_anr.*$P"; }
prefs() { rm -rf "$OUT/$1"; mkdir -p "$OUT/$1"; adb pull $D/shared_prefs "$OUT/$1" > /dev/null 2>&1; }

adb shell 'mkdir -p /sdcard/ROMs/snes /sdcard/ROMs/gba /sdcard/ROMs/n64 /sdcard/ROMs/psx; cd /sdcard/ROMs; touch "snes/Super Metroid (USA).sfc" "snes/Chrono Trigger (USA).sfc" "gba/Golden Sun (USA).gba" "n64/Mario Kart 64 (USA).z64" "psx/Vagrant Story (USA).bin" "snes/EarthBound (USA).sfc"'
adb logcat -b all -c
timeout 300 adb install -g "$OLD" > "$OUT/install_old.txt" 2>&1; check "the old version installs" $?
adb shell appops set $P MANAGE_EXTERNAL_STORAGE allow
v0=$(version); start; sleep 20; shot 1_old_first_start
[ "$(crashes)" = 0 ]; check "the old version ($v0) starts" $?
# what a user has: a ROM folder, a home layout that isn't the first one, a file of their own
adb shell am force-stop $P; prefs p0
python3 - "$OUT/p0/shared_prefs" <<'PY'
import os, sys, xml.etree.ElementTree as E
def put(f, k, v):
    p = os.path.join(sys.argv[1], f + ".xml"); r = E.parse(p).getroot() if os.path.isfile(p) else E.Element("map")
    for e in [e for e in r if e.get("name") == k]: r.remove(e)
    E.SubElement(r, "string", name=k).text = v; E.ElementTree(r).write(p, encoding="utf-8", xml_declaration=True)
put("library_settings", "root_path", "/storage/emulated/0/ROMs"); put("library_settings", "root_paths", "/storage/emulated/0/ROMs")
put("appearance", "home_layout", "TIMELINE"); put("qa_canary", "mine", "kept")
PY
U=$(adb shell stat -c %u $D | tr -d '\r')
for f in library_settings appearance qa_canary; do adb push "$OUT/p0/shared_prefs/$f.xml" $D/shared_prefs/$f.xml > /dev/null; done
adb shell "echo mine > $D/files/qa_canary.txt; chown -R $U:$U $D/shared_prefs $D/files; restorecon -R $D"
start; sleep 40; shot 2_old_home; adb shell input keyevent KEYCODE_DPAD_RIGHT; sleep 2; shot 3_old_moved
adb shell am force-stop $P; sleep 1; prefs before
first0=$(adb shell dumpsys package $P | tr -d '\r' | sed -n 's/.*firstInstallTime=//p' | head -1)

timeout 300 adb install -r "$NEW" > "$OUT/install_new.txt" 2>&1; check "the new version installs over it, no uninstall ($(tail -1 "$OUT/install_new.txt" | tr -d '\r'))" $?
v1=$(version); [ "${v1:-0}" -gt "${v0:-0}" ]; check "version code $v0 -> $v1" $?
[ "$first0" = "$(adb shell dumpsys package $P | tr -d '\r' | sed -n 's/.*firstInstallTime=//p' | head -1)" ]; check "it is an update of the same installation" $?
start; sleep 25; shot 4_new_first_start; pid1=$(adb shell pidof $P | tr -d '\r')
[ -n "$pid1" ]; check "the new version starts" $?
adb shell input keyevent KEYCODE_BACK; sleep 3; shot 5_new_home
adb shell input keyevent KEYCODE_DPAD_RIGHT; sleep 2; shot 6_new_moved
adb shell input keyevent KEYCODE_BUTTON_A; sleep 4; shot 7_new_button_a
adb shell input keyevent KEYCODE_BACK; sleep 3; adb shell am force-stop $P; start; sleep 25; shot 8_new_second_start
[ -n "$(adb shell pidof $P | tr -d '\r')" ]; check "it starts a second time" $?
c=$(crashes); [ "$c" = 0 ]; check "no crash ($c)" $?; a=$(anrs); [ "$a" = 0 ]; check "never stopped responding ($a)" $?
adb shell am force-stop $P; sleep 1; prefs after
[ "$(adb shell cat $D/files/qa_canary.txt | tr -d '\r')" = mine ]; check "the user's own files are still there" $?
python3 - "$OUT/before/shared_prefs" "$OUT/after/shared_prefs" > "$OUT/prefs.txt" <<'PY'
import glob, os, sys, xml.etree.ElementTree as E
def load(d): return {os.path.basename(f)[:-4]: {e.get("name"): (e.get("value"), e.text, [c.text for c in e]) for e in E.parse(f).getroot()} for f in glob.glob(d + "/*.xml")}
b, a = load(sys.argv[1]), load(sys.argv[2]); n = sum(map(len, b.values())); lost = [(f, k) for f in b for k in b[f] if k not in a.get(f, {})]
print(f"{len(b)} settings files with {n} values before; {len(lost)} values gone after")
for f, k in lost: print("GONE", f, k)
for f in b:
    for k in b[f]:
        if (f, k) not in lost and a[f][k] != b[f][k]: print("changed", f, k)
ok = all(a.get(f, {}).get(k, (0, 0))[1] == v for f, k, v in (("library_settings", "root_path", "/storage/emulated/0/ROMs"), ("appearance", "home_layout", "TIMELINE"), ("qa_canary", "mine", "kept")))
sys.exit(0 if ok and n > 5 and not [f for f in b if f not in a] else 1)
PY
check "the ROM folder, home layout and every settings file are still there ($(head -1 "$OUT/prefs.txt"))" $?
adb logcat -d -b crash > "$OUT/crash.txt"; adb logcat -d -t 4000 '*:W' > "$OUT/log.txt"
end
