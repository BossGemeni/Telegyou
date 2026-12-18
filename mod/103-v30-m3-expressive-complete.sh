#!/bin/bash
# Telegyou 3.0.0: Complete Material 3 Expressive Redesign
# - Replaces ALL sliders across Telegram & Mod (native + WebView) with Figma M3 Expressive Sliders
# - Upgrades Bottom Navigation Panel to Connected Button Groups with spring corner/width morphing & localized labels
# - Upgrades Chat Folders bar to Connected Button Groups with trailing '+' Add Folder button & live width recalculation
# - Redesigns Welcome screen (12-Sided Cookie, M3 pill pager, tonal language pill), Auth/Fields, Checkboxes, Radios, Sheets & Mod pages
# - Deep O(1) caching & zero-allocation optimizations (GhostMode volatile flags, cached SVG paths, paused idle Bg animators)
# - Bumps version to 3.0.0 and appends 3.0.0 What's New items while preserving all 2.3.0 items
set -e

python3 - <<'PY'
import re
import sys
from pathlib import Path

sys.path.insert(0, "mod")
from _ascii import install, to_ascii

BASE = "TMessagesProj/src/main/java/org/telegram/"
UI = BASE + "ui/"
MSG = BASE + "messenger/"

# 0) Ensure latest 3.0.0 Java sources from mod/java are installed in ASCII-escaped form
install("TelegyouExpressive.java", MSG)
install("TelegyouDesignFragment.java", UI)
install("TelegyouSettingsFragment.java", UI)
install("TelegyouKit.java", UI)
install("TelegyouNotice.java", UI)


def patch_once(path_str, marker, old, new, label, ascii_escape=True):
    p = Path(path_str)
    s = p.read_text(encoding="utf-8", errors="surrogateescape")
    if marker in s:
        print("v30: already applied — " + label)
        return
    target = old
    if s.count(target) != 1 and ascii_escape:
        alt = to_ascii(old)
        if s.count(alt) == 1:
            target = alt
    if s.count(target) != 1:
        raise SystemExit(f"ERROR v30: anchor not unique ({label}, count={s.count(target)}) in {path_str}")
    rep = to_ascii(new) if (ascii_escape and path_str.endswith(".java")) else new
    p.write_text(s.replace(target, rep, 1), encoding="utf-8", errors="surrogateescape")
    print("v30: " + label)


# ==============================================================================
# 1) Localization: Missing MainTabs* & Settings* strings in Russian & Ukrainian
# ==============================================================================
RU_STRINGS = [
    ("MainTabsContacts", "Контакты"),
    ("MainTabsCalls", "Звонки"),
    ("MainTabsChats", "Чаты"),
    ("MainTabsProfile", "Профиль"),
    ("MainTabsSettings", "Настройки"),
    ("NewsTitle", "Новости"),
    ("SwitchThemeToDay", "Дневная тема"),
    ("SwitchThemeToNight", "Ночная тема"),
    ("SettingsAccount", "Аккаунт"),
    ("SettingsAccounts", "Аккаунты"),
    ("SettingsAccountInfo", "Номер, имя пользователя, о себе"),
    ("SettingsChat", "Настройки чатов"),
    ("SettingsChatInfo", "Обои, ночная тема, анимации"),
    ("SettingsPrivacySecurity", "Конфиденциальность"),
    ("SettingsPrivacySecurityInfo", "Последняя активность, устройства, ключи"),
    ("SettingsNotifications", "Уведомления и звуки"),
    ("SettingsNotificationsInfo", "Звуки, звонки, счётчики"),
    ("SettingsData", "Данные и память"),
    ("SettingsDataInfo", "Настройки загрузки медиа"),
    ("SettingsFolders", "Папки с чатами"),
    ("SettingsFoldersInfo", "Распределение чатов по папкам"),
    ("SettingsDevices", "Устройства"),
    ("SettingsDevicesInfo", "Управление активными сеансами"),
    ("SettingsPowerSaving", "Энергосбережение"),
    ("SettingsPowerSavingInfo", "Снижение расхода заряда"),
    ("SettingsLanguage", "Язык"),
]

UK_STRINGS = [
    ("MainTabsContacts", "Контакти"),
    ("MainTabsCalls", "Дзвінки"),
    ("MainTabsChats", "Чати"),
    ("MainTabsProfile", "Профіль"),
    ("MainTabsSettings", "Налаштування"),
    ("NewsTitle", "Новини"),
    ("SwitchThemeToDay", "Денна тема"),
    ("SwitchThemeToNight", "Нічна тема"),
    ("SettingsAccount", "Акаунт"),
    ("SettingsAccounts", "Акаунти"),
    ("SettingsAccountInfo", "Номер, ім’я користувача, про себе"),
    ("SettingsChat", "Налаштування чатів"),
    ("SettingsChatInfo", "Шпалери, нічна тема, анімації"),
    ("SettingsPrivacySecurity", "Конфіденційність"),
    ("SettingsPrivacySecurityInfo", "Остання активність, пристрої, ключі"),
    ("SettingsNotifications", "Сповіщення та звуки"),
    ("SettingsNotificationsInfo", "Звуки, дзвінки, лічильники"),
    ("SettingsData", "Дані та пам’ять"),
    ("SettingsDataInfo", "Налаштування завантаження медіа"),
    ("SettingsFolders", "Папки з чатами"),
    ("SettingsFoldersInfo", "Сортування чатів за папками"),
    ("SettingsDevices", "Пристрої"),
    ("SettingsDevicesInfo", "Керування підключеними пристроями"),
    ("SettingsPowerSaving", "Енергозбереження"),
    ("SettingsPowerSavingInfo", "Зменшення витрати заряду"),
    ("SettingsLanguage", "Мова"),
]

for xml_rel, entries in [
    ("TMessagesProj/src/main/res/values-ru/strings.xml", RU_STRINGS),
    ("TMessagesProj/src/main/res/values-uk/strings.xml", UK_STRINGS),
]:
    xp = Path(xml_rel)
    if xp.exists():
        xs = xp.read_text(encoding="utf-8")
        additions = []
        for k, val in entries:
            if f'name="{k}"' not in xs:
                additions.append(f'    <string name="{k}">{val}</string>')
        if additions:
            xs = xs.replace("</resources>", "\n".join(additions) + "\n</resources>", 1)
            xp.write_text(xs, encoding="utf-8")
            print(f"v30: added {len(additions)} localized strings to {xml_rel}")


# ==============================================================================
# 2) Replace ALL Sliders across Telegram & Mod with Figma M3 Expressive Slider
# ==============================================================================

# 2a) SeekBarView: support standard, twoSided, buffered, minProgress, discrete steps & value pill
patch_once(
    UI + "Components/SeekBarView.java",
    "public String telegyouValueLabel;",
    "    private boolean twoSided;\n",
    "    private boolean twoSided;\n    public String telegyouValueLabel;\n",
    "SeekBarView value label field",
)
patch_once(
    UI + "Components/SeekBarView.java",
    "TelegyouExpressive.drawM3SliderFull",
    "        if (!twoSided && bufferedProgress <= 0 && minProgress < 0 && org.telegram.messenger.TelegyouExpressive.drawM3Slider(canvas, left, right, centerY, left + thumbX, pressed)) { return; } // telegyou:m3e\n",
    "        int m3Steps = separatorsCount > 1 ? separatorsCount : (delegate != null && delegate.getStepsCount() > 1 && delegate.getStepsCount() <= 25 ? delegate.getStepsCount() : 0);\n"
    "        if (org.telegram.messenger.TelegyouExpressive.drawM3SliderFull(canvas, getMeasuredHeight(), left, right, centerY, twoSided ? selectorWidth / 2f + thumbX : left + thumbX, pressed, twoSided, bufferedProgress, minProgress, m3Steps, telegyouValueLabel)) {\n"
    "            drawTimestampLabel(canvas);\n"
    "            return;\n"
    "        } // telegyou:v30-slider\n",
    "SeekBarView full M3 Expressive slider",
)

# 2b) SlideIntChooseView: wire live value pill label & unclipped 44dp M3 slider container
patch_once(
    UI + "Cells/SlideIntChooseView.java",
    "telegyou:v30-slideint",
    "        addView(seekBarView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 38, Gravity.TOP | Gravity.FILL_HORIZONTAL, 6, 30, 6, 0));\n",
    "        setClipChildren(false);\n"
    "        seekBarView.setClipChildren(false);\n"
    "        addView(seekBarView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 44, Gravity.TOP | Gravity.FILL_HORIZONTAL, 6, 28, 6, 0)); // telegyou:v30-slideint\n",
    "SlideIntChooseView 44dp unclipped M3 slider",
)
patch_once(
    UI + "Cells/SlideIntChooseView.java",
    "seekBarView.telegyouValueLabel",
    "        valueText.setText(options.toString.run(0, value), animated);\n",
    "        CharSequence tgyVal = options.toString.run(0, value);\n"
    "        seekBarView.telegyouValueLabel = tgyVal != null ? tgyVal.toString() : null;\n"
    "        valueText.setText(tgyVal, animated);\n",
    "SlideIntChooseView floating value label",
)

# 2c) SlideChooseView: render Figma M3 Discrete Slider (80:406) with option labels & 4dp step dots
patch_once(
    UI + "Components/SlideChooseView.java",
    "TelegyouExpressive.drawM3SlideChoose",
    "        float selectedIndexAnimated = selectedIndexAnimatedHolder.set(selectedIndex);\n"
    "        float movingAnimated = movingAnimatedHolder.set(moving ? 1 : 0);\n",
    "        float selectedIndexAnimated = selectedIndexAnimatedHolder.set(selectedIndex);\n"
    "        float movingAnimated = movingAnimatedHolder.set(moving ? 1 : 0);\n"
    "        if (org.telegram.messenger.TelegyouExpressive.drawM3SlideChoose(this, canvas, optionsStr, optionsSizes, leftDrawables, textPaint, selectedIndexAnimated, movingAnimated, minIndex)) { return; } // telegyou:v30-slidechoose\n",
    "SlideChooseView M3 Discrete Slider",
)

