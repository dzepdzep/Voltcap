#!/bin/bash
# all_sets.sh <python with bpy> <work folder>: sculpts, bakes and packs every set of all_sets.txt ("set model:piece ... | other colours") into the app's assets. Start it twice to have two sets on the way at once
# (sculpting side by side, one bake at a time: each needs about 5 GB). A set takes some 5 minutes, each more colour 2. all_sets.n in the work folder says which line comes next; say.txt what has happened.
P=$1; S=$2; C=$(cd "$(dirname "$0")" && pwd); A=$C/../../app/src/main/assets/museum/consoles3d; export PYTHONDONTWRITEBYTECODE=1 STEP=${STEP:-0.6}; O=$S/say.txt; cd "$C"; mkdir -p "$S/sets" "$S/bake"; [ -f "$S/all_sets.n" ] || echo 1 > "$S/all_sets.n"
next() { flock "$S/n.lock" bash -c "n=\$(cat '$S/all_sets.n'); sed -n \"\${n}p\" all_sets.txt; echo \$((n+1)) > '$S/all_sets.n'"; }
say() { grep -iE "error|Trace|killed|no colour|KB" "$1" | tail -3 >> "$O"; }
while true; do l=$(next); [ -z "$l" ] && break
set -- ${l%%|*}; k=$1; shift; looks=""; case "$l" in *"|"*) looks=${l#*|};; esac; B=$S/sets/$k; mkdir -p "$B"; L=$B.log; names=$(echo "$@" | tr ':' '_'); echo "== $k $(date +%T)" >> "$O"
"$P" build.py "$B" "$@" > "$L" 2>&1; say "$L"; flock "$S/bake.lock" "$P" bake.py "$B" "$S/bake" $k $names 2048 > "$L" 2>&1; say "$L"; "$P" pack.py "$S/bake" "$A" $k 2048 > "$L" 2>&1; say "$L"; "$P" sets.py "$B" "$S/bake" "$A" $k > "$L" 2>&1; say "$L"
for look in $looks; do mkdir -p "$B/look"; ONLY=master LOOK=$look "$P" build.py "$B/look" "$@" > "$L" 2>&1; say "$L"; LOOK=$look flock "$S/bake.lock" "$P" bake.py "$B/look" "$S/bake" $k $names 2048 > "$L" 2>&1; say "$L"; LOOK=$look "$P" pack.py "$S/bake" "$A" $k 2048 > "$L" 2>&1; say "$L"; done
[ -n "$looks" ] && "$P" sets.py "$B" "$S/bake" "$A" $k > "$L" 2>&1; echo "done $k $(date +%T)" >> "$O"; done
