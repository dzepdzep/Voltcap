#!/usr/bin/env python3
"""VoltCap QA self-tests: the QA tools are run on intentionally BROKEN fixtures and must say so.

  python3 tools/qa/selftest/test_qa.py            (stdlib unittest; ffmpeg + numpy + Pillow for the video tests)

What they prove (each is a false pass the QA system used to allow, or could):
  missing / empty / truncated / garbage / stale recordings, too-short recordings -> INFRA, never PASS
  missing / empty / crashed / key-less / incomplete logs -> INFRA or FAIL, never PASS
  wrong screen (profile picker) -> FAIL; unknown screen -> INFRA
  an interrupted sweep, an expected-but-never-run item, an empty suite -> INFRA / NOT TESTED
  SKIP and NOT TESTED never produce exit 0
  frames.py decodes the recent Thor (960x540 @120) and emulator (portrait @60) recording formats (IndexError regression)
  a real 1-frame flash is found; duplicate-label controls are told apart
Tests that need ffmpeg are SKIPped when it is missing, unless QA_REQUIRE_FFMPEG=1 (set in CI) - then they FAIL.
"""
import glob, json, os, re, shutil, subprocess, sys, tempfile, time, unittest

HERE = os.path.dirname(os.path.abspath(__file__))
TOOLS = os.path.join(os.path.dirname(HERE), "tools")
FIX = os.path.join(HERE, "fixtures")
sys.path.insert(0, TOOLS)
import qalib
from qalib import PASS, FAIL, INFRA, SKIP, NOT_TESTED, Result

HAVE_FFMPEG = bool(shutil.which("ffmpeg") and shutil.which("ffprobe"))
try:
    import numpy, PIL  # noqa
    HAVE_NUMPY = True
except ImportError:
    HAVE_NUMPY = False
REQUIRE = os.environ.get("QA_REQUIRE_FFMPEG") == "1"


def needs_video(f):
    if HAVE_FFMPEG and HAVE_NUMPY:
        return f
    if REQUIRE:
        def fail(self):
            self.fail("ffmpeg / numpy / Pillow are required here (QA_REQUIRE_FFMPEG=1) but missing")
        return fail
    return unittest.skip("ffmpeg / numpy / Pillow not installed")(f)


def run(script, *args):
    p = subprocess.run([sys.executable, os.path.join(TOOLS, script), *map(str, args)], capture_output=True, text=True,
                       encoding="utf-8", errors="replace")
    return p.returncode, p.stdout + p.stderr


def make_video(path, w=480, h=270, fps=60, frames=60, static=False, flash_at=None):
    src = f"color=c=0x203040:s={w}x{h}:r={fps}" if static else f"testsrc2=s={w}x{h}:r={fps}"
    vf = "format=yuv420p"
    if flash_at is not None:
        vf = f"drawbox=x=0:y=0:w=iw/2:h=ih/2:color=magenta:t=fill:enable='eq(n\\,{flash_at})'," + vf
    subprocess.run(["ffmpeg", "-y", "-v", "error", "-f", "lavfi", "-i", src, "-frames:v", str(frames), "-vf", vf,
                    "-c:v", "libx264", "-preset", "ultrafast", "-movflags", "+faststart", path], check=True)


class Base(unittest.TestCase):
    def setUp(self):
        self.d = tempfile.mkdtemp(prefix="qa_selftest_")
        self.addCleanup(shutil.rmtree, self.d, True)

    def p(self, *a):
        return os.path.join(self.d, *a)

    def write(self, name, text):
        with open(self.p(name), "w", encoding="utf-8", newline="\n") as f:
            f.write(text)
        return self.p(name)


class TestResultModel(unittest.TestCase):
    def test_empty_suite_is_not_a_pass(self):
        self.assertEqual(qalib.verdict([]), NOT_TESTED)
        self.assertNotEqual(qalib.exit_code([]), 0)

    def test_skip_and_not_tested_never_pass(self):
        self.assertNotEqual(qalib.exit_code([Result("a", SKIP)]), 0)
        self.assertNotEqual(qalib.exit_code([Result("a", NOT_TESTED)]), 0)
        self.assertNotEqual(qalib.exit_code([Result("a", PASS), Result("b", SKIP)]), 0)
        self.assertEqual(qalib.exit_code([Result("a", PASS), Result("b", PASS)]), 0)

    def test_worst_status_wins(self):
        self.assertEqual(qalib.verdict([Result("a", PASS), Result("b", FAIL), Result("c", INFRA)]), INFRA)
        self.assertEqual(qalib.verdict([Result("a", PASS), Result("b", FAIL)]), FAIL)
        self.assertEqual(qalib.verdict([Result("a", SKIP), Result("b", PASS)]), SKIP)

    def test_wrong_screen(self):
        self.assertEqual(qalib.check_screen("PICKER", "HOME").status, FAIL)
        self.assertEqual(qalib.check_screen("CLASSIC", ["TILES", "HERO"]).status, FAIL)
        self.assertEqual(qalib.check_screen(None, "HOME").status, INFRA)
        self.assertEqual(qalib.check_screen("HOME", "HOME").status, PASS)


class TestRecordingValidation(Base):
    def test_missing(self):
        self.assertEqual(qalib.check_recording(self.p("nope.mp4"))[0].status, INFRA)

    def test_empty(self):
        open(self.p("e.mp4"), "wb").close()
        r = qalib.check_recording(self.p("e.mp4"))[0]
        self.assertEqual(r.status, INFRA)
        self.assertIn("empty", r.reason)

    @needs_video
    def test_garbage(self):
        with open(self.p("g.mp4"), "wb") as f:
            f.write(os.urandom(50_000))
        self.assertEqual(qalib.check_recording(self.p("g.mp4"))[0].status, INFRA)

    @needs_video
    def test_good_then_truncated_then_stale(self):
        v = self.p("ok.mp4")
        make_video(v)
        self.assertEqual(qalib.check_recording(v)[0].status, PASS)
        data = open(v, "rb").read()
        with open(self.p("cut.mp4"), "wb") as f:   # the recorder was killed: the file ends mid-way
            f.write(data[: len(data) // 3])
        self.assertEqual(qalib.check_recording(self.p("cut.mp4"))[0].status, INFRA)
        old = time.time() - 3600
        os.utime(v, (old, old))
        r = qalib.check_recording(v, not_before=time.time() - 60)[0]
        self.assertEqual(r.status, INFRA)
        self.assertIn("STALE", r.reason)
        self.assertEqual(qalib.check_recording(v, max_age_s=60)[0].status, INFRA)

    @needs_video
    def test_too_few_frames(self):
        v = self.p("short.mp4")
        make_video(v, frames=4)
        self.assertEqual(qalib.check_recording(v, min_frames=10, min_bytes=100)[0].status, INFRA)


class TestRecheck(Base):
    """Sprint 525: recheck.py grades a rec.sh recording against how long the recorder really ran."""
    def log(self, name, segs):
        lines = [f"rec {name} limit=20s"] + [f"seg {k} file={fn} start={s} end={e} exit=0 why={w}" for k, fn, s, e, w in segs] + ["done"]
        self.write(name + ".rec.txt", "\n".join(lines) + "\n")

    @needs_video
    def test_grades(self):
        make_video(self.p("a.mp4"), fps=60, frames=120)            # 2.0 s
        self.log("a", [(1, "a.mp4", 100.0, 102.1, "stop")])
        code, out = run("recheck.py", self.p("a.mp4"))
        self.assertEqual(code, 0, out); self.assertIn("COMPLETE", out)
        shutil.copy(self.p("a.mp4"), self.p("b.mp4"))           # the recorder ran 8 s, the file holds 2 s
        self.log("b", [(1, "b.mp4", 100.0, 108.0, "time")])
        code, out = run("recheck.py", self.p("b.mp4"))
        self.assertEqual(code, 1); self.assertIn("TRUNCATED", out)
        shutil.copy(self.p("a.mp4"), self.p("c.mp4")); shutil.copy(self.p("a.mp4"), self.p("c_p2.mp4"))
        self.log("c", [(1, "c.mp4", 100.0, 102.0, "EARLY"), (2, "c_p2.mp4", 102.3, 104.3, "stop")])
        code, out = run("recheck.py", self.p("c.mp4"))
        self.assertEqual(code, 1); self.assertIn("PARTIAL", out); self.assertIn("gaps [0.3]", out)
        shutil.copy(self.p("a.mp4"), self.p("d.mp4"))           # a file without its log proves nothing
        code, out = run("recheck.py", self.p("d.mp4"))
        self.assertEqual(code, 1); self.assertIn("UNVERIFIED", out)


class TestLogValidation(Base):
    def test_missing_and_empty(self):
        self.assertEqual(qalib.check_log(self.p("x.txt"))[0].status, INFRA)
        self.write("e.txt", "")
        self.assertEqual(qalib.check_log(self.p("e.txt"))[0].status, INFRA)

    def test_truncated_and_incomplete(self):
        self.write("l.txt", "10-27 12:00 I VoltcapQA: 1 walk on=true\n")
        self.assertEqual(qalib.check_log(self.p("l.txt"), min_lines=5)[0].status, INFRA)
        r = qalib.check_log(self.p("l.txt"), complete_marker="suite done")
        self.assertTrue(any(x.status == INFRA and "interrupted" in x.reason for x in r))
        r = qalib.check_log(self.p("l.txt"), must_contain=("MARK layout CLASSIC",))
        self.assertEqual(qalib.verdict(r), INFRA)

    def test_crash_in_log_is_a_fail(self):
        self.write("c.txt", "line\nAndroidRuntime: FATAL EXCEPTION: main\n")
        self.assertEqual(qalib.verdict(qalib.check_log(self.p("c.txt"))), FAIL)

    def test_stale_log(self):
        f = self.write("s.txt", "a\nb\n")
        old = time.time() - 3600
        os.utime(f, (old, old))
        self.assertEqual(qalib.check_log(f, not_before=time.time() - 60)[0].status, INFRA)


class TestFramesPy(Base):
    @needs_video
    def test_decodes_thor_and_emulator_formats(self):
        """Regression: on ffmpeg 8+/9 `-vsync 0` is gone, zero frames decoded and frames.py died with IndexError."""
        for name, (w, h, fps, n) in {"thor": (960, 540, 120, 150), "emulator_portrait": (540, 1200, 60, 90),
                                     "thor_full": (1920, 1080, 120, 60)}.items():
            v = self.p(name + ".mp4")
            make_video(v, w, h, fps, n)
            code, out = run("frames.py", v, "-o", self.p(name + "_out"), "--max-sheets", 0)
            self.assertEqual(code, 0, name + ": " + out)
            self.assertNotIn("IndexError", out)
            with open(self.p(name + "_out", "events.json")) as fh:
                ev = json.load(fh)
            self.assertGreaterEqual(ev["summary"]["frames"], n - 2, name)
            self.assertEqual(ev["verdict"], "REPORT")           # nothing asserted without --fail-on, so no PASS claimed

    @needs_video
    def test_read_frames_returns_frames(self):
        import frames
        v = self.p("v.mp4")
        make_video(v, frames=30)
        F, (w, h) = frames.read_frames(v, 160)
        self.assertEqual(len(F), 30)
        self.assertEqual((w, h), (480, 270))

    @needs_video
    def test_empty_decode_is_reported_not_indexed(self):
        import frames
        with open(self.p("g.mp4"), "wb") as f:
            f.write(os.urandom(50_000))
        with self.assertRaises(Exception):
            frames.read_frames(self.p("g.mp4"), 160)

    @needs_video
    def test_flash_found_and_clean_video_passes(self):
        v = self.p("flash.mp4")
        make_video(v, static=True, frames=80, flash_at=40)
        code, out = run("frames.py", v, "-o", self.p("o1"), "--max-sheets", 0, "--fail-on", "transient,black,white")
        self.assertEqual(code, 1, out)
        self.assertIn("transient", out)
        c = self.p("clean.mp4")
        make_video(c, static=True, frames=80)
        code, out = run("frames.py", c, "-o", self.p("o2"), "--max-sheets", 0, "--fail-on", "transient,black,white")
        self.assertEqual(code, 0, out)
        self.assertIn("[PASS]", out)

    def test_bad_inputs_are_infra(self):
        code, out = run("frames.py", self.p("missing.mp4"), "-o", self.p("o"))
        self.assertEqual(code, 2, out)
        open(self.p("empty.mp4"), "wb").close()
        code, out = run("frames.py", self.p("empty.mp4"), "-o", self.p("o"))
        self.assertEqual(code, 2, out)

    @needs_video
    def test_truncated_and_stale_are_infra(self):
        v = self.p("t.mp4")
        make_video(v)
        data = open(v, "rb").read()
        with open(self.p("cut.mp4"), "wb") as f:
            f.write(data[: len(data) // 3])
        code, out = run("frames.py", self.p("cut.mp4"), "-o", self.p("o"))
        self.assertEqual(code, 2, out)
        old = time.time() - 3600
        os.utime(v, (old, old))
        code, out = run("frames.py", v, "-o", self.p("o2"), "--max-age", 60)
        self.assertEqual(code, 2, out)
        self.assertIn("STALE", out)


class TestWalkcheck(Base):
    def log(self, name):
        return os.path.join(FIX, name)

    def test_empty_missing_and_keyless_logs_are_infra(self):
        self.assertEqual(run("walkcheck.py", self.p("nope.txt"))[0], 2)
        self.write("e.txt", "")
        self.assertEqual(run("walkcheck.py", self.p("e.txt"))[0], 2)
        self.write("nokeys.txt", "I VoltcapQA: 1 walk on=true\n")
        code, out = run("walkcheck.py", self.p("nokeys.txt"))
        self.assertEqual(code, 2, out)

    def test_crash_in_walk_log_is_not_a_pass(self):
        self.write("c.txt", open(self.log("walk_good.txt"), encoding="utf-8").read() + "E AndroidRuntime: FATAL EXCEPTION: main\n")
        code, out = run("walkcheck.py", self.p("c.txt"), "--strict")
        self.assertEqual(code, 1, out)

    def test_good_walk_strict_passes(self):
        code, out = run("walkcheck.py", self.log("walk_good.txt"), "--strict")
        self.assertEqual(code, 0, out)
        self.assertIn("[PASS]", out)

    def test_duplicate_labels_are_told_apart(self):
        """Three 'Play' buttons share a label; focus only ever reaches the first: the other two are NOT REACHED."""
        import walkcheck
        out = walkcheck.analyze(self.log("walk_dup_labels.txt"))
        scr = out["screens"][0]
        self.assertEqual(scr["focusable"], 4)                      # Back + Play#1..#3, not 2 merged by label
        self.assertEqual(sorted(scr["reached_list"]), ["Back", "Play#1"])
        self.assertEqual(len(scr["not_reached"]), 2)
        self.assertTrue(any(s.startswith("Play ×3") for s in scr["same_label"]))
        code, text = run("walkcheck.py", self.log("walk_dup_labels.txt"), "--strict")
        self.assertEqual(code, 1, text)

    def test_touch_only_unknown_duplicate_and_lost_focus_fail_strict(self):
        code, out = run("walkcheck.py", self.log("walk_bad.txt"), "--strict")
        self.assertEqual(code, 1, out)
        for word in ("TOUCH-ONLY", "FOCUS ON UNKNOWN", "DUPLICATE"):
            self.assertIn(word, out)
        # without --strict it is a report, never a PASS
        code, out = run("walkcheck.py", self.log("walk_bad.txt"))
        self.assertEqual(code, 0)
        self.assertIn("[REPORT]", out)
        self.assertNotIn("[PASS]", out)


class TestFocuscheck(Base):
    def test_no_marks_is_infra(self):
        self.write("a.txt", "I VoltcapQA: 1 something\nI VoltcapQA: 2 else\n")
        self.assertEqual(run("focuscheck.py", self.p("a.txt"))[0], 2)
        self.assertEqual(run("focuscheck.py", self.p("missing.txt"))[0], 2)

    def test_dropped_move_fails_and_good_passes(self):
        good = ("I VoltcapQA: 1 focus 0 ALL A\nI VoltcapQA: 2 MARK seq R R\n"
                "I VoltcapQA: 3 focus 1 ALL B\nI VoltcapQA: 4 focus 2 ALL C\n")
        self.write("g.txt", good)
        self.assertEqual(run("focuscheck.py", self.p("g.txt"))[0], 0)
        bad = "I VoltcapQA: 1 focus 0 ALL A\nI VoltcapQA: 2 MARK seq R R\nI VoltcapQA: 3 focus 1 ALL B\n"
        self.write("b.txt", bad)
        self.assertEqual(run("focuscheck.py", self.p("b.txt"))[0], 1)

    def test_row_order_d138(self):
        # 792 (D138): Arctic's recents row - global indices 1, 0, 164, 26 but one column each press: PASS with the row logged
        good = ("I VoltcapQA: 1 focus 1 ALL A row=recent:0\nI VoltcapQA: 2 MARK seq R R R\n"
                "I VoltcapQA: 3 focus 0 ALL B row=recent:1\nI VoltcapQA: 4 focus 164 ALL C row=recent:2\nI VoltcapQA: 5 focus 26 ALL D row=recent:3\n")
        self.write("r.txt", good)
        code, out = run("focuscheck.py", self.p("r.txt"))
        self.assertEqual(code, 0, out)
        # the same moves without the row (an older build): still read as wrong-direction moves - nothing is waved through
        self.write("r0.txt", good.replace(" row=recent:0", "").replace(" row=recent:1", "").replace(" row=recent:2", "").replace(" row=recent:3", ""))
        self.assertEqual(run("focuscheck.py", self.p("r0.txt"))[0], 1)
        # a real skip inside the row still fails (column 1 -> 3 on one press)
        self.write("r2.txt", good.replace("row=recent:2", "row=recent:3").replace("row=recent:3\n", "row=recent:4\n", 1))
        code, out = run("focuscheck.py", self.p("r2.txt"))
        self.assertEqual(code, 1, out)
        self.assertIn("column", out)

    # R23 ONE-PRESS: one key per MARK, logcat times in front of each line.
    def one(self, name, lines):
        self.write(name, "\n".join(lines) + "\n"); return self.p(name)

    def test_onepress_ignored_first_press_fails(self):
        # the update-381 regression: the first ◀ on game 0 only knocked the row, the focus changed on the second press
        f = self.one("op1.txt", [
            "10-29 07:00:00.000 1 1 E VoltcapQA: 10 focus 0 GB X",
            "10-29 07:00:01.000 1 1 E VoltcapQA: 11 MARK seq L",
            "10-29 07:00:02.000 1 1 E VoltcapQA: 12 MARK seq L",
            "10-29 07:00:02.050 1 1 E VoltcapQA: 13 focus 139 GB Y"])
        code, out = run("focuscheck.py", f, "--size", "140")
        self.assertEqual(code, 1, out)
        self.assertIn("no focus change", out)

    def test_onepress_wrap_in_one_press_passes(self):
        f = self.one("op2.txt", [
            "10-29 07:00:00.000 1 1 E VoltcapQA: 10 focus 0 GB X",
            "10-29 07:00:01.000 1 1 E VoltcapQA: 11 MARK seq L",
            "10-29 07:00:01.060 1 1 E VoltcapQA: 12 focus 139 GB Y",
            "10-29 07:00:02.000 1 1 E VoltcapQA: 13 MARK seq R",
            "10-29 07:00:02.060 1 1 E VoltcapQA: 14 focus 0 GB X"])
        self.assertEqual(run("focuscheck.py", f, "--size", "140")[0], 0)

    def test_onepress_delayed_selection_fails(self):
        f = self.one("op3.txt", [
            "10-29 07:00:00.000 1 1 E VoltcapQA: 10 focus 5 GB X",
            "10-29 07:00:01.000 1 1 E VoltcapQA: 11 MARK seq L",
            "10-29 07:00:02.200 1 1 E VoltcapQA: 12 focus 4 GB Y"])
        code, out = run("focuscheck.py", f)
        self.assertEqual(code, 1, out)
        self.assertIn("delayed selection", out)

    def test_onepress_edge_knock_is_deliberate_only_with_edge_ok(self):
        f = self.one("op4.txt", [
            "10-29 07:00:00.000 1 1 E VoltcapQA: 10 focus 0 GB X",
            "10-29 07:00:01.000 1 1 E VoltcapQA: 11 MARK seq L"])
        self.assertEqual(run("focuscheck.py", f, "--size", "140")[0], 1)
        code, out = run("focuscheck.py", f, "--size", "140", "--edge-ok")
        self.assertEqual(code, 0, out)
        self.assertIn("deliberate", out)

    def test_static_onepress_flags_left_to_menu_without_endless_check(self):
        os.makedirs(self.p("src"))
        bad = ("package x\nfun k() { when (k) {\n"
               "    Key.DirectionLeft -> if (focus == 0 && side.isNotEmpty()) leftToMenu() else false\n} }\n")
        self.write("src/S.kt", bad)
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 1)
        self.write("src/S.kt", bad.replace("focus == 0 && side.isNotEmpty()", "leftReachesMenu(focus, side.isNotEmpty(), loops)"))
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 0)

    def test_static_spine_slide_flags_a_sliding_spine_name(self):
        os.makedirs(self.p("src"))
        bad = ("package x\ninternal fun SpineName(name: String, ink: Color, modifier: Modifier) {\n"
               "    FullText(name, color = ink, fontSize = 11.sp)\n}\n")
        self.write("src/S.kt", bad)
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 1)
        self.write("src/S.kt", bad.replace("FullText(", "Text("))
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 0)


class TestOtherTools(Base):
    def test_framestats_bad_input(self):
        self.assertEqual(run("framestats.py", self.p("none.txt"))[0], 2)
        self.write("e.txt", "")
        self.assertEqual(run("framestats.py", self.p("e.txt"))[0], 2)
        self.write("g.txt", "nothing useful\nat all\nhere\n")
        self.assertEqual(run("framestats.py", self.p("g.txt"))[0], 2)
        self.write("ok.txt", "Total frames rendered: 100\nJanky frames: 3 (3.00%)\n50th percentile: 5ms\n")
        self.assertEqual(run("framestats.py", self.p("ok.txt"))[0], 0)

    def test_framestats_stages_name_the_slow_part(self):
        # (925, D137: which part of a late frame is the slow one - an upload of 40 ms here)
        h = "Flags,IntendedVsync,HandleInputStart,AnimationStart,PerformTraversalsStart,DrawStart,SyncQueued,SyncStart,IssueDrawCommandsStart,SwapBuffers,FrameCompleted,FrameInterval"
        ms = [1, 2, 3, 6, 7, 10, 11, 51, 55, 57]
        row = lambda t, flag=0: ",".join(str(x) for x in [flag] + [t + m * 1000000 for m in ms] + [16666667]) + ","
        head = "Total frames rendered: 3\nJanky frames: 3 (100.00%)\n50th percentile: 56ms\n---PROFILEDATA---\n" + h + ",\n"
        os.makedirs(self.p("held")); os.makedirs(self.p("none"))
        self.write("held/all_framestats.txt", head + "\n".join(row(10**9 * i) for i in (1, 2, 3)) + "\n" + row(5 * 10**9, 1) + "\n---PROFILEDATA---\n")
        code, out = run("framestats.py", "--stages", self.p("held"))[:2]
        self.assertEqual(code, 0); self.assertIn("sync+upload 40.0", out); self.assertIn("slowest: sync+upload", out)
        self.write("none/all_framestats.txt", "Total frames rendered: 3\n")
        self.assertEqual(run("framestats.py", "--stages", self.p("none"))[0], 2)

    def test_compare_and_layoutreport_need_data(self):
        self.assertEqual(run("compare.py", self.d, "A", self.d, "B")[0], 2)
        self.assertEqual(run("layoutreport.py", self.d, "RUN")[0], 2)
        self.assertEqual(run("layoutreport.py", self.p("nodir"), "RUN")[0], 2)

    def test_static_checks_nothing_scanned_is_infra(self):
        self.assertEqual(run("static_checks.py", self.p("nodir"), "--strict")[0], 2)
        os.makedirs(self.p("empty"))
        self.assertEqual(run("static_checks.py", self.p("empty"), "--strict")[0], 2)

    def test_static_checks_strict_finds_high_and_respects_qa_ok(self):
        os.makedirs(self.p("src"))
        bad = ("package x\nimport androidx.compose.runtime.*\n@Composable fun A(game: Game) {\n"
               "    val cover by produceState<ImageBitmap?>(null, game.id) { value = load(game.id) }\n}\n")
        self.write("src/A.kt", bad)
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 1)
        self.write("src/A.kt", bad.replace("    val cover", "    // qa-ok: STALE-PRODUCE (fixture)\n    val cover"))
        code, out = run("static_checks.py", self.p("src"), "--strict")
        self.assertEqual(code, 0, out)
        self.write("src/A.kt", "package x\nfun a() = 1\n")
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 0)


    def test_static_checks_catshell_flags_a_shell_slide_and_a_category_fade(self):
        os.makedirs(self.p("src"))
        shell = "package x\n@Composable fun A() {\n    BoxWithConstraints(modifier.fillMaxSize().categorySlide()) { }\n}\n"
        self.write("src/A.kt", shell)
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 1)
        self.write("src/A.kt", shell.replace(".categorySlide()", ""))
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 0)
        fade = ("package x\n@Composable fun B() {\n    AnimatedContent(\n        targetState = c.categoryLabel to box, label = 'b',\n"
                "        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) }\n    ) { }\n}\n")
        self.write("src/A.kt", fade)
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 1)
        self.write("src/A.kt", fade.replace("tween(260)", "tween(0)"))
        self.assertEqual(run("static_checks.py", self.p("src"), "--strict")[0], 0)

    def test_static_checks_setpath_flags_a_settings_place_that_is_not_there(self):
        os.makedirs(self.p("src/ui"))
        self.write("src/ui/SettingsDialog.kt", 'package x\nval CATEGORIES = listOf(SettingsCategory("Library", 1), SettingsCategory("Home", 2))\n')
        self.write("src/ui/SettingsIndex.kt", 'package x\nval all = listOf(E("Steam games", "Library", null, null, "Games"), E("Lyrics", "Home", null, null, "Music player"))\n')

        def result(text):
            self.write("src/A.kt", 'package x\nval t = "' + text + '"\n')
            return run("static_checks.py", self.p("src"), "--strict")
        for ok in ("Turn it on in Settings › Home › Music player.", "See Settings › Library › Steam games.", "Settings › Home", "Settings › Apps › Voltcap"):
            self.assertEqual(result(ok)[0], 0, ok)
        for bad in ("Turn it on in Settings › Music.", "Settings › Home › Steam games", "Menu › Scrapers"):
            code, out = result(bad)
            self.assertEqual(code, 1, bad); self.assertIn("SETPATH", out)

    def test_static_checks_setpath_knows_the_sections_behind_a_row(self):
        os.makedirs(self.p("src/ui"))
        self.write("src/ui/SettingsDialog.kt", 'package x\nval CATEGORIES = listOf(SettingsCategory("Library", 1), SettingsCategory("Metadata", 2))\n')
        self.write("src/ui/SettingsIndex.kt", 'package x\nval all = listOf(E("Steam games", "Library", null, null, null), E("Logos", "Metadata", "Artwork source", null, null))\n')
        self.write("src/ui/SettingsLevel.kt", 'package x\nval doors = listOf(Door("Metadata", "Library", "Covers & details", "Fetch"))\n')

        def result(text):
            self.write("src/A.kt", 'package x\nval t = "' + text + '"\n')
            return run("static_checks.py", self.p("src"), "--strict")
        for ok in ("Settings › Library › Covers & details.", "Settings › Library › Covers & details › Artwork source to start", "Settings › Library › Steam games"):
            self.assertEqual(result(ok)[0], 0, ok)
        for bad in ("Settings › Metadata › Artwork source", "Settings › Library › Covers & details › Steam games"):
            code, out = result(bad)
            self.assertEqual(code, 1, bad); self.assertIn("SETPATH", out)

    def test_static_checks_tapstale_flags_a_tap_on_an_old_game(self):
        os.makedirs(self.p("src"))

        def result(tap, decl="c: StyleCtx, on: Boolean"):
            self.write("src/A.kt", "package x\n@Composable fun B(" + decl + ") {\n    Box(Modifier" + tap + ")\n}\n")
            return run("static_checks.py", self.p("src"), "--strict")
        for ok in (".tapOnly { act(c, 0) }", ".pointerInput(i) { detectTapGestures { c.actions.open() } }", ".pointerInput(i, on) { detectTapGestures { if (on) open() } }"):
            self.assertEqual(result(ok)[0], 0, ok)
        for bad in (".pointerInput(Unit) { detectTapGestures { act(c, 0) } }", ".pointerInput(i) { detectTapGestures { if (on) open() else select(i) } }"):
            code, out = result(bad)
            self.assertEqual(code, 1, bad); self.assertIn("TAPSTALE", out)


class TestRuncheck(Base):
    """A fake pulled sweep: every way it can be broken must be caught; only a complete one passes."""
    RUN = "T"

    def build(self, names=("CLASSIC",), end=True, screen="HOME", video=True, png=True, summary=True, qa=True,
              done=True, skip=None, expect=True):
        out = self.p("out")
        os.makedirs(out, exist_ok=True)
        now = int(time.time())
        lines = [f"start {now - 120}"]
        if expect:
            lines += [f"expect {n}" for n in names]
        for n in names:
            lines.append(f"screen {n} {screen}")
            if skip:
                lines.append(f"skip {n} {skip}")
            elif done:
                lines.append(f"done {n}")
            b = os.path.join(out, f"{self.RUN}_{n}")
            if video and not skip:
                make_video(b + ".mp4", 480, 270, 60, 60)
            if png and not skip:
                with open(b + ".png", "wb") as f:
                    f.write(os.urandom(4000))
            if summary and not skip:
                open(b + "_summary.txt", "w").write("Total frames rendered: 600\nJanky frames: 6 (1.00%)\n50th percentile: 5ms\n")
            if qa and not skip:
                open(b + "_qa.txt", "w").write(f"I VoltcapQA: 1 MARK layout {n}\nI VoltcapQA: 2 focus 0 ALL x\nI VoltcapQA: 3 focus 1 ALL y\n")
        if end:
            lines.append(f"end {now}")
        open(os.path.join(out, f"{self.RUN}_manifest.txt"), "w").write("\n".join(lines) + "\n")
        return out

    def check(self, out):
        import runcheck
        return runcheck.run_checks(out, self.RUN, min_frames=30)

    @needs_video
    def test_complete_sweep_passes(self):
        res = self.check(self.build(("CLASSIC", "TILES")))
        self.assertEqual(qalib.verdict(res), PASS, qalib.report_text(res))
        self.assertEqual(run("runcheck.py", self.p("out"), self.RUN)[0], 0)

    def dump(self, out, name, layout):
        with open(os.path.join(out, f"{self.RUN}_{name}.json"), "w") as f:
            json.dump({"homeLayout": layout, "windows": []}, f)

    def test_stills_mode(self):
        # 792 (device/sb2session.sh): a still-only sweep passes on screen + fresh png + the layout dump, and still catches the rest
        import runcheck
        out = self.build(("CLASSIC_on_x10",), video=False, summary=False, qa=False)
        self.assertEqual(qalib.verdict(runcheck.run_checks(out, self.RUN, stills=True)), INFRA)   # 795: no layout dump = unconfirmed
        self.dump(out, "CLASSIC_on_x10", "CLASSIC")
        self.assertEqual(qalib.verdict(runcheck.run_checks(out, self.RUN, stills=True)), PASS)
        self.assertEqual(run("runcheck.py", out, self.RUN, "--stills")[0], 0)
        self.assertNotEqual(qalib.verdict(runcheck.run_checks(out, self.RUN)), PASS)   # without --stills the recording is still required
        for kw in ({"png": False}, {"end": False}, {"screen": "PICKER"}, {"done": False}):
            shutil.rmtree(self.p("out"), True)
            out = self.build(("CLASSIC_on_x10",), video=False, summary=False, qa=False, **kw)
            self.dump(out, "CLASSIC_on_x10", "CLASSIC")
            self.assertNotEqual(qalib.verdict(runcheck.run_checks(out, self.RUN, stills=True)), PASS, kw)
        shutil.rmtree(self.p("out"), True)
        out = self.build(("CLASSIC_on_x10",), video=False, summary=False, qa=False)
        self.dump(out, "CLASSIC_on_x10", "CLASSIC")
        old = time.time() - 7200
        os.utime(os.path.join(out, "T_CLASSIC_on_x10.png"), (old, old))
        self.assertEqual(qalib.verdict(runcheck.run_checks(out, self.RUN, stills=True)), INFRA)   # stale screenshot

    def test_stills_wrong_layout_fails_d424(self):
        # 795 (D424, S1 + S2 1 Dec): 'extra' after 'core' in one QA process captured Classic for Disc station / Twin icons / G_SHOP
        # and the sweep said PASS. A still whose dump names another layout FAILs.
        import runcheck
        names = ("DISCS_on_x10", "G_SHOP", "TWIN_ICONS_badges_x13", "DASH_fillon")
        out = self.build(names, video=False, summary=False, qa=False)
        for n in names:
            self.dump(out, n, runcheck.expected_layout(n))
        self.assertEqual(qalib.verdict(runcheck.run_checks(out, self.RUN, stills=True)), PASS)
        self.assertEqual([runcheck.expected_layout(n) for n in names], ["DISCS", "SHOP", "TWIN_ICONS", "DASH"])
        for n in names:
            self.dump(out, n, "CLASSIC")
            res = runcheck.run_checks(out, self.RUN, stills=True)
            self.assertEqual(qalib.verdict(res), FAIL, n)
            self.assertIn("wrong layout", qalib.report_text(res))
            self.dump(out, n, runcheck.expected_layout(n))

    def test_missing_manifest_and_dir(self):
        self.assertEqual(run("runcheck.py", self.d, "T")[0], 2)
        self.assertEqual(run("runcheck.py", self.p("nodir"), "T")[0], 2)

    @needs_video
    def test_interrupted_sweep(self):
        res = self.check(self.build(("CLASSIC", "TILES"), end=False))
        self.assertEqual(qalib.verdict(res), INFRA)
        shutil.rmtree(self.p("out"), True)
        out = self.build(("CLASSIC",), done=False)
        self.assertEqual(qalib.verdict(self.check(out)), INFRA)   # expected, never finished

    @needs_video
    def test_missing_artifacts_each_caught(self):
        for kw in ({"video": False}, {"png": False}, {"summary": False}, {"qa": False}):
            shutil.rmtree(self.p("out"), True)
            res = self.check(self.build(**kw))
            self.assertEqual(qalib.verdict(res), INFRA, (kw, qalib.report_text(res)))

    @needs_video
    def test_empty_recording_and_empty_log(self):
        out = self.build()
        open(os.path.join(out, "T_CLASSIC.mp4"), "wb").close()
        self.assertEqual(qalib.verdict(self.check(out)), INFRA)
        shutil.rmtree(self.p("out"), True)
        out = self.build()
        open(os.path.join(out, "T_CLASSIC_qa.txt"), "w").close()
        self.assertEqual(qalib.verdict(self.check(out)), INFRA)

    @needs_video
    def test_stale_recording(self):
        out = self.build()
        old = time.time() - 7200
        os.utime(os.path.join(out, "T_CLASSIC.mp4"), (old, old))
        res = self.check(out)
        self.assertEqual(qalib.verdict(res), INFRA)
        self.assertIn("STALE", res[0].reason)

    @needs_video
    def test_wrong_screen_picker_fails_unknown_is_infra(self):
        self.assertEqual(qalib.verdict(self.check(self.build(screen="PICKER"))), FAIL)
        shutil.rmtree(self.p("out"), True)
        self.assertEqual(qalib.verdict(self.check(self.build(screen="UNKNOWN"))), INFRA)

    @needs_video
    def test_crash_in_log_fails(self):
        out = self.build()
        with open(os.path.join(out, "T_CLASSIC_qa.txt"), "a") as f:
            f.write("E AndroidRuntime: FATAL EXCEPTION: main\n")
        self.assertEqual(qalib.verdict(self.check(out)), FAIL)

    # (Update 477: its second half makes a video: CI without ffmpeg errored here — skipped there, run where ffmpeg is.)
    @unittest.skipUnless(HAVE_FFMPEG, "ffmpeg not installed")
    def test_skip_is_not_a_pass_and_empty_is_not_tested(self):
        res = self.check(self.build(skip="picker"))
        self.assertEqual(qalib.verdict(res), SKIP)
        self.assertNotEqual(qalib.exit_code(res), 0)
        shutil.rmtree(self.p("out"), True)
        res = self.check(self.build(expect=False))
        self.assertEqual(qalib.verdict(res), NOT_TESTED)


