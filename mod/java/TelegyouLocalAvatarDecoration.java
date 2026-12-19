package org.telegram.ui.Components;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.SweepGradient;
import android.view.View;

/** A strictly on-device avatar ornament. It never reads or writes Telegram profile data. */
public final class TelegyouLocalAvatarDecoration extends View {

    private static final String PREFS = "telegyou_local_avatar_decoration";
    private static final int[] AURORA = {0xFFDBB8FF, 0xFF8E4DDB, 0xFF6A36B7, 0xFFFFC8F0, 0xFFDBB8FF};
    private static final int[] CROWN_COLORS = {0xFF8B61FF, 0xFF54E4ED, 0xFFED7AD4, 0xFF8B61FF};
    private static final int[] SELECTED_CACHE = {-1, -1, -1, -1, -1, -1, -1, -1};
    private final int account;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path diamondPath = new Path();
    private SweepGradient cachedAuroraShader;
    private SweepGradient cachedCrownShader;
    private float shaderCx = -1f, shaderCy = -1f;

    public TelegyouLocalAvatarDecoration(Context context, int account) {
        super(context);
        this.account = account;
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private static SharedPreferences prefs() {
        return org.telegram.messenger.ApplicationLoader.applicationContext
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int selected(int account) {
        if (account >= 0 && account < SELECTED_CACHE.length) {
            int c = SELECTED_CACHE[account];
            if (c >= 0) {
                return c;
            }
        }
        try {
            int v = Math.max(0, Math.min(3, prefs().getInt("style_" + account, 0)));
            if (account >= 0 && account < SELECTED_CACHE.length) {
                SELECTED_CACHE[account] = v;
            }
            return v;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static void select(int account, int style) {
        int clamped = Math.max(0, Math.min(3, style));
        if (account >= 0 && account < SELECTED_CACHE.length) {
            SELECTED_CACHE[account] = clamped;
        }
        try {
            prefs().edit().putInt("style_" + account, clamped).apply();
        } catch (Throwable ignored) {
        }
    }

    /** Clears every account's selected local decoration during the 3.9 rollout. */
    public static void clearAll() {
        for (int i = 0; i < SELECTED_CACHE.length; i++) {
            SELECTED_CACHE[i] = 0;
        }
        try {
            prefs().edit().clear().commit();
        } catch (Throwable ignored) {
        }
    }

    public static String[] choices(int selectedStyle) {
        String[] labels = new String[]{
                org.telegram.messenger.TelegyouLang.t("Без украшения"),
                org.telegram.messenger.TelegyouLang.t("NFT · Сиреневый ореол"),
                org.telegram.messenger.TelegyouLang.t("NFT · Золотая огранка"),
                org.telegram.messenger.TelegyouLang.t("NFT · Космическая корона")
        };
        if (selectedStyle >= 0 && selectedStyle < labels.length) {
            labels[selectedStyle] = "✓ " + labels[selectedStyle];
        }
        return labels;
    }

    private void drawDiamond(Canvas canvas, float x, float y, float radius, int color, float rotation) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.save();
        canvas.rotate(rotation, x, y);
        diamondPath.rewind();
        diamondPath.moveTo(x, y - radius);
        diamondPath.lineTo(x + radius * .68f, y);
        diamondPath.lineTo(x, y + radius);
        diamondPath.lineTo(x - radius * .68f, y);
        diamondPath.close();
        canvas.drawPath(diamondPath, paint);
        canvas.restore();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int style = selected(account);
        if (style == 0 || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        float cx = getWidth() * .5f;
        float cy = getHeight() * .5f;
        float radius = Math.min(getWidth(), getHeight()) * .465f;
        if (cx != shaderCx || cy != shaderCy) {
            shaderCx = cx;
            shaderCy = cy;
            cachedAuroraShader = null;
            cachedCrownShader = null;
        }

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(Math.max(2f, radius * .055f));
        paint.setShader(null);
        paint.setColor(style == 2 ? 0xFFE9B95B : style == 3 ? 0xFF70E7F4 : 0xFFB889F2);
        paint.setShadowLayer(radius * .14f, 0, 0, style == 2 ? 0x99E4AE42 : style == 3 ? 0x9970DDF0 : 0x998C50D7);
        canvas.drawCircle(cx, cy, radius, paint);
        paint.clearShadowLayer();

        if (style == 1) {
            paint.setStrokeWidth(Math.max(1f, radius * .022f));
            if (cachedAuroraShader == null) {
                cachedAuroraShader = new SweepGradient(cx, cy, AURORA, null);
            }
            paint.setShader(cachedAuroraShader);
            canvas.drawCircle(cx, cy, radius * .90f, paint);
            paint.setShader(null);
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * 2 * i / 8.0;
                float x = cx + (float) Math.cos(angle) * radius * .90f;
                float y = cy + (float) Math.sin(angle) * radius * .90f;
                drawDiamond(canvas, x, y, radius * (i % 2 == 0 ? .12f : .075f), AURORA[i % (AURORA.length - 1)], (float) (i * 22.5));
            }
        } else if (style == 2) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, radius * .022f));
            paint.setColor(0xFFFFE4A0);
            canvas.drawCircle(cx, cy, radius * .86f, paint);
            for (int i = 0; i < 6; i++) {
                double angle = Math.PI * 2 * i / 6.0 - Math.PI / 2;
                float x = cx + (float) Math.cos(angle) * radius * .90f;
                float y = cy + (float) Math.sin(angle) * radius * .90f;
                drawDiamond(canvas, x, y, radius * .105f, i == 0 ? 0xFFFFF0B6 : 0xFFE9B95B, (float) (i * 30));
            }
        } else {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, radius * .02f));
            if (cachedCrownShader == null) {
                cachedCrownShader = new SweepGradient(cx, cy, CROWN_COLORS, null);
            }
            paint.setShader(cachedCrownShader);
            canvas.drawCircle(cx, cy, radius * .85f, paint);
            paint.setShader(null);
            for (int i = 0; i < 5; i++) {
                double angle = Math.PI * 2 * i / 5.0 - Math.PI / 2;
                float x = cx + (float) Math.cos(angle) * radius * .90f;
                float y = cy + (float) Math.sin(angle) * radius * .90f;
                drawDiamond(canvas, x, y, radius * (i == 0 ? .16f : .075f), i == 0 ? Color.WHITE : 0xFF70E7F4, (float) (i * 36));
            }
        }
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
    }
}
