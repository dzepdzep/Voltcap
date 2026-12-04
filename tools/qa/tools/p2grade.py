#!/usr/bin/env python3
"""795 (D426, S1 + S2 1 Dec): grade a p2review.sh page-review walk pulled from a handheld - `sb2run.sh ... pages`.

  python3 p2grade.py RUN_DIR "LAYOUTS" [--json OUT.json]

p2review.sh writes no evidence manifest, so popclip.py graded every pages run INFRA ("run not bound to a build"). The walk's own
grader (tools/qa/emulator/grade_trial.py grade_p2_run - the same one the emulator review mode uses) checks the mechanics: every
layout walked, its page shots taken, no crash, no game launch reached, nothing the script marked NOT TESTED / FAIL, the QA app's
settings put back. The LOOK of the pages is the owner's review of the shots - a PASS here never stands for it.
Exit code: qalib (0 = PASS only).
"""
import json, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
sys.path.insert(0, os.path.join(HERE, "..", "emulator"))
import qalib  # noqa: E402
from grade_trial import grade_p2_run  # noqa: E402

MAP = {"PASS": qalib.PASS, "FAIL": qalib.FAIL, "INFRA": qalib.INFRA, "NOT TESTED": qalib.NOT_TESTED}


def main(argv):
    if len(argv) < 2:
        print(__doc__); return 2
    run, layouts = argv[0], argv[1].split()
    out = argv[argv.index("--json") + 1] if "--json" in argv else None
    v, why = grade_p2_run(run, layouts)
    res = [qalib.Result("page review walk " + " ".join(layouts), MAP.get(v, qalib.INFRA), why, run)]
    qalib.finish(res, f"p2review {os.path.basename(run.rstrip('/'))}", out)


if __name__ == "__main__":
    main(sys.argv[1:])