@unittest.skipIf(os.name == "nt", "device shell scripts need a POSIX sh - run in the cloud / CI (797, D440: they hung on Windows)")
class TestDeviceScreenScripts(unittest.TestCase):
    """picker.sh / guard.sh screen_state / pop.sh on synthetic raw screencaps (header w,h,fmt,cs + RGBA): wrong screens are rejected."""
    DEV = os.path.join(os.path.dirname(HERE), "device")
    W, H = 200, 120

    def raw(self, name, fn, size=None):
        import struct
        w, h = self.W, self.H
        px = bytearray()
        for y in range(h):
            for x in range(w):
                px += bytes(fn(x, y) + (255,))
        data = struct.pack("<4I", w, h, 1, 0) + bytes(px)
        if size is not None:
            data = data[:size]
        p = os.path.join(self.tmp, name)
        with open(p, "wb") as f:
            f.write(data)
        return p

    def setUp(self):
        if not shutil.which("sh") or not shutil.which("od"):
            self.skipTest("no POSIX sh/od")
        self.tmp = tempfile.mkdtemp()
        self.addCleanup(shutil.rmtree, self.tmp, True)

    def picker(self, raw):
        env = dict(os.environ, PK_RAW=raw)
        r = subprocess.run(["sh", os.path.join(self.DEV, "picker.sh")], capture_output=True, text=True, env=env)
        return r.stdout.strip()

    def state(self, raw):
        env = dict(os.environ, PK_RAW=raw)
        cmd = ". %s; screen_state" % os.path.join(self.DEV, "guard.sh").replace("\\", "/")
        r = subprocess.run(["sh", "-c", "cd %s && cp %s ./picker.sh && %s" % (self.tmp.replace("\\", "/"), os.path.join(self.DEV, "picker.sh").replace("\\", "/"), cmd)],
                           capture_output=True, text=True, env=env)
        return r.stdout.strip()

    def test_black_screen_is_unknown_not_home(self):
        raw = self.raw("black.raw", lambda x, y: (0, 0, 0))
        self.assertEqual(self.picker(raw), "UNKNOWN")
        self.assertEqual(self.state(raw), "UNKNOWN")

    def test_missing_empty_truncated_are_unknown(self):
        self.assertEqual(self.picker(os.path.join(self.tmp, "none.raw")), "UNKNOWN")
        empty = os.path.join(self.tmp, "empty.raw"); open(empty, "wb").close()
        self.assertEqual(self.picker(empty), "UNKNOWN")
        cut = self.raw("cut.raw", lambda x, y: (90, 90, 90), size=1000)
        self.assertEqual(self.picker(cut), "UNKNOWN")
        junk = os.path.join(self.tmp, "junk.raw")
        with open(junk, "wb") as f:
            f.write(b"not a screencap" * 40)
        self.assertEqual(self.picker(junk), "UNKNOWN")

    def test_picker_blue_is_picker_lit_other_is_home(self):
        blue = self.raw("blue.raw", lambda x, y: (10, 30, 140))
        self.assertEqual(self.picker(blue), "PICKER")
        self.assertEqual(self.state(blue), "PICKER")
        home = self.raw("home.raw", lambda x, y: (120, 100, 90))
        self.assertEqual(self.picker(home), "HOME")
        self.assertEqual(self.state(home), "HOME")

    # Update 447 (D144): the app's own mark decides PICKER / HOME, whatever the picker's colours (six looks).
    def marked(self, text, raw, pid="4242", awake="1", top="1"):
        m = os.path.join(self.tmp, "mark")
        with open(m, "w") as f:
            f.write(text)
        env = dict(os.environ, PK_RAW=raw, PK_MARK=m, PK_PID=pid, PK_AWAKE=awake, PK_TOP=top)
        r = subprocess.run(["sh", os.path.join(self.DEV, "picker.sh")], capture_output=True, text=True, env=env)
        return r.stdout.strip()

    def test_mark_decides_whatever_the_colours(self):
        black = self.raw("oled.raw", lambda x, y: (0, 0, 0))            # Minimal OLED picker: black corner
        grey = self.raw("console.raw", lambda x, y: (40, 42, 46))       # Console classic: graphite
        blue = self.raw("blue.raw", lambda x, y: (10, 30, 140))         # home that happens to be blue
        self.assertEqual(self.marked("PICKER 4242\n", black), "PICKER")
        self.assertEqual(self.marked("PICKER 4242\n", grey), "PICKER")
        self.assertEqual(self.marked("HOME 4242\n", blue), "HOME")
        self.assertEqual(self.marked("HOME 4242\n", grey), "HOME")

    def test_dark_layout_with_a_little_text_is_home_d428(self):
        # 795 (D428, KONKR Terminal 2.0 x1.0): black with a thin band of dim green text missed every one of the old 5 points
        h = self.H
        term = self.raw("term.raw", lambda x, y: (0, 46, 12) if int(h * 0.05) <= y <= int(h * 0.12) else (0, 0, 0))
        self.assertEqual(self.marked("HOME 4242\n", term), "HOME")
        self.assertEqual(self.marked("HOME 4242\n", self.raw("blk.raw", lambda x, y: (0, 0, 0))), "UNKNOWN")   # still never black
        self.assertEqual(self.marked("HOME 4242\n", self.raw("dim.raw", lambda x, y: (4, 5, 6))), "UNKNOWN")   # a dimmed-off panel

    def test_mark_never_passes_a_bad_screen(self):
        black = self.raw("black.raw", lambda x, y: (0, 0, 0))
        grey = self.raw("grey.raw", lambda x, y: (90, 90, 90))
        self.assertEqual(self.marked("HOME 4242\n", black), "UNKNOWN")           # black is never HOME
        self.assertEqual(self.marked("PICKER 4242\n", grey, awake="0"), "UNKNOWN")  # display asleep
        self.assertEqual(self.marked("HOME 4242\n", grey, top="0"), "UNKNOWN")     # another app in front
        self.assertEqual(self.marked("SOMETHING 4242\n", grey), "UNKNOWN")
        # A stale mark (Voltcap restarted: another pid) is ignored: the old check decides (grey = HOME, black = UNKNOWN).
        self.assertEqual(self.marked("PICKER 1\n", grey), "HOME")
        self.assertEqual(self.marked("PICKER 1\n", black), "UNKNOWN")
        # Update 473: a stale mark doesn't let the fallback pass an asleep display or another app in front either.
        self.assertEqual(self.marked("HOME 1\n", grey, awake="0"), "UNKNOWN")
        self.assertEqual(self.marked("PICKER 1\n", grey, top="0"), "UNKNOWN")
        # The mark's pid must match exactly: no prefix / empty-pid tricks.
        self.assertEqual(self.marked("HOME 42\n", grey, pid="4242"), "HOME")      # stale -> fallback (grey = HOME by colour)
        self.assertEqual(self.marked("PICKER\n", grey), "HOME")                   # no pid -> not trusted -> fallback
        self.assertEqual(self.marked("PICKER 4242\n", grey, pid=""), "HOME")     # no live Voltcap pid -> not trusted

    def test_pop_requires_verified_home(self):
        src = open(os.path.join(self.DEV, "pop.sh"), encoding="utf-8").read()
        self.assertIn("screen_state", src)
        self.assertIn('= HOME ]', src)
        self.assertNotIn("picker.sh)\" = PICKER", src)


@unittest.skipIf(os.name == "nt", "device shell scripts need a POSIX sh - run in the cloud / CI (797, D440: they hung on Windows)")
class TestRepoIntegrity(unittest.TestCase):
    """Fixtures and scripts the CI relies on exist and parse."""

    def test_every_tool_compiles(self):
        for dirpath in (TOOLS, HERE):
            for f in os.listdir(dirpath):
                if f.endswith(".py"):
                    with open(os.path.join(dirpath, f), encoding="utf-8") as fh:
                        compile(fh.read(), f, "exec")

    def test_fixtures_present_and_nonempty(self):
        for f in ("walk_good.txt", "walk_dup_labels.txt", "walk_bad.txt"):
            p = os.path.join(FIX, f)
            self.assertTrue(os.path.exists(p) and os.path.getsize(p) > 0, f)

    def test_device_scripts_parse(self):
        dev = os.path.join(os.path.dirname(HERE), "device")
        sh = shutil.which("sh") or shutil.which("bash")
        if not sh:
            self.skipTest("no sh available")
        for f in sorted(os.listdir(dev)):
            if not f.endswith(".sh"):
                continue
            raw = open(os.path.join(dev, f), "rb").read().replace(b"\r\n", b"\n")   # CI checks scripts out as LF (.gitattributes)
            p = subprocess.run([sh, "-n"], input=raw, capture_output=True)
            self.assertEqual(p.returncode, 0, f"{f}: {p.stderr.decode(errors='replace')}")


class TestCombos(unittest.TestCase):
    """The combination matrix: combocheck.py must reject bad evidence, coverage.py must reject untrue combination rows."""
    TILES = "100 category tiles 3: ALL,p:SNES,p:N64\n"
    GOOD_STOPS = "101 category stop p:SNES 2/3\n102 category stop p:N64 3/3\n103 category stop ALL 1/3\n"
    TAIL = "COMBO pid_before=1 pid_after=1 crashes=0 focus=com.shelf.launcher\n"

    def run_check(self, text, **kw):
        import combocheck
        return combocheck.verdict(text, **kw)[0]

    def test_good_run_passes(self):
        self.assertEqual(self.run_check(self.TILES + self.GOOD_STOPS + self.TAIL, need_tiles=True, need_stops=3), 0)

    def test_stop_the_screen_does_not_list_fails(self):
        bad = self.TILES + "101 category stop p:col:Empty 2/3\n" + self.TAIL
        self.assertEqual(self.run_check(bad, need_tiles=True), 1)

    def test_stop_total_different_from_tiles_fails(self):
        bad = self.TILES + "101 category stop p:SNES 2/4\n" + self.TAIL
        self.assertEqual(self.run_check(bad, need_tiles=True), 1)

    def test_crash_restart_or_lost_focus_fails(self):
        for tail in ("COMBO pid_before=1 pid_after=2 crashes=0 focus=com.shelf.launcher\n",
                     "COMBO pid_before=1 pid_after=1 crashes=3 focus=com.shelf.launcher\n",
                     "COMBO pid_before=1 pid_after=1 crashes=0 focus=none\n"):
            self.assertEqual(self.run_check(self.TILES + self.GOOD_STOPS + tail, need_tiles=True), 1, tail)

    def test_missing_evidence_is_infra_never_pass(self):
        self.assertEqual(self.run_check(self.TILES + self.GOOD_STOPS, need_tiles=True), 2)             # combos.sh never finished
        self.assertEqual(self.run_check(self.GOOD_STOPS + self.TAIL, need_tiles=True), 2)              # hooks off: no tiles line
        self.assertEqual(self.run_check(self.TILES + self.TAIL, need_stops=5), 2)                      # nothing navigated
        self.assertEqual(self.run_check("100 category tiles 5: ALL,p:SNES\n" + self.TAIL), 2)          # cut / garbled line

    def test_coverage_rejects_untrue_combination_rows(self):
        import coverage
        ok = {"id": "X-1", "group": 3, "name": "n", "initial": "i", "sequence": "s", "expected": "e", "limits": "l",
              "runner": "unit:data/CategoryStopsTest.kt#defaultStateAgrees", "status": "PASS", "evidence": "run"}
        self.assertEqual(coverage.combo_problems([ok]), [])
        self.assertTrue(coverage.combo_problems([dict(ok, evidence="")]))                       # PASS without evidence
        self.assertTrue(coverage.combo_problems([dict(ok, runner="unit:data/CategoryStopsTest.kt#noSuchTest")]))
        self.assertTrue(coverage.combo_problems([dict(ok, runner="none")]))                     # PASS without a runner
        self.assertTrue(coverage.combo_problems([dict(ok, runner="device:combos.sh parity")]))  # device PASS needs device_run
        self.assertTrue(coverage.combo_problems([ok, ok]))                                      # duplicate id
        self.assertEqual(coverage.combo_problems([dict(ok, runner="none", status=NOT_TESTED, evidence="")]), [])

    def test_real_combos_file_is_valid(self):
        import coverage
        self.assertEqual(coverage.combo_problems(coverage.load_combos()), [])


class TestGeomcheck(Base):
    """Update 369: the opt-in element geometry check (controlled fixtures, device-free)."""
    def trace(self, **kw):
        fr = []
        for i in range(8):
            x0 = 100 + i * 4
            fr.append({"t": i * 16, "key": "R" if i == 0 else None, "focused": "b", "focus": [x0 + 196 - 4, 96, 168, 168],
                       "elements": {"a": [x0, 100, 160, 160], "b": [x0 + 200, 100, 160, 160], "c": [x0 + 400, 100, 160, 160]}})
        d = {"screen": [1920, 1080], "row": ["a", "b", "c"], "frames": fr}
        d.update(kw)
        return d

    def status(self, d):
        import geomcheck
        return {r.name: r.status for r in geomcheck.evaluate(d)}

    def test_clean_glide_after_a_key_passes(self):
        self.assertEqual(set(self.status(self.trace()).values()), {"PASS"})

    def test_empty_trace_is_infra(self):
        import geomcheck
        self.assertEqual(geomcheck.evaluate({"frames": []})[0].status, "INFRA")

    def test_size_gap_focus_and_drift_are_caught(self):
        d = self.trace(); d["frames"][5]["elements"]["b"][2] = 190
        self.assertEqual(self.status(d)["geometry size"], "FAIL")
        d = self.trace(); d["frames"][4]["elements"]["c"][0] += 30
        self.assertEqual(self.status(d)["geometry spacing"], "FAIL")
        d = self.trace(); d["frames"][3]["focus"][0] += 300
        self.assertEqual(self.status(d)["geometry focus"], "FAIL")
        d = self.trace(); d["frames"][2]["focus"] = None
        self.assertEqual(self.status(d)["geometry focus"], "FAIL")
        d = self.trace()
        for f in d["frames"][:]: f["t"] += 2000
        d["frames"][0]["key"] = None
        for f in d["frames"][4:]:
            for e in f["elements"].values(): e[0] += 80
        self.assertEqual(self.status(d)["geometry movement"], "FAIL")  # a jump with no key

    def test_animating_ids_may_change_size(self):
        d = self.trace(animating=["b"]); d["frames"][5]["elements"]["b"][2] = 190
        self.assertEqual(self.status(d)["geometry size"], "PASS")


    # --- the trace producer's output (QaGeom.kt log lines) -> trace -> checks ---
    def log(self, drift=0, no_key=False, shrink=False, offscreen=False):
        L = ["10-28 16:00:00.000 1 1 E VoltcapQA: 1000 geomscreen 1920 1080", "10-28 16:00:00.000 1 1 E VoltcapQA: 1001 geomfocus tile:b",
             "10-28 16:00:00.001 1 1 E VoltcapQA: 1002 geom tile:a=100,100,160,160 tile:b=300,100,160,160 tile:c=500,100,160,160"]
        for i in range(1, 8):
            if i == 1 and not no_key: L.append(f"10-28 16:00:00.0 1 1 E VoltcapQA: {1002 + i * 16 - 1} geomkey DPAD_RIGHT")
            x = 100 + i * 4 + (drift if i >= 5 else 0)
            w = 190 if shrink and i == 4 else 160
            L.append(f"10-28 16:00:00.0 1 1 E VoltcapQA: {1002 + i * 16} geom tile:a={x},100,160,160 tile:b={x + 200},100,{w},160 tile:c={x + 400},100,160,160")
        if offscreen: L.append("10-28 16:00:01.0 1 1 E VoltcapQA: 1200 geom tile:z=5000,100,160,160")
        L.append("10-28 16:00:02.0 1 1 W other: 1300 geom tile:q=1,1,1,1")
        return chr(10).join(L)

    def logstatus(self, text):
        import geomcheck
        return {r.name: r.status for r in geomcheck.evaluate(geomcheck.from_logcat(text))}

    def test_logcat_producer_lines_become_a_clean_trace(self):
        import geomcheck
        t = geomcheck.from_logcat(self.log())
        self.assertEqual(t["screen"], [1920, 1080]); self.assertEqual(len(t["frames"]), 8)
        self.assertEqual(t["row"], "auto")
        self.assertEqual(t["frames"][1]["key"], "DPAD_RIGHT"); self.assertEqual(t["frames"][1]["focused"], "tile:b")
        self.assertEqual(set(self.logstatus(self.log()).values()), {"PASS"})

    def test_logcat_producer_defects_are_caught(self):
        self.assertEqual(self.logstatus(self.log(shrink=True))["geometry size"], "FAIL")
        # a jump 200 ms after the last key is inside the settle window; stretch the time so it is outside, with no key
        txt = self.log(drift=80).replace("geomkey DPAD_RIGHT", "geom")
        txt = chr(10).join(l.replace(" 10", " 20", 1) if "VoltcapQA: 10" in l and i > 6 else l for i, l in enumerate(txt.splitlines()))
        self.assertEqual(self.logstatus(self.log(drift=80, no_key=True))["geometry movement"], "FAIL")

    def test_a_tile_that_left_composition_is_removed_and_a_swap_is_not_a_gap_defect(self):
        import geomcheck
        L = ["VoltcapQA: 1 geomscreen 1920 1080", "VoltcapQA: 2 geom t:a=100,100,160,160 t:b=300,100,160,160 t:c=500,100,160,160",
             "VoltcapQA: 3 geomgone t:a", "VoltcapQA: 4 geom t:d=100,100,160,160 t:b=300,100,160,160", "VoltcapQA: 5 geom t:c=500,100,160,160"]
        t = geomcheck.from_logcat(chr(10).join(L))
        self.assertNotIn("t:a", t["frames"][-1]["elements"])
        self.assertEqual(sorted(t["frames"][-1]["elements"]), ["t:b", "t:c", "t:d"])
        self.assertEqual({r.status for r in geomcheck.evaluate(t)} - {"PASS"}, set())

    def test_logcat_without_producer_lines_is_infra(self):
        self.assertEqual(self.logstatus("nothing here" + chr(10) + "VoltcapQA: 5 focus 3 x"), {"geometry trace": "INFRA"})

    def test_elements_outside_the_screen_are_dropped(self):
        import geomcheck
        t = geomcheck.from_logcat(self.log(offscreen=True))
        self.assertNotIn("tile:z", t["frames"][-1]["elements"]); self.assertNotIn("tile:q", t["frames"][-1]["elements"])

    def test_rowaudit_selection_check_catches_a_skipped_or_wrong_step(self):
        import io, contextlib, rowaudit
        def verdict(idx, seq="R R R L", step=1):
            L = ["VoltcapQA: 1 MARK seq " + seq] + [f"VoltcapQA: {i+2} focus {n} x" for i, n in enumerate(idx)]
            f = tempfile.NamedTemporaryFile("w", suffix=".txt", delete=False); f.write(chr(10).join(L)); f.close()
            b = io.StringIO()
            with contextlib.redirect_stdout(b): code = rowaudit.selection(f.name, step)
            os.unlink(f.name); return code
        self.assertEqual(verdict([10, 11, 12, 11]), 0)                # one step per press (press 1's own start is unknown), ◀ goes back
        self.assertEqual(verdict([10, 11, 13, 12]), 1)                # a press that skipped a game
        self.assertEqual(verdict([10, 11, 12, 13]), 1)                # ◀ moved forward
        self.assertEqual(verdict([10, 11, 12]), 1)                    # a press without any focus change
        self.assertEqual(verdict([10, 13, 16, 13], step=3), 0)        # Channel grid: three games per column
        self.assertEqual(verdict([5, 6, 7, 0, 7], seq="R R R R L"), 0)  # Endless: the last game to the first is one step
        self.assertEqual(verdict([0, 1], seq=""), 2)                         # no MARK seq: NO DATA, never a pass


class TestClipGate(unittest.TestCase):
    """Update 467 (QA rule R26): the clipping gate must catch the Pokémon Stadium 2 window's cut action row, and pass it fixed."""
    def load(self, n):
        with open(os.path.join(HERE, "fixtures", n), encoding="utf-8") as fh: return json.load(fh)

    def status(self, d, png=None):
        import geomcheck
        return {r.name: r.status for r in geomcheck.clip_evaluate(d, png=png)}

    def test_stadium2_clipped_buttons_fail(self):
        st = self.status(self.load("clip_stadium2_before.json"))
        self.assertEqual(st["clip"], "FAIL")
        self.assertEqual(st["focus"], "FAIL")   # Play has focus and is cut

    def test_stadium2_fixed_passes_layout(self):
        st = self.status(self.load("clip_stadium2_after.json"))
        for k in ("clip", "screen", "overlap", "touch", "focus"):
            self.assertEqual(st[k], "PASS", k)
        self.assertEqual(st["pixels"], "NOT TESTED")   # no screenshot: never a pass

    def test_empty_dump_is_infra(self):
        import geomcheck
        self.assertEqual(geomcheck.clip_evaluate({"windows": []})[0].status, "INFRA")

    def test_scrolled_text_is_not_a_failure_but_a_cut_action_is(self):
        d = self.load("clip_stadium2_after.json")
        d["windows"][0]["nodes"].append({"label": "a long story", "kind": "text", "full": [434, 300, 400, 300], "shown": [434, 300, 400, 120], "scroll": True, "focused": False})
        self.assertEqual(self.status(d)["clip"], "PASS")
        d["windows"][0]["nodes"].append({"label": "Back", "kind": "control", "full": [434, 600, 100, 60], "shown": [434, 600, 100, 20], "scroll": True, "focused": False})
        self.assertEqual(self.status(d)["clip"], "FAIL")

    def test_overlap_and_small_touch_targets_fail(self):
        d = self.load("clip_stadium2_after.json")
        n = d["windows"][0]["nodes"]
        n.append({"label": "x", "kind": "control", "full": [540, 520, 30, 30], "shown": [540, 520, 30, 30], "scroll": False, "focused": False})
        st = self.status(d)
        self.assertEqual(st["overlap"], "FAIL"); self.assertEqual(st["touch"], "FAIL")

    def test_real_stadium2_screenshot_is_caught_by_pixels(self):
        # The owner's case on hardware (KONKR, staging 466): the action row cropped from the real screenshot (x 420.., y 530..);
        # Play laid out 69 px tall but drawn only to the window's inner edge.
        d = {"screen": [480, 100], "density": 1.5, "windows": [{"at": [-420, -530, 960, 640], "nodes": [
            {"label": "Play", "kind": "control", "full": [438, 552, 124, 69], "shown": [438, 552, 124, 69]}]}]}
        self.assertEqual(self.status(d, png=os.path.join(HERE, "fixtures", "stadium2_actionrow_before.png"))["pixels"], "FAIL")

    def test_pixels_catch_a_button_drawn_short(self):
        # A deliberately clipped button: its fill stops 14 px above its laid-out bottom (a draw clip the layout can't see).
        from PIL import Image, ImageDraw
        import tempfile
        d = self.load("clip_stadium2_after.json")
        im = Image.new("RGB", (960, 640), (20, 22, 26)); dr = ImageDraw.Draw(im)
        for nd in d["windows"][0]["nodes"]:
            if nd["kind"] == "control":
                x, y, w, h = nd["full"]; dr.rounded_rectangle([x, y, x + w, y + h - 14], 18, fill=(200, 200, 190))
        p = os.path.join(tempfile.mkdtemp(), "cut.png"); im.save(p)
        self.assertEqual(self.status(d, png=p)["pixels"], "FAIL")
        im2 = Image.new("RGB", (960, 640), (20, 22, 26)); dr = ImageDraw.Draw(im2)
        for nd in d["windows"][0]["nodes"]:
            if nd["kind"] == "control":
                x, y, w, h = nd["full"]; dr.rounded_rectangle([x, y, x + w, y + h], 18, fill=(200, 200, 190))
        p2 = os.path.join(os.path.dirname(p), "whole.png"); im2.save(p2)
        self.assertEqual(self.status(d, png=p2)["pixels"], "PASS")

    def test_label_doubled_in_another_case_is_one_word(self):
        # Update 470 (k470m ORBIT at 280 dpi): the narrow keys' label is "Play PLAY" — the popup opened, the gate said it didn't.
        import geomcheck
        self.assertEqual(geomcheck._label({"label": "Play PLAY"}), "Play")
        self.assertTrue(geomcheck.PLAY_RE.match(geomcheck._label({"label": "Play PLAY"})))
        self.assertEqual(geomcheck._label({"label": "Save sync SAVE SYNC"}), "Save sync")
        self.assertEqual(geomcheck._label({"label": "Play Played"}), "Play Played")

    def test_fact_label_without_its_value_fails(self):
        # Update 471 (owner review of the 470 PDF): Cover details · More at font 1.3 on the KONKR (k470fs) — "MADE BY" /
        # "GENRE" shown, their values scrolled away under the keys. Every action was whole, so the gate passed; now "facts" FAILs.
        import geomcheck
        d = self.load("facts_cover_more_470.json"); b = self.load("facts_cover_home_470.json")
        st = {r.name: r.status for r in geomcheck.clip_evaluate(d, baseline=b)}
        self.assertEqual(st["facts"], "FAIL")
        # The same facts all in view pass; a label with its value BESIDE it (the Box sheet's dotted lines) is not this kind.
        for w in d["windows"]:
            for n in w["nodes"]:
                if n.get("kind") == "text": n["shown"] = list(n["full"])
        self.assertEqual({r.name: r.status for r in geomcheck.clip_evaluate(d, baseline=b)}["facts"], "PASS")
        box = {"screen": [960, 640], "density": 1.5, "windows": [{"at": [0, 0, 960, 640], "nodes": [
            {"label": "Play", "kind": "control", "full": [500, 500, 120, 60], "shown": [500, 500, 120, 60]},
            {"label": "KIND", "kind": "text", "full": [500, 200, 50, 20], "shown": [500, 200, 50, 20], "scroll": True},
            {"label": "Simulator", "kind": "text", "full": [700, 200, 100, 20], "shown": [700, 200, 100, 20], "scroll": True},
            {"label": "PLAYED", "kind": "text", "full": [500, 222, 60, 20], "shown": [0, 0, 0, 0], "scroll": True}]}]}
        self.assertEqual({r.name: r.status for r in geomcheck.clip_evaluate(box)}["facts"], "PASS")

    def test_pixels_wide_flat_text_is_not_a_cut(self):
        # Update 470 (k470f ARCADE): PRESS START in a pixel font — flat-bottomed dark letters across ~80 % of a yellow bar,
        # scan lines over it. The line where the letters end changes the whole width, but the fill goes on to the bar's
        # bottom: not a cut. The same bar really cut 12 px short still fails.
        from PIL import Image, ImageDraw
        import tempfile
        d = {"screen": [960, 640], "density": 1.5, "windows": [{"at": [0, 0, 960, 640], "nodes": [
            {"label": "PRESS START", "kind": "control", "full": [463, 116, 413, 46], "shown": [463, 116, 413, 46]}]}]}
        def bar(cut):
            im = Image.new("RGB", (960, 640), (4, 4, 16)); dr = ImageDraw.Draw(im)
            dr.rectangle([463, 116, 875, 161 - cut], fill=(255, 226, 61))
            dr.rectangle([500, 124, 840, 148], fill=(26, 19, 0))
            for y in range(116, 162 - cut, 3):   # the tube's scan lines darken the fill and the letters alike
                dr.line([463, y, 875, y], fill=(214, 190, 51))
                if 124 <= y <= 148: dr.line([500, y, 840, y], fill=(22, 16, 0))
            p = os.path.join(tempfile.mkdtemp(), "bar.png"); im.save(p); return p
        self.assertEqual(self.status(d, png=bar(0))["pixels"], "PASS")
        self.assertEqual(self.status(d, png=bar(12))["pixels"], "FAIL")


class TestPopupGate(unittest.TestCase):
    """Update 467 (R26): the popup gate grades categories separately and never passes on missing evidence."""
    def run_dir(self, before=True, with_closed=True):
        import shutil
        from PIL import Image
        d = os.path.join(tempfile.mkdtemp(), "t"); os.makedirs(os.path.join(d, "qa_clip"))
        src = os.path.join(HERE, "fixtures", "clip_stadium2_%s.json" % ("before" if before else "after"))
        Image.new("RGB", (960, 640), (20, 20, 20)).save(os.path.join(d, "CASEFLOW_OWN_main.png"))
        shutil.copy(src, os.path.join(d, "qa_clip", "t_CASEFLOW_OWN_main.json"))
        if with_closed:
            Image.new("RGB", (960, 640), (20, 20, 20)).save(os.path.join(d, "CASEFLOW_OWN_closed.png"))
            with open(os.path.join(d, "qa_clip", "t_CASEFLOW_OWN_closed.json"), "w") as fh:
                json.dump({"windows": [{"at": [0, 0, 960, 640], "focus": True, "nodes": [{"label": "home", "kind": "control", "full": [0, 0, 960, 640], "shown": [0, 0, 960, 640]}]}]}, fh)
        return d

    def test_clipped_action_row_fails_geometry_but_opens(self):
        import popclip
        g = popclip.grade(self.run_dir(), "CASEFLOW_OWN")
        self.assertEqual(g["open"][0], "PASS"); self.assertEqual(g["geometry"][0], "FAIL")

    def test_fixed_row_passes_geometry_never_overall_without_pages(self):
        import popclip
        d = self.run_dir(before=False)
        # (Update 474: a dump without text layout — every build before 474 — can't pass geometry any more: the text check is
        # NOT TESTED there. With the texts exported (all whole) the same fixed row passes.)
        g = popclip.grade(d, "CASEFLOW_OWN")
        self.assertEqual(g["geometry"][0], "NOT TESTED"); self.assertIn("no text layout", g["geometry"][1])
        p = os.path.join(d, "qa_clip", "t_CASEFLOW_OWN_main.json"); dd = json.load(open(p, encoding="utf-8"))
        for w in dd["windows"]:
            w["texts"] = [{"text": n["label"], "full": n["full"], "shown": n["shown"], "lines": 1, "maxLines": -1, "ovH": False,
                           "ovW": False, "ellipsis": False, "boxH": n["full"][3], "scroll": False, "giveway": False}
                          for n in w["nodes"] if n["full"][3] > 0]
        json.dump(dd, open(p, "w", encoding="utf-8"))
        g = popclip.grade(d, "CASEFLOW_OWN")
        self.assertEqual(g["geometry"][0], "PASS")
        self.assertNotEqual(g["buttons"][0], "PASS")   # no More / Details steps recorded: never a pass

    def test_hierarchy_nothing_beside_more_after_it(self):
        # Owner, 13 Nov: the round ••• is the last key of a popup's row - a key to its right on the same row fails; Back
        # (a hint) and keys on another row don't count.
        import popclip
        play = ("Play", [10, 100, 120, 60]); det = ("Details", [140, 100, 120, 60]); more = ("More", [280, 100, 60, 60])
        self.assertIsNone(popclip.after_more([play, det, more], more, 30))
        self.assertEqual(popclip.after_more([play, det, more, ("Inspect", [360, 100, 120, 60])], more, 30)[0], "Inspect")
        self.assertIsNone(popclip.after_more([play, det, more, ("Back", [360, 100, 120, 60])], more, 30))
        self.assertIsNone(popclip.after_more([play, det, more, ("Inspect", [10, 200, 120, 60])], more, 30))

    def test_hierarchy_play_first_and_not_smaller(self):
        # Update 529 (Phase 3): Play first and at least Details' size passes; a small Play or a Details before it fails.
        import popclip
        d = json.load(open(os.path.join(HERE, "fixtures", "clip_stadium2_after.json"), encoding="utf-8"))
        self.assertEqual(popclip.hierarchy(d, None)[0], "PASS")
        small = json.loads(json.dumps(d))
        for n in small["windows"][0]["nodes"]:
            if n["label"] == "Play": n["shown"] = [434, 512, 60, 40]
        st, why = popclip.hierarchy(small, None)
        # (a narrower Play of the same height - a longer Details word - is not demoted: Game shelf's "Turn over", f529a)
        narrow = json.loads(json.dumps(d))
        for n in narrow["windows"][0]["nodes"]:
            if n["label"] == "Play": n["shown"] = [434, 516, 88, 58]
        self.assertEqual(popclip.hierarchy(narrow, None)[0], "PASS")
        self.assertEqual(st, "FAIL"); self.assertIn("smaller than Details", why)
        late = json.loads(json.dumps(d))
        for n in late["windows"][0]["nodes"]:
            if n["label"] == "Play": n["shown"] = [900, 516, 124, 62]
        self.assertEqual(popclip.hierarchy(late, None)[0], "FAIL")
        none = {"windows": [{"focus": True, "nodes": [n for n in d["windows"][0]["nodes"] if n["label"] != "Play"]}]}
        self.assertEqual(popclip.hierarchy(none, None)[0], "FAIL")

    def test_hierarchy_corner_close_is_chrome_678p(self):
        # 678p (owner 17 Nov, D351): Banner's round X in the top corner stays - a corner close is window chrome, not an action
        # before Play (KONKR kb678o10 boxes); a Close in Play's own row before it still FAILs.
        import popclip
        def dump(nodes):
            return {"windows": [{"focus": True, "nodes": [{"label": l, "kind": "control", "full": b, "shown": b} for l, b in nodes]}]}
        banner = [("Close", [36, 18, 50, 50]), ("Play", [31, 215, 189, 69]), ("GAME INFO", [583, 358, 157, 51])]
        st, why = popclip.hierarchy(dump(banner), None)
        self.assertEqual(st, "PASS", why); self.assertIn("corner close as chrome", why)
        in_row = [("Close", [10, 215, 150, 69]), ("Play", [200, 215, 189, 69]), ("GAME INFO", [583, 358, 157, 51])]
        st, why = popclip.hierarchy(dump(in_row), None)
        self.assertEqual(st, "FAIL", why); self.assertIn("'Close' comes before Play", why)

    def test_hierarchy_page_tabs_above_play_are_not_actions(self):
        # Update 529c: Storage boxes' tabs (INFO / DETAILS / ACHIEVEMENTS / OPTIONS) above the PLAY line passed as navigation (real
        # Flip 2 dump mlast529c); one Details key above Play is still an action before Play.
        import popclip
        d = json.load(open(os.path.join(HERE, "fixtures", "clip_storage_tabs_529.json"), encoding="utf-8"))
        st, why = popclip.hierarchy(d, None)
        self.assertEqual(st, "PASS", why); self.assertIn("page tabs", why)
        play = ("Play", [100, 300, 200, 60])
        self.assertEqual(popclip.page_tabs([("Details", [100, 200, 120, 50]), play], play[1], 30), [])
        tabs = [("INFO", [100, 200, 90, 50]), ("DETAILS", [200, 200, 90, 50]), ("OPTIONS", [300, 200, 90, 50])]
        self.assertEqual(len(popclip.page_tabs(tabs + [play], play[1], 30)), 3)

    def test_hierarchy_page_tab_is_not_the_details_key_672(self):
        # 672a: Flip 2 x1.3 (f672e) - Storage boxes' INFO page tab (166x117) is taller than the PLAY row (569x103); a tab is
        # navigation, so Play is measured against SUMMARY, the Details action of that window. A real Details key still counts.
        import popclip
        d = json.load(open(os.path.join(HERE, "fixtures", "clip_storage_tabs_x13_672.json"), encoding="utf-8"))
        st, why = popclip.hierarchy(d, None)
        self.assertEqual(st, "PASS", why); self.assertIn("page tabs", why); self.assertIn("SUMMARY", why)
        small = json.loads(json.dumps(d))
        for w in small["windows"]:
            for n in w.get("nodes") or []:
                if n.get("label") == "\u25b6/PLAY": n["shown"] = [785, 381, 150, 60]
        st, why = popclip.hierarchy(small, None)
        self.assertEqual(st, "FAIL", why); self.assertIn("smaller than SUMMARY", why)

    def test_hierarchy_round_keys_share_plays_row_672(self):
        # 672a: Flip 2 x1.3 (f672e) - Case flow's round Inspect / More (circle + word under it, 165 px) start 15 px above
        # Play (135 px) on the same centre line: Play is first. A More a whole row above Play still comes before it.
        import popclip
        d = json.load(open(os.path.join(HERE, "fixtures", "clip_caseflow_roundkeys_x13_672.json"), encoding="utf-8"))
        st, why = popclip.hierarchy(d, None)
        self.assertEqual(st, "PASS", why)
        up = json.loads(json.dumps(d))
        for w in up["windows"]:
            for n in w.get("nodes") or []:
                if n.get("label") == "More More": n["shown"] = [758, 560, 124, 165]
        st, why = popclip.hierarchy(up, None)
        self.assertEqual(st, "FAIL", why); self.assertIn("comes before Play", why)
        self.assertEqual(popclip.reading_first([("More", [758, 726, 124, 165]), ("Play", [93, 741, 235, 135])], 67)[0], "Play")
        self.assertIsNone(popclip.reading_first([], 30))

    def test_hierarchy_narrow_play_beside_a_long_details_word_still_fails_672(self):
        # 672a: the genuine defect of the same run - Record crate's PLAY (218x82) beside SLEEVE NOTES (378x81) - stays caught.
        import popclip
        d = json.load(open(os.path.join(HERE, "fixtures", "clip_crate_narrow_play_x13_672.json"), encoding="utf-8"))
        st, why = popclip.hierarchy(d, None)
        self.assertEqual(st, "FAIL", why); self.assertIn("smaller than SLEEVE NOTES", why)

    def test_glyph_in_a_see_through_pill_is_measured_against_the_pill(self):
        # Update 529c: Spotlight's SELECT key - a see-through pill over a dark picture - read 40 px off centre (the walk ran through
        # the pill's low-contrast edge). Centred in the real screenshot; the pill's edge is a sharp step, now found.
        import glyphcheck
        from PIL import Image
        im = Image.open(os.path.join(HERE, "fixtures", "glyph_select_seethrough_529.png")).convert("RGB")
        r = glyphcheck.check(im, [140, 39, 89, 21], True, "SELECT")
        self.assertEqual(r["verdict"], "PASS", r)
        # The same glyph moved 12 px right inside the same pill is still caught.
        moved = im.copy(); ink = im.crop((140, 39, 229, 60)); moved.paste(im.crop((128, 39, 140, 60)), (140, 39)); moved.paste(ink, (152, 39))
        self.assertEqual(glyphcheck.check(moved, [152, 39, 89, 21], True, "SELECT")["verdict"], "FAIL")

    def test_play_for_another_game_fails(self):
        # Update 469: the blocked launch must be the run's own game.
        import popclip
        d = self.run_dir(before=False)
        open(os.path.join(d, "game.txt"), "w").write("Pokemon Stadium 2\n")
        open(os.path.join(d, "CASEFLOW_OWN_play.txt"), "w").write("blocked=1\nkey=rom:/r/n64/Pokemon Snap (USA).z64\n")
        g = popclip.grade(d, "CASEFLOW_OWN")["buttons"]
        self.assertEqual(g[0], "FAIL"); self.assertIn("another game", g[1])
        open(os.path.join(d, "CASEFLOW_OWN_play.txt"), "w").write("blocked=1\nkey=rom:/r/n64/Pokemon Stadium 2 (USA).z64\n")
        self.assertNotIn("another game", popclip.grade(d, "CASEFLOW_OWN")["buttons"][1])

    def test_missing_main_is_infra(self):
        import popclip
        d = self.run_dir(); os.remove(os.path.join(d, "CASEFLOW_OWN_main.png"))
        self.assertTrue(all(v[0] == "INFRA" for v in popclip.grade(d, "CASEFLOW_OWN").values()))

    def test_squeezed_scroll_box_fails(self):
        """Update 467: Resume's facts box squeezed to half a line on the KONKR (real dump) fails; the fixed Stadium 2 passes."""
        import geomcheck
        d = json.load(open(os.path.join(HERE, "fixtures", "clip_resume_tinyscroll.json"), encoding="utf-8"))
        clip = [r for r in geomcheck.clip_evaluate(d) if r.name == "clip"][0]
        self.assertEqual(clip.status, "FAIL"); self.assertIn("no whole one", clip.reason)

    def test_played_fact_is_not_an_action(self):
        import geomcheck
        self.assertFalse(geomcheck._is_action({"label": "Played"}))
        self.assertTrue(geomcheck._is_action({"label": "▶ Play"}))
        self.assertTrue(geomcheck._is_action({"label": "Continue"}))

    def _row_dir(self, has_row):
        import shutil
        d = self.run_dir()
        for st in ("main", "closed"):
            p = os.path.join(d, "qa_clip", "t_CASEFLOW_OWN_%s.json" % st)
            j = json.load(open(p)); j["hasRow"] = has_row
            with open(os.path.join(d, "qa_clip", "t_CASEFLOW_ROW_REVEAL_%s.json" % st), "w") as fh: json.dump(j, fh)
        shutil.copy(os.path.join(d, "CASEFLOW_OWN_main.png"), os.path.join(d, "CASEFLOW_ROW_REVEAL_main.png"))
        shutil.copy(os.path.join(d, "CASEFLOW_OWN_closed.png"), os.path.join(d, "CASEFLOW_ROW_REVEAL_closed.png"))
        return d

    def test_row_style_without_row_is_na_not_pass(self):
        import popclip
        g = popclip.grade(self._row_dir(False), "CASEFLOW_ROW_REVEAL")
        self.assertTrue(all(v[0] == "SKIP" for v in g.values()))

    def test_row_style_with_row_is_graded(self):
        import popclip
        g = popclip.grade(self._row_dir(True), "CASEFLOW_ROW_REVEAL")
        self.assertEqual(g["geometry"][0], "FAIL")


