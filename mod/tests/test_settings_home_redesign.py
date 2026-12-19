"""Regression checks for the Telegyou dashboard and removal of snow from chat-list rows."""
import pathlib
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[2]


class SettingsHomeRedesignTest(unittest.TestCase):
    def test_chat_list_snow_hook_is_removed_but_other_snow_controls_remain(self):
        patch = (ROOT / "mod/066-snow-and-proxy.sh").read_text(encoding="utf-8")
        snow = (ROOT / "mod/java/TelegyouSnow.java").read_text(encoding="utf-8")
        memory = (ROOT / "mod/java/TelegyouMemorySaver.java").read_text(encoding="utf-8")
        self.assertNotIn("drawChatSnow", patch)
        self.assertNotIn("drawChatSnow", snow)
        self.assertNotIn("shedAllChats", memory)
        self.assertIn("snowFps()", snow)
        self.assertIn("drawInputSnow", snow)

    def test_home_entry_uses_fixed_height_native_cards_and_preserves_web_panel(self):
        home = (ROOT / "mod/java/TelegyouHomeFragment.java").read_text(encoding="utf-8")
        module = (ROOT / "mod/104-settings-home-redesign.sh").read_text(encoding="utf-8")
        self.assertIn("TelegyouUi.dp(84)", home)
        self.assertIn("Стиль и чаты", home)
        self.assertIn("new TelegyouWebFragment()", home)
        self.assertIn("presentSettingFragment(new TelegyouHomeFragment());", module)


if __name__ == "__main__":
    unittest.main()
