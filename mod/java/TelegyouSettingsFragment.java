package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.TelegyouTheme;

import java.util.ArrayList;
import java.util.Locale;

/** Дополнительные настройки, которых нет на главном экране Telegyou. */
public class TelegyouSettingsFragment extends TelegyouPage {

    private final ArrayList<View> searchableRows = new ArrayList<>();

    @Override
    protected String pageTitle() {
        return "Ещё";
    }

    private View tile(Context c, String icon, String title, String subtitle, final TelegyouUi.OnClick click) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(TelegyouUi.dp(16), TelegyouUi.dp(14), TelegyouUi.dp(16), TelegyouUi.dp(14));
        row.setBackground(TelegyouUi.glass(22));
        row.setTag((title + " " + subtitle).toLowerCase(Locale.ROOT));
        row.addView(TelegyouUi.iconBox(c, icon, 44));

        LinearLayout text = new LinearLayout(c);
        text.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = TelegyouUi.text(c, title, 16, Color.WHITE, true);
        TextView subtitleView = TelegyouUi.text(c, subtitle, 13, 0xAFFFFFFF, false);
        text.addView(titleView);
        LinearLayout.LayoutParams sub = TelegyouUi.matchWrap();
        sub.topMargin = TelegyouUi.dp(4);
        text.addView(subtitleView, sub);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = TelegyouUi.dp(14);
        row.addView(text, tp);
        TelegyouUi.Icon arrow = new TelegyouUi.Icon(c, TelegyouUi.CHEV, TelegyouTheme.onAccent());
        row.addView(arrow, new LinearLayout.LayoutParams(TelegyouUi.dp(20), TelegyouUi.dp(20)));
        row.setOnClickListener(v -> {
            TelegyouUi.tick(v);
            click.run();
        });
        TelegyouUi.press(row);
        return row;
    }

    private void addTile(Context c, LinearLayout list, View tile) {
        LinearLayout.LayoutParams lp = TelegyouUi.matchWrap();
        lp.leftMargin = TelegyouUi.dp(16);
        lp.rightMargin = TelegyouUi.dp(16);
        lp.topMargin = TelegyouUi.dp(10);
        list.addView(tile, lp);
        searchableRows.add(tile);
    }

    private void filterRows(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        for (View row : searchableRows) {
            Object tag = row.getTag();
            String haystack = tag instanceof String ? (String) tag : "";
            row.setVisibility(query.isEmpty() || haystack.contains(query) ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    protected void build(final Context c, LinearLayout list) {
        TelegyouTheme.touch();
        searchableRows.clear();
        list.addView(TelegyouUi.section(c, "Дополнительные настройки"));

        EditText search = new EditText(c);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setTextColor(Color.WHITE);
        search.setHintTextColor(0x99FFFFFF);
        search.setHint("Поиск по настройкам");
        search.setPadding(TelegyouUi.dp(16), TelegyouUi.dp(12), TelegyouUi.dp(16), TelegyouUi.dp(12));
        search.setBackground(TelegyouUi.glass(18));
        LinearLayout.LayoutParams searchLp = TelegyouUi.matchWrap();
        searchLp.leftMargin = TelegyouUi.dp(16);
        searchLp.rightMargin = TelegyouUi.dp(16);
        searchLp.bottomMargin = TelegyouUi.dp(4);
        list.addView(search, searchLp);
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRows(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) { }
        });

        addTile(c, list, tile(c, TelegyouUi.PALETTE, "Визуальная кастомизация",
                "Локальные украшения, значки и оформление", () ->
                presentFragment(new TelegyouVisualCustomizationFragment())));
        addTile(c, list, tile(c, TelegyouUi.CALENDAR, "Показатель даты",
                "Подписка, вход в чат и начало переписки", () ->
                presentFragment(new TelegyouDateDisplayFragment())));

        LinearLayout memoryCard = TelegyouUi.card(c);
        memoryCard.addView(new TelegyouUi.SwitchRow(c, "Экономия памяти",
                "Снижает нагрузку визуальных эффектов и снега", org.telegram.messenger.TelegyouMemorySaver.isEnabled(),
                value -> org.telegram.messenger.TelegyouMemorySaver.setEnabled(value)));
        LinearLayout.LayoutParams memoryLp = TelegyouUi.matchWrap();
        memoryLp.leftMargin = TelegyouUi.dp(16);
        memoryLp.rightMargin = TelegyouUi.dp(16);
        memoryLp.topMargin = TelegyouUi.dp(10);
        list.addView(memoryCard, memoryLp);
        addTile(c, list, tile(c, TelegyouUi.KEY, "Прокси и VPN",
                TelegyouProxyFragment.shortStatus(), () ->
                presentFragment(new TelegyouProxyFragment())));
        addTile(c, list, tile(c, TelegyouUi.CHART, "Статистика",
                "Стрик и показатели Telegyou", () ->
                presentFragment(new TelegyouStatsFragment())));
        addTile(c, list, tile(c, TelegyouUi.PAW, "Питомец",
                TelegyouPetFragment.shortStatus(), () ->
                presentFragment(new TelegyouPetFragment())));
        addTile(c, list, tile(c, TelegyouUi.DASH, "Меню разработчика",
                "Панель управления модом", () ->
                presentFragment(new TelegyouAdminFragment())));
    }
}