# 2d) SeekBar (inline voice/audio message seekbar)
patch_once(
    UI + "Components/SeekBar.java",
    "telegyou:v30-inline-seekbar",
    "        rect.set(thumbWidth / 2, height / 2 - lineHeight / 2, width - thumbWidth / 2, height / 2 + lineHeight / 2);\n",
    "        if (org.telegram.messenger.TelegyouExpressive.drawM3SliderFull(canvas, height, thumbWidth / 2f, width - thumbWidth / 2f, height / 2f, (pressed ? draggingThumbX : thumbX) + thumbWidth / 2f, pressed, false, bufferedProgress, -1f, 0, null)) {\n"
    "            if (alpha < 1) { canvas.restore(); }\n"
    "            updateTimestampAnimation();\n"
    "            return;\n"
    "        } // telegyou:v30-inline-seekbar\n"
    "        rect.set(thumbWidth / 2, height / 2 - lineHeight / 2, width - thumbWidth / 2, height / 2 + lineHeight / 2);\n",
    "SeekBar inline M3 XS slider",
)

# 2e) PhotoEditorSeekBar (standard & twoSided centered photo editor slider)
patch_once(
    UI + "Components/PhotoEditorSeekBar.java",
    "telegyou:v30-photo-slider",
    "        int y = (getMeasuredHeight() - thumbSize) / 2;\n"
    "        int thumbX = (int)((getMeasuredWidth() - thumbSize) * progress);\n",
    "        int y = (getMeasuredHeight() - thumbSize) / 2;\n"
    "        int thumbX = (int)((getMeasuredWidth() - thumbSize) * progress);\n"
    "        if (org.telegram.messenger.TelegyouExpressive.drawM3SliderFull(canvas, getMeasuredHeight(), thumbSize / 2f, getMeasuredWidth() - thumbSize / 2f, getMeasuredHeight() / 2f, thumbX + thumbSize / 2f, pressed, minValue != 0, 0f, -1f, 0, String.valueOf(getProgress()))) { return; } // telegyou:v30-photo-slider\n",
    "PhotoEditorSeekBar M3 slider",
)

# 2f) VideoSeekBarView
patch_once(
    UI + "Components/VideoSeekBarView.java",
    "telegyou:v30-video-seekbar",
    "        int y = (getMeasuredHeight() - thumbHeight) / 2;\n"
    "        int thumbX = (int)((getMeasuredWidth() - thumbWidth) * progress);\n",
    "        int y = (getMeasuredHeight() - thumbHeight) / 2;\n"
    "        int thumbX = (int)((getMeasuredWidth() - thumbWidth) * progress);\n"
    "        if (org.telegram.messenger.TelegyouExpressive.drawM3SliderFull(canvas, getMeasuredHeight(), thumbWidth / 2f, getMeasuredWidth() - thumbWidth / 2f, getMeasuredHeight() / 2f, thumbX + thumbWidth / 2f, pressed, false, 0f, -1f, 0, null)) { return; } // telegyou:v30-video-seekbar\n",
    "VideoSeekBarView M3 slider",
)

# 2g) VideoPlayerSeekBar (interactive video seekbar when not collapsed into 2dp mini-line)
patch_once(
    UI + "Components/VideoPlayerSeekBar.java",
    "telegyou:v30-videoplayer-seekbar",
    "        float loopBack = animateThumbLoopBackProgress.set(0);\n",
    "        if (transitionProgress < 0.25f && (timestamps == null || timestamps.isEmpty())) {\n"
    "            float m3L = horizontalPadding + thumbWidth / 2f;\n"
    "            float m3R = horizontalPadding + width - thumbWidth / 2f;\n"
    "            float m3Tx = horizontalPadding + thumbWidth / 2f + (pressed ? draggingThumbX : currentThumbX);\n"
    "            if (org.telegram.messenger.TelegyouExpressive.drawM3SliderFull(canvas, Math.max(height, AndroidUtilities.dp(32)), m3L, m3R, height / 2f, m3Tx, pressed, false, bufferedProgress, -1f, 0, null)) {\n"
    "                drawTimestampLabel(canvas);\n"
    "                return;\n"
    "            }\n"
    "        } // telegyou:v30-videoplayer-seekbar\n"
    "        float loopBack = animateThumbLoopBackProgress.set(0);\n",
    "VideoPlayerSeekBar M3 slider",
)

# 2h) ActionBarMenuSlider (playback speed / volume menu sliders)
patch_once(
    UI + "ActionBar/ActionBarMenuSlider.java",
    "telegyou:v30-menuslider",
    "        if (drawShadow) {\n"
    "            canvas.drawRoundRect(AndroidUtilities.rectTmp, dp(roundRadiusDp), dp(roundRadiusDp), shadowPaint);\n"
    "        }\n",
    "        if (!drawBlur && org.telegram.messenger.TelegyouExpressive.drawM3MenuSliderBg(canvas, AndroidUtilities.rectTmp, value, roundRadiusDp)) {\n"
    "            drawStops(canvas);\n"
    "            drawText(canvas, false);\n"
    "            return;\n"
    "        } // telegyou:v30-menuslider\n"
    "        if (drawShadow) {\n"
    "            canvas.drawRoundRect(AndroidUtilities.rectTmp, dp(roundRadiusDp), dp(roundRadiusDp), shadowPaint);\n"
    "        }\n",
    "ActionBarMenuSlider M3 split-track",
)

# 2i) Replace android.widget.SeekBar in TelegyouLookFragment, TelegyouMarksFragment & TelegyouDeletedPreview
patch_once(
    UI + "TelegyouLookFragment.java",
    "TelegyouExpressive.M3SliderView",
    """        SeekBar sb = new SeekBar(c);
        sb.setMax(100);
        sb.setProgress(Math.max(0, Math.min(100, initProgress)));
        sb.setProgressTintList(ColorStateList.valueOf(TelegyouTheme.accent()));
        sb.setThumbTintList(ColorStateList.valueOf(TelegyouTheme.accent()));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (user) {
                    lbl.setText(title + ": " + cb.on(p));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        box.addView(sb, TelegyouUi.matchWrap());""",
    """        box.setClipChildren(false);
        org.telegram.messenger.TelegyouExpressive.M3SliderView sb = new org.telegram.messenger.TelegyouExpressive.M3SliderView(
                c, 0, 100, Math.max(0, Math.min(100, initProgress)), 0,
                v -> cb.on(v),
                (p, user) -> {
                    if (user) {
                        lbl.setText(title + ": " + cb.on(p));
                    }
                });
        box.addView(sb, TelegyouUi.matchWrap());""",
    "TelegyouLookFragment M3SliderView",
)

# Also upgrade TelegyouLookFragment segmented controls (Dark/Glass & Bottom/Top) to Connected Button Groups
patch_once(
    UI + "TelegyouLookFragment.java",
    "telegyou:v30-look-btngroup",
    """        LinearLayout segRow = new LinearLayout(c);
        segRow.setOrientation(LinearLayout.HORIZONTAL);
        segRow.setPadding(TelegyouUi.dp(8), TelegyouUi.dp(8), TelegyouUi.dp(8), TelegyouUi.dp(8));
        boolean gl = TelegyouTheme.glass();
        segRow.addView(seg(c, "Тёмный", !gl, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        segRow.addView(seg(c, "Стекло", gl, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        modes.addView(segRow);""",
    """        modes.setPadding(TelegyouUi.dp(12), TelegyouUi.dp(12), TelegyouUi.dp(12), TelegyouUi.dp(12));
        boolean gl = TelegyouTheme.glass();
        View segGroup = org.telegram.messenger.TelegyouExpressive.createConnectedButtonGroup(
                c, new String[]{TelegyouLang.t("Тёмный"), TelegyouLang.t("Стекло")}, null, gl ? 1 : 0,
                idx -> { TelegyouTheme.setGlass(idx == 1); apply(); }); // telegyou:v30-look-btngroup
        modes.addView(segGroup, TelegyouUi.matchWrap());""",
    "TelegyouLookFragment background Connected Button Group",
)

patch_once(
    UI + "TelegyouLookFragment.java",
    "telegyou:v30-notif-btngroup",
    """        LinearLayout notifRow = new LinearLayout(c);
        notifRow.setOrientation(LinearLayout.HORIZONTAL);
        notifRow.setPadding(TelegyouUi.dp(8), TelegyouUi.dp(8), TelegyouUi.dp(8), TelegyouUi.dp(8));
        boolean top = TelegyouTheme.notifTop();
        notifRow.addView(segNotif(c, TelegyouLang.t("Снизу"), !top, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        notifRow.addView(segNotif(c, TelegyouLang.t("Сверху"), top, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        notifCard.addView(notifRow);""",
    """        notifCard.setPadding(TelegyouUi.dp(12), TelegyouUi.dp(12), TelegyouUi.dp(12), TelegyouUi.dp(12));
        boolean top = TelegyouTheme.notifTop();
        View notifGroup = org.telegram.messenger.TelegyouExpressive.createConnectedButtonGroup(
                c, new String[]{TelegyouLang.t("Снизу"), TelegyouLang.t("Сверху")}, null, top ? 1 : 0,
                idx -> { TelegyouTheme.setNotifTop(idx == 1); apply(); }); // telegyou:v30-notif-btngroup
        notifCard.addView(notifGroup, TelegyouUi.matchWrap());""",
    "TelegyouLookFragment notification Connected Button Group",
)

patch_once(
    UI + "TelegyouMarksFragment.java",
    "TelegyouExpressive.M3SliderView",
    """        SeekBar sb = new SeekBar(c);
        sb.setMax(90);
        sb.setProgress(TelegyouStyle.dimPercent() - 10);
        sb.setProgressTintList(ColorStateList.valueOf(TelegyouTheme.accent()));
        sb.setThumbTintList(ColorStateList.valueOf(TelegyouTheme.accent()));
        sb.setPadding(TelegyouUi.dp(20), TelegyouUi.dp(14), TelegyouUi.dp(20), TelegyouUi.dp(18));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (user) {
                    TelegyouStyle.setDimPercent(p + 10);
                    paintPreview();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar s) {
            }
        });
        card2.addView(sb, TelegyouUi.matchWrap());""",
    """        card2.setClipChildren(false);
        org.telegram.messenger.TelegyouExpressive.M3SliderView sb = new org.telegram.messenger.TelegyouExpressive.M3SliderView(
                c, 10, 100, TelegyouStyle.dimPercent(), 0,
                v -> v + "%",
                (val, user) -> {
                    if (user) {
                        TelegyouStyle.setDimPercent(val);
                        paintPreview();
                    }
                });
        LinearLayout.LayoutParams sblp = TelegyouUi.matchWrap();
        sblp.leftMargin = TelegyouUi.dp(6);
        sblp.rightMargin = TelegyouUi.dp(6);
        sblp.bottomMargin = TelegyouUi.dp(8);
        card2.addView(sb, sblp);""",
    "TelegyouMarksFragment M3SliderView",
)

