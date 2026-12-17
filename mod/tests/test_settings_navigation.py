"""Regression checks for the Telegyou settings WebView navigation."""
import pathlib
import re
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[2]


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


class SettingsNavigationTest(unittest.TestCase):
    def test_deleted_settings_tab_is_reachable_from_home_and_dock(self):
        webview = read("mod/049-settings-webview.sh")
        html_match = re.search(
            r'cat > "\$M/assets/telegyou/index\.html" <<\'TGYHTML\'\n(.*?)\nTGYHTML',
            webview,
            re.DOTALL,
        )
        self.assertIsNotNone(html_match, "settings HTML template is missing")
        html = html_match.group(1)

        # Both visible entry points must select the same deleted-settings tab.
        self.assertIn('data-tab="1" onclick="switchTab(1)"', html)
        self.assertIn('<div class="tile-card" onclick="switchTab(1)">', html)
        self.assertIn("} else if (state.tab === 1) {", html)
        self.assertRegex(html, r"function switchTab\(idx\)\s*\{[^}]*state\.tab = idx;[^}]*render\(\);")

    def test_more_route_opens_additional_settings_and_has_svg_icon(self):
        layout = read("mod/085-settings-layout.sh")
        settings = read("mod/java/TelegyouSettingsFragment.java")
        self.assertIn('data-tgy-route="more"', layout)
        self.assertIn('<svg width="20" height="20"', layout)
        self.assertIn('presentFragment(new TelegyouSettingsFragment());', layout)
        for title in ("Показатель даты", "Прокси и VPN", "Статистика", "Питомец"):
            self.assertIn(title, settings)
        self.assertNotIn("TelegyouSecurityFragment", settings)
        self.assertNotIn("TelegyouLookFragment", settings)

    def test_legacy_more_route_survives_settings_layout_rewrite(self):
        layout = read("mod/085-settings-layout.sh")
        route_start = layout.index("NEW = '''} else if")
        route_patch = layout[route_start:]
        replacement = re.search(r"\bNEW = '''(.*?)'''", route_patch, re.DOTALL)
        self.assertIsNotNone(replacement, "settings route replacement is missing")
        routes = replacement.group(1)

        # 085 replaces the base more-route block with individual routes. Keep
        # the old destination too, so stale/legacy callers don't become no-ops.
        self.assertIn('"deleted".equals(page) || "deleted_messages".equals(page)', routes)
        self.assertIn('"security".equals(page)', routes)
        self.assertIn('"more".equals(page)', routes)
        self.assertIn("presentFragment(new TelegyouSettingsFragment());", routes)

        base = read("mod/049-settings-webview.sh")
        self.assertIn('if ("more".equals(page)) {', base)
        self.assertIn("presentFragment(new TelegyouSettingsFragment());", base)


if __name__ == "__main__":
    unittest.main()
