#!/usr/bin/env python3
"""821: the GitHub release build's own checks and packing (.github/workflows/release-build.yml). Never prints a secret value.

  python3 tools/release/ci_release.py preflight 0.7.2          # before the owner is asked: version, notes, tag, CI state
  python3 tools/release/ci_release.py collect 0.7.2 OUT        # after the build: identity, signer, secret scan, the files to attach
  python3 tools/release/ci_release.py verify OUT               # OUT's files are the ones collect wrote (SHA256SUMS.txt)

Same names and order as release.ps1: the compat APK first (0.6.60's updater takes the first plain .apk).
"""
import datetime, hashlib, json, os, re, shutil, subprocess, sys, zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SIGNER = "88ce4b67ae3825a04585114aec25cfaf5023e0b55cfdb61f375d30945f344197"  # the release key's certificate (public)
PACKAGE = "com.shelf.launcher"
CI_CHECKS = ("Verify Android update 310", "QA tooling checks")  # workflow names that must be green on the commit


def gradle_version(text):
    """(versionName, versionCode) of app/build.gradle.kts."""
    name = re.search(r'versionName\s*=\s*"([^"]+)"', text)
    code = re.search(r"versionCode\s*=\s*(\d+)", text)
    if not name or not code:
        raise SystemExit("no versionName / versionCode in app/build.gradle.kts")
    return name.group(1), int(code.group(1))


def user_notes(text):
    """The user-facing part of RELEASE_<v>_NOTES.md: under '## Release notes', up to the next '## '."""
    m = re.search(r"^## Release notes[^\n]*\n(.*?)(?=^## |\Z)", text, re.S | re.M)
    out = (m.group(1) if m else "").strip()
    if len(out) < 40:
        raise SystemExit("the notes file has no '## Release notes' section")
    return out + "\n"


def ci_problems(runs, names=CI_CHECKS):
    """What of [names] isn't green, from the commit's workflow runs (newest first)."""
    out = []
    for n in names:
        r = next((r for r in runs if r.get("name") == n), None)
        if r is None:
            out.append(f"{n}: never ran on this commit")
        elif r.get("status") != "completed":
            out.append(f"{n}: still {r.get('status')}")
        elif r.get("conclusion") != "success":
            out.append(f"{n}: {r.get('conclusion')}")
    return out


def notes_path(version):
    return os.path.join(ROOT, "docs", "claude", f"RELEASE_{version}_NOTES.md")


def gh(*a):
    return subprocess.run(["gh", "api", *a], capture_output=True, text=True)


def preflight(version):
    bad = []
    if not re.fullmatch(r"\d+\.\d+\.\d+", version):
        raise SystemExit("the version must look like 0.7.2")
    name, code = gradle_version(open(os.path.join(ROOT, "app", "build.gradle.kts"), encoding="utf-8").read())
    if name != version:
        bad.append(f"the code is version {name}, not {version}")
    if os.path.isfile(notes_path(version)):
        user_notes(open(notes_path(version), encoding="utf-8").read())
    else:
        bad.append(f"docs/claude/RELEASE_{version}_NOTES.md is missing")
    repo, sha = os.environ["GITHUB_REPOSITORY"], os.environ["GITHUB_SHA"]
    t = gh(f"repos/{repo}/git/ref/tags/v{version}")
    if t.returncode == 0:
        bad.append(f"v{version} exists already - a released version is never rebuilt")
    elif "404" not in t.stderr + t.stdout:
        bad.append("GitHub didn't say whether the tag exists")
    r = gh(f"repos/{repo}/actions/runs?head_sha={sha}&per_page=100")
    bad += ci_problems(json.loads(r.stdout).get("workflow_runs", [])) if r.returncode == 0 else ["GitHub didn't list the commit's checks"]
    for b in bad:
        print(f"::error::{b}")
    print(f"preflight {version} ({code}) at {sha[:8]}: {'FAIL' if bad else 'PASS'}")
    return 1 if bad else 0


def sha256(path):
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for b in iter(lambda: f.read(1 << 20), b""):
            h.update(b)
    return h.hexdigest()


def dm_name(variant, min_api):
    api = 31 if int(min_api) >= 31 else 28
    return f"voltcap-{'compat-' if variant == 'compat' else ''}profile-api{api}.dm"


