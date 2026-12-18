package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

/** Local performance profile for optional Telegyou visual effects. */
public final class TelegyouMemorySaver {
    private static final String PREFS = "telegyou_memory_saver";

    private TelegyouMemorySaver() { }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled() {
        try {
            return prefs().getBoolean("enabled", false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void setEnabled(boolean enabled) {
        try {
            prefs().edit().putBoolean("enabled", enabled).apply();
            if (enabled) {
                org.telegram.ui.TelegyouSnow.shedAllChats();
            }
        } catch (Throwable ignored) { }
    }
}
