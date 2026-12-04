"""The Settings long-press menu is written down where a reader is sent for it.

Clicking Settings opens the TV's settings. Holding OK opens the launcher's menu.
Read its row labels from the code and string resources to check the launcher guide.

Run from the repository root: python3 -m unittest discover -s tests -v
"""
import html
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN_ACTIVITY = ROOT / "launcher" / "app" / "src" / "main" / "java" / "com" / "gathin" / "tvhome" / "MainActivity.java"
STRINGS = ROOT / "launcher" / "app" / "src" / "main" / "res" / "values" / "strings.xml"
GUIDE = ROOT / "docs" / "launcher.md"

METHOD = "private void showSettingsMenu()"
BLOCK = "## Launcher settings and the default home"
# A row can use a fixed resource or select between two labels with a condition.
ROW = re.compile(r"addSettingsMenuRow\(\s*rows,\s*popup,\s*"
                 r"(?:[^,?]+\?\s*)?R\.string\.([a-z_]+)(?:\s*:\s*R\.string\.([a-z_]+))?\s*,")


def method_body(text, name=METHOD):
    """The lines of the method whose declaration starts with `name`, up to its closing brace."""
    lines = text.split("\n")
    start = next((i for i, line in enumerate(lines) if line.strip().startswith(name)), None)
    if start is None:
        return ""
    for i in range(start + 1, len(lines)):
        if lines[i] == "    }":          # the method's own closing brace, not a nested block
            return "\n".join(lines[start + 1:i])
    return "\n".join(lines[start + 1:])


def without_comments(body):
    """The body with `//` comments dropped, so a row that was commented out is not a row."""
    return "\n".join(line.split("//", 1)[0] for line in body.split("\n"))


def menu_rows(body):
    """The string resources the menu adds a row for, in the order the menu adds them."""
    return [label for pair in ROW.findall(without_comments(body)) for label in pair if label]


def string_text(name, xml):
    """What R.string.<name> says in the default (English) strings.xml."""
    match = re.search(r'<string\s+name="%s"[^>]*>(.*?)</string>' % re.escape(name), xml, re.S)
    if match is None:
        raise AssertionError(
            f"the Settings menu names a row R.string.{name} that values/strings.xml does not define")
    return html.unescape(match.group(1)).strip()


def settings_block(text):
    """The docs/launcher.md section that answers how to reach the launcher's and the TV's settings."""
    start = text.find(BLOCK + "\n")
    if start < 0:
        return ""
    end = text.find("\n## ", start + len(BLOCK))
    return text[start:end if end > 0 else len(text)]


class SettingsMenuDocumentedTest(unittest.TestCase):
    def setUp(self):
        self.body = method_body(MAIN_ACTIVITY.read_text(encoding="utf-8"))
        self.xml = STRINGS.read_text(encoding="utf-8")
        self.block = settings_block(GUIDE.read_text(encoding="utf-8"))

    def test_every_menu_row_is_named_in_the_readme_block(self):
        rows = menu_rows(self.body)
        self.assertGreaterEqual(len(rows), 4, "read no rows out of showSettingsMenu(): the reader is broken")
        self.assertTrue(self.block, f"docs/launcher.md has no {BLOCK} section")
        for name in rows:
            with self.subTest(row=name):
                text = string_text(name, self.xml)
                self.assertIn(text, self.block,
                              f"the Settings menu's {text!r} row (R.string.{name}) is not in docs/launcher.md")


class MenuReaderTest(unittest.TestCase):
    """The reader above, against code written here, so a broken one fails instead of passing quietly."""

    def test_a_wrapped_call_is_one_row(self):
        body = """        if (moduleCards) addSettingsMenuRow(rows, popup, R.string.module_cards, () -> {
            openSomething();
        });"""
        self.assertEqual(menu_rows(body), ["module_cards"])

    def test_a_commented_out_row_is_not_a_row(self):
        body = """        // addSettingsMenuRow(rows, popup, R.string.module_cards, this::showModuleCards);
        addSettingsMenuRow(rows, popup, R.string.reorder, this::toggleReorder);"""
        self.assertEqual(menu_rows(body), ["reorder"])

    def test_a_label_that_is_not_a_string_resource_is_not_a_row(self):
        body = """        addSettingsMenuRow(rows, popup, getString(R.string.reorder), this::toggleReorder);
        addSettingsMenuRow(rows, popup, labels.get(0), this::toggleReorder);"""
        self.assertEqual(menu_rows(body), [])

    def test_the_real_menu_is_read(self):
        body = method_body(MAIN_ACTIVITY.read_text(encoding="utf-8"))
        self.assertEqual(menu_rows(body),
                         ["launcher_settings", "module_cards", "watch_next_hide", "watch_next_show",
                          "hidden_apps", "reorder", "power_menu"])

    def test_a_row_with_no_string_is_reported(self):
        with self.assertRaisesRegex(AssertionError, r"R\.string\.not_a_string"):
            string_text("not_a_string", STRINGS.read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main()
