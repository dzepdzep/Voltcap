# Cloud-first development, local ADB only when needed (owner, 29 Nov 2026)

The GitHub repository is the source of truth. Claude Code **Cloud** does all development, builds, unit / Robolectric tests,
static checks, cloud renders and CI. The owner's Windows PC is turned on **only** for real-handheld ADB QA (and for release
signing, which never happens in the cloud). Nothing in the cloud reaches the PC, its ADB server or a handheld - no tunnels,
no exposed ADB, no remote workaround.

## 1. Cloud session (every task)
```bash
bash tools/cloud/setup_android.sh          # idempotent; the "Voltcap" cloud environment's setup script runs it at start
```
```bash
export ANDROID_HOME=$HOME/android-sdk VOLTCAP_CLOUD=1 VOLTCAP_MAVEN_MIRROR=https://maven-central.storage-download.googleapis.com/maven2/
```
```bash
G="--no-daemon --max-workers=3 -Dorg.gradle.jvmargs=-Xmx4g -Pkotlin.compiler.execution.strategy=in-process -PvoltcapCiWithoutDiscord=true"
```
- Compile app + tests: `bash ./gradlew $G :app:compileDebugUnitTestKotlin`
- Targeted tests: `bash ./gradlew $G :app:testDebugUnitTest --tests 'com.shelf.launcher.ui.SomeTest'`
- Static checks: `python3 tools/qa/tools/static_checks.py app/src/main/java/com/shelf/launcher`
- QA self-tests (after touching QA tools): `python3 tools/qa/selftest/test_qa.py`
- Cloud render of game windows (design review, **CLOUD RENDER evidence - never hardware**):
  `VOLTCAP_SHEET="CAMERA GREENCORE" bash ./gradlew $G :app:testDebugUnitTest --tests '*PageSheetRoboTest*'` ->
  `app/build/pagesheet/*.png` (KONKR 640 x 427 dp; `PageSheetRpcRoboTest` = RP Classic size, `rpc_` prefix).
- No KVM in the cloud: emulator QA is the GitHub workflow `emulator-qa-trial.yml` (EMULATOR evidence only).

Full suite, debug build and the signed QA APK run in GitHub Actions on push (existing pipeline, unchanged):
| Workflow | When | Gives |
|---|---|---|
| `verify-update-310.yml` "Verify Android update 310" | every push to `claude/**`, PRs | full unit suite (2 runners) + debug build - the mandatory gate |
| `qa-device-apk.yml` "QA app for handhelds" | push to `claude/**` whose head commit message contains `[qa-apk]`, or manual run | artifact `qa-device-apk-<full sha>`: `voltcap-qa-<sha7>.apk` signed with the pinned QA key + `SHA256SUMS` (14 days) |
| `emulator-qa-trial.yml` | manual or `[emulator-qa]` in the head commit | emulator QA of the QA app (never handheld evidence) |

The cloud has no QA signing key (by design): a locally built debug APK cannot update the QA app on the handhelds. Devices
only ever get the CI artifact.

## 2. Branches
- `main` = v0.7.0 (tag `v0.7.0`, db44e5c) - protected. Never pushed to directly; merged only through a PR with the owner's GO.
- One focused branch per task, from `main` (cloud sessions get a `claude/...` branch). Pull requests to `main` only when the
  owner asks; never merged or released without the owner's explicit GO.
- `claude/qa-0672-repair` (the hourly task's dev line) was cut before v0.7.0; its later polish (762a-769a) is merged into
  `claude/beautiful-edison-au83l0` (29 Nov) so it is not lost. Older experiment branches stay untouched until the owner decides.

## 3. When a change needs a real handheld
1. Finish everything the cloud can do; mark the hardware part NOT TESTED and add / extend a `HW-<n>` request in
   `docs/claude/HARDWARE_QA_QUEUE.md` (device, commit, why not emulator, exact script + arguments).
2. Commit and push the exact branch; make the head commit message contain `[qa-apk]` so CI signs the QA APK.
3. When "QA app for handhelds" is green for that commit, generate the packet:
   ```bash
   python3 tools/cloud/hw_handoff.py --hw HW-24,HW-30 --devices KONKR,"RP Classic" --apk-sha <sha256 from SHA256SUMS> --ci-run <run id>
   ```
   It refuses an unpushed or dirty commit, copies the HW sections, names serials from `tools/adb_mcp/qa_devices.json`, and
   writes `docs/claude/hw_handoffs/<date>-<sha7>.md`. Commit + push it.
4. Tell the owner in one line: devices, approx. minutes, the packet path. Then continue other cloud work. If the PC is not
   available, the request simply stays OPEN.

## 4. On the PC (only when the owner turns it on)
Start **Claude Code locally** in the project folder and paste the packet (or: "run docs/claude/hw_handoffs/<file>.md").
That local session:
- checks out the exact commit, downloads the CI artifact, compares the SHA-256;
- confirms each device is **USB** with `adb devices -l` and its serial, then installs with the guarded tool
  (`tools/adb_mcp` `install_apk` / `install_build`: QA app only, refuses `com.shelf.launcher`);
- runs only the named scripts (Level 1 QA app; Level 2 read-only production only if the request says so; Level 3 never
  without the owner's approval of that step);
- restores what it changed, stops recorders;
- commits the evidence to `docs/qa-evidence/hw-<date>-<sha7>/` and the HW status in the queue on the same branch, and pushes.
The cloud session then reads the evidence from GitHub and carries on.

## 5. Never
Expose or forward the PC's ADB server; connect to the PC from the cloud; test over wireless ADB; claim hardware verification
from the emulator, a Robolectric render or a simulated device; handle release signing keys or `*.properties` secrets in the
cloud; uninstall / clear / downgrade the owner's Voltcap; change Android system settings; merge or publish without GO.

## 6. Cloud environment settings (claude.ai/code -> environment "Voltcap")
- Setup script: `if [ -d Voltcap ]; then (cd Voltcap && bash tools/cloud/setup_android.sh); fi`
- Environment variables (not secrets): `VOLTCAP_CLOUD=1`,
  `VOLTCAP_MAVEN_MIRROR=https://maven-central.storage-download.googleapis.com/maven2/`
- No secrets are needed in the cloud. `VOLTCAP_QA_DEBUG_KEYSTORE_B64` stays a GitHub repository secret only.
- Network: the environment is currently unrestricted; if narrowed, it needs dl.google.com, services.gradle.org,
  maven.google.com, repo.maven.apache.org / the Google Maven mirror, and github.com.
