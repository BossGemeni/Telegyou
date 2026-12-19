"""Regression guards for local-day streak accounting and recovery windows."""
import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


class StreakTrackingTest(unittest.TestCase):
    def test_both_sides_must_message_on_same_local_day_and_day_is_awarded_once(self):
        source = read("mod/java/TelegyouStreak.java")
        self.assertIn("long day = today();", source)
        self.assertIn("e.meDay == day && e.themDay == day && e.lastDay != day", source)
        self.assertIn("e.meDay = day;", source)
        self.assertIn("e.themDay = day;", source)

    def test_recovery_window_is_five_hours_consistently(self):
        source = read("mod/java/TelegyouStreak.java")
        self.assertIn("RECOVER_WINDOW = 5L * 3600 * 1000", source)
        self.assertIn("не больше 5 часов", source)

    def test_message_count_is_incremented_once_per_record_and_reset_on_new_series(self):
        source = read("mod/java/TelegyouStreak.java")
        on_message = source.split("public static synchronized boolean onMessage", 1)[1].split("/** Завершить текущий", 1)[0]
        self.assertEqual(on_message.count("e.streakMsgs++"), 1)
        self.assertIn("e.streakMsgs = 0;", on_message)
        self.assertNotIn("e.streakMsgs = 1;", on_message)

    def test_outgoing_and_incoming_hooks_are_both_installed(self):
        hooks = read("mod/072-streak-tracking.sh")
        self.assertIn("TelegyouStreak.record(peer, _sn, true)", hooks)
        self.assertIn("TelegyouStreak.record(message.dialog_id, _rn, false)", hooks)
        self.assertIn("!message.out", hooks)

    def test_plane_states_and_animation_are_scoped_to_streak_surfaces(self):
        foundation = read("mod/035-native-ui-foundation.sh")
        menu = read("mod/java/TelegyouStreakListFragment.java")
        detail = read("mod/java/TelegyouStreakFragment.java")
        self.assertIn("0 good, 1 warning, 2 crashed, 3 ended", foundation)
        self.assertIn("flying = false;", foundation)
        self.assertIn("setFlying(active && !broken)", menu)
        self.assertIn("setFlying(active && !broken)", detail)
        self.assertIn("e.endedByUser ? 3 : 2", menu)
        self.assertIn("entry.endedByUser ? 3 : 2", detail)

    def test_streak_detail_includes_local_stats_and_five_second_hold_to_end(self):
        fragment = read("mod/java/TelegyouStreakFragment.java")
        helper = read("mod/java/TelegyouStreak.java")
        self.assertIn("Удерживайте 5 секунд", fragment)
        self.assertIn("held >= 5000L", fragment)
        self.assertIn("Дата начала серии", fragment)
        self.assertIn("Учтено ответов", fragment)
        self.assertIn("Локальный анализ за 14 дней", fragment)
        self.assertIn("Поделиться карточкой стрика", fragment)
        self.assertIn("s.replies++", helper)
        self.assertIn('o.put("replies", s.replies)', helper)
        self.assertIn("remove(sentKey(dialogId))", helper)

    def test_level_milestones_offer_a_local_image_share_card(self):
        streak = read("mod/java/TelegyouStreak.java")
        detail = read("mod/java/TelegyouStreakFragment.java")
        card = read("mod/java/TelegyouStreakShareCard.java")
        self.assertIn("SHARE_LEVELS = {3, 7, 14, 30, 50, 100, 365}", streak)
        self.assertIn("e.pendingShareLevel = level", streak)
        self.assertIn("Поделиться новым уровнем", detail)
        self.assertIn("TelegyouStreakShareCard.share", detail)
        self.assertIn("Bitmap.CompressFormat.PNG", card)
        self.assertIn("FileProvider.getUriForFile", card)
        self.assertIn("Локальная статистика", card)

    def test_profile_and_chat_use_animated_menu_or_static_svg_contextually(self):
        hooks = read("mod/087-request-12-integration.sh")
        streak = read("mod/java/TelegyouStreak.java")
        self.assertIn("new org.telegram.ui.TelegyouPlaneDrawable", hooks)
        self.assertIn("telegyou:streak-chat-title", hooks)
        self.assertIn("new android.text.style.ImageSpan", streak)
        self.assertIn("TelegyouExpressive.SVG_PLANE", streak)
        self.assertNotIn("\\\\u2708", streak)

    def test_loading_and_whats_new_use_m3_and_one_shared_notes_dialog(self):
        loader = read("mod/java/TelegyouM3LoadingView.java")
        gifts = read("mod/java/TelegyouVisualGiftsFragment.java")
        web = read("mod/049-settings-webview.sh")
        native = read("mod/java/TelegyouReleaseNotes.java")
        web_build = read("mod/100-v23-local-polish.sh")
        self.assertIn("M3 Expressive geometry morph", loader)
        self.assertIn("new TelegyouM3LoadingView(c)", gifts)
        self.assertIn('"whatsnew".equals(page)', web)
        self.assertIn("TelegyouReleaseNotes.show(getParentActivity())", web)
        self.assertIn("private static String notes()", native)
        self.assertIn("nativeOpen(\\'whatsnew\\')", web_build)
        self.assertIn("# Remove legacy WebView-specific modal", web_build)

    def test_date_is_a_subtitle_not_a_calendar_action(self):
        patch = read("mod/104-v30-missing-features.sh")
        self.assertNotIn("R.drawable.msg_calendar", patch)
        self.assertNotIn("telegyouJoinDateIcon", patch)
        dates = read("mod/096-channel-join-date.sh")
        self.assertIn("telegyouDateLine", dates)
        self.assertIn("onlineTextView.setMaxLines(2)", dates)


if __name__ == "__main__":
    unittest.main()
