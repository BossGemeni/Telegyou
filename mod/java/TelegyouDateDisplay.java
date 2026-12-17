package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

/** Local options for the profile date line. */
public final class TelegyouDateDisplay {
    private static final String PREFS = "telegyou_profile_dates";
    private static final String CHANNELS = "show_channels";
    private static final String GROUPS = "show_groups";
    private static final String PRIVATE = "show_private";

    private TelegyouDateDisplay() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean showChannels() {
        return prefs().getBoolean(CHANNELS, true);
    }

    public static boolean showGroups() {
        return prefs().getBoolean(GROUPS, true);
    }

    public static boolean showPrivate() {
        return prefs().getBoolean(PRIVATE, true);
    }

    public static void setShowChannels(boolean value) {
        prefs().edit().putBoolean(CHANNELS, value).apply();
    }

    public static void setShowGroups(boolean value) {
        prefs().edit().putBoolean(GROUPS, value).apply();
    }

    public static void setShowPrivate(boolean value) {
        prefs().edit().putBoolean(PRIVATE, value).apply();
    }
}