@unittest.skipIf(os.name == "nt", "device shell scripts need a POSIX sh - run in the cloud / CI (797, D440: they hung on Windows)")
class TestPopclipScript(unittest.TestCase):
    """Update 467 (R26): the sweep never sends an intent while a popup is up (it closes the popups in the home screen) and
    never lets a tap start a game."""
    def test_no_intent_while_popup_up(self):
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        self.assertIn("qa_clip_req", sh)
        self.assertNotIn("voltcap_test_clip", sh.split("for lay in", 1)[1])
        self.assertNotIn("voltcap_test_winmore", sh.split("for lay in", 1)[1])

    def test_action_words_match_the_gate(self):
        import geomcheck, re as _re
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        words = lambda var: sorted(w.lower() for w in _re.search(var + r'="\(([^)]*)\)"', sh).group(1).split("|"))
        self.assertEqual(words("PLAYW"), sorted(geomcheck.PLAY_WORDS))
        self.assertEqual(words("DETW"), sorted(geomcheck.DETAILS_WORDS))
        self.assertTrue(geomcheck.PLAY_RE.match("Start game")); self.assertFalse(geomcheck.PLAY_RE.match("Played"))

    def test_play_tap_only_with_launches_blocked(self):
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        self.assertIn("touch $F/qa_nolaunch", sh)
        # (Update 489b, D287: the tap waits for the build's own answer that launching is blocked — qaguard.sh.)
        self.assertIn("if qa_guard", sh)


    def test_picker_answered_and_a_opens_everywhere(self):
        # Update 469 (D210): a fresh Voltcap shows "Who's playing?" — the sweep answers it before the first combo;
        # Card binder / Pocket Quest get A = open for the sweep (their "A plays" options), else they were NOT TESTED.
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        head = sh.split("for lay in", 1)[0]
        self.assertIn("^PICKER", head); self.assertIn("BUTTON_B", head)
        self.assertIn("cards_a_plays=false", sh); self.assertIn("pq_a_plays=false", sh)


    def test_covering_sheet_hides_the_popup_under_it(self):
        # Update 469: Bubbles' Details is a full-screen sheet over its LiveArea, in the same window — the LiveArea's keys under
        # it are covered, not overlapping. Without a covering sheet the same nodes still count.
        import popclip
        def n(l, f): return {"label": l, "kind": "control", "full": f, "shown": f}
        main = {"screen": [960, 640], "windows": [{"nodes": [n("Start", [66, 398, 255, 75]), n("Details", [153, 490, 60, 60])]}]}
        page = {"screen": [960, 640], "windows": [{"nodes": [n("Game", [0, 0, 960, 640]), n("Start", [72, 400, 255, 75]),
                                                            n("Details", [149, 486, 60, 60]), n("Play", [53, 447, 210, 51])]}]}
        self.assertTrue(popclip.covering_sheet(page, main))
        self.assertEqual([x["label"] for x in popclip.under_sheet(page, main)], ["Start", "Details"])
        small = {"screen": [960, 640], "windows": [{"nodes": [n("Card", [100, 100, 500, 400]), n("Start", [72, 400, 255, 75])]}]}
        self.assertFalse(popclip.covering_sheet(small, main))

    def test_details_word_first(self):
        # Update 469: Storage's INFO tab matched the Details words before its DETAILS tab.
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        self.assertIn('tapat "(Details|Full details)" main || tapat "$DETW" main', sh)

    def test_waits_for_the_dump_not_only_a_fixed_sleep(self):
        # 675b (emulator run 43762702001): the dump came after the fixed sleep - "first A opened nothing" with the popup up.
        # Every dump read waits for the file after the (unchanged) minimum sleep, and a dump that never comes is logged.
        dev = os.path.join(os.path.dirname(HERE), "device")
        sh = open(os.path.join(dev, "popclip.sh"), encoding="utf-8").read()
        # (677c: the probe has a name of its own per read - waited for the same way, then handed on as ${TAG}_probe.json.)
        self.assertIn('pf=$F/qa_clip/${TAG}_probe_$PN.json', sh)
        self.assertIn('sleep 0.9; dw $pf;', sh)
        self.assertIn('sleep 1.1; dw $F/qa_clip/${TAG}_$1.json;', sh)
        self.assertIn('sleep 1.1; dw $F/qa_clip/${TAG}_gc.json', sh)
        self.assertIn('dump missing', sh)
        self.assertLess(sh.index("dw() {"), sh.index("up() {"))
        sp = open(os.path.join(dev, "shelfpages529.sh"), encoding="utf-8").read()
        self.assertIn('[ ! -s $F/qa_clip/${TAG}_$1.json ]', sp)

    def test_dump_reads_go_one_node_per_line(self):
        # 675d (emulator run 43786748164): on exactly the dumps whose single long line also held "Full story on Details ›" the
        # device's grep found no Details / More / Play control that was in the file. Every read of a dump in popclip.sh goes
        # through jl (one node per line), and dw waits until the dump reads whole (closing brace), not only for a size.
        import subprocess, json, tempfile
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        code = [l for l in sh.splitlines() if not l.lstrip().startswith("#")]
        for l in code:
            if "qa_clip/" in l and "grep" in l:
                self.assertIn("jl ", l, l)                         # no grep reads a dump's one long line directly
        # (678a: ctl reads labels without a regex - see test_labels_are_read_without_the_devices_regex; pc goes through ctl.)
        self.assertIn("jl $2 | while IFS= read -r ln; do", sh)      # ctl (tapat / seek)
        self.assertIn('pc() { ctl "$PLAYW" $1 | wc -l; }', sh)        # pc (up)
        self.assertIn('dump unreadable', sh)
        defs = "\n".join(l for l in code if l.startswith(("PLAYW=", "DETW=", "jl()", "pc()", "ctl()", "dr()")))
        node = lambda label, kind, box: {"label": label, "kind": kind, "full": box, "shown": box, "focused": False, "id": 1}
        d = {"screen": [960, 640], "windows": [{"id": "a", "nodes": [
            node("Full story on Details ›", "text", [10, 10, 100, 20]), node("Play", "control", [365, 464, 247, 56]),
            node("Turn over", "control", [622, 464, 247, 56]), node("More", "control", [1136, 464, 247, 56])]}], "images": {}}
        with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
            f.write(json.dumps(d, ensure_ascii=False, separators=(",", ":"))); path = f.name
        with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
            f.write('{"screen":[960,640],"windows":[{"nodes":[{"label":"Play","kind":"control"'); half = f.name
        try:
            out = subprocess.run(["sh", "-c", defs + '\nctl "$DETW" "$1"; echo pc=$(pc "$1"); dr "$1" && echo whole; dr "$2" || echo half',
                                  "x", path, half], capture_output=True, text=True).stdout
        finally:
            os.unlink(path); os.unlink(half)
        self.assertIn('"label":"Turn over","kind":"control","full":[622,464,247,56],"shown":[622,464,247,56]', out)
        self.assertNotIn("Full story", out)
        self.assertIn("pc=1", out); self.assertIn("whole", out); self.assertIn("half", out)

    def test_shelfpages_dump_reads_go_one_node_per_line(self):
        # 675h: shelfpages529.sh (emulator job e529c, TOUCH=1) read its dumps the way popclip.sh did before 675d - one grep over
        # the dump's single long line, and "a size" as the dump being there. Its taps (first achievement row, Game settings)
        # now read the dump through jl and every shot waits for a whole dump ("dump unreadable" logged otherwise).
        import subprocess, json, tempfile
        sp = open(os.path.join(os.path.dirname(HERE), "device", "shelfpages529.sh"), encoding="utf-8").read()
        code = [l for l in sp.splitlines() if not l.lstrip().startswith("#")]
        for l in code:
            if "grep" in l and ("qa_clip/" in l or l.startswith("ctl()")):
                self.assertTrue("jl " in l or l.startswith("tapj()"), l)
        self.assertIn("jl $2 | while IFS= read -r ln; do", sp)    # (678b: ctl reads labels without a regex)
        self.assertIn("dump unreadable", sp)
        self.assertLess(sp.index("jl() {"), sp.index("ctl() {"))
        defs = "\n".join(l for l in code if l.startswith(("jl()", "dr()", "ctl()")))
        node = lambda label, kind, box: {"label": label, "kind": kind, "full": box, "shown": box, "focused": False, "id": 1}
        d = {"screen": [960, 640], "windows": [{"id": "a", "nodes": [
            node("Full story on Details \u203a", "text", [10, 10, 100, 20]),
            node("Shadow of the Colossus achievement 1, Unlocked", "control", [40, 120, 600, 48]),
            node("Game settings for this game", "control", [40, 300, 600, 48])]}], "images": {}}
        with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
            f.write(json.dumps(d, ensure_ascii=False, separators=(",", ":"))); path = f.name
        with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
            f.write('{"windows":[{"nodes":[{"label":"Game settings","kind":"control"'); half = f.name
        try:
            out = subprocess.run(["sh", "-c", defs + '\nctl "*achievement 1*" "$1"; ctl "game settings*" "$1"; '
                                  'dr "$1" && echo whole; dr "$2" || echo half', "x", path, half],
                                 capture_output=True, text=True).stdout
        finally:
            os.unlink(path); os.unlink(half)
        self.assertIn('"label":"Shadow of the Colossus achievement 1, Unlocked","kind":"control","full":[40,120,600,48],"shown":[40,120,600,48]', out)
        self.assertIn('"label":"Game settings for this game","kind":"control","full":[40,300,600,48],"shown":[40,300,600,48]', out)
        self.assertNotIn("Full story", out)
        self.assertIn("whole", out); self.assertIn("half", out)

    def test_shelfpages_taps_read_labels_without_the_devices_regex(self):
        # 678b: shelfpages529.sh (e529c touch walk) still handed its labels to the device's grep -oiE, which read no label
        # that fixed-string reads found (678a); the trial logged "tap: no shown control" for both taps. ctl now takes a shell
        # glob (case-blind; the label matches it or ends in a non-letter + it) and tapj skips zero-size keys in the shell. Run
        # here with a grep that reads nothing for -E (the device), both taps land on the shown middle of the right control.
        import subprocess, json, tempfile, shutil
        sp = open(os.path.join(os.path.dirname(HERE), "device", "shelfpages529.sh"), encoding="utf-8").read()
        lines = sp.splitlines()
        code = [l for l in lines if not l.lstrip().startswith("#")]
        for l in code:
            if l.startswith(("ctl()", "tapj()")) or "tapj " in l:
                self.assertNotRegex(l, r"grep -[a-zA-Z]*E", l)
                self.assertNotIn("[^", l, l)                       # no regex classes handed to the taps
        defs = [l for l in lines if l.startswith(("jl()", "ctl()"))]
        i = next(k for k, l in enumerate(lines) if l.startswith("tapj()")); defs += lines[i:i + 3]
        node = lambda label, box: {"label": label, "kind": "control", "full": box, "shown": box, "focused": False, "id": 1}
        d = {"screen": [960, 640], "windows": [{"id": "a", "nodes": [
            {"label": "Full story on Details \u203a", "kind": "text", "full": [1, 1, 9, 9], "shown": [1, 1, 9, 9]},
            node("Achievement 1, hidden", [40, 60, 600, 0]),           # zero height: never tapped
            node("Shadow of the Colossus achievement 1, Unlocked", [40, 120, 600, 48]),
            node("Agame settings", [9, 9, 9, 9]),                     # not a word boundary
            node("GAME SETTINGS for this game", [40, 300, 600, 48])]}], "images": {}}
        tmp = tempfile.mkdtemp()
        try:
            os.makedirs(os.path.join(tmp, "bin")); os.makedirs(os.path.join(tmp, "qa_clip"))
            real = shutil.which("grep")
            with open(os.path.join(tmp, "bin", "grep"), "w") as f:
                f.write('#!/bin/sh\nfor a in "$@"; do case "$a" in -*E*) case "$a" in --*) ;; *) exit 1;; esac;; esac; done\n'
                        'exec ' + real + ' "$@"\n')
            os.chmod(os.path.join(tmp, "bin", "grep"), 0o755)
            for step in ("t_trophies", "t_options"):
                open(os.path.join(tmp, "qa_clip", "T_" + step + ".json"), "w", encoding="utf-8").write(
                    json.dumps(d, ensure_ascii=False, separators=(",", ":")))
            env = dict(os.environ, PATH=os.path.join(tmp, "bin") + os.pathsep + os.environ["PATH"])
            cmd = ("\n".join(defs) + '\ngate() { :; }; log() { echo "log $*"; }; input() { echo "tap $2 $3"; }\n'
                   'F=$1; TAG=T; tapj "*achievement 1*" t_trophies; tapj "game settings*" t_options; '
                   'tapj "nothing here*" t_options || echo missed; echo ego=$(echo x | grep -E x | wc -l)')
            out = subprocess.run(["sh", "-c", cmd, "x", tmp], capture_output=True, text=True, env=env).stdout
        finally:
            shutil.rmtree(tmp)
        self.assertIn("ego=0", out)
        self.assertIn("tap 340 144", out)                          # the shown achievement row, not the zero-size one
        self.assertIn("tap 340 324", out)                          # GAME SETTINGS (case-blind), not "Agame settings"
        self.assertIn("log tap '*achievement 1*' at 340,144", out)  # the log names the asked control, not a coordinate
        self.assertIn("missed", out); self.assertIn("no shown control 'nothing here*'", out)
        self.assertNotIn("tap 13 13", out)

    def test_shelfpages_touch_walk_names_pages_by_their_dumps(self):
        # 678d (emulator run 43961010406 on 678c): both e529c taps logged "no shown control" although the reads were right -
        # the game had no achievement set, its window had Main / Details / Options, R1 R1 reached Options and the next R1
        # wrapped to Main. touchp names each page by its dump, goes back with as many L1 as it pressed R1, and logs the
        # achievement tap NOT TESTED on a game without a set; achgame swaps a game the art fixture logs n=0 for a set of 10.
        import subprocess, json, tempfile, shutil
        sp = open(os.path.join(os.path.dirname(HERE), "device", "shelfpages529.sh"), encoding="utf-8").read()
        lines = sp.splitlines()
        defs = [l for l in lines if l.startswith(("jl()", "ctl()"))]
        i = next(k for k, l in enumerate(lines) if l.startswith("tapj()")); defs += lines[i:i + 3]
        i = next(k for k, l in enumerate(lines) if l.startswith("has()"))
        j = next(k for k, l in enumerate(lines) if k > i and l.endswith("GM=$g; }; }"))
        defs += [l for l in lines[i:j + 1] if not l.lstrip().startswith("#")]
        node = lambda label, box: {"label": label, "kind": "control", "full": box, "shown": box, "focused": False, "id": 1}
        page = lambda *ns: {"screen": [960, 640], "windows": [{"id": "a", "nodes": list(ns)}], "images": {}}
        main = page(node("Play", [10, 10, 100, 40]), node("Turn over", [10, 60, 100, 40]))
        det = page(node("Play", [10, 10, 100, 40]), node("Full details", [10, 60, 100, 40]))
        tro = page(node("QA achievement 1 of game 2", [40, 120, 600, 48]))
        opt = page(node("Add to favorites", [40, 100, 600, 40]), node("Game settings/Sync, second screen", [40, 200, 600, 60]))
        mock = ('gate() { :; }; log() { echo "log $*"; }; input() { echo "tap $2 $3"; }; sleep() { :; }\n'
                'P=0; k() { case $1 in BUTTON_R1) P=$(( (P + 1) % NP ));; BUTTON_L1) P=$(( (P + NP - 1) % NP ));; esac; }\n'
                'shot() { cp $D/p$P.json $F/qa_clip/${TAG}_$1.json; }\n'
                'logcat() { printf "%s\\n" "E VoltcapQA: achfix n=0 game=Shadow Of The Colossus (USA)" '
                '"E VoltcapQA: achfix n=1 game=Okami (USA)" "E VoltcapQA: achfix n=10 game=Super Metroid (USA)\r"; }\n')
        outs = {}
        for name, pages in (("noset", [main, det, opt]), ("set", [main, det, tro, opt])):
            tmp = tempfile.mkdtemp()
            try:
                os.makedirs(os.path.join(tmp, "qa_clip")); os.makedirs(os.path.join(tmp, "pg"))
                for n, pg in enumerate(pages):
                    open(os.path.join(tmp, "pg", "p%d.json" % n), "w", encoding="utf-8").write(
                        json.dumps(pg, separators=(",", ":")))
                cmd = ("\n".join(defs) + "\n" + mock + 'F=$1; D=$1/pg; TAG=T; NP=%d; touchp X; echo "end page $P"; '
                       'achgame; echo "GM=$GM"; GM="Okami"; achgame; echo "GM2=$GM"' % len(pages))
                outs[name] = subprocess.run(["sh", "-c", cmd, "x", tmp], capture_output=True, text=True).stdout
            finally:
                shutil.rmtree(tmp)
        a, b = outs["noset"], outs["set"]
        self.assertIn("has no Achievements page", a); self.assertIn("NOT TESTED", a)
        self.assertNotIn("no shown control", a)
        self.assertIn("tap 340 230", a)                              # Game settings tapped on the real Options page
        self.assertIn("end page 0", a); self.assertNotIn("not back on the main page", a)
        self.assertIn("tap 340 144", b); self.assertIn("tap 340 230", b)   # set: achievement row, then Game settings
        self.assertIn("end page 0", b); self.assertNotIn("NOT TESTED", b); self.assertNotIn("not back", b)
        self.assertIn("GM=Super Metroid (USA)", a)                   # n=0 game swapped for a set of 10 (no \r kept)
        self.assertIn("GM2=Okami", a)                                # a game with a set stays

    def test_dump_reads_are_plain_ascii_and_find_the_round_more_keys(self):
        # 675o (emulator run 43833359452): with jl the device's grep still read no Play in e529b's probe and no More in e529a's
        # SHELF main although both files held them - again only the dumps holding "Full story on Details \u203a". jl hands grep
        # plain ASCII (the More glyphs' own last bytes kept apart), MOREW finds More / \u22ef / \u2022\u2022\u2022 in that
        # form and no other key that ends in a non-ASCII mark (a "+N \u203a" chip is not More).
        import subprocess, json, tempfile
        dev = os.path.join(os.path.dirname(HERE), "device")
        for name in ("popclip.sh", "shelfpages529.sh"):
            sh = open(os.path.join(dev, name), encoding="utf-8").read()
            self.assertIn("tr '\\200-\\377' '~'", sh, name)
        sh = open(os.path.join(dev, "popclip.sh"), encoding="utf-8").read()
        code = [l for l in sh.splitlines() if not l.lstrip().startswith("#")]
        self.assertFalse([l for l in code if any(ch in l for ch in "\u22ef\u2022")])   # no multibyte pattern left
        defs = "\n".join(l for l in code if l.startswith(("PLAYW=", "DETW=", "MOREW=", "jl()", "pc()", "ctl()")))
        node = lambda label, kind, box: {"label": label, "kind": kind, "full": box, "shown": box, "focused": False, "id": 1}
        def run(nodes, cmd):
            d = {"screen": [960, 640], "windows": [{"id": "a", "nodes": nodes}], "images": {}}
            with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False, encoding="utf-8") as f:
                f.write(json.dumps(d, ensure_ascii=False, separators=(",", ":"))); path = f.name
            try:
                return subprocess.run(["sh", "-c", defs + "\n" + cmd, "x", path], capture_output=True, text=True).stdout
            finally:
                os.unlink(path)
        story = node("Full story on Details \u203a", "text", [10, 10, 100, 20])
        out = run([story, node("Play", "control", [365, 464, 247, 56]), node("PlayStation 2 \u00b7 2000", "text", [1, 1, 9, 9]),
                   node("+N \u203a", "control", [5, 5, 40, 40]), node("\u22ef", "control", [700, 464, 60, 56])],
                  'echo pc=$(pc "$1"); ctl "$MOREW" "$1"; jl "$1" | LC_ALL=C grep -c "[^ -~]"')
        self.assertIn("pc=1", out)
        self.assertIn('"label":"~12","kind":"control","full":[700,464,60,56],"shown":[700,464,60,56]', out)
        self.assertNotIn("+N", out)
        self.assertTrue(out.rstrip().endswith("\n0"), out)              # nothing but ASCII reaches grep
        out = run([story, node("\u2022\u2022\u2022", "control", [700, 464, 60, 56])], 'ctl "$MOREW" "$1"')
        self.assertIn('"label":"~~3~~3~~3","kind":"control","full":[700,464,60,56]', out)
        out = run([story, node("More", "control", [1136, 464, 247, 56])],
                  """jl "$1" | grep -qiE '"label":"[^"]*'"$MOREW"'","kind":"control"' && echo more""")
        self.assertIn("more", out)
        # A late window on the POP_EXTRA A is closed before the rapid presses (e529a: their first A met it and launched);
        # "opened nothing" stays its own exact log line (popclip.py matches whole lines).
        ex = sh[sh.index('if [ -n "$POP_EXTRA" ]; then'):sh.index('_rapid.txt')]
        late = ex[ex.index("elif sleep 1.5 && up; then"):ex.index('echo "$n extra: A opened nothing"')]
        self.assertIn("extra: A opened late", late); self.assertIn("k BUTTON_B", late); self.assertNotIn("BUTTON_A", late)
        self.assertLess(ex.index('echo "$n extra: A opened late"'), ex.index("for i in 1 2; do fg; input keyevent KEYCODE_BUTTON_A"))
        self.assertIn('echo "$n first A opened nothing" >> $OUT/log.txt', sh)
        self.assertIn('More: none read in the main dump', sh)

    def test_first_a_late_is_kept_apart_and_still_fails_open(self):
        # 675c (emulator run 43780985909): e529a's probe missed a popup the next screenshot showed, and the second A pressed
        # its Play. The failed probe is kept, the app is asked once more; up then = "opened late" (open FAIL, no second A).
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        self.assertIn('${TAG}_${n}_probeA.json', sh)
        self.assertIn('elif sleep 1.5 && up; then', sh)
        self.assertIn('first A opened late', sh)
        late = sh[sh.index('elif sleep 1.5 && up; then'):sh.index('first A opened nothing" >> $OUT/log.txt')]
        self.assertNotIn("k BUTTON_A", late)                        # no second A on a window that is up
        import popclip
        d = TestPopupGate().run_dir(before=False)
        with open(os.path.join(d, "log.txt"), "a") as f:
            f.write("CASEFLOW_OWN first A opened late\n")
        g = popclip.grade(d, "CASEFLOW_OWN")["open"]
        self.assertEqual(g[0], "FAIL", g); self.assertIn("late", g[1])

    def test_labels_are_read_without_the_devices_regex(self):
        # 678a (emulator run 43929836268 on c45d0ab): the probe and main dumps were whole and plain ASCII, yet the device's
        # grep -iE read no Play in 9 of 9 probes, "Details read: plain 1, pattern 0" and "More: none read (plain More keys 1)"
        # on the same file at the same moment. ctl / pc / the Details and More checks no longer hand a label to a regex: run
        # here with a grep that matches nothing for -E (the device's behaviour), they still find Play, Details, Turn over and
        # More, keep the old rules (case-blind; the label is the word or ends in a non-letter + the word; "Played" is not
        # Play; zero-size keys are not tapped) and print the same line the old grep -o did.
        import subprocess, json, tempfile, shutil
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        lines = sh.splitlines()
        code = [l for l in lines if not l.lstrip().startswith("#")]
        for l in code:                                             # no label pattern goes through grep -E any more
            if '"label":' in l and "grep" in l:
                self.assertNotRegex(l, r"grep -[a-zA-Z]*E", l)
        defs = [l for l in lines if l.startswith(("PLAYW=", "DETW=", "MOREW=", "jl()", "ctl()", "pc()"))]
        i = next(k for k, l in enumerate(lines) if l.startswith("tapat()"))
        j = next(k for k in range(i, len(lines)) if lines[k] == "}"); defs += lines[i:j + 1]
        node = lambda label, box: {"label": label, "kind": "control", "full": box, "shown": box, "focused": False, "id": 1}
        d = {"screen": [960, 640], "windows": [{"id": "a", "nodes": [
            {"label": "Full story on Details \u203a", "kind": "text", "full": [1, 1, 9, 9], "shown": [1, 1, 9, 9]},
            node("Played", [5, 5, 50, 20]), node("PLAY", [510, 318, 393, 48]), node("Sleeve: Turn over", [510, 375, 393, 48]),
            node("Details", [0, 0, 0, 0]), node("Details", [510, 432, 393, 48]), node("\u2022\u2022\u2022", [700, 464, 60, 56]),
            node("Ammore", [9, 9, 9, 9])]}], "images": {}}
        tmp = tempfile.mkdtemp()
        try:
            os.makedirs(os.path.join(tmp, "bin")); os.makedirs(os.path.join(tmp, "qa_clip"))
            real = shutil.which("grep")
            with open(os.path.join(tmp, "bin", "grep"), "w") as f:   # the device: -E patterns read nothing; -F works
                f.write('#!/bin/sh\nfor a in "$@"; do case "$a" in -*E*) case "$a" in --*) ;; *) exit 1;; esac;; esac; done\n'
                        'exec ' + real + ' "$@"\n')
            os.chmod(os.path.join(tmp, "bin", "grep"), 0o755)
            path = os.path.join(tmp, "qa_clip", "T_X_main.json")
            open(path, "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, separators=(",", ":")))
            open(os.path.join(tmp, "qa_clip", "T_X_home.json"), "w").write('{"windows":[{"nodes":[]}]}')
            env = dict(os.environ, PATH=os.path.join(tmp, "bin") + os.pathsep + os.environ["PATH"])
            cmd = ("\n".join(defs) + '\nfg() { :; }; input() { echo "tap $2 $3"; }\n'
                   'echo pc=$(pc "$1"); ctl "$DETW" "$1"; ctl "$MOREW" "$1"; echo d=$(ctl "(Details|Full details)" "$1" | wc -l)\n'
                   'F=$2; TAG=T; n=X; tapat "(Details|Full details)" main; tapat "$PLAYW" main; '
                   'echo ego=$(echo x | grep -E x | wc -l)')
            out = subprocess.run(["sh", "-c", cmd, "x", path, tmp], capture_output=True, text=True, env=env).stdout
        finally:
            shutil.rmtree(tmp)
        self.assertIn("ego=0", out)                                # the stand-in grep really reads nothing for -E
        self.assertIn("pc=1", out)                                 # PLAY (case-blind), not "Played"
        self.assertIn('"label":"Sleeve: Turn over","kind":"control","full":[510,375,393,48],"shown":[510,375,393,48]', out)
        self.assertIn('"label":"Details","kind":"control","full":[510,432,393,48],"shown":[510,432,393,48]', out)
        self.assertIn('"label":"~~3~~3~~3","kind":"control","full":[700,464,60,56],"shown":[700,464,60,56]', out)
        self.assertNotIn("Ammore", out); self.assertNotIn("Full story", out)
        self.assertIn("d=2", out)                                  # both Details keys read ...
        self.assertIn("tap 706 456", out)                          # ... the zero-size one is never tapped
        self.assertIn("tap 706 342", out)                          # Play

    def test_up_reads_its_own_probe_and_trusts_the_apps_window_age(self):
        # 677c (emulator run 43887216747): "first A opened nothing" / "opened late" while the probe kept right after the read
        # held Play and the app's popupAgeMs. up() asks for a probe of its own name each time, hands it on as ${TAG}_probe.json,
        # counts the window as up on the app's popupAgeMs too (logged), and keeps what it read in UPREAD.
        import subprocess, json, tempfile, shutil
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        lines = sh.splitlines()
        defs = [l for l in lines if l.startswith(("PLAYW=", "jl()", "ctl()", "pc()", "age()", "dr()", "PN="))]
        i = next(k for k, l in enumerate(lines) if l.startswith("dw()")); defs += lines[i:i + 2]
        i = next(k for k, l in enumerate(lines) if l.startswith("up()"))
        j = next(k for k in range(i, len(lines)) if lines[k].strip() == "return 1; }"); defs += lines[i:j + 1]
        self.assertIn('${TAG}_probe_$PN', "\n".join(defs))
        node = lambda label: {"label": label, "kind": "control", "full": [1, 1, 9, 9], "shown": [1, 1, 9, 9], "id": 1}
        dump = lambda labels, age: json.dumps({"screen": [960, 640], "windows": [{"id": "a", "nodes": [node(x) for x in labels]}],
                                               "popupAgeMs": age, "images": []}, separators=(",", ":"))
        # A stand-in for QaClip: answers each request with the dump queued for it, written whole (.part, renamed).
        app = ('while [ ! -e "$F/stop" ]; do if [ -s "$F/qa_clip_req" ]; then t=$(cat "$F/qa_clip_req"); rm -f "$F/qa_clip_req"; '
               'cp "$F/next.json" "$F/qa_clip/$t.json.part"; mv "$F/qa_clip/$t.json.part" "$F/qa_clip/$t.json"; fi; sleep 0.1; done')
        def run(answer, stale=None):
            d = tempfile.mkdtemp()
            try:
                os.makedirs(os.path.join(d, "qa_clip"))
                open(os.path.join(d, "qa_clip", "T_X_home.json"), "w").write(dump(["Settings"], None))
                open(os.path.join(d, "next.json"), "w").write(answer)
                if stale is not None:          # an older probe under the shared name must not be what up() reads
                    open(os.path.join(d, "qa_clip", "T_probe.json"), "w").write(stale)
                script = "\n".join(defs) + f'\nF={d}; OUT={d}; TAG=T; n=X\n( {app} ) &\nif up; then echo UP; else echo DOWN; fi\n' \
                    'echo "$UPREAD"; touch $F/stop; wait\nls $F/qa_clip'
                r = subprocess.run(["sh", "-c", script], capture_output=True, text=True, timeout=30)
                log = open(os.path.join(d, "log.txt")).read() if os.path.exists(os.path.join(d, "log.txt")) else ""
                return r.stdout, log
            finally:
                shutil.rmtree(d, ignore_errors=True)
        out, log = run(dump(["Play", "More"], 812), stale=dump(["Settings"], None))
        self.assertIn("UP", out.split()); self.assertIn("Play keys 1, home 0, popupAgeMs 812", out)
        self.assertIn("T_probe.json", out); self.assertNotIn("T_probe_1.json", out)   # handed on, own file removed
        out, log = run(dump(["Turn over"], 2188))                                         # Play not read, app says up
        self.assertIn("UP", out.split()); self.assertIn("up by the app's own popupAgeMs 2188", log)
        out, log = run(dump(["Settings"], None))                                          # nothing open: still down
        self.assertIn("DOWN", out.split()); self.assertIn("popupAgeMs null", out)
        # The first read is logged beside "opened late" / "opened nothing"; the Details / More misses log what was read.
        self.assertIn('echo "$n read: $R1" >> $OUT/log.txt', sh)
        self.assertIn("Details read: plain", sh); self.assertIn("plain More keys", sh)

    def test_stops_outside_voltcap(self):
        # Update 469 (D220): a crash left Android's "has stopped" dialog in front and the sweep's keys went to App info.
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        self.assertIn("not Voltcap in front after the first A", sh)
        self.assertIn("break 2", sh)

    def test_setup_makes_its_own_standin_library_678l(self):
        # 678l (H6): the RP Classic's freshly installed QA app had an empty files/roms - pop529.sh only turned the fixture
        # library on, the files came from an earlier fixroms500 / qasetup521 run - so setup stopped "no game matches 'Shadow
        # of the Colossus'". standins.sh makes them every run (as the app via run-as when the shell is refused, 529t), and
        # pop529 stops as INFRA before anything is graded when the library is still empty.
        import subprocess, tempfile, shutil
        dev = os.path.join(os.path.dirname(HERE), "device")
        si = os.path.join(dev, "standins.sh")
        pop = open(os.path.join(dev, "pop529.sh"), encoding="utf-8").read()
        run = pop[pop.index("run)"):pop.index("restore)")]
        self.assertIn("standins.sh", run)
        self.assertLess(run.index("standins.sh"), run.index("voltcap_test_fixture_roms true"))  # files before the rescan
        self.assertIn("STOP INFRA: QA fixture library empty", run)
        self.assertIn("standins.sh", open(os.path.join(dev, "qasetup521.sh"), encoding="utf-8").read())
        src = open(si, encoding="utf-8").read()
        self.assertIn("P=com.shelf.launcher.qa;", src)                   # the QA app only, never the owner's Voltcap
        self.assertNotIn("com.shelf.launcher/", src); self.assertNotRegex(src, r"com\.shelf\.launcher[^.]")
        tmp = tempfile.mkdtemp()
        try:
            def go(root, path=None):
                env = dict(os.environ, QA_STANDIN_ROOT=root)
                if path: env["PATH"] = path + os.pathsep + env["PATH"]
                return subprocess.run(["sh", si], capture_output=True, text=True, env=env)
            # 1. shell route: every name made, the popup gate's default game among them; re-running keeps existing files
            root = os.path.join(tmp, "roms")
            os.makedirs(os.path.join(root, "ps2"))
            open(os.path.join(root, "ps2", "Shadow of the Colossus (USA).iso"), "w").write("real stand-in")
            r = go(root)
            self.assertEqual(r.returncode, 0, r.stderr)
            self.assertIn("via=shell", r.stdout)
            files = [os.path.join(d, f) for d, _, fs in os.walk(root) for f in fs]
            self.assertEqual(r.stdout.strip(), "standins=%d via=shell" % len(files))
            self.assertGreaterEqual(len(files), 30)
            self.assertTrue(os.path.isfile(os.path.join(root, "snes", "ActRaiser (USA).sfc")))
            self.assertEqual(open(os.path.join(root, "ps2", "Shadow of the Colossus (USA).iso")).read(), "real stand-in")
            self.assertEqual(go(root).stdout.strip(), "standins=%d via=shell" % len(files))
            # 2. the shell is refused the app's folder (mkdir fails) -> made as the app (run-as), named in the line
            fb = os.path.join(tmp, "bin"); os.makedirs(fb)
            real_mkdir = shutil.which("mkdir")
            open(os.path.join(fb, "mkdir"), "w").write('#!/bin/sh\n[ -n "$AS_APP" ] || exit 1\nexec %s "$@"\n' % real_mkdir)
            open(os.path.join(fb, "run-as"), "w").write(
                '#!/bin/sh\n[ "$1" = com.shelf.launcher.qa ] || exit 9\nshift\nAS_APP=1 exec "$@"\n')
            for f in ("mkdir", "run-as"): os.chmod(os.path.join(fb, f), 0o755)
            root2 = os.path.join(tmp, "roms2")
            r = go(root2, fb)
            self.assertEqual(r.returncode, 0, r.stdout + r.stderr)
            self.assertRegex(r.stdout, r"^standins=\d+ via=run-as$")
            self.assertTrue(os.path.isfile(os.path.join(root2, "ps2", "Shadow of the Colossus (USA).iso")))
            # 3. both refused -> standins=0 via=none, exit 1 (pop529 then stops as INFRA)
            open(os.path.join(fb, "run-as"), "w").write('#!/bin/sh\nexit 1\n')
            r = go(os.path.join(tmp, "roms3"), fb)
            self.assertEqual((r.returncode, r.stdout.strip()), (1, "standins=0 via=none"))
        finally:
            shutil.rmtree(tmp)


class TestLineEndings(unittest.TestCase):
    """Update 396: device shell scripts (and the QA python) must be LF in the working tree: Android sh fails on a CR."""
    def test_no_cr_in_qa_scripts(self):
        qa = os.path.dirname(HERE)
        bad = []
        for sub, ext in (("device", ".sh"), ("tools", ".py"), ("tools", ".sh")):
            d = os.path.join(qa, sub)
            for n in sorted(os.listdir(d)):
                if n.endswith(ext) and b"\r" in open(os.path.join(d, n), "rb").read():
                    bad.append(sub + "/" + n)
        self.assertEqual(bad, [], "CRLF in %s: run  sh tools/qa/tools/pushqa.sh  (strips them and pushes LF copies)" % bad)


class TestQa474(unittest.TestCase):
    """Update 474 (QA overhaul phase 1): each new check fails on a known-broken screen and passes the fixed / good one."""
    def fx(self, n):
        with open(os.path.join(FIX, n), encoding="utf-8") as fh: return json.load(fh)

    def clip(self, d, b=None):
        import geomcheck
        return {r.name: (r.status, r.reason) for r in geomcheck.clip_evaluate(d, baseline=b)}

    # --- D244 Cover details: real KONKR dumps, before (k471cd) and after (k471gd) the fix -------------------------------
    def test_cover_details_cutoff_the_old_gate_passed_is_caught(self):
        st = self.clip(self.fx("coverdetails_471_k471cd_more.json"), self.fx("coverdetails_471_k471cd_closed.json"))
        for k in ("clip", "facts", "screen", "overlap", "focus"):   # every check the old gate had: PASS on the broken screen
            self.assertEqual(st[k][0], "PASS", k)
        self.assertEqual(st["squeezed"][0], "FAIL"); self.assertIn("trophies", st["squeezed"][1])

    def test_cover_details_fixed_passes_squeezed(self):
        st = self.clip(self.fx("coverdetails_471_k471gd_more.json"), self.fx("coverdetails_471_k471gd_closed.json"))
        self.assertEqual(st["squeezed"][0], "PASS")
        self.assertEqual(st["text"][0], "NOT TESTED")   # a 0.6.66-era dump has no text layout: never a pass

    def test_gives_way_part_is_a_warning_not_a_fail(self):
        d = self.fx("coverdetails_471_k471cd_more.json"); b = self.fx("coverdetails_471_k471cd_closed.json")
        n = next(n for w in d["windows"] for n in w["nodes"] if (n.get("full") or [0, 0, 0, 9])[3] <= 1 and n.get("full", [0, 0, 0])[2] > 0)
        for w in d["windows"]:
            w.setdefault("texts", []).append({"text": n["label"], "full": n["full"], "shown": n["shown"], "giveway": True})
        st = self.clip(d, b)
        self.assertEqual(st["squeezed"][0], "PASS")

    # --- text cut inside its own box (synthetic: TextLayoutResult fields as QaClip exports them) -----------------------
    def text_dump(self, **t):
        base = {"text": "Never played - 0 / 109 trophies", "full": [100, 100, 300, 40], "shown": [100, 100, 300, 40], "lines": 1,
                "maxLines": -1, "ovH": False, "ovW": False, "ellipsis": False, "boxH": 40, "scroll": False, "giveway": False}
        base.update(t)
        return {"density": 2.0, "screen": [960, 640], "windows": [{"at": [0, 0, 960, 640], "focus": True, "texts": [base], "nodes": [
            {"label": "Play", "kind": "control", "full": [100, 300, 160, 60], "shown": [100, 300, 160, 60], "focused": True}]}]}

    def test_text_whole_passes(self):
        self.assertEqual(self.clip(self.text_dump())["text"][0], "PASS")

    def test_text_ellipsis_fails(self):
        st = self.clip(self.text_dump(ellipsis=True, maxLines=1))["text"]
        self.assertEqual(st[0], "FAIL"); self.assertIn("ellipsis", st[1])

    def test_text_cut_by_its_own_box_fails(self):
        st = self.clip(self.text_dump(ovH=True, lines=2, boxH=24))["text"]
        self.assertEqual(st[0], "FAIL"); self.assertIn("cut inside its own box", st[1])
        # (Update 474 hardware: auto-sized texts report their unshrunk layout. Sideways and untrusted reports only warn; a box
        # under half the reported line is cut at any size.)
        st = self.clip(self.text_dump(ovW=True))
        self.assertEqual(st["text"][0], "PASS"); self.assertIn("WARN", st["warn-text-unconfirmed"][1])
        st = self.clip(self.text_dump(ovH=True, maxLines=1, lines=1, textH=36, boxH=30))   # Airy's chips: drawn whole
        self.assertEqual(st["text"][0], "PASS"); self.assertIn("warn-text-unconfirmed", st)
        st = self.clip(self.text_dump(ovH=True, maxLines=1, lines=1, textH=36, boxH=10))   # Row opens' DEVELOPER in a 10 px box
        self.assertEqual(st["text"][0], "FAIL")
        st = self.clip(self.text_dump(ellipsis=True, maxLines=3, lines=2, textH=56, boxH=56))   # a short text: trusted ellipsis
        self.assertEqual(st["text"][0], "FAIL")

    def test_two_lines_in_a_one_line_box_is_a_cut_673(self):
        # 673a, D321: Rental shop's CATALOGUE CARD on two lines in a key one line high - its box (41 px) is not its text's height
        # (108), so it was only an unconfirmed warning. A whole line out of the box is a cut; a box holding all but half a line
        # stays a warning (an auto-sized text reports its unshrunk layout).
        st = self.clip(self.text_dump(text="CATALOGUE CARD", len=14, ovH=True, maxLines=2, lines=2, textH=108, boxH=41))["text"]
        self.assertEqual(st[0], "FAIL"); self.assertIn("a whole line out of its box", st[1])
        st = self.clip(self.text_dump(text="CATALOGUE CARD", len=14, ovH=True, maxLines=2, lines=2, textH=108, boxH=90))
        self.assertEqual(st["text"][0], "PASS"); self.assertIn("warn-text-unconfirmed", st)
        # The real dumps: KONKR x1.3, 672c build (k673c) - the gate passed it; the same tag at v0.6.72 (k672h), words whole.
        st = self.clip(self.fx("shop_tag_keys_cut_x13_673.json"))["text"]
        self.assertEqual(st[0], "FAIL"); self.assertIn("CATALOGUE CARD", st[1]); self.assertIn("ACHIEVEMENTS", st[1])
        self.assertEqual(self.clip(self.fx("shop_tag_keys_whole_672.json"))["text"][0], "PASS")

    def test_unplaced_rows_are_not_judged_as_drawn_673(self):
        # 673e, D329: Disc station's facts box gives way by design at x1.3 with More open (Flip 2, f673g) - its rows are measured,
        # never placed, their nodes stacked at the box's corner. They were graded "a scrolling box shows only part of a line"
        # and the name in capitals paired with 'PlayStation 2' under it. Not drawn: left out. The cue laid out 0 px high is
        # placed - still a FAIL.
        d = self.fx("disc_lcd_more_unplaced_x13_673.json")
        st = self.clip(d)
        self.assertEqual(st["clip"][0], "PASS"); self.assertEqual(st["facts"][0], "PASS")
        self.assertEqual(st["squeezed"][0], "FAIL"); self.assertIn("Full story on Details", st["squeezed"][1])
        # The same rows placed: still caught (the checks themselves unchanged).
        for w in d["windows"]:
            for t in w["texts"]: t["placed"] = True
        st = self.clip(d)
        self.assertEqual(st["clip"][0], "FAIL"); self.assertIn("only part of a line", st["clip"][1])

    def test_narrow_column_breaking_words_is_a_warning(self):
        """Update 475, D253: Cross's details page on the KONKR — 63 characters on 7 lines, 92 px wide."""
        st = self.clip(self.text_dump(text="Nintendo 64 · 2000 · HAL Laboratory · Simulator, Strategy ok", len=63, lines=7, full=[367, 265, 92, 252], shown=[367, 265, 92, 252], textH=252, boxH=252))
        self.assertEqual(st["text"][0], "PASS"); self.assertIn("too narrow", st["warn-narrow-text"][1])
        self.assertNotIn("warn-narrow-text", self.clip(self.text_dump()))

    def test_long_story_shortened_beside_details_is_a_summary_warning(self):
        story = "While the game does have a storyline, progress is made by winning cups. " * 6
        d = self.text_dump(text=story, len=len(story), ovH=True, maxLines=3, lines=3, textH=56, boxH=56)
        self.assertEqual(self.clip(d)["text"][0], "FAIL")           # no Details action: the rest is unreachable
        d["windows"][0]["nodes"].append({"label": "Details", "kind": "control", "full": [300, 300, 160, 60], "shown": [300, 300, 160, 60]})
        st = self.clip(d)
        self.assertEqual(st["text"][0], "PASS"); self.assertIn("summary", st["warn-summary"][1])

    def test_text_in_scroll_or_marquee_is_expected_not_cut(self):
        self.assertEqual(self.clip(self.text_dump(ovH=True, scroll=True))["text"][0], "PASS")
        self.assertEqual(self.clip(self.text_dump(ovW=True, scroll=True))["text"][0], "PASS")

    # --- evidence binding -----------------------------------------------------------------------------------------
    def ev_run(self, apk="f79aa2a7c5afbaa5a494a3ddc0bebbafa038b4d95ec7332c8e91ef4dee7cc315", finished=True, vc="73", stale=False):
        import evidence
        d = tempfile.mkdtemp(); now = int(time.time())
        m = dict(manifest=1, tag="t", started=now - 30, serial="S", model="M", display="1920x1080", density=280, font_scale=1.0,
                 version_name="0.6.66", version_code=vc, apk_sha256=apk)
        if finished: m["finished"] = now + 5
        open(os.path.join(d, "manifest.txt"), "w").write("".join(f"{k}={v}\n" for k, v in m.items()) + "style_set X_OWN 1\n")
        p = os.path.join(d, "X_OWN_main.png"); open(p, "wb").write(b"x")
        if stale: os.utime(p, (now - 3600, now - 3600))
        return evidence.check_run(d)

    def test_evidence_good_run_passes(self):
        st, info, why = self.ev_run()
        self.assertEqual(st, "PASS", why); self.assertEqual(info["build"]["id"], "rc-0.6.66")

    def test_evidence_missing_interrupted_unknown_stale_are_infra(self):
        import evidence
        self.assertEqual(evidence.check_run(tempfile.mkdtemp())[0], "INFRA")                    # no manifest
        self.assertIn("interrupted", self.ev_run(finished=False)[2])
        self.assertIn("unknown build", self.ev_run(apk="0" * 64)[2])
        self.assertIn("versionCode", self.ev_run(vc="74")[2])
        self.assertIn("stale", self.ev_run(stale=True)[2])

    # --- wrong game in the window ----------------------------------------------------------------------------------
    def test_window_for_another_game_fails_open(self):
        import popclip
        t = TestPopupGate(); d = t.run_dir(before=False)
        from PIL import Image
        Image.new("RGB", (960, 640), (20, 20, 20)).save(os.path.join(d, "CASEFLOW_OWN_home.png"))
        home = {"focusedGame": "rom:/r/n64/Pokemon Stadium 2 (USA).z64", "windows": [{"at": [0, 0, 960, 640], "focus": True, "nodes": [
            {"label": "home", "kind": "control", "full": [0, 0, 960, 640], "shown": [0, 0, 960, 640]}]}]}
        json.dump(home, open(os.path.join(d, "qa_clip", "t_CASEFLOW_OWN_home.json"), "w"))
        p = os.path.join(d, "qa_clip", "t_CASEFLOW_OWN_main.json"); m = json.load(open(p))
        m["popupGame"] = "rom:/r/n64/Pokemon Snap (USA).z64"; json.dump(m, open(p, "w"))
        g = popclip.grade(d, "CASEFLOW_OWN")["open"]
        self.assertEqual(g[0], "FAIL"); self.assertIn("another game", g[1])
        m["popupGame"] = "rom:/r/n64/Pokemon Stadium 2 (USA).z64"; json.dump(m, open(p, "w"))
        self.assertNotIn("another game", popclip.grade(d, "CASEFLOW_OWN")["open"][1])
        # (D250: the first A changed the selection — a system's game list — and the second A opened another game: INFRA.)
        m["popupGame"] = "rom:/r/gba/Activision Anthology (USA).gba"; json.dump(m, open(p, "w"))
        with open(os.path.join(d, "log.txt"), "a") as f:
            f.write("CASEFLOW_OWN first A opened nothing\n")
        g = popclip.grade(d, "CASEFLOW_OWN")["open"]
        self.assertEqual(g[0], "INFRA", g); self.assertIn("first A changed the selection", g[1])

    # --- art fit: QA fixture picture drawn as QaFixture does --------------------------------------------------------
    def fixture_png(self, w, h, sx=1.0, sy=1.0, crop=0):
        from PIL import Image, ImageDraw
        im = Image.new("RGB", (w, h), (60, 90, 160)); dr = ImageDraw.Draw(im); m = w * 0.04; lw = max(2, int(w * 0.02))
        dr.rectangle([m, m, w - m, h - m], outline=(255, 255, 255), width=lw)
        r = min(w, h) * 0.22; dr.ellipse([w / 2 - r, h / 2 - r, w / 2 + r, h / 2 + r], outline=(255, 255, 255), width=lw)
        im = im.resize((int(w * sx), int(h * sy)))
        if crop: im = im.crop((crop, 0, im.width - crop, im.height))
        c = Image.new("RGB", (im.width + 40, im.height + 40), (10, 10, 10)); c.paste(im, (20, 20))
        p = os.path.join(tempfile.mkdtemp(), "a.png"); c.save(p); return p, [20, 20, im.width, im.height]

    def test_artfit_round_passes_stretched_fails_crop_is_reported(self):
        import artfit
        p, box = self.fixture_png(400, 300); r = artfit.fit(p, box)
        self.assertEqual(r["status"], "PASS", r); self.assertIn("whole picture", r["reason"])
        p, box = self.fixture_png(400, 300, sx=1.4); r = artfit.fit(p, box)
        self.assertEqual(r["status"], "FAIL", r); self.assertIn("stretched", r["reason"])
        p, box = self.fixture_png(400, 300, crop=30); r = artfit.fit(p, box)
        self.assertEqual(r["status"], "PASS", r); self.assertIn("cropped at", r["reason"])
        from PIL import Image
        q = os.path.join(tempfile.mkdtemp(), "b.png"); Image.new("RGB", (300, 300), (40, 40, 40)).save(q)
        self.assertEqual(artfit.fit(q, [0, 0, 300, 300])["status"], "NOT TESTED")   # not fixture art: never a pass

    def test_artfit_real_odin_fixture_shots(self):
        """Real Odin screenshots of the square fixture (o474q): the grid card (cropped sideways) and Voltcap row's card under its
        dark scrim are round = PASS; the same pictures squeezed 25 % = FAIL."""
        import artfit
        from PIL import Image
        for n, box in (("artfit_odin_grid_square_474.png", [10, 10, 143, 204]), ("artfit_odin_classic_scrim_474.png", [0, 0, 369, 172])):
            p = os.path.join(FIX, n)
            self.assertEqual(artfit.fit(p, box)["status"], "PASS", n)
            im = Image.open(p); q = os.path.join(tempfile.mkdtemp(), "s.png")
            im.resize((int(im.width * 1.25), im.height)).save(q)
            r = artfit.fit(q, [box[0] * 1.25, box[1], box[2] * 1.25, box[3]])
            self.assertEqual(r["status"], "FAIL", (n, r))

    # --- navigation: jump / stale art / stuck focus ----------------------------------------------------------------
    def nav_run(self, jump=False, stale=False, stuck=False, images=None):
        import navclip
        from PIL import Image
        d = tempfile.mkdtemp(); os.makedirs(os.path.join(d, "qa_clip"))
        games = ["g/A", "g/B", "g/C", "g/B", "g/A"]
        col = {"g/A": (200, 40, 40), "g/B": (40, 200, 40), "g/C": (40, 40, 200)}
        for i, g in enumerate(games):
            if stuck and i == 1: g = "g/A"
            c = col["g/A"] if (stale and i == 1) else col[g]
            im = Image.new("RGB", (960, 640), (10, 10, 10))
            for x in range(100, 300):
                for y in range(100, 300):
                    if (x // 20 + y // 20) % 2: im.putpixel((x, y), c)
            im.save(os.path.join(d, f"L_s{i}.png"))
            if i: im.save(os.path.join(d, f"L_s{i}e.png"))
            ty = 400 + (30 if (jump and i == 4) else 0)
            json.dump({"density": 2.0, "focusedGame": g, "origin": [100, 100, 200, 200], "images": images or [], "windows": [{"texts": [
                {"text": "Header", "full": [10, 10, 100, 20]}, {"text": "Title " + g[-1], "full": [100, ty, 200, 30]}]}]},
                open(os.path.join(d, "qa_clip", f"L_s{i}.json"), "w"))
        return navclip.grade_layout(d, "L", {})

    def test_nav_good_walk_passes(self):
        g = self.nav_run()
        for k in ("move", "jump", "steady", "art"):
            self.assertEqual(g[k][0], "PASS", (k, g[k]))

    def test_nav_slow_and_lowres_art_warn_never_fail(self):
        import navclip
        g = self.nav_run()
        self.assertFalse(g["late"][1].startswith("WARN"))
        d = tempfile.mkdtemp()
        import shutil
        # (re-run with images in the dumps: a slow load and a 64 x 96 picture drawn into a 300 x 450 box)
        g = self.nav_run(images=[{"tok": "a", "ok": True, "ms": 900, "ago": 500, "want": [300, 450], "got": [64, 96]}])
        self.assertEqual(g["late"][0], "PASS"); self.assertIn("WARN", g["late"][1])
        self.assertIn("low-res", g["late"][1]); self.assertIn("> 400 ms", g["late"][1])

    def test_nav_walk_on_the_profile_picker_is_infra(self):
        """Update 475, D249: the keys went to "Who's playing?" — not a stuck layout."""
        import navclip
        d = tempfile.mkdtemp()
        open(os.path.join(d, "steps.txt"), "w").write("L mark=PICKER\n")
        self.assertTrue(all(v[0] == "INFRA" for v in navclip.grade_layout(d, "L", {}).values()))

    def test_nav_jump_stale_stuck_fail(self):
        self.assertEqual(self.nav_run(jump=True)["jump"][0], "FAIL")
        st = self.nav_run(stale=True)["art"]; self.assertEqual(st[0], "FAIL"); self.assertIn("stale", st[1])
        self.assertEqual(self.nav_run(stuck=True)["move"][0], "FAIL")

    # --- T4 pairwise set ----------------------------------------------------------------------------------------------
    def test_pairwise_set_covers_every_pair_and_check_catches_gaps(self):
        import pairwise
        m, f = pairwise.load()
        runs, excl = pairwise.generate(m, f)
        unc, bad, _ = pairwise.check(m, f, runs)
        self.assertEqual((unc, bad), ([], []))
        self.assertTrue(all(pairwise.offers(m, r["layout"], r["style"]) for r in runs))
        unc, _, _ = pairwise.check(m, f, runs[1:])          # one run fewer: some pair is no longer covered
        self.assertTrue(unc)
        broken = [dict(runs[0], layout="HERO", family="carousel", style="ROW_OPENS")] + runs[1:]
        self.assertTrue(any("does not offer" in b for b in pairwise.check(m, f, broken)[1]))

    # --- T6: settings restored exactly -------------------------------------------------------------------------------
    def test_snapdiff_identical_passes_changed_fails_missing_infra(self):
        import snapdiff
        def snap(v):
            d = tempfile.mkdtemp()
            json.dump({"density": v, "ui_font": "x"}, open(os.path.join(d, "voltcap_test_snapshot.json"), "w"))
            json.dump({"home_layout": "s:CASEFLOW"}, open(os.path.join(d, "voltcap_test_snapshot_appearance.json"), "w"))
            open(os.path.join(d, "voltcap_test_snapshot_categories.txt"), "w").write("All\n")
            json.dump({"focus": "a"}, open(os.path.join(d, "voltcap_test_snapshot_view.json"), "w"))
            return d
        a, b, c = snap("cozy"), snap("cozy"), snap("roomy")
        self.assertEqual(qalib.verdict(snapdiff.diff(a, b)), "PASS")
        r = snapdiff.diff(a, c); self.assertEqual(qalib.verdict(r), "FAIL")
        self.assertTrue(any("density" in x.reason and "roomy" not in x.reason for x in r))   # key named, value never printed
        os.remove(os.path.join(c, "voltcap_test_snapshot_view.json"))
        self.assertIn("INFRA", [x.status for x in snapdiff.diff(a, c)])

    # --- visual PDF: the boxes it draws are the dump's own proofs --------------------------------------------------
    def test_visualpdf_marks_the_cover_details_cutoff_not_the_fixed_one(self):
        try:
            import visualpdf
        except ImportError:
            self.skipTest("reportlab missing")
        bad = visualpdf.auto_marks(self.fx("coverdetails_471_k471cd_more.json"))
        self.assertTrue(any("trophies" in t for _, t in bad))
        self.assertFalse(any("trophies" in t for _, t in visualpdf.auto_marks(self.fx("coverdetails_471_k471gd_more.json"))))

    def test_popclip_reselects_the_game_before_every_combination(self):
        """Update 475: k475P1 — after Blades' window misbehaved, 37 later combinations measured another game (INFRA now)."""
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        loop = sh[sh.index("for st in $STYLES; do"):]
        self.assertLess(loop.index('voltcap_test_game "$GAME"'), loop.index("popup_style_by_layout="))

    # --- D242: a row style claimed "not offered" without the app confirming the style was set --------------------
    def test_style_set_note_required_for_skip(self):
        sh = open(os.path.join(os.path.dirname(HERE), "device", "popclip.sh"), encoding="utf-8").read()
        self.assertIn("style_set", sh)
        src = open(os.path.join(TOOLS, "popclip.py"), encoding="utf-8").read()
        self.assertIn("never confirmed the style was set (D242)", src)


class TestReadcheck476(unittest.TestCase):
    """Update 476: readability / continuity graded apart from geometry (QA improvements 1 and 2)."""
    @staticmethod
    def t(text, box, **k):
        d = dict(text=text, shown=box, full=box, lines=1, textH=box[3], boxH=box[3])
        d.update(k)
        return d

    def dump(self, *texts, images=None):
        return {"windows": [{"nodes": [], "texts": list(texts)}], "images": images or []}

    def test_text_over_text_fails(self):
        import readcheck
        rs = readcheck.evaluate(self.dump(self.t("Play", [10, 10, 80, 20]), self.t("Never played", [20, 12, 90, 20])))
        self.assertEqual(qalib.verdict(rs), FAIL)

    def test_lcd_ghost_watermark_turned_and_home_texts_are_not_graded(self):
        import readcheck
        home = self.dump(self.t("4 Wed 17:07", [0, 0, 120, 20]))
        d = self.dump(self.t("4 Wed 17:07", [0, 0, 120, 20]), self.t("8 Wed 88:88", [0, 0, 120, 20]),
                      self.t("NINTENDO 64", [0, 100, 900, 212]), self.t("MARIO KART 64", [600, 120, 300, 32]),
                      self.t("Paper Mario", [18, 251, 131, 55], textH=19), self.t("Mario Kart 64", [18, 273, 38, 63], textH=19))
        ov = [r for r in readcheck.evaluate(d, baseline=home) if r.name.endswith("overlap")][0]
        self.assertEqual((ov.status, ov.reason), (PASS, "no text drawn over another"))
        self.assertTrue(readcheck._lcd_ghost("8 Wed  88:88", "4 Wed  17:07"))
        self.assertFalse(readcheck._lcd_ghost("Play", "Back"))

    def test_sliding_or_autosized_overlap_is_only_a_warning(self):
        import readcheck
        rs = readcheck.evaluate(self.dump(self.t("GAMES · NINTENDO 64", [405, 71, 225, 36], ovW=True), self.t("7 / 9", [604, 71, 50, 36])))
        ov = [r for r in rs if r.name.endswith("overlap")][0]
        self.assertEqual(ov.status, PASS)
        self.assertTrue(ov.reason.startswith("WARN"))

    def test_ownerauto_d252_hw32_and_tap_809(self):
        # 809: the owner-check graders - INJECTED / HOOKS verdicts; a missing dump value is INFRA, never a PASS
        import importlib, json, tempfile
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        oa = importlib.import_module("ownerauto")
        dump = {"screen": [400, 300], "windows": [{"focus": True, "nodes": [{"kind": "control", "full": [0, 0, 400, 300]},
                {"kind": "control", "full": [0, 100, 400, 100]}], "texts": [{"text": "x", "full": [10, 10, 60, 20]}]}]}
        x, y = oa.tap_point(dump)
        self.assertFalse(100 - 24 <= y <= 200 + 24, (x, y))  # never on the row of controls (with a cell's margin)
        d = tempfile.mkdtemp()
        def w(name, obj):
            p = os.path.join(d, name); json.dump(obj, open(p, "w")); return p
        a = w("a.json", {"focusedGame": "/r/a.gb"}); b = w("b.json", {"focusedGame": "/r/b.gb"}); n = w("n.json", {})
        self.assertEqual(oa.main(["x", "d252", a, b]), 0)
        self.assertEqual(oa.main(["x", "d252", a, a]), 1)
        self.assertEqual(oa.main(["x", "d252", a, n]), 3)
        pr = w("p.json", {"voltcap_features": {"name_align_774": "CENTER"}})
        self.assertEqual(oa.main(["x", "hw32", pr, "CENTER"]), 0)
        self.assertEqual(oa.main(["x", "hw32", pr, "LEFT"]), 1)
        self.assertEqual(oa.main(["x", "hw32", w("q.json", {"voltcap_features": {}}), "CENTER"]), 3)
        # D476 (810 hardware): the device's settings dump writes typed values ("s:CENTER") - the old compare FAILed a right value
        typed = w("t.json", {"voltcap_features": {"name_align_774": "s:CENTER"}})
        self.assertEqual(oa.main(["x", "hw32", typed, "CENTER"]), 0)
        self.assertEqual(oa.main(["x", "hw32", typed, "RIGHT"]), 1)

    def test_cmpsheet_refuses_a_wrong_pair_and_draws_a_right_one_809(self):
        import importlib, json, tempfile
        try:
            from PIL import Image
        except ImportError:
            self.skipTest("PIL")
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        cs = importlib.import_module("cmpsheet")
        d = tempfile.mkdtemp(); png = os.path.join(d, "r_NIGHT_on_x10.png"); Image.new("RGB", (300, 200), (10, 20, 40)).save(png)
        dump = {"windows": [{"texts": [{"text": "ALL", "shown": [0, 10, 120, 90]}], "statusBars": [{"shown": [10, 5, 100, 20]}],
                             "avatars": [{"shown": [90, 5, 20, 20]}]}]}
        js = os.path.join(d, "r_NIGHT_on_x10.json"); json.dump(dump, open(js, "w"))
        out = os.path.join(d, "s.png")
        self.assertEqual(cs.main([png, js, "--names", "ALL,Nope", "--title", "t", "--out", out]), 2)  # 'Nope' not in the dump
        self.assertFalse(os.path.exists(out))
        self.assertEqual(cs.main([png, js, "--names", "ALL", "--title", "t", "--out", out]), 0)
        self.assertTrue(os.path.exists(out))
        self.assertEqual(cs.main(["--run", d]), 0)  # the run-folder mode finds the Night still with its dump
        self.assertTrue(os.path.exists(os.path.join(d, "r_NIGHT_on_x10_cmp.png")))

    def test_turned_text_overlap_is_only_a_warning_d449(self):
        # 808 (D449, RP Classic x1.3 Arcade): the tube's name and console lines on the skewed screen face - straight boxes cross
        import readcheck
        name = self.t("SHADOW OF THE COLOSSUS", [270, 370, 230, 60], tilt=True)
        cons = self.t("PLAYSTATION 2", [270, 400, 230, 50], tilt=True)
        ov = [r for r in readcheck.evaluate(self.dump(name, cons)) if r.name.endswith("overlap")][0]
        self.assertEqual(ov.status, PASS); self.assertTrue(ov.reason.startswith("WARN"), ov.reason)
        # the same boxes, not turned: still a FAIL
        name.pop("tilt"); cons.pop("tilt")
        ov = [r for r in readcheck.evaluate(self.dump(name, cons)) if r.name.endswith("overlap")][0]
        self.assertEqual(ov.status, FAIL)

    def test_a_fact_with_no_room_fails(self):
        import readcheck
        d = self.dump(self.t("2000", [266, 201, 44, 30]), self.t("★ 0 / 109", [0, 0, 0, 0], full=[248, 195, 0, 0]))
        r = [x for x in readcheck.evaluate(d) if x.name.endswith("facts")][0]
        self.assertEqual(r.status, FAIL); self.assertIn("★ 0 / 109", r.reason)
        # clipped out by a parent (its own layout has a size) or giving way on purpose: not this check's failure
        d = self.dump(self.t("Never played", [0, 0, 0, 0], full=[255, 550, 115, 36]),
                      self.t("story", [0, 0, 0, 0], full=[10, 10, 0, 0], giveway=True))
        self.assertEqual([x for x in readcheck.evaluate(d) if x.name.endswith("facts")][0].status, PASS)

    def test_navclip_same_pixels_overrules_a_stale_card_box(self):
        # Update 477 (o477t Cinema): the dump's card box was taken mid-glide; the screenshots are the same where it was.
        import navclip
        from PIL import Image
        tmp = tempfile.mkdtemp()
        a, b, c = (os.path.join(tmp, n) for n in ("a.png", "b.png", "c.png"))
        Image.new("RGB", (200, 100), (10, 10, 10)).save(a); Image.new("RGB", (200, 100), (10, 10, 10)).save(b)
        im = Image.new("RGB", (200, 100), (10, 10, 10)); im.paste((250, 250, 250), (40, 20, 120, 80)); im.save(c)
        self.assertTrue(navclip.same_pixels(a, b, [30, 10, 100, 60]))
        self.assertFalse(navclip.same_pixels(a, c, [30, 10, 100, 60]))

    def test_a_fact_a_full_row_dropped_fails(self):
        # Update 477 (k477e): Airy's chips with More open — measured, never placed; their boxes are stale and look fine.
        import readcheck
        d = self.dump(self.t("2000", [277, 201, 44, 36], placed=True), self.t("Played Never played", [277, 258, 178, 36], placed=False))
        r = [x for x in readcheck.evaluate(d) if x.name.endswith("facts")][0]
        self.assertEqual(r.status, FAIL); self.assertIn("not placed", r.reason)
        # older dumps have no 'placed': not graded on it
        d = self.dump(self.t("Played Never played", [277, 258, 178, 36]))
        self.assertEqual([x for x in readcheck.evaluate(d) if x.name.endswith("facts")][0].status, PASS)

    def test_small_source_picture_warns(self):
        import readcheck
        rs = readcheck.evaluate(self.dump(images=[{"tok": "x", "want": [1039, 586], "got": [400, 225], "ok": True}]))
        self.assertTrue(any(r.name.endswith("lowres") and r.reason.startswith("WARN") for r in rs))
        rs = readcheck.evaluate(self.dump(images=[{"tok": "x", "want": [512, 512], "got": [512, 165], "ok": True}]))
        self.assertFalse(any(r.name.endswith("lowres") and r.reason.startswith("WARN") for r in rs))

    def test_low_contrast_on_the_screenshot_warns(self):
        import readcheck
        from PIL import Image, ImageDraw
        tmp = tempfile.mkdtemp()
        p = os.path.join(tmp, "s.png")
        im = Image.new("RGB", (200, 60), (76, 106, 142))
        ImageDraw.Draw(im).text((12, 18), "Details", fill=(120, 120, 60))
        im.save(p)
        rs = readcheck.evaluate(self.dump(self.t("Details", [8, 14, 80, 24])), p)
        self.assertTrue(any(r.name.endswith("contrast") and r.reason.startswith("WARN") for r in rs))
        im = Image.new("RGB", (200, 60), (20, 20, 20))
        ImageDraw.Draw(im).text((12, 18), "Details", fill=(255, 255, 255))
        im.save(p)
        rs = readcheck.evaluate(self.dump(self.t("Details", [8, 14, 80, 24])), p)
        self.assertFalse(any(r.name.endswith("contrast") and r.reason.startswith("WARN") for r in rs))
        shutil.rmtree(tmp)


class TestVisualpdfMissingSteps476(unittest.TestCase):
    """Update 476 (QA improvement 3): an empty step says why — not offered, NOT CAPTURED or NOT TESTED."""
    def test_reasons(self):
        import stepreason as visualpdf   # (no PDF library: runs in CI too)
        tmp = tempfile.mkdtemp()
        self.assertTrue(visualpdf.missing_reason(None, "X", "OWN", "more").startswith("NOT TESTED"))
        os.makedirs(os.path.join(tmp, "qa_clip"))
        run = tmp
        name = os.path.basename(tmp)
        main = {"windows": [{"nodes": [{"kind": "control", "label": "Play", "full": [0, 0, 50, 30]}], "texts": []}]}
        json.dump(main, open(os.path.join(tmp, "qa_clip", f"{name}_X_OWN_main.json"), "w"))
        r = visualpdf.missing_reason(run, "X", "OWN", "more")
        self.assertTrue(r.startswith("not offered") or r.startswith("NOT CAPTURED"), r)
        shutil.rmtree(tmp)


class TestLaunchGuard(unittest.TestCase):
    """Update 489b (D287): a game started during a hand-made tap after a sweep had switched the launch block off."""
    DEV = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "device")

    def read(self, name):
        return open(os.path.join(self.DEV, name), encoding="utf-8").read()

    def test_guard_requires_blocked_answer(self):
        g = self.read("qaguard.sh")
        self.assertIn('[ "$qg_s" = blocked ]', g)
        self.assertNotIn("rm -f $QG_F/qa_nolaunch", g)

    def test_scripts_that_tap_play_use_the_guard_and_keep_the_block(self):
        for name in ("popclip.sh", "cycle489.sh"):
            s = self.read(name)
            self.assertIn("qaguard.sh", s, name)
            self.assertNotIn("voltcap_test_nolaunch false", s, name)
            self.assertNotIn("rm -f $F/qa_nolaunch", s, name)
        # the Play tap in the popup sweep sits behind the guard
        s = self.read("popclip.sh")
        self.assertLess(s.index("if qa_guard"), s.index('tapat "$PLAYW" probe'))

    def test_no_device_script_lifts_the_block(self):
        # 489c: the block is only ever removed by the final clean-up with the release build back, never by a QA script.
        for name in sorted(os.listdir(self.DEV)):
            if not name.endswith(".sh") or name == "d287v.sh":
                continue
            s = self.read(name)
            self.assertNotIn("voltcap_test_nolaunch false", s, name)
            self.assertNotRegex(s, r"rm -f \$\w+/qa_nolaunch", name)
            self.assertNotIn("qa_allow_launch", s.replace("rm -f $QG_F/qa_allow_launch", ""), name)

    def test_d287_check_presses_play_only_behind_the_guard(self):
        s = self.read("d287v.sh")
        first_a = s.index("input keyevent KEYCODE_BUTTON_A")
        self.assertLess(s.rindex("if qa_guard", 0, first_a), first_a)
        # the allow file is removed straight after it is read, before anything is pressed
        self.assertLess(s.index("rm -f $F/qa_allow_launch"), first_a)
        self.assertTrue(s.rstrip().endswith("cat $R"))
        self.assertIn("touch $F/qa_nolaunch\ncat $R", s)


class GlyphKey675e(unittest.TestCase):
    """675e (D-674o-1): KONKR x1.3 k674n - Spot START read dy +3 px: its 12 % white pill sat over a backdrop shape of nearly the
    pill's colour, so the walk ran past the pill's bottom edge. A glyph whose dump entry carries "key" (GlyphPill's own box) is
    measured against that box; the limits stay max(1.5 px, 5 %)."""
    def _scene(self, oy):
        from PIL import Image, ImageDraw
        img = Image.new("RGB", (120, 80), (20, 20, 30)); d = ImageDraw.Draw(img)
        # the backdrop shape right under the pill, 3 px off the pill's colour (no edge the walk can see)
        d.rectangle((0, 40, 119, 79), fill=(48, 48, 58))
        kx, ky, kw, kh = 30, 24, 60, 24
        d.rounded_rectangle((kx, ky, kx + kw - 1, ky + kh - 1), radius=12, fill=(51, 51, 61))
        x0, y0 = 45, 31 + oy                       # "START" ink 30 x 10, centred when oy = 0
        d.rectangle((x0, y0, x0 + 29, y0 + 9), fill=(240, 240, 240))
        g = {"text": "START", "shown": [x0 - 1, y0 - 1, 32, 12], "placed": True}
        return img, g, [kx, ky, kw, kh]

    def test_centred_glyph_passes_against_its_key_where_the_walk_failed(self):
        import glyphcheck
        img, g, key = self._scene(0)
        b = tuple(g["shown"])
        old = glyphcheck.check(img, b, True, "START")   # the walk alone (no key) runs past the pill
        self.assertNotEqual(old["verdict"], "PASS", old)
        dump = {"windows": [{"at": [0, 0], "nodes": [], "texts": [], "glyphs": [dict(g, key=key)]}]}
        (text, box, ink, k), = glyphcheck.candidates(dump)
        self.assertEqual(k, tuple(key))
        r = glyphcheck.check(img, box, ink, text, k)
        self.assertEqual(r["verdict"], "PASS", r); self.assertEqual(r["shape"], key)

    def test_off_centre_glyph_in_its_key_still_fails(self):
        import glyphcheck
        img, g, key = self._scene(3)
        r = glyphcheck.check(img, tuple(g["shown"]), True, "START", tuple(key))
        self.assertEqual(r["verdict"], "FAIL", r); self.assertAlmostEqual(r["dy"], 3, delta=0.6)

    def test_glyph_outside_its_key_fails_and_window_offset_applies(self):
        import glyphcheck
        img, g, key = self._scene(0)
        r = glyphcheck.check(img, tuple(g["shown"]), True, "START", (0, 0, 20, 20))
        self.assertEqual(r["verdict"], "FAIL", r)
        dump = {"windows": [{"at": [5, 7], "nodes": [], "texts": [], "glyphs": [dict(g, key=key)]}]}
        self.assertEqual(glyphcheck.candidates(dump)[0][3], (35, 31, 60, 24))


class GlyphCheck521(unittest.TestCase):
    """Batch 521b: glyphcheck finds a letter that sits off the middle of its circle (and passes a centred one)."""
    def _scene(self, offsets):
        from PIL import Image, ImageDraw
        img = Image.new("RGB", (60 * len(offsets) + 20, 80), (20, 20, 30)); d = ImageDraw.Draw(img)
        glyphs = []
        for i, (ox, oy) in enumerate(offsets):
            cx, cy = 40 + 60 * i, 40
            d.ellipse((cx - 16, cy - 16, cx + 16, cy + 16), fill=(80, 80, 92))
            # a solid "letter" 10 x 12 px, moved by (ox, oy)
            x0, y0 = cx - 5 + ox, cy - 6 + oy
            d.rectangle((x0, y0, x0 + 9, y0 + 11), fill=(255, 255, 255))
            glyphs.append({"text": "A", "shown": [x0 - 1, y0 - 1, 12, 14], "placed": True})
        return img, {"windows": [{"at": [0, 0], "nodes": [], "texts": [], "glyphs": glyphs}]}

    def test_centred_and_off(self):
        import glyphcheck
        img, dump = self._scene([(0, 0), (0, 4), (4, 0)])
        res = [glyphcheck.check(img, tuple(b), ink) for _, b, ink, _k in glyphcheck.candidates(dump)]
        self.assertEqual([r["verdict"] for r in res], ["PASS", "FAIL", "FAIL"])
        self.assertAlmostEqual(res[1]["dy"], 4, delta=1)

    def test_no_shape_is_not_graded(self):
        import glyphcheck
        from PIL import Image
        from PIL import ImageDraw
        img = Image.new("RGB", (80, 80), (20, 20, 30))
        ImageDraw.Draw(img).rectangle((31, 31, 40, 42), fill=(255, 255, 255))  # a letter straight on the background
        r = glyphcheck.check(img, (30, 30, 12, 14), True)
        self.assertEqual(r["verdict"], "NO-SHAPE")

    def test_glyph_under_a_later_window_is_left_out(self):
        """Batch 522: windows are bottom to top; a home glyph under a popup / page window is not graded."""
        import glyphcheck
        dump = {"windows": [
            {"at": [0, 0, 300, 200], "nodes": [{}], "texts": [{"text": "L2", "shown": [10, 10, 20, 20]}], "glyphs": [{"text": "A", "shown": [40, 10, 12, 14]}]},
            {"at": [0, 0, 300, 200], "nodes": [{}], "texts": [{"text": "R1", "shown": [60, 10, 20, 20]}], "glyphs": []}]}
        self.assertEqual([c[0] for c in glyphcheck.candidates(dump)], ["R1"])

    def test_covered_and_oversized(self):
        """Batch 522: a glyph in the dump with no ink on the screenshot (under a popup) is HIDDEN; a letter on a big card is not
        measured against the card."""
        import glyphcheck
        from PIL import Image, ImageDraw
        img = Image.new("RGB", (300, 200), (20, 20, 30))
        self.assertEqual(glyphcheck.check(img, (30, 30, 12, 14), True)["verdict"], "HIDDEN")
        d = ImageDraw.Draw(img); d.rectangle((40, 40, 260, 160), fill=(80, 80, 92)); d.rectangle((60, 60, 69, 71), fill=(255, 255, 255))
        self.assertEqual(glyphcheck.check(img, (59, 59, 12, 14), True)["verdict"], "NO-SHAPE")



class TestCiProgress673(unittest.TestCase):
    """673b: tools/ci/test_progress.py names a unit test that never ended (CI's Verify job hung twice, its log private)."""
    def test_unfinished_failed_and_slow_tests_are_named(self):
        sys.path.insert(0, os.path.join(HERE, "..", "..", "ci"))
        import test_progress
        lines = ["START a.B.t1 100", "END a.B.t1 SUCCESS 25000", "START a.B.t2 200", "START a.C.t3 300", "END a.C.t3 FAILURE 10", "junk"]
        open_, timed, failed = test_progress.parse(lines)
        self.assertEqual(open_, [("a.B.t2", 200)])
        self.assertEqual(failed, ["a.C.t3"])
        self.assertEqual(timed[0], ("a.B.t1", 25000))
        self.assertEqual(test_progress.esc("a%b\nc"), "a%25b%0Ac")



class TestCiWatchdog673(unittest.TestCase):
    """673e (D325): tools/ci/watchdog.py stops the unit tests before the runner starves and names why (CI lost its runner 3x)."""
    def mod(self):
        sys.path.insert(0, os.path.join(HERE, "..", "..", "ci"))
        import watchdog
        return watchdog

    def test_progress_counts_and_the_test_in_flight(self):
        w = self.mod()
        s, e, run = w.progress(["START a.B.t1 100", "END a.B.t1 SUCCESS 9", "START a.C.t2 200", "junk", "END x"])
        self.assertEqual((s, e), (2, 2)); self.assertEqual(run, {"a.C.t2": 200})

    def test_stops_under_the_memory_floor_or_at_the_limit_only(self):
        w = self.mod()
        self.assertIsNone(w.decide(4000, 60, 1500, 2100))
        self.assertIsNone(w.decide(None, 60, 1500, 2100))          # no /proc/meminfo: only the time limit
        self.assertIn("under 1500 MB", w.decide(1200, 60, 1500, 2100))
        self.assertIn("after 35 min", w.decide(4000, 2100, 1500, 2100))

    def test_process_roles_not_classpaths(self):
        w = self.mod()
        self.assertEqual(w.label("/usr/lib/jvm/bin/java -cp a.jar:b.jar worker.org.gradle.process.internal.worker.GradleWorkerMain 'Gradle Test Executor 1'"), "Gradle worker (tests)")
        self.assertEqual(w.label("java -Xmx4g org.gradle.launcher.daemon.bootstrap.GradleDaemon 9.5"), "Gradle daemon")
        self.assertEqual(w.label("/usr/bin/python3 x.py"), "python3")

    def test_a_command_past_its_limit_is_stopped_and_named(self):
        import subprocess
        prog = os.path.join(tempfile.mkdtemp(), "p.log")
        with open(prog, "w") as fh: fh.write("START a.C.slow 1\n")
        r = subprocess.run([sys.executable, os.path.join(HERE, "..", "..", "ci", "watchdog.py"), "--progress", prog, "--limit-min", "0.02",
                            "--poll", "0.2", "--", sys.executable, "-c", "import time; time.sleep(60)"], capture_output=True, text=True, timeout=40)
        self.assertEqual(r.returncode, 1)
        self.assertIn("::error title=Unit tests stopped by the watchdog::", r.stdout); self.assertIn("a.C.slow", r.stdout)
        r = subprocess.run([sys.executable, os.path.join(HERE, "..", "..", "ci", "watchdog.py"), "--progress", prog, "--poll", "0.2", "--",
                            sys.executable, "-c", "import sys; sys.exit(3)"], capture_output=True, text=True, timeout=40)
        self.assertEqual(r.returncode, 3); self.assertNotIn("::error", r.stdout)


class TestCiRetryInfra681q(unittest.TestCase):
    """681q: tools/ci/retry_infra.py re-runs Gradle after a package-server 429 / 5xx only - never after a code failure."""
    LOG429 = ("> Task :app:mergeDebugUnitTestManifest FAILED\nFAILURE: Build failed with an exception.\n"
              "   > Could not HEAD 'https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/plugin/compose/x-2.2.10.jar'. "
              "Received status code 429 from server: Too Many Requests\n")

    def mod(self):
        sys.path.insert(0, os.path.join(HERE, "..", "..", "ci"))
        import retry_infra
        return retry_infra

    def test_the_17_nov_maven_429_is_infra(self):
        r = self.mod()
        self.assertEqual(r.classify(self.LOG429), ("infra", "HTTP 429 from a package server"))
        self.assertEqual(r.classify("Could not GET 'https://dl.google.com/x.pom'. Received status code 503 from server: x")[0], "infra")

    def test_code_failures_are_never_infra_even_beside_a_429(self):
        r = self.mod()
        for code in ("There were failing tests. See the report", "812 tests completed, 1 failed",
                     "e: file:///a/B.kt:3:1 Unresolved reference", "> Task :app:compileDebugKotlin FAILED",
                     "> Task :app:testDebugUnitTest FAILED", "::error title=Unit tests stopped by the watchdog::x"):
            self.assertEqual(r.classify(self.LOG429 + code + "\n")[0], "code", code)
        self.assertEqual(r.classify("Received status code 404 from server: Not Found")[0], None)  # a missing artifact is ours

    # 702a: 9073da2 ubuntu-24.04 - the test task failed only because Maven Central refused a Robolectric jar (no test ran).
    BLOCK429 = ("* What went wrong:\nExecution failed for task ':app:%s'.\n"
                "> Could not resolve all files for configuration ':app:debugUnitTestRuntimeClasspath'.\n"
                "   > Could not download nativeruntime-dist-compat-1.0.18.jar (org.robolectric:nativeruntime-dist-compat:1.0.18)\n"
                "      > Could not GET 'https://repo.maven.apache.org/maven2/org/robolectric/x.jar'. "
                "Received status code 429 from server: Too Many Requests\n\n* Try:\n> Run with --info\n\n"
                "* Exception is:\norg.gradle.api.tasks.TaskExecutionException: x\n\n")
    LOG702 = ("> Task :app:testDebugUnitTest FAILED\n> Task :app:testDebugHeavyRoboUnitTest FAILED\n\n"
              "FAILURE: Build completed with 2 failures.\n\n1: Task failed with an exception.\n-----------\n"
              + BLOCK429 % "testDebugUnitTest" + "==============\n\n2: Task failed with an exception.\n-----------\n"
              + BLOCK429 % "testDebugHeavyRoboUnitTest" + "BUILD FAILED in 4m 8s\n")

    def test_a_test_task_failed_only_by_a_429_download_is_infra(self):
        r = self.mod()
        self.assertEqual(r.classify(self.LOG702), ("infra", "HTTP 429 from a package server"))
        # GitHub's log view puts a timestamp before every line - the same verdict.
        stamped = "".join("2026-11-23T04:30:41.0472139Z " + ln for ln in self.LOG702.splitlines(True))
        self.assertEqual(r.classify(stamped)[0], "infra")

    def test_a_429_block_never_hides_a_real_failure_beside_it(self):
        r = self.mod()
        real = ("* What went wrong:\nExecution failed for task ':app:testDebugUnitTest'.\n"
                "> Process 'Gradle Test Executor 3' finished with non-zero exit value 137\n\n* Try:\n> x\n")
        self.assertEqual(r.classify(self.LOG702.replace("BUILD FAILED", real + "BUILD FAILED"))[0], "code")
        self.assertEqual(r.classify(self.LOG702 + "There were failing tests. See the report\n")[0], "code")
        self.assertEqual(r.classify(self.LOG702 + "e: file:///a/B.kt:3:1 Unresolved reference\n")[0], "code")
        # a download that is OUR fault (404: wrong coordinates) is never infra
        self.assertEqual(r.classify(self.LOG702.replace("429", "404").replace("Too Many Requests", "Not Found"))[0], "code")
        # a failed task with no Gradle explanation at all stays code
        self.assertEqual(r.classify("> Task :app:testDebugUnitTest FAILED\n" + self.LOG429)[0], "code")

    # 704a: 0288490 ubuntu-latest - Robolectric fetched android-all-instrumented itself, so the 429 became failing tests.
    FAIL429 = ("%s > [%s] > classMethod FAILED\n"
               "    java.lang.AssertionError: Failed to fetch maven artifact org.robolectric:android-all-instrumented:14-x\n\n"
               "        Caused by:\n        java.util.concurrent.ExecutionException: java.io.IOException: Server returned HTTP "
               "response code: 429 for URL: https://repo1.maven.org/maven2/org/robolectric/x.jar\n\n")
    TESTS_BLOCK = ("* What went wrong:\nExecution failed for task ':app:testDebugUnitTest'.\n> There were failing tests. "
                   "See the report at: file:///x/index.html\n\n* Try:\n> Run with --scan\n\n")

    def log704(self, fails, total=None):
        body = "".join(self.FAIL429 % (c, n) for c, n in fails)
        n = len(fails) if total is None else total
        return ("> Task :app:testDebugUnitTest\n\n" + body + "1783 tests completed, %d failed\n\n" % n
                + "> Task :app:testDebugUnitTest FAILED\n\nFAILURE: Build failed with an exception.\n\n" + self.TESTS_BLOCK
                + "BUILD FAILED in 5m\n")

    def test_failing_tests_that_only_hit_a_robolectric_429_are_infra(self):
        r = self.mod()
        fails = [("AchFirstRowRoboTest", "CLASSIC n=1"), ("WindowWordsSurvey682Test", "TV x1.3")]
        self.assertEqual(r.classify(self.log704(fails)), ("infra", "HTTP 429 from a package server"))
        stamped = "".join("2026-11-23T06:33:43.7650372Z " + ln for ln in self.log704(fails).splitlines(True))
        self.assertEqual(r.classify(stamped)[0], "infra")
        # counted over the whole stream: a tail that lost the early stack traces still gets the whole-run verdict
        whole = r.TestFailures.of(self.log704(fails * 50, 100))
        self.assertEqual((whole.headers, whole.infra, whole.reported), (100, 100, 100))
        self.assertEqual(r.classify(self.log704(fails * 50, 100)[-400:], whole)[0], "infra")

    def test_one_real_test_failure_among_429s_stays_code(self):
        r = self.mod()
        fails = [("AchFirstRowRoboTest", "CLASSIC n=1")]
        real = ("HomeEditFullText703aTest > widgetNamesWhole FAILED\n    java.lang.AssertionError: expected:<4> but was:<3>\n"
                "        at org.junit.Assert.fail(Assert.java:89)\n\n")
        log = self.log704(fails, 2).replace("1783 tests", real + "1783 tests")
        self.assertEqual(r.classify(log)[0], "code")
        # more failures reported than printed (a failure we cannot see) -> code
        self.assertEqual(r.classify(self.log704(fails, 3))[0], "code")
        # a 404 (our wrong coordinates) is never infra
        self.assertEqual(r.classify(self.log704(fails).replace("code: 429", "code: 404"))[0], "code")
        # a compile error beside 429 test failures -> code
        self.assertEqual(r.classify(self.log704(fails) + "e: file:///a/B.kt:3:1 Unresolved reference\n")[0], "code")
        # the whole-stream count wins over a tail that only shows 429s
        mixed = r.TestFailures.of(log)
        self.assertEqual(r.classify(self.log704(fails), mixed)[0], "code")

    def test_run_once_counts_test_failures_while_streaming(self):
        r = self.mod()
        import io, contextlib
        log = self.log704([("A", "1"), ("B", "2")])
        with contextlib.redirect_stdout(io.StringIO()):
            rc, tail, tests = r.run_once([sys.executable, "-c", "import sys; sys.stdout.write(%r); sys.exit(1)" % log], 5)
        self.assertEqual((rc, tests.headers, tests.infra, tests.reported), (1, 2, 2, 2))
        self.assertEqual(r.classify(tail, tests)[0], "infra")

    def test_retries_only_infra_and_keeps_the_exit_code(self):
        r = self.mod()
        runs, slept = [], []
        def runner(results):
            it = iter(results)
            def f(cmd, keep):
                runs.append(cmd); return next(it)
            return f
        import io, contextlib
        with contextlib.redirect_stdout(io.StringIO()) as out:
            self.assertEqual(r.main(["--wait", "5", "--", "gradle"], runner([(1, self.LOG429), (0, "")]), slept.append), 0)
        self.assertEqual(len(runs), 2); self.assertEqual(slept, [5.0]); self.assertIn("::warning title=Retrying", out.getvalue())
        runs.clear(); slept.clear()
        with contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(r.main(["--", "gradle"], runner([(1, "There were failing tests\n" + self.LOG429)]), slept.append), 1)
        self.assertEqual((len(runs), slept), (1, []))                     # a real failure: one run, no retry
        runs.clear()
        with contextlib.redirect_stdout(io.StringIO()) as out:
            self.assertEqual(r.main(["--attempts", "2", "--wait", "1", "--", "g"], runner([(1, self.LOG429)] * 2), slept.append), 1)
        self.assertEqual(len(runs), 2); self.assertIn("::error title=Package servers still failing", out.getvalue())

    def test_the_verify_workflow_uses_it_inside_the_watchdog(self):
        with open(os.path.join(HERE, "..", "..", "..", ".github", "workflows", "verify-update-310.yml")) as fh:
            wf = fh.read()
        self.assertIn("watchdog.py --progress app/build/test-progress.log --min-avail-mb 1500 --limit-min 45 -- "
                      "python3 tools/ci/retry_infra.py -- bash ./gradlew", wf)
        self.assertIn("python3 tools/ci/retry_infra.py -- bash ./gradlew --no-daemon --stacktrace -PvoltcapCiWithoutDiscord=true "
                      ":app:assembleDebug", wf)


class TestUniformAudit673(unittest.TestCase):
    """673g (owner brief 15 Nov): the uniform-button audit finds uneven key groups, three dots, a status line drawn as a key."""
    def test_the_disc_station_keys_before_the_uniform_system(self):
        import geomcheck
        with open(os.path.join(FIX, "uniform_discs_more_before_673.json"), encoding="utf-8") as fh: d = json.load(fh)
        r = " | ".join(geomcheck.uniform_audit(d["windows"]))
        self.assertIn("three dots as a key", r); self.assertIn("of different sizes", r); self.assertIn("a status line drawn as a key", r)

    def test_a_uniform_row_and_column_pass(self):
        import geomcheck
        key = lambda l, x, y, w=120, h=40: {"label": l, "kind": "control", "full": [x, y, w, h], "shown": [x, y, w, h]}
        row = [key("Play", 10, 300), key("Details", 140, 300), key("Options", 270, 300), key("More", 400, 300)]
        col = [key("Play", 10, 10, 200), key("Details", 10, 56, 200), key("Options", 10, 102, 200)]
        self.assertEqual(geomcheck.uniform_audit([{"nodes": row}]), [])
        self.assertEqual(geomcheck.uniform_audit([{"nodes": col}]), [])
        bad = [key("Play", 10, 300, 90), key("More", 110, 300), key("Details", 240, 300)]
        r = " | ".join(geomcheck.uniform_audit([{"nodes": bad}]))
        self.assertIn("different sizes", r); self.assertIn("MORE not the last", r)
        # the action "Save sync" is a key, its status line "Save sync is not set up" is not
        self.assertEqual(geomcheck.uniform_audit([{"nodes": [key("Save sync", 10, 300), key("Play", 140, 300)]}]), [])
        self.assertIn("status line", " ".join(geomcheck.uniform_audit([{"nodes": [key("Save sync is not set up", 10, 300), key("Play", 140, 300)]}])))

class TestGlyphCandidatesCallers675i(unittest.TestCase):
    """675i: popclip.py unpacked glyphcheck.candidates() into three names after 675e made it return four (the key box) -
    every popup grade with a glyph crashed (emulator run 43809583379). Every caller must unpack what candidates() returns."""
    def test_every_caller_unpacks_four(self):
        import ast
        tools = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools")
        for name in ("popclip.py", "glyphcheck.py"):
            tree = ast.parse(open(os.path.join(tools, name), encoding="utf-8").read())
            for node in ast.walk(tree):
                if isinstance(node, ast.For) and isinstance(node.iter, ast.Call):
                    f = node.iter.func
                    called = (getattr(f, "attr", None) or getattr(f, "id", None))
                    if called == "enumerate" and node.iter.args and isinstance(node.iter.args[0], ast.Call):
                        inner = node.iter.args[0].func
                        if (getattr(inner, "attr", None) or getattr(inner, "id", None)) == "candidates":
                            tgt = node.target.elts[1]
                            self.assertEqual(len(tgt.elts), 4, f"{name}:{node.lineno}")
                    elif called == "candidates":
                        self.assertIsInstance(node.target, ast.Tuple, f"{name}:{node.lineno}")
                        self.assertEqual(len(node.target.elts), 4, f"{name}:{node.lineno}")


class TestCubeCategoryHome675r(unittest.TestCase):
    """675r: Cube's x1.3 home on the RP Nova is its category cube (A = Open, no game drawn); the gate read the A that opens the
    games as "first A opened nothing". popclip.sh enters the games first - only on that screen (hasRow false + an Open key)."""
    def test_popclip_enters_cubes_games_only_on_the_category_cube(self):
        sh = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "device", "popclip.sh"), encoding="utf-8").read()
        i = sh.index("if [ $lay = CUBE ]")
        block = sh[i:i + 700]
        self.assertIn('"hasRow":false', block)
        self.assertIn('"label":"Open"', block)
        self.assertIn("k BUTTON_A", block)
        self.assertIn(">> $OUT/log.txt", block)
        self.assertLess(i, sh.index('shot ${n}_home'))


