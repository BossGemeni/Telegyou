"""Regression checks for the snow FPS preference and its effective memory-saver cap."""
import pathlib
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[2]


class SnowFpsSettingsTest(unittest.TestCase):
    def test_setting_is_preserved_and_ui_explains_memory_saver_cap(self):
        snow = (ROOT / "mod/java/TelegyouSnow.java").read_text(encoding="utf-8")
        ui = (ROOT / "mod/035-native-ui-foundation.sh").read_text(encoding="utf-8")
        self.assertIn("public static int snowFpsSetting()", snow)
        self.assertIn("Math.min(24, value)", snow)
        self.assertIn("TelegyouSnow.snowFpsSetting() + \" FPS\"", ui)
        self.assertIn("экономия ограничивает до 24 FPS", ui)
        self.assertIn("org.telegram.messenger.TelegyouMemorySaver.isEnabled()", ui)
        self.assertIn("TelegyouSnow.setSnowFps(rates[which]);", ui)
        self.assertIn("apply(); // refresh the displayed selection", ui)


if __name__ == "__main__":
    unittest.main()
