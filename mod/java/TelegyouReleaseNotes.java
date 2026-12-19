package org.telegram.messenger;

import android.app.Activity;
import android.content.SharedPreferences;

import org.telegram.ui.ActionBar.AlertDialog;

/** Shows the Telegyou 3.5.0 release notes once after the app update. */
public final class TelegyouReleaseNotes {
    private static final String VERSION = "3.5.0";
    private static final String PREFS = "telegyou_release_notes";
    private static boolean showing;

    private TelegyouReleaseNotes() { }

    public static synchronized void showIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || SharedConfig.appLocked || showing) {
            return;
        }
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE);
        if (VERSION.equals(prefs.getString("shown_version", ""))) {
            return;
        }
        showing = true;

        String notes = "• Архив удалённых и изменённых сообщений: фильтр по чату и типу записи, быстрый переход к началу истории и настройки уведомлений архива.\n\n"
                + "• В профиле показываются отдельной строкой даты подписки, вступления и начала переписки; доступны локальные украшения аватара, имени и подарков.\n\n"
                + "• Добавлены режимы Glassmorphism и Material 3 Expressive, адаптация цветов к системе и локальная настройка фона чатов.\n\n"
                + "• Главное меню настроек переработано: одинаковые карточки, поиск по разделам и прямые переходы к защите, стилю, архиву и дополнительным функциям.\n\n"
                + "• Локальный фон чата может следовать выбранным фону и акценту Telegyou и обновляется после смены темы Telegram.\n\n"
                + "• Снег убран из строк списка чатов; настройки скорости и 24–120 FPS сохранены. Экономия памяти ограничивает частоту до 24 FPS и теперь явно отображается.\n\n"
                + "• Геолокация надёжнее переключается на системные GPS и сеть при ошибке Google или Huawei Location Services.\n\n"
                + "• Карточка «кто печатает» закрывается при входе в соответствующий чат; исправлены прокрутка настроек и обновление выбранного FPS.\n\n"
                + "• Улучшено восстановление фонового push-подключения; неудачный запуск фоновой службы больше не запускается бесконечно.\n\n"
                + "• Сохранены функции предыдущего обновления: прокси, режим призрака, локальный архив, переводы, баннеры и экономия памяти.";

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle("Что нового · " + VERSION)
                .setMessage(notes)
                .setPositiveButton("Понятно", (d, which) -> { })
                .create();
        dialog.setOnDismissListener(d -> {
            synchronized (TelegyouReleaseNotes.class) {
                showing = false;
                prefs.edit().putString("shown_version", VERSION).apply();
            }
        });
        try {
            dialog.show();
        } catch (Throwable ignored) {
            showing = false;
        }
    }
}