class TestBadgeCheck676a(unittest.TestCase):
    """676a (QA rule R27): badgecheck.py fails badges of one tile closer than 6 dp or cut by their tile, from real bounds."""
    def _run(self, windows, density=2.0):
        import tempfile, subprocess, json as _j
        d = tempfile.mkdtemp()
        f = os.path.join(d, "x_home.json")
        _j.dump({"screen": [1280, 960], "density": density, "windows": windows}, open(f, "w"))
        tool = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools", "badgecheck.py")
        return subprocess.run([sys.executable, "-I", tool, f], capture_output=True, text=True)

    def _win(self, badges, tiles=None):
        return [{"nodes": [], "badges": badges, "badgeTiles": tiles or [{"lane": "a", "full": [100, 100, 200, 260], "shown": [100, 100, 200, 260]}]}]

    def test_overlap_fails(self):
        # the Nova's Cube card before the lane: the PS2 wordmark pill and "6/10" over each other
        r = self._run(self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [106, 106, 152, 26], "shown": [106, 106, 152, 26], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [216, 110, 74, 22], "shown": [216, 110, 74, 22], "placed": True}]))
        self.assertEqual(r.returncode, 1, r.stdout)
        self.assertIn("overlap", r.stdout)

    def test_too_close_fails_and_clear_passes(self):
        close = self._run(self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [106, 106, 100, 26], "shown": [106, 106, 100, 26], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [216, 106, 74, 22], "shown": [216, 106, 74, 22], "placed": True}]))
        self.assertEqual(close.returncode, 1, close.stdout)  # 10 px = 5 dp
        ok = self._run(self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [106, 106, 152, 26], "shown": [106, 106, 152, 26], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [216, 144, 74, 22], "shown": [216, 144, 74, 22], "placed": True}]))
        self.assertEqual(ok.returncode, 0, ok.stdout)  # stacked 12 px = 6 dp under it

    def test_a_scaled_tile_is_not_a_cut(self):
        # Pocket ribbon x1.3: an unfocused tile drawn at 0.81 - both sides shrink alike; the gap is measured at that scale
        r = self._run(self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [106, 106, 227, 45], "shown": [106, 106, 184, 36], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [216, 160, 101, 86], "shown": [216, 160, 82, 70], "placed": True}]))
        self.assertEqual(r.returncode, 0, r.stdout)

    def test_a_lifted_scaled_tile_rounding_is_not_a_cut_d418(self):
        # 795 (D418, KONKR Twin icons): 34x19 drawn at 0.894 showed as 30x16 (each side rounded down) - not a cut; a real one-side
        # trim still is
        tiles = [{"lane": "a", "full": [848, 268, 83, 83], "shown": [848, 268, 74, 74]}]
        ok = self._run(self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [853, 273, 34, 19], "shown": [853, 273, 30, 16], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [853, 300, 60, 14], "shown": [853, 300, 53, 12], "placed": True}], tiles), density=1.5)
        self.assertNotIn("cut", ok.stdout)
        cut = self._run(self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [853, 273, 34, 19], "shown": [853, 273, 30, 9], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [853, 300, 60, 14], "shown": [853, 300, 53, 12], "placed": True}], tiles), density=1.5)
        self.assertIn("CONSOLE cut", cut.stdout)

    def test_a_badge_over_the_name_fails(self):
        # 676z, Nova x1.3 Tiles: the console pill (bottom right) over the end of a coverless tile's name
        name = {"text": "Colossus", "full": [110, 300, 150, 40], "shown": [110, 300, 150, 40], "placed": True}
        win = self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [190, 310, 104, 30], "shown": [190, 310, 104, 30], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [216, 106, 74, 22], "shown": [216, 106, 74, 22], "placed": True}])
        win[0]["texts"] = [name]
        r = self._run(win)
        self.assertEqual(r.returncode, 1, r.stdout)
        self.assertIn("covers text", r.stdout)
        win[0]["texts"] = [dict(name, full=[110, 260, 150, 40], shown=[110, 260, 150, 40])]  # the name above the pill
        self.assertEqual(self._run(win).returncode, 0)

    def test_cut_badge_fails(self):
        r = self._run(self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [106, 106, 152, 26], "shown": [106, 106, 120, 26], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [216, 150, 74, 22], "shown": [216, 150, 74, 22], "placed": True}]))
        self.assertEqual(r.returncode, 1, r.stdout)
        self.assertIn("cut", r.stdout)

    def test_text_cut_inside_a_pill_fails(self):
        w = self._win([
            {"kind": "CONSOLE", "lane": "a", "full": [106, 106, 152, 26], "shown": [106, 106, 152, 26], "placed": True},
            {"kind": "PROGRESS", "lane": "a", "full": [106, 150, 180, 40], "shown": [106, 150, 180, 40], "placed": True}])
        w[0]["texts"] = [{"text": "6/10 \u00b7 60%", "full": [200, 155, 80, 30], "lines": 1, "ovH": True, "ovW": False, "ellipsis": False,
                          "needW": 92, "boxW": 80, "textH": 30, "boxH": 30}]
        r = self._run(w)
        self.assertEqual(r.returncode, 1, r.stdout)
        self.assertIn("text cut", r.stdout)
        # a 1 px rounding flagged by the layout (the Nova's whole "6/10") is not a cut
        w[0]["texts"] = [{"text": "6/10", "full": [200, 155, 40, 30], "lines": 1, "ovH": False, "ovW": True, "ellipsis": False,
                          "needW": 41, "boxW": 40, "textH": 31, "boxH": 30}]
        self.assertEqual(self._run(w).returncode, 0)
        # a text the lane left out (not placed) is not drawn: never a cut
        w[0]["texts"] = [{"text": "6/10", "full": [200, 155, 40, 30], "lines": 1, "ovH": False, "ovW": True, "ellipsis": False,
                          "needW": 60, "boxW": 40, "textH": 30, "boxH": 30, "placed": False}]
        self.assertEqual(self._run(w).returncode, 0)
        # an old dump with only the flags can't tell: INFRA, never PASS
        w[0]["texts"] = [{"text": "6/10", "full": [200, 155, 40, 30], "lines": 1, "ovH": True, "ovW": False, "ellipsis": False}]
        self.assertEqual(self._run(w).returncode, 2)

    def test_old_build_is_infra_and_one_badge_not_tested(self):
        old = self._run([{"nodes": []}])
        self.assertEqual(old.returncode, 2, old.stdout)
        one = self._run(self._win([{"kind": "CONSOLE", "lane": "a", "full": [106, 106, 152, 26], "shown": [106, 106, 152, 26], "placed": True}]))
        self.assertEqual(one.returncode, 3, one.stdout)