deleted_preview_path = Path(UI + "TelegyouDeletedPreview.java")
if deleted_preview_path.exists():
    patch_once(
        str(deleted_preview_path),
        "TelegyouExpressive.M3SliderView",
        """        SeekBar seek = new SeekBar(context);
        seek.setMax(90);
        seek.setProgress(TelegyouStyle.dimPercent() - 10);
        ColorStateList tint = ColorStateList.valueOf(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));
        seek.setProgressTintList(tint);
        seek.setThumbTintList(tint);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                TelegyouStyle.setDimPercent(progress + 10);
                refresh();
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
            }
        });
        col.addView(seek, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));""",
        """        col.setClipChildren(false);
        org.telegram.messenger.TelegyouExpressive.M3SliderView seek = new org.telegram.messenger.TelegyouExpressive.M3SliderView(
                context, 10, 100, TelegyouStyle.dimPercent(), 0,
                v -> v + "%",
                (val, fromUser) -> {
                    TelegyouStyle.setDimPercent(val);
                    refresh();
                });
        col.addView(seek, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));""",
        "TelegyouDeletedPreview M3SliderView",
    )


# ==============================================================================
# 3) Bottom Panel (MainTabsActivity / MainTabsLayout / GlassTabView)
#    -> Connected Button Groups + Spring Width/Corner Morphing + Proper Localized Labels
# ==============================================================================

patch_once(
    UI + "MainTabsActivity.java",
    "telegyou:v30-tabs-maxwidth",
    "        tabsView.setMaxWidth(dp(328 + DialogsActivity.MAIN_TABS_MARGIN * 2));\n",
    "        tabsView.setMaxWidth(dp((org.telegram.messenger.TelegyouExpressive.useConnectedTabs() ? 404 : 328) + DialogsActivity.MAIN_TABS_MARGIN * 2)); // telegyou:v30-tabs-maxwidth\n",
    "MainTabsActivity wider Connected Button Group bar for localized labels",
)

patch_once(
    UI + "Components/glass/GlassTabView.java",
    "telegyouVisualWidth",
    "    public float getTelegyouSelectedFactor() {\n"
    "        return hasGestureSelectedOverride ? gestureSelectedOverride : isSelectedAnimator.getFloatValue();\n"
    "    }\n",
    "    private int telegyouStringRes;\n"
    "    private String telegyouLastLang;\n"
    "    public float getTelegyouSelectedFactor() {\n"
    "        return hasGestureSelectedOverride ? gestureSelectedOverride : isSelectedAnimator.getFloatValue();\n"
    "    }\n"
    "    public float telegyouSelectedFactor() {\n"
    "        return getTelegyouSelectedFactor();\n"
    "    }\n"
    "    public float telegyouVisualWidth(float fallback) {\n"
    "        return hasVisualWidth && visualWidth > 0 ? visualWidth : fallback;\n"
    "    }\n"
    "    @Override\n"
    "    public void setPressed(boolean pressed) {\n"
    "        super.setPressed(pressed);\n"
    "        invalidate();\n"
    "    }\n",
    "GlassTabView Connected Button Group helpers",
)

patch_once(
    UI + "Components/glass/GlassTabView.java",
    "TelegyouExpressive.resolveTabTitle",
    "        tab.textView.setText(LocaleController.getString(stringRes));\n"
    "        tab.checkPlayAnimation(false);\n",
    "        tab.telegyouStringRes = stringRes;\n"
    "        tab.telegyouLastLang = org.telegram.messenger.TelegyouExpressive.currentLangKey();\n"
    "        tab.textView.setText(org.telegram.messenger.TelegyouExpressive.resolveTabTitle(stringRes, LocaleController.getString(stringRes)));\n"
    "        tab.checkPlayAnimation(false);\n",
    "GlassTabView.createMainTab localized title resolution",
)

patch_once(
    UI + "Components/glass/GlassTabView.java",
    "telegyou:v30-avatar-title",
    "    public static GlassTabView createAvatar(Context context, Theme.ResourcesProvider resourcesProvider, int currentAccount, @StringRes int stringRes) {\n"
    "        GlassTabView tab = new GlassTabView(context);\n"
    "        tab.textView.setText(LocaleController.getString(stringRes));\n",
    "    public static GlassTabView createAvatar(Context context, Theme.ResourcesProvider resourcesProvider, int currentAccount, @StringRes int stringRes) {\n"
    "        GlassTabView tab = new GlassTabView(context);\n"
    "        tab.telegyouStringRes = stringRes;\n"
    "        tab.telegyouLastLang = org.telegram.messenger.TelegyouExpressive.currentLangKey();\n"
    "        tab.textView.setText(org.telegram.messenger.TelegyouExpressive.resolveTabTitle(stringRes, LocaleController.getString(stringRes))); // telegyou:v30-avatar-title\n",
    "GlassTabView.createAvatar localized title resolution",
)

patch_once(
    UI + "Components/glass/GlassTabView.java",
    "TelegyouExpressive.tabContentColor",
    "    private void applyColors() {\n"
    "        final int color = ColorUtils.blendARGB(colorDefault, colorSelected, isSelectedAnimator.getFloatValue());\n"
    "        final int colorText = ColorUtils.blendARGB(colorDefault, colorSelectedText, isSelectedAnimator.getFloatValue());\n",
    "    private void applyColors() {\n"
    "        if (telegyouStringRes != 0) {\n"
    "            String curLang = org.telegram.messenger.TelegyouExpressive.currentLangKey();\n"
    "            if (!TextUtils.equals(telegyouLastLang, curLang)) {\n"
    "                telegyouLastLang = curLang;\n"
    "                CharSequence resolved = org.telegram.messenger.TelegyouExpressive.resolveTabTitle(telegyouStringRes, LocaleController.getString(telegyouStringRes));\n"
    "                if (!TextUtils.equals(textView.getText(), resolved)) {\n"
    "                    textView.setText(resolved);\n"
    "                }\n"
    "            }\n"
    "        }\n"
    "        final boolean m3Group = telegyouStringRes != 0 && org.telegram.messenger.TelegyouExpressive.useConnectedTabs();\n"
    "        final float selF = getTelegyouSelectedFactor();\n"
    "        final int m3Col = m3Group ? org.telegram.messenger.TelegyouExpressive.tabContentColor(selF) : 0;\n"
    "        final int color = m3Group ? m3Col : ColorUtils.blendARGB(colorDefault, colorSelected, isSelectedAnimator.getFloatValue());\n"
    "        final int colorText = m3Group ? m3Col : ColorUtils.blendARGB(colorDefault, colorSelectedText, isSelectedAnimator.getFloatValue());\n",
    "GlassTabView Connected Button Group content contrast",
)

patch_once(
    UI + "Components/glass/GlassTabView.java",
    "telegyou:v30-skip-inner-pill",
    "        if (selectedFactor > 0 && !skipDrawSelector) {\n",
    "        if (selectedFactor > 0 && !skipDrawSelector && !(telegyouStringRes != 0 && org.telegram.messenger.TelegyouExpressive.useConnectedTabs())) { // telegyou:v30-skip-inner-pill\n",
    "GlassTabView suppress inner translucent circle in Connected Button Group mode",
)

# MainTabsLayout: spring width expansion on active connected segment & Connected Button Group renderer
patch_once(
    UI + "MainTabsLayout.java",
    "telegyou:v30-spring-tab-width",
    "            tabsTextWidthWithMargin[a] = tabsTextWidth[a] + tabPadding * 2;\n",
    "            float m3Bonus = 0f;\n"
    "            if (org.telegram.messenger.TelegyouExpressive.useConnectedTabs() && child instanceof GlassTabView) {\n"
    "                m3Bonus = dp(10) * Math.max(0f, ((GlassTabView) child).getTelegyouSelectedFactor());\n"
    "            }\n"
    "            tabsTextWidthWithMargin[a] = tabsTextWidth[a] + tabPadding * 2 + m3Bonus; // telegyou:v30-spring-tab-width\n",
    "MainTabsLayout spring width expansion for selected button",
)

patch_once(
    UI + "MainTabsLayout.java",
    "TelegyouExpressive.drawConnectedMainTabs",
    "        if (org.telegram.messenger.TelegyouExpressive.design()) {\n"
    "            selectorPaint.setColor(drawCustomSelector\n"
    "                    ? org.telegram.messenger.TelegyouExpressive.primaryContainer(dark)\n"
    "                    : org.telegram.messenger.TelegyouExpressive.secondaryContainer(dark));\n"
    "            canvas.drawRoundRect(l, t, r, b, h / 2f, h / 2f, selectorPaint);\n"
    "            return;\n"
    "        }\n",
    "        if (org.telegram.messenger.TelegyouExpressive.useConnectedTabs()) {\n"
    "            org.telegram.messenger.TelegyouExpressive.drawConnectedMainTabs(canvas, this, drawCustomSelector, x);\n"
    "            for (int a = 0, N = getChildCount(); a < N; a++) {\n"
    "                View ch = getChildAt(a);\n"
    "                if (ch instanceof GlassTabView) ch.invalidate();\n"
    "            }\n"
    "            return;\n"
    "        }\n",
    "MainTabsLayout Connected Button Group drawing",
)


# ==============================================================================
# 4) Chat Folders (FilterTabsView & DialogsActivity)
#    -> Connected Button Groups BEHIND text + Trailing '+' AddFolderView + Clean Re-Layout on Add
# ==============================================================================

