#!/bin/bash
# HW-40 read-only sampler (PC side): every 10 s for N samples - CPU maxes, GPU max/min level, hottest CPU zone, QA app pid / service.
# Reads only shell-readable files; writes nothing on the handheld.
S=MC94516AQF091001112; N=${1:-13}; TAG=${2:-sample}; export MSYS_NO_PATHCONV=1
for i in $(seq 0 $((N-1))); do
  adb -s $S shell 'c=/sys/devices/system/cpu/cpufreq; g=/sys/class/kgsl/kgsl-3d0; t=0; for z in /sys/class/thermal/thermal_zone*; do case $(cat $z/type) in cpu*) v=$(cat $z/temp); [ $v -gt $t ] && t=$v;; esac; done; echo "$(date +%T) p0max=$(cat $c/policy0/scaling_max_freq) p6max=$(cat $c/policy6/scaling_max_freq) gpuMax=$(cat $g/max_pwrlevel) gpuMin=$(cat $g/min_pwrlevel) cpuC=$((t/1000)) qaPid=$(pidof com.shelf.launcher.qa) tuneSvc=$(dumpsys activity services com.shelf.launcher.qa/com.shelf.launcher.device.tune.TuneService 2>/dev/null | grep -c ServiceRecord)"' | tr -d '\r' | sed "s/^/$TAG /"
  [ $i -lt $((N-1)) ] && sleep 10; true
done
