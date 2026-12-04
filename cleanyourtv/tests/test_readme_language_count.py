"""Keep the English guide's language count in sync with the launcher."""
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
import gen_tables


class LanguageCountTest(unittest.TestCase):
    def test_guide_states_the_number_of_languages_the_launcher_ships(self):
        guide = (ROOT / "GUIDE.md").read_text(encoding="utf-8")
        count = gen_tables.languages(ROOT)
        self.assertRegex(guide, rf"(?m)^\| \*\*{count} languages\*\* \|")

    def test_the_repository_has_one_project_readme(self):
        self.assertTrue((ROOT.parent / "README.md").is_file())
        self.assertFalse((ROOT / "README.md").exists())
        for folder in (ROOT.parent, ROOT):
            self.assertEqual([], list(folder.glob("README.*.md")))
