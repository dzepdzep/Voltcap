#!/usr/bin/env python3
"""Cloud -> PC hardware-QA handoff packet (owner request 29 Nov 2026: cloud-first, the Windows PC only for real-device ADB).

Writes ONE self-contained Markdown packet for a Claude Code session running LOCALLY on the owner's Windows PC (where adb and
the guarded QA tools live). The packet names the exact commit, the CI-signed QA APK (workflow "QA app for handhelds",
artifact qa-device-apk-<sha>) and its SHA-256 when known, the devices (serials from tools/adb_mcp/qa_devices.json), the
exact HW-<n> requests copied from docs/claude/HARDWARE_QA_QUEUE.md, the safety level, and where the evidence goes.

The cloud never reaches the PC or a device: this script only reads the repository and writes the packet.

  python3 tools/cloud/hw_handoff.py --hw HW-24,HW-26 --devices KONKR,"RP Classic" [--apk-sha <sha256>] [--apk <file.apk>]
         [--ci-run <run id or URL>] [--out docs/claude/hw_handoffs] [--allow-unpushed]

Refuses (exit 2) when the work tree has uncommitted tracked changes or HEAD is not on origin (the PC must test the exact
pushed commit) - unless --allow-unpushed (draft only, the packet then says DRAFT - NOT TESTABLE).
"""
import argparse
import datetime as dt
import hashlib
import json
import os
import re
import subprocess
import sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
QUEUE = os.path.join(ROOT, "docs", "claude", "HARDWARE_QA_QUEUE.md")
DEVICES = os.path.join(ROOT, "tools", "adb_mcp", "qa_devices.json")
QA_PKG = "com.shelf.launcher.qa"
PROD_PKG = "com.shelf.launcher"
REPO = "dzepdzep/Voltcap"


def git(*a):
    return subprocess.run(["git", "-C", ROOT, *a], capture_output=True, text=True).stdout.strip()


def hw_sections(text, ids):
    """The '### HW-<n> ...' sections for these ids (up to the next ### heading), in the order asked; missing ids listed."""
    out, missing = [], []
    heads = [(m.start(), m.group(1)) for m in re.finditer(r"^### (HW-\d+)\b.*$", text, re.M)]
    for want in ids:
        hit = [i for i, (_, h) in enumerate(heads) if h == want]
        if not hit:
            missing.append(want)
            continue
        i = hit[0]
        end = heads[i + 1][0] if i + 1 < len(heads) else len(text)
        # stop early at a following '## ' (a new top-level section)
        sec = text[heads[i][0]:end]
        cut = re.search(r"^## ", sec[4:], re.M)
        out.append((sec[: cut.start() + 4] if cut else sec).rstrip())
    return out, missing


def device_rows(names, devs):
    rows, unknown = [], []
    for n in names:
        key = re.sub(r"^rp\b", "retroid pocket", n.strip().lower())
        key = {"gt78": "konkr", "odin": "odin 2", "flip 2": "flip 2", "thor": "ayn thor"}.get(key, key)
        hit = [d for d in devs if key in d["name"].lower() or key == d.get("serial", "").lower()]
        if hit:
            if hit[0] not in rows:
                rows.append(hit[0])
        else:
            unknown.append(n)
    return rows, unknown


def sha256_file(p):
    h = hashlib.sha256()
    with open(p, "rb") as f:
        for b in iter(lambda: f.read(1 << 20), b""):
            h.update(b)
    return h.hexdigest()


