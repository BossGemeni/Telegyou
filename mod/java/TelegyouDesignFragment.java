package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.TelegyouDesignSwitch;
import org.telegram.messenger.TelegyouExpressive;
import org.telegram.messenger.TelegyouLang;
import org.telegram.messenger.TelegyouTheme;
import org.telegram.ui.ActionBar.Theme;

/** Telegyou 3.0.0: «Стиль и чаты» — Material 3 Expressive / Glassmorphism, Connected Button Groups, M3 Sliders. */
public class TelegyouDesignFragment extends TelegyouPage {

    @Override
    protected String pageTitle() {
        return TelegyouLang.t("Стиль и чаты");
    }

    public static String shortStatus() {
        if (TelegyouDesignSwitch.expressive() && !TelegyouExpressive.designRaw()) {
            return TelegyouLang.t("Выкл");
        }
        return TelegyouDesignSwitch.expressive() ? "Material 3 Expressive" : "Glassmorphism";
    }

    private View designHeroCard(Context c, boolean m3Active) {
        boolean m3 = TelegyouExpressive.design();
        TelegyouExpressive.Palette pal = TelegyouExpressive.palette();
        LinearLayout card = TelegyouUi.card(c);
        card.setPadding(TelegyouUi.dp(20), TelegyouUi.dp(18), TelegyouUi.dp(20), TelegyouUi.dp(18));

        LinearLayout topRow = new LinearLayout(c);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout badgeHost = new FrameLayout(c);
        View cookie = TelegyouExpressive.createCookie12Backdrop(c, 52);
        badgeHost.addView(cookie, new FrameLayout.LayoutParams(TelegyouUi.dp(52), TelegyouUi.dp(52), Gravity.CENTER));
        TelegyouUi.Icon sp = new TelegyouUi.Icon(c, TelegyouExpressive.SVG_SPARKLES,
                m3 ? pal.primary : TelegyouTheme.accent());
        badgeHost.addView(sp, new FrameLayout.LayoutParams(TelegyouUi.dp(24), TelegyouUi.dp(24), Gravity.CENTER));
        topRow.addView(badgeHost, new LinearLayout.LayoutParams(TelegyouUi.dp(52), TelegyouUi.dp(52)));

        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        int titleCol = m3 ? pal.onSurface : Color.WHITE;
        int subCol = m3 ? pal.onSurfaceVariant : 0x99FFFFFF;
        col.addView(TelegyouUi.text(c, m3Active ? "Material 3 Expressive" : "Glassmorphism", 18, titleCol, true));
        TextView desc = TelegyouUi.text(c,
                m3Active
                        ? TelegyouLang.t("Динамическая палитра, Connected Button Groups, слайдеры M3 и карточки 20dp")
                        : TelegyouLang.t("Чёрное стекло, тема Black, живой фон и свечение"),
                13f, subCol, false);
        LinearLayout.LayoutParams dlp = TelegyouUi.matchWrap();
        dlp.topMargin = TelegyouUi.dp(3);
        col.addView(desc, dlp);

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = TelegyouUi.dp(14);
        topRow.addView(col, clp);
        card.addView(topRow);

        String[] modes = new String[]{"Material 3", "Glassmorphism"};
        String[] modeIcons = new String[]{TelegyouExpressive.SVG_SPARKLES, TelegyouUi.FIRE};
        View group = TelegyouExpressive.createConnectedButtonGroup(c, modes, modeIcons, m3Active ? 0 : 1,
                index -> {
                    TelegyouExpressive.setDesign(true);
                    TelegyouDesignSwitch.setMode(index == 0 ? TelegyouDesignSwitch.EXPRESSIVE : TelegyouDesignSwitch.LOOK);
                    TelegyouDesignSwitch.apply();
                    Theme.refreshThemeColors();
                    if (getParentLayout() != null) {
                        getParentLayout().rebuildAllFragmentViews(false, false);
                    }
                    rebuild();
                });
        LinearLayout.LayoutParams glp = TelegyouUi.matchWrap();
        glp.topMargin = TelegyouUi.dp(16);
        card.addView(group, glp);
        return card;
    }