class TestBadgeCheckCarousel680b(unittest.TestCase):
    """680b (D357): a tile a carousel scrolled partly off the screen and cover-flow covers stacked behind the focused one are
    not badge faults (the same findings on every run since 677c); real collisions on those tiles / the front tile still FAIL."""
    _run = TestBadgeCheck676a._run

    def _half_off(self, progress_full):
        # Tiles row: the last tile scrolled half off the right edge (screen 1280 wide) - tile and badges trimmed by the row
        return [{"nodes": [], "badgeTiles": [{"lane": "a", "full": [1180, 100, 200, 260], "shown": [1180, 100, 100, 260]}],
                 "badges": [
                     {"kind": "CONSOLE", "lane": "a", "full": [1186, 106, 152, 26], "shown": [1186, 106, 94, 26], "placed": True},
                     {"kind": "PROGRESS", "lane": "a", "full": progress_full, "shown": [1186, progress_full[1], 94, 22], "placed": True}]}]

    def test_a_tile_scrolled_half_off_is_not_a_cut(self):
        r = self._run(self._half_off([1186, 150, 74, 22]))
        self.assertEqual(r.returncode, 0, r.stdout)

    def test_a_real_collision_on_a_half_off_tile_still_fails(self):
        r = self._run(self._half_off([1186, 120, 74, 22]))
        self.assertEqual(r.returncode, 1, r.stdout)
        self.assertIn("overlap", r.stdout)

    def test_a_badge_cut_inside_its_whole_tile_still_fails(self):
        # the tile is whole; only the badge is trimmed - a real cut
        w = [{"nodes": [], "badgeTiles": [{"lane": "a", "full": [100, 100, 200, 260], "shown": [100, 100, 200, 260]}],
              "badges": [{"kind": "CONSOLE", "lane": "a", "full": [106, 106, 152, 26], "shown": [106, 106, 120, 26], "placed": True},
                         {"kind": "PROGRESS", "lane": "a", "full": [216, 150, 74, 22], "shown": [216, 150, 74, 22], "placed": True}]}]
        self.assertEqual(self._run(w).returncode, 1)

    def _flow(self, front_progress):
        # Cube cover flow x1.0: the focused cover (f) drawn over the side cover (s) stacked behind it
        return [{"nodes": [], "badgeTiles": [
                    {"lane": "s", "full": [300, 140, 300, 440], "shown": [300, 140, 300, 440]},
                    {"lane": "f", "full": [440, 100, 400, 520], "shown": [440, 100, 400, 520]}],
                 "badges": [
                     {"kind": "CONSOLE", "lane": "s", "full": [306, 146, 152, 26], "shown": [306, 146, 152, 26], "placed": True},
                     {"kind": "PROGRESS", "lane": "s", "full": [400, 150, 74, 22], "shown": [400, 150, 74, 22], "placed": True},
                     {"kind": "CONSOLE", "lane": "f", "full": [446, 106, 152, 26], "shown": [446, 106, 152, 26], "placed": True},
                     {"kind": "PROGRESS", "lane": "f", "full": front_progress, "shown": front_progress, "placed": True}],
                 "texts": [{"text": "Focused game", "full": [450, 140, 300, 30], "shown": [450, 140, 300, 30], "placed": True}]}]

    def test_a_cover_stacked_behind_is_not_graded(self):
        r = self._run(self._flow([760, 106, 74, 22]))
        self.assertEqual(r.returncode, 0, r.stdout)  # the front cover PASS; the side cover's overlapping pair is not graded

    def test_the_front_cover_still_fails_a_real_collision(self):
        r = self._run(self._flow([560, 110, 74, 22]))
        self.assertEqual(r.returncode, 1, r.stdout)
        self.assertIn("f", r.stdout)

    def test_only_stacked_covers_is_not_a_pass(self):
        w = self._flow([760, 106, 74, 22])
        w[0]["badges"] = [b for b in w[0]["badges"] if b["lane"] == "s"]
        self.assertEqual(self._run(w).returncode, 3)


class TestHarnessNeverReachesTheOwnersApp676d(unittest.TestCase):
    """676d (D334): QA scripts must never navigate into the owner's Voltcap - target confirmed, the QA app kept in front by
    the launch-block file (QaVariant.harnessActive), a layout switch checked before keys, keys only while the QA app has focus."""
    def _src(self, name):
        return open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "device", name), encoding="utf-8").read()

    def test_popclip_confirms_target_and_blocks_before_any_key(self):
        sh = self._src("popclip.sh")
        first_key = sh.index("k BUTTON_B 1.5")
        self.assertLess(sh.index("pm path $P"), first_key)
        self.assertLess(sh.index("touch $F/qa_nolaunch"), first_key)
        self.assertIn("target: serial=", sh)
        # keys only through k(), which checks the focus first
        self.assertIn("k() { fg; input keyevent", sh)
        self.assertNotIn("\ninput keyevent", sh)

    def test_popclip_checks_the_layout_switch_took(self):
        sh = self._src("popclip.sh")
        i = sh.index('A --es voltcap_test_layout $lay; sleep 3.5')
        block = sh[i:i + 1500]
        self.assertIn('"homeLayout"', block)
        self.assertIn("no key pressed (NOT TESTED)", block)
        self.assertIn("continue", block)

    def test_navbar_script_guards_keys_and_never_swipes_home_by_default(self):
        sh = self._src("navbar676.sh")
        self.assertIn("k() { fgq; input keyevent", sh)
        # (676n: the guard reads the focused resumed activity - the first mCurrentFocus line can be another display's window.)
        g = sh[sh.index("fgq() {"):sh.index("k() { fgq")]
        self.assertIn('grep -m1 "ResumedActivity: "', g)
        self.assertIn('*" $PKG/"*', g)
        self.assertIn("exit 2", g)
        self.assertLess(sh.index("touch /sdcard/Android/data/$PKG/files/qa_nolaunch"), sh.index("k BUTTON_A"))
        self.assertIn('[ "$SWIPE" = 1 ]', sh)
        self.assertIn("packageName=com.shelf.launcher$", sh)


class TestGlyphsUnderFocusedWindow676s(unittest.TestCase):
    """676s: a glyph of an unfocused window under the focused one is not measured, whatever order the dump lists them in."""
    def test_focused_window_listed_first_still_covers(self):
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import glyphcheck
        pop = {"at": [0, 0, 1280, 960], "focus": True, "nodes": [{"label": "Play"}], "texts": [], "glyphs": []}
        home = {"at": [0, 0, 1280, 960], "focus": False, "nodes": [{"label": "OPEN"}], "texts": [],
                "glyphs": [{"text": "A", "shown": [95, 887, 22, 22], "placed": True, "key": [81, 873, 48, 48]}]}
        self.assertEqual(glyphcheck.candidates({"windows": [pop, home]}), [])
        self.assertEqual(glyphcheck.candidates({"windows": [home, pop]}), [])
        self.assertEqual(len(glyphcheck.candidates({"windows": [dict(home, focus=True)]})), 1)


class TestStatusCheck677d(unittest.TestCase):
    """677d: status-bar texts never squeezed / cut / over each other; one profile picture per screen."""
    def _run(self, win):
        import tempfile, subprocess, json as _j
        d = tempfile.mkdtemp(); f = os.path.join(d, "x_home.json")
        _j.dump({"screen": [1280, 960], "density": 2.0, "windows": [dict(win, focus=True)]}, open(f, "w"))
        tool = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools", "statuscheck.py")
        return subprocess.run([sys.executable, "-I", tool, f], capture_output=True, text=True)

    def test_squashed_points_fail_whole_pass(self):
        bar = {"full": [900, 10, 370, 50], "shown": [900, 10, 370, 50]}
        pts = {"text": "123456", "full": [1100, 20, 40, 30], "shown": [1100, 20, 40, 30], "needW": 70, "boxW": 40, "textH": 30, "boxH": 30, "placed": True}
        r = self._run({"statusBars": [bar], "avatars": [], "texts": [pts]})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("squeezed", r.stdout)
        ok = dict(pts, full=[1100, 20, 70, 30], shown=[1100, 20, 70, 30], boxW=70)
        self.assertEqual(self._run({"statusBars": [bar], "avatars": [], "texts": [ok]}).returncode, 0)

    def test_uniformly_scaled_cluster_is_not_cut_d438(self):
        # 797 (D438, KONKR Bubbles crowded x1.3): the D409 last-resort scale drew the cluster 0.87x both ways - whole, not "cut";
        # a cluster trimmed on one side still is
        ok = self._run({"statusBars": [{"full": [693, 10, 282, 38], "shown": [693, 10, 246, 33]}], "avatars": [], "texts": []})
        self.assertNotIn("cluster cut", ok.stdout)
        cut = self._run({"statusBars": [{"full": [693, 10, 282, 38], "shown": [693, 10, 246, 38]}], "avatars": [], "texts": []})
        self.assertIn("cluster cut", cut.stdout)

    def test_points_on_two_lines_and_initial_squeezed_away_fail(self):
        bar = {"full": [41, 17, 1204, 141], "shown": [41, 17, 1204, 141]}
        pts = {"text": "12345678", "full": [1095, 26, 138, 120], "shown": [1095, 26, 138, 120], "lines": 2, "textH": 120, "boxH": 120, "placed": True}
        ini = {"text": "P", "full": [1233, 62, 0, 48], "shown": [0, 0, 0, 0], "needW": 26, "boxW": 0, "lines": 1, "placed": True}
        r = self._run({"statusBars": [bar], "avatars": [], "texts": [pts, ini]})
        self.assertEqual(r.returncode, 1, r.stdout)
        self.assertIn("broken onto 2 lines", r.stdout); self.assertIn("squeezed to nothing", r.stdout)

    def test_duplicate_avatar_fails(self):
        a1 = {"where": "bar", "full": [1200, 10, 50, 50], "shown": [1200, 10, 50, 50]}
        a2 = {"where": "console", "full": [20, 20, 68, 68], "shown": [20, 20, 68, 68]}
        r = self._run({"statusBars": [], "avatars": [a1, a2], "texts": []})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("2 pictures", r.stdout)
        self.assertEqual(self._run({"statusBars": [], "avatars": [a1], "texts": []}).returncode, 0)

    def test_old_build_is_infra(self):
        self.assertEqual(self._run({"avatars": [], "texts": []}).returncode, 2)

    def test_unplaced_probes_ignored(self):
        """677h (RP Classic c677an): StatusFit's unplaced probe levels are neither a duplicate picture nor a cut cluster."""
        bar = {"full": [900, 10, 370, 50], "shown": [900, 10, 370, 50], "placed": True}
        probe = {"full": [800, 10, 470, 50], "shown": [900, 10, 370, 50], "placed": False}
        a1 = {"where": "bar", "full": [1200, 10, 50, 50], "shown": [1200, 10, 50, 50], "placed": True}
        a2 = dict(a1, full=[1150, 10, 50, 50], shown=[1150, 10, 50, 50], placed=False)
        r = self._run({"statusBars": [bar, probe], "avatars": [a1, a2], "texts": []})
        self.assertEqual(r.returncode, 0, r.stdout)
        r = self._run({"statusBars": [bar, dict(probe, placed=True)], "avatars": [a1, dict(a2, placed=True)], "texts": []})
        self.assertEqual(r.returncode, 1, r.stdout)


