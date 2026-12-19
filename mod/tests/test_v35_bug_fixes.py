"""Regression checks for the targeted 3.5.0 settings and typing fixes."""
import pathlib
import subprocess
import tempfile
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[2]
MODULE = ROOT / "mod" / "103-v35-settings-search-typing.sh"


class V35BugFixesTest(unittest.TestCase):
    def test_search_icon_and_typing_dismissal_are_applied_idempotently(self):
        with tempfile.TemporaryDirectory() as directory:
            root = pathlib.Path(directory) / "TMessagesProj/src/main"
            html = root / "assets/telegyou/index.html"
            settings = root / "java/org/telegram/ui/SettingsActivity.java"
            typing = root / "java/org/telegram/ui/TelegyouTyping.java"
            chat = root / "java/org/telegram/ui/ChatActivity.java"
            for path in (html, settings, typing, chat):
                path.parent.mkdir(parents=True, exist_ok=True)
            html.write_text('''<html><head><style>body{color:white}
.scroll-area { flex: 1; overflow-y: auto; }
</style></head><body>
<div id="app">
        <button class="bell-btn" onclick="openNotifications()">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>
          ${state.notifs.length ? '<span class="bell-dot"></span>' : ''}
        </button>
</div></body></html>''', encoding="utf-8")
            settings.write_text("R.drawable.settings_telegyou", encoding="utf-8")
            typing.write_text("    private static void remember(int account, long userId, String name, String kind, long time) throws Exception {\n    }\n", encoding="utf-8")
            chat.write_text("    public void onResume() {\n        super.onResume();\n    }\n", encoding="utf-8")

            first = subprocess.run(["bash", str(MODULE)], cwd=directory, capture_output=True, text=True)
            self.assertEqual(first.returncode, 0, first.stdout + first.stderr)
            page = html.read_text(encoding="utf-8")
            self.assertIn("settings-search-btn", page)
            self.assertIn("nativeOpen('more')", page)
            self.assertIn("min-height: 0; /* telegyou:v35-settings-scroll */", page)
            self.assertNotIn('onclick="openNotifications()"', page)
            self.assertIn("R.drawable.telegyou_notify", settings.read_text(encoding="utf-8"))
            self.assertIn("onChatOpened(currentAccount, getDialogId())", chat.read_text(encoding="utf-8"))
            self.assertIn("ACTIVE.remove(i)", typing.read_text(encoding="utf-8"))

            second = subprocess.run(["bash", str(MODULE)], cwd=directory, capture_output=True, text=True)
            self.assertEqual(second.returncode, 0, second.stdout + second.stderr)
            self.assertEqual(page, html.read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main()