    @Override
    protected void build(Context c, LinearLayout list) {
        boolean ex = TelegyouDesignSwitch.expressive();
        boolean m3 = TelegyouExpressive.design();
        TelegyouExpressive.Palette pal = TelegyouExpressive.palette();

        list.addView(TelegyouUi.section(c, TelegyouLang.t("Стиль интерфейса и чатов")));
        list.addView(designHeroCard(c, ex));

        if (ex) {
            LinearLayout swCard = TelegyouUi.card(c);
            swCard.addView(new TelegyouUi.SwitchRow(c,
                    TelegyouLang.t("Дизайн Material 3 в приложении"),
                    TelegyouLang.t("Включает M3 Expressive от экрана приветствия до настроек Telegram и мода"),
                    TelegyouExpressive.designRaw(),
                    v -> {
                        TelegyouExpressive.setDesign(v);
                        Theme.refreshThemeColors();
                        if (getParentLayout() != null) {
                            getParentLayout().rebuildAllFragmentViews(false, false);
                        }
                        rebuild();
                    }));
            swCard.addView(TelegyouUi.divider(c));
            swCard.addView(new TelegyouUi.SwitchRow(c,
                    TelegyouLang.t("Группированные карточки чатов"),
                    TelegyouLang.t("Скругления M3 Expressive (20dp внешние и 4dp внутренние углы)"),
                    TelegyouExpressive.cards(),
                    v -> {
                        TelegyouExpressive.setCards(v);
                        if (getParentLayout() != null) {
                            getParentLayout().rebuildAllFragmentViews(false, false);
                        }
                        rebuild();
                    }));
            LinearLayout.LayoutParams sp = TelegyouUi.matchWrap();
            sp.leftMargin = TelegyouUi.dp(16);
            sp.rightMargin = TelegyouUi.dp(16);
            sp.topMargin = TelegyouUi.dp(12);
            list.addView(swCard, sp);
        }

        list.addView(TelegyouUi.section(c, TelegyouLang.t("Тема телефона и палитра")));
        LinearLayout phoneThemeCard = TelegyouUi.card(c);
        phoneThemeCard.addView(new TelegyouUi.SwitchRow(c,
                TelegyouLang.t("Следовать теме телефона"),
                TelegyouLang.t("Автоматически переключать светлую и тёмную тему вместе с системой"),
                Theme.selectedAutoNightType == Theme.AUTO_NIGHT_TYPE_SYSTEM,
                enabled -> {
                    Theme.selectedAutoNightType = enabled ? Theme.AUTO_NIGHT_TYPE_SYSTEM : Theme.AUTO_NIGHT_TYPE_NONE;
                    Theme.saveAutoNightThemeConfig();
                    Theme.checkAutoNightThemeConditions(true);
                    rebuild();
                }));
        phoneThemeCard.addView(TelegyouUi.divider(c));
        phoneThemeCard.addView(new TelegyouUi.SwitchRow(c,
                TelegyouLang.t("Цвета как в Android (Material You)"),
                TelegyouLang.t("Динамически подстраивает все поверхности и акценты под обои системы"),
                TelegyouTheme.accentAuto(), enabled -> {
                    TelegyouTheme.setAccentAuto(enabled);
                    if (enabled) {
                        TelegyouDesignSwitch.setMode(TelegyouDesignSwitch.EXPRESSIVE);
                        TelegyouExpressive.setDesign(true);
                    }
                    TelegyouExpressive.invalidatePaletteCache();
                    Theme.refreshThemeColors();
                    if (getParentLayout() != null) {
                        getParentLayout().rebuildAllFragmentViews(false, false);
                    }
                    rebuild();
                }));
        list.addView(phoneThemeCard);

        LinearLayout themeButton = TelegyouUi.card(c);
        themeButton.setOrientation(LinearLayout.HORIZONTAL);
        themeButton.setGravity(Gravity.CENTER_VERTICAL);
        themeButton.setPadding(TelegyouUi.dp(18), TelegyouUi.dp(16), TelegyouUi.dp(18), TelegyouUi.dp(16));
        themeButton.addView(TelegyouUi.iconBox(c, TelegyouExpressive.SVG_PALETTE, 40));
        LinearLayout themeText = new LinearLayout(c);
        themeText.setOrientation(LinearLayout.VERTICAL);
        TextView themeTitle = TelegyouUi.text(c, TelegyouLang.t("Открыть настройки темы Telegram"), 16, m3 ? pal.onSurface : Color.WHITE, true);
        TextView themeSub = TelegyouUi.text(c, TelegyouLang.t("Выбрать цветовую тему и дневной/ночной режим"), 12.5f, m3 ? pal.onSurfaceVariant : 0x99FFFFFF, false);
        themeText.addView(themeTitle);
        themeText.addView(themeSub);
        LinearLayout.LayoutParams themeTextLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        themeTextLp.leftMargin = TelegyouUi.dp(12);
        themeButton.addView(themeText, themeTextLp);
        themeButton.setOnClickListener(v -> {
            TelegyouUi.tick(v);
            presentFragment(new ThemeActivity(0));
        });
        LinearLayout.LayoutParams tblp = TelegyouUi.matchWrap();
        tblp.leftMargin = TelegyouUi.dp(16);
        tblp.rightMargin = TelegyouUi.dp(16);
        tblp.topMargin = TelegyouUi.dp(10);
        list.addView(themeButton, tblp);

        list.addView(TelegyouUi.section(c, TelegyouLang.t("Нижняя панель и папки (Button Groups)")));
        LinearLayout tabsCard = TelegyouUi.card(c);
        tabsCard.setPadding(TelegyouUi.dp(16), TelegyouUi.dp(16), TelegyouUi.dp(16), TelegyouUi.dp(16));
        TextView tabsHint = TelegyouUi.text(c,
                TelegyouLang.t("Связанные кнопки M3 Expressive с морфингом углов (8dp → капсула) и плавной пружинной анимацией"),
                13f, m3 ? pal.onSurfaceVariant : 0x99FFFFFF, false);
        tabsCard.addView(tabsHint);
        String[] tabModes = new String[]{
                TelegyouLang.t("Button Groups"),
                TelegyouLang.t("Док M3"),
                "Telegram"
        };
        View tabsGroup = TelegyouExpressive.createConnectedButtonGroup(c, tabModes, null, TelegyouExpressive.tabsStyle(),
                idx -> {
                    TelegyouExpressive.setTabsStyle(idx);
                    refreshTabs();
                });
        LinearLayout.LayoutParams tglp = TelegyouUi.matchWrap();
        tglp.topMargin = TelegyouUi.dp(12);
        tabsCard.addView(tabsGroup, tglp);
        list.addView(tabsCard);

        list.addView(TelegyouUi.section(c, TelegyouLang.t("Размытие при движении")));
        final LinearLayout blurCard = TelegyouUi.card(c);
        blurCard.addView(new TelegyouUi.SwitchRow(c, TelegyouLang.t("Включить размытие"),
                TelegyouLang.t("Лёгкий эффект только при быстрой прокрутке. По умолчанию выключен."),
                org.telegram.messenger.TelegyouMotionBlur.enabled(), v -> {
                    org.telegram.messenger.TelegyouMotionBlur.setEnabled(v);
                    rebuild();
                }));
        blurCard.addView(TelegyouUi.divider(c));
        blurCard.addView(new TelegyouUi.SwitchRow(c, TelegyouLang.t("Список чатов"), "",
                (org.telegram.messenger.TelegyouMotionBlur.scopes() & org.telegram.messenger.TelegyouMotionBlur.LIST) != 0,
                v -> org.telegram.messenger.TelegyouMotionBlur.setScope(org.telegram.messenger.TelegyouMotionBlur.LIST, v)));
        blurCard.addView(TelegyouUi.divider(c));
        blurCard.addView(new TelegyouUi.SwitchRow(c, TelegyouLang.t("Внутри чатов"), "",
                (org.telegram.messenger.TelegyouMotionBlur.scopes() & org.telegram.messenger.TelegyouMotionBlur.CHATS) != 0,
                v -> org.telegram.messenger.TelegyouMotionBlur.setScope(org.telegram.messenger.TelegyouMotionBlur.CHATS, v)));
        blurCard.addView(TelegyouUi.divider(c));

        LinearLayout strengthBox = new LinearLayout(c);
        strengthBox.setOrientation(LinearLayout.VERTICAL);
        strengthBox.setClipChildren(false);
        strengthBox.setPadding(TelegyouUi.dp(18), TelegyouUi.dp(14), TelegyouUi.dp(18), TelegyouUi.dp(12));
        final TextView strengthLabel = TelegyouUi.text(c,
                TelegyouLang.t("Сила размытия") + ": " + org.telegram.messenger.TelegyouMotionBlur.strength(),
                14.5f, m3 ? pal.onSurface : Color.WHITE, true);
        strengthBox.addView(strengthLabel);
        TelegyouExpressive.M3SliderView strength = new TelegyouExpressive.M3SliderView(
                c, 1, 10, org.telegram.messenger.TelegyouMotionBlur.strength(), 10,
                String::valueOf,
                (val, fromUser) -> {
                    org.telegram.messenger.TelegyouMotionBlur.setStrength(val);
                    strengthLabel.setText(TelegyouLang.t("Сила размытия") + ": " + val);
                });
        strength.setContentDescription(TelegyouLang.t("Сила размытия"));
        strengthBox.addView(strength, TelegyouUi.matchWrap());
        blurCard.addView(strengthBox);
        LinearLayout.LayoutParams blp = TelegyouUi.matchWrap();
        blp.leftMargin = TelegyouUi.dp(16);
        blp.rightMargin = TelegyouUi.dp(16);
        list.addView(blurCard, blp);

        list.addView(TelegyouUi.note(c, TelegyouLang.t("На Android 12 и новее эффект работает только для видимых элементов списка; более ранние версии его пропускают, чтобы не нагружать устройство.")));
    }

