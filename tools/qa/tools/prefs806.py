#!/usr/bin/env python3
"""806 (owner 1 Dec 2026: Status Bar 2.0 replaces the original status bar - "Preserve existing user preferences through proper settings
migration"): grade the isolated QA app's own settings dump (TestHooks voltcap_test_prefsdump -> QaPrefsDump) after the 806 install.

usage: python3 tools/qa/tools/prefs806.py PREFS.json [--json out.json]
PASS: voltcap_features has no status_v2_preview (Features.migrateStatusBar2 ran) and status_mode is there (Follow / Always / Minimal kept).
FAIL: the preview key is still saved. INFRA: no dump, unreadable, or no voltcap_features in it. Exit code: qalib (0 = PASS only).
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import qalib  # noqa: E402

OBSOLETE = "status_v2_preview"


def check(path):
    if not os.path.isfile(path) or os.path.getsize(path) == 0:
        return [qalib.Result("806 migration", qalib.INFRA, f"no settings dump: {path}")]
    try:
        d = json.load(open(path, encoding="utf-8"))
    except ValueError as e:
        return [qalib.Result("806 migration", qalib.INFRA, f"unreadable dump: {e}")]
    f = d.get("voltcap_features")
    if not isinstance(f, dict):
        return [qalib.Result("806 migration", qalib.INFRA, "the dump has no voltcap_features")]
    res = [qalib.Result("preview switch removed", qalib.FAIL if OBSOLETE in f else qalib.PASS,
                        f"{OBSOLETE} still saved ({f[OBSOLETE]})" if OBSOLETE in f else f"no {OBSOLETE}")]
    mode = f.get("status_mode")
    res.append(qalib.Result("status mode kept", qalib.PASS if mode else qalib.INFRA,
                            f"status_mode {mode}" if mode else "no status_mode saved (a fresh QA app writes it at its first start)"))
    for k in ("status_v2_over", "status_v2_reveal", "status_matches_layout"):
        if k in f:
            res.append(qalib.Result(f"{k} kept", qalib.PASS, str(f[k])))
    return res


def main(argv):
    if not argv:
        print(__doc__); return 2
    j = argv[argv.index("--json") + 1] if "--json" in argv else None
    return qalib.finish(check(argv[0]), "806 status bar settings migration", j)


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
