"""Self-test for tools/cloud/hw_handoff.py (run: python3 tools/cloud/test_hw_handoff.py)."""
import datetime as dt
import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hw_handoff as h  # noqa: E402

QUEUE = """# Hardware QA requests
## Format
### HW-<n> <title> - OPEN
### HW-2 Two - OPEN
- Tests: two.sh
### HW-12 Twelve - DONE
- Tests: twelve.sh
## Next section
not part of HW-12
"""
DEVS = [{"name": "KONKR (GT78)", "serial": "BW0306N230000845"}, {"name": "Retroid Pocket Classic", "serial": "MC9"},
        {"name": "AYN Thor", "serial": "3140972f"}]


class Sections(unittest.TestCase):
    def test_exact_id_not_prefix(self):
        secs, missing = h.hw_sections(QUEUE, ["HW-1", "HW-12"])
        self.assertEqual(missing, ["HW-1"])  # HW-1 must not match HW-12
        self.assertEqual(len(secs), 1)
        self.assertIn("twelve.sh", secs[0])
        self.assertNotIn("not part of HW-12", secs[0])

    def test_order_kept(self):
        secs, _ = h.hw_sections(QUEUE, ["HW-12", "HW-2"])
        self.assertTrue(secs[0].startswith("### HW-12") and secs[1].startswith("### HW-2"))


class Devices(unittest.TestCase):
    def test_aliases_and_dedupe(self):
        rows, unknown = h.device_rows(["KONKR", "GT78", "RP Classic", "thor", "3140972f", "Pixel"], DEVS)
        self.assertEqual([d["serial"] for d in rows], ["BW0306N230000845", "MC9", "3140972f"])
        self.assertEqual(unknown, ["Pixel"])


class Packet(unittest.TestCase):
    def text(self, **kw):
        base = dict(branch="claude/x", sha="a" * 40, subject="s", hw_text=["### HW-2 Two"], missing=[], devs=DEVS[:1],
                    unknown=[], apk_sha=None, ci_run=None, draft=False, now=dt.datetime(2026, 11, 29))
        base.update(kw)
        return h.packet(**base)

    def test_names_exact_commit_artifact_and_qa_only(self):
        t = self.text(apk_sha="b" * 64, ci_run="123")
        self.assertIn("a" * 40, t)
        self.assertIn("qa-device-apk-" + "a" * 40, t)
        self.assertIn("b" * 64, t)
        self.assertIn("actions/runs/123", t)
        self.assertIn("LEVEL 1 - QA APP only", t)
        self.assertIn("Never main", t)
        # the real app is only ever named as something never to touch
        for line in t.splitlines():
            if "`com.shelf.launcher`" in line:
                self.assertIn("Never", line)

    def test_build_commit_and_checkout_commit_d443(self):
        # 800 (D443): the APK's artifact is the build commit's; the PC checks out the later commit that has its ledger row
        t = self.text(sha="c" * 40, build="a" * 40, apk_sha="b" * 64)
        self.assertIn("qa-device-apk-" + "a" * 40, t)
        self.assertIn("git checkout --detach " + "c" * 40, t)
        self.assertNotIn("git checkout --detach " + "a" * 40, t)
        self.assertIn("ledger row", t)
        self.assertIn("release-qa-aaaaaaa/", t)
        self.assertIn("qa-apk/aaaaaaa", t)

    def test_draft_is_marked(self):
        self.assertIn("DRAFT - NOT TESTABLE", self.text(draft=True).splitlines()[0])


if __name__ == "__main__":
    unittest.main()
