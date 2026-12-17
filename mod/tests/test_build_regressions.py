"""Regression checks for Java compile failures found in GitHub Actions."""
import pathlib
import re
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[2]


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


class BuildRegressionTest(unittest.TestCase):
    def test_web_fragment_gets_only_one_light_status_bar_override(self):
        webview = read("mod/049-settings-webview.sh")
        appearance = read("mod/058-appearance-editor.sh")

        # 049 creates the fragment; 058 adds the dynamic light/dark status bar
        # behavior. Keeping an override in both templates produces duplicate
        # methods after the ordered modules are applied.
        self.assertNotIn("public boolean isLightStatusBar()", webview)
        self.assertEqual(appearance.count("public boolean isLightStatusBar()"), 1)
        self.assertIn("return lightPage;", appearance)

    def test_brand_font_rewrite_handles_fully_qualified_typeface(self):
        brand_font = read("mod/late/10-brand-font.sh")
        replacement = '"org.telegram.messenger.AndroidUtilities.bold()"'
        self.assertIn('s.replace("android.graphics.Typeface.DEFAULT_BOLD", ' + replacement + ')', brand_font)
        self.assertIn('t.replace("Typeface.DEFAULT_BOLD", ' + replacement + ')', brand_font)

    def test_folder_chip_drawing_keeps_indicator_coordinates_as_floats(self):
        expressive = read("mod/java/TelegyouExpressive.java")
        module = read("mod/093-m3-expressive-overhaul.sh")
        signature = re.search(
            r"drawFolderChips\(Canvas canvas, android\.view\.ViewGroup listView, "
            r"(.*?)\)\s*\{",
            expressive,
        )
        self.assertIsNotNone(signature)
        self.assertRegex(signature.group(1), r"float indicatorX, float indicatorW")
        self.assertIn(
            "drawFolderChips(canvas, listView, indicatorX, indicatorWidth, add, dp(TAB_INTERNAL_PADDING))",
            module,
        )


if __name__ == "__main__":
    unittest.main()
