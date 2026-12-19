package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.TelegyouExpressive;
import org.telegram.messenger.TelegyouLang;
import org.telegram.messenger.TelegyouTheme;
import org.telegram.ui.ActionBar.Theme;

import java.util.ArrayList;
import java.util.Locale;

/** Native Telegyou dashboard, styled like the mod's other card-based settings pages. */
public class TelegyouHomeFragment extends TelegyouPage {
    private final ArrayList<View> rows = new ArrayList<>();

    @Override
    protected String pageTitle() {
        return TelegyouLang.t("Настройки Telegyou");
    }

    private View tile(Context c, String icon, String title, String subtitle, Runnable action) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(TelegyouUi.dp(16), 0, TelegyouUi.dp(16), 0);
        row.setMinimumHeight(TelegyouUi.dp(84));
        row.setBackground(TelegyouUi.glass(22));
        row.setTag((title + " " + subtitle).toLowerCase(Locale.ROOT));

        row.addView(TelegyouUi.iconBox(c, icon, 42));
        LinearLayout text = new LinearLayout(c);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setGravity(Gravity.CENTER_VERTICAL);
        TextView titleView = TelegyouUi.text(c, TelegyouLang.t(title), 16, Color.WHITE, true);
        titleView.setSingleLine(true);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        text.addView(titleView);
        TextView subtitleView = TelegyouUi.text(c, TelegyouLang.t(subtitle), 12.5f, 0xB3FFFFFF, false);
        subtitleView.setSingleLine(true);
        subtitleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams subLp = TelegyouUi.matchWrap();
        subLp.topMargin = TelegyouUi.dp(4);
        text.addView(subtitleView, subLp);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textLp.leftMargin = TelegyouUi.dp(14);
        textLp.rightMargin = TelegyouUi.dp(8);
        row.addView(text, textLp);
        row.addView(new TelegyouUi.Icon(c, TelegyouUi.CHEV, TelegyouTheme.onAccent()),
                new LinearLayout.LayoutParams(TelegyouUi.dp(20), TelegyouUi.dp(20)));

        row.setOnClickListener(v -> {
            TelegyouUi.tick(v);
            action.run();
        });
        TelegyouUi.press(row);
        return row;
    }

    private void addTile(Context c, LinearLayout list, String icon, String title, String subtitle, Runnable action) {
        View tile = tile(c, icon, title, subtitle, action);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, TelegyouUi.dp(84));
        lp.leftMargin = TelegyouUi.dp(16);
        lp.rightMargin = TelegyouUi.dp(16);
        lp.topMargin = TelegyouUi.dp(9);
        list.addView(tile, lp);
        rows.add(tile);
    }

    private void filter(String raw) {
        String query = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        for (View row : rows) {
            Object tag = row.getTag();
            row.setVisibility(query.isEmpty() || (tag instanceof String && ((String) tag).contains(query))
                    ? View.VISIBLE : View.GONE);
        }
        if (scroll != null) scroll.scrollTo(0, 0);
    }

    private void chooseAppIcon(Context c) {
        org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
        builder.setTitle("Иконка приложения");
        builder.setItems(new String[]{"Открыть каталог иконок", "Вернуть классическую иконку"}, (dialog, which) -> {
            if (which == 0) {
                presentFragment(new TelegyouIconFragment());
            } else {
                TelegyouIconFragment.apply(c, 0);
                if (getParentLayout() != null) getParentLayout().rebuildAllFragmentViews(false, false);
                org.telegram.ui.Components.BulletinFactory.of(this)
                        .createSimpleBulletin(org.telegram.messenger.R.raw.contact_check, "Включена классическая иконка").show();
            }
        });
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }

    private void addSearch(Context c, LinearLayout list) {
        EditText search = new EditText(c);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setTextColor(TelegyouExpressive.design() && !Theme.isCurrentThemeDark()
                ? TelegyouExpressive.onSurface(false) : Color.WHITE);
        search.setHintTextColor(0x99FFFFFF);
        search.setHint(TelegyouLang.t("Поиск по разделам"));
        search.setPadding(TelegyouUi.dp(16), TelegyouUi.dp(12), TelegyouUi.dp(16), TelegyouUi.dp(12));
        search.setBackground(TelegyouUi.glass(18));
        LinearLayout.LayoutParams lp = TelegyouUi.matchWrap();
        lp.leftMargin = TelegyouUi.dp(16);
        lp.rightMargin = TelegyouUi.dp(16);
        list.addView(search, lp);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    @Override
    protected void build(Context c, LinearLayout list) {
        rows.clear();
        list.addView(TelegyouUi.note(c, TelegyouLang.t("Разделы и функции собраны в едином оформлении. Карточки одинакового размера.")));
        addSearch(c, list);
        list.addView(TelegyouUi.section(c, TelegyouLang.t("Основные разделы")));
        addTile(c, list, TelegyouUi.GHOST, "Защита", "Приватность, удалённые и изменённые сообщения",
                () -> presentFragment(new TelegyouSecurityFragment()));
        addTile(c, list, TelegyouUi.STAR, "Стиль и чаты", "Тема, панели, карточки и эффекты",
                () -> presentFragment(new TelegyouDesignFragment()));
        addTile(c, list, TelegyouUi.PALETTE, "Внешний вид", "Цвета, снег, время и настройки оформления",
                () -> presentFragment(new TelegyouLookFragment()));
        addTile(c, list, TelegyouUi.ARCHIVE, "Архив", "Сохранённые удалённые и изменённые сообщения",
                () -> presentFragment(new TelegyouArchiveFragment()));
        addTile(c, list, TelegyouUi.PALETTE, "Иконка приложения", "Каталог вариантов или классическая иконка",
                () -> chooseAppIcon(c));
        addTile(c, list, TelegyouUi.DASH, "Ещё", "Дата профиля, память, прокси и питомец",
                () -> presentFragment(new TelegyouSettingsFragment()));

        list.addView(TelegyouUi.section(c, TelegyouLang.t("Дополнительные функции")));
        addTile(c, list, TelegyouUi.PALETTE, "Кастомизация", "Локальные украшения и фон чатов",
                () -> presentFragment(new TelegyouVisualCustomizationFragment()));
        addTile(c, list, TelegyouUi.EYE, "Кто печатает", "Подсказки о наборе и записи голосовых",
                () -> presentFragment(new TelegyouTypingFragment()));
        addTile(c, list, TelegyouUi.EAF, "Баннер профиля", "Локальный баннер в профиле",
                () -> presentFragment(new TelegyouBannerFragment()));
        addTile(c, list, TelegyouUi.GHOST, "Языки", "Языки интерфейса Telegyou",
                () -> presentFragment(new TelegyouLanguageFragment()));
        addTile(c, list, TelegyouUi.PLUGIN, "Плагины", "Управление плагинами exteraGram",
                () -> presentFragment(new TelegyouPluginsFragment()));
        addTile(c, list, TelegyouUi.EAF, "Доп. возможности", "Открыть классическую панель Telegyou",
                () -> presentFragment(new TelegyouWebFragment()));
    }
}
