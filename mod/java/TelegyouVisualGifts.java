package org.telegram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import org.telegram.messenger.ApplicationLoader;

/** Locally rendered gift/NFT profile decoration with O(1) volatile cache and zero draw allocations. */
public final class TelegyouVisualGifts {
    private static final String PREFS = "telegyou_visual_gifts";
    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF RECT = new RectF();

    private static volatile boolean cLoaded;
    private static volatile String cTitle = "";
    private static volatile String cDesc = "";
    private static volatile String cPlace = "name";

    private TelegyouVisualGifts() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void ensureCache() {
        if (cLoaded || ApplicationLoader.applicationContext == null) {
            return;
        }
        try {
            SharedPreferences p = prefs();
            String t = p.getString("title", "");
            String d = p.getString("description", "");
            String pl = p.getString("placement", "name");
            cTitle = t != null ? t : "";
            cDesc = d != null ? d : "";
            cPlace = ("avatar".equals(pl) || "both".equals(pl)) ? pl : "name";
            cLoaded = true;
        } catch (Throwable ignored) {
        }
    }

    public static void save(String title, String description, String placement) {
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.length() > 64) {
            cleanTitle = cleanTitle.substring(0, 64);
        }
        String cleanDesc = description == null ? "" : description.trim();
        if (cleanDesc.length() > 64) {
            cleanDesc = cleanDesc.substring(0, 64);
        }
        String cleanPlace = ("avatar".equals(placement) || "both".equals(placement)) ? placement : "name";
        cTitle = cleanTitle;
        cDesc = cleanDesc;
        cPlace = cleanPlace;
        cLoaded = true;
        try {
            prefs().edit()
                    .putString("title", cleanTitle)
                    .putString("description", cleanDesc)
                    .putString("placement", cleanPlace)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    public static void clear() {
        cTitle = "";
        cDesc = "";
        cPlace = "name";
        cLoaded = true;
        try {
            prefs().edit().clear().apply();
        } catch (Throwable ignored) {
        }
    }

    public static String title() {
        ensureCache();
        return cTitle;
    }

    public static String description() {
        ensureCache();
        return cDesc;
    }

    public static String placement() {
        ensureCache();
        return cPlace;
    }

    public static boolean enabled() {
        ensureCache();
        return cTitle.length() > 0;
    }

    public static boolean showNearName() {
        ensureCache();
        return cTitle.length() > 0 && ("name".equals(cPlace) || "both".equals(cPlace));
    }

    public static boolean showOnAvatar() {
        ensureCache();
        return cTitle.length() > 0 && ("avatar".equals(cPlace) || "both".equals(cPlace));
    }

    public static String profileLabel() {
        if (!showNearName()) {
            return "";
        }
        return cDesc.length() == 0 ? cTitle : cTitle + " · " + cDesc;
    }

    public static void drawAvatar(Canvas canvas, int width, int height) {
        if (!showOnAvatar() || canvas == null || width <= 0 || height <= 0) {
            return;
        }
        float stroke = Math.max(2f, Math.min(width, height) * 0.036f);
        float inset = Math.max(2f, stroke * 0.85f);
        RECT.set(inset, inset, width - inset, height - inset);
        PAINT.setStyle(Paint.Style.STROKE);
        PAINT.setStrokeWidth(stroke);
        PAINT.setColor(0xFFFFC857);
        float r = Math.min(width, height) * 0.48f;
        canvas.drawRoundRect(RECT, r, r, PAINT);
    }
}
