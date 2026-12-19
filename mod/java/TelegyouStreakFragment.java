package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.TelegyouLang;
import org.telegram.messenger.TelegyouStreak;
import org.telegram.messenger.TelegyouTheme;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Telegyou: экран одного стрика — самолёт, дни, время до конца, статистика чата. */
public class TelegyouStreakFragment extends TelegyouPage {

    public final long dialogId;
    private TelegyouStreak.Entry entry;

    public TelegyouStreakFragment(long dialogId) {
        this.dialogId = dialogId;
    }

    @Override
    protected String pageTitle() {
        String n = entry != null && entry.name != null && entry.name.length() > 0 ? entry.name : "Стрик";
        return n;
    }

    private View stat(Context c, String title, String value) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(TelegyouUi.dp(20), TelegyouUi.dp(18), TelegyouUi.dp(20), TelegyouUi.dp(18));
        r.addView(TelegyouUi.text(c, title, 17, Color.WHITE, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        r.addView(TelegyouUi.text(c, value, 17, TelegyouTheme.accent(), true));
        return r;
    }

    private View holdToEndButton(Context c) {
        final TextView t = TelegyouUi.text(c, "Удерживайте 5 секунд, чтобы завершить", 16, Color.WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(TelegyouUi.dp(20), TelegyouUi.dp(18), TelegyouUi.dp(20), TelegyouUi.dp(18));
        t.setBackground(TelegyouUi.round(0xE64A3A, 18));
        t.setContentDescription("Удерживайте кнопку непрерывно пять секунд для завершения стрика");
        final long[] downAt = {0L};
        t.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                downAt[0] = android.os.SystemClock.uptimeMillis();
                v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(110).start();
                return true;
            }
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP) {
                long held = android.os.SystemClock.uptimeMillis() - downAt[0];
                downAt[0] = 0L;
                v.animate().scaleX(1f).scaleY(1f).setDuration(150).start();
                if (held >= 5000L) {
                    if (TelegyouStreak.endByUser(dialogId)) rebuild();
                } else {
                    Toast.makeText(c, "Удерживайте кнопку непрерывно 5 секунд", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_CANCEL) {
                downAt[0] = 0L;
                v.animate().scaleX(1f).scaleY(1f).setDuration(150).start();
                return true;
            }
            return true;
        });
        return t;
    }