class TestStatusCheck810(unittest.TestCase):
    """810 (D472 / D411 / D474): texts count by where they are SHOWN - a hidden tab word laid out under the clock is not the
    cluster's; Night's decorative watermark under the picture is never a collision. Both FAILed on 808."""
    def _run(self, win):
        import tempfile, subprocess, json as _j
        d = tempfile.mkdtemp(); f = os.path.join(d, "x_home.json")
        _j.dump({"screen": [1280, 960], "density": 2.0, "windows": [dict(win, focus=True)]}, open(f, "w"))
        tool = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools", "statuscheck.py")
        return subprocess.run([sys.executable, "-I", tool, f], capture_output=True, text=True)

    bar = {"full": [900, 10, 370, 50], "shown": [900, 10, 370, 50]}
    clock = {"text": "11:26 AM", "full": [920, 20, 120, 30], "shown": [920, 20, 120, 30], "needW": 118, "boxW": 120, "textH": 30, "boxH": 30, "placed": True}

    def test_hidden_tab_word_under_the_clock_is_not_counted_d472(self):
        hidden = {"text": "Continue playing", "full": [930, 22, 200, 30], "shown": [0, 0, 0, 0], "needW": 200, "boxW": 200,
                  "textH": 30, "boxH": 30, "placed": True, "lines": 1}
        r = self._run({"statusBars": [self.bar], "avatars": [], "texts": [self.clock, hidden]})
        self.assertEqual(r.returncode, 0, r.stdout)
        # the same word really drawn there is still over the clock
        drawn = dict(hidden, shown=[930, 22, 200, 30])
        r = self._run({"statusBars": [self.bar], "avatars": [], "texts": [self.clock, drawn]})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("over", r.stdout)

    def test_squeezed_to_nothing_still_fails(self):
        ini = {"text": "P", "full": [1233, 20, 0, 30], "shown": [0, 0, 0, 0], "needW": 26, "boxW": 0, "lines": 1, "placed": True}
        r = self._run({"statusBars": [self.bar], "avatars": [], "texts": [ini]})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("squeezed to nothing", r.stdout)

    def test_night_watermark_under_the_picture_d411(self):
        mark = {"text": "ALL", "full": [0, 0, 1100, 260], "shown": [0, 0, 1100, 260], "placed": True}
        pic = {"where": "bar", "full": [1210, 15, 50, 50], "shown": [1210, 15, 50, 50]}
        big = {"full": [700, 10, 570, 60], "shown": [700, 10, 570, 60]}
        r = self._run({"statusBars": [big], "avatars": [dict(pic, full=[1040, 15, 50, 50], shown=[1040, 15, 50, 50])], "texts": [mark]})
        self.assertEqual(r.returncode, 1, r.stdout)  # an ordinary text there is a collision
        r = self._run({"statusBars": [big], "avatars": [dict(pic, full=[1040, 15, 50, 50], shown=[1040, 15, 50, 50])], "texts": [dict(mark, decor=True)]})
        self.assertEqual(r.returncode, 0, r.stdout)


class TestClashCheck810(unittest.TestCase):
    """810 (D474): clashcheck.py - a control under the status cluster (D457 / D458 / D459 / D462), the same words shown twice side by
    side (D463), a control narrower than its label (D461 / D466), a short label or a tiny box sliding (D465 / D466 / D470 / D471)."""
    def _run(self, win, density=2.0):
        import tempfile, subprocess, json as _j
        d = tempfile.mkdtemp(); f = os.path.join(d, "x_home.json")
        _j.dump({"screen": [1280, 960], "density": density, "windows": [dict(win, focus=True)]}, open(f, "w"))
        tool = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools", "clashcheck.py")
        return subprocess.run([sys.executable, "-I", tool, f], capture_output=True, text=True)

    bar = {"full": [900, 10, 370, 50], "shown": [900, 10, 370, 50]}

    def test_control_under_the_status_fails_d457(self):
        icon = {"label": "Settings", "kind": "control", "full": [860, 15, 48, 48], "shown": [860, 15, 48, 48], "paged": False}
        r = self._run({"statusBars": [self.bar], "nodes": [icon], "texts": []})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("under the status", r.stdout)
        clear = dict(icon, full=[800, 15, 48, 48], shown=[800, 15, 48, 48])
        self.assertEqual(self._run({"statusBars": [self.bar], "nodes": [clear], "texts": []}).returncode, 0)
        # the cluster's own search / bell are inside it - not a clash
        own = dict(icon, label="Search", full=[1100, 20, 40, 40], shown=[1100, 20, 40, 40])
        self.assertEqual(self._run({"statusBars": [self.bar], "nodes": [own], "texts": []}).returncode, 0)

    def test_same_name_twice_side_by_side_fails_d463(self):
        # (the 808 Hub dump: the no-art tile's plate and the caption over it)
        plate = {"text": "Shadow Of The Colossus", "full": [51, 387, 158, 87], "shown": [51, 387, 158, 87], "placed": True, "plate": True}
        caption = {"text": "Shadow Of The Colossus", "full": [54, 445, 152, 49], "shown": [54, 445, 152, 49], "placed": True}
        r = self._run({"statusBars": [], "nodes": [], "texts": [plate, caption]})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("twice", r.stdout)
        # a caption under the tile, the layout's title area, two names without a plate: by design
        under = dict(caption, full=[54, 490, 152, 30], shown=[54, 490, 152, 30])
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [plate, under]}).returncode, 0)
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [plate, dict(caption, title=True)]}).returncode, 0)
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [dict(plate, plate=False), caption]}).returncode, 0)

    def test_same_label_twice_on_one_line_fails_d478(self):
        # (the 810 RP Classic Resume x1.3 dump: the layout's own title and the floating part, 'Game Boy' over 'Game Boy')
        a = {"text": "Game Boy", "full": [361, 96, 223, 58], "shown": [361, 96, 223, 58], "placed": True}
        b = {"text": "Game Boy", "full": [508, 107, 223, 58], "shown": [508, 107, 223, 58], "placed": True}
        r = self._run({"statusBars": [], "nodes": [], "texts": [a, b]})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("twice on one line", r.stdout)
        # touching ('All gamesAll games')
        c = dict(a, text="All games", full=[182, 28, 116, 32], shown=[182, 28, 116, 32])
        d = dict(c, full=[300, 28, 116, 32], shown=[300, 28, 116, 32])
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [c, d]}).returncode, 1)
        # far apart on the line, or on different lines: not this rule
        far = dict(c, full=[600, 28, 116, 32], shown=[600, 28, 116, 32])
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [c, far]}).returncode, 0)
        below = dict(c, full=[182, 90, 116, 32], shown=[182, 90, 116, 32])
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [c, below]}).returncode, 0)

    def test_fanned_card_under_the_lit_one_passes_d479(self):
        # (the 810 KONKR Cards dump: 'No. 19 / 32' cut by its own card, under the lit card's 'PlayStation 2')
        under = {"text": "No. 19 / 32", "full": [322, 376, 71, 15], "shown": [322, 372, 44, 13], "placed": True}
        lit = {"text": "PlayStation 2", "full": [353, 368, 89, 18], "shown": [353, 368, 88, 17], "placed": True, "lit": True}
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [under, lit]}).returncode, 0)
        # the same overlap with neither cut nor lit is still a clash
        whole = dict(under, shown=[322, 372, 71, 15])
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [whole, dict(lit, lit=False)]}).returncode, 1)

    def test_the_810_resume_dump_fails_d478(self):
        base = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..", "docs", "qa-evidence", "hw-20261202-14897f7")
        if not os.path.isdir(base):
            self.skipTest("810 evidence not in this checkout")
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import clashcheck
        rs = clashcheck.check_dump(os.path.join(base, "s2rpc12/s2rpc12_all1_RESUME_on_x13.json"))
        self.assertTrue([r for r in rs if r.status == "FAIL" and "no duplicate" in r.name], [(r.name, r.reason) for r in rs])

    def test_the_808_dumps_fail_where_the_owner_saw_it(self):
        """The real 808 hardware dumps (QA build qa-808-8baf13a): D459 / D462 / D463 / D465 / D466 / D468 / D470 / D471 FAIL."""
        base = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..", "docs", "qa-evidence", "hw-20261202-8baf13a")
        if not os.path.isdir(base):
            self.skipTest("808 evidence not in this checkout")
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import clashcheck
        def fails(name, part):
            rs = clashcheck.check_dump(os.path.join(base, name))
            return [r.reason for r in rs if r.status == "FAIL" and part in r.name]
        self.assertTrue(fails("s1konkr11/s1konkr11_all2_COVERDETAILS_on_x13.json", "texts apart"))  # D459
        self.assertTrue(fails("s2rpc11/s2rpc11_core2_LIVE_on_x13c.json", "texts apart"))  # D462 '+3' over 'Game Boy'
        for f in ("s1konkr11/s1konkr11_all1_HUB_on_x10.json", "s1konkr11/s1konkr11_all1_LIVE_on_x10.json",
                  "s1konkr11/s1konkr11_all1_TWIN_SHOWCASE_on_x13.json", "s1konkr11/s1konkr11_all1_CHAN_on_x13c.json"):
            self.assertTrue(fails(f, "duplicate"), f)  # D463
        self.assertTrue(fails("s1konkr11/s1konkr11_all2_POCKET_RIBBON_on_x13.json", "tiny slide"))  # D465
        self.assertTrue(fails("s1konkr11/s1konkr11_all2_POCKET_on_x13.json", "tiny slide"))  # D466
        self.assertTrue(fails("s1konkr11/s1konkr11_core2_CIRCUIT_on_x13c.json", "tiny slide"))  # D468
        self.assertTrue(fails("s2rpc11/s2rpc11_core_NIGHT_on_x13c.json", "tiny slide"))  # D470
        self.assertTrue(fails("s1konkr11/s1konkr11_all1_TIMELINE_on_x13c.json", "tiny slide"))  # D471

    def test_collapsed_control_fails_d461(self):
        pill = {"label": "Play", "kind": "control", "full": [500, 500, 20, 40], "shown": [500, 500, 20, 40]}
        word = {"text": "PLAY", "full": [502, 510, 16, 20], "shown": [502, 510, 16, 20], "needW": 60, "boxW": 16, "placed": True, "slides": True}
        r = self._run({"statusBars": [], "nodes": [pill], "texts": [word]})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("collapsed", r.stdout)
        ok = (dict(pill, full=[500, 500, 90, 40], shown=[500, 500, 90, 40]), dict(word, boxW=60, full=[515, 510, 60, 20], shown=[515, 510, 60, 20], slides=False))
        self.assertEqual(self._run({"statusBars": [], "nodes": [ok[0]], "texts": [ok[1]]}).returncode, 0)

    def test_short_label_or_tiny_box_sliding_fails_d465(self):
        clock = {"text": "11:31", "full": [10, 10, 77, 30], "shown": [10, 10, 77, 30], "needW": 97, "boxW": 77, "placed": True, "slides": True}
        r = self._run({"statusBars": [], "nodes": [], "texts": [clock]})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("slides", r.stdout)
        long_ok = {"text": "Castlevania: Symphony of the Night", "full": [10, 10, 300, 30], "shown": [10, 10, 300, 30], "needW": 420, "boxW": 300, "placed": True, "slides": True}
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [long_ok]}).returncode, 0)
        tiny = dict(long_ok, text="Shadow Of The Colossus  ·  Never played", boxW=73, needW=396, full=[10, 10, 73, 30], shown=[10, 10, 73, 30])
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [tiny]}).returncode, 1)
        # a no-art plate is homecut's (D445 rule), decoration never counts
        self.assertEqual(self._run({"statusBars": [], "nodes": [], "texts": [dict(clock, plate=True)]}).returncode, 0)

    def test_no_dump_keys_is_infra(self):
        self.assertEqual(self._run({"texts": []}).returncode, 2)


class TestAvatarPlace681e(unittest.TestCase):
    """681e (owner v0.6.74 item 6): the profile picture in its corner (the bar's inside the status bar), on the screen, never
    under a text; its own initial is part of it."""
    def _run(self, win):
        import tempfile, subprocess, json as _j
        d = tempfile.mkdtemp(); f = os.path.join(d, "x_home.json")
        _j.dump({"screen": [1280, 960], "density": 2.0, "windows": [dict(win, focus=True)]}, open(f, "w"))
        tool = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools", "statuscheck.py")
        return subprocess.run([sys.executable, "-I", tool, f], capture_output=True, text=True)

    bar = {"full": [900, 10, 370, 60], "shown": [900, 10, 370, 60]}
    pic = {"where": "bar", "full": [1210, 15, 50, 50], "shown": [1210, 15, 50, 50]}
    initial = {"text": "P", "full": [1225, 25, 20, 30], "shown": [1225, 25, 20, 30], "placed": True}

    def test_bar_picture_in_the_bar_with_its_initial_passes(self):
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import statuscheck
        res = statuscheck.place_avatars("x", [self.pic], [self.bar], [self.initial], 1280, 960)
        self.assertEqual([r.status for r in res], ["PASS"]); self.assertIn("top-right", res[0].reason)
        r = self._run({"statusBars": [self.bar], "avatars": [self.pic], "texts": [self.initial]})
        self.assertEqual(r.returncode, 0, r.stdout)

    def test_bar_picture_outside_the_bar_fails(self):
        moved = dict(self.pic, full=[20, 880, 50, 50], shown=[20, 880, 50, 50])
        r = self._run({"statusBars": [self.bar], "avatars": [moved], "texts": []})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("outside the status bar", r.stdout)

    def test_text_over_the_picture_fails(self):
        title = {"text": "All games", "full": [10, 20, 300, 60], "shown": [10, 20, 300, 60], "placed": True}
        hub = {"where": "console", "full": [30, 30, 68, 68], "shown": [30, 30, 68, 68]}
        r = self._run({"statusBars": [], "avatars": [hub], "texts": [title]})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("'All games' over it", r.stdout)
        beside = dict(title, full=[110, 30, 200, 40], shown=[110, 30, 200, 40])
        self.assertEqual(self._run({"statusBars": [], "avatars": [hub], "texts": [beside]}).returncode, 0)
        unplaced = dict(title, placed=False)
        self.assertEqual(self._run({"statusBars": [], "avatars": [hub], "texts": [unplaced]}).returncode, 0)

    def test_picture_off_the_screen_fails(self):
        off = {"where": "channel", "full": [1260, 10, 50, 50], "shown": [1260, 10, 50, 50]}
        r = self._run({"statusBars": [], "avatars": [off], "texts": []})
        self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("off the screen", r.stdout)


class TestHomecut676o(unittest.TestCase):
    """676o: home-screen texts cut by their box FAIL (Spotlight OPTIONS / MENU on the RP Nova x1.0); sliding / whole PASS."""
    def _dump(self, texts, focus=True):
        return {"windows": [{"focus": focus, "texts": texts}]}

    def test_cuts_fail_and_whole_or_sliding_pass(self):
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import homecut
        opt = {"text": "OPTIONS", "needW": 127, "boxW": 123, "ovH": True, "placed": True}
        menu = {"text": "MENU", "needW": 84, "boxW": 0, "ovH": True, "placed": True}
        self.assertEqual([c[0] for c in homecut.cut_texts(self._dump([opt, menu]))], ["OPTIONS", "MENU"])
        whole = {"text": "OPEN", "needW": 78, "boxW": 78, "ovH": True, "placed": True}
        slides = dict(opt, scroll=True)
        unplaced = dict(opt, placed=False)
        self.assertEqual(homecut.cut_texts(self._dump([whole, slides, unplaced])), [])
        self.assertIsNone(homecut.cut_texts(self._dump([opt], focus=False)))  # nothing of the focused window: INFRA
        import tempfile, json as _j
        d = tempfile.mkdtemp()
        f = os.path.join(d, "f676x10_SPOT_OWN_home.json"); _j.dump(self._dump([opt]), open(f, "w"))
        self.assertEqual(homecut.layout_of(f), "SPOT_OWN")
        r = homecut.check([f], {})
        self.assertEqual(r[0].status, "FAIL")
        self.assertEqual(homecut.check([f], {"SPOT_OWN": {"OPTIONS": "owner-approved decoration"}})[0].status, "PASS")

    def test_plate_names_and_marked_labels_must_not_slide_d442(self):
        # 800 (D442 - 799 dumps): Twin icons 'Mario Kart 64' on a no-art plate showed 56 of 146 px as a "slide", Green core x1.3
        # 'SELECTED TITLE' 295 of 306 px - homecut passed both. Now a plate name or an app-marked label that slides at rest FAILs;
        # a long name that slides (not a plate) and an unmarked upper-case slide still pass (D444 is the owner's triage).
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import homecut
        plate = {"text": "Mario Kart 64", "needW": 146, "boxW": 146, "shown": [515, 211, 56, 18], "ovW": True, "scroll": True,
                 "plate": True, "placed": True}
        label = {"text": "SELECTED TITLE", "needW": 306, "boxW": 306, "shown": [917, 190, 295, 32], "ovH": True, "scroll": True,
                 "label": True, "placed": True}
        name = dict(plate, plate=False, text="Final Fantasy VII (Disc 1)")
        upper = dict(label, label=False, text="SONIC THE HEDGEHOG")
        whole_plate = dict(plate, shown=[515, 211, 146, 18])
        cut = homecut.cut_texts(self._dump([plate, label, name, upper, whole_plate]))
        self.assertEqual([c[0] for c in cut], ["Mario Kart 64 (no-art name not whole)", "SELECTED TITLE (label slides)"])
        # gave way by design: not graded
        self.assertEqual(homecut.cut_texts(self._dump([dict(plate, giveway=True)])), [])

    def test_selected_plate_needs_an_adjacent_title_area_d445(self):
        # 809 (D445, owner 2 Dec): a SELECTED tile's faded plate passes only when the same name stands whole in a dedicated title area
        # (QaClip "title") within 24 dp of that tile. Unselected plates, titles elsewhere on the screen, plain lines and sliding / cut
        # titles never excuse a faded plate (808's "shown whole anywhere" rule is withdrawn).
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import homecut
        plate = {"text": "Shadow Of The Colossus", "needW": 270, "boxW": 270, "full": [55, 107, 270, 26], "shown": [55, 107, 90, 26],
                 "scroll": True, "plate": True, "placed": True, "lit": True, "tile": "t1"}
        title = {"text": "Shadow Of The Colossus", "needW": 288, "boxW": 288, "full": [186, 151, 288, 32], "shown": [186, 151, 288, 32],
                 "scroll": False, "placed": True, "title": True}
        tiles = [{"lane": "t1", "full": [45, 67, 110, 110], "shown": [45, 67, 110, 110]}]
        def run(*texts, dens=1.5):
            d = self._dump(list(texts)); d["density"] = dens
            for w in d["windows"]: w["badgeTiles"] = tiles
            return homecut.cut_texts(d)
        self.assertEqual(run(plate, title), [])  # Bar: the pill right beside the selected tile
        self.assertEqual(len(run(dict(plate, lit=False), title)), 1)  # not the selected tile
        self.assertEqual(len(run(plate, dict(title, title=False))), 1)  # a plain line (Hero tiles' banner): not a title area
        self.assertEqual(len(run(plate, dict(title, full=[600, 400, 288, 32], shown=[600, 400, 288, 32]))), 1)  # far from the tile
        self.assertEqual(len(run(plate, dict(title, scroll=True, shown=[186, 151, 120, 32]))), 1)  # the title slides
        self.assertEqual(len(run(plate, dict(title, needW=300))), 1)  # the title is cut
        self.assertEqual(len(run(plate, dict(title, text="Shadow Of The"))), 1)  # not the same name
        self.assertEqual(len(run(plate)), 1)  # nothing beside it: the tile must give the name room

    def test_height_cuts_fail_even_when_sliding(self):
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import homecut
        play = {"text": "PLAY", "needW": 103, "boxW": 103, "ovH": True, "placed": True, "scroll": True, "textH": 72, "boxH": 14}
        digit = {"text": "12", "needW": 30, "boxW": 30, "ovH": False, "placed": True, "textH": 48, "boxH": 38}  # line padding only
        hidden = {"text": "6:38", "needW": 80, "boxW": 80, "ovH": True, "placed": True, "textH": 74, "boxH": 0}
        self.assertEqual([c[0] for c in homecut.cut_texts(self._dump([play, digit, hidden]))], ["PLAY (height)"])
        offscreen = dict(play, shown=[0, 0, 0, 0])
        self.assertEqual(homecut.cut_texts(self._dump([offscreen])), [])

    def test_word_broken_across_lines_fails(self):
        """677h (owner, RP Classic Storage Boxes "6 / 1 0", "Neve / r"): a line break inside a word FAILs; whole words PASS."""
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import homecut
        nev = {"text": "Never played", "lines": 3, "brokenWord": True, "placed": True, "textH": 90, "boxH": 90}
        ok = dict(nev, text="Never played ok", lines=2, brokenWord=False)
        self.assertEqual([c[0] for c in homecut.cut_texts(self._dump([nev, ok]))], ["Never played (word broken)"])


class TestReadcheckUnplaced676f(unittest.TestCase):
    """676f: an unplaced text (a badge the lane left out) is not drawn - it can't overlap; a placed one still FAILs."""
    def test_unplaced_text_is_not_an_overlap(self):
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import readcheck
        base = {"text": "Shadow Of The Colossus", "full": [79, 448, 134, 168], "shown": [79, 448, 134, 168], "placed": True}
        chip = {"text": "6/10", "full": [114, 470, 69, 72], "shown": [114, 470, 69, 72], "placed": False}
        dump = {"windows": [{"id": "w", "nodes": [], "texts": [base, chip]}]}
        self.assertEqual(readcheck.overlaps(dump), [])
        chip["placed"] = True
        self.assertTrue(readcheck.overlaps(dump))



class TestCrateChecklist678o(unittest.TestCase):
    """678o (HW-2, the owner's Record crate checklist): crate678.py grades one size for every key while the focus walks to MORE,
    MORE opened and B back on MORE, the window closed, rapid A B A B left nothing open; crate678.sh keeps the QA guards."""
    def _ctl(self, label, box, on=False):
        return {"label": label, "kind": "control", "full": box, "shown": box, "focused": on}

    def _write(self, d, name, ctls, age=1200):
        with open(os.path.join(d, name + ".json"), "w") as f:
            json.dump({"popupAgeMs": age, "windows": [{"id": "w", "focus": True, "nodes": ctls}]}, f)

    def _run(self, d, more_w=222, back_on="MORE", left_open=False, opened=True):
        game = self._ctl("Okami", [0, 0, 960, 640])
        names = ["PLAY", "SLEEVE NOTES", "INSPECT", "MORE"]
        self._write(d, "X10_home", [game], age=None)
        for n in range(4):
            ctls = [game, self._ctl("B Back", [646, 576, 109, 43])]
            ctls += [self._ctl(k, [253 + i * 231, 281, more_w if (k == "MORE" and n == 2) else 222, 45], on=(i == n))
                     for i, k in enumerate(names)]
            self._write(d, f"X10_k{n}", ctls, age=1200 if opened else None)
        self._write(d, "X10_moreopen", [game, self._ctl("OPTIONS", [253, 281, 222, 45], on=True)])
        self._write(d, "X10_moreback", [game] + [self._ctl(k, [253 + i * 231, 281, 222, 45], on=(k == back_on))
                                                 for i, k in enumerate(names)])
        self._write(d, "X10_closed", [game], age=None)
        with open(os.path.join(d, "rapid.txt"), "w") as f:
            for r in range(1, 6):
                f.write(f"X10 rapid{r} {'open' if (left_open and r == 3) else 'closed'}\n")
            f.write("X10 launches=0\n")

    def _grade(self, **kw):
        import crate678
        d = tempfile.mkdtemp()
        try:
            self._run(d, **kw)
            return {r.name: r.status for r in crate678.grade(d, check_evidence=False)}
        finally:
            shutil.rmtree(d)

    def test_uniform_walk_more_and_rapid_pass(self):
        g = self._grade()
        for c in ("keys", "walk", "more", "closed", "rapid"):
            self.assertEqual(g[f"X10 {c}"], PASS, (c, g))
        self.assertEqual(g["X13 (all)"], NOT_TESTED)

    def test_a_key_changing_size_while_the_focus_moves_fails(self):
        self.assertEqual(self._grade(more_w=240)["X10 keys"], FAIL)

    def test_focus_not_back_on_more_fails(self):
        self.assertEqual(self._grade(back_on="PLAY")["X10 more"], FAIL)

    def test_a_window_left_open_by_rapid_presses_fails(self):
        self.assertEqual(self._grade(left_open=True)["X10 rapid"], FAIL)

    def test_a_window_that_never_opened_is_infra_not_a_verdict(self):
        """k678c X10: "Who's playing?" took the first A - no window, the walk moved along the home's games."""
        g = self._grade(opened=False)
        for c in ("keys", "walk", "more"):
            self.assertEqual(g[f"X10 {c}"], INFRA, (c, g))

    def test_device_script_keeps_the_qa_guards(self):
        with open(os.path.join(HERE, "..", "device", "crate678.sh"), encoding="utf-8") as f:
            sh = f.read()
        first_key = sh.index("k BUTTON_A 1.8")
        self.assertIn("P=com.shelf.launcher.qa;", sh)
        self.assertLess(sh.index("pm path $P"), first_key)
        self.assertLess(sh.index("touch $F/qa_nolaunch"), first_key)
        self.assertIn("k() { fg; input keyevent", sh)
        for ln in sh.splitlines():
            if "input keyevent" in ln and "k() {" not in ln:
                self.assertIn("fg; input keyevent", ln)  # every raw key behind the focus check
        self.assertIn("voltcap_test_snapshot restore", sh)
        self.assertIn("grep -q '^PICKER' $F/voltcap_qa_screen", sh)  # (k678c: the profile picker closed before the first A)



@unittest.skipIf(os.name == "nt", "device shell scripts need a POSIX sh - run in the cloud / CI (797, D440: they hung on Windows)")
class TestP2ReviewPlayFocused681x(unittest.TestCase):
    """681x (P2 emulator review 44233448467): p2review.sh playfocused() did not match on the device (toybox grep, the old ERE's
    [^]] bracket) - the TV dump had Play focused and A was pressed. The check uses fixed strings only, one node per line."""
    DEV = os.path.join(os.path.dirname(HERE), "device")

    def _fn(self):
        with open(os.path.join(self.DEV, "p2review.sh")) as f:
            line = [l for l in f if l.startswith("playfocused()")]
        self.assertEqual(1, len(line))
        return line[0]

    def _node(self, label, on, kind="control"):
        return {"label": label, "kind": kind, "full": [1, 2, 3, 4], "shown": [1, 2, 3, 4], "focused": on, "scroll": False, "id": 7}

    def _run(self, nodes, pretty=False, write=True):
        d = tempfile.mkdtemp()
        if write:
            with open(os.path.join(d, "dump.json"), "w") as f:
                json.dump({"windows": [{"id": "w", "focus": True, "nodes": nodes}]}, f, indent=1 if pretty else None, separators=None if pretty else (",", ":"))
        r = subprocess.run(["sh", "-c", "O=%s\n%s\nplayfocused dump" % (d, self._fn())], capture_output=True, text=True)
        return r.returncode

    def test_fixed_strings_only(self):
        fn = self._fn()
        self.assertNotIn("[^", fn); self.assertNotIn("grep -qE", fn); self.assertNotIn("grep -E", fn)

    def test_play_focused(self):
        self.assertEqual(0, self._run([self._node("Okami", False), self._node("Play", True), self._node("Info", False)]))

    def test_play_not_focused(self):
        # Play shown but another row holds the focus; and a focused TEXT labelled Play is not the control.
        self.assertNotEqual(0, self._run([self._node("Play", False), self._node("Info", True)]))
        self.assertNotEqual(0, self._run([self._node("Play", True, kind="text"), self._node("Play", False)]))

    def test_other_focused_label_next_to_play(self):
        # A focused neighbour must not lend its "focused":true to the Play node before it.
        self.assertNotEqual(0, self._run([self._node("Play", False), self._node("Options", True)]))
        self.assertNotEqual(0, self._run([self._node("Play game", True)]))

    def test_missing_dump(self):
        self.assertNotEqual(0, self._run([], write=False))

class TestGradeTrialReview681z(unittest.TestCase):
    """681z: emulator review runs (review_layouts) are graded on their own runs - P2 walks p2r13 / p2r10 - instead of always
    ending NOT TESTED for the standard trial's missing e529a / e529b. PASS only for a complete, clean walk."""
    EMU = os.path.join(os.path.dirname(HERE), "emulator")

    def _g(self):
        import importlib.util
        spec = importlib.util.spec_from_file_location("grade_trial_681z", os.path.join(self.EMU, "grade_trial.py"))
        m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m); return m

    def _run(self, log, shots=None, lay="TV"):
        d = tempfile.mkdtemp()
        with open(os.path.join(d, "log.txt"), "w") as f: f.write(log)
        for s in (self._g().P2_SHOTS if shots is None else shots): open(os.path.join(d, f"{lay}_{s}.png"), "wb").close()
        return d

    CLEAN = ("06:07:59 setup scale=off layouts=TV\n06:10:00 TV: destructive row armed and left (never confirmed)\n"
             "06:10:35 TV done (launches: 0)\n06:10:35 run done fatal=0\nDONE\n06:10:41 restore verify: OK {}\n"
             "06:10:41 owner snapshot files back: diff=0\n")

    def test_plan(self):
        g = self._g()
        self.assertEqual(["p2r13", "p2r10"], [t for t, _ in g.review_plan("P2:TV CRATE")[1]])
        self.assertEqual(["e679r13", "e679r10"], [t for t, _ in g.review_plan("POCKET BAR")[1]])
        self.assertEqual(["e529a", "e529b"], [t for t, _ in g.review_plan("")[1]])

    def test_clean_walk_passes(self):
        self.assertEqual("PASS", self._g().grade_p2_run(self._run(self.CLEAN), ["TV"])[0])

    def test_missing_folder_and_unfinished(self):
        g = self._g()
        self.assertEqual("NOT TESTED", g.grade_p2_run("/nonexistent/p2r13", ["TV"])[0])
        self.assertEqual("NOT TESTED", g.grade_p2_run(self._run("06:07 setup\n"), ["TV"])[0])
        self.assertEqual("NOT TESTED", g.grade_p2_run(self._run(self.CLEAN), ["TV", "CRATE"])[0])  # CRATE never walked

    def test_script_not_tested_and_missing_shot(self):
        g = self._g()
        log = self.CLEAN.replace("destructive row armed and left (never confirmed)", "TV: focus left the options for Play - A NOT pressed (armed confirmation NOT TESTED)")
        self.assertEqual("NOT TESTED", g.grade_p2_run(self._run(log), ["TV"])[0])
        self.assertEqual("NOT TESTED", g.grade_p2_run(self._run(self.CLEAN, shots=("home", "info")), ["TV"])[0])

    def test_failures(self):
        g = self._g()
        self.assertEqual("FAIL", g.grade_p2_run(self._run(self.CLEAN.replace("launches: 0", "launches: 1")), ["TV"])[0])
        self.assertEqual("FAIL", g.grade_p2_run(self._run(self.CLEAN.replace("fatal=0", "fatal=2")), ["TV"])[0])
        self.assertEqual("FAIL", g.grade_p2_run(self._run(self.CLEAN.replace("diff=0", "diff=1")), ["TV"])[0])
        self.assertEqual("FAIL", g.grade_p2_run(self._run(self.CLEAN.replace("restore verify: OK", "restore verify: MISMATCH")), ["TV"])[0])
        self.assertEqual("INFRA", g.grade_p2_run(self._run("06:07 STOP asleep\nDONE\n"), ["TV"])[0])

    def test_fail_lines_and_abort_682r(self):
        # (682r) a finished walk with a line the script marked FAIL must not pass (the old review mode passed it); a winguard
        # ABORT is INFRA (the walk stopped safely), never PASS.
        g = self._g()
        log = self.CLEAN.replace("06:10:35 TV done", "06:10:20 TV: FAIL - A on 'Hide from library' showed no confirmation\n06:10:35 TV done")
        self.assertEqual("FAIL", g.grade_p2_run(self._run(log), ["TV"])[0])
        log = self.CLEAN.replace("06:10:35 TV done", "06:10:20 TV: FAIL - the confirmation stayed after moving off\n06:10:35 TV done")
        self.assertEqual("FAIL", g.grade_p2_run(self._run(log), ["TV"])[0])
        self.assertEqual("INFRA", g.grade_p2_run(self._run("06:07 setup\n06:08:01 ABORT focus left the game window - nothing more pressed, run stopped\n"), ["TV"])[0])
        self.assertEqual("PASS", g.grade_p2_run(self._run(self.CLEAN.replace("setup", "setup FAILSAFE-off")), ["TV"])[0])

    def test_verdict_file_never_pass_with_a_gap(self):
        g = self._g(); d = tempfile.mkdtemp()
        g.write_verdict(d, [("p2r13", "PASS", "ok"), ("p2r10", "NOT TESTED", "gap")], "p2")
        self.assertEqual("VERDICT: NOT TESTED", open(os.path.join(d, "verdict.txt")).readline().strip())
        g.write_verdict(d, [], "p2")
        self.assertEqual("VERDICT: NOT TESTED", open(os.path.join(d, "verdict.txt")).readline().strip())


@unittest.skipIf(os.name == "nt", "device shell scripts need a POSIX sh - run in the cloud / CI (797, D440: they hung on Windows)")
class TestP2ReviewRestore681z(unittest.TestCase):
    """681z: p2review.sh restore with an EMPTY keep folder (fresh emulator: no snapshot files before the run) logged diff=1 from
    the literal glob; it now says nothing existed. A real difference still logs diff=1."""
    DEV = os.path.join(os.path.dirname(HERE), "device")

    def _restore(self, keep):
        with open(os.path.join(self.DEV, "p2review.sh")) as f: src = f.read()
        body = src[src.index("restore)") + len("restore)"):]
        line = [l for l in body.splitlines() if l.strip().startswith(("if [ -d $O/snapbak", "elif [ -d $O/snapbak"))]
        d = tempfile.mkdtemp(); O = os.path.join(d, "O"); F = os.path.join(d, "F"); os.makedirs(os.path.join(O, "snapbak")); os.makedirs(F)
        for name, (a, b) in keep.items():
            open(os.path.join(O, "snapbak", name), "w").write(a)
            if b is not None: open(os.path.join(F, name), "w").write(b)
        script = "O=%s; F=%s; L=$O/log.txt\nlog() { echo \"$*\" >> $L; }\n%s\n" % (O, F, "\n".join(line) + "\nfi")
        subprocess.run(["sh", "-c", script], capture_output=True, text=True)
        return open(os.path.join(O, "log.txt")).read() if os.path.exists(os.path.join(O, "log.txt")) else ""

    def test_empty_keep_folder(self):
        self.assertIn("none existed", self._restore({}))
        self.assertNotIn("diff=1", self._restore({}))

    def test_files_put_back(self):
        self.assertIn("diff=0", self._restore({"voltcap_test_snapshot.json": ("owner", "changed by the run")}))