patch_once(
    UI + "Components/FilterTabsView.java",
    "public class AddFolderView extends View",
    "    public class TabView extends View {\n",
    """    private Runnable onAddFolderClick;

    public void setOnAddFolderClick(Runnable listener) {
        this.onAddFolderClick = listener;
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        requestLayout();
        invalidate();
    }

    private boolean showAddFolderButton() {
        return org.telegram.messenger.TelegyouExpressive.design() && !isEditing && onAddFolderClick != null && !tabs.isEmpty();
    }

    public class AddFolderView extends View {
        public AddFolderView(Context context) {
            super(context);
            setContentDescription(LocaleController.getString(R.string.CreateNewFilter));
            setFocusable(true);
        }

        @Override
        public void setPressed(boolean pressed) {
            super.setPressed(pressed);
            invalidate();
            FilterTabsView.this.invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(dp(42), MeasureSpec.getSize(heightMeasureSpec));
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            org.telegram.messenger.TelegyouExpressive.drawAddFolderIcon(canvas, this);
        }
    }

    public class TabView extends View {
        private int telegyouEmojiColor = Integer.MIN_VALUE;
""",
    "FilterTabsView AddFolderView class",
)

# TabView: contrast-matched text & unread badge on Connected Button Group segments (zero per-frame ColorFilter allocs)
patch_once(
    UI + "Components/FilterTabsView.java",
    "TelegyouExpressive.folderTextColor",
    "            emojiColorFilter = new PorterDuffColorFilter(textPaint.getColor(), PorterDuff.Mode.SRC_IN);\n",
    "            float telegyouFolderSel = 0f;\n"
    "            boolean telegyouM3Folder = org.telegram.messenger.TelegyouExpressive.design();\n"
    "            if (telegyouM3Folder) {\n"
    "                telegyouFolderSel = org.telegram.messenger.TelegyouExpressive.folderSelectionFactor(currentPosition, tabs.size(), FilterTabsView.this.currentPosition, previousPosition, manualScrollingToPosition, animatingIndicatorProgress, animatingIndicator);\n"
    "                textPaint.setColor(org.telegram.messenger.TelegyouExpressive.folderTextColor(telegyouFolderSel));\n"
    "            }\n"
    "            int telegyouCurTextCol = textPaint.getColor();\n"
    "            if (emojiColorFilter == null || telegyouEmojiColor != telegyouCurTextCol) {\n"
    "                telegyouEmojiColor = telegyouCurTextCol;\n"
    "                emojiColorFilter = new PorterDuffColorFilter(telegyouCurTextCol, PorterDuff.Mode.SRC_IN);\n"
    "            }\n",
    "FilterTabsView.TabView Connected Button Group text contrast",
)

patch_once(
    UI + "Components/FilterTabsView.java",
    "TelegyouExpressive.folderCounterBgColor",
    "                } else {\n"
    "                    counterPaint.setColor(textPaint.getColor());\n"
    "                }\n",
    "                } else {\n"
    "                    counterPaint.setColor(textPaint.getColor());\n"
    "                }\n"
    "                if (telegyouM3Folder) {\n"
    "                    counterPaint.setColor(org.telegram.messenger.TelegyouExpressive.folderCounterBgColor(telegyouFolderSel));\n"
    "                    textCounterPaint.setColor(org.telegram.messenger.TelegyouExpressive.folderCounterTextColor(telegyouFolderSel));\n"
    "                }\n",
    "FilterTabsView.TabView Connected Button Group unread badge contrast",
)

# Guard all TabView casts in FilterTabsView so AddFolderView works seamlessly
patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-guard-highlight",
    "                if (isEditing) {\n"
    "                    TabView tabView = (TabView) child;\n",
    "                if (isEditing && child instanceof TabView) { // telegyou:v30-guard-highlight\n"
    "                    TabView tabView = (TabView) child;\n",
    "FilterTabsView guard canHighlightChildAt",
)

patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-addfolder-click",
    "        listView.setOnItemClickListener((view, position, x, y) -> {\n"
    "            if (!delegate.canPerformActions()) {\n"
    "                return;\n"
    "            }\n"
    "            TabView tabView = (TabView) view;\n",
    "        listView.setOnItemClickListener((view, position, x, y) -> {\n"
    "            if (!delegate.canPerformActions()) {\n"
    "                return;\n"
    "            }\n"
    "            if (view instanceof AddFolderView) { // telegyou:v30-addfolder-click\n"
    "                if (onAddFolderClick != null) onAddFolderClick.run();\n"
    "                return;\n"
    "            }\n"
    "            if (!(view instanceof TabView)) {\n"
    "                return;\n"
    "            }\n"
    "            TabView tabView = (TabView) view;\n",
    "FilterTabsView handle '+' AddFolderView click",
)

patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-guard-longclick",
    "        listView.setOnItemLongClickListener((view, position) -> {\n"
    "            if (!delegate.canPerformActions() || isEditing || !delegate.didSelectTab((TabView) view, position == currentPosition)) {\n",
    "        listView.setOnItemLongClickListener((view, position) -> {\n"
    "            if (!(view instanceof TabView) || !delegate.canPerformActions() || isEditing || !delegate.didSelectTab((TabView) view, position == currentPosition)) { // telegyou:v30-guard-longclick\n",
    "FilterTabsView guard onItemLongClick",
)

# finishAddingTabs: recalculate widths, requestLayout, and invalidate immediately when folders are added/removed
patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-finish-adding",
    "    public void finishAddingTabs(boolean animated) {\n"
    "        listView.setItemAnimator(animated ? itemAnimator : null);\n"
    "        adapter.notifyDataSetChanged();\n"
    "    }\n",
    "    public void finishAddingTabs(boolean animated) {\n"
    "        allTabsWidth = 0;\n"
    "        for (int i = 0, N = tabs.size(); i < N; i++) {\n"
    "            allTabsWidth += tabs.get(i).getWidth(true) + dp(TAB_PADDING_WIDTH);\n"
    "        }\n"
    "        updateTabsWidths();\n"
    "        listView.setItemAnimator(animated ? itemAnimator : null);\n"
    "        adapter.notifyDataSetChanged();\n"
    "        invalidated = true;\n"
    "        requestLayout();\n"
    "        listView.invalidateViews();\n"
    "        listView.invalidate();\n"
    "        invalidate(); // telegyou:v30-finish-adding\n"
    "    }\n",
    "FilterTabsView finishAddingTabs full width & layout refresh",
)

# Draw Connected Button Group segments BEFORE super.drawChild so text & badges render crisply ON TOP
patch_once(
    UI + "Components/FilterTabsView.java",
    "TelegyouExpressive.drawConnectedFolderBar",
    "    protected boolean drawChild(@NonNull Canvas canvas, View child, long drawingTime) {\n"
    "        boolean result = super.drawChild(canvas, child, drawingTime);\n",
    "    protected boolean drawChild(@NonNull Canvas canvas, View child, long drawingTime) {\n"
    "        if (child == listView) {\n"
    "            org.telegram.messenger.TelegyouExpressive.drawConnectedFolderBar(canvas, listView, adapter.getItemCount(), tabs.size(), currentPosition, previousPosition, manualScrollingToPosition, animatingIndicatorProgress, animatingIndicator);\n"
    "        }\n"
    "        boolean result = super.drawChild(canvas, child, drawingTime);\n",
    "FilterTabsView drawConnectedFolderBar behind folder text",
)

patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-guard-selector",
    "            RecyclerListView.ViewHolder holder = listView.findViewHolderForAdapterPosition(currentPosition);\n"
    "            if (holder != null) {\n"
    "                final TabView tabView = (TabView) holder.itemView;\n",
    "            RecyclerListView.ViewHolder holder = listView.findViewHolderForAdapterPosition(currentPosition);\n"
    "            if (holder != null && holder.itemView instanceof TabView) { // telegyou:v30-guard-selector\n"
    "                final TabView tabView = (TabView) holder.itemView;\n",
    "FilterTabsView guard drawSelector",
)

# Disable tight dp(9) clipPath inset in M3 mode so 33dp Connected Button Group segments aren't clipped
patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-noclip-folders",
    "    protected void dispatchDraw(@NonNull Canvas canvas) {\n"
    "        canvas.save();\n"
    "        canvas.clipPath(clipPath);\n",
    "    protected void dispatchDraw(@NonNull Canvas canvas) {\n"
    "        canvas.save();\n"
    "        if (!org.telegram.messenger.TelegyouExpressive.design()) { canvas.clipPath(clipPath); } // telegyou:v30-noclip-folders\n",
    "FilterTabsView unclipped Connected Button Group bounds",
)

# Reserve AddFolderView width in FilterTabsView.onMeasure so tabs + '+' button distribute cleanly
patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-measure-addbtn",
    "                int prevWidth = additionalTabWidth;\n"
    "                additionalTabWidth = trueTabsWidth < width ? (width - trueTabsWidth) / tabs.size() : 0;\n",
    "                int prevWidth = additionalTabWidth;\n"
    "                int availWidth = Math.max(dp(60), width - (showAddFolderButton() ? dp(42) : 0)); // telegyou:v30-measure-addbtn\n"
    "                additionalTabWidth = trueTabsWidth < availWidth ? (availWidth - trueTabsWidth) / tabs.size() : 0;\n",
    "FilterTabsView.onMeasure reserve space for '+' button",
)

# Update ListAdapter & TouchHelperCallback for AddFolderView (viewType 1)
patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-adapter-addbtn",
    """        @Override
        public int getItemCount() {
            return tabs.size();
        }

        @Override
        public long getItemId(int position) {
            return positionToStableId.get(position);
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return true;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new RecyclerListView.Holder(new TabView(mContext));
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            TabView tabView = (TabView) holder.itemView;
            int oldId = tabView.currentTab != null ? tabView.getId() : -1;
            tabView.setTab(tabs.get(position), position);
            if (oldId != tabView.getId()) {
                tabView.progressToLocked = tabView.currentTab.isLocked ? 1f : 0;
            }
        }

        @Override
        public int getItemViewType(int i) {
            return 0;
        }""",
    """        @Override
        public int getItemCount() { // telegyou:v30-adapter-addbtn
            return tabs.size() + (showAddFolderButton() ? 1 : 0);
        }

        @Override
        public long getItemId(int position) {
            return position >= tabs.size() ? -9999L : positionToStableId.get(position);
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return true;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == 1) {
                return new RecyclerListView.Holder(new AddFolderView(mContext));
            }
            return new RecyclerListView.Holder(new TabView(mContext));
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (!(holder.itemView instanceof TabView) || position >= tabs.size()) {
                holder.itemView.invalidate();
                return;
            }
            TabView tabView = (TabView) holder.itemView;
            int oldId = tabView.currentTab != null ? tabView.getId() : -1;
            tabView.setTab(tabs.get(position), position);
            if (oldId != tabView.getId()) {
                tabView.progressToLocked = tabView.currentTab.isLocked ? 1f : 0;
            }
        }

        @Override
        public int getItemViewType(int i) {
            return i >= tabs.size() ? 1 : 0;
        }""",
    "FilterTabsView.ListAdapter trailing '+' AddFolderView item",
)

patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-touchhelper-guard",
    "        @Override\n"
    "        public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {\n",
    "        @Override\n"
    "        public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {\n"
    "            if (!(viewHolder.itemView instanceof TabView)) return makeMovementFlags(0, 0); // telegyou:v30-touchhelper-guard\n",
    "FilterTabsView.TouchHelperCallback movement flags guard",
)

patch_once(
    UI + "Components/FilterTabsView.java",
    "telegyou:v30-onmove-guard",
    "        @Override\n"
    "        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder source, @NonNull RecyclerView.ViewHolder target) {\n",
    "        @Override\n"
    "        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder source, @NonNull RecyclerView.ViewHolder target) {\n"
    "            if (!(source.itemView instanceof TabView) || !(target.itemView instanceof TabView)) return false; // telegyou:v30-onmove-guard\n",
    "FilterTabsView.TouchHelperCallback onMove guard",
)

# Wire '+' folder creation & context menu "Create New Folder" in DialogsActivity
patch_once(
    UI + "DialogsActivity.java",
    "telegyou:v30-dialogs-add-folder",
    "                @Override\n"
    "                public void onDeletePressed(int id) {\n"
    "                    showDeleteAlert(getMessagesController().getDialogFilters().get(id));\n"
    "                }\n"
    "            });\n",
    """                @Override
                public void onDeletePressed(int id) {
                    showDeleteAlert(getMessagesController().getDialogFilters().get(id));
                }
            });
            filterTabsView.setOnAddFolderClick(() -> { // telegyou:v30-dialogs-add-folder
                int count = getMessagesController().getDialogFilters().size();
                if ((count - 1 >= getMessagesController().config.dialogFiltersLimitDefault.get() && !getUserConfig().isPremium())
                        || count >= getMessagesController().config.dialogFiltersLimitPremium.get()) {
                    showDialog(new org.telegram.ui.Components.Premium.LimitReachedBottomSheet(DialogsActivity.this, getContext(), org.telegram.ui.Components.Premium.LimitReachedBottomSheet.TYPE_FOLDERS, currentAccount, getResourceProvider()));
                    return;
                }
                presentFragment(new FilterCreateActivity());
            });
""",
    "DialogsActivity wire '+' AddFolderView to FilterCreateActivity",
)

patch_once(
    UI + "DialogsActivity.java",
    "telegyou:v30-menu-create-folder",
    "                            .add(R.drawable.msg_edit, defaultTab ? LocaleController.getString(R.string.FilterEditAll) : LocaleController.getString(R.string.FilterEdit), () -> {\n"
    "                                presentFragment(defaultTab ? new FiltersSetupActivity() : new FilterCreateActivity(dialogFilter));\n"
    "                            })\n",
    "                            .add(R.drawable.msg_edit, defaultTab ? LocaleController.getString(R.string.FilterEditAll) : LocaleController.getString(R.string.FilterEdit), () -> {\n"
    "                                presentFragment(defaultTab ? new FiltersSetupActivity() : new FilterCreateActivity(dialogFilter));\n"
    "                            })\n"
    "                            .add(R.drawable.msg_folders, LocaleController.getString(R.string.CreateNewFilter), () -> { // telegyou:v30-menu-create-folder\n"
    "                                int count = getMessagesController().getDialogFilters().size();\n"
    "                                if ((count - 1 >= getMessagesController().config.dialogFiltersLimitDefault.get() && !getUserConfig().isPremium()) || count >= getMessagesController().config.dialogFiltersLimitPremium.get()) {\n"
    "                                    showDialog(new org.telegram.ui.Components.Premium.LimitReachedBottomSheet(DialogsActivity.this, getContext(), org.telegram.ui.Components.Premium.LimitReachedBottomSheet.TYPE_FOLDERS, currentAccount, getResourceProvider()));\n"
    "                                } else {\n"
    "                                    presentFragment(new FilterCreateActivity());\n"
    "                                }\n"
    "                            })\n",
    "DialogsActivity folder context menu CreateNewFilter action",
)


# ==============================================================================
# 5) App-Wide M3 Expressive Redesign: Welcome Screen, Pager, TextFields, Checkboxes, Radios
# ==============================================================================

# 5a) IntroActivity: 12-Sided Cookie M3 Expressive backdrop, dark-mode-aware status bar, tonal language pill
patch_once(
    UI + "IntroActivity.java",
    "TelegyouExpressive.createCookie12Backdrop",
    "        TextureView textureView = new TextureView(context);\n"
    "        frameLayout2.addView(textureView, LayoutHelper.createFrame(ICON_WIDTH_DP, ICON_HEIGHT_DP, Gravity.CENTER));\n",
    "        frameLayout2.addView(org.telegram.messenger.TelegyouExpressive.createCookie12Backdrop(context, 224), LayoutHelper.createFrame(224, 224, Gravity.CENTER));\n"
    "        TextureView textureView = new TextureView(context);\n"
    "        frameLayout2.addView(textureView, LayoutHelper.createFrame(ICON_WIDTH_DP, ICON_HEIGHT_DP, Gravity.CENTER));\n",
    "IntroActivity 12-Sided Cookie M3 Expressive backdrop",
)

patch_once(
    UI + "IntroActivity.java",
    "TelegyouExpressive.styleIntroLanguagePill",
    "        frameContainerView.addView(switchLanguageTextView, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, 30, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, 20));\n",
    "        frameContainerView.addView(switchLanguageTextView, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, 36, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, 18));\n"
    "        org.telegram.messenger.TelegyouExpressive.styleIntroLanguagePill(switchLanguageTextView);\n",
    "IntroActivity tonal language pill",
)

patch_once(
    UI + "IntroActivity.java",
    "telegyou:v30-intro-statusbar",
    "    @Override\n"
    "    public boolean hasForceLightStatusBar() {\n"
    "        return true;\n"
    "    }\n",
    "    @Override\n"
    "    public boolean hasForceLightStatusBar() {\n"
    "        return !org.telegram.messenger.TelegyouExpressive.design() || !Theme.isCurrentThemeDark(); // telegyou:v30-intro-statusbar\n"
    "    }\n",
    "IntroActivity dark-mode-aware status bar",
)

patch_once(
    UI + "IntroActivity.java",
    "telegyou:v30-intro-themerefresh",
    "            if (switchLanguageTextView != null) {\n"
    "                switchLanguageTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));\n"
    "            }\n",
    "            if (switchLanguageTextView != null) {\n"
    "                switchLanguageTextView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueText4));\n"
    "                org.telegram.messenger.TelegyouExpressive.styleIntroLanguagePill(switchLanguageTextView); // telegyou:v30-intro-themerefresh\n"
    "            }\n"
    "            org.telegram.messenger.TelegyouExpressive.styleIntroButton(startMessagingButtonBackground, startMessagingButton);\n",
    "IntroActivity live theme colors sync",
)

# 5b) BottomPagesView: M3 Expressive expanding pill pager indicator
patch_once(
    UI + "Components/BottomPagesView.java",
    "TelegyouExpressive.drawM3BottomPages",
    "    @Override\n"
    "    protected void onDraw(Canvas canvas) {\n",
    "    @Override\n"
    "    protected void onDraw(Canvas canvas) {\n"
    "        if (viewPager != null) currentPage = viewPager.getCurrentItem();\n"
    "        if (org.telegram.messenger.TelegyouExpressive.drawM3BottomPages(canvas, this, pagesCount, currentPage, scrollPosition, progress)) { return; }\n",
    "BottomPagesView M3 Expressive pill indicator",
)

# 5c) OutlineTextContainerView: 16dp M3 Expressive rounded text fields (Login, Phone, Name, Bio, Folder name)
patch_once(
    UI + "Components/OutlineTextContainerView.java",
    "telegyou:v30-outline-field",
    "        canvas.drawRoundRect(rect, AndroidUtilities.dp(8), AndroidUtilities.dp(8), outlinePaint);\n",
    "        float m3FieldRad = AndroidUtilities.dp(org.telegram.messenger.TelegyouExpressive.design() ? 16 : 8); // telegyou:v30-outline-field\n"
    "        canvas.drawRoundRect(rect, m3FieldRad, m3FieldRad, outlinePaint);\n",
    "OutlineTextContainerView 16dp M3 Expressive radius",
)

# 5d) CheckBoxSquare & RadioButton: crisp M3 Expressive vector geometry
patch_once(
    UI + "Components/CheckBoxSquare.java",
    "TelegyouExpressive.drawM3CheckBoxSquare",
    "    protected void onDraw(Canvas canvas) {\n"
    "        if (getVisibility() != VISIBLE) {\n"
    "            return;\n"
    "        }\n",
    "    protected void onDraw(Canvas canvas) {\n"
    "        if (getVisibility() != VISIBLE) {\n"
    "            return;\n"
    "        }\n"
    "        if (org.telegram.messenger.TelegyouExpressive.drawM3CheckBoxSquare(canvas, getMeasuredWidth(), getMeasuredHeight(), progress, isDisabled, resourcesProvider != null ? resourcesProvider.isDark() : Theme.isCurrentThemeDark())) { return; }\n",
    "CheckBoxSquare M3 Expressive vector check",
)

patch_once(
    UI + "Components/RadioButton.java",
    "TelegyouExpressive.drawM3RadioButton",
    "    @Override\n"
    "    protected void onDraw(Canvas canvas) {\n",
    "    @Override\n"
    "    protected void onDraw(Canvas canvas) {\n"
    "        if (org.telegram.messenger.TelegyouExpressive.drawM3RadioButton(canvas, getMeasuredWidth(), getMeasuredHeight(), size, progress, icon, Theme.isCurrentThemeDark())) { return; }\n",
    "RadioButton M3 Expressive ring & dot",
)


# ==============================================================================
# 6) Deep Performance Optimizations + Mod Foundation M3 Polish + Version 3.0.0
# ==============================================================================