    private View button(Context c, String label, int bgColor, final Runnable click) {
        TextView t = TelegyouUi.text(c, label, 17, Color.WHITE, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(TelegyouUi.dp(20), TelegyouUi.dp(16), TelegyouUi.dp(20), TelegyouUi.dp(16));
        t.setBackground(TelegyouUi.round(bgColor, 16));
        TelegyouUi.press(t);
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TelegyouUi.tick(v);
                click.run();
            }
        });
        return t;
    }

    @Override
    protected void build(Context c, LinearLayout list) {
        TelegyouTheme.touch();
        entry = TelegyouStreak.get(dialogId);
        if (entry == null) {
            list.addView(TelegyouUi.note(c, TelegyouLang.t("Стрик ещё не начался. Начните общение, чтобы самолёт поднялся.")));
            list.addView(TelegyouUi.section(c, TelegyouLang.t("Статистика чата")));
            addStats(c, list);
            return;
        }

        final boolean active = TelegyouStreak.active(entry);
        final boolean broken = entry.brokenAt != 0;

        // ---- hero: большой самолёт + дни + время до конца ----
        LinearLayout hero = new LinearLayout(c);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        TelegyouPlaneView plane = new TelegyouPlaneView(c);
        plane.setStreakDays(entry.days);
        long warningLeft = TelegyouStreak.deadlineMs() - System.currentTimeMillis();
        int visualState = broken ? (entry.endedByUser ? 3 : 2)
                : active && entry.lastDay != TelegyouStreak.currentDayKey() && warningLeft <= 2L * 3600 * 1000 ? 1 : 0;
        plane.setStreakState(visualState);
        plane.setFlying(active && !broken);
        hero.addView(plane, new LinearLayout.LayoutParams(TelegyouUi.dp(240), TelegyouUi.dp(180)));

        if (active && !broken) {
            hero.addView(TelegyouUi.text(c, TelegyouTheme.daysWord(entry.days), 34, Color.WHITE, true));
            long left = TelegyouStreak.deadlineMs() - System.currentTimeMillis();
            if (left < 0) left = 0;
            hero.addView(TelegyouUi.text(c, TelegyouLang.t("до конца: ") + TelegyouStreak.formatDuration(left), 15, 0x99FFFFFF, false));
        } else if (broken) {
            hero.addView(TelegyouUi.text(c, TelegyouLang.t(entry.endedByUser ? "Вы завершили стрик" : "Стрик разорван"), 30, entry.endedByUser ? 0xFF9AA0AA : 0xFFFF6B6B, true));
            hero.addView(TelegyouUi.text(c, TelegyouLang.t("Держано: ") + TelegyouTheme.daysWord(entry.days), 15, 0x99FFFFFF, false));
        } else {
            hero.addView(TelegyouUi.text(c, TelegyouLang.t("Начинаем"), 30, Color.WHITE, true));
            hero.addView(TelegyouUi.text(c, TelegyouLang.t("самолёт поднимется после 3 дней общего общения"), 15, 0x99FFFFFF, false));
        }
        list.addView(hero, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (entry.pendingShareLevel > 0) {
            final int shareLevel = entry.pendingShareLevel;
            LinearLayout offer = TelegyouUi.card(c);
            offer.addView(TelegyouUi.note(c, "Новый уровень — " + shareLevel + " дней! Поделитесь локальной карточкой стрика."));
            offer.addView(button(c, "Поделиться новым уровнем", 0xFF514070, () -> {
                if (shareSummary(c, TelegyouStreak.stats(dialogId), TelegyouStreak.dailyCounts(dialogId, 14))) {
                    TelegyouStreak.dismissShareOffer(dialogId, shareLevel);
                    rebuild();
                }
            }));
            offer.addView(button(c, "Не сейчас", 0xFF34313D, () -> {
                TelegyouStreak.dismissShareOffer(dialogId, shareLevel);
                rebuild();
            }));
            list.addView(offer);
        }

        // ---- восстановить / завершить ----
        if (broken) {
            int left = TelegyouStreak.recoverLeft(entry);
            if (left > 0) {
                LinearLayout card = TelegyouUi.card(c);
                card.addView(button(c, TelegyouLang.t("Восстановить стрик") + " (" + left + "/3)",
                        0xFF3B6FD6, new Runnable() {
                            @Override
                            public void run() {
                                TelegyouStreak.recover(dialogId);
                                rebuild();
                            }
                        }));
                list.addView(card);
                list.addView(TelegyouUi.note(c, TelegyouLang.t("Восстановить можно в течение 5 часов после падения. Восстановлений — 3 в месяц.")));
            } else {
                list.addView(TelegyouUi.note(c, TelegyouLang.t("Восстановление недоступно: прошло больше 5 часов или исчерпан месячный лимит. Начните новую серию общения.")));
            }
        } else if (active) {
            list.addView(TelegyouUi.section(c, TelegyouLang.t("Управление стриком")));
            LinearLayout card = TelegyouUi.card(c);
            card.addView(holdToEndButton(c));
            list.addView(card);
            list.addView(TelegyouUi.note(c, TelegyouLang.t("При разрыве статистика чата сохраняется. Вы можете оставить её на память или удалить.")));
        }

        // ---- статистика чата ----
        list.addView(TelegyouUi.section(c, TelegyouLang.t("Статистика чата")));
        addStats(c, list);

        // ---- хранение ----
        list.addView(TelegyouUi.note(c, TelegyouLang.t("Статистика хранится только на вашем устройстве и не отправляется куда-либо. Сообщения не читаются — фиксируются только время и количество.")));


    }

    private void addStats(Context c, LinearLayout list) {
        TelegyouStreak.Stats s = TelegyouStreak.stats(dialogId);
        LinearLayout card = TelegyouUi.card(c);
        if (entry != null && entry.startTime > 0) {
            card.addView(stat(c, "Дата начала серии", new SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(new Date(entry.startTime))));
            card.addView(TelegyouUi.divider(c));
        }
        card.addView(stat(c, TelegyouLang.t("Сообщений сегодня"), String.valueOf(s.todayMsgs)));
        card.addView(TelegyouUi.divider(c));
        card.addView(stat(c, TelegyouLang.t("Сообщений за неделю"), String.valueOf(s.weekMsgs)));
        card.addView(TelegyouUi.divider(c));
        card.addView(stat(c, TelegyouLang.t("Сообщений за месяц"), String.valueOf(s.monthMsgs)));
        card.addView(TelegyouUi.divider(c));
        card.addView(stat(c, TelegyouLang.t("Всего сообщений в чате"), String.valueOf(s.totalMsgs)));
        card.addView(TelegyouUi.divider(c));
        card.addView(stat(c, "Учтено ответов", String.valueOf(s.replies)));
        card.addView(TelegyouUi.divider(c));
        card.addView(stat(c, TelegyouLang.t("Сообщений за эту серию"), String.valueOf(entry == null ? 0 : entry.streakMsgs)));
        if (s.fastestReplyMs >= 0) {
            card.addView(TelegyouUi.divider(c));
            card.addView(stat(c, TelegyouLang.t("Самый быстрый ответ"), formatMs(s.fastestReplyMs)));
        }
        list.addView(card);

        int[] counts = TelegyouStreak.dailyCounts(dialogId, 14);
        list.addView(TelegyouUi.section(c, TelegyouLang.t("График сообщений · 14 дней")));
        LinearLayout graphCard = TelegyouUi.card(c);
        graphCard.addView(barChart(c, counts));
        list.addView(graphCard);

        int total = 0;
        int busiest = 0;
        for (int count : counts) {
            total += count;
            busiest = Math.max(busiest, count);
        }
        list.addView(TelegyouUi.note(c, "Локальный анализ за 14 дней: " + total + " сообщений, в среднем "
                + String.format(Locale.getDefault(), "%.1f", total / 14.0) + " в день; максимум за день — " + busiest
                + ". Анализ использует только сохранённые количества и не читает текст переписки."));
        if (entry != null) {
            list.addView(button(c, "Поделиться карточкой стрика", 0xFF514070, () -> shareSummary(c, s, counts)));
        }
    }

    private boolean shareSummary(Context c, TelegyouStreak.Stats stats, int[] counts) {
        boolean shared = TelegyouStreakShareCard.share(c, entry, stats, counts);
        if (!shared) Toast.makeText(c, "Не удалось создать карточку для отправки", Toast.LENGTH_SHORT).show();
        return shared;
    }

    private View barChart(Context c, int[] counts) {
        int max = 1;
        for (int v : counts) {
            if (v > max) max = v;
        }
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.BOTTOM);
        for (int i = 0; i < 14; i++) {
            int h = Math.round(counts[i] / (float) max * TelegyouUi.dp(120));
            View bar = new View(c);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(TelegyouUi.dp(10), h);
            lp.bottomMargin = TelegyouUi.dp(4);
            bar.setLayoutParams(lp);
            bar.setBackground(TelegyouUi.round(i == 13 ? TelegyouTheme.accent() : 0x44FFFFFF, 6));
            row.addView(bar);
        }
        LinearLayout wrap = new LinearLayout(c);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(row);
        TextView labels = TelegyouUi.text(c, TelegyouLang.t("14 дней"), 12, 0x99FFFFFF, false);
        wrap.addView(labels);
        return wrap;
    }

    private String formatMs(long ms) {
        long m = ms / 60000L;
        long s = (ms % 60000L) / 1000L;
        if (m > 0) return m + "м " + s + "с";
        return s + "с";
    }
}
