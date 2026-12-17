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

    def test_brand_text_module_does_not_rewrite_typefaces(self):
        brand_text = read("mod/late/10-brand-text.sh")
        self.assertIn("TelegyouBrand.java", brand_text)
        self.assertIn("getStringV2Telegyou", brand_text)
        self.assertNotIn("Typeface", brand_text)
        self.assertNotIn("setTypeface", brand_text)
        self.assertNotIn("glob", brand_text)

    def test_web_home_routes_deleted_and_more_taps_explicitly(self):
        webview = read("mod/049-settings-webview.sh")
        layout = read("mod/085-settings-layout.sh")
        self.assertIn("document.addEventListener('click', function (e)", webview)
        self.assertIn("route === 'tab:deleted'", webview)
        self.assertIn("switchTab(1);", webview)
        self.assertIn("old_deleted_tile = '<div class=\"tile-card\" onclick=\"switchTab(1)\">'", layout)
        self.assertIn('data-tgy-route="tab:deleted"', layout)
        self.assertIn('data-tgy-route="more"', layout)
        self.assertIn("${T('Ещё')}", layout)
        self.assertIn('presentFragment(new TelegyouSettingsFragment());', layout)
        self.assertIn('presentFragment(new TelegyouSecurityFragment());', layout)

    def test_channel_calendar_icon_is_larger_lower_and_opens_date(self):
        patch = read("mod/096-channel-join-date.sh")
        self.assertIn("ImageView.ScaleType.FIT_CENTER", patch)
        self.assertIn("AndroidUtilities.dp(7)", patch)
        self.assertIn("calendarIcon.setTranslationY(AndroidUtilities.dp(5))", patch)
        self.assertIn("detailCell.setImageClickListener(v -> showTelegyouJoinDate())", patch)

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
