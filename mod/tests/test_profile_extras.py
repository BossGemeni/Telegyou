"""Regression checks for profile dates and Telegyou's icon-picker entry point."""
import pathlib
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[2]


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


class ProfileExtrasTest(unittest.TestCase):
    def test_profile_dates_are_independently_configurable_and_shown_under_name(self):
        patch = read("mod/096-channel-join-date.sh")
        settings = read("mod/java/TelegyouDateDisplayFragment.java")
        helper = read("mod/java/TelegyouDateDisplay.java")
        self.assertIn("getChannelParticipant(chatForDate, self", patch)
        self.assertIn("setTelegyouDateLine(isGroup ? \"Зашёл\" : \"Подписался\"", patch)
        self.assertIn("getTelegyouOldestMessageDate", patch)
        self.assertIn("onlineTextView.setMaxLines(2)", patch)
        self.assertNotIn("telegyouJoinDateRow", patch)
        self.assertNotIn("R.drawable.msg_calendar", patch)
        self.assertIn("org.telegram.messenger.TelegyouDateDisplay.showPrivate()", patch)
        self.assertIn("org.telegram.messenger.TelegyouDateDisplay.showGroups()", patch)
        self.assertIn("org.telegram.messenger.TelegyouDateDisplay.showChannels()", patch)
        for title in ("Каналы и Telegram-каналы", "Общие чаты", "Личные сообщения"):
            self.assertIn(title, settings)
        for option in ("showChannels", "showGroups", "showPrivate"):
            self.assertIn(option, helper)

    def test_user_info_shows_first_known_message_as_conversation_start(self):
        source = read("mod/java/TelegyouUserInfoFragment.java")
        self.assertIn("MIN(date)", source)
        self.assertIn('TelegyouLang.t("Переписка началась")', source)
        self.assertIn('TelegyouLang.t("Последнее сообщение")', source)

    def test_app_icon_picker_is_only_linked_from_mod_appearance(self):
        native_settings = read("mod/081-icon-settings-integration.sh")
        self.assertIn("telegyou:hideTelegramAppIconSelector", native_settings)
        self.assertIn("appIconSelectorRow = -1;", native_settings)
        self.assertNotIn('"Иконка Telegyou"', native_settings)
        self.assertNotIn("presentFragment(new TelegyouIconFragment())", native_settings)

        appearance = read("mod/035-native-ui-foundation.sh")
        self.assertIn('TelegyouLang.t("Выбрать иконку приложения")', appearance)
        self.assertIn("presentFragment(new TelegyouIconFragment());", appearance)


if __name__ == "__main__":
    unittest.main()
