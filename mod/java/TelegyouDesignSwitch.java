package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.ui.ActionBar.Theme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Telegyou: переключение между двумя дизайнами интерфейса. */
public class TelegyouDesignSwitch {

    public static final String EXPRESSIVE = "expressive"; // мой дизайн (M3 Expressive)
    public static final String LOOK = "look";            // дизайн второго разработчика (Black/look)

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegyou_theme", Context.MODE_PRIVATE);
    }

    /** Какой дизайн активен: expressive или look. */
    public static String mode() {
        try {
            return prefs().getString("design_mode", EXPRESSIVE);
        } catch (Throwable t) {
            return EXPRESSIVE;
        }
    }

    public static void setMode(String mode) {
        try {
            if (EXPRESSIVE.equals(mode)) {
                Theme.ThemeInfo active = Theme.getActiveTheme();
                if (active != null && !isExpressiveTheme(active.name)) {
                    prefs().edit()
                            .putString("m3_base_theme", active.getKey())
                            .putBoolean("m3_base_night", Theme.isCurrentThemeNight())
                            .apply();
                }
            }
            prefs().edit().putString("design_mode", EXPRESSIVE.equals(mode) ? EXPRESSIVE : LOOK).apply();
        } catch (Throwable ignored) {
        }
        version++;
    }

    private static boolean isExpressiveTheme(String name) {
        return name != null && name.toLowerCase(java.util.Locale.ROOT).startsWith("telegyou expressive");
    }

    private static void restoreM3BaseThemeIfNeeded() {
        try {
            Theme.ThemeInfo active = Theme.getActiveTheme();
            if (active == null || !isExpressiveTheme(active.name)) {
                return;
            }
            SharedPreferences p = prefs();
            String key = p.getString("m3_base_theme", "");
            Theme.ThemeInfo restore = key.length() == 0 ? null : Theme.getTheme(key);
            boolean systemDark = (ApplicationLoader.applicationContext.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                    == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            if (restore == null || isExpressiveTheme(restore.name)) {
                SharedPreferences themeConfig = ApplicationLoader.applicationContext
                        .getSharedPreferences("themeconfig", Context.MODE_PRIVATE);
                String saved = themeConfig.getString(systemDark ? "lastDarkTheme" : "lastDayTheme", "");
                restore = saved.length() == 0 ? null : Theme.getTheme(saved);
                if (restore == null || isExpressiveTheme(restore.name)) {
                    restore = Theme.getTheme(systemDark ? "Dark Blue" : "Blue");
                }
            }
            if (restore != null) {
                boolean night = p.contains("m3_base_night") ? p.getBoolean("m3_base_night", false) : systemDark;
                Theme.applyTheme(restore, true, night);
            }
        } catch (Throwable t) {
            org.telegram.messenger.FileLog.e(t);
        }
    }

    public static boolean expressive() {
        return EXPRESSIVE.equals(mode());
    }

    public static boolean look() {
        return LOOK.equals(mode());
    }

    /** Растёт при смене дизайна, чтобы страницы перерисовывались. */
    public static int version = 0;

    /**
     * M3 переопределяет цвета поверх активной темы. Не применять expressive.attheme:
     * тот asset светлый и раньше сбрасывал тёмную тему пользователя.
     */
    public static void apply() {
        try {
            if (look()) {
                applyAsset("black.attheme", "telegyou-black-source.attheme", "Telegyou Black");
            } else {
                restoreM3BaseThemeIfNeeded();
            }
        } catch (Throwable t) {
            org.telegram.messenger.FileLog.e(t);
        }
    }

    private static void applyAsset(String asset, String fileName, String themeName) throws Exception {
        File file = new File(ApplicationLoader.getFilesDirFixed(), fileName);
        try (InputStream in = ApplicationLoader.applicationContext.getAssets().open("telegyou/" + asset);
             FileOutputStream out = new FileOutputStream(file)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
        }
        Theme.ThemeInfo info = Theme.applyThemeFile(file, themeName, null, false);
        if (info != null) {
            ApplicationLoader.applicationContext.getSharedPreferences("themeconfig", Context.MODE_PRIVATE)
                    .edit().putString("lastDayTheme", info.getKey()).apply();
            Theme.turnOffAutoNight(null);
        }
    }

    private static final int BLACK_VERSION = 2;

    /** Если стоит старая тема Telegyou Black — один раз заменить её новой (в старой не хватало цветов). */
    public static boolean refreshBlack() {
        try {
            android.content.SharedPreferences p = ApplicationLoader.applicationContext.getSharedPreferences("telegyou_black", Context.MODE_PRIVATE);
            if (p.getInt("version", 0) >= BLACK_VERSION) {
                return false;
            }
            Theme.ThemeInfo cur = Theme.getCurrentTheme();
            if (cur == null || cur.name == null || !cur.name.startsWith("Telegyou Black")) {
                p.edit().putInt("version", BLACK_VERSION).apply();
                return false;
            }
            File file = new File(ApplicationLoader.getFilesDirFixed(), "telegyou-black-source.attheme");
            try (InputStream in = ApplicationLoader.applicationContext.getAssets().open("telegyou/black.attheme");
                 FileOutputStream out = new FileOutputStream(file)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
            }
            if (Theme.applyThemeFile(file, "Telegyou Black", null, false) == null) {
                return false;
            }
            p.edit().putInt("version", BLACK_VERSION).apply();
            return true;
        } catch (Throwable t) {
            org.telegram.messenger.FileLog.e(t);
            return false;
        }
    }
}