def packet(*, branch, sha, subject, hw_text, missing, devs, unknown, apk_sha, ci_run, draft, now, build=None):
    # (800, D443: [build] = the commit the APK was built from; [sha] = the commit the PC checks out - the build plus its pin /
    # ledger / packet commit, so builds.json has the APK's row and popclip grades it instead of INFRA "unknown build")
    build = build or sha
    short = build[:7]
    artifact = f"qa-device-apk-{build}"
    run_line = (f"https://github.com/{REPO}/actions/runs/{ci_run}" if ci_run and ci_run.isdigit() else ci_run) or \
        f"https://github.com/{REPO}/actions/workflows/qa-device-apk.yml?query=branch%3A{branch}"
    dev_lines = "\n".join(f"| {d['name']} | `{d.get('serial', '(model ' + d.get('model', '?') + ')')}` |" for d in devs) or "| (none named) | |"
    L = []
    L.append(f"# Hardware QA handoff {now:%Y-%m-%d} - {branch} @ {short}" + ("  (DRAFT - NOT TESTABLE: not pushed)" if draft else ""))
    L.append("")
    L.append("Paste this whole file into **Claude Code running locally on the owner's Windows PC** (the session with adb and the")
    L.append("guarded tools in `tools/adb_mcp`). The cloud built and tested everything it could; only the steps below need a handheld.")
    L.append("")
    L.append("## Exact build")
    if build != sha:
        L.append(f"- APK built from commit **`{build}`** on `{branch}`; the PC checks out **`{sha}`** ({subject}) - the same app code plus")
        L.append("  the APK's ledger row in tools/qa/builds.json (D443: at the build commit every popclip grade was INFRA 'unknown build').")
    else:
        L.append(f"- Branch `{branch}`, commit **`{sha}`** ({subject})")
    L.append(f"- The same APK is kept on branch `claude/qa-apk-pins`, folder `release-qa-{short}/` (the CI artifact expires after 14 days).")
    L.append(f"- QA APK = CI artifact **`{artifact}`** (workflow \"QA app for handhelds\", pinned QA key; package `{QA_PKG}`): {run_line}")
    L.append(f"- APK SHA-256: **`{apk_sha}`**" if apk_sha else
             "- APK SHA-256: read it from the artifact's `SHA256SUMS` (the CI job writes it) and compare before installing")
    L.append("")
    L.append("## Devices (USB only - check `adb devices -l`; a wireless / `ip:port` / `_adb-tls-connect` serial is NOT covered)")
    L.append("| Device | Serial |")
    L.append("|---|---|")
    L.append(dev_lines)
    if unknown:
        L.append(f"- Not in tools/adb_mcp/qa_devices.json (identify read-only first, add nothing without the owner): {', '.join(unknown)}")
    L.append("")
    L.append("## Safety (CLAUDE.md, Hardware QA levels)")
    L.append(f"- **LEVEL 1 - QA APP only** (`{QA_PKG}`). Never install, update, clear, launch, stop or press keys into `{PROD_PKG}`.")
    L.append("- Install only with the guarded tool (`install_apk` / `install_build` in tools/adb_mcp) - it refuses anything but the QA app.")
    L.append("- Every script confirms serial + QA app in front before a key; abort with nothing pressed if focus is lost.")
    L.append("- No system settings (Wi-Fi, Bluetooth, DND, brightness, refresh rate, font / display size); restore volume and the")
    L.append("  QA app's test values; stop recorders / test processes; max 15 minutes of physical QA per task.")
    L.append("- Evidence is labelled QA (build id) - never mixed with production, never replaced by emulator / cloud-render evidence.")
    L.append("")
    L.append("## Steps on the PC (Git Bash)")
    L.append("```bash")
    L.append(f"git fetch origin {branch} && git checkout --detach {sha}")
    L.append("```")
    L.append("```bash")
    L.append(f"gh run download --repo {REPO} -n {artifact} -D qa-apk/{short}")
    L.append("```")
    L.append("(No gh: download the artifact from the run page above and unzip it to `qa-apk/<short>`.)")
    L.append("```bash")
    L.append(f"sha256sum qa-apk/{short}/*.apk && cat qa-apk/{short}/SHA256SUMS")
    L.append("```")
    L.append("Then: `sh tools/qa/tools/pushqa.sh` (LF copies of the device scripts), install with the guarded `install_apk`")
    L.append(f"on each serial above, confirm `dumpsys package {QA_PKG}` shows the new build, and run the tests below.")
    L.append("")
    L.append("## Tests (copied from docs/claude/HARDWARE_QA_QUEUE.md)")
    if missing:
        L.append(f"- Not found in the queue: {', '.join(missing)}")
    L.append("")
    L.append("\n\n".join(hw_text) if hw_text else "(no HW request named)")
    L.append("")
    L.append("## Evidence back to GitHub")
    L.append(f"- Put screenshots / dumps / logs in `docs/qa-evidence/hw-{now:%Y%m%d}-{short}/` (one folder per run; PNG + the QaClip")
    L.append("  JSON + the script's verdict line). Only exit code 0 / PASS counts (tools/qa/README.md, \"Trusting a result\").")
    L.append(f"- Update each HW-<n> status in docs/claude/HARDWARE_QA_QUEUE.md (device, build id, PASS / FAIL / NOT TESTED, run tag).")
    L.append(f"- Commit on `{branch}` (fast-forward; `git checkout {branch} && git pull --ff-only` first) and push. Never main.")
    L.append("- Anything not run stays NOT TESTED with the reason. A FAIL gets a defect in tools/qa/defects.json.")
    return "\n".join(L) + "\n"


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("--hw", default="", help="comma-separated HW-<n> ids from the hardware queue")
    ap.add_argument("--devices", default="", help="comma-separated device names or serials (tools/adb_mcp/qa_devices.json)")
    ap.add_argument("--apk", help="a local QA APK to hash (it must be the CI-signed artifact to be installable on devices)")
    ap.add_argument("--apk-sha", help="the APK's SHA-256 if already known")
    ap.add_argument("--ci-run", help="the 'QA app for handhelds' run id or URL")
    ap.add_argument("--out", default=os.path.join(ROOT, "docs", "claude", "hw_handoffs"))
    ap.add_argument("--allow-unpushed", action="store_true")
    ap.add_argument("--build", help="the commit the APK was built from, when HEAD is its later pin / ledger commit (D443)")
    ap.add_argument("--stdout", action="store_true", help="print instead of writing a file")
    a = ap.parse_args(argv)

    branch = git("rev-parse", "--abbrev-ref", "HEAD")
    sha = git("rev-parse", "HEAD")
    subject = git("log", "-1", "--format=%s")[:120]
    dirty = git("status", "--porcelain", "--untracked-files=no")
    remote = git("rev-parse", "--verify", "-q", f"refs/remotes/origin/{branch}")
    pushed = bool(remote) and subprocess.run(["git", "-C", ROOT, "merge-base", "--is-ancestor", sha, remote]).returncode == 0
    draft = bool(dirty) or not pushed
    if draft and not a.allow_unpushed:
        why = "uncommitted tracked changes" if dirty else f"HEAD {sha[:7]} is not on origin/{branch} (push first)"
        print(f"HANDOFF REFUSED: {why}", file=sys.stderr)
        return 2
    if branch in ("main", "HEAD"):
        print(f"HANDOFF REFUSED: on {branch} - hardware QA runs on a development branch", file=sys.stderr)
        return 2

    build = git("rev-parse", a.build) if a.build else sha
    if build != sha and subprocess.run(["git", "-C", ROOT, "merge-base", "--is-ancestor", build, sha]).returncode != 0:
        print(f"HANDOFF REFUSED: build {build[:7]} is not an ancestor of HEAD {sha[:7]}", file=sys.stderr)
        return 2
    apk_sha_known = a.apk_sha or (sha256_file(a.apk) if a.apk else None)
    if apk_sha_known and not draft:
        with open(os.path.join(ROOT, "tools", "qa", "builds.json"), encoding="utf-8") as f:
            ledger = json.load(f)
        if not any(b.get("apk_sha256") == apk_sha_known for b in ledger.get("builds", [])):
            print("HANDOFF REFUSED: the APK's SHA-256 has no row in tools/qa/builds.json at HEAD - add the ledger row, commit, push, "
                  "then run this from that commit with --build <build commit> (D443)", file=sys.stderr)
            return 2

    ids = [x.strip().upper() for x in a.hw.split(",") if x.strip()]
    with open(QUEUE, encoding="utf-8") as f:
        hw_text, missing = hw_sections(f.read(), ids)
    with open(DEVICES, encoding="utf-8") as f:
        devs_all = json.load(f)["models"]
    devs, unknown = device_rows([x for x in a.devices.split(",") if x.strip()], devs_all)
    apk_sha = a.apk_sha or (sha256_file(a.apk) if a.apk else None)

    now = dt.datetime.now(dt.timezone.utc)
    text = packet(branch=branch, sha=sha, subject=subject, hw_text=hw_text, missing=missing, devs=devs, unknown=unknown,
                  apk_sha=apk_sha, ci_run=a.ci_run, draft=draft, now=now, build=build)
    if a.stdout:
        sys.stdout.write(text)
        return 0
    os.makedirs(a.out, exist_ok=True)
    path = os.path.join(a.out, f"{now:%Y%m%d}-{build[:7]}.md")
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(text)
    print(path)
    return 0


if __name__ == "__main__":
    sys.exit(main())
