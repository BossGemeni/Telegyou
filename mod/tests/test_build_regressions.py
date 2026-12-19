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

    def test_read_receipt_time_does_not_append_the_word_proch(self):
        read_time = read("mod/java/TelegyouReadTime.java")
        self.assertIn('return " · " + time;', read_time)
        self.assertNotIn('TelegyouLang.t("проч.")', read_time)

    def test_deleted_message_mark_uses_svg_instead_of_emoji(self):
        patch = read("mod/026-deleted-message-style.sh")
        final_style = read("mod/099-svg-deleted-message-label.sh")
        self.assertIn("labelWithSvg(Context context)", patch)
        self.assertIn("TelegyouSvg.render", patch)
        self.assertIn("labelWithSvg(getContext())", patch)
        self.assertIn("labelWithSvg(Context context)", final_style)
        self.assertIn("LABEL_NAMES.clone()", final_style)
        for emoji in ("🗑", "❌", "👻"):
            self.assertNotIn(emoji, patch)
            self.assertNotIn(emoji, final_style)

    def test_live_deleted_label_refresh_supports_charsequence_svg_label(self):
        patch = read("mod/048-deleted-message-live-label.sh")
        self.assertIn('a = "            if (telegyouDeleted) {"', patch)
        self.assertIn("telegyouShownDeleted = telegyouDeleted;", patch)
        self.assertIn("public boolean telegyouShownDeleted;", patch)
        self.assertNotIn("String telegyouLabel", patch)

    def test_release_note_gap_patch_adds_history_jump_and_hides_proxy_promo(self):
        patch = read("mod/097-release-note-fixes.sh")
        self.assertIn("jumpToDate(1);", patch)
        self.assertIn('"Вернуться в начало"', patch)
        self.assertIn("promoDialogType == PROMO_TYPE_PROXY", patch)
        self.assertIn("promoDialogType != PROMO_TYPE_PROXY", patch)
        archive = read("mod/java/TelegyouArchiveFragment.java")
        self.assertIn("TelegyouArchiveFragment(long dialogId)", archive)
        self.assertIn('item.optLong("dialog") == filteredDialogId', archive)
        self.assertIn("new TelegyouArchiveFragment(dialog_id)", patch)
        self.assertIn("TelegyouDeletedArchive.latest(filteredDialogId == 0 ? 300 : 5000)", archive)
        self.assertIn("exclude-proxy-promo-unread-count", patch)

    def test_nft_style_avatar_decoration_is_device_only_and_owner_only(self):
        decoration = read("mod/java/TelegyouLocalAvatarDecoration.java")
        patch = read("mod/098-local-avatar-decoration.sh")
        self.assertIn('getSharedPreferences(PREFS, Context.MODE_PRIVATE)', decoration)
        self.assertNotIn("ConnectionsManager", decoration)
        self.assertNotIn("sendRequest", decoration)
        self.assertIn("userId == getUserConfig().getClientUserId()", patch)
        self.assertIn("не реальный NFT", patch)
        self.assertIn("0x7e40", patch)
        self.assertIn("builder.setItems", patch)
        self.assertNotIn("setSingleChoiceItems", patch)
        self.assertIn("choices(int selectedStyle)", decoration)

    def test_more_settings_menu_has_search_and_proxy_probe_has_8_12_timeouts(self):
        settings = read("mod/java/TelegyouSettingsFragment.java")
        proxy_probe = read("mod/java/TelegyouFreeProxy.java")
        self.assertIn('search.setHint("Поиск по настройкам")', settings)
        self.assertIn("filterRows(s.toString())", settings)
        self.assertIn("c.setConnectTimeout(8000)", proxy_probe)
        self.assertIn("c.setReadTimeout(12000)", proxy_probe)

    def test_v23_snow_controls_and_memory_saver_are_local_and_bounded(self):
        snow = read("mod/java/TelegyouSnow.java")
        memory = read("mod/java/TelegyouMemorySaver.java")
        ui = read("mod/035-native-ui-foundation.sh")
        settings = read("mod/java/TelegyouSettingsFragment.java")
        for fps in ("24", "30", "60", "90", "120"):
            self.assertIn(f"value != {fps}", snow)
        self.assertIn("snowOpacity()", snow)
        self.assertIn("saveLayerAlpha", snow)
        self.assertIn("Math.min(15, value)", snow)
        self.assertIn("Экономия памяти", settings)
        self.assertIn("Частота кадров снега", ui)
        self.assertIn("Прозрачность снега", ui)

    def test_visual_customization_is_device_only_and_applies_to_own_profile_and_gifts(self):
        visual = read("mod/java/TelegyouVisualCustomization.java")
        module = read("mod/100-v23-local-polish.sh")
        fragment = read("mod/java/TelegyouVisualCustomizationFragment.java")
        self.assertIn('getSharedPreferences(PREFS, Context.MODE_PRIVATE)', visual)
        self.assertNotIn("ConnectionsManager", visual)
        self.assertNotIn("sendRequest", visual)
        self.assertIn("decorateName(boolean ownProfile", visual)
        self.assertIn("drawGiftMarker(Canvas canvas, boolean ownProfile", visual)
        self.assertIn("applyLocalWallpaper()", visual)
        self.assertIn("telegyou:local-visual-name", module)
        self.assertIn("telegyou:local-gift-marker", module)
        self.assertIn("TelegyouVisualCustomizationFragment", fragment)
        self.assertIn('choose("Цветовая тема Telegyou", TelegyouTheme.BG_NAMES, which -> {', fragment)
        self.assertIn("не отправляются другим пользователям", fragment)

    def test_v23_notes_are_shown_once_on_app_resume_and_remain_manual_in_web_settings(self):
        module = read("mod/100-v23-local-polish.sh")
        notes = read("mod/java/TelegyouReleaseNotes.java")
        settings = read("mod/049-settings-webview.sh")
        self.assertIn("TelegyouReleaseNotes.showIfNeeded(this)", module)
        self.assertIn('VERSION.equals(prefs.getString("shown_version", ""))', notes)
        self.assertIn("if (activity == null || activity.isFinishing() || SharedConfig.appLocked || showing)", notes)
        self.assertIn("Архив доработан", notes)
        self.assertIn("геометрические морфинг-индикаторы загрузки", notes)
        self.assertIn("сохраняются все пересечённые уровни достижений", notes)
        self.assertIn("Визуальная кастомизация", notes)
        self.assertIn("временно скрыт из меню", notes)
        self.assertIn("У всех пользователей сброшены ранее выбранные локальные украшения и обои", notes)
        self.assertNotIn("голосовых сообщений", notes)
        self.assertIn('VERSION = "3.9.0"', notes)
        self.assertIn("Что нового", module)
        self.assertNotIn("localStorage.getItem('telegyou_whats_new_version')!=='3.5.0'", module)
        self.assertIn("Версия')} 3.9.0", settings)
        self.assertIn("3.9.0 • Telegyou", module)
        self.assertIn("Что нового · 3.9.0", read("mod/java/TelegyouSettingsFragment.java"))
        self.assertIn('VERSION = "Telegyou 3.9.0"', read("mod/035-native-ui-foundation.sh"))

    def test_39_rollout_clears_previously_activated_local_cosmetics_once(self):
        visual = read("mod/java/TelegyouVisualCustomization.java")
        avatar = read("mod/java/TelegyouLocalAvatarDecoration.java")
        profile_cleanup = read("mod/098-local-avatar-decoration.sh")
        integration = read("mod/100-v23-local-polish.sh")
        self.assertIn("clearExistingCustomizationsFor39()", visual)
        self.assertIn('putInt("name_style", 0)', visual)
        self.assertIn('putString("emoji", "")', visual)
        self.assertIn('putInt("wallpaper_style", -1)', visual)
        self.assertIn("TelegyouVisualGifts.clear()", visual)
        self.assertIn("TelegyouLocalAvatarDecoration.clearAll()", visual)
        self.assertIn("public static void clearAll()", avatar)
        self.assertIn("id == 0x7e40", profile_cleanup)
        self.assertIn("clearExistingCustomizationsFor39()", integration)
        self.assertIn("telegyou:clear-visual-customizations-39", integration)

    def test_visual_customization_entry_is_temporarily_hidden_everywhere(self):
        native = read("mod/java/TelegyouSettingsFragment.java")
        web_layout = read("mod/085-settings-layout.sh")
        web_features = read("mod/104-v30-missing-features.sh")
        notes = read("mod/java/TelegyouReleaseNotes.java")
        self.assertNotIn("Визуальная кастомизация", native)
        self.assertNotIn("t_visual", web_layout)
        self.assertNotIn("gift_entry =", web_features)
        self.assertIn("Keep this old WebView page in sync", web_features)
        self.assertIn("У всех пользователей сброшены ранее выбранные локальные украшения и обои", notes)
        self.assertIn("Визуальная кастомизация» временно скрыт из меню", notes)

    def test_local_wallpaper_is_noop_by_default_and_skips_reloads_when_already_applied(self):
        visual = read("mod/java/TelegyouVisualCustomization.java")
        self.assertIn("if (style < 0) {\n                restoreOriginalWallpaperColors();\n                return;", visual)
        self.assertIn("if (alreadyApplied) {\n                return;", visual)
        self.assertIn("wallpaperBackupPrefix()", visual)
        self.assertIn("restoreOriginalWallpaperColors()", visual)
        self.assertIn("CHAT_WALLPAPER_KEYS = {", visual)
        self.assertNotIn("key_chat_wallpaper_gradient_to3\n    };\n    };", visual)

    def test_read_receipt_range_does_not_assign_latest_timestamp_to_older_messages(self):
        source = read("mod/java/TelegyouReadTime.java")
        self.assertIn("msg.getId() == maxId", source)
        self.assertNotIn("msg.getId() > prevMax && msg.getId() <= maxId", source)

    def test_copying_large_formatted_messages_skips_html_serialization(self):
        module = read("mod/100-v23-local-polish.sh")
        self.assertIn("boolean safeHtml = str instanceof Spanned && str.length() <= 4096", module)
        self.assertIn("getSpans(0, str.length(), Object.class).length <= 256", module)

    def test_return_to_chat_start_loads_when_current_history_is_empty(self):
        module = read("mod/100-v23-local-polish.sh")
        release_patch = read("mod/097-release-note-fixes.sh")
        self.assertIn("messages == null || messages.isEmpty()", module)
        self.assertIn("loadMessages(dialog_id, mergeDialogId, false, 50, 0, 1", module)
        self.assertIn("telegyouJumpToBeginning();", module)
        self.assertIn("jumpToDate(1);", module)

    def test_quest_popup_trigger_is_deduplicated_across_screen_unlock_resumes(self):
        quests = read("mod/java/TelegyouQuests.java")
        module = read("mod/100-v23-local-polish.sh")
        self.assertIn("appOpenCountedThisProcess", quests)
        self.assertIn("resumePushConnections()", module)
        self.assertIn("telegyou:resume-push-on-foreground", module)

    def test_garland_bottom_inset_is_recomputed_after_relayout(self):
        garland = read("mod/java/TelegyouGarland.java")
        self.assertIn("offsetExtra", garland)
        self.assertIn("void updateBounds(int width, int height)", garland)
        self.assertIn("AndroidUtilities.navigationBarHeight", garland)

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

    def test_v30_m3_expressive_sliders_button_groups_and_changelog(self):
        props = read("gradle.properties")
        expressive = read("mod/java/TelegyouExpressive.java")
        design_frag = read("mod/java/TelegyouDesignFragment.java")
        v30 = read("mod/103-v30-m3-expressive-complete.sh")

        self.assertIn("APP_VERSION_NAME=3.9.0", props)
        self.assertIn("APP_VERSION_CODE=7377", props)

        # M3 Sliders everywhere + zero-allocation list card sorting
        self.assertIn("class M3SliderView extends View", expressive)
        self.assertIn("drawM3SliderFull(", expressive)
        self.assertIn("drawM3SlideChoose(", expressive)
        self.assertNotIn("Arrays.sort", expressive)
        self.assertNotIn("android.widget.SeekBar", design_frag)
        self.assertIn("M3SliderView", design_frag)
        for target in (
            "Components/SeekBarView.java",
            "Cells/SlideIntChooseView.java",
            "Components/SlideChooseView.java",
            "Components/SeekBar.java",
            "Components/PhotoEditorSeekBar.java",
            "Components/VideoSeekBarView.java",
            "Components/VideoPlayerSeekBar.java",
            "ActionBar/ActionBarMenuSlider.java",
            "TelegyouLookFragment.java",
            "TelegyouMarksFragment.java",
        ):
            self.assertIn(target, v30)

        # Connected Button Groups + localized tab labels + '+' folder addition
        self.assertIn("drawConnectedMainTabs(", expressive)
        self.assertIn("drawConnectedFolderBar(", expressive)
        self.assertIn("class ConnectedButtonGroupView extends View", expressive)
        self.assertIn("buildCookie12Path(", expressive)
        self.assertIn("resolveTabTitle(", expressive)
        self.assertIn("AddFolderView", v30)
        self.assertIn("setOnAddFolderClick", v30)
        for key in ("MainTabsChats", "MainTabsContacts", "MainTabsCalls", "MainTabsProfile", "MainTabsSettings", "NewsTitle"):
            self.assertIn(key, v30)

        # Version 3.0.0 + combined What's New (preserving 2.3.0 notes)
        self.assertIn("Что нового · 3.0.0", v30)
        self.assertIn("localStorage.setItem('telegyou_whats_new_version','3.0.0')", v30)

    def test_v30_complete_vpn_archive_visual_gifts_and_stability(self):
        vpn = read("mod/java/TelegyouVpn.java")
        gifts = read("mod/java/TelegyouVisualGifts.java")
        gifts_frag = read("mod/java/TelegyouVisualGiftsFragment.java")
        archive_settings = read("mod/java/TelegyouArchiveSettingsFragment.java")
        m104 = read("mod/104-v30-missing-features.sh")
        banner_net = read("mod/java/TelegyouBannerNet.java")
        deep_link = read("mod/java/TelegyouDeepLink.java")

        self.assertIn("WATCH_STUCK_MS = 8000", vpn)
        self.assertIn("WATCH_PROXY_STUCK_MS = 12000", vpn)
        self.assertIn("AlertDialog.Builder", vpn)
        self.assertIn("/*TELEGYOU_VPN_BUILTIN*/", vpn)

        self.assertNotIn("ConnectionsManager", gifts)
        self.assertNotIn("sendRequest", gifts)
        self.assertIn("showNearName()", gifts)
        self.assertIn("showOnAvatar()", gifts)
        self.assertIn("loadStarGifts()", gifts_frag)
        self.assertIn("getProfileGiftsList", gifts_frag)

        self.assertIn("setArchiveHidden", archive_settings)
        self.assertIn("SharedConfig.archiveHidden", archive_settings)
        self.assertIn("askDeleteAllArchivedChats", m104)
        self.assertIn("telegyou:v30-search-open-archive", m104)
        self.assertIn("telegyou:vpnmenu", m104)
        self.assertNotIn("telegyouJoinDateIcon", m104)
        self.assertIn("Join/conversation dates are rendered as a subtitle", m104)
        self.assertIn("telegyou:v30-no-unlock-update-popup", m104)
        self.assertIn("telegyou:v30-reload-empty-dialogs", m104)
        self.assertIn("telegyou:v30-global-push", m104)
        self.assertIn("Collections.synchronizedSet", banner_net)
        self.assertIn('case "visual_gifts":', deep_link)

        v30 = read("mod/103-v30-m3-expressive-complete.sh")
        self.assertIn("GhostMode O(1) volatile cache in-place", v30)
        self.assertNotIn("ghost_path.write_text", v30)


if __name__ == "__main__":
    unittest.main()
