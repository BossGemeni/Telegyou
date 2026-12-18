package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.TelegyouExpressive;
import org.telegram.messenger.TelegyouLang;
import org.telegram.messenger.TelegyouTheme;

import java.util.ArrayList;
import java.util.Locale;

/** Дополнительные настройки, которых нет на главном экране Telegyou (с поддержкой Material 3 Expressive 3.0.0). */
public class TelegyouSettingsFragment extends TelegyouPage {

    private final ArrayList<View> searchableRows = new ArrayList<>();

    @Override
    protected String pageTitle() {
        return "Ещё";
    }

    private View tile(Context c, String icon, String title, String subtitle, final TelegyouUi.OnClick click) {
        boolean m3 = TelegyouExpressive.design();
        TelegyouExpressive.Palette pal = TelegyouExpressive.palette();

        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(TelegyouUi.dp(16), TelegyouUi.dp(14), TelegyouUi.dp(16), TelegyouUi.dp(14));
        row.setBackground(TelegyouUi.glass(20));
        row.setTag((title + " " + subtitle).toLowerCase(Locale.ROOT));
        row.addView(TelegyouUi.iconBox(c, icon, 44));

        LinearLayout text = new LinearLayout(c);
        text.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = TelegyouUi.text(c, title, 16, m3 ? pal.onSurface : Color.WHITE, true);
        TextView subtitleView = TelegyouUi.text(c, subtitle, 13, m3 ? pal.onSurfaceVariant : 0xAFFFFFFF, false);
        text.addView(titleView);
        LinearLayout.LayoutParams sub = TelegyouUi.matchWrap();
        sub.topMargin = TelegyouUi.dp(3);
        text.addView(subtitleView, sub);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tp.leftMargin = TelegyouUi.dp(14);
        row.addView(text, tp);
        TelegyouUi.Icon arrow = new TelegyouUi.Icon(c, TelegyouUi.CHEV, m3 ? pal.onSurfaceVariant : TelegyouTheme.onAccent());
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
        lp.topMargin = TelegyouUi.dp(8);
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

    private void showWhatsNewDialog() {
        String notes =
                "• Полный редизайн Material 3 Expressive 3.0.0: динамическая палитра и светлая/тёмная тема от экрана приветствия до настроек Telegram и мода.\n"
                + "• Все слайдеры заменены на новый M3 Expressive Slider с раздельным треком, шаговыми точками и индикатором значения.\n"
                + "• Нижняя панель чатов переведена на связанные Button Groups с пружинным морфингом углов и исправленной локализацией вкладок.\n"
                + "• Панель папок чатов оформлена в едином стиле Button Groups с удобной кнопкой «+» для добавления папок.\n"
                + "• Векторные SVG-иконки Material Symbols и фирменная форма 12-Sided Cookie.\n"
                + "• Глубокая оптимизация интерфейса и мода (120 Гц): O(1) кэш палитры и флагов, убран JNI getIdentifier, 0 аллокаций при прокрутке.\n"
                + "• Встроенный Telegyou VPN: быстрая кнопка в меню ⋮ списка чатов, предупреждение при ручном включении и автовключение (watchdog 8/12 сек) без диалога.\n"
                + "• Архив чатов: скрытие из списка (вход свайпом или по слову «архив» в поиске) и «Удалить все чаты» в меню ⋮ архива с подтверждением.\n"
                + "• Расширенная визуальная кастомизация: каталог реальных подарков и NFT Telegram с локальным размещением возле ника и/или вокруг аватара + 10 фонов.\n"
                + "• Компактная иконка календаря возле названия группы или канала с датой вступления или подписки.\n"
                + "• Архив удалённых и изменённых сообщений, фильтр по чату и переход в начало истории.\n"
                + "• Снег 24–120 FPS с прозрачностью, экономия памяти, синхронизация фоновых пушей, защита от лишних окон при разблокировке, перезагрузка пустых чатов при входе и безопасная работа с памятью баннеров.";
        TelegyouNotice.show(this, TelegyouExpressive.SVG_SPARKLES,
                TelegyouLang.t("Что нового · 3.0.0"), notes, null, null);
    }

    @Override
    protected void build(final Context c, LinearLayout list) {
        TelegyouTheme.touch();
        searchableRows.clear();
        boolean m3 = TelegyouExpressive.design();
        TelegyouExpressive.Palette pal = TelegyouExpressive.palette();

        // Hinted M3 Search Capsule
        LinearLayout searchWrap = new LinearLayout(c);
        searchWrap.setOrientation(LinearLayout.HORIZONTAL);
        searchWrap.setGravity(Gravity.CENTER_VERTICAL);
        searchWrap.setPadding(TelegyouUi.dp(16), TelegyouUi.dp(4), TelegyouUi.dp(16), TelegyouUi.dp(4));
        if (m3) {
            GradientDrawable sbg = new GradientDrawable();
            sbg.setColor(pal.surfaceContainerHigh);
            sbg.setCornerRadius(TelegyouUi.dp(28));
            searchWrap.setBackground(sbg);
        } else {
            searchWrap.setBackground(TelegyouUi.glass(24));
        }
        TelegyouUi.Icon sIcon = new TelegyouUi.Icon(c, TelegyouExpressive.SVG_SEARCH, m3 ? pal.primary : 0xCCFFFFFF);
        searchWrap.addView(sIcon, new LinearLayout.LayoutParams(TelegyouUi.dp(20), TelegyouUi.dp(20)));

        EditText search = new EditText(c);
        search.setSingleLine(true);
        search.setTextSize(15);
        search.setTextColor(m3 ? pal.onSurface : Color.WHITE);
        search.setHintTextColor(m3 ? pal.onSurfaceVariant : 0x99FFFFFF);
        search.setHint("Поиск по настройкам");
        search.setPadding(TelegyouUi.dp(12), TelegyouUi.dp(11), TelegyouUi.dp(8), TelegyouUi.dp(11));
        search.setBackground(null);
        searchWrap.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams searchLp = TelegyouUi.matchWrap();
        searchLp.leftMargin = TelegyouUi.dp(16);
        searchLp.rightMargin = TelegyouUi.dp(16);
        searchLp.bottomMargin = TelegyouUi.dp(4);
        list.addView(searchWrap, searchLp);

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

        list.addView(TelegyouUi.section(c, "Дополнительные настройки"));

        addTile(c, list, tile(c, TelegyouExpressive.SVG_SPARKLES, "Стиль Material 3 Expressive",
                TelegyouDesignFragment.shortStatus(), () ->
                presentFragment(new TelegyouDesignFragment())));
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
        memoryLp.topMargin = TelegyouUi.dp(8);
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
        addTile(c, list, tile(c, TelegyouExpressive.SVG_INFO, "Что нового · 3.0.0",
                "Полный список нововведений обновления Telegyou 3.0.0", this::showWhatsNewDialog));
        addTile(c, list, tile(c, TelegyouUi.DASH, "Меню разработчика",
                "Панель управления модом", () ->
                presentFragment(new TelegyouAdminFragment())));
    }
}
