# HW-40 PC-side restore (reviewed): only id | snap | restore; paths fixed here.
case "$1" in id|snap) m=$1;; restore) m="restore /data/local/tmp/tdphw/orig.txt";; *) echo refused; exit 2;; esac
CLASSPATH=/data/local/tmp/tdphw/prestore.dex exec app_process /system/bin PRestore $m
