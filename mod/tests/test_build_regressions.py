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

    def test_profile_date_is_a_subtitle_and_calendar_row_is_removed(self):
        patch = read("mod/096-channel-join-date.sh")
        self.assertIn("onlineTextView.setMaxLines(2)", patch)
        self.assertIn("telegyouDateLine", patch)
        self.assertIn("Подписался", patch)
        self.assertIn("Зашёл", patch)
        self.assertIn("Начало переписки", patch)
        self.assertNotIn("R.drawable.msg_calendar", patch)
        self.assertNotIn("telegyouJoinDateRow", patch)

    def test_proxy_page_opens_android_vpn_settings_instead_of_faking_a_toggle(self):
        proxy = read("mod/038-proxy-ui.sh")
        self.assertIn('return "Прокси и VPN";', proxy)
        self.assertIn("Settings.ACTION_VPN_SETTINGS", proxy)
        self.assertIn("NetworkCapabilities.TRANSPORT_VPN", proxy)
        self.assertIn('systemVpnActive() ? "VPN включён · настройки" : "Включить VPN"', proxy)
        self.assertIn("VPN подключается средствами Android", proxy)

    def test_m3_switch_preserves_the_active_dark_or_light_theme(self):
        switch = read("mod/java/TelegyouDesignSwitch.java")
        self.assertIn("restoreM3BaseThemeIfNeeded();", switch)
        self.assertNotIn('applyAsset("expressive.attheme"', switch)
        self.assertIn('Theme.getTheme(systemDark ? "Dark Blue" : "Blue")', switch)

    def test_custom_garland_editor_does_not_stack_or_duplicate_unplaced_wires(self):
        garland = read("mod/java/TelegyouGarland.java")
        self.assertIn("private static View activeHangEditor;", garland)
        self.assertIn("activeHangEditor.bringToFront();", garland)
        self.assertIn("if (now - lastAddClick[0] < 450)", garland)
        self.assertIn("boolean untouched = !last.anchored", garland)
        self.assertIn("activeHangEditor = null;", garland)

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