def identity_problems(ident, signer, version, code):
    want = {"package": PACKAGE, "versionName": version, "versionCode": code}
    out = [f"{k} is {ident.get(k)}, not {v}" for k, v in want.items() if str(ident.get(k)) != str(v)]
    if ident.get("debuggable") not in (None, False, 0, "false"):
        out.append("it is debuggable")
    if signer != SIGNER:
        out.append(f"signed with {str(signer)[:8]}..., not the release key {SIGNER[:8]}...")
    return out


def collect(version, out):
    sys.path.insert(0, os.path.join(ROOT, "tools", "release"))
    import apk_secret_scan as scan
    name, code = gradle_version(open(os.path.join(ROOT, "app", "build.gradle.kts"), encoding="utf-8").read())
    if name != version:
        raise SystemExit(f"the code is version {name}, not {version}")
    if os.path.exists(out):
        raise SystemExit(f"{out} exists already")
    os.makedirs(out)
    bad, apks, order = [], [], []
    for variant in ("compat", "release"):
        d = os.path.join(ROOT, "app", "build", "outputs", "apk", variant)
        m = json.load(open(os.path.join(d, "output-metadata.json"), encoding="utf-8"))
        src = os.path.join(d, m["elements"][0]["outputFile"])
        dst = os.path.join(out, f"Voltcap-{version}{'-compat' if variant == 'compat' else ''}.apk")
        shutil.copy2(src, dst)
        bad += [f"{variant}: {p}" for p in identity_problems(scan.manifest_identity(dst), scan.signer_sha256(dst), version, code)]
        apks.append(dst); order.append(dst)
        for bp in m.get("baselineProfiles", []):
            for f in bp.get("baselineProfiles", [])[:1]:
                p = os.path.join(d, *f.split("/"))
                if os.path.isfile(p):
                    dm = os.path.join(out, dm_name(variant, bp.get("minApi", 28)))
                    shutil.copy2(p, dm); order.append(dm)
    if scan.main([*apks, f"--props={ROOT}"]) != 0:
        bad.append("the secret scan failed (above)")
    mapping = os.path.join(ROOT, "app", "build", "outputs", "mapping", "release", "mapping.txt")
    if os.path.isfile(mapping):
        z = os.path.join(out, f"mapping-{version}.zip")
        with zipfile.ZipFile(z, "w", zipfile.ZIP_DEFLATED) as f:
            f.write(mapping, "mapping.txt")
        order.append(z)
    else:
        bad.append("no mapping.txt (R8 didn't run?)")
    if bad:
        for b in bad:
            print(f"::error::{b}")
        shutil.rmtree(out)  # nothing half-checked is left to publish
        return 1
    order.sort(key=lambda p: (not p.endswith("-compat.apk"), not p.endswith(".apk"), os.path.basename(p)))
    with open(os.path.join(out, "SHA256SUMS.txt"), "w", encoding="utf-8", newline="\n") as f:
        for p in order:
            f.write(f"{sha256(p)}  {os.path.basename(p)}\n")
    with open(os.path.join(out, "notes.md"), "w", encoding="utf-8", newline="\n") as f:
        f.write(user_notes(open(notes_path(version), encoding="utf-8").read()))
    print(f"collected {version} ({code}), {datetime.datetime.now(datetime.timezone.utc):%Y-%m-%d %H:%M} UTC:")
    print(open(os.path.join(out, "SHA256SUMS.txt"), encoding="utf-8").read())
    return 0


def verify(out):
    lines = [l.split() for l in open(os.path.join(out, "SHA256SUMS.txt"), encoding="utf-8") if l.strip()]
    listed = {n for _, n in lines}
    bad = [n for d, n in lines if os.path.basename(n) != n or not os.path.isfile(os.path.join(out, n)) or sha256(os.path.join(out, n)) != d]
    bad += [n for n in os.listdir(out) if n not in listed | {"SHA256SUMS.txt", "notes.md"}]
    if not any(n.endswith("-compat.apk") for n in listed) or len([n for n in listed if n.endswith(".apk")]) != 2:
        bad.append("not exactly the two APKs")
    for b in bad:
        print(f"::error::{b}: not the file that was built and checked")
    print("verify:", "FAIL" if bad else "PASS")
    return 1 if bad else 0


if __name__ == "__main__":
    a = sys.argv[1:]
    if a[:1] == ["preflight"] and len(a) == 2:
        sys.exit(preflight(a[1]))
    if a[:1] == ["collect"] and len(a) == 3:
        sys.exit(collect(a[1], a[2]))
    if a[:1] == ["verify"] and len(a) == 2:
        sys.exit(verify(a[1]))
    sys.exit(__doc__)
