"""Ensure local chat wallpaper presets survive Telegram theme palette rebuilds."""
import pathlib
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[2]


class LocalWallpaperThemeSyncTest(unittest.TestCase):
    def test_launch_activity_reapplies_local_wallpaper_after_theme_refresh(self):
        module = (ROOT / "mod/100-v23-local-polish.sh").read_text(encoding="utf-8")
        visual = (ROOT / "mod/java/TelegyouVisualCustomization.java").read_text(encoding="utf-8")
        look = (ROOT / "mod/035-native-ui-foundation.sh").read_text(encoding="utf-8")
        anchor = "NotificationCenter.didSetNewTheme) {\\n            ThemeBind.updateAll();"
        marker = "telegyou:local-chat-wallpaper-on-theme-change"
        call = "TelegyouVisualCustomization.applyLocalWallpaper();"
        self.assertIn(anchor, module)
        self.assertIn(marker, module)
        self.assertIn(call, module)
        self.assertIn('"Тема Telegyou"', visual)
        self.assertIn("first = TelegyouTheme.bgColor();", visual)
        self.assertIn("second = TelegyouTheme.accent();", visual)
        self.assertIn("TelegyouVisualCustomization.applyLocalWallpaper();", look)
        self.assertLess(module.index("theme_anchor ="), module.index("launch.write_text(launch_source"))


if __name__ == "__main__":
    unittest.main()
