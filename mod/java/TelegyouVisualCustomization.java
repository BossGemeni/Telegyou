package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;

/** Device-only visual tweaks. Nothing here is sent to Telegram or other clients. */
public final class TelegyouVisualCustomization {
    private static final String PREFS = "telegyou_visual_customization";
    public static final String[] NAME_STYLES = {"Выключено", "Сияние", "Звезда", "Кристалл", "Корона"};
    public static final int[] NAME_EMOJI = {0, 0x2728, 0x2B50, 0x1F48E, 0x1F451};
    public static final String[] WALLPAPERS = {
            "Полночь", "Северное сияние", "Космос", "Розовый шёлк", "Изумруд",
            "Лавандовый рассвет", "Аметист", "Закатный янтарь", "Неоновый индиго", "Графит и лёд",
            "Тема Telegyou"
    };
    private static final int[] WALLPAPER_COLORS = {
            0xFF101522, 0xFF18263A, 0xFF20133C, 0xFF351C30, 0xFF102C28,
            0xFF271B42, 0xFF2E1247, 0xFF2F1A14, 0xFF111233, 0xFF161C24
    };
    private static final int[] WALLPAPER_GRADIENTS = {
            0xFF17243A, 0xFF173B42, 0xFF422459, 0xFF542D4B, 0xFF1D4439,
            0xFF48316D, 0xFF57227A, 0xFF5C2F20, 0xFF242466, 0xFF243447
    };
    private static final int[] CHAT_WALLPAPER_KEYS = {
            org.telegram.ui.ActionBar.Theme.key_chat_wallpaper,
            org.telegram.ui.ActionBar.Theme.key_chat_wallpaper_gradient_to1,
            org.telegram.ui.ActionBar.Theme.key_chat_wallpaper_gradient_to2,
            org.telegram.ui.ActionBar.Theme.key_chat_wallpaper_gradient_to3
    };

    private static final Paint GIFT_MARK_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final String ROLLOUT_PREFS = "telegyou_39_visual_cleanup";
    private static final String ROLLOUT_KEY = "local_customizations_cleared";

    private TelegyouVisualCustomization() { }