    private void refreshTabs() {
        if (getParentLayout() != null) getParentLayout().rebuildAllFragmentViews(false, false);
        rebuild();
    }

    /** Страница «Расшифровка»: спрашивать / Telegram / Telegyou. */
    public static class Voice extends TelegyouPage {

        @Override
        protected String pageTitle() {
            return TelegyouLang.t("Расшифровка");
        }

        public static String shortStatus() {
            int m = org.telegram.messenger.TelegyouTranscribe.mode();
            return m == org.telegram.messenger.TelegyouTranscribe.LOCAL ? TelegyouLang.t("Бесплатно")
                    : m == org.telegram.messenger.TelegyouTranscribe.TELEGRAM ? "Telegram" : TelegyouLang.t("Спрашивать");
        }

        private void row(Context c, LinearLayout card, final int mode, String title, String sub) {
            card.addView(new TelegyouUi.SwitchRow(c, title, sub, org.telegram.messenger.TelegyouTranscribe.mode() == mode,
                    v -> {
                        org.telegram.messenger.TelegyouTranscribe.setMode(v ? mode : org.telegram.messenger.TelegyouTranscribe.ASK);
                        rebuild();
                    }));
        }

        @Override
        protected void build(Context c, LinearLayout list) {
            LinearLayout card = TelegyouUi.card(c);
            row(c, card, org.telegram.messenger.TelegyouTranscribe.LOCAL, TelegyouLang.t("Всегда Telegyou (бесплатно)"),
                    TelegyouLang.t("Распознавание прямо на телефоне, без Premium"));
            card.addView(TelegyouUi.divider(c));
            row(c, card, org.telegram.messenger.TelegyouTranscribe.TELEGRAM, TelegyouLang.t("Всегда Telegram"),
                    TelegyouLang.t("Серверная расшифровка: Premium или пробные попытки"));
            list.addView(card);
            list.addView(TelegyouUi.note(c, TelegyouLang.t("Если оба выключены — при нажатии «Расшифровать» появится меню выбора.")));
        }
    }
}
