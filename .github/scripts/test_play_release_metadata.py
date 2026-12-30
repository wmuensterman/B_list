import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

from play_release_metadata import release_notes, version_code


class ReleaseMetadataTests(unittest.TestCase):
    def test_version_codes_increase_for_runs_and_attempts(self):
        self.assertEqual(version_code("21", "1", "1"), 122)
        self.assertLess(version_code("21", "1", "99"), version_code("21", "2", "1"))

    def test_invalid_or_exhausted_version_codes_fail(self):
        for values in [("-1", "1", "1"), ("21", "0", "1"), ("21", "1", "100"),
                       ("2100000000", "1", "1"), ("nope", "1", "1")]:
            with self.subTest(values=values), self.assertRaises(ValueError):
                version_code(*values)

    def test_release_notes_include_subjects_and_reject_empty(self):
        self.assertEqual(release_notes(["Fix sorting", "Add icons"]), "- Fix sorting\n- Add icons")
        with self.assertRaises(ValueError):
            release_notes([" ", ""])

    def test_release_notes_limit_utf16_without_splitting_emoji(self):
        notes = release_notes(["🚀" * 300])
        self.assertLessEqual(len(notes.encode("utf-16-le")) // 2, 500)
        self.assertTrue(notes.endswith("…"))

    def test_push_writes_notes_for_all_new_commits(self):
        script = Path(__file__).with_name("play_release_metadata.py").resolve()
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)

            def git(*args):
                return subprocess.check_output(
                    ["git", "-C", temp, *args], text=True, stderr=subprocess.PIPE
                ).strip()

            git("init", "-q")
            git("config", "user.name", "Test")
            git("config", "user.email", "test@example.invalid")
            git("commit", "--allow-empty", "-qm", "Old release")
            before = git("rev-parse", "HEAD")
            git("commit", "--allow-empty", "-qm", "Fix sorting")
            git("commit", "--allow-empty", "-qm", "Add icons")
            event = root / "event.json"
            event.write_text(json.dumps({"before": before}), encoding="utf-8")
            output = root / "output"
            env = dict(os.environ, PLAY_VERSION_CODE_BASE="21", GITHUB_RUN_NUMBER="2",
                       GITHUB_RUN_ATTEMPT="1", GITHUB_EVENT_PATH=str(event),
                       GITHUB_SHA=git("rev-parse", "HEAD"), RUNNER_TEMP=temp,
                       GITHUB_OUTPUT=str(output))
            subprocess.run([sys.executable, str(script)], cwd=temp, env=env, check=True)
            self.assertEqual((root / "play-whatsnew" / "whatsnew-en-US").read_text(),
                             "- Fix sorting\n- Add icons")
            self.assertEqual(output.read_text(), "version_code=222\n")

            event.write_text("{}", encoding="utf-8")
            env["GITHUB_RUN_ATTEMPT"] = "2"
            subprocess.run([sys.executable, str(script)], cwd=temp, env=env, check=True)
            self.assertEqual((root / "play-whatsnew" / "whatsnew-en-US").read_text(),
                             "- Add icons")
            self.assertTrue(output.read_text().endswith("version_code=223\n"))

            env["PLAY_VERSION_CODE_BASE"] = ""
            failed = subprocess.run([sys.executable, str(script)], cwd=temp, env=env,
                                    capture_output=True, text=True)
            self.assertNotEqual(failed.returncode, 0)
            self.assertIn("Set the PLAY_VERSION_CODE_BASE", failed.stderr)


if __name__ == "__main__":
    unittest.main()
