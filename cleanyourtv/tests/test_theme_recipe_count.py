"""The theme workflows record the maintenance required by the guide's theme count."""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


class RecipeTest(unittest.TestCase):
    def test_each_theme_recipe_asks_for_the_count_in_the_guide(self):
        recipes = ("docs/workflows/theme.md", "themes/README.md", "themes/CREATE_A_THEME.md")
        for recipe in recipes:
            with self.subTest(recipe=recipe):
                body = (ROOT / recipe).read_text(encoding="utf-8")
                self.assertRegex(body, r"(?is)bump the count in the Themes feature row.{0,100}GUIDE\.md")
