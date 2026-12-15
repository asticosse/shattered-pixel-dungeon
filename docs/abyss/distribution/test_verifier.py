"""Essais sur un dépôt éphémère, sans lire les réglages Git personnels."""
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

from verifier import ABOUT, REQUIRED

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]


class TestSources(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.repo = Path(tmp.name)
        self.env = dict(PATH=os.environ["PATH"], HOME=tmp.name, GIT_CONFIG_NOSYSTEM="1",
                        GIT_ALLOW_PROTOCOL="", LC_ALL="C")
        self.git("init", "-q", "--object-format=sha1")
        for path in REQUIRED | {"core/src/main/assets/example"}:
            self.write(path, (ROOT / path).read_bytes() if path in
                       ("LICENSE.txt", ABOUT, "README.md", "core/build.gradle",
                        "android/build.gradle", "build.gradle") else b"fixture")
        self.sha = self.commit()

    def git(self, *args):
        return subprocess.check_output(["git", *args], cwd=self.repo, env=self.env).decode().strip()

    def write(self, name, data):
        file = self.repo / name
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_bytes(data)

    def commit(self):
        self.git("add", "-A")
        self.git("-c", "user.name=Test", "-c", "user.email=test@example.invalid",
                 "commit", "-qm", "test")
        return self.git("rev-parse", "HEAD")

    def check(self, sha, failure=None):
        result = subprocess.run([sys.executable, str(HERE / "verifier.py"), sha],
                                cwd=self.repo, env=self.env, capture_output=True, text=True)
        if failure:
            self.assertNotEqual(result.returncode, 0)
            self.assertIn(failure, result.stderr)
            self.assertEqual(result.stdout, "")
        else:
            self.assertEqual(result.returncode, 0, result.stderr)
        return result.stdout

    def test_revision(self):
        report = self.check(self.sha)
        self.assertEqual(json.loads(report)["commit"], self.sha)
        self.assertEqual(json.loads(report)["count"], len(REQUIRED) + 1)
        self.write("LICENSE.txt", b"modified")
        self.check(self.commit(), "Licence différente")
        self.assertEqual(report, self.check(self.sha))
        self.check("HEAD", "SHA-1")

    def test_credits(self):
        self.write(ABOUT, (ROOT / ABOUT).read_bytes().replace(b"_Watabou_", b""))
        self.check(self.commit(), "Watabou")

    def test_generator(self):
        (self.repo / "docs/abyss/art/AbyssArt.java").unlink()
        self.check(self.commit(), "AbyssArt.java")

    def test_signing(self):
        self.write("example.jks", b"fixture")
        self.check(self.commit(), "sensible")

    def test_pointer(self):
        self.write("asset", b"version https://git-lfs.github.com/spec/v1")
        self.check(self.commit(), "LFS")

    def test_link(self):
        (self.repo / "link").symlink_to("README.md")
        self.check(self.commit(), "Lien")


if __name__ == "__main__":
    unittest.main()
