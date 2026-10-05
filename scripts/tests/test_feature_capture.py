import json
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest


_SCRIPTS = Path(__file__).resolve().parents[2] / "scripts/feature-factory"
sys.path.insert(0, str(_SCRIPTS))

import capture


def _git(root, *arguments):
    subprocess.run(["git", "-C", str(root), *arguments], check=True, capture_output=True)


class ExportTests(unittest.TestCase):

    def test_demo_lands_in_the_main_checkout(self):
        with tempfile.TemporaryDirectory() as directory:
            main = Path(directory).resolve() / "main"
            main.mkdir()
            _git(main, "init", "-q", "-b", "develop")
            _git(main, "-c", "user.name=Test", "-c", "user.email=test@example.com", "commit", "-q", "--allow-empty", "-m", "Base")
            worktree = main / ".claude/worktrees/search"
            _git(main, "worktree", "add", "-q", "-b", "search", str(worktree))
            demo = worktree / "build/feature-factory/search/demo"
            demo.mkdir(parents=True)
            (demo / "index.html").write_text("<title>Search demo</title>\n", encoding="utf-8")

            completed = subprocess.run(
                [sys.executable, str(_SCRIPTS / "capture.py"), "export", str(demo), "--slug", "search"],
                cwd=worktree,
                capture_output=True,
                text=True,
                timeout=60,
            )

            result = json.loads(completed.stdout)
            self.assertEqual(str(main / ".demos/search/index.html"), result["path"])
            self.assertEqual("<title>Search demo</title>\n", (main / ".demos/search/index.html").read_text(encoding="utf-8"))


@unittest.skipUnless(shutil.which("ffmpeg"), "ffmpeg is missing")
class MediaTests(unittest.TestCase):

    def test_video_is_trimmed_and_stills_are_extracted(self):
        with tempfile.TemporaryDirectory() as directory:
            out = Path(directory)
            raw = out / "after-raw.mp4"
            subprocess.run(
                ["ffmpeg", "-y", "-loglevel", "error", "-f", "lavfi", "-i", "testsrc=duration=4:size=1080x1920:rate=10", "-pix_fmt", "yuv420p", str(raw)],
                check=True,
            )

            video, stills = capture.finish_media(raw, out, "after", 2.0)

            duration = subprocess.run(
                ["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", str(video)],
                check=True,
                capture_output=True,
                text=True,
            ).stdout
            width = subprocess.run(
                ["ffprobe", "-v", "error", "-select_streams", "v:0", "-show_entries", "stream=width", "-of", "csv=p=0", str(video)],
                check=True,
                capture_output=True,
                text=True,
            ).stdout
            self.assertAlmostEqual(2.0, float(duration), delta=0.3)
            self.assertEqual("720", width.strip())
            self.assertIn("after-last.png", [still.name for still in stills])
            self.assertIn("after-01.png", [still.name for still in stills])
            self.assertFalse(raw.exists())


if __name__ == "__main__":
    unittest.main()
