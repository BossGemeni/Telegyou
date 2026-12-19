package org.telegram.messenger;

import android.app.Activity;
import android.content.SharedPreferences;

import org.telegram.ui.ActionBar.AlertDialog;

/** Single source for the native and manually opened 3.9.0 release notes. */
public final class TelegyouReleaseNotes {
    private static final String VERSION = "3.9.0";
    private static final String PREFS = "telegyou_release_notes";
    private static boolean showing;

    private TelegyouReleaseNotes() { }

    private static String notes() {
        return "• Добавлены даты начала переписки в личных чатах, вступления в группы и подписки на каналы; для каждого типа даты можно отдельно настроить показ.\n\n"
                + "• Добавлены локальные украшения аватара владельца профиля и более чёткие SVG-метки удалённых сообщений.\n\n"
                + "• Архив доработан: его можно скрыть из списка и открыть через поиск, очистить все архивные чаты с подтверждением, перейти к началу истории; спонсорский прокси не попадает в обычные папки и счётчики непрочитанного.\n\n"
                + "• Переработан главный экран настроек Telegyou: разделы собраны в единые карточки, добавлены заметный поиск и быстрые переходы. Исправлены прокрутка страницы и обновление настройки частоты снега.\n\n"
                + "• Завершена интеграция Material 3 Expressive: обновлены связанные кнопки, слайдеры и компоненты интерфейса; добавлены геометрические морфинг-индикаторы загрузки, в том числе для архива и отправки баннера.\n\n"
                + "• Улучшены стрики: сохраняются все пересечённые уровни достижений, кнопка публикации доступна только при наличии карточки, исправлено склонение слова «день»; обновлена анимация самолётика.\n\n"
                + "• Добавлен быстрый переключатель VPN с подбором доступных серверов, проверкой задержки и автоматической попыткой восстановить соединение при длительном сбое.\n\n"
                + "• Исправлены сбои и рассинхронизация уведомлений, повторное открытие пустого списка чатов, лишнее окно обновления при разблокировке и обработка отказа фоновой службы; отправка баннера стала безопаснее для потоков.\n\n"
                + "• Поиск по настройкам теперь открывается заметной кнопкой; карточка «кто печатает» закрывается при входе в соответствующий чат. Улучшена защита локальной страницы настроек и исправлено отображение её стилей.\n\n"
                + "• У всех пользователей сброшены ранее выбранные локальные украшения и обои. Пункт «Визуальная кастомизация» временно скрыт из меню и вернётся после завершения работ.";
    }

    /** Show the update announcement at most once for this installed app version. */
    public static synchronized void showIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || SharedConfig.appLocked || showing) return;
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
        if (VERSION.equals(prefs.getString("shown_version", ""))) return;
        display(activity, prefs, true);
    }

    /** Open the same release notes manually from settings without changing the one-time flag. */
    public static synchronized void show(Activity activity) {
        if (activity == null || activity.isFinishing() || showing) return;
        display(activity, activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE), false);
    }

    private static void display(Activity activity, SharedPreferences prefs, boolean markSeen) {
        showing = true;
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Что нового · " + VERSION)
                .setMessage(notes())
                .setPositiveButton("Понятно", (d, which) -> { })
                .create();
        dialog.setOnDismissListener(d -> {
            synchronized (TelegyouReleaseNotes.class) {
                showing = false;
                if (markSeen) prefs.edit().putString("shown_version", VERSION).apply();
            }
        });
        try {
            dialog.show();
        } catch (Throwable ignored) {
            showing = false;
        }
    }
}