    /** Remove previously selected local cosmetics once during the 3.9 rollout. */
    public static void clearExistingCustomizationsFor39() {
        Context context = ApplicationLoader.applicationContext;
        if (context == null) return;
        SharedPreferences rollout = context.getSharedPreferences(ROLLOUT_PREFS, Context.MODE_PRIVATE);
        if (rollout.getBoolean(ROLLOUT_KEY, false)) return;
        try {
            // Restore the active Telegram theme before resetting the local preset. Backups for
            // other themes are retained so applyLocalWallpaper() can restore them on next switch.
            restoreOriginalWallpaperColors();
            prefs().edit()
                    .putInt("name_style", 0)
                    .putString("emoji", "")
                    .putInt("wallpaper_style", -1)
                    .commit();
            cachedNameStyle = 0;
            cachedEmoji = "";
            cachedWallpaperStyle = -1;
            TelegyouTheme.setBgIndex(0);
            org.telegram.ui.ActionBar.Theme.refreshThemeColors();
            org.telegram.ui.TelegyouVisualGifts.clear();
            org.telegram.ui.Components.TelegyouLocalAvatarDecoration.clearAll();
            rollout.edit().putBoolean(ROLLOUT_KEY, true).commit();
        } catch (Throwable ignored) {
            // Leave the rollout marker unset so the next process start can retry safely.
        }
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static volatile int cachedNameStyle = Integer.MIN_VALUE;
    private static volatile int cachedWallpaperStyle = Integer.MIN_VALUE;
    private static volatile String cachedEmoji;

    public static int nameStyle() {
        int s = cachedNameStyle;
        if (s == Integer.MIN_VALUE) {
            try { s = Math.max(0, Math.min(NAME_STYLES.length - 1, prefs().getInt("name_style", 0))); }
            catch (Throwable ignored) { s = 0; }
            cachedNameStyle = s;
        }
        return s;
    }

    public static void setNameStyle(int value) {
        int clamped = Math.max(0, Math.min(NAME_STYLES.length - 1, value));
        cachedNameStyle = clamped;
        try { prefs().edit().putInt("name_style", clamped).apply(); }
        catch (Throwable ignored) { }
    }

    public static int wallpaperStyle() {
        int s = cachedWallpaperStyle;
        if (s == Integer.MIN_VALUE) {
            try { s = Math.max(-1, Math.min(WALLPAPERS.length - 1, prefs().getInt("wallpaper_style", -1))); }
            catch (Throwable ignored) { s = -1; }
            cachedWallpaperStyle = s;
        }
        return s;
    }

    public static void setWallpaperStyle(int value) {
        int clamped = Math.max(-1, Math.min(WALLPAPERS.length - 1, value));
        cachedWallpaperStyle = clamped;
        try { prefs().edit().putInt("wallpaper_style", clamped).apply(); }
        catch (Throwable ignored) { }
    }

    /** Applies the device-only wallpaper preset without resetting or reloading it on every chat open. */
    public static void applyLocalWallpaper() {
        try {
            int style = wallpaperStyle();
            if (style < 0) {
                restoreOriginalWallpaperColors();
                return;
            }

            final int first;
            final int second;
            if (style == WALLPAPERS.length - 1) {
                // Keep this option tied to the selected Telegyou background/accent palette.
                first = TelegyouTheme.bgColor();
                second = TelegyouTheme.accent();
            } else {
                first = WALLPAPER_COLORS[style];
                second = WALLPAPER_GRADIENTS[style];
            }
            int[] values = {first, second, second, second};
            boolean alreadyApplied = true;
            for (int i = 0; i < CHAT_WALLPAPER_KEYS.length; i++) {
                boolean[] isDefault = {false};
                int current = org.telegram.ui.ActionBar.Theme.getColor(CHAT_WALLPAPER_KEYS[i], isDefault);
                if (isDefault[0] || current != values[i]) {
                    alreadyApplied = false;
                    break;
                }
            }
            if (alreadyApplied) {
                return;
            }

            String backupPrefix = wallpaperBackupPrefix();
            SharedPreferences p = prefs();
            if (!p.getBoolean(backupPrefix + "saved", false)) {
                SharedPreferences.Editor editor = p.edit();
                for (int i = 0; i < CHAT_WALLPAPER_KEYS.length; i++) {
                    boolean[] isDefault = {false};
                    int color = org.telegram.ui.ActionBar.Theme.getColor(CHAT_WALLPAPER_KEYS[i], isDefault);
                    editor.putBoolean(backupPrefix + i + "_default", isDefault[0]);
                    editor.putInt(backupPrefix + i + "_color", color);
                }
                editor.putBoolean(backupPrefix + "saved", true).apply();
            }

            for (int i = 0; i < CHAT_WALLPAPER_KEYS.length; i++) {
                boolean[] isDefault = {false};
                int current = org.telegram.ui.ActionBar.Theme.getColor(CHAT_WALLPAPER_KEYS[i], isDefault);
                if (isDefault[0] || current != values[i]) {
                    org.telegram.ui.ActionBar.Theme.setColor(CHAT_WALLPAPER_KEYS[i], values[i], false);
                }
            }
        } catch (Throwable ignored) { }
    }

    private static String wallpaperBackupPrefix() {
        try {
            org.telegram.ui.ActionBar.Theme.ThemeInfo theme = org.telegram.ui.ActionBar.Theme.getActiveTheme();
            String key = theme == null ? "default" : theme.getKey();
            return "wallpaper_original_" + Integer.toHexString(key.hashCode()) + "_";
        } catch (Throwable ignored) {
            return "wallpaper_original_default_";
        }
    }

    private static void restoreOriginalWallpaperColors() {
        try {
            String prefix = wallpaperBackupPrefix();
            SharedPreferences p = prefs();
            if (!p.getBoolean(prefix + "saved", false)) {
                return;
            }
            for (int i = 0; i < CHAT_WALLPAPER_KEYS.length; i++) {
                boolean useDefault = p.getBoolean(prefix + i + "_default", true);
                int savedColor = p.getInt(prefix + i + "_color", 0);
                boolean[] isDefault = {false};
                int current = org.telegram.ui.ActionBar.Theme.getColor(CHAT_WALLPAPER_KEYS[i], isDefault);
                if (useDefault) {
                    if (!isDefault[0]) {
                        org.telegram.ui.ActionBar.Theme.setColor(CHAT_WALLPAPER_KEYS[i], 0, true);
                    }
                } else if (isDefault[0] || current != savedColor) {
                    org.telegram.ui.ActionBar.Theme.setColor(CHAT_WALLPAPER_KEYS[i], savedColor, false);
                }
            }
            p.edit().putBoolean(prefix + "saved", false).apply();
        } catch (Throwable ignored) { }
    }

    public static String customEmoji() {
        String e = cachedEmoji;
        if (e == null) {
            try { e = prefs().getString("emoji", ""); }
            catch (Throwable ignored) { e = ""; }
            cachedEmoji = e;
        }
        return e;
    }

    public static void setCustomEmoji(String value) {
        String clean = value == null ? "" : value.trim();
        if (clean.length() > 16) clean = clean.substring(0, 16);
        cachedEmoji = clean;
        try { prefs().edit().putString("emoji", clean).apply(); }
        catch (Throwable ignored) { }
    }

    public static CharSequence decorateName(boolean ownProfile, CharSequence name) {
        if (!ownProfile || name == null || nameStyle() == 0) return name;
        int style = nameStyle();
        String emoji = customEmoji();
        if (TextUtils.isEmpty(emoji)) emoji = new String(Character.toChars(NAME_EMOJI[style]));
        return new SpannableStringBuilder(emoji).append(" ").append(name);
    }

    /** Draws a tiny device-only ornament on this account's own floating gift previews. */
    public static void drawGiftMarker(Canvas canvas, boolean ownProfile, float x, float y, float scale, int alpha) {
        if (!ownProfile || nameStyle() == 0 || canvas == null) return;
        int style = nameStyle();
        String emoji = customEmoji();
        if (TextUtils.isEmpty(emoji)) emoji = new String(Character.toChars(NAME_EMOJI[style]));
        float r = AndroidUtilities.dp(9f) * Math.max(0.5f, Math.min(1.4f, scale));
        GIFT_MARK_PAINT.setStyle(Paint.Style.FILL);
        GIFT_MARK_PAINT.setColor(0xFF281A3A);
        GIFT_MARK_PAINT.setAlpha(Math.max(0, Math.min(255, alpha)));
        canvas.drawCircle(x, y, r, GIFT_MARK_PAINT);
        GIFT_MARK_PAINT.setTextAlign(Paint.Align.CENTER);
        GIFT_MARK_PAINT.setTextSize(r * 1.25f);
        GIFT_MARK_PAINT.setColor(0xFFFFFFFF);
        canvas.drawText(emoji, x, y + r * 0.38f, GIFT_MARK_PAINT);
    }
}