@unittest.skipIf(os.name == "nt", "device shell scripts need a POSIX sh - run in the cloud / CI (797, D440: they hung on Windows)")
class TestWinGuard682jc(unittest.TestCase):
    """682j-c (owner 18 Nov 14:54): navigation keys only while the QA app's expected window has the focus; the picker,
    Android quick settings, the production app or another window = ABORT with nothing pressed. Host run with shims for
    dumpsys / input; every key that reached `input` is logged."""
    DEV = os.path.join(os.path.dirname(HERE), "device")

    def run_guard(self, focus_lines, body, mark="HOME", popup="null", ty="APPLICATION"):
        d = tempfile.mkdtemp()
        try:
            bin_ = os.path.join(d, "bin"); os.makedirs(bin_)
            fdir = os.path.join(d, "files"); os.makedirs(os.path.join(fdir, "qa_clip"))
            open(os.path.join(fdir, "voltcap_qa_screen"), "w").write(mark + " 123\n")
            seq = os.path.join(d, "focus.txt"); open(seq, "w").write("\n".join(focus_lines) + "\n")
            keys = os.path.join(d, "keys.txt"); open(keys, "w").close()
            # dumpsys window: the next focus line each call (the last one repeats); windows: the window's type
            open(os.path.join(bin_, "dumpsys"), "w").write(f"""#!/bin/sh
if [ "$2" = windows ]; then echo "  Window{{abc1 u0 x}}:"; echo "    mAttrs={{ty={ty}}}"; echo "  Window{{main9 u0 x}}:"; echo "    mAttrs={{ty=BASE_APPLICATION}}"; exit 0; fi
n=$(cat {d}/n 2>/dev/null || echo 1); l=$(sed -n "${{n}}p" {seq}); [ -z "$l" ] && l=$(tail -1 {seq})
echo "  mCurrentFocus=$l"; echo $((n + 1)) > {d}/n
""")
            open(os.path.join(bin_, "input"), "w").write(f"#!/bin/sh\necho \"$*\" >> {keys}\n")
            for f in ("dumpsys", "input"): os.chmod(os.path.join(bin_, f), 0o755)
            # QaClip: answer every request with the given popupGame
            script = f"""P=com.shelf.launcher.qa; F={fdir}; TAG=t; WG_LOG={d}/log.txt
. {self.DEV}/winguard.sh
wg_popup() {{ echo "{popup}"; }}
{body}
echo REACHED_END >> {d}/log.txt
"""
            r = subprocess.run(["sh", "-c", script], env={**os.environ, "PATH": bin_ + ":" + os.environ["PATH"]},
                               capture_output=True, text=True, timeout=30)
            log = open(os.path.join(d, "log.txt")).read() if os.path.exists(os.path.join(d, "log.txt")) else ""
            return r.returncode, open(keys).read().split("\n")[:-1], log
        finally:
            shutil.rmtree(d, ignore_errors=True)

    QA = "Window{abc1 u0 com.shelf.launcher.qa/com.shelf.launcher.MainActivity}"
    MAIN = "Window{main9 u0 com.shelf.launcher.qa/com.shelf.launcher.MainActivity}"

    def test_presses_only_in_the_confirmed_game_window(self):
        rc, keys, log = self.run_guard([self.QA], 'wg_window; wg_seq_win "R1 W10 A"', popup="/r/game.sfc")
        self.assertEqual(rc, 0, log); self.assertEqual(keys, ["keyevent KEYCODE_BUTTON_R1", "keyevent KEYCODE_BUTTON_A"])

    def test_quick_settings_in_front_aborts_before_the_key(self):
        shade = "Window{77 u0 NotificationShade}"
        rc, keys, log = self.run_guard([self.QA, self.QA, self.QA, shade], 'wg_window; wg_key_win R1; wg_key_win A', popup="/r/game.sfc")
        self.assertEqual(rc, 4); self.assertEqual(keys, ["keyevent KEYCODE_BUTTON_R1"]); self.assertIn("quick settings", log)
        self.assertNotIn("REACHED_END", log)

    def test_production_app_or_settings_panel_aborts(self):
        for other, word in (("Window{55 u0 com.shelf.launcher/com.shelf.launcher.HomeAlias}", "production"),
                            ("Window{56 u0 com.android.settings/com.android.settings.panel.SettingsPanelActivity}", "settings panel")):
            rc, keys, log = self.run_guard([self.QA, self.QA, self.QA, other], 'wg_window; wg_key_win R1; wg_key_win A', popup="/r/g.sfc")
            self.assertEqual(rc, 4); self.assertEqual(keys, ["keyevent KEYCODE_BUTTON_R1"]); self.assertIn(word, log)

    def test_682ar_d390_a_key_loop_ends_at_the_deadline(self):
        # (D390: a walk that never ended pressed Up for 30 minutes - every key now checks the run's deadline)
        rc, keys, log = self.run_guard([self.QA], 'wg_window; WG_DEADLINE=$(( $(date +%s) + 2 )); while true; do wg_key_win U; sleep 0.2; done',
                                       popup="/r/game.sfc")
        self.assertEqual(rc, 4, log); self.assertIn("max run time", log); self.assertNotIn("REACHED_END", log)
        self.assertTrue(0 < len(keys) < 40, len(keys))

    def test_682ar_d390_past_the_deadline_nothing_is_pressed(self):
        rc, keys, log = self.run_guard([self.QA], 'wg_window; WG_DEADLINE=$(( $(date +%s) - 1 )); wg_key_win A', popup="/r/game.sfc")
        self.assertEqual(rc, 4); self.assertEqual(keys, []); self.assertIn("max run time", log)

    def test_682ar_d390_a_finished_run_takes_its_watchdog_with_it(self):
        import tempfile, time
        d = tempfile.mkdtemp()
        try:
            script = f"""P=com.shelf.launcher.qa; F={d}; TAG=t; WG_LOG={d}/log.txt; WG_GRACE_S=1; WG_DEADLINE=$(( $(date +%s) + 1 ))
done_marker() {{ echo PUTBACK >> {d}/log.txt; }}; WG_ONABORT=done_marker
. {self.DEV}/winguard.sh
wg_watchdog
echo FINISHED >> {d}/log.txt
"""
            subprocess.run(["sh", "-c", script], capture_output=True, text=True, timeout=20)
            time.sleep(4)
            log = open(os.path.join(d, "log.txt")).read()
            self.assertIn("FINISHED", log); self.assertNotIn("WATCHDOG", log); self.assertNotIn("PUTBACK", log)
        finally:
            shutil.rmtree(d, ignore_errors=True)

    def test_682bd_persistdiff_names_a_changed_setting_and_ignores_time_stamps(self):
        import tempfile, tarfile, io
        d = tempfile.mkdtemp()
        try:
            def tar(name, xmls):
                with tarfile.open(os.path.join(d, name), "w") as t:
                    for fn, body in xmls.items():
                        b = body.encode(); ti = tarfile.TarInfo("shared_prefs/" + fn + ".xml"); ti.size = len(b); t.addfile(ti, io.BytesIO(b))
            x = lambda inner: "<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map>" + inner + "</map>"
            tar("snap_0_a.tar", {"tuner": x('<string name="per_game">{"g":{"underclock":"OFF"}}</string><long name="last_at" value="1" />')})
            tar("snap_1_b.tar", {"tuner": x('<string name="per_game">{"g":{"underclock":"OFF"}}</string><long name="last_at" value="2" />')})
            r = subprocess.run([sys.executable, os.path.join(HERE, "..", "tools", "persistdiff.py"), d], capture_output=True, text=True)
            self.assertEqual(r.returncode, 0, r.stdout)
            tar("snap_2_c.tar", {"tuner": x('<string name="per_game">{"g":{"underclock":"AUTO"}}</string><long name="last_at" value="3" />')})
            r = subprocess.run([sys.executable, os.path.join(HERE, "..", "tools", "persistdiff.py"), d], capture_output=True, text=True)
            self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("tuner › per_game: changed", r.stdout)
        finally:
            shutil.rmtree(d, ignore_errors=True)

    def test_682bc_d395_a_finished_run_leaves_no_watchdog_sleep(self):
        # D395 (HW-29 krc13_1 / rrc13_1): the device's sh held the TERM until the dog's sleep ended - the dog of a finished run
        # sat on, due to put the QA app back over the next run. The EXIT trap kills the dog with KILL and then its sleep.
        import tempfile, time
        d = tempfile.mkdtemp()
        try:
            script = f"""P=com.shelf.launcher.qa; F={d}; TAG=t; WG_LOG={d}/log.txt; WG_GRACE_S=4173; WG_DEADLINE=$(( $(date +%s) + 2 ))
. {self.DEV}/winguard.sh
wg_watchdog
echo FINISHED >> {d}/log.txt
"""
            subprocess.run(["sh", "-c", script], capture_output=True, text=True, timeout=20)
            # (26 Nov: a busy CI runner can take a moment to reap the killed sleep - poll up to 5 s instead of one look at 0.5 s)
            for _ in range(20):
                time.sleep(0.25)
                left = subprocess.run(["pgrep", "-f", "sleep 417[45]"], capture_output=True, text=True).stdout.split()
                if not left: break
            for pid in left: subprocess.run(["kill", pid])
            self.assertEqual(left, [], "the watchdog's sleep outlived the run")
            src = open(f"{self.DEV}/winguard.sh").read()
            self.assertIn("kill -9 $WG_DOG", src)
        finally:
            shutil.rmtree(d, ignore_errors=True)

    def test_682ar_d390_every_device_script_that_sends_input_has_a_real_end(self):
        import glob, re
        missing = [os.path.basename(f) for f in glob.glob(os.path.join(self.DEV, "*.sh"))
                   if os.path.basename(f) not in ("qaguard.sh", "winguard.sh") and re.search(r"input (keyevent|tap|swipe)", open(f).read())
                   and "qaguard.sh" not in open(f).read()]
        # (winguard.sh is a library: the scripts that source it source qaguard.sh themselves, and its keys check wg_time_ok)
        self.assertEqual(missing, [], "device scripts sending input without qaguard.sh")

    def test_682ar_d390_qaguard_sends_nothing_past_the_deadline(self):
        import tempfile
        d = tempfile.mkdtemp()
        try:
            bin_ = os.path.join(d, "bin"); os.makedirs(bin_); keys = os.path.join(d, "keys.txt"); open(keys, "w").close()
            open(os.path.join(bin_, "input"), "w").write(f"#!/bin/sh\necho \"$*\" >> {keys}\n"); os.chmod(os.path.join(bin_, "input"), 0o755)
            env = {**os.environ, "PATH": bin_ + ":" + os.environ["PATH"]}
            ok = subprocess.run(["sh", "-c", f"L={d}/l.txt; . {self.DEV}/qaguard.sh; input keyevent KEYCODE_A; echo END >> {d}/l.txt"],
                                env=env, capture_output=True, text=True, timeout=20)
            self.assertEqual(ok.returncode, 0); self.assertEqual(open(keys).read().split(), ["keyevent", "KEYCODE_A"])
            late = subprocess.run(["sh", "-c", f"L={d}/l2.txt; QA_T_END=$(( $(date +%s) - 1 )); . {self.DEV}/qaguard.sh; "
                                   f"while true; do input keyevent KEYCODE_B; done"], env=env, capture_output=True, text=True, timeout=20)
            self.assertEqual(late.returncode, 3); self.assertNotIn("KEYCODE_B", open(keys).read())
            self.assertIn("max run time", open(os.path.join(d, "l2.txt")).read())
        finally:
            shutil.rmtree(d, ignore_errors=True)

    def test_682ar_d390_default_deadline_is_the_15_minute_limit(self):
        src = open(f"{self.DEV}/winguard.sh").read()
        self.assertIn("WG_MAX_S:-900", src)
        p2 = open(f"{self.DEV}/p2review.sh").read()
        self.assertIn("wg_watchdog", p2)
        burst = p2[p2.index("burst() {"):p2.index("lazy_layout() {")]
        self.assertIn("wg_time_ok", burst)
        qtap = p2[p2.index("qtap() {"):p2.index("rowtile() {")]
        self.assertIn("wg_time_ok", qtap)

    def test_no_game_window_means_no_page_key(self):
        rc, keys, log = self.run_guard([self.QA], 'wg_window; wg_key_win R1', popup="null")
        self.assertEqual(rc, 4); self.assertEqual(keys, []); self.assertIn("game window expected", log)
        rc, keys, log = self.run_guard([self.QA], 'wg_window; wg_key_win R1', popup="")   # no dump: never a yes
        self.assertEqual(rc, 4); self.assertEqual(keys, [])

    def test_no_dump_abort_says_why(self):
        # (747a, emulator review 44367749650: two INFRA aborts "QaClip: 'no dump'" with nothing to tell a stalled app from a
        # failed dump) - the abort line names it; still nothing pressed
        rc, keys, log = self.run_guard([self.QA], 'touch $F/qa_clip_req; wg_window; wg_key_win R1', popup="")
        self.assertEqual(rc, 4); self.assertEqual(keys, []); self.assertIn("no dump (request file still there", log)
        rc, keys, log = self.run_guard([self.QA], 'touch $F/qa_clip/t_wg.json.part; wg_window; wg_key_win R1', popup="")
        self.assertEqual(rc, 4); self.assertEqual(keys, []); self.assertIn("dump still being written", log)
        rc, keys, log = self.run_guard([self.MAIN], 'wg_home; wg_key_home A', popup="", ty="BASE_APPLICATION")
        self.assertEqual(rc, 4); self.assertEqual(keys, []); self.assertIn("no dump (request taken, no dump written", log)
        rc, keys, log = self.run_guard([self.QA], 'printf %s \'{"popupGame":null}\' > $F/qa_clip/t_wg.json; wg_window; wg_key_win R1', popup="")
        self.assertEqual(rc, 4); self.assertEqual(keys, [])
        self.assertIn("the dump is there now (18 bytes, ends '}', \"popupGame\":null; kept as t_wg_late.json)", log)

    def test_popup_read_survives_a_dump_being_replaced(self):
        # (747b, emulator review 45560074265) QaClip replaces a dump by deleting it and renaming the new one in; a reader that
        # looks at the file more than once can find it gone and call it "no dump" - wg_popup reads it once
        d = tempfile.mkdtemp()
        try:
            fdir = os.path.join(d, "files"); os.makedirs(os.path.join(fdir, "qa_clip"))
            script = f"""P=com.shelf.launcher.qa; F={fdir}; TAG=t; WG_LOG={d}/log.txt
. {self.DEV}/winguard.sh
( end=$(( $(date +%s) + 40 )); while [ $(date +%s) -lt $end ]; do
    printf '%s' '{{"popupGame":"/r/g.sfc","x":[]}}' > $F/qa_clip/t_wg.json.part; rm -f $F/qa_clip/t_wg.json
    sleep 0.03; mv $F/qa_clip/t_wg.json.part $F/qa_clip/t_wg.json; sleep 0.03; done ) &
w=$!
ok=0; for k in 1 2 3 4 5 6 7 8; do [ "$(wg_popup)" = /r/g.sfc ] && ok=$((ok + 1)); done
pkill -P $w 2>/dev/null; kill $w 2>/dev/null
echo "ok=$ok"
"""
            r = subprocess.run(["sh", "-c", script], stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True, timeout=45)
            self.assertIn("ok=8", r.stdout, r.stdout)
        finally:
            shutil.rmtree(d, ignore_errors=True)

    # (748a, emulator review 45566681915: two INFRA stops whose kept dump held "popupGame" - the device's grep found nothing in
    # the dump's one long line with non-ASCII text, and an armed confirmation went unseen the same way.) A grep standing in for
    # that device grep: nothing found in a line longer than 4 KB that carries a non-ASCII byte; otherwise the real grep.
    BROKEN_GREP = """#!/bin/sh
for a in "$@"; do f="$a"; done
if [ -f "$f" ]; then src="$f"; else src=-; fi
t=$(mktemp); cat $( [ "$src" = - ] || echo "$src" ) > $t
if LC_ALL=C awk 'length($0) > 4096 && /[\200-\377]/ { bad = 1 } END { exit bad ? 0 : 1 }' $t; then rm -f $t; exit 1; fi
if [ "$src" = - ]; then /usr/bin/env -i PATH=/usr/bin:/bin grep "$@" < $t; else /usr/bin/env -i PATH=/usr/bin:/bin grep "$@"; fi; r=$?; rm -f $t; exit $r
"""

    def _long_dump(self, game):
        nodes = ",".join('{"label":"Row %d \u00b7 \u203a","kind":"control","full":[0,0,10,10]}' % i for i in range(160))
        return '{"screen":[960,640],"windows":[{"nodes":[%s]}],"popupGame":%s,"popupName":null}' % (nodes, game)

    def _broken_grep_env(self, d):
        b = os.path.join(d, "bin"); os.makedirs(b, exist_ok=True)
        with open(os.path.join(b, "grep"), "w") as f: f.write(self.BROKEN_GREP)
        os.chmod(os.path.join(b, "grep"), 0o755)
        return {**os.environ, "PATH": b + ":" + os.environ["PATH"]}

    def test_popup_read_needs_no_grep_on_a_long_non_ascii_dump(self):
        d = tempfile.mkdtemp()
        try:
            fdir = os.path.join(d, "files"); os.makedirs(os.path.join(fdir, "qa_clip"))
            env = self._broken_grep_env(d)
            for game, want in (('"/r/Okami (USA).iso"', "/r/Okami (USA).iso"), ("null", "null")):
                dump = self._long_dump(game)
                self.assertGreater(len(dump.encode()), 4096)
                with open(os.path.join(d, "dump.json"), "w", encoding="utf-8") as f: f.write(dump)
                # the stand-in really misses it (as on the device) ...
                r = subprocess.run(["sh", "-c", f"grep -o popupGame {d}/dump.json"], env=env, capture_output=True, text=True)
                self.assertEqual(r.stdout, "")
                # ... and wg_popup still reads the field (QaClip answers the request with that dump)
                script = f"""P=com.shelf.launcher.qa; F={fdir}; TAG=t; WG_LOG={d}/log.txt
. {self.DEV}/winguard.sh
( while [ ! -e $F/qa_clip_req ]; do sleep 0.05; done; rm -f $F/qa_clip_req; cp {d}/dump.json $F/qa_clip/t_wg.json ) &
echo "[$(wg_popup)]"
"""
                r = subprocess.run(["sh", "-c", script], env=env, capture_output=True, text=True, timeout=30)
                self.assertIn(f"[{want}]", r.stdout, r.stdout + r.stderr)
            # and the abort line's look at a late dump reads it the same way
            with open(os.path.join(fdir, "qa_clip", "t_wg.json"), "w", encoding="utf-8") as f: f.write(self._long_dump("null"))
            script = f"""P=com.shelf.launcher.qa; F={fdir}; TAG=t; WG_LOG={d}/log.txt
logcat() {{ :; }}
. {self.DEV}/winguard.sh
wg_nodump_why
"""
            r = subprocess.run(["sh", "-c", script], env=env, capture_output=True, text=True, timeout=30)
            self.assertIn('"popupGame":null; kept as t_wg_late.json', r.stdout, r.stdout + r.stderr)
        finally:
            shutil.rmtree(d, ignore_errors=True)

    def test_armed_confirmation_seen_in_a_long_non_ascii_dump(self):
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        fn = next(l for l in src.split("\n") if l.startswith("confirmtext() {"))
        d = tempfile.mkdtemp()
        try:
            env = self._broken_grep_env(d)
            armed = self._long_dump("null").replace('"Row 3 ', '"HIDE FROM LIBRARY/PRESS A AGAIN TO CONFIRM \u00b7 MOVE AWAY ', 1)
            for name, text in (("armed", armed), ("plain", self._long_dump("null"))):
                with open(os.path.join(d, name + ".json"), "w", encoding="utf-8") as f: f.write(text)
            r = subprocess.run(["sh", "-c", f"{fn}\nconfirmtext {d}/armed.json && echo YES; confirmtext {d}/plain.json || echo NO;"
                                f" confirmtext {d}/missing.json || echo GONE"], env=env, capture_output=True, text=True, timeout=30)
            self.assertEqual(r.stdout.split(), ["YES", "NO", "GONE"], r.stdout + r.stderr)
        finally:
            shutil.rmtree(d, ignore_errors=True)

    def test_armed_remove_confirmation_counts(self):
        # (751a, review 45593862011: "Press A again to remove" was shown on CASEFLOW / ORBIT / AIRY and called missing)
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        fn = next(l for l in src.split("\n") if l.startswith("confirmtext() {"))
        d = tempfile.mkdtemp()
        try:
            env = self._broken_grep_env(d)
            armed = self._long_dump("null").replace('"Row 3 ', '"Hide from library/Press A again to remove \u00b7 move away to can ', 1)
            with open(os.path.join(d, "armed.json"), "w", encoding="utf-8") as f: f.write(armed)
            with open(os.path.join(d, "plain.json"), "w", encoding="utf-8") as f: f.write(self._long_dump("null"))
            r = subprocess.run(["sh", "-c", f"{fn}\nconfirmtext {d}/armed.json && echo YES; confirmtext {d}/plain.json || echo NO"],
                               env=env, capture_output=True, text=True, timeout=30)
            self.assertEqual(r.stdout.split(), ["YES", "NO"], r.stdout + r.stderr)
        finally:
            shutil.rmtree(d, ignore_errors=True)

    def test_hook_opened_layouts_never_press_a_on_the_home(self):
        # (751a: Bubble home's home A unfolds the LiveArea, whose A is Start - the window comes from the QA hook)
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        self.assertRegex(src, r'(?m)^HOOK_OPEN="[^"]*\bBUBBLES\b')
        ow = src[src.index("openw() {"):]
        ow = ow[:ow.index("wg_window; }")]
        hook = ow.index('case " $HOOK_OPEN "')
        self.assertLess(hook, ow.index("wg_key_home A; sleep 1.9"))
        self.assertIn("voltcap_test_window true", ow[hook:ow.index("esac", hook)])

    def test_green_core_home_is_two_step(self):
        # (753a, review 45612718815: Green Core's home opens on its MENU page - one A opens GAMES, the window is one A further)
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        self.assertRegex(src, r'(?m)^TWO_STEP="[^"]*\bGREENCORE\b')
        self.assertRegex(src, r'(?m)^TWO_STEP="[^"]*\bCUBE\b')
        ow = src[src.index("openw() {"):]
        ow = ow[:ow.index("wg_window; }")]
        two = ow.index('case " $TWO_STEP "')
        self.assertLess(two, ow.index("wg_key_home A; sleep 1.9"))
        self.assertIn("wg_window; return", ow[two:ow.index("esac", two)])

    def test_cross_review_turns_its_menu_list_off_and_back_754a(self):
        # (754a, review 45623176605: Cross's Achievements key opens the menu's own list (cross_trophies, on by default) - its window
        # had no Achievements page, so the walk's Downs landed on Options: a false FAIL. The walk turns it off for the layout only,
        # reads the old value from the app's own log and puts it back - also when the window does not open.)
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        fn = src[src.index("menu_ach_pref() {"):]
        fn = fn[:fn.index("}") + 1]
        out = subprocess.run(["sh", "-c", fn + '; menu_ach_pref CROSS; echo "|"; menu_ach_pref CRATE'], capture_output=True, text=True).stdout
        self.assertEqual(out.split(), ["cross_trophies", "|"])
        run = src[src.index("\nrun)\n"):]
        run = run[:run.index("\nrestore)\n")]
        off = run.index('voltcap_test_pref "$MP=false"')
        self.assertLess(off, run.index("openw $lay $n"))
        self.assertIn('voltcap_test_pref "$MP=${MP_OLD:-true}"; continue', run)
        self.assertLess(run.index('A --es voltcap_test_pref "$MP=${MP_OLD:-true}"; sleep 1'), run.index('log "$lay done'))
        sed = run[run.index("MP_OLD=$(logcat"):]
        sed = sed[sed.index("sed -n"):sed.index(")\n")]
        line = "11-25 13:47:01.000 E VoltcapTest: pref cross_trophies was true -> false"
        out = subprocess.run(["sh", "-c", f"echo '{line}' | {sed}"], capture_output=True, text=True).stdout.strip()
        self.assertEqual(out, "true")

    def _menu_list_run(self, opened, closes):
        # menu_list() of p2review.sh with every device call stubbed: the focus is the home ("MAIN") until the hook opens the
        # list ("DLG" when [opened]); B closes it only when [closes]. Returns (log lines, keys pressed).
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        fn = src[src.index("pctexts() {"):src.index("\nP=com.shelf.launcher.qa;")]
        d = tempfile.mkdtemp()
        home = '{"windows":[{"texts":[{"text":"Okami (USA)","len":11,"full":[0,0,1,1]}]}]}'
        lst = '{"windows":[{"texts":[{"text":"Okami (USA)","len":11},{"text":"2 / 5  \u00b7  40 %","len":15,"full":[0,0,1,1]}]}]}'
        stubs = f"""
O={d}; TAG=t; MP=cross_trophies; WG_MAIN=MAIN; FOC=MAIN; MIX=g
log() {{ echo "LOG $*"; }}; A() {{ case "$*" in *voltcap_test_achlist*) [ {1 if opened else 0} = 1 ] && FOC=DLG;; esac; }}
sleep() {{ :; }}; gate() {{ :; }}; qawins() {{ echo 1; }}; wg_home() {{ [ $FOC = MAIN ] || echo "ABORT home"; }}
wg_focus() {{ echo $FOC; }}; wg_hash() {{ echo $1; }}; wg_popup() {{ echo null; }}; wg_nodump_why() {{ :; }}
wg_dialog() {{ WG_DLG=$FOC; }}; wg_key_dlg() {{ echo "KEY $1"; [ {1 if closes else 0} = 1 ] && FOC=MAIN; }}
wg_window() {{ echo "ABORT win"; }}; closewin() {{ :; }}
shot() {{ case $1 in *_home) printf '%s' '{home}' > $O/${{TAG}}_$1.json;; *) [ $FOC = DLG ] && printf '%s' '{lst}' > $O/${{TAG}}_$1.json || printf '%s' '{home}' > $O/${{TAG}}_$1.json;; esac; }}
"""
        out = subprocess.run(["sh", "-c", stubs + fn + "\nmenu_list CROSS CROSS"], capture_output=True, text=True).stdout.splitlines()
        return [l[4:] for l in out if l.startswith("LOG ")], [l[4:] for l in out if l.startswith("KEY ")], out

    def test_cross_default_menu_list_is_checked_not_left_untested_755a(self):
        # (755a, review 45633462166: the Cross walk was NOT TESTED only because its default Achievements list (cross_trophies on)
        # was never opened. After the walk, with the setting back on, menu_list() opens it the way the Achievements key does,
        # checks the menu's own list came up (a dialog has the focus, its "earned / total  ·  N %" line) and B closes it.)
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        run = src[src.index("\nrun)\n"):]
        run = run[:run.index("\nrestore)\n")]
        note = [l for l in run.splitlines() if "off for this walk" in l]
        self.assertTrue(note); self.assertNotIn("NOT TESTED", note[0])
        back = run.index('A --es voltcap_test_pref "$MP=${MP_OLD:-true}"; sleep 1')
        self.assertLess(back, run.index("menu_list $lay"))
        self.assertLess(run.index("menu_list $lay"), run.index('log "$lay done'))
        self.assertIn('if [ "${MP_OLD:-true}" = true ]; then menu_list', run)
        logs, keys, _ = self._menu_list_run(opened=True, closes=True)
        self.assertEqual(keys, ["B"])
        self.assertTrue(any("opened (count lines 0 -> 1) and B closed it" in l for l in logs), logs)
        self.assertFalse(any("FAIL" in l for l in logs), logs)
        # not opened: FAIL, nothing pressed
        logs, keys, _ = self._menu_list_run(opened=False, closes=True)
        self.assertEqual(keys, [])
        self.assertTrue(any(l.startswith("CROSS: FAIL - its Achievements did not open") for l in logs), logs)
        # B leaves it open: FAIL, one more B (only while the list has the focus), never the success line
        logs, keys, out = self._menu_list_run(opened=True, closes=False)
        self.assertEqual(keys, ["B", "B"])
        self.assertTrue(any("FAIL - B left the menu's achievement list open" in l for l in logs), logs)
        self.assertFalse(any("B closed it" in l for l in logs), logs)

    def test_the_main_window_is_not_a_game_window(self):
        rc, keys, log = self.run_guard([self.MAIN], 'wg_window; wg_key_win A', popup="/r/g.sfc", ty="BASE_APPLICATION")
        self.assertEqual(rc, 4); self.assertEqual(keys, [])

    def test_picker_or_another_game_aborts(self):
        rc, keys, log = self.run_guard([self.MAIN], 'wg_home; wg_key_home A', mark="PICKER")
        self.assertEqual(rc, 4); self.assertEqual(keys, []); self.assertIn("picker", log)
        rc, keys, log = self.run_guard([self.QA], 'wg_window "/r/one.sfc"; wg_key_win A', popup="/r/two.sfc")
        self.assertEqual(rc, 4); self.assertEqual(keys, [])

    def test_main_window_key_works_with_a_panel_open_and_aborts_elsewhere(self):
        # 725b: wg_key_main - the B that closes the R1 panel: pressed while the confirmed main window holds the focus even when
        # the mark no longer says HOME; another window in front (game window, quick settings) = ABORT, nothing pressed.
        body = 'wg_home; echo "QUICK 1" > $F/voltcap_qa_screen; wg_key_main B'
        rc, keys, log = self.run_guard([self.QA], body, ty="BASE_APPLICATION")   # abc1 = the QA app's main window here
        self.assertEqual(rc, 0, log); self.assertEqual(keys, ["keyevent KEYCODE_BUTTON_B"])
        shade = "Window{77 u0 NotificationShade}"
        rc, keys, log = self.run_guard([self.QA, self.QA, shade], body, ty="BASE_APPLICATION")   # wg_home reads the focus twice
        self.assertEqual(rc, 4); self.assertEqual(keys, []); self.assertIn("quick settings", log)
        rc, keys, log = self.run_guard([self.QA], 'wg_key_main B')   # no confirmed main window: never a yes
        self.assertEqual(rc, 4); self.assertEqual(keys, [])

    def test_p2review_home_keys_go_through_the_guard(self):
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        self.assertIn("k_home() { gate; wg_key_home $1; }", src)
        self.assertIn("k_home_any() { gate; wg_key_main $1; }", src)

    def test_navigation_scripts_press_keys_only_through_the_guard(self):
        for name in ("nav682j.sh", "p2review.sh"):
            src = open(os.path.join(self.DEV, name)).read()
            self.assertNotIn("input keyevent KEYCODE_BUTTON", src, name + " presses a button around the guard")
            self.assertIn("winguard.sh", src)
            # (682r) the window is closed by a checked closewin (B while the window holds the focus, until QaClip says none
            # is open) - never two blind B presses
            self.assertNotIn("k BUTTON_B 1.2; k BUTTON_B 1.4", src)
            self.assertIn("closewin", src)

    def test_emulator_trial_pushes_what_p2review_sources_682r(self):
        # (682r, run 44339661824: winguard.sh was not pushed - p2review's "." on it ended the run before its first log line)
        src = open(os.path.join(self.DEV, "p2review.sh")).read()
        trial = open(os.path.join(os.path.dirname(self.DEV), "emulator", "run_trial.sh")).read()
        push = next(l for l in trial.splitlines() if l.startswith("for f in ") and "p2review.sh" in l)
        for dep in ("winguard.sh", "rec.sh"):
            if dep in src: self.assertIn(dep, push, dep + " sourced by p2review.sh but not pushed to the emulator")

class TestGfxDelta682ag(unittest.TestCase):
    """682ag: the walk's frame times are the difference of two read-only gfxinfo dumps - never gfxinfo reset (it aborted the QA
    app in hwui on the KONKR, run kg13)."""
    DUMP = ("** Graphics info for pid 1 [com.shelf.launcher.qa] **\nStats since: 1ns\nTotal frames rendered: {f}\n"
            "Janky frames: {j} (x%)\n90th percentile: 9ms\nHISTOGRAM: 5ms={a} 6ms=0 10ms={b} 20ms={c} 50ms={d}\n")

    def setUp(self):
        sys.path.insert(0, TOOLS)
        import gfxdelta
        self.g = gfxdelta

    def test_the_walk_is_after_minus_before(self):
        b = self.g.parse(self.DUMP.format(f=100, j=10, a=50, b=30, c=15, d=5))
        a = self.g.parse(self.DUMP.format(f=200, j=30, a=80, b=60, c=40, d=20))
        s = self.g.summary(self.g.delta(b, a))
        self.assertEqual(100, s["frames"]); self.assertEqual(20.0, s["janky_pct"])
        self.assertEqual(10, s["p50"]); self.assertEqual(50, s["p90"])

    def test_a_restarted_process_counts_from_zero(self):
        b = self.g.parse(self.DUMP.format(f=500, j=10, a=490, b=0, c=10, d=0))
        a = self.g.parse(self.DUMP.format(f=40, j=4, a=30, b=6, c=4, d=0))
        self.assertEqual(40, self.g.summary(self.g.delta(b, a))["frames"])

    def test_p2review_never_resets_gfxinfo(self):
        src = open(os.path.join(os.path.dirname(TOOLS), "device", "p2review.sh")).read()
        code = "\n".join(l for l in src.splitlines() if not l.lstrip().startswith("#"))
        self.assertNotIn("gfxinfo $P reset", code)
        self.assertIn("_walk_gfx0.txt", code)

    def test_detail_splits_ui_thread_and_gpu(self):
        d0 = self.DUMP.format(f=100, j=10, a=50, b=30, c=15, d=5) + "Number Slow UI thread: 7\nGPU HISTOGRAM: 1ms=10 3ms=80 12ms=10\n"
        d1 = self.DUMP.format(f=200, j=30, a=80, b=60, c=40, d=20) + "Number Slow UI thread: 27\nGPU HISTOGRAM: 1ms=10 3ms=120 12ms=70\n"
        s = self.g.detail(self.g.delta(self.g.parse(d0), self.g.parse(d1)))
        self.assertEqual(20, s["slow_ui"]); self.assertEqual(12, s["gpu_p90"]); self.assertIsNone(s["slow_draw"])

    def test_a_dump_without_gpu_counters_reports_none(self):
        s = self.g.detail(self.g.delta(None, self.g.parse(self.DUMP.format(f=10, j=1, a=9, b=1, c=0, d=0))))
        self.assertNotIn("gpu_p50", s); self.assertIsNone(s["slow_ui"])


class TestRow714Grader717a(unittest.TestCase):
    """717a: row714.py grades the Tile home Row place / round buttons' spot run (HW-24 714a) from the QA app's rowtile lines;
    a lost spot FAILs, an old build without the line is INFRA, never PASS."""
    LOG = ["target: serial=X model=GT78 package=com.shelf.launcher.qa versionName=0.6.74 scale=off real_pid=4242",
           "expect s1 none MIDDLE:0.3000,0.2000", "expect s2 0.3000,0.2000 -",
           "restore: OK 120 settings", "real_after=4242 fatal=0", "DONE"]
    ROWS = ["E VoltcapQA: 1 rowtile TILES MIDDLE->TOP spot=ROW shortcuts=none kept=MIDDLE:0.3000,0.2000",
            "E VoltcapQA: 2 rowtile TILES TOP->MIDDLE spot=ROW shortcuts=0.3000,0.2000 kept=-"]

    def _grade(self, log, rows):
        import tempfile
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import row714
        d = tempfile.mkdtemp()
        open(os.path.join(d, "log.txt"), "w").write("\n".join(log) + "\n")
        if rows is not None:
            open(os.path.join(d, "rowtile.txt"), "w").write("\n".join(rows) + "\n")
        return row714.grade(d)[1]

    def test_spot_back_at_its_place_passes(self):
        self.assertEqual(self._grade(self.LOG, self.ROWS), "PASS")

    def test_spot_lost_fails(self):
        lost = [self.ROWS[0], self.ROWS[1].replace("shortcuts=0.3000,0.2000", "shortcuts=none")]
        self.assertEqual(self._grade(self.LOG, lost), "FAIL")

    def test_old_build_or_wrong_setup_is_infra(self):
        self.assertEqual(self._grade(self.LOG, []), "INFRA")
        self.assertEqual(self._grade(self.LOG, None), "INFRA")
        classic = [r.replace("TILES", "CLASSIC") for r in self.ROWS]
        self.assertEqual(self._grade(self.LOG, classic), "INFRA")

    def test_bad_restore_or_production_touched_fails(self):
        self.assertEqual(self._grade([l.replace("OK 120", "MISMATCH 3") for l in self.LOG], self.ROWS), "FAIL")
        self.assertEqual(self._grade([l.replace("real_after=4242", "real_after=5151") for l in self.LOG], self.ROWS), "FAIL")

    def test_script_never_opens_r1_and_targets_the_qa_app(self):
        with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "device", "row714.sh")) as f:
            sh = f.read()
        self.assertIn("P=com.shelf.launcher.qa;", sh)
        self.assertNotIn("BUTTON_R1", sh)
        self.assertNotIn("input tap", sh)
        keys = [ln for ln in sh.splitlines() if "input keyevent" in ln]
        self.assertTrue(keys and all("gate; input keyevent KEYCODE_BUTTON_B" in ln for ln in keys))
        self.assertLess(sh.index("voltcap_test_snapshot save"), sh.index("voltcap_test_pref"))
        self.assertIn("voltcap_test_snapshot restore", sh)



class TestRow714NextPress718a(unittest.TestCase):
    """718a: row714.sh's NEXT steps (one press of the Row tile, the exact R1 handler) are graded on the place they land on:
    a press that skips a place in the tile's own cycle FAILs even with the right spots."""
    LOG = ["target: serial=X model=GT78 package=com.shelf.launcher.qa versionName=0.6.74 scale=off real_pid=4242",
           "expect s8 0.7000,0.7000 MIDDLE:0.3000,0.2000 BOTTOM", "restore: OK 120 settings", "real_after=4242 fatal=0", "DONE"]
    ROW = "E VoltcapQA: 1 rowtile TILES MIDDLE->BOTTOM spot=ROW shortcuts=0.7000,0.7000 kept=MIDDLE:0.3000,0.2000"

    def test_press_lands_on_the_next_place(self):
        g = TestRow714Grader717a._grade
        self.assertEqual(g(self, self.LOG, [self.ROW]), "PASS")
        self.assertEqual(g(self, self.LOG, [self.ROW.replace("->BOTTOM", "->TOP")]), "FAIL")

    def test_script_presses_round_the_whole_cycle(self):
        with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "device", "row714.sh")) as f:
            nxt = [ln.split()[-1] for ln in f.read().splitlines() if ln.startswith("dock ") and " NEXT " in ln]
        self.assertEqual(nxt, ["BOTTOM", "TOP", "MIDDLE"])