# 6a) TelegyouTheme: bump VERSION to "Telegyou 3.0.0", eliminate slow JNI Resources.getIdentifier("system_accent1_500"),
#     and cache accent/bg/glass per TelegyouTheme.version!
patch_once(
    MSG + "TelegyouTheme.java",
    '"Telegyou 3.0.0"',
    '    public static final String VERSION = "Telegyou 2.3.0";',
    '    public static final String VERSION = "Telegyou 3.0.0";',
    "TelegyouTheme VERSION 3.0.0",
)

patch_once(
    MSG + "TelegyouTheme.java",
    "telegyou:v30-fast-theme-cache",
    """    public static int accentIndex() {
        try {
            return clamp(prefs().getInt("accent", 0), ACCENTS.length);
        } catch (Throwable t) {
            return 0;
        }
    }

    public static boolean accentAuto() {
        try {
            return prefs().getBoolean("accent_auto", true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void setAccentAuto(boolean on) {
        try {
            prefs().edit().putBoolean("accent_auto", on).apply();
        } catch (Throwable ignored) {
        }
        version++;
        TelegyouDesignSwitch.version++;
    }

    /** Акцент, подходящий текущей теме (тёмная/светлая). */
    public static int autoAccent() {
        try {
            android.content.res.Resources res = ApplicationLoader.applicationContext.getResources();
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                int id = res.getIdentifier("system_accent1_500", "color", "android");
                if (id != 0) {
                    return res.getColor(id, ApplicationLoader.applicationContext.getTheme());
                }
            }
            boolean dark = (res.getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            return dark ? 0xFF9B5CFF : 0xFF38BDF8;
        } catch (Throwable t) {
            return ACCENTS[0];
        }
    }""",
    """    private static volatile int cVer = Integer.MIN_VALUE;
    private static volatile int cAccentIdx;
    private static volatile boolean cAccentAuto = true;
    private static volatile int cBgIdx;
    private static volatile boolean cGlass = true;

    private static void syncCache() { // telegyou:v30-fast-theme-cache
        int v = version;
        if (cVer == v || ApplicationLoader.applicationContext == null) {
            return;
        }
        try {
            SharedPreferences p = prefs();
            cAccentIdx = clamp(p.getInt("accent", 0), ACCENTS.length);
            cAccentAuto = p.getBoolean("accent_auto", true);
            cBgIdx = clamp(p.getInt("bg", 0), BGS.length);
            cGlass = p.getBoolean("glass", true);
            cVer = v;
        } catch (Throwable ignored) {
        }
    }

    public static int accentIndex() {
        syncCache();
        return cAccentIdx;
    }

    public static boolean accentAuto() {
        syncCache();
        return cAccentAuto;
    }

    public static void setAccentAuto(boolean on) {
        try {
            prefs().edit().putBoolean("accent_auto", on).apply();
        } catch (Throwable ignored) {
        }
        version++;
        TelegyouDesignSwitch.version++;
    }

    /** Акцент, подходящий текущей теме (тёмная/светлая) без медленного JNI Resources.getIdentifier. */
    public static int autoAccent() {
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                return ctx.getColor(android.R.color.system_accent1_500);
            }
            boolean dark = (ctx.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            return dark ? 0xFF9B5CFF : 0xFF38BDF8;
        } catch (Throwable t) {
            return ACCENTS[0];
        }
    }""",
    "TelegyouTheme O(1) volatile cache & direct system_accent1_500 lookup",
)

patch_once(
    MSG + "TelegyouTheme.java",
    "telegyou:v30-fast-bg-glass",
    """    public static int bgIndex() {
        try {
            return clamp(prefs().getInt("bg", 0), BGS.length);
        } catch (Throwable t) {
            return 0;
        }
    }

    public static void setBgIndex(int i) {
        try {
            prefs().edit().putInt("bg", clamp(i, BGS.length)).apply();
        } catch (Throwable ignored) {
        }
        version++;
        TelegyouDesignSwitch.version++;
    }

    public static int bgColor() {
        return BGS[bgIndex()];
    }

    public static boolean glass() {
        try {
            return prefs().getBoolean("glass", true);
        } catch (Throwable t) {
            return true;
        }
    }""",
    """    public static int bgIndex() { // telegyou:v30-fast-bg-glass
        syncCache();
        return cBgIdx;
    }

    public static void setBgIndex(int i) {
        try {
            prefs().edit().putInt("bg", clamp(i, BGS.length)).apply();
        } catch (Throwable ignored) {
        }
        version++;
        TelegyouDesignSwitch.version++;
    }

    public static int bgColor() {
        return BGS[bgIndex()];
    }

    public static boolean glass() {
        syncCache();
        return cGlass;
    }""",
    "TelegyouTheme O(1) bgIndex & glass cache",
)

# 6a-2) TelegyouStyle: cache labelStyle(), dimPercent(), and rendered SVG bitmaps for zero-lag ChatMessageCell scrolling
patch_once(
    MSG + "TelegyouStyle.java",
    "telegyou:v30-fast-style-cache",
    """    public static int labelStyle() {
        try {
            return clamp(prefs().getInt("label", 1), LABEL_TEXT.length);
        } catch (Throwable t) {
            return 1;
        }
    }

    public static void setLabelStyle(int v) {
        try {
            prefs().edit().putInt("label", clamp(v, LABEL_TEXT.length)).apply();
        } catch (Throwable ignored) {
        }
    }""",
    """    private static volatile int cachedLabelStyle = -1;
    private static volatile int cachedDimPct = -1;
    private static final Bitmap[] CACHED_SVG_BITMAPS = new Bitmap[16];

    public static int labelStyle() { // telegyou:v30-fast-style-cache
        int s = cachedLabelStyle;
        if (s < 0) {
            try {
                s = clamp(prefs().getInt("label", 1), LABEL_TEXT.length);
            } catch (Throwable t) {
                s = 1;
            }
            cachedLabelStyle = s;
        }
        return s;
    }

    public static void setLabelStyle(int v) {
        int clamped = clamp(v, LABEL_TEXT.length);
        cachedLabelStyle = clamped;
        try {
            prefs().edit().putInt("label", clamped).apply();
        } catch (Throwable ignored) {
        }
    }""",
    "TelegyouStyle O(1) labelStyle cache",
)

patch_once(
    MSG + "TelegyouStyle.java",
    "telegyou:v30-fast-dim-cache",
    """    public static int dimPercent() {
        try {
            SharedPreferences p = prefs();
            int v = p.getInt("dim_pct", -1);
            if (v < 0) {
                v = OLD_DIM[clamp(p.getInt("dim", 0), OLD_DIM.length)];
            }
            return v < 10 ? 10 : (v > 100 ? 100 : v);
        } catch (Throwable t) {
            return 100;
        }
    }

    public static void setDimPercent(int v) {
        try {
            int x = v < 10 ? 10 : (v > 100 ? 100 : v);
            prefs().edit().putInt("dim_pct", x).apply();
        } catch (Throwable ignored) {
        }
    }""",
    """    public static int dimPercent() { // telegyou:v30-fast-dim-cache
        int cached = cachedDimPct;
        if (cached >= 10) {
            return cached;
        }
        try {
            SharedPreferences p = prefs();
            int v = p.getInt("dim_pct", -1);
            if (v < 0) {
                v = OLD_DIM[clamp(p.getInt("dim", 0), OLD_DIM.length)];
            }
            cached = v < 10 ? 10 : (v > 100 ? 100 : v);
            cachedDimPct = cached;
            return cached;
        } catch (Throwable t) {
            return 100;
        }
    }

    public static void setDimPercent(int v) {
        int x = v < 10 ? 10 : (v > 100 ? 100 : v);
        cachedDimPct = x;
        try {
            prefs().edit().putInt("dim_pct", x).apply();
        } catch (Throwable ignored) {
        }
    }""",
    "TelegyouStyle O(1) dimPercent cache",
)

patch_once(
    MSG + "TelegyouStyle.java",
    "CACHED_SVG_BITMAPS[style]",
    """            String svg = "<svg width=\\"24\\" height=\\"24\\" viewBox=\\"0 0 24 24\\"><path fill=\\"#E1C7FF\\" d=\\"" + path + "\\"/></svg>";
            Bitmap bitmap = TelegyouSvg.render(new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)), 48);""",
    """            Bitmap bitmap = (style >= 0 && style < CACHED_SVG_BITMAPS.length) ? CACHED_SVG_BITMAPS[style] : null;
            if (bitmap == null) {
                String svg = "<svg width=\\"24\\" height=\\"24\\" viewBox=\\"0 0 24 24\\"><path fill=\\"#E1C7FF\\" d=\\"" + path + "\\"/></svg>";
                bitmap = TelegyouSvg.render(new ByteArrayInputStream(svg.getBytes(StandardCharsets.UTF_8)), 48);
                if (bitmap != null && style >= 0 && style < CACHED_SVG_BITMAPS.length) {
                    CACHED_SVG_BITMAPS[style] = bitmap;
                }
            }""",
    "TelegyouStyle O(1) SVG bitmap cache",
)

# 6b) TelegyouUi: cache SVG Paths via TelegyouExpressive.svgPath & pause 26s infinite Bg ValueAnimator in M3 mode
patch_once(
    UI + "TelegyouUi.java",
    "TelegyouExpressive.svgPath",
    """        public void setPath(String data) {
            try {
                path = PathParser.createPathFromPathData(data);
                path.setFillType(Path.FillType.EVEN_ODD);
            } catch (Throwable t) {
                path = null;
            }
            invalidate();
        }""",
    """        public void setPath(String data) {
            path = org.telegram.messenger.TelegyouExpressive.svgPath(data);
            invalidate();
        }""",
    "TelegyouUi.Icon O(1) cached SVG path lookup",
)

