package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.TelegyouTheme;

/** Дополнительные настройки, которых нет на главном экране Telegyou. */
public class TelegyouSettingsFragment extends TelegyouPage {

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
    }

    @Override
    protected void build(final Context c, LinearLayout list) {
        TelegyouTheme.touch();
        list.addView(TelegyouUi.section(c, "Дополнительные настройки"));

        addTile(c, list, tile(c, TelegyouUi.CALENDAR, "Показатель даты",
                "Подписка, вход в чат и начало переписки", () ->
                presentFragment(new TelegyouDateDisplayFragment())));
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