class TestRow716Grader719a(unittest.TestCase):
    """719a: row716.py grades 716a's real combination (game header + info / news + every category + a song in the bar's
    player): a column under the status bar FAILs, a combination that did not apply or an old build is INFRA, never PASS."""
    LOG = ["target: serial=X model=GT78 package=com.shelf.launcher.qa versionName=0.6.74 scale=font=1.3 real_pid=4242",
           "expect b1 MIDDLE off", "expect c1 MIDDLE on", "expect c3 TOP on",
           "restore: OK 120 settings", "real_after=4242 fatal=0", "DONE"]
    ROWS = ["E VoltcapQA: 1 rowcol CLASSIC MIDDLE top=120.0 bottom=330.0 bar=40.0 screen=448.0 legend=on header=off info=OFF cats=FULL player=off",
            "E VoltcapQA: 2 rowcombo on header=true info=BOTH",
            "E VoltcapQA: 3 rowcol CLASSIC MIDDLE top=44.0 bottom=420.0 bar=44.0 screen=448.0 legend=on header=on info=BOTH cats=FULL player=on",
            "E VoltcapQA: 4 rowcol CLASSIC TOP top=8.0 bottom=400.0 bar=0.0 screen=448.0 legend=on header=on info=BOTH cats=FULL player=on"]

    def _grade(self, log, rows):
        import tempfile
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import row716
        d = tempfile.mkdtemp()
        open(os.path.join(d, "log.txt"), "w").write("\n".join(log) + "\n")
        if rows is not None:
            open(os.path.join(d, "rowcol.txt"), "w").write("\n".join(rows) + "\n")
        return row716.grade(d)[1]

    def test_column_below_the_bar_passes(self):
        self.assertEqual(self._grade(self.LOG, self.ROWS), "PASS")

    def test_column_under_the_bar_fails(self):
        under = [r.replace("top=44.0 bottom=420.0", "top=20.0 bottom=396.0") for r in self.ROWS]
        self.assertEqual(self._grade(self.LOG, under), "FAIL")

    def test_tall_column_may_spill_at_the_bottom(self):
        tall = [r.replace("top=44.0 bottom=420.0", "top=44.0 bottom=470.0") for r in self.ROWS]
        self.assertEqual(self._grade(self.LOG, tall), "PASS")

    def test_combo_missing_old_build_or_wrong_layout_is_infra(self):
        self.assertEqual(self._grade(self.LOG, [r.replace("player=on", "player=off") for r in self.ROWS]), "INFRA")
        self.assertEqual(self._grade(self.LOG, [self.ROWS[0]]), "INFRA")
        self.assertEqual(self._grade(self.LOG, None), "INFRA")
        self.assertEqual(self._grade(self.LOG, [r.replace("CLASSIC", "TILES") for r in self.ROWS]), "INFRA")

    def test_682ar_a_line_left_over_before_the_first_step_is_skipped(self):
        # (x1.3 on the KONKR / RP Classic: the scale change logged one rowcol of the place the home came back at)
        extra = ["E VoltcapQA: 0 rowcol CLASSIC BOTTOM top=119.3 bottom=426.7 bar=36.0 screen=448.0 legend=off header=on info=OFF cats=FULL player=off"]
        self.assertEqual(self._grade(self.LOG, extra + self.ROWS), "PASS")
        # (but a wrong place is never skipped into a pass: the steps' own lines must be there)
        self.assertEqual(self._grade(self.LOG, extra + [r.replace("MIDDLE", "BOTTOM") for r in self.ROWS]), "INFRA")

    def test_bad_restore_or_production_touched_fails(self):
        self.assertEqual(self._grade([l.replace("OK 120", "MISMATCH 3") for l in self.LOG], self.ROWS), "FAIL")
        self.assertEqual(self._grade([l.replace("real_after=4242", "real_after=5151") for l in self.LOG], self.ROWS), "FAIL")

    def test_script_targets_the_qa_app_and_never_opens_r1(self):
        with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "device", "row716.sh")) as f:
            sh = f.read()
        self.assertIn("P=com.shelf.launcher.qa;", sh)
        self.assertNotIn("BUTTON_R1", sh)
        self.assertNotIn("input tap", sh)
        keys = [ln for ln in sh.splitlines() if "input keyevent" in ln]
        self.assertTrue(keys and all("gate; input keyevent KEYCODE_BUTTON_B" in ln for ln in keys))
        self.assertLess(sh.index("voltcap_test_snapshot save"), sh.index("A --es voltcap_test_rowcombo on"))
        self.assertLess(sh.index("A --es voltcap_test_rowcombo off"), sh.index("A --es voltcap_test_snapshot restore"))


class TestPlay720Grader720a(unittest.TestCase):
    """720a: play720.py grades the real Edit Home D-pad move of the Voltcap row's added Play part (715a): a D-pad that goes the
    wrong way, a move that does not save / undo / reset, or a key that misses Play FAILs; setup that did not apply, an old
    build or a safety STOP is INFRA, never PASS. The script presses D-pad keys in Edit Home only on its EDIT mark, never A."""
    LOG = ["target: serial=X model=GT78 package=com.shelf.launcher.qa versionName=0.6.74 scale=off real_pid=4242"] + \
          ["expect " + e for e in ["r1 above", "r2 zone", "r3 edit", "r4 live+5", "r5 below", "r6 zone", "r7 live-1",
                                   "r8 kept", "r9 kept", "r10 reset", "r11 above", "r12 zone"]] + \
          ["restore: OK 120 settings", "real_after=4242 fatal=0", "DONE"]
    H = "E VoltcapQA: 1 reach CLASSIC dock=%s header=off added=yes saved=%s live=%s drawn=%s above=%s up=%s down=%s buttons=1 zone=%s edit=%s"
    ROWS = [H % ("MIDDLE", "0.440", "none", "0.440", "true", "HEADER", "-", "none", "off"),
            H % ("MIDDLE", "0.440", "none", "0.440", "true", "HEADER", "-", "HEADER", "off"),
            H % ("MIDDLE", "0.440", "0.440", "0.440", "true", "HEADER", "-", "none", "on"),
            H % ("MIDDLE", "0.440", "0.540", "0.540", "false", "-", "HEADER", "none", "on"),
            H % ("MIDDLE", "0.540", "none", "0.540", "false", "-", "HEADER", "none", "off"),
            H % ("MIDDLE", "0.540", "none", "0.540", "false", "-", "HEADER", "HEADER", "off"),
            H % ("MIDDLE", "0.540", "0.520", "0.520", "false", "-", "HEADER", "none", "on"),
            H % ("MIDDLE", "0.540", "none", "0.540", "false", "-", "HEADER", "none", "off"),
            H % ("MIDDLE", "0.540", "none", "0.540", "false", "-", "HEADER", "none", "off"),
            H % ("MIDDLE", "none", "none", "0.120", "true", "HEADER", "-", "none", "off"),
            H % ("TOP", "none", "none", "0.120", "true", "HEADER", "-", "none", "off"),
            H % ("TOP", "none", "none", "0.120", "true", "HEADER", "-", "HEADER", "off")]

    def _grade(self, log, rows):
        import tempfile
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "tools"))
        import play720
        d = tempfile.mkdtemp()
        open(os.path.join(d, "log.txt"), "w").write("\n".join(log) + "\n")
        if rows is not None:
            open(os.path.join(d, "reach.txt"), "w").write("\n".join(rows) + "\n")
        return play720.grade(d)[1]

    def _with(self, i, row):
        r = list(self.ROWS); r[i] = row; return r

    def test_good_run_passes(self):
        self.assertEqual(self._grade(self.LOG, self.ROWS), "PASS")

    def test_682ar_a_line_from_before_the_setup_is_skipped(self):
        pre = self.H.replace("header=off added=yes", "header=on added=no") % (
            "BOTTOM", "none", "none", "none", "true", "HEADER", "-", "none", "off")
        self.assertEqual(self._grade(self.LOG, [pre] + self.ROWS), "PASS")
        # (a setup that never applied stays INFRA)
        self.assertEqual(self._grade(self.LOG, [pre] + [pre] * 12), "INFRA")

    def test_682ar_undo_presses_are_spaced_past_the_hold_window(self):
        with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "device", "play720.sh")) as f:
            sh = f.read()
        self.assertIn("ek DPAD_UP; sleep 0.8; ek DPAD_UP; sleep 0.8; ek BUTTON_Y", sh)

    def test_dpad_going_the_wrong_way_fails(self):
        # 715a's bug: Play drawn below, the D-pad still goes up.
        self.assertEqual(self._grade(self.LOG, self._with(4, self.ROWS[4].replace("above=false up=- down=HEADER", "above=true up=HEADER down=-"))), "FAIL")
        # Row at the top, Play above: the key did not reach it.
        self.assertEqual(self._grade(self.LOG, self._with(11, self.ROWS[11].replace("zone=HEADER", "zone=none"))), "FAIL")

    def test_move_save_undo_reset_are_checked(self):
        self.assertEqual(self._grade(self.LOG, self._with(3, self.ROWS[3].replace("live=0.540", "live=0.500"))), "FAIL")
        self.assertEqual(self._grade(self.LOG, self._with(4, self.ROWS[4].replace("saved=0.540", "saved=0.440").replace("drawn=0.540", "drawn=0.560"))), "FAIL")
        self.assertEqual(self._grade(self.LOG, self._with(6, self.ROWS[6].replace("live=0.520", "live=0.500"))), "FAIL")
        self.assertEqual(self._grade(self.LOG, self._with(8, self.ROWS[8].replace("saved=0.540", "saved=0.500"))), "FAIL")
        self.assertEqual(self._grade(self.LOG, self._with(9, self.ROWS[9].replace("saved=none", "saved=0.540"))), "FAIL")

    def test_setup_missing_old_build_or_stop_is_infra(self):
        self.assertEqual(self._grade(self.LOG, [r.replace("header=off", "header=on") for r in self.ROWS]), "INFRA")
        self.assertEqual(self._grade(self.LOG, self.ROWS[:3]), "INFRA")
        self.assertEqual(self._grade(self.LOG, None), "INFRA")
        self.assertEqual(self._grade(self.LOG[:4] + ["STOP Edit Home not open on CLASSIC:h_play", "DONE"], self.ROWS[:3]), "INFRA")

    def test_bad_restore_or_production_touched_fails(self):
        self.assertEqual(self._grade([l.replace("OK 120", "MISMATCH 3") for l in self.LOG], self.ROWS), "FAIL")
        self.assertEqual(self._grade([l.replace("real_after=4242", "real_after=5151") for l in self.LOG], self.ROWS), "FAIL")

    def test_script_presses_edit_keys_only_in_edit_home_and_never_a(self):
        with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "device", "play720.sh")) as f:
            sh = f.read()
        self.assertIn("P=com.shelf.launcher.qa;", sh)
        for bad in ("BUTTON_A", "DPAD_CENTER", "KEYCODE_ENTER", "BUTTON_R1", "input tap", "input swipe"):
            self.assertNotIn(bad, sh)
        keys = [ln for ln in sh.splitlines() if "input keyevent" in ln]
        # only three places press keys: the picker's B, ek (Edit Home open on the Play part) and hk (Edit Home closed)
        self.assertEqual(len(keys), 3)
        self.assertTrue(any(ln.startswith("ek()") and '"EDIT $ID"' in ln for ln in keys))
        self.assertTrue(any(ln.startswith("hk()") and '"HOME"' in ln for ln in keys))
        body = sh.split("logcat -c", 1)[1]
        self.assertNotIn("input keyevent", body)
        self.assertLess(sh.index("voltcap_test_snapshot save"), sh.index('voltcap_test_pref "home_header=false"'))
        self.assertLess(sh.index("E open; E select:$ID"), sh.index("ek DPAD_DOWN"))
        self.assertLess(sh.rindex(" ek "), sh.index("voltcap_test_snapshot restore"))


class TestSb2Run797(unittest.TestCase):
    """797 (D439 / D440b): the cold suite pulls each sample's stall stacks ('<run>_cold1_...'), and core runs as two halves,
    each in a fresh QA-app process, every layout exactly once, the second half without the G / Twin shots the first took."""
    def setUp(self):
        self.run_sh = open(os.path.join(TOOLS, "sb2run.sh"), encoding="utf-8").read()
        self.sess = open(os.path.join(os.path.dirname(HERE), "device", "sb2session.sh"), encoding="utf-8").read()

    def _list(self, name):
        import re
        return re.search(r'^%s="([^"]*)"' % name, self.run_sh, re.M).group(1).split()

    def test_core_halves_cover_every_layout_once(self):
        a, b, core = self._list("CORE_A"), self._list("CORE_B"), self._list("CORE")
        self.assertEqual(sorted(a + b), sorted(core))
        self.assertFalse(set(a) & set(b))
        self.assertIn('stills core "$CORE_A"; fresh core2 && stills core2 "$CORE_B" 0 1', self.run_sh)

    def test_second_half_skips_extra_shots(self):
        self.assertIn("NOEXTRA=${4:-0}", self.run_sh)
        for exp in ("man_expect $run G_$g", "man_expect $run TWIN_ICONS_badges_$s"):
            line = [l for l in self.sess.splitlines() if exp in l][0]
            self.assertIn('[ "$NOEXTRA" = 1 ] ||', line)
        self.assertLess(self.sess.index('if [ "$NOEXTRA" != 1 ]; then'), self.sess.index("shot G_$g"))

    def test_green_core_stills_on_games_page_d408(self):
        # 797 (D408): the GREENCORE stills are taken on the GAMES page (a fresh process opens MENU), set before the first shot
        loop = self.sess[self.sess.index("for L in $LAYOUTS; do\n  $A --es voltcap_test_layout"):]
        self.assertLess(loop.index('[ "$L" = GREENCORE ] && { $A --es voltcap_test_gcpage GAMES'), loop.index("shot ${L}_on_x10"))

    def test_green_core_menu_stills_d422(self):
        # 800 (D422): the MENU page is captured again beside the GAMES stills, expected in the manifest, graded as GREENCORE
        import sys; sys.path.insert(0, TOOLS); import runcheck
        self.assertEqual(runcheck.expected_layout("GREENCORE_menu_on_x13"), "GREENCORE")
        self.assertEqual(runcheck.expected_layout("GREENCORE_menu_off_x10"), "GREENCORE")
        self.assertEqual(runcheck.expected_layout("GREENCORE_on_x13"), "GREENCORE")
        for m in ("menu_on_x10", "menu_on_x13"):
            self.assertIn("shot GREENCORE_" + m, self.sess)
        self.assertIn('for m in menu_on_x10 menu_on_x13; do man_expect $run GREENCORE_$m', self.sess)
        menu = self.sess.index("voltcap_test_gcpage MENU")
        self.assertLess(menu, self.sess.index("shot GREENCORE_menu_on_x10"))

    def test_pages_walk_asks_twice_for_a_dump_d443(self):
        # 800 (D443): a lost QaClip request is asked for once more before "dump missing" (one per shot, after the first wait)
        p2 = open(os.path.join(os.path.dirname(HERE), "device", "p2review.sh"), encoding="utf-8").read()
        shot = p2[p2.index("shot() {"):p2.index('log "dump missing: $1"; }')]
        self.assertEqual(shot.count('echo "${TAG}_$1" > $F/qa_clip_req'), 2)
        self.assertLess(shot.index("-lt 40"), shot.index("-lt 25"))

    def test_recheck_suite_800(self):
        # 800: the short re-run - the three layouts the 799 FAILs were on, stills graded as every stills suite
        self.assertIn('recheck) stills recheck "HERO TWIN_ICONS GREENCORE" 0 1 ;;', self.run_sh)
        self.assertIn("recheck all1", self.run_sh)

    def test_long271_suite_805(self):
        # 805 (A6 / D271): the very-long-name window check - the 13 scenes D271 fixed, x1.3, names=long, graded by popclip
        self.assertIn('L271="ARCADE BOX CAMERA CUSTOM FILESELECT MAGAZINE NIGHT PANELS SHOP STORAGE TERMINAL TV ORBIT"', self.run_sh)
        self.assertIn("QA_FIXTURE='names=long,art=covers,meta=real' sh pop529.sh run", self.run_sh)
        self.assertIn("long271) long271 ;;", self.run_sh)
        pop = open(os.path.join(os.path.dirname(HERE), "device", "pop529.sh"), encoding="utf-8").read()
        self.assertIn('voltcap_test_fixture "${QA_FIXTURE:-names=real,art=covers,meta=real}"', pop)

    def test_status_bar_2_only_806(self):
        # 806: Status Bar 2.0 is the only status bar - the stills never switch a preview and never take "off" (today's band) shots
        self.assertNotIn("status_v2_preview", self.sess)
        self.assertNotIn("off_x10", self.sess)
        self.assertIn("for m in on_x10 on_x13 on_x13c; do man_expect", self.sess)
        prep = open(os.path.join(TOOLS, "ownerprep.sh"), encoding="utf-8").read()
        self.assertNotIn("status_v2_preview", prep)
        # Channel with its own "Status bar" option on is captured (the floating cluster that replaced its band), and graded as CHAN
        self.assertIn("for m in bar_on_x10 bar_on_x13 bar_on_x13c; do man_expect $run CHAN_$m", self.sess)
        self.assertLess(self.sess.index('"chan_status_bar=true"'), self.sess.index("shot CHAN_bar_on_x10"))
        self.assertLess(self.sess.index("shot CHAN_bar_on_x13c"), self.sess.index('"chan_status_bar=false"'))
        import sys; sys.path.insert(0, TOOLS); import runcheck
        self.assertEqual(runcheck.expected_layout("CHAN_bar_on_x13"), "CHAN")

    def test_prefs806_grades_the_migration(self):
        # 806: the device check of Features.migrateStatusBar2 - the QA app's own settings dump
        import sys, tempfile, json as _j; sys.path.insert(0, TOOLS); import prefs806
        d = tempfile.mkdtemp()
        def run(obj):
            p = os.path.join(d, "p.json"); _j.dump(obj, open(p, "w")); return [r.status for r in prefs806.check(p)]
        self.assertEqual(run({"voltcap_features": {"status_mode": "s:ALWAYS", "status_v2_reveal": "i:6"}}), ["PASS", "PASS", "PASS"])
        self.assertIn("FAIL", run({"voltcap_features": {"status_mode": "s:ALWAYS", "status_v2_preview": "b:true"}}))
        self.assertEqual(run({"appearance": {}}), ["INFRA"])
        self.assertEqual([r.status for r in prefs806.check(os.path.join(d, "missing.json"))], ["INFRA"])
        self.assertIn('prefs806) adb -s "$S" shell "am start -n com.shelf.launcher.qa/', self.run_sh)

    def test_cold_pulls_each_sample(self):
        self.assertIn('for i in 1 2 3; do pullrun "${RUN}_cold$i"; done', self.run_sh)
        self.assertNotIn('pullrun "${RUN}_cold"\n', self.run_sh + "\n")

    def test_qafresh_waits_out_the_early_home_d435(self):
        # 797 (D435, the owner's fix kept): HOME written ~1 s after a fresh start, the picker ~3 s - qafresh waits for the QA
        # window's focus and for HOME to hold before wg_pass_picker, which presses at most one B on PICKER
        q = open(os.path.join(os.path.dirname(HERE), "device", "qafresh.sh"), encoding="utf-8").read()
        hold = q.index('while [ $i -lt 12 ] && [ "$(wg_mark)" = HOME ]')
        self.assertLess(q.index("wg_focus"), hold)
        self.assertLess(hold, q.index("\nwg_pass_picker"))
        self.assertNotIn("com.shelf.launcher/", q.replace("com.shelf.launcher/com.shelf", ""))


class TestTools801(unittest.TestCase):
    """801: D434 - a badge covers only its own tile's words (the RP Classic Consoles picker over a dimmed card was read as covered);
    ownerprep.sh - the owner's hands-on checks prepared by intents to the QA app only."""
    def _badge_run(self, texts):
        import subprocess, tempfile, json as _j
        d = tempfile.mkdtemp(); f = os.path.join(d, "x_home.json")
        with open(f, "w") as fh:
            _j.dump({"screen": [1240, 1080], "density": 2.0, "windows": [{"nodes": [], "texts": texts,
                     "badgeTiles": [{"lane": "a", "full": [632, 354, 242, 336], "shown": [632, 354, 242, 336]}],
                     "badges": [{"kind": "CONSOLE", "lane": "a", "full": [641, 363, 182, 36], "shown": [641, 363, 182, 36], "placed": True},
                                {"kind": "PROGRESS", "lane": "a", "full": [766, 411, 98, 36], "shown": [766, 411, 98, 36], "placed": True}]}]}, fh)
        return subprocess.run([sys.executable, "-I", os.path.join(TOOLS, "badgecheck.py"), f], capture_output=True, text=True)

    def test_a_badge_covers_only_its_own_tiles_words_d434(self):
        # the device's numbers (pop10 batch 3 CONSOLES_OWN_after): the picker's 'Android games' over a dimmed card's PROGRESS badge
        over = {"text": "Android games", "full": [633, 410, 165, 76], "shown": [633, 410, 165, 76], "placed": True}
        self.assertEqual(self._badge_run([dict(over, tile="")]).returncode, 0)   # in no tile: another layer
        self.assertEqual(self._badge_run([dict(over, tile="b")]).returncode, 0)  # another tile's words
        mine = self._badge_run([dict(over, tile="a")])                            # the tile's own words: still FAIL
        self.assertEqual(mine.returncode, 1, mine.stdout); self.assertIn("covers text", mine.stdout)
        self.assertEqual(self._badge_run([over]).returncode, 1)                   # a dump from before 801: as before

    def test_ownerprep_is_level1_only(self):
        s = open(os.path.join(TOOLS, "ownerprep.sh"), encoding="utf-8").read()
        body = s[s.index("export MSYS_NO_PATHCONV"):]
        self.assertLess(body.index("guard.js check-target"), body.index("adb -s"))
        self.assertIn("P=com.shelf.launcher.qa", body)
        self.assertNotIn("com.shelf.launcher/", body.replace("$P/com.shelf.launcher.MainActivity", ""))
        keys = [l for l in body.splitlines() if "input keyevent" in l or "input tap" in l or "input swipe" in l]
        self.assertEqual(len(keys), 1); self.assertIn("mWakefulness=Awake || input keyevent KEYCODE_WAKEUP", keys[0])
        self.assertIn("[ -f $F/ownerprep_snapshot ] || { $A --es voltcap_test_snapshot save", body)
        self.assertIn("voltcap_test_snapshot restore", body[body.index('if [ "$C" = restore ]'):])
        self.assertIn('*[!A-Z_]*) echo "STOP', body)  # a layout name only - nothing else reaches the shell


class TestAligncheck814(unittest.TestCase):
    """814 (owner 3 Dec): the home's text column and the row's first card share one left edge - the KONKR x1.0 Classic numbers
    on 812 (title 24 px, card 9 px at density 1.5 = 10 dp apart) FAIL, the same edge PASSES, a deliberate indent is SKIP."""
    def _run(self, text_x, card_x, tile=""):
        import tempfile, json as _j
        d = tempfile.mkdtemp(); f = os.path.join(d, "x_CLASSIC_on_x10.json")
        with open(f, "w") as fh:
            _j.dump({"screen": [960, 640], "density": 1.5, "windows": [{"focus": True, "nodes": [],
                     "statusBars": [{"full": [586, 9, 356, 39], "shown": [586, 9, 356, 39]}],
                     "texts": [{"text": "Shadow Of The Colossus", "full": [text_x, 242, 337, 35], "shown": [text_x, 242, 337, 35], "tile": tile, "scroll": False},
                               {"text": "All", "full": [30, 404, 26, 21], "shown": [30, 404, 26, 21], "tile": "", "scroll": True}],
                     "badgeTiles": [{"lane": "a", "full": [card_x, 433, 437, 204], "shown": [card_x, 433, 437, 204]}]}]}, fh)
        return subprocess.run([sys.executable, "-I", os.path.join(TOOLS, "aligncheck.py"), f], capture_output=True, text=True)

    def test_near_miss_fails_shared_edge_passes(self):
        r = self._run(24, 9); self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("10.0 dp apart", r.stdout)
        self.assertEqual(self._run(24, 24).returncode, 0)
        self.assertEqual(self._run(24, 26).returncode, 0)          # 1.3 dp: the same edge
        self.assertEqual(self._run(24, 120).returncode, 3)         # 64 dp: a deliberate indent - SKIP, nothing graded
        self.assertIn("SKIP", self._run(24, 120).stdout)
        self.assertEqual(self._run(24, 9, tile="a").returncode, 3)  # only a tile's own words: nothing graded


class TestAligncheckEdges815(unittest.TestCase):
    """815 (D496): the dump's "edges" - the Console hub's category pill counts at its own edge (not its text, a pill's padding in),
    a Hero tile at its frame (not the picture inside it). KONKR x1.0 on 814: pill 17 px, text 28 px, tile picture 35 px."""
    def _run(self, pill_x, frame_x, art_x):
        import tempfile, json as _j
        d = tempfile.mkdtemp(); f = os.path.join(d, "x_HERO_TILES_on_x10.json")
        with open(f, "w") as fh:
            _j.dump({"screen": [960, 640], "density": 1.5, "windows": [{"focus": True, "nodes": [], "statusBars": [],
                     "texts": [{"text": "All games", "full": [pill_x + 11, 24, 116, 32], "shown": [pill_x + 11, 24, 116, 32], "tile": "", "scroll": False}],
                     "edges": [{"what": "category", "shown": [pill_x, 16, 138, 48]}, {"what": "tile", "shown": [frame_x, 318, 94, 94]}],
                     "badgeTiles": [{"lane": "a", "full": [art_x, 323, 84, 84], "shown": [art_x, 323, 84, 84]}]}]}, fh)
        return subprocess.run([sys.executable, "-I", os.path.join(TOOLS, "aligncheck.py"), f], capture_output=True, text=True)

    def test_edges_are_graded_not_the_words_or_pictures_inside(self):
        self.assertEqual(self._run(17, 18, 23).returncode, 0, self._run(17, 18, 23).stdout)   # 815: pill and frame on one edge
        r = self._run(17, 31, 35); self.assertEqual(r.returncode, 1, r.stdout); self.assertIn("9.3 dp apart", r.stdout)  # 814

    def test_only_channels_centred_grid_is_deliberate_815b(self):
        # owner 3 Dec: Channel's centred grid stays - DELIBERATE, never PASS; the same offset on any other layout still FAILs
        import tempfile, json as _j
        def run(layout):
            d = tempfile.mkdtemp(); f = os.path.join(d, "x_%s_on_x13.json" % layout)
            with open(f, "w") as fh:
                _j.dump({"screen": [960, 640], "density": 1.5, "homeLayout": layout, "windows": [{"focus": True, "nodes": [], "statusBars": [],
                         "texts": [{"text": "All games", "full": [16, 24, 116, 32], "shown": [16, 24, 116, 32], "tile": "", "scroll": False}],
                         "badgeTiles": [{"lane": "a", "full": [21, 323, 84, 84], "shown": [21, 323, 84, 84]}]}]}, fh)
            return subprocess.run([sys.executable, "-I", os.path.join(TOOLS, "aligncheck.py"), f], capture_output=True, text=True)
        r = run("CHAN"); self.assertIn("[DELIBERATE]", r.stdout); self.assertNotIn("[PASS]", r.stdout); self.assertEqual(r.returncode, 3, r.stdout)
        r = run("HUB"); self.assertIn("[FAIL]", r.stdout); self.assertEqual(r.returncode, 1, r.stdout)


class TestReleaseService819(unittest.TestCase):
    """D518: v0.7.1 shipped without the service's address and asked users for a ScreenScraper developer ID."""
    def setUp(self):
        import importlib.util
        root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..")
        self.root = root
        spec = importlib.util.spec_from_file_location("apk_secret_scan", os.path.join(root, "tools", "release", "apk_secret_scan.py"))
        self.m = importlib.util.module_from_spec(spec); spec.loader.exec_module(self.m)

    def test_missing_or_staging_address_fails(self):
        self.assertFalse(self.m.has_service(b"dex @voltcap-service https://api.screenscraper.fr/api2/"))
        self.assertFalse(self.m.has_service(b"x https://voltcap-api-staging.example.workers.dev y"))
        self.assertTrue(self.m.has_service(b"x https://voltcap-api.example.workers.dev y"))

    def test_own_address_from_the_properties_file(self):
        self.assertTrue(self.m.has_service(b"x https://api.example.org y", "https://api.example.org/"))
        self.assertFalse(self.m.has_service(b"x https://old.example.workers.dev y", "https://api.example.org"))

    def test_release_build_stops_without_it(self):
        with open(os.path.join(self.root, "app", "build.gradle.kts"), encoding="utf-8") as f: s = f.read()
        self.assertIn("packageRelease", s); self.assertIn("voltcapNoService", s)


class TestHomes821(unittest.TestCase):
    """821: the home tour of the real app - every layout from the source, and nothing missing ever graded PASS."""
    def setUp(self):
        import homes821
        self.m = homes821
        self.out = tempfile.mkdtemp(); self.addCleanup(shutil.rmtree, self.out, True)
        self.run_dir = os.path.join(self.out, "raw", "h821p1"); os.makedirs(self.run_dir)

    def make(self, log="CLASSIC done\nrun done fatal=0\nDONE\nrestore verify: OK 1\n", skip=None, shown="CLASSIC"):
        with open(os.path.join(self.run_dir, "log.txt"), "w") as f: f.write(log)
        for s in self.m.SHOTS:
            if s != skip: open(os.path.join(self.run_dir, f"CLASSIC_{s}.png"), "wb").close()
        with open(os.path.join(self.run_dir, "h821p1_CLASSIC_1first.json"), "w") as f: json.dump({"homeLayout": shown}, f)
        return self.m.grade(self.out, ["CLASSIC"])[0]

    def test_layout_list_comes_from_the_source(self):
        l = self.m.layouts(); self.assertEqual(len(l), len(set(l))); self.assertGreaterEqual(len(l), 53); self.assertIn("CLASSIC", l); self.assertIn("ARTLIB", l)

    def test_whole_walk_passes_and_gaps_do_not(self):
        self.assertEqual(self.make(), "PASS")
        self.assertEqual(self.make(log="CLASSIC done\nrun done fatal=1\nrestore verify: OK\n"), "FAIL")
        self.assertEqual(self.make(log="STOP the QA app lost the focus\nDONE\n"), "NOT TESTED")
        self.assertEqual(self.make(shown="GRID"), "NOT TESTED")

    def test_missing_picture_is_not_tested(self):
        self.assertEqual(self.make(skip="5win"), "NOT TESTED")
        self.assertEqual(self.m.grade(tempfile.gettempdir() + "/nothing821", ["CLASSIC"])[0], "NOT TESTED")


class TestReleaseCi821(unittest.TestCase):
    """821: the GitHub release build (tools/release/ci_release.py, release-build.yml, setup_release_ci.ps1) fails closed."""

    @classmethod
    def setUpClass(cls):
        import importlib.util
        cls.root = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", ".."))
        spec = importlib.util.spec_from_file_location("ci_release", os.path.join(cls.root, "tools", "release", "ci_release.py"))
        cls.m = importlib.util.module_from_spec(spec); spec.loader.exec_module(cls.m)
        cls.yml = open(os.path.join(cls.root, ".github", "workflows", "release-build.yml"), encoding="utf-8").read()
        cls.ps1 = open(os.path.join(cls.root, "tools", "release", "setup_release_ci.ps1"), encoding="utf-8").read()

    def test_version_and_notes_of_this_tree(self):
        name, code = self.m.gradle_version(open(os.path.join(self.root, "app", "build.gradle.kts"), encoding="utf-8").read())
        self.assertRegex(name, r"^\d+\.\d+\.\d+$")
        self.assertGreater(code, 82)
        n = self.m.user_notes(open(self.m.notes_path(name), encoding="utf-8").read())
        self.assertNotIn("Before it can be published", n)
        self.assertIn("### Fixed", n)
        with self.assertRaises(SystemExit):
            self.m.user_notes("# nothing\n## Other\ntext")

    def test_only_green_commits(self):
        ok = [{"name": n, "status": "completed", "conclusion": "success"} for n in self.m.CI_CHECKS]
        self.assertEqual(self.m.ci_problems(ok), [])
        self.assertEqual(len(self.m.ci_problems([])), len(self.m.CI_CHECKS))
        self.assertTrue(self.m.ci_problems([dict(ok[0], conclusion="failure")] + ok))  # the newest run counts
        self.assertTrue(self.m.ci_problems([dict(ok[0], status="in_progress", conclusion=None)] + ok))
        names = [re.search(r"^name: (.*)$", open(f, encoding="utf-8").read(), re.M).group(1).strip()
                 for f in glob.glob(os.path.join(self.root, ".github", "workflows", "*.yml"))]
        for n in self.m.CI_CHECKS:
            self.assertIn(n, names)

    def test_identity(self):
        i = {"package": "com.shelf.launcher", "versionName": "0.7.2", "versionCode": 83, "debuggable": False}
        self.assertEqual(self.m.identity_problems(i, self.m.SIGNER, "0.7.2", 83), [])
        for bad in (dict(i, package="com.shelf.launcher.qa"), dict(i, versionCode=82), dict(i, debuggable=True)):
            self.assertTrue(self.m.identity_problems(bad, self.m.SIGNER, "0.7.2", 83))
        self.assertTrue(self.m.identity_problems(i, "00" * 32, "0.7.2", 83))
        self.assertTrue(self.m.identity_problems(i, None, "0.7.2", 83))

    def test_the_draft_takes_only_the_checked_files(self):
        with tempfile.TemporaryDirectory() as d:
            for n in ("Voltcap-0.7.2-compat.apk", "Voltcap-0.7.2.apk"):
                open(os.path.join(d, n), "w").write(n)
            open(os.path.join(d, "notes.md"), "w").write("x")
            with open(os.path.join(d, "SHA256SUMS.txt"), "w") as f:
                for n in ("Voltcap-0.7.2-compat.apk", "Voltcap-0.7.2.apk"):
                    f.write(f"{self.m.sha256(os.path.join(d, n))}  {n}\n")
            self.assertEqual(self.m.verify(d), 0)
            open(os.path.join(d, "extra.apk"), "w").write("x")
            self.assertEqual(self.m.verify(d), 1)
            os.remove(os.path.join(d, "extra.apk"))
            open(os.path.join(d, "Voltcap-0.7.2.apk"), "a").write("changed")
            self.assertEqual(self.m.verify(d), 1)

    def test_the_key_stays_behind_the_owners_approval(self):
        y = self.yml
        on = y[y.index("\non:"):y.index("\npermissions:")]
        self.assertIn("workflow_dispatch", on)
        for t in ("push", "pull_request", "schedule", "workflow_run"):
            self.assertNotRegex(on, rf"(?m)^\s+{t}")
        build = y[y.index("\n  build:"):y.index("\n  draft:")]
        self.assertIn("environment: voltcap-release", build)
        self.assertNotIn("secrets.", y.replace(build, "").split("\njobs:")[1])  # no other job sees a secret
        self.assertNotIn("contents: write", build)
        self.assertNotIn("cache", build.replace("--no-build-cache", ""))
        self.assertIn("if: always()", build)
        self.assertIn("--draft", y)
        self.assertNotIn("voltcapCiWithoutDiscord", y)
        for u in re.findall(r"uses: (\S+)", y):
            self.assertRegex(u, r"^actions/[a-z-]+@[0-9a-f]{40}$")
        self.assertNotRegex(y, r"run:[^\n]*\$\{\{ *inputs")  # typed text never becomes part of a command

    def test_one_variant_at_a_time(self):
        # D555: both variants in one Gradle run compile side by side in one heap - the first release build on GitHub ran out of memory
        runs = [l for l in self.yml.splitlines() if "gradlew" in l]
        self.assertEqual([re.findall(r":app:assemble(\w+)", l) for l in runs], [["Release"], ["Compat"]])
        self.assertNotIn("clean", runs[1])  # the first APK is still there when the files are collected
        for l in runs:
            self.assertIn("--no-build-cache", l)
            self.assertIn("-Pkotlin.daemon.jvmargs=-Xmx6g", l)

    def test_the_setup_checks_the_protection_first(self):
        s = self.ps1
        self.assertLess(s.index("Is it really protected?"), s.index("gh release upload"))
        self.assertLess(s.index("it doesn't wait for your approval"), s.index("gh secret set"))
        self.assertLess(s.index("is not private - nothing was uploaded"), s.index("gh release upload"))
        for m in re.findall(r"gh secret set[^\n]*", s):
            self.assertIn("--env $envName", m)
        self.assertNotRegex(s, r"--body \$(tok|value|p)")  # never on a command line


class TestMuseum911(unittest.TestCase):
    """911: the museum run's grader never turns a missing step into a PASS."""
    GOOD = ("x opened: room=0 drawn=40 pace=16.0 mirror=true full=true ready=true x=1 z=1 sheet=none exhibits=12 list=false\nx after three R1: room=1 drawn=50 ready=true x=2 z=-5\nx A: sheet=card exhibits=12 list=false\nx X: sheet=guide0 exhibits=12\nx moving: room=1 drawn=70 ready=true x=2 z=-9\nx D-pad up held: room=1 drawn=90 ready=true x=2 z=-10\nx LIGHT: room=1 pace=30.1 full=false ready=true\nx FULL: room=1 pace=16.1 full=true ready=true\nx rest: drawn 90 -> 90 in 6 s\n"
            "x back from Home: room=1 drawn=9 ready=true x=1\nx closed: lines 12 -> 12\nx run done fatal=0\nDONE\n")
    SHOTS = dict.fromkeys(("1in", "1still", "2turned", "3third", "4card", "5volt", "6map", "8closed", "9LIGHT", "9FULL"), 600_000)

    def setUp(self):
        import museum911
        self.g = lambda log, shots=None: {n: r for n, r, _ in museum911.grade(log, self.SHOTS if shots is None else shots)}

    def test_good(self):
        self.assertEqual({"PASS"}, set(self.g(self.GOOD).values()))

    def test_each_fault_shows(self):
        self.assertEqual("FAIL", self.g(self.GOOD.replace("90 -> 90", "90 -> 400"))["nothing drawn at rest"])
        self.assertEqual("FAIL", self.g(self.GOOD.replace("12 -> 12", "12 -> 15"))["stops when closed"])
        self.assertEqual("FAIL", self.g(self.GOOD.replace("fatal=0", "fatal=1"))["no crash"])
        self.assertEqual("FAIL", self.g(self.GOOD.replace("DONE\n", ""))["run"])
        self.assertEqual("FAIL", self.g(self.GOOD, {"1in": 600_000})["pictures"])
        self.assertEqual("NOT TESTED", self.g(re.sub("x back.*\n", "", self.GOOD))["comes back from Home"])
        self.assertEqual("FAIL", self.g("")["run"])
        self.assertEqual("FAIL", self.g(self.GOOD, {**self.SHOTS, "1still": 30_000})["the room is there by itself"])
        self.assertEqual("NOT TESTED", self.g(self.GOOD, {k: v for k, v in self.SHOTS.items() if k != "1still"})["the room is there by itself"])
        empty = self.GOOD.replace("exhibits=12", "exhibits=0").replace("after three R1: room=1 drawn=50 ready=true x=2 z=-5", "after three R1: room=0 drawn=50 ready=true x=1 z=1").replace("A: sheet=card", "A: sheet=none")
        for n in ("exhibits hang", "R1 walks to exhibits", "A opens the card"): self.assertEqual("FAIL", self.g(empty)[n])
        self.assertEqual("FAIL", self.g(self.GOOD.replace("x=2 z=-10", "x=2 z=-9"))["D-pad walks"])


if __name__ == "__main__":
    unittest.main(verbosity=2)