patch_once(
    UI + "TelegyouUi.java",
    "telegyou:v30-pause-bg-anim",
    """        public void refresh() {
            shader = null;
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (anim == null) {""",
    """        public void refresh() { // telegyou:v30-pause-bg-anim
            shader = null;
            if (org.telegram.messenger.TelegyouExpressive.design()) {
                if (anim != null) {
                    anim.cancel();
                    anim = null;
                }
            } else if (isAttachedToWindow() && anim == null) {
                startAnim();
            }
            invalidate();
        }

        private void startAnim() {
            if (anim == null && !org.telegram.messenger.TelegyouExpressive.design()) {
                anim = ValueAnimator.ofFloat(0f, 1f);
                anim.setDuration(26000);
                anim.setRepeatCount(ValueAnimator.INFINITE);
                anim.setInterpolator(new LinearInterpolator());
                anim.addUpdateListener(a -> {
                    if (org.telegram.messenger.TelegyouExpressive.design()) {
                        if (anim != null) { anim.cancel(); anim = null; }
                        return;
                    }
                    t = (Float) a.getAnimatedValue();
                    invalidate();
                });
                anim.start();
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (org.telegram.messenger.TelegyouExpressive.design()) {
                return;
            }
            if (anim == null) {""",
    "TelegyouUi.Bg pause infinite animator in M3 Expressive mode",
)

# 6c) TelegyouPage: dynamic M3 navigationBarColor & secondaryContainer back button
patch_once(
    UI + "TelegyouPage.java",
    "telegyou:v30-page-navbar",
    """    @Override
    public int getNavigationBarColor() {
        return TelegyouTheme.bgColor();
    }""",
    """    @Override
    public int getNavigationBarColor() { // telegyou:v30-page-navbar
        return org.telegram.messenger.TelegyouExpressive.design()
                ? org.telegram.messenger.TelegyouExpressive.surfaceContainerLow()
                : TelegyouTheme.bgColor();
    }""",
    "TelegyouPage M3 navigation bar color",
)

# 6d) GhostMode: O(1) in-memory volatile boolean cache for network request hot-path (ConnectionsManager)
ghost_path = Path(MSG + "GhostMode.java")
gs = ghost_path.read_text(encoding="utf-8")
if "cLoaded" not in gs:
    new_ghost = '''package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.tgnet.TLObject;

import java.util.HashSet;
import java.util.Set;

/** Telegyou 3.0.0: O(1) cached GhostMode & deleted message protection. */
public class GhostMode {

    private static final String PREFS = "telegyou";
    private static Context appContext;
    private static Set<String> deleted;
    private static volatile int blockedCount = -1;

    private static volatile boolean cLoaded;
    private static volatile boolean cNoRead = true;
    private static volatile boolean cNoStories = true;
    private static volatile boolean cNoTyping = true;
    private static volatile boolean cNoOnline = true;
    private static volatile boolean cKeepDeleted = true;
    private static volatile boolean cKeepBurn = true;

    public static void init(Context context) {
        appContext = context;
        ensureCache();
    }

    private static SharedPreferences prefs() {
        Context c = appContext != null ? appContext : ApplicationLoader.applicationContext;
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void ensureCache() {
        if (cLoaded) {
            return;
        }
        try {
            SharedPreferences p = prefs();
            cNoRead = p.getBoolean("no_read", true);
            cNoStories = p.getBoolean("no_stories", true);
            cNoTyping = p.getBoolean("no_typing", true);
            cNoOnline = p.getBoolean("no_online", true);
            cKeepDeleted = p.getBoolean("keep_deleted", true);
            cKeepBurn = p.getBoolean("keep_burn", true);
            blockedCount = p.getInt("blocked", 0);
            cLoaded = true;
        } catch (Throwable ignored) {
        }
    }

    public static boolean get(String key) {
        ensureCache();
        if ("no_read".equals(key)) return cNoRead;
        if ("no_stories".equals(key)) return cNoStories;
        if ("no_typing".equals(key)) return cNoTyping;
        if ("no_online".equals(key)) return cNoOnline;
        if ("keep_deleted".equals(key)) return cKeepDeleted;
        if ("keep_burn".equals(key)) return cKeepBurn;
        try {
            return prefs().getBoolean(key, true);
        } catch (Throwable t) {
            return true;
        }
    }

    public static void set(String key, boolean value) {
        ensureCache();
        if ("no_read".equals(key)) cNoRead = value;
        else if ("no_stories".equals(key)) cNoStories = value;
        else if ("no_typing".equals(key)) cNoTyping = value;
        else if ("no_online".equals(key)) cNoOnline = value;
        else if ("keep_deleted".equals(key)) cKeepDeleted = value;
        else if ("keep_burn".equals(key)) cKeepBurn = value;
        try {
            prefs().edit().putBoolean(key, value).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean keepDeleted() {
        ensureCache();
        return cKeepDeleted;
    }

    private static synchronized void bump() {
        try {
            ensureCache();
            if (blockedCount < 0) {
                blockedCount = prefs().getInt("blocked", 0);
            }
            blockedCount++;
            prefs().edit().putInt("blocked", blockedCount).apply();
        } catch (Throwable ignored) {
        }
    }

    public static int blocked() {
        ensureCache();
        return Math.max(0, blockedCount);
    }

    /** Fast O(1) hot-path check on outgoing TLObject requests without lowercasing full class paths. */
    public static boolean shouldBlock(TLObject request) {
        if (request == null) {
            return false;
        }
        ensureCache();
        if (!cNoRead && !cNoStories && !cNoTyping && !cNoOnline) {
            return false;
        }
        String simple = request.getClass().getSimpleName();
        boolean block = false;
        if (simple.contains("readHistory") || simple.contains("readMessageContents")) {
            block = cNoRead;
        } else if (simple.contains("readStories") || simple.contains("incrementStoryViews")) {
            block = cNoStories;
        } else if (simple.contains("setTyping")) {
            block = cNoTyping;
        } else if (simple.contains("updateStatus")) {
            if (cNoOnline) {
                try {
                    request.getClass().getField("offline").setBoolean(request, true);
                } catch (Throwable ignored) {
                }
                bump();
            }
        }
        if (block) {
            bump();
        }
        return block;
    }

    private static synchronized Set<String> deletedSet() {
        if (deleted == null) {
            deleted = new HashSet<>();
            try {
                Set<String> saved = prefs().getStringSet("deleted_ids", null);
                if (saved != null) {
                    deleted.addAll(saved);
                }
            } catch (Throwable ignored) {
            }
        }
        return deleted;
    }

    private static String key(long channelId, int messageId) {
        return channelId + "_" + messageId;
    }

    public static synchronized void markDeleted(long channelId, int messageId) {
        Set<String> set = deletedSet();
        if (set.add(key(channelId, messageId))) {
            try {
                prefs().edit().putStringSet("deleted_ids", new HashSet<>(set)).apply();
            } catch (Throwable ignored) {
            }
        }
    }

    public static synchronized boolean isDeleted(long channelId, int messageId) {
        return deletedSet().contains(key(channelId, messageId));
    }

    private static boolean keepMineFlag = false;

    public static synchronized void setKeepMine(boolean value) {
        keepMineFlag = value;
    }

    public static synchronized boolean takeKeepMine() {
        boolean r = keepMineFlag;
        keepMineFlag = false;
        return r;
    }

    public static String selfStatus(String original) {
        try {
            if (get("no_online")) {
                return "Онлайн?";
            }
        } catch (Throwable ignored) {
        }
        return original;
    }
}
'''
    ghost_path.write_text(to_ascii(new_ghost), encoding="ascii")
    print("v30: GhostMode upgraded with O(1) volatile cache")


# ==============================================================================
# 7) WebView Mod Settings (TelegyouWebFragment + assets/telegyou/index.html)
#    -> Dynamic M3 Expressive Palette, Connected Button Group Dock, M3 Sliders,
#       Version 3.0.0 & Combined "Что нового · 3.0.0" (3.0.0 + all 2.3.0 items!)
# ==============================================================================

patch_once(
    UI + "TelegyouWebFragment.java",
    "m3_expressive",
    '                o.put("blocked", GhostMode.blocked());',
    '''                o.put("blocked", GhostMode.blocked());
                boolean m3On = org.telegram.messenger.TelegyouExpressive.design();
                boolean m3Dark = Theme.isCurrentThemeDark();
                org.telegram.messenger.TelegyouExpressive.Palette m3Pal = org.telegram.messenger.TelegyouExpressive.palette(m3Dark);
                o.put("m3_expressive", m3On);
                o.put("m3_dark", m3Dark);
                o.put("m3_primary", String.format("#%06X", 0xFFFFFF & m3Pal.primary));
                o.put("m3_on_primary", String.format("#%06X", 0xFFFFFF & m3Pal.onPrimary));
                o.put("m3_surface", String.format("#%06X", 0xFFFFFF & m3Pal.surface));
                o.put("m3_surface_low", String.format("#%06X", 0xFFFFFF & m3Pal.surfaceContainerLow));
                o.put("m3_card", String.format("#%06X", 0xFFFFFF & m3Pal.card));
                o.put("m3_sec_container", String.format("#%06X", 0xFFFFFF & m3Pal.secondaryContainer));
                o.put("m3_on_sec_container", String.format("#%06X", 0xFFFFFF & m3Pal.onSecondaryContainer));
                o.put("m3_on_surface", String.format("#%06X", 0xFFFFFF & m3Pal.onSurface));
                o.put("m3_on_surface_variant", String.format("#%06X", 0xFFFFFF & m3Pal.onSurfaceVariant));
                o.put("m3_btn_sel", String.format("#%06X", 0xFFFFFF & m3Pal.buttonGroupSelected));
                o.put("m3_on_btn_sel", String.format("#%06X", 0xFFFFFF & m3Pal.onButtonGroupSelected));''',
    "TelegyouWebFragment pass live M3 Expressive palette to WebView",
)

html_path = Path("TMessagesProj/src/main/assets/telegyou/index.html")
hs = html_path.read_text(encoding="utf-8")

if "telegyou-v30-m3" not in hs:
    # 7a) Bump displayed version 2.3.0 -> 3.0.0
    hs = hs.replace(
        "${T('Версия')} 2.3.0 • Telegyou",
        "${T('Версия')} 3.0.0 • Telegyou",
    )

    # 7b) Prepend all 3.0.0 What's New items while keeping EVERY existing 2.3.0 item intact!
    old_wn_title = "<h2>Что нового · 2.3.0</h2><p>Новые возможности и улучшения Telegyou.</p><ul>"
    new_wn_title = (
        "<h2>Что нового · 3.0.0</h2><p>Большое обновление Material 3 Expressive и все новые функции Telegyou.</p><ul>\n"
        "<li><b>Полный редизайн Material 3 Expressive</b>: единая дизайн-система от экрана приветствия и входа до чатов, настроек Telegram и мода с динамической адаптацией под светлую/тёмную тему и цветовую палитру.</li>\n"
        "<li><b>Новые слайдеры M3 Expressive</b>: все ползунки в приложении и моде заменены на M3 Slider с раздельным треком, вертикальной ручкой в зазоре, точками шагов и всплывающим индикатором значения.</li>\n"
        "<li><b>Нижняя панель на базе Button Groups</b>: связанные кнопки с пружинной анимацией ширины, морфингом углов (8dp → капсула) и исправленными локализованными подписями вкладок («Чаты», «Контакты», «Звонки», «Настройки», «Профиль»).</li>\n"
        "<li><b>Обновлённая панель папок чатов</b>: единый стиль Connected Button Groups, корректная отрисовка фона под текстом и удобная связанная кнопка «+» для мгновенного создания и добавления новых папок.</li>\n"
        "<li><b>Векторные SVG-иконки и формы</b>: чёткие иконки Material Symbols Rounded и фирменная форма 12-Sided Cookie на экране приветствия и в карточках мода.</li>\n"
        "<li><b>Максимальная оптимизация интерфейса и мода</b>: O(1) кэш тональной палитры, SVG-путей и сетевых флагов призрака, 0 аллокаций при прокрутке списков чатов и настроек, отключение фоновых аниматоров в режиме M3.</li>"
    )
    if old_wn_title not in hs:
        raise SystemExit("ERROR v30: What's New 2.3.0 header not found in index.html")
    hs = hs.replace(old_wn_title, new_wn_title, 1)

    # Update localStorage version trigger from '2.3.0' to '3.0.0' so all users see the combined 3.0.0 release notes once
    hs = hs.replace(
        "localStorage.setItem('telegyou_whats_new_version','2.3.0')",
        "localStorage.setItem('telegyou_whats_new_version','3.0.0')",
    ).replace(
        "localStorage.getItem('telegyou_whats_new_version')!=='2.3.0'",
        "localStorage.getItem('telegyou_whats_new_version')!=='3.0.0'",
    )

    # 7c) Upgrade range inputs in index.html with live oninput + M3 split-track CSS variable (--val)
    hs = hs.replace(
        'onchange="setDim(Number(this.value))" />',
        'oninput="this.style.setProperty(\'--m3-pct\',((this.value-this.min)/(this.max-this.min)*100)+\'%\');setDim(Number(this.value))" onchange="setDim(Number(this.value))" style="width:100%;--m3-pct:${((state.deletedOpacity-10)/90)*100}%;" />',
    )

    # 7d) Inject M3 Expressive CSS & dynamic palette sync script (Connected Button Group dock, M3 Sliders, M3 Switches, Light/Dark WhatsNew card)
    m3_web_css = """
/* telegyou-v30-m3 */
input[type="range"] {
  -webkit-appearance: none;
  appearance: none;
  width: 100%;
  height: 24px;
  border-radius: 8px;
  background: linear-gradient(to right,
    var(--m3-pri, var(--accent)) 0%,
    var(--m3-pri, var(--accent)) calc(var(--m3-pct, 50%) - 6px),
    transparent calc(var(--m3-pct, 50%) - 6px),
    transparent calc(var(--m3-pct, 50%) + 6px),
    var(--m3-sec-cont, rgba(168,126,255,0.24)) calc(var(--m3-pct, 50%) + 6px),
    var(--m3-sec-cont, rgba(168,126,255,0.24)) 100%);
  outline: none;
  margin: 10px 0;
}
input[type="range"]::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 4px;
  height: 40px;
  border-radius: 2px;
  background: var(--m3-pri, var(--accent));
  box-shadow: 0 0 0 5px var(--m3-card, transparent);
  cursor: pointer;
  transition: width 0.14s ease, height 0.14s ease;
}
input[type="range"]:active::-webkit-slider-thumb {
  width: 2.5px;
  height: 44px;
}
body.m3-expressive {
  background: var(--m3-surf-low) !important;
  color: var(--m3-on-surf) !important;
}
body.m3-expressive .bg-orb,
body.m3-expressive .ambient-glow {
  display: none !important;
}
body.m3-expressive .card,
body.m3-expressive .tile-card,
body.m3-expressive .deleted-preview-box {
  background: var(--m3-card) !important;
  border: none !important;
  border-radius: 20px !important;
  box-shadow: none !important;
  backdrop-filter: none !important;
  -webkit-backdrop-filter: none !important;
  color: var(--m3-on-surf) !important;
}
body.m3-expressive .hero-title,
body.m3-expressive .tile-title,
body.m3-expressive h1, body.m3-expressive h2 {
  color: var(--m3-on-surf) !important;
  -webkit-text-fill-color: var(--m3-on-surf) !important;
}
body.m3-expressive .subtext,
body.m3-expressive .version-trigger {
  color: var(--m3-on-var) !important;
  -webkit-text-fill-color: var(--m3-on-var) !important;
}
body.m3-expressive .section-label {
  color: var(--m3-pri) !important;
  font-weight: 700 !important;
}
body.m3-expressive .icon-badge,
body.m3-expressive .bell-btn {
  background: var(--m3-sec-cont) !important;
  color: var(--m3-on-sec-cont) !important;
  border: none !important;
  border-radius: 14px !important;
}
body.m3-expressive .update-btn,
body.m3-expressive .go-btn,
body.m3-expressive .tgy-whats-new-button {
  background: var(--m3-pri) !important;
  color: var(--m3-on-pri) !important;
  -webkit-text-fill-color: var(--m3-on-pri) !important;
  border: none !important;
  border-radius: 999px !important;
  box-shadow: none !important;
}
/* Connected Button Group Dock in WebView */
body.m3-expressive #dock-bar {
  background: transparent !important;
  border: none !important;
  box-shadow: 0 6px 20px rgba(0,0,0,0.16) !important;
  backdrop-filter: none !important;
  -webkit-backdrop-filter: none !important;
  padding: 0 !important;
  gap: 2px !important;
  border-radius: 999px !important;
}
body.m3-expressive #nav-glass-pill {
  display: none !important;
}
body.m3-expressive #dock-bar .nav-btn {
  background: var(--m3-sec-cont) !important;
  color: var(--m3-on-sec-cont) !important;
  border-radius: 8px !important;
  margin: 0 !important;
  transition: border-radius 0.24s cubic-bezier(0.2,0.9,0.2,1), background-color 0.2s ease, flex 0.24s cubic-bezier(0.2,0.9,0.2,1) !important;
}
body.m3-expressive #dock-bar .nav-btn:first-of-type {
  border-top-left-radius: 999px !important;
  border-bottom-left-radius: 999px !important;
}
body.m3-expressive #dock-bar .nav-btn:last-of-type {
  border-top-right-radius: 999px !important;
  border-bottom-right-radius: 999px !important;
}
body.m3-expressive #dock-bar .nav-btn.active {
  background: var(--m3-btn-sel) !important;
  color: var(--m3-on-btn-sel) !important;
  border-radius: 999px !important;
  flex: 1.18 !important;
}
body.m3-expressive .switch {
  width: 52px !important;
  height: 32px !important;
  border-radius: 999px !important;
  background: var(--m3-sec-cont) !important;
  border: 2px solid var(--m3-on-var) !important;
}
body.m3-expressive .switch.on {
  background: var(--m3-pri) !important;
  border-color: var(--m3-pri) !important;
}
body.m3-expressive .tgy-whats-new-card {
  background: var(--m3-card) !important;
  color: var(--m3-on-surf) !important;
  border: none !important;
  border-radius: 28px !important;
}
body.m3-expressive .tgy-whats-new-card p,
body.m3-expressive .tgy-whats-new-card ul {
  color: var(--m3-on-var) !important;
}
body.m3-expressive .tgy-whats-new-card button {
  background: var(--m3-pri) !important;
  color: var(--m3-on-pri) !important;
  border-radius: 999px !important;
}
"""
    hs = hs.replace("</style>", m3_web_css + "\n</style>", 1)

    m3_web_js = """
<script>
(function(){
  function syncM3Palette() {
    if (!window.NATIVE || !NATIVE.load) return;
    try {
      var raw = JSON.parse(NATIVE.load());
      var b = document.body;
      if (raw && raw.m3_expressive) {
        b.classList.add('m3-expressive');
        b.classList.toggle('light-mode', !raw.m3_dark);
        var r = document.documentElement.style;
        r.setProperty('--m3-pri', raw.m3_primary);
        r.setProperty('--m3-on-pri', raw.m3_on_primary);
        r.setProperty('--m3-surf', raw.m3_surface);
        r.setProperty('--m3-surf-low', raw.m3_surface_low);
        r.setProperty('--m3-card', raw.m3_card);
        r.setProperty('--m3-sec-cont', raw.m3_sec_container);
        r.setProperty('--m3-on-sec-cont', raw.m3_on_sec_container);
        r.setProperty('--m3-on-surf', raw.m3_on_surface);
        r.setProperty('--m3-on-var', raw.m3_on_surface_variant);
        r.setProperty('--m3-btn-sel', raw.m3_btn_sel);
        r.setProperty('--m3-on-btn-sel', raw.m3_on_btn_sel);
        if (NATIVE.chrome) {
          var sub = Boolean(window.state && state.subView) || Boolean(document.querySelector('.modal-backdrop.open'));
          NATIVE.chrome(sub, raw.m3_surface_low, !raw.m3_dark);
        }
      } else {
        b.classList.remove('m3-expressive');
      }
      document.querySelectorAll('input[type="range"]').forEach(function(inp){
        var min = Number(inp.min || 0), max = Number(inp.max || 100), val = Number(inp.value || 0);
        inp.style.setProperty('--m3-pct', ((val - min) / Math.max(1, max - min) * 100) + '%');
      });
    } catch (e) {}
  }
  var origRender = window.render;
  if (typeof origRender === 'function') {
    window.render = function() {
      origRender.apply(this, arguments);
      syncM3Palette();
    };
  }
  syncM3Palette();
})();
</script>
"""
    hs = hs.replace("</body>", m3_web_js + "\n</body>", 1)
    html_path.write_text(hs, encoding="utf-8")
    print("v30: WebView index.html upgraded to Material 3 Expressive 3.0.0 + combined What's New")

print("103: Telegyou 3.0.0 Material 3 Expressive overhaul complete")
PY
