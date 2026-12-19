package org.telegram.messenger;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Build;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.SparseBooleanArray;
import android.util.SparseIntArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.PathParser;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.DialogCell;

import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Telegyou 3.0.0: Material 3 Expressive Design System engine
 * (Figma M3 Expressive Sliders, Connected Button Groups, Tonal Palettes,
 * SVG Symbols & 12-Sided Cookie shapes, Zero-Allocation List Decorations).
 */
public class TelegyouExpressive {

    // ---- Material Symbols Rounded 24x24 SVG paths ----
    public static final String SVG_ADD = "M11,13H6c-0.55,0 -1,-0.45 -1,-1s0.45,-1 1,-1h5V6c0,-0.55 0.45,-1 1,-1s1,0.45 1,1v5h5c0.55,0 1,0.45 1,1s-0.45,1 -1,1h-5v5c0,0.55 -0.45,1 -1,1s-1,-0.45 -1,-1V13z";
    public static final String SVG_CHECK = "M9.55,15.15l8.47,-8.47c0.39,-0.39 1.02,-0.39 1.41,0s0.39,1.02 0,1.41l-9.18,9.18c-0.39,0.39 -1.02,0.39 -1.41,0L4.55,12.98c-0.39,-0.39 -0.39,-1.02 0,-1.41s1.02,-0.39 1.41,0L9.55,15.15z";
    public static final String SVG_SEARCH = "M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l4.25,4.25c0.41,0.41 1.08,0.41 1.49,0 0.41,-0.41 0.41,-1.08 0,-1.49L15.5,14zM9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z";
    public static final String SVG_SPARKLES = "M19,9l1.25,-2.75L23,5l-2.75,-1.25L19,1l-1.25,2.75L15,5l2.75,1.25L19,9zm-7.5,0.5L9,4 6.5,9.5 1,12l5.5,2.5L9,20l2.5,-5.5L17,12l-5.5,-2.5zM19,15l-1.25,2.75L15,19l2.75,1.25L19,23l1.25,-2.75L23,19l-2.75,-1.25L19,15z";
    public static final String SVG_TUNE = "M3,17v2h6v-2H3zM3,5v2h10V5H3zm10,16v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zm14,4v-2H11v2h10zm-6,-4h2V7h4V5h-4V3h-2v6z";
    public static final String SVG_PALETTE = "M12,3a9,9 0 0,0 0,18c0.83,0 1.5,-0.67 1.5,-1.5 0,-0.39 -0.15,-0.74 -0.39,-1.01 -0.23,-0.26 -0.38,-0.61 -0.38,-0.99 0,-0.83 0.67,-1.5 1.5,-1.5H16c2.76,0 5,-2.24 5,-5 0,-4.42 -4.03,-8 -9,-8zM6.5,12c-0.83,0 -1.5,-0.67 -1.5,-1.5S5.67,9 6.5,9 8,9.67 8,10.5 7.33,12 6.5,12zM9.5,8C8.67,8 8,7.33 8,6.5S8.67,5 9.5,5s1.5,0.67 1.5,1.5S10.33,8 9.5,8zM14.5,8c-0.83,0 -1.5,-0.67 -1.5,-1.5S13.67,5 14.5,5s1.5,0.67 1.5,1.5S15.33,8 14.5,8zM17.5,12c-0.83,0 -1.5,-0.67 -1.5,-1.5S16.67,9 17.5,9s1.5,0.67 1.5,1.5S18.33,12 17.5,12z";
    public static final String SVG_MORE = "M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zm0,2c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zm0,6c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z";
    public static final String SVG_INFO = "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zm1,15h-2v-6h2v6zm0,-8h-2V7h2v2z";
    public static final String SVG_PLANE = "M2.01,21L23,12 2.01,3 2,10l15,2 -15,2z";

    private static final ConcurrentHashMap<String, Path> SVG_CACHE = new ConcurrentHashMap<>();

    public static Path svgPath(String pathData) {
        if (pathData == null || pathData.isEmpty()) {
            return null;
        }
        Path cached = SVG_CACHE.get(pathData);
        if (cached != null) {
            return cached;
        }
        try {
            Path p = PathParser.createPathFromPathData(pathData);
            if (p != null) {
                p.setFillType(Path.FillType.EVEN_ODD);
                SVG_CACHE.put(pathData, p);
                return p;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Builds the Figma node 107:11 "Deco · 12-Sided Cookie" smooth 12-lobed M3 Expressive shape. */
    public static void buildCookie12Path(Path out, float cx, float cy, float outerRadius) {
        out.rewind();
        final int steps = 144;
        final float baseR = outerRadius * 0.885f;
        final float amp = outerRadius * 0.115f;
        for (int i = 0; i <= steps; i++) {
            double theta = (i * 2.0 * Math.PI) / steps;
            float r = (float) (baseR + amp * Math.cos(12.0 * theta));
            float x = cx + (float) (r * Math.cos(theta - Math.PI / 2.0));
            float y = cy + (float) (r * Math.sin(theta - Math.PI / 2.0));
            if (i == 0) {
                out.moveTo(x, y);
            } else {
                out.lineTo(x, y);
            }
        }
        out.close();
    }

    public static Drawable createSvgDrawable(final String pathData, final int color, final int sizeDp) {
        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Matrix matrix = new Matrix();
            private final Path transformed = new Path();
            {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(color);
            }

            @Override
            public int getIntrinsicWidth() {
                return AndroidUtilities.dp(sizeDp);
            }

            @Override
            public int getIntrinsicHeight() {
                return AndroidUtilities.dp(sizeDp);
            }

            @Override
            public void draw(Canvas canvas) {
                Path src = svgPath(pathData);
                if (src == null) return;
                Rect b = getBounds();
                float s = Math.min(b.width(), b.height()) / 24f;
                matrix.reset();
                matrix.setScale(s, s);
                matrix.postTranslate(b.left + (b.width() - 24f * s) / 2f, b.top + (b.height() - 24f * s) / 2f);
                transformed.rewind();
                src.transform(matrix, transformed);
                canvas.drawPath(transformed, paint);
            }

            @Override
            public void setAlpha(int alpha) {
                paint.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(android.graphics.ColorFilter colorFilter) {
                paint.setColorFilter(colorFilter);
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("telegyou_theme", Context.MODE_PRIVATE);
    }

    /** Тумблер «Дизайн в окнах Telegram» (без учёта режима Glassmorphism). */
    public static boolean designRaw() {
        try {
            return prefs().getBoolean("design_on", true);
        } catch (Throwable t) {
            return true;
        }
    }

    // design() вызывается при каждом запросе цвета темы, поэтому значение кэшируется
    // и пересчитывается только после смены дизайна (TelegyouDesignSwitch.version).
    private static volatile int designVer = Integer.MIN_VALUE;
    private static volatile boolean designOn;
    private static volatile boolean migrated;

    public static boolean design() {
        if (ApplicationLoader.applicationContext == null) {
            return false;
        }
        int v = TelegyouDesignSwitch.version;
        if (designVer != v) {
            try {
                SharedPreferences p = prefs();
                if (!migrated) {
                    migrated = true;
                    if (!p.getBoolean("m3e_fix_v2", false)) {
                        SharedPreferences.Editor ed = p.edit().putBoolean("m3e_fix_v2", true);
                        if (TelegyouDesignSwitch.EXPRESSIVE.equals(p.getString("design_mode", TelegyouDesignSwitch.EXPRESSIVE))) {
                            ed.putBoolean("design_on", true);
                        }
                        ed.apply();
                    }
                }
                boolean on = TelegyouDesignSwitch.expressive() && p.getBoolean("design_on", true);
                designOn = on;
                designVer = v;
            } catch (Throwable t) {
                return false;
            }
        }
        return designOn;
    }

    public static void setDesign(boolean on) {
        try {
            prefs().edit().putBoolean("design_on", on).apply();
        } catch (Throwable ignored) {
        }
        TelegyouDesignSwitch.version++;
        invalidatePaletteCache();
        changed();
    }

    /** Карточки Material 3 Expressive в списке чатов. */
    private static volatile int cardsVer = Integer.MIN_VALUE;
    private static volatile boolean cardsCached = true;

    public static boolean cards() {
        if (!design()) {
            return false;
        }
        int v = TelegyouDesignSwitch.version;
        if (cardsVer != v) {
            try {
                cardsCached = prefs().getBoolean("m3_cards", true);
                cardsVer = v;
            } catch (Throwable t) {
                return true;
            }
        }
        return cardsCached;
    }

    public static void setCards(boolean on) {
        try {
            prefs().edit().putBoolean("m3_cards", on).apply();
        } catch (Throwable ignored) {
        }
        TelegyouDesignSwitch.version++;
        invalidatePaletteCache();
        changed();
    }

    private static void changed() {
    }

    // =========================================================================
    // O(1) Cached Material 3 Expressive Dynamic Tonal Palette
    // =========================================================================

    public static final class Palette {
        public final boolean isDark;
        public final int primary;
        public final int onPrimary;
        public final int primaryReadable;
        public final int primaryContainer;
        public final int onPrimaryContainer;
        public final int secondary;
        public final int onSecondary;
        public final int secondaryContainer;
        public final int onSecondaryContainer;
        public final int surface;
        public final int surfaceContainerLow;
        public final int surfaceContainer;
        public final int surfaceContainerHigh;
        public final int surfaceContainerHighest;
        public final int onSurface;
        public final int onSurfaceVariant;
        public final int outline;
        public final int outlineVariant;
        public final int inverseSurface;
        public final int inverseOnSurface;
        public final int buttonGroupSelected;
        public final int onButtonGroupSelected;
        public final int card;
        public final int cardPinned;
        public final int cardUnread;
        public final int chatSurface;
        public final int outBubble;
        public final int onOutBubble;
        public final int inBubble;
        public final int inputPanelBg;
        public final int inputPanelStroke;
        public final int topPanelBg;
        public final int topPanelStroke;
        final SparseIntArray themeColors = new SparseIntArray(140);

        Palette(boolean isDark, int rawAccent, int bgBase, boolean sysDynamic,
                int customOut, int customIn, int customSend, int customChatBg) {
            this.isDark = isDark;
            int sysPri = 0, sysOnPri = 0, sysPriCont = 0, sysOnPriCont = 0;
            int sysSec = 0, sysOnSec = 0, sysSecCont = 0, sysOnSecCont = 0;
            int sysSurf = 0, sysSurfLow = 0, sysSurfCont = 0, sysSurfHigh = 0, sysSurfHighest = 0;
            int sysOnSurf = 0, sysOnVar = 0, sysOutline = 0;
            if (sysDynamic && Build.VERSION.SDK_INT >= 31 && ApplicationLoader.applicationContext != null) {
                try {
                    Context ctx = ApplicationLoader.applicationContext;
                    if (isDark) {
                        sysPri = ctx.getColor(android.R.color.system_accent1_200);
                        sysOnPri = ctx.getColor(android.R.color.system_accent1_800);
                        sysPriCont = ctx.getColor(android.R.color.system_accent1_700);
                        sysOnPriCont = ctx.getColor(android.R.color.system_accent1_100);
                        sysSec = ctx.getColor(android.R.color.system_accent2_200);
                        sysOnSec = ctx.getColor(android.R.color.system_accent2_800);
                        sysSecCont = ctx.getColor(android.R.color.system_accent2_700);
                        sysOnSecCont = ctx.getColor(android.R.color.system_accent2_100);
                        sysSurf = ctx.getColor(android.R.color.system_neutral1_900);
                        sysSurfLow = ColorUtils.blendARGB(sysSurf, ctx.getColor(android.R.color.system_neutral1_800), 0.45f);
                        sysSurfCont = ctx.getColor(android.R.color.system_neutral1_800);
                        sysSurfHigh = ColorUtils.blendARGB(sysSurfCont, ctx.getColor(android.R.color.system_neutral1_700), 0.6f);
                        sysSurfHighest = ctx.getColor(android.R.color.system_neutral1_700);
                        sysOnSurf = ctx.getColor(android.R.color.system_neutral1_100);
                        sysOnVar = ctx.getColor(android.R.color.system_neutral2_200);
                        sysOutline = ctx.getColor(android.R.color.system_neutral2_400);
                    } else {
                        sysPri = ctx.getColor(android.R.color.system_accent1_600);
                        sysOnPri = Color.WHITE;
                        sysPriCont = ctx.getColor(android.R.color.system_accent1_100);
                        sysOnPriCont = ctx.getColor(android.R.color.system_accent1_900);
                        sysSec = ctx.getColor(android.R.color.system_accent2_600);
                        sysOnSec = Color.WHITE;
                        sysSecCont = ctx.getColor(android.R.color.system_accent2_100);
                        sysOnSecCont = ctx.getColor(android.R.color.system_accent2_900);
                        sysSurf = ctx.getColor(android.R.color.system_neutral1_10);
                        sysSurfLow = ctx.getColor(android.R.color.system_neutral1_50);
                        sysSurfCont = ColorUtils.blendARGB(sysSurfLow, sysSecCont, 0.34f);
                        sysSurfHigh = ColorUtils.blendARGB(sysSurfLow, sysSecCont, 0.55f);
                        sysSurfHighest = ColorUtils.blendARGB(sysSurfLow, sysSecCont, 0.78f);
                        sysOnSurf = ctx.getColor(android.R.color.system_neutral1_900);
                        sysOnVar = ctx.getColor(android.R.color.system_neutral2_700);
                        sysOutline = ctx.getColor(android.R.color.system_neutral2_500);
                    }
                } catch (Throwable ignored) {
                    sysPri = 0;
                }
            }

            if (sysPri != 0) {
                this.primary = sysPri;
                this.onPrimary = sysOnPri;
                this.primaryReadable = isDark ? ColorUtils.blendARGB(sysPri, Color.WHITE, 0.12f) : sysPri;
                this.primaryContainer = sysPriCont;
                this.onPrimaryContainer = sysOnPriCont;
                this.secondary = sysSec;
                this.onSecondary = sysOnSec;
                this.secondaryContainer = sysSecCont;
                this.onSecondaryContainer = sysOnSecCont;
                this.surface = sysSurf;
                this.surfaceContainerLow = sysSurfLow;
                this.surfaceContainer = sysSurfCont;
                this.surfaceContainerHigh = sysSurfHigh;
                this.surfaceContainerHighest = sysSurfHighest;
                this.onSurface = sysOnSurf;
                this.onSurfaceVariant = sysOnVar;
                this.outline = sysOutline;
            } else {
                int acc = rawAccent;
                if (!isDark && ColorUtils.calculateLuminance(acc) > 0.78) {
                    acc = 0xFF6750A4;
                } else if (isDark && ColorUtils.calculateLuminance(acc) < 0.12) {
                    acc = ColorUtils.blendARGB(acc, Color.WHITE, 0.45f);
                }
                int effPri = isDark ? ColorUtils.blendARGB(acc, Color.WHITE, 0.18f) : ColorUtils.blendARGB(acc, Color.BLACK, 0.08f);
                this.primary = effPri;
                this.onPrimary = ColorUtils.calculateLuminance(effPri) > 0.44 ? 0xFF161224 : 0xFFFFFFFF;
                this.primaryReadable = isDark
                        ? ColorUtils.blendARGB(effPri, Color.WHITE, 0.20f)
                        : ColorUtils.blendARGB(effPri, Color.BLACK, 0.14f);
                int darkBase = ColorUtils.blendARGB(0xFF121217, bgBase, 0.45f);
                this.surface = isDark
                        ? ColorUtils.blendARGB(darkBase, effPri, 0.06f)
                        : ColorUtils.blendARGB(0xFFFEF7FF, effPri, 0.03f);
                this.surfaceContainerLow = isDark
                        ? ColorUtils.blendARGB(darkBase, effPri, 0.09f)
                        : ColorUtils.blendARGB(0xFFF7F2FA, effPri, 0.07f);
                this.surfaceContainer = isDark
                        ? ColorUtils.blendARGB(this.surface, effPri, 0.14f)
                        : ColorUtils.blendARGB(0xFFF3EDF7, effPri, 0.10f);
                this.surfaceContainerHigh = isDark
                        ? ColorUtils.blendARGB(this.surface, effPri, 0.20f)
                        : ColorUtils.blendARGB(0xFFECE6F0, effPri, 0.14f);
                this.surfaceContainerHighest = isDark
                        ? ColorUtils.blendARGB(this.surface, effPri, 0.26f)
                        : ColorUtils.blendARGB(0xFFE6E0E9, effPri, 0.18f);
                this.primaryContainer = isDark
                        ? ColorUtils.blendARGB(this.surface, effPri, 0.38f)
                        : ColorUtils.blendARGB(0xFFEADDFF, effPri, 0.24f);
                this.onPrimaryContainer = ColorUtils.calculateLuminance(this.primaryContainer) > 0.42
                        ? ColorUtils.blendARGB(0xFF1D192B, effPri, 0.25f)
                        : ColorUtils.blendARGB(0xFFF3EEFF, effPri, 0.20f);
                this.secondary = isDark
                        ? ColorUtils.blendARGB(0xFFCCC2DC, effPri, 0.35f)
                        : ColorUtils.blendARGB(0xFF625B71, effPri, 0.38f);
                this.onSecondary = ColorUtils.calculateLuminance(this.secondary) > 0.44 ? 0xFF1D192B : 0xFFFFFFFF;
                this.secondaryContainer = isDark
                        ? ColorUtils.blendARGB(this.surface, effPri, 0.24f)
                        : ColorUtils.blendARGB(0xFFE8DEF8, effPri, 0.18f);
                this.onSecondaryContainer = isDark
                        ? ColorUtils.blendARGB(0xFFE8DEF8, effPri, 0.15f)
                        : ColorUtils.blendARGB(0xFF1D192B, effPri, 0.20f);
                this.onSurface = isDark ? 0xFFE6E0E9 : 0xFF1D1B20;
                this.onSurfaceVariant = isDark ? 0xFFCAC4D0 : 0xFF49454F;
                this.outline = isDark ? 0xFF938F99 : 0xFF79747E;
            }

            this.outlineVariant = ColorUtils.setAlphaComponent(this.primary, isDark ? 56 : 38);
            this.inverseSurface = isDark ? 0xFFE6E0E9 : 0xFF322F35;
            this.inverseOnSurface = isDark ? 0xFF322F35 : 0xFFF5EFF7;

            // Connected Button Group active pill follows M3 Expressive vibrant secondary/primary role
            this.buttonGroupSelected = isDark
                    ? ColorUtils.blendARGB(this.primaryContainer, this.primary, 0.68f)
                    : ColorUtils.blendARGB(this.secondary, this.primary, 0.65f);
            this.onButtonGroupSelected = ColorUtils.calculateLuminance(this.buttonGroupSelected) > 0.44
                    ? 0xFF181424
                    : 0xFFFFFFFF;

            this.card = isDark
                    ? ColorUtils.blendARGB(this.surface, this.primary, 0.12f)
                    : ColorUtils.blendARGB(0xFFF6F2FC, this.primary, 0.08f);
            this.cardPinned = isDark
                    ? ColorUtils.blendARGB(this.surface, this.primary, 0.18f)
                    : ColorUtils.blendARGB(0xFFF2EDFC, this.primary, 0.14f);
            this.cardUnread = isDark
                    ? ColorUtils.blendARGB(this.surface, this.primary, 0.27f)
                    : ColorUtils.blendARGB(0xFFEEE8FC, this.primary, 0.21f);
            this.chatSurface = customChatBg != 0 ? customChatBg : (isDark
                    ? ColorUtils.blendARGB(0xFF0E0E13, this.primary, 0.05f)
                    : ColorUtils.blendARGB(0xFFF6F3FC, this.primary, 0.05f));

            this.outBubble = customOut != 0 ? customOut : (isDark
                    ? ColorUtils.blendARGB(0xFF1F1A2E, this.primary, 0.42f)
                    : ColorUtils.blendARGB(0xFFF3EEFF, this.primary, 0.26f));
            this.onOutBubble = ColorUtils.calculateLuminance(this.outBubble) > 0.42 ? 0xFF1B1826 : 0xFFF4F1FA;
            this.inBubble = customIn != 0 ? customIn : (isDark
                    ? ColorUtils.blendARGB(0xFF21212A, this.primary, 0.08f)
                    : ColorUtils.blendARGB(0xFFECEBF3, this.primary, 0.06f));

            this.inputPanelBg = isDark
                    ? ColorUtils.blendARGB(0xFF202029, this.primary, 0.10f)
                    : ColorUtils.blendARGB(0xFFECEAF4, this.primary, 0.07f);
            this.inputPanelStroke = isDark
                    ? ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFF424250, this.primary, 0.18f), 90)
                    : ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFFBDBAD0, this.primary, 0.16f), 90);
            this.topPanelBg = isDark
                    ? ColorUtils.blendARGB(0xFF17171F, this.primary, 0.08f)
                    : ColorUtils.blendARGB(0xFFF3F1F9, this.primary, 0.05f);
            this.topPanelStroke = isDark
                    ? ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFF3A3A48, this.primary, 0.16f), 80)
                    : ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFFC8C5D8, this.primary, 0.14f), 85);

            populateThemeMap(customSend);
        }

        private void populateThemeMap(int customSend) {
            SparseIntArray m = themeColors;
            int sendAcc = customSend != 0 ? customSend : primary;
            int onSend = customSend != 0
                    ? (ColorUtils.calculateLuminance(customSend) > 0.45 ? 0xFF111111 : 0xFFFFFFFF)
                    : onPrimary;

            m.put(Theme.key_windowBackgroundWhite, surface);
            m.put(Theme.key_windowBackgroundGray, surfaceContainerLow);
            m.put(Theme.key_graySection, surfaceContainerLow);
            m.put(Theme.key_windowBackgroundGrayShadow, 0);
            m.put(Theme.key_graySectionText, primaryReadable);
            m.put(Theme.key_actionBarDefault, surface);
            m.put(Theme.key_actionBarDefaultTitle, onSurface);
            m.put(Theme.key_actionBarDefaultIcon, onSurface);
            m.put(Theme.key_actionBarDefaultSearch, onSurface);
            m.put(Theme.key_actionBarActionModeDefaultIcon, onSurface);
            m.put(Theme.key_actionBarDefaultSubtitle, onSurfaceVariant);
            m.put(Theme.key_actionBarDefaultSearchPlaceholder, onSurfaceVariant);
            m.put(Theme.key_actionBarDefaultSubmenuBackground, surfaceContainerHigh);
            m.put(Theme.key_dialogBackground, surfaceContainerHigh);
            m.put(Theme.key_actionBarActionModeDefault, surfaceContainerHigh);
            m.put(Theme.key_actionBarActionModeDefaultTop, surfaceContainerHigh);
            m.put(Theme.key_chats_menuBackground, surfaceContainerHigh);
            m.put(Theme.key_actionBarDefaultSubmenuItem, onSurface);
            m.put(Theme.key_chats_menuItemText, onSurface);
            m.put(Theme.key_actionBarDefaultSubmenuItemIcon, onSurfaceVariant);
            m.put(Theme.key_chats_menuItemIcon, onSurfaceVariant);
            m.put(Theme.key_dialogIcon, onSurfaceVariant);
            m.put(Theme.key_windowBackgroundWhiteGrayIcon, onSurfaceVariant);
            m.put(Theme.key_actionBarDefaultSubmenuSeparator, outlineVariant);
            m.put(Theme.key_divider, outlineVariant);
            m.put(Theme.key_dialogBackgroundGray, surfaceContainer);

            m.put(Theme.key_windowBackgroundWhiteBlackText, onSurface);
            m.put(Theme.key_dialogTextBlack, onSurface);
            m.put(Theme.key_chats_name, onSurface);
            m.put(Theme.key_chats_nameArchived, onSurface);

            m.put(Theme.key_windowBackgroundWhiteGrayText, onSurfaceVariant);
            m.put(Theme.key_windowBackgroundWhiteGrayText2, onSurfaceVariant);
            m.put(Theme.key_windowBackgroundWhiteHintText, onSurfaceVariant);
            m.put(Theme.key_dialogTextGray2, onSurfaceVariant);
            m.put(Theme.key_chats_message, onSurfaceVariant);
            m.put(Theme.key_chats_message_threeLines, onSurfaceVariant);
            m.put(Theme.key_chats_messageArchived, onSurfaceVariant);
            m.put(Theme.key_chats_date, onSurfaceVariant);
            m.put(Theme.key_actionBarTabUnactiveText, onSecondaryContainer);
            m.put(Theme.key_glass_tabUnselected, onSecondaryContainer);

            m.put(Theme.key_windowBackgroundWhiteInputField, outline);
            m.put(Theme.key_windowBackgroundWhiteInputFieldActivated, primary);

            m.put(Theme.key_windowBackgroundWhiteValueText, primaryReadable);
            m.put(Theme.key_windowBackgroundWhiteBlueText, primaryReadable);
            m.put(Theme.key_windowBackgroundWhiteBlueText4, primaryReadable);
            m.put(Theme.key_windowBackgroundWhiteBlueHeader, primaryReadable);
            m.put(Theme.key_dialogTextBlue, primaryReadable);
            m.put(Theme.key_dialogTextBlue2, primaryReadable);
            m.put(Theme.key_dialogButton, primaryReadable);
            m.put(Theme.key_actionBarTabActiveText, onButtonGroupSelected);
            m.put(Theme.key_glass_tabSelected, onButtonGroupSelected);
            m.put(Theme.key_glass_tabSelectedText, onButtonGroupSelected);
            m.put(Theme.key_chats_sentCheck, primaryReadable);
            m.put(Theme.key_chats_sentReadCheck, primaryReadable);

            m.put(Theme.key_actionBarTabLine, primary);
            m.put(Theme.key_telegram_color, primary);
            m.put(Theme.key_player_progress, primary);
            m.put(Theme.key_player_progressBackground, secondaryContainer);

            int selRipple = ColorUtils.setAlphaComponent(primary, isDark ? 36 : 26);
            m.put(Theme.key_actionBarTabSelector, selRipple);
            m.put(Theme.key_listSelector, selRipple);
            m.put(Theme.key_settings_listSelector, selRipple);

            m.put(Theme.key_chats_unreadCounter, primary);
            m.put(Theme.key_chats_tabUnreadActiveBackground, onButtonGroupSelected);
            m.put(Theme.key_chats_actionBackground, primary);
            m.put(Theme.key_featuredStickers_addButton, primary);
            m.put(Theme.key_featuredStickers_addButton2, primary);
            m.put(Theme.key_switchTrackChecked, primary);
            m.put(Theme.key_switch2TrackChecked, primary);
            m.put(Theme.key_switchTrack, surfaceContainerHighest);
            m.put(Theme.key_switch2Track, surfaceContainerHighest);
            m.put(Theme.key_checkbox, primary);
            m.put(Theme.key_checkboxSquareBackground, primary);
            m.put(Theme.key_dialogCheckboxSquareBackground, primary);
            m.put(Theme.key_checkboxSquareUnchecked, outline);
            m.put(Theme.key_dialogCheckboxSquareUnchecked, outline);
            m.put(Theme.key_radioBackgroundChecked, primary);
            m.put(Theme.key_dialogRadioBackgroundChecked, primary);
            m.put(Theme.key_radioBackground, outline);
            m.put(Theme.key_dialogRadioBackground, outline);

            int pressedAcc = ColorUtils.blendARGB(primary, isDark ? Color.WHITE : Color.BLACK, 0.16f);
            m.put(Theme.key_chats_actionPressedBackground, pressedAcc);
            m.put(Theme.key_featuredStickers_addButtonPressed, pressedAcc);

            m.put(Theme.key_chats_unreadCounterText, onPrimary);
            m.put(Theme.key_chats_actionIcon, onPrimary);
            m.put(Theme.key_featuredStickers_buttonText, onPrimary);
            m.put(Theme.key_checkboxCheck, onPrimary);
            m.put(Theme.key_checkboxSquareCheck, onPrimary);
            m.put(Theme.key_dialogCheckboxSquareCheck, onPrimary);

            int mutedBadge = ColorUtils.setAlphaComponent(onSurfaceVariant, isDark ? 82 : 62);
            m.put(Theme.key_chats_unreadCounterMuted, mutedBadge);
            m.put(Theme.key_chats_tabUnreadUnactiveBackground, primary);

            m.put(Theme.key_undo_background, inverseSurface);
            m.put(Theme.key_undo_infoColor, inverseOnSurface);
            m.put(Theme.key_undo_cancelColor, isDark ? primary : ColorUtils.blendARGB(primary, Color.WHITE, 0.48f));

            // Chat bubbles & panels
            m.put(Theme.key_chat_outBubble, outBubble);
            m.put(Theme.key_chat_outBubbleSelected, ColorUtils.blendARGB(outBubble, primary, 0.18f));
            m.put(Theme.key_chat_outBubbleGradient1, 0);
            m.put(Theme.key_chat_outBubbleGradient2, 0);
            m.put(Theme.key_chat_outBubbleGradient3, 0);
            m.put(Theme.key_chat_outBubbleShadow, 0);
            m.put(Theme.key_chat_inBubbleShadow, 0);
            m.put(Theme.key_chat_messageTextOut, onOutBubble);
            int outMeta = ColorUtils.setAlphaComponent(onOutBubble, 200);
            m.put(Theme.key_chat_outTimeText, outMeta);
            m.put(Theme.key_chat_outSentCheck, outMeta);
            m.put(Theme.key_chat_outSentCheckRead, outMeta);
            int outLink = ColorUtils.calculateLuminance(outBubble) > 0.42
                    ? ColorUtils.blendARGB(primary, 0xFF000000, 0.22f)
                    : ColorUtils.blendARGB(primary, 0xFFFFFFFF, 0.40f);
            m.put(Theme.key_chat_outReplyLine, outLink);
            m.put(Theme.key_chat_outReplyNameText, outLink);
            m.put(Theme.key_chat_messageLinkOut, outLink);
            m.put(Theme.key_chat_outReplyMessageText, ColorUtils.setAlphaComponent(onOutBubble, 215));

            m.put(Theme.key_chat_inBubble, inBubble);
            m.put(Theme.key_chat_inBubbleSelected, ColorUtils.blendARGB(inBubble, primary, 0.14f));
            m.put(Theme.key_chat_messageTextIn, onSurface);
            m.put(Theme.key_chat_inTimeText, ColorUtils.setAlphaComponent(onSurface, 165));
            m.put(Theme.key_chat_inReplyLine, primaryReadable);
            m.put(Theme.key_chat_inReplyNameText, primaryReadable);
            m.put(Theme.key_chat_messageLinkIn, primaryReadable);
            m.put(Theme.key_chat_inReplyMessageText, ColorUtils.setAlphaComponent(onSurface, 200));

            m.put(Theme.key_chat_messagePanelBackground, inputPanelBg);
            m.put(Theme.key_chat_messagePanelText, onSurface);
            m.put(Theme.key_chat_messagePanelHint, ColorUtils.setAlphaComponent(onSurface, 140));
            m.put(Theme.key_chat_messagePanelIcons, ColorUtils.setAlphaComponent(onSurface, 185));
            m.put(Theme.key_chat_messagePanelSend, sendAcc);
            m.put(Theme.key_chat_messagePanelVoiceBackground, sendAcc);
            m.put(Theme.key_chat_messagePanelVoicePressed, onSend);

            m.put(Theme.key_chat_topPanelBackground, topPanelBg);
            m.put(Theme.key_chat_topPanelTitle, onSurface);
            m.put(Theme.key_chat_topPanelMessage, primaryReadable);
            m.put(Theme.key_chat_topPanelLine, primaryReadable);

            int srvBg = isDark
                    ? ColorUtils.blendARGB(0xE01A1A23, primary, 0.12f)
                    : ColorUtils.blendARGB(0xE0E9E7F2, primary, 0.10f);
            m.put(Theme.key_chat_serviceBackground, srvBg);
            m.put(Theme.key_chat_serviceBackgroundSelected, srvBg);
            m.put(Theme.key_chat_serviceText, onSurface);

            m.put(Theme.key_chat_wallpaper, chatSurface);
            m.put(Theme.key_chat_wallpaper_gradient_to1, chatSurface);
            m.put(Theme.key_chat_wallpaper_gradient_to2, 0);
            m.put(Theme.key_chat_wallpaper_gradient_to3, 0);
        }
    }

    private static volatile Palette cachedLightPalette;
    private static volatile Palette cachedDarkPalette;
    private static volatile int cachedLightEpoch = Integer.MIN_VALUE;
    private static volatile int cachedDarkEpoch = Integer.MIN_VALUE;
    private static volatile int manualEpochBump = 0;

    public static void invalidatePaletteCache() {
        manualEpochBump++;
        cachedLightEpoch = Integer.MIN_VALUE;
        cachedDarkEpoch = Integer.MIN_VALUE;
    }

    public static Palette palette(boolean isDark) {
        int epoch = (TelegyouTheme.version * 997)
                + (TelegyouDesignSwitch.version * 31)
                + (TelegyouColors.version * 7)
                + manualEpochBump;
        if (isDark) {
            Palette p = cachedDarkPalette;
            if (p != null && cachedDarkEpoch == epoch) {
                return p;
            }
            p = new Palette(
                    true,
                    TelegyouTheme.accent(),
                    TelegyouTheme.bgColor(),
                    TelegyouTheme.accentAuto(),
                    TelegyouColors.get(TelegyouColors.OUT),
                    TelegyouColors.get(TelegyouColors.IN),
                    TelegyouColors.get(TelegyouColors.SEND),
                    TelegyouColors.get(TelegyouColors.CHAT_BG));
            cachedDarkPalette = p;
            cachedDarkEpoch = epoch;
            return p;
        } else {
            Palette p = cachedLightPalette;
            if (p != null && cachedLightEpoch == epoch) {
                return p;
            }
            p = new Palette(
                    false,
                    TelegyouTheme.accent(),
                    TelegyouTheme.bgColor(),
                    TelegyouTheme.accentAuto(),
                    TelegyouColors.get(TelegyouColors.OUT),
                    TelegyouColors.get(TelegyouColors.IN),
                    TelegyouColors.get(TelegyouColors.SEND),
                    TelegyouColors.get(TelegyouColors.CHAT_BG));
            cachedLightPalette = p;
            cachedLightEpoch = epoch;
            return p;
        }
    }

    public static Palette palette() {
        return palette(dark());
    }

    // ---- поле ввода и кнопки ----

    public static int inputAccent() {
        int custom = TelegyouColors.get(TelegyouColors.SEND);
        if (custom != 0) {
            return custom;
        }
        return design() ? palette().primary : Theme.getColor(Theme.key_chat_messagePanelSend);
    }

    public static int inputOnAccent() {
        int custom = TelegyouColors.get(TelegyouColors.SEND);
        if (custom != 0) {
            return ColorUtils.calculateLuminance(custom) > 0.45 ? 0xFF111111 : 0xFFFFFFFF;
        }
        return design() ? palette().onPrimary : Color.WHITE;
    }

    public static int inputPanelBg(boolean isDark) {
        return palette(isDark).inputPanelBg;
    }

    public static int inputPanelStroke(boolean isDark) {
        return palette(isDark).inputPanelStroke;
    }

    public static int topPanelBg(boolean isDark) {
        return palette(isDark).topPanelBg;
    }

    public static int topPanelStroke(boolean isDark) {
        return palette(isDark).topPanelStroke;
    }

    // ---- чаты: пузыри сообщений (Material 3) ----

    public static int outBubble() {
        int custom = TelegyouColors.get(TelegyouColors.OUT);
        if (custom != 0) {
            return custom;
        }
        if (!design()) {
            return Theme.getColor(Theme.key_chat_outBubble);
        }
        return palette().outBubble;
    }

    public static int inBubble() {
        int custom = TelegyouColors.get(TelegyouColors.IN);
        if (custom != 0) {
            return custom;
        }
        if (!design()) {
            return Theme.getColor(Theme.key_chat_inBubble);
        }
        return palette().inBubble;
    }

    public static int outBubbleShadow() {
        if (!design()) {
            return Theme.getColor(Theme.key_chat_outBubbleShadow);
        }
        return 0;
    }

    public static int inBubbleShadow() {
        if (!design()) {
            return Theme.getColor(Theme.key_chat_inBubbleShadow);
        }
        return 0;
    }

    public static int bubbleRadiusDp() {
        return design() ? Math.max(22, SharedConfig.bubbleRadius) : SharedConfig.bubbleRadius;
    }

    public static float bubbleRadius(float sizeDp) {
        return Math.max(AndroidUtilities.dp(22), sizeDp * 0.5f);
    }

    // ---- цвета ролей Material 3 для всего приложения и чатов ----

    public static int m3Accent(boolean isDark) {
        return palette(isDark).primary;
    }

    public static int onM3Accent(boolean isDark) {
        return palette(isDark).onPrimary;
    }

    public static int onSurface(boolean isDark) {
        return palette(isDark).onSurface;
    }

    public static int onSurfaceVariant(boolean isDark) {
        return palette(isDark).onSurfaceVariant;
    }

    public static int chatSurface(boolean isDark) {
        return palette(isDark).chatSurface;
    }

    public static int surface(boolean isDark) {
        return palette(isDark).surface;
    }

    public static int surface() {
        return palette().surface;
    }

    public static int surfaceContainerLow(boolean isDark) {
        return palette(isDark).surfaceContainerLow;
    }

    public static int surfaceContainerLow() {
        return palette().surfaceContainerLow;
    }

    public static int surfaceContainer(boolean isDark) {
        return palette(isDark).surfaceContainer;
    }

    public static int surfaceContainer() {
        return palette().surfaceContainer;
    }

    public static int surfaceContainerHigh(boolean isDark) {
        return palette(isDark).surfaceContainerHigh;
    }

    public static int surfaceContainerHigh() {
        return palette().surfaceContainerHigh;
    }

    public static int surfaceContainerHighest(boolean isDark) {
        return palette(isDark).surfaceContainerHighest;
    }

    public static int primaryContainer(boolean isDark) {
        return palette(isDark).primaryContainer;
    }

    public static int primaryContainer() {
        return palette().primaryContainer;
    }

    public static int secondaryContainer(boolean isDark) {
        return palette(isDark).secondaryContainer;
    }

    public static int secondaryContainer() {
        return palette().secondaryContainer;
    }

    public static int onSecondaryContainer(boolean isDark) {
        return palette(isDark).onSecondaryContainer;
    }

    public static int buttonGroupSelected(boolean isDark) {
        return palette(isDark).buttonGroupSelected;
    }

    public static int onButtonGroupSelected(boolean isDark) {
        return palette(isDark).onButtonGroupSelected;
    }

    public static int outlineVariant(boolean isDark) {
        return palette(isDark).outlineVariant;
    }

    public static int outlineVariant() {
        return palette().outlineVariant;
    }

    public static int colorForKey(int key, int base) {
        return base;
    }

    private static volatile SparseBooleanArray overrideKeySet;

    private static boolean isOverrideKey(int key) {
        SparseBooleanArray k = overrideKeySet;
        if (k == null) {
            k = new SparseBooleanArray();
            for (int x : overrideKeys()) {
                k.put(x, true);
            }
            overrideKeySet = k;
        }
        return k.get(key, false);
    }

    private static int[] overrideKeys() {
        return new int[]{
            Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundGray, Theme.key_windowBackgroundGrayShadow,
            Theme.key_graySection, Theme.key_graySectionText,
            Theme.key_actionBarDefault, Theme.key_actionBarDefaultTitle, Theme.key_actionBarDefaultSubtitle,
            Theme.key_actionBarDefaultIcon, Theme.key_actionBarDefaultSearch, Theme.key_actionBarDefaultSearchPlaceholder,
            Theme.key_actionBarDefaultSubmenuBackground, Theme.key_actionBarDefaultSubmenuItem,
            Theme.key_actionBarDefaultSubmenuItemIcon, Theme.key_actionBarDefaultSubmenuSeparator,
            Theme.key_actionBarActionModeDefault, Theme.key_actionBarActionModeDefaultTop, Theme.key_actionBarActionModeDefaultIcon,
            Theme.key_actionBarTabActiveText, Theme.key_actionBarTabUnactiveText, Theme.key_actionBarTabLine, Theme.key_actionBarTabSelector,
            Theme.key_dialogBackground, Theme.key_dialogBackgroundGray, Theme.key_dialogTextBlack, Theme.key_dialogTextGray2,
            Theme.key_dialogTextBlue, Theme.key_dialogTextBlue2, Theme.key_dialogButton, Theme.key_dialogIcon,
            Theme.key_windowBackgroundWhiteBlackText, Theme.key_windowBackgroundWhiteGrayText, Theme.key_windowBackgroundWhiteGrayText2,
            Theme.key_windowBackgroundWhiteHintText, Theme.key_windowBackgroundWhiteInputField, Theme.key_windowBackgroundWhiteInputFieldActivated,
            Theme.key_windowBackgroundWhiteGrayIcon, Theme.key_windowBackgroundWhiteValueText,
            Theme.key_windowBackgroundWhiteBlueText, Theme.key_windowBackgroundWhiteBlueText4, Theme.key_windowBackgroundWhiteBlueHeader,
            Theme.key_chats_name, Theme.key_chats_nameArchived, Theme.key_chats_message, Theme.key_chats_message_threeLines,
            Theme.key_chats_messageArchived, Theme.key_chats_date, Theme.key_chats_sentCheck, Theme.key_chats_sentReadCheck,
            Theme.key_chats_unreadCounter, Theme.key_chats_unreadCounterText, Theme.key_chats_unreadCounterMuted,
            Theme.key_chats_tabUnreadActiveBackground, Theme.key_chats_tabUnreadUnactiveBackground,
            Theme.key_chats_actionBackground, Theme.key_chats_actionPressedBackground, Theme.key_chats_actionIcon,
            Theme.key_chats_menuBackground, Theme.key_chats_menuItemText, Theme.key_chats_menuItemIcon,
            Theme.key_featuredStickers_addButton, Theme.key_featuredStickers_addButton2, Theme.key_featuredStickers_addButtonPressed, Theme.key_featuredStickers_buttonText,
            Theme.key_telegram_color, Theme.key_player_progress, Theme.key_player_progressBackground,
            Theme.key_glass_tabSelected, Theme.key_glass_tabSelectedText, Theme.key_glass_tabUnselected,
            Theme.key_switchTrack, Theme.key_switch2Track, Theme.key_switchTrackChecked, Theme.key_switch2TrackChecked,
            Theme.key_checkbox, Theme.key_checkboxCheck,
            Theme.key_checkboxSquareBackground, Theme.key_checkboxSquareCheck, Theme.key_checkboxSquareUnchecked,
            Theme.key_dialogCheckboxSquareBackground, Theme.key_dialogCheckboxSquareCheck, Theme.key_dialogCheckboxSquareUnchecked,
            Theme.key_radioBackground, Theme.key_dialogRadioBackground, Theme.key_radioBackgroundChecked, Theme.key_dialogRadioBackgroundChecked,
            Theme.key_divider, Theme.key_listSelector, Theme.key_settings_listSelector,
            Theme.key_undo_background, Theme.key_undo_infoColor, Theme.key_undo_cancelColor,
            Theme.key_chat_outBubble, Theme.key_chat_outBubbleSelected,
            Theme.key_chat_outBubbleGradient1, Theme.key_chat_outBubbleGradient2, Theme.key_chat_outBubbleGradient3,
            Theme.key_chat_outBubbleShadow, Theme.key_chat_inBubbleShadow,
            Theme.key_chat_messageTextOut, Theme.key_chat_outTimeText, Theme.key_chat_outSentCheck, Theme.key_chat_outSentCheckRead,
            Theme.key_chat_outReplyLine, Theme.key_chat_outReplyNameText, Theme.key_chat_outReplyMessageText, Theme.key_chat_messageLinkOut,
            Theme.key_chat_inBubble, Theme.key_chat_inBubbleSelected,
            Theme.key_chat_messageTextIn, Theme.key_chat_inTimeText,
            Theme.key_chat_inReplyLine, Theme.key_chat_inReplyNameText, Theme.key_chat_inReplyMessageText, Theme.key_chat_messageLinkIn,
            Theme.key_chat_messagePanelBackground, Theme.key_chat_messagePanelText, Theme.key_chat_messagePanelHint, Theme.key_chat_messagePanelIcons,
            Theme.key_chat_messagePanelSend, Theme.key_chat_messagePanelVoiceBackground, Theme.key_chat_messagePanelVoicePressed,
            Theme.key_chat_topPanelBackground, Theme.key_chat_topPanelTitle, Theme.key_chat_topPanelMessage, Theme.key_chat_topPanelLine,
            Theme.key_chat_serviceBackground, Theme.key_chat_serviceBackgroundSelected, Theme.key_chat_serviceText,
            Theme.key_chat_wallpaper, Theme.key_chat_wallpaper_gradient_to1, Theme.key_chat_wallpaper_gradient_to2, Theme.key_chat_wallpaper_gradient_to3
        };
    }

    /** O(1) lookup from cached tonal palette. Safe inside Theme.getColor. */
    public static Integer overrideThemeColor(int key, boolean isDark) {
        if (!isOverrideKey(key) || !design()) {
            return null;
        }
        SparseIntArray map = palette(isDark).themeColors;
        int idx = map.indexOfKey(key);
        return idx >= 0 ? map.valueAt(idx) : null;
    }

    public static void applyThemeColors(SparseIntArray colors) {
        if (!design() || colors == null) {
            return;
        }
        invalidatePaletteCache();
        boolean isDark = ColorUtils.calculateLuminance(colors.get(Theme.key_windowBackgroundWhite, 0xFF121216)) < 0.35;
        SparseIntArray map = palette(isDark).themeColors;
        int size = map.size();
        for (int i = 0; i < size; i++) {
            int k = map.keyAt(i);
            int v = map.valueAt(i);
            if (v == 0) {
                colors.delete(k);
            } else {
                colors.put(k, v);
            }
        }
    }

    // ---- фон чата и шапка ----

    public static void styleChatBackground(ViewGroup view) {
        if (view == null || !design()) {
            return;
        }
        try {
            view.setBackgroundColor(palette().chatSurface);
        } catch (Throwable ignored) {
        }
    }

    public static void styleChatHeader(ViewGroup bar) {
        if (bar == null || !design()) {
            return;
        }
        try {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(palette().topPanelBg);
            bar.setBackground(gd);
        } catch (Throwable ignored) {
        }
    }

    public static void styleHeader(ViewGroup bar) {
        if (bar == null || !design()) {
            return;
        }
        try {
            Drawable bg = bar.getBackground();
            if (bg instanceof GradientDrawable) {
                ((GradientDrawable) bg).setCornerRadii(
                        new float[]{TabsBg.squareRadius(bar.getMeasuredHeight()), TabsBg.squareRadius(bar.getMeasuredHeight()), 0, 0, 0, 0, 0, 0});
            }
        } catch (Throwable ignored) {
        }
    }

    // =========================================================================
    // Zero-Allocation M3 Expressive Grouped Cards (Figma 55:11 / 55:187: 20dp outer, 4dp inner, 2dp gap)
    // =========================================================================

    private static final int TAG = 0x7e1e9001;
    private static final int TAG_CARD_KIND = 0x7e1e9003;

    public static void attachDialogs(RecyclerView list) {
        if (list == null || list.getTag(TAG) != null) {
            return;
        }
        list.setTag(TAG, Boolean.TRUE);
        list.addItemDecoration(new Cards());
    }

    private static final float SIDE = 12f, GAP = 1.0f, RADIUS = 20f, INNER = 4f;
    private static final int POS_SINGLE = 0, POS_TOP = 1, POS_MID = 2, POS_BOTTOM = 3;

    private static final ViewOutlineProvider[] OUTLINES = new ViewOutlineProvider[4];

    static {
        for (int i = 0; i < 4; i++) {
            final int pos = i;
            OUTLINES[i] = new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    int g = Math.max(1, AndroidUtilities.dp(GAP));
                    int R = AndroidUtilities.dp(RADIUS);
                    int w = view.getWidth(), h = view.getHeight();
                    outline.setAlpha(0f);
                    if (pos == POS_TOP) {
                        outline.setRoundRect(0, g, w, h + R, R);
                    } else if (pos == POS_BOTTOM) {
                        outline.setRoundRect(0, -R, w, h - g, R);
                    } else if (pos == POS_MID) {
                        outline.setRoundRect(0, g, w, h - g, AndroidUtilities.dp(INNER));
                    } else {
                        outline.setRoundRect(0, g, w, h - g, R);
                    }
                }
            };
        }
    }

    private static boolean dark() {
        try {
            return Theme.isCurrentThemeDark();
        } catch (Throwable t) {
            return false;
        }
    }

    public static int rowColor(DialogCell cell, int fallback) {
        ViewOutlineProvider p = cell.getOutlineProvider();
        for (ViewOutlineProvider o : OUTLINES) {
            if (p == o) {
                Palette pal = palette();
                boolean unread = cell.getHasUnread() && !cell.getIsMuted();
                return unread ? pal.cardUnread : cell.getIsPinned() ? pal.cardPinned : pal.card;
            }
        }
        return fallback;
    }

    public static int cardColor() {
        return palette().card;
    }

    public static int unreadColor() {
        return palette().cardUnread;
    }

    public static int pinnedColor() {
        return palette().cardPinned;
    }

    /** Zero-allocation insertion sort by visual Y position. */
    private static void sortViewsByY(View[] arr, int count) {
        for (int i = 1; i < count; i++) {
            View key = arr[i];
            float ky = key.getTop() + key.getTranslationY();
            int j = i - 1;
            while (j >= 0 && (arr[j].getTop() + arr[j].getTranslationY()) > ky) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    private static class Cards extends RecyclerView.ItemDecoration {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();
        private final float[] radii = new float[8];
        private View[] scratch = new View[32];
        private Boolean lastOn;

        @Override
        public void getItemOffsets(Rect out, View view, RecyclerView parent, RecyclerView.State state) {
            boolean on = cards() && view instanceof DialogCell;
            if (on) {
                int s = AndroidUtilities.dp(SIDE);
                out.set(s, 0, s, 0);
            } else {
                out.set(0, 0, 0, 0);
                setClip(view, -1);
            }
        }

        private void setClip(View v, int pos) {
            if (pos >= 0) {
                if (v.getOutlineProvider() != OUTLINES[pos]) {
                    v.setOutlineProvider(OUTLINES[pos]);
                    v.setClipToOutline(true);
                }
            } else {
                ViewOutlineProvider cur = v.getOutlineProvider();
                for (ViewOutlineProvider o : OUTLINES) {
                    if (cur == o) {
                        v.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
                        v.setClipToOutline(false);
                        break;
                    }
                }
            }
        }

        private static boolean card(View v) {
            return v instanceof DialogCell && v.getVisibility() == View.VISIBLE;
        }

        @Override
        public void onDraw(Canvas c, final RecyclerView parent, RecyclerView.State state) {
            boolean on = cards();
            if (lastOn != null && lastOn != on) {
                parent.post(parent::invalidateItemDecorations);
            }
            lastOn = on;
            int n = parent.getChildCount();
            if (!on) {
                for (int i = 0; i < n; i++) {
                    setClip(parent.getChildAt(i), -1);
                }
                return;
            }
            if (n == 0) {
                return;
            }
            if (scratch.length < n) {
                scratch = new View[Math.max(n, scratch.length * 2)];
            }
            for (int i = 0; i < n; i++) {
                scratch[i] = parent.getChildAt(i);
            }
            sortViewsByY(scratch, n);
            DialogCardsHelper.draw(c, parent, scratch, n, paint, bar, rect, path, radii, this);
        }
    }

    // =========================================================================
    // Bottom Navigation Panel & Chat Folders — Figma Connected Button Groups (3005:277 / 18:362)
    // =========================================================================

    private static volatile int tabsStyleVer = Integer.MIN_VALUE;
    private static volatile int tabsStyleCached = 0;

    public static int tabsStyle() {
        int v = TelegyouDesignSwitch.version;
        if (tabsStyleVer != v) {
            try {
                tabsStyleCached = prefs().getInt("tabs_style", 0);
                tabsStyleVer = v;
            } catch (Throwable t) {
                return 0;
            }
        }
        return tabsStyleCached;
    }

    public static void setTabsStyle(int style) {
        int clamped = Math.max(0, Math.min(2, style));
        tabsStyleCached = clamped;
        try {
            prefs().edit().putInt("tabs_style", clamped).apply();
        } catch (Throwable ignored) {
        }
        TelegyouDesignSwitch.version++;
        tabsStyleVer = TelegyouDesignSwitch.version;
    }

    public static boolean useConnectedTabs() {
        return design() && tabsStyle() != 2;
    }

    /** Fast non-allocating current locale identity check for per-frame applyColors() guard. */
    public static String currentLangKey() {
        try {
            LocaleController.LocaleInfo info = LocaleController.getInstance().getCurrentLocaleInfo();
            if (info != null && info.shortName != null) {
                return info.shortName;
            }
        } catch (Throwable ignored) {
        }
        return Locale.getDefault().getLanguage();
    }

    /** Guarantees proper localized labels on MainTabs bottom navigation bar (Russian, Ukrainian, English, etc.). */
    public static CharSequence resolveTabTitle(int stringRes, CharSequence current) {
        String rawLang = currentLangKey();
        String lang = rawLang != null ? rawLang.toLowerCase(Locale.ROOT) : "";
        boolean isRu = lang.startsWith("ru") || lang.startsWith("be") || lang.startsWith("kk");
        boolean isUk = lang.startsWith("uk");
        String cur = current != null ? current.toString().trim() : "";
        if (stringRes == R.string.MainTabsChats || "Chats".equalsIgnoreCase(cur)) {
            if (isUk) return "Чати";
            if (isRu) return "Чаты";
        } else if (stringRes == R.string.MainTabsContacts || "Contacts".equalsIgnoreCase(cur)) {
            if (isUk) return "Контакти";
            if (isRu) return "Контакты";
        } else if (stringRes == R.string.MainTabsCalls || "Calls".equalsIgnoreCase(cur)) {
            if (isUk) return "Дзвінки";
            if (isRu) return "Звонки";
        } else if (stringRes == R.string.MainTabsProfile || "Profile".equalsIgnoreCase(cur)) {
            if (isUk) return "Профіль";
            if (isRu) return "Профиль";
        } else if (stringRes == R.string.Settings || stringRes == R.string.MainTabsSettings || "Settings".equalsIgnoreCase(cur)) {
            if (isUk) return "Налаштування";
            if (isRu) return "Настройки";
        } else if (stringRes == R.string.NewsTitle || "News".equalsIgnoreCase(cur)) {
            if (isUk) return "Новини";
            if (isRu) return "Новости";
        }
        return TextUtils.isEmpty(cur) ? current : cur;
    }

    public static void styleTabs(final ViewGroup tabs, Drawable original, int marginDp) {
        if (tabs == null) return;
        if (!design() || tabsStyle() == 2) {
            tabs.setBackground(original);
            return;
        }
        tabs.setBackground(new TabsBg(tabs, AndroidUtilities.dp(marginDp), tabsStyle()));
    }

    private static class TabsBg extends Drawable {
        private final ViewGroup host;
        private final int margin;
        private final int style;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();

        TabsBg(ViewGroup host, int margin, int style) {
            this.host = host;
            this.margin = margin;
            this.style = style;
        }

        public static float squareRadius(float heightDp) {
            return Math.max(AndroidUtilities.dp(10), heightDp * 0.42f);
        }

        @Override
        public void draw(Canvas c) {
            if (!useConnectedTabs()) {
                return;
            }
            // telegyou:panel — Connected Button Groups draw individual connected segments in drawConnectedMainTabs.
            // In style == 1 ("Карточки"), draw a subtle floating M3 tonal dock tray around the connected group.
            if (style == 1) {
                Rect b = getBounds();
                r.set(b.left + margin - AndroidUtilities.dp(3),
                        b.top + margin - AndroidUtilities.dp(3),
                        b.right - margin + AndroidUtilities.dp(3),
                        b.bottom - margin + AndroidUtilities.dp(3));
                float rad = AndroidUtilities.dp(24);
                p.setColor(ColorUtils.setAlphaComponent(surfaceContainer(dark()), 242));
                c.drawRoundRect(r, rad, rad, p);
            }
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter cf) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static final View[] TAB_SCRATCH = new View[12];
    private static final Paint BG_GROUP_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BG_SHADOW_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF BG_GROUP_RECT = new RectF();
    private static final Path BG_GROUP_PATH = new Path();
    private static final float[] BG_GROUP_RADII = new float[8];

    /**
     * Draws Figma M3 Expressive Connected Button Group segments for MainTabsLayout.
     * - 2dp gap between connected segments
     * - corner/full outer ends on first & last visible tab, 8dp inner corners
     * - Active tab morphs all 4 corners to corner/full pill & blends fill secondaryContainer -> buttonGroupSelected
     * - Supports live swipe gesture & long-press drag morphing across segments!
     */
    public static boolean drawConnectedMainTabs(Canvas canvas, ViewGroup host, boolean customDrag, float dragCenterX) {
        if (!useConnectedTabs() || canvas == null || host == null) {
            return false;
        }
        int count = 0;
        for (int i = 0, n = host.getChildCount(); i < n && count < TAB_SCRATCH.length; i++) {
            View ch = host.getChildAt(i);
            if (ch != null && ch.getVisibility() == View.VISIBLE && ch.getAlpha() > 0.02f && ch.getWidth() > 0) {
                TAB_SCRATCH[count++] = ch;
            }
        }
        if (count == 0) {
            return true;
        }
        // Sort left-to-right by visual X
        for (int i = 1; i < count; i++) {
            View key = TAB_SCRATCH[i];
            float kx = key.getX();
            int j = i - 1;
            while (j >= 0 && TAB_SCRATCH[j].getX() > kx) {
                TAB_SCRATCH[j + 1] = TAB_SCRATCH[j];
                j--;
            }
            TAB_SCRATCH[j + 1] = key;
        }

        Palette pal = palette();
        int style = tabsStyle();
        float halfGap = AndroidUtilities.dp(1.1f); // 2.2dp gap between connected segments
        float innerCorner = AndroidUtilities.dp(style == 1 ? 6f : 8f);
        float top = host.getPaddingTop();
        float bottom = host.getHeight() - host.getPaddingBottom();
        float segH = bottom - top;
        if (segH <= AndroidUtilities.dp(16)) {
            top = AndroidUtilities.dp(6);
            bottom = host.getHeight() - AndroidUtilities.dp(6);
            segH = bottom - top;
        }
        float fullCorner = style == 1 ? AndroidUtilities.dp(18f) : segH / 2f;

        // Soft elevation shadow behind the whole connected group so it floats cleanly over chats
        if (style == 0) {
            View first = TAB_SCRATCH[0];
            View last = TAB_SCRATCH[count - 1];
            BG_GROUP_RECT.set(first.getX(), top + AndroidUtilities.dp(2), last.getX() + last.getWidth(), bottom + AndroidUtilities.dp(2));
            BG_SHADOW_PAINT.setStyle(Paint.Style.FILL);
            BG_SHADOW_PAINT.setColor(pal.isDark ? 0x36000000 : 0x1A000000);
            canvas.drawRoundRect(BG_GROUP_RECT, fullCorner, fullCorner, BG_SHADOW_PAINT);
        }

        BG_GROUP_PAINT.setStyle(Paint.Style.FILL);
        for (int i = 0; i < count; i++) {
            View ch = TAB_SCRATCH[i];
            TAB_SCRATCH[i] = null;
            float visW = ch.getWidth();
            float sel = 0f;
            if (ch instanceof org.telegram.ui.Components.glass.GlassTabView) {
                org.telegram.ui.Components.glass.GlassTabView gtv = (org.telegram.ui.Components.glass.GlassTabView) ch;
                visW = gtv.telegyouVisualWidth(visW);
                sel = gtv.telegyouSelectedFactor();
            }
            float left = ch.getX() + (i == 0 ? 0f : halfGap);
            float right = ch.getX() + visW - (i == count - 1 ? 0f : halfGap);
            if (right <= left + AndroidUtilities.dp(4)) {
                continue;
            }
            if (customDrag) {
                float cx = (left + right) * 0.5f;
                float span = Math.max(AndroidUtilities.dp(48), visW);
                float d = Math.abs(dragCenterX - cx) / span;
                sel = Math.max(0f, Math.min(1f, 1f - d));
            }
            sel = Math.max(0f, Math.min(1f, sel));

            // Spring width expansion on active segment (+2.5dp visual breath inside gap) and press squish
            boolean isPressed = ch.isPressed();
            float pressSquish = isPressed ? AndroidUtilities.dp(1.2f) : 0f;
            float segTop = top + pressSquish * 0.5f;
            float segBot = bottom - pressSquish * 0.5f;

            float baseLeftR = (i == 0) ? fullCorner : innerCorner;
            float baseRightR = (i == count - 1) ? fullCorner : innerCorner;
            float activeTargetR = isPressed ? Math.max(innerCorner, fullCorner * 0.72f) : fullCorner;
            float tl = AndroidUtilities.lerp(baseLeftR, activeTargetR, sel);
            float tr = AndroidUtilities.lerp(baseRightR, activeTargetR, sel);

            BG_GROUP_RADII[0] = BG_GROUP_RADII[1] = tl;
            BG_GROUP_RADII[2] = BG_GROUP_RADII[3] = tr;
            BG_GROUP_RADII[4] = BG_GROUP_RADII[5] = tr;
            BG_GROUP_RADII[6] = BG_GROUP_RADII[7] = tl;

            BG_GROUP_RECT.set(left, segTop, right, segBot);
            BG_GROUP_PATH.rewind();
            BG_GROUP_PATH.addRoundRect(BG_GROUP_RECT, BG_GROUP_RADII, Path.Direction.CW);

            int fill = ColorUtils.blendARGB(pal.secondaryContainer, pal.buttonGroupSelected, sel);
            if (isPressed) {
                fill = ColorUtils.blendARGB(fill, pal.primary, 0.14f);
            }
            BG_GROUP_PAINT.setColor(fill);
            BG_GROUP_PAINT.setAlpha(Math.round(255 * ch.getAlpha()));
            canvas.drawPath(BG_GROUP_PATH, BG_GROUP_PAINT);
        }
        return true;
    }

    public static int tabContentColor(float selectedFactor) {
        Palette pal = palette();
        float f = Math.max(0f, Math.min(1f, selectedFactor));
        return ColorUtils.blendARGB(pal.onSecondaryContainer, pal.onButtonGroupSelected, f);
    }

    // ---- папки (FilterTabsView) как Connected Button Group ----

    public static void styleFolders(ViewGroup folders) {
        if (folders == null || !design()) {
            return;
        }
        folders.setBackground(null);
    }

    /**
     * Kept with exact (Canvas, ViewGroup, float indicatorX, float indicatorW, float addW, int padPx)
     * signature for regression compatibility. Since Connected Button Group folder segments are now drawn
     * BEHIND folder text in drawConnectedFolderBar (before super.drawChild), this returns true in M3 mode
     * so FilterTabsView.drawSelector does not paint an old translucent pill over the text.
     */
    public static boolean drawFolderChips(Canvas canvas, android.view.ViewGroup listView, float indicatorX, float indicatorW, float addW, int padPx) {
        if (!design() || canvas == null || listView == null) {
            return false;
        }
        return true;
    }

    /**
     * Computes selection factor [0..1] for folder at adapterPos during idle, tap animation, or pager swipe.
     */
    public static float folderSelectionFactor(int adapterPos, int tabsCount, int currentPos, int prevPos, int manualPos, float animProgress, boolean animating) {
        if (adapterPos < 0 || adapterPos >= tabsCount) {
            return 0f;
        }
        float p = Math.max(0f, Math.min(1f, animProgress));
        if (animating) {
            if (prevPos == currentPos) {
                return adapterPos == currentPos ? 1f : 0f;
            }
            if (adapterPos == currentPos) return p;
            if (adapterPos == prevPos) return 1f - p;
            return 0f;
        }
        if (manualPos != -1 && manualPos != currentPos) {
            if (adapterPos == manualPos) return p;
            if (adapterPos == currentPos) return 1f - p;
            return 0f;
        }
        return adapterPos == currentPos ? 1f : 0f;
    }

    public static int folderTextColor(float selFactor) {
        Palette pal = palette();
        return ColorUtils.blendARGB(pal.onSecondaryContainer, pal.onButtonGroupSelected, Math.max(0f, Math.min(1f, selFactor)));
    }

    public static int folderCounterBgColor(float selFactor) {
        Palette pal = palette();
        return ColorUtils.blendARGB(pal.primary, pal.onButtonGroupSelected, Math.max(0f, Math.min(1f, selFactor)));
    }

    public static int folderCounterTextColor(float selFactor) {
        Palette pal = palette();
        return ColorUtils.blendARGB(pal.onPrimary, pal.buttonGroupSelected, Math.max(0f, Math.min(1f, selFactor)));
    }

    /**
     * Draws Connected Button Group segments BEHIND FilterTabsView children (including the '+' AddFolderView).
     * Exact same M3 Expressive language as the bottom navigation bar:
     * 2dp gap, outer corner/full on item 0 and item totalCount-1, 8dp inner corners,
     * active folder morphs all 4 corners to corner/full pill!
     */
    public static boolean drawConnectedFolderBar(Canvas canvas, RecyclerView listView, int totalCount, int tabsCount,
                                                 int currentPos, int prevPos, int manualPos, float animProgress, boolean animating) {
        if (!design() || canvas == null || listView == null || totalCount <= 0) {
            return false;
        }
        Palette pal = palette();
        float cy = listView.getTop() + listView.getMeasuredHeight() / 2f;
        float halfH = AndroidUtilities.dp(16.5f); // 33dp tall connected button group inside 36dp strip
        float fullR = halfH;
        float innerR = AndroidUtilities.dp(8f);
        float halfGap = AndroidUtilities.dp(1.05f); // ~2.1dp gap between connected segments

        canvas.save();
        canvas.translate(listView.getTranslationX(), 0);
        canvas.scale(listView.getScaleX(), 1f, listView.getPivotX() + listView.getX(), listView.getPivotY());

        BG_GROUP_PAINT.setStyle(Paint.Style.FILL);
        int childCount = listView.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View ch = listView.getChildAt(i);
            if (ch == null || ch.getVisibility() != View.VISIBLE || ch.getMeasuredWidth() <= AndroidUtilities.dp(6)) {
                continue;
            }
            int pos = listView.getChildAdapterPosition(ch);
            if (pos == RecyclerView.NO_POSITION) {
                pos = i;
            }
            boolean isAddBtn = pos >= tabsCount;
            float sel = isAddBtn ? 0f : folderSelectionFactor(pos, tabsCount, currentPos, prevPos, manualPos, animProgress, animating);
            boolean pressed = ch.isPressed();

            float l = listView.getX() + ch.getX() + (pos == 0 ? 0f : halfGap);
            float r = listView.getX() + ch.getX() + ch.getMeasuredWidth() - (pos == totalCount - 1 ? 0f : halfGap);
            if (r <= l + AndroidUtilities.dp(4)) {
                continue;
            }

            float baseLeftR = (pos == 0) ? fullR : innerR;
            float baseRightR = (pos == totalCount - 1) ? fullR : innerR;
            float activeTargetR = pressed ? Math.max(innerR, fullR * 0.72f) : fullR;
            float tl = AndroidUtilities.lerp(baseLeftR, activeTargetR, sel);
            float tr = AndroidUtilities.lerp(baseRightR, activeTargetR, sel);

            BG_GROUP_RADII[0] = BG_GROUP_RADII[1] = tl;
            BG_GROUP_RADII[2] = BG_GROUP_RADII[3] = tr;
            BG_GROUP_RADII[4] = BG_GROUP_RADII[5] = tr;
            BG_GROUP_RADII[6] = BG_GROUP_RADII[7] = tl;

            float insetY = pressed ? AndroidUtilities.dp(0.8f) : 0f;
            BG_GROUP_RECT.set(l, cy - halfH + insetY, r, cy + halfH - insetY);
            BG_GROUP_PATH.rewind();
            BG_GROUP_PATH.addRoundRect(BG_GROUP_RECT, BG_GROUP_RADII, Path.Direction.CW);

            int baseFill = isAddBtn ? pal.primaryContainer : pal.secondaryContainer;
            int fill = ColorUtils.blendARGB(baseFill, pal.buttonGroupSelected, sel);
            if (pressed) {
                fill = ColorUtils.blendARGB(fill, pal.primary, 0.16f);
            }
            BG_GROUP_PAINT.setColor(fill);
            BG_GROUP_PAINT.setAlpha(Math.round(255 * listView.getAlpha() * ch.getAlpha()));
            canvas.drawPath(BG_GROUP_PATH, BG_GROUP_PAINT);
        }
        canvas.restore();
        return true;
    }

    /** Draws the '+' icon inside FilterTabsView's trailing AddFolderView segment. */
    public static void drawAddFolderIcon(Canvas canvas, View view) {
        if (canvas == null || view == null) return;
        Path plus = svgPath(SVG_ADD);
        if (plus == null) return;
        Palette pal = palette();
        float size = AndroidUtilities.dp(20);
        float s = size / 24f;
        canvas.save();
        canvas.translate((view.getMeasuredWidth() - size) / 2f, (view.getMeasuredHeight() - size) / 2f);
        canvas.scale(s, s);
        COMP_PAINT.setStyle(Paint.Style.FILL);
        COMP_PAINT.setColor(design() ? pal.onPrimaryContainer : Theme.getColor(Theme.key_actionBarTabUnactiveText));
        canvas.drawPath(plus, COMP_PAINT);
        canvas.restore();
    }

    // =========================================================================
    // Reusable Interactive Connected Button Group Widget (for Mod Settings)
    // =========================================================================

    public interface OnSegmentSelected {
        void onSelected(int index);
    }

    public static View createConnectedButtonGroup(Context context, final String[] labels, final String[] svgIcons,
                                                   int initialIndex, final OnSegmentSelected listener) {
        return new ConnectedButtonGroupView(context, labels, svgIcons, initialIndex, listener);
    }

    public static final class ConnectedButtonGroupView extends View {
        private final String[] labels;
        private final String[] icons;
        private final OnSegmentSelected listener;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final RectF segRect = new RectF();
        private final Path segPath = new Path();
        private final float[] radii = new float[8];
        private final float[] weights;
        private final Matrix iconMatrix = new Matrix();
        private final Path iconPathTmp = new Path();
        private int selectedIndex;
        private float animatedIndex;
        private int pressedIndex = -1;
        private ValueAnimator selAnimator;

        public ConnectedButtonGroupView(Context context, String[] labels, String[] icons, int initialIndex, OnSegmentSelected listener) {
            super(context);
            this.labels = labels != null ? labels : new String[0];
            this.weights = new float[this.labels.length];
            this.icons = icons;
            this.selectedIndex = Math.max(0, Math.min(this.labels.length - 1, initialIndex));
            this.animatedIndex = this.selectedIndex;
            this.listener = listener;
            textPaint.setTextSize(AndroidUtilities.dp(14));
            textPaint.setTypeface(AndroidUtilities.bold());
            setClickable(true);
        }

        public void setSelectedIndex(int idx, boolean animate) {
            if (labels.length == 0) return;
            idx = Math.max(0, Math.min(labels.length - 1, idx));
            if (selectedIndex == idx && !animate) {
                animatedIndex = idx;
                invalidate();
                return;
            }
            selectedIndex = idx;
            if (selAnimator != null) {
                selAnimator.cancel();
            }
            if (!animate) {
                animatedIndex = idx;
                invalidate();
                return;
            }
            selAnimator = ValueAnimator.ofFloat(animatedIndex, idx);
            selAnimator.setDuration(280);
            selAnimator.setInterpolator(new OvershootInterpolator(1.1f));
            selAnimator.addUpdateListener(a -> {
                animatedIndex = (Float) a.getAnimatedValue();
                invalidate();
            });
            selAnimator.start();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = MeasureSpec.getSize(widthMeasureSpec);
            setMeasuredDimension(w, AndroidUtilities.dp(46));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (labels.length == 0 || getWidth() <= 0) return false;
            int action = event.getActionMasked();
            int idx = Math.max(0, Math.min(labels.length - 1, (int) (event.getX() / (getWidth() / (float) labels.length))));
            if (action == MotionEvent.ACTION_DOWN) {
                pressedIndex = idx;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                invalidate();
                return true;
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (idx != pressedIndex) {
                    pressedIndex = idx;
                    if (idx != selectedIndex) {
                        try {
                            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        } catch (Throwable ignored) {
                        }
                        setSelectedIndex(idx, true);
                        if (listener != null) listener.onSelected(idx);
                    }
                    invalidate();
                }
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (action == MotionEvent.ACTION_UP && idx != selectedIndex) {
                    try {
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    } catch (Throwable ignored) {
                    }
                    setSelectedIndex(idx, true);
                    if (listener != null) listener.onSelected(idx);
                }
                pressedIndex = -1;
                invalidate();
                return true;
            }
            return super.onTouchEvent(event);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int n = labels.length;
            if (n == 0) return;
            boolean m3 = design();
            Palette pal = palette();
            int w = getWidth();
            int h = getHeight();
            float gap = AndroidUtilities.dp(2.2f);
            float totalGaps = gap * (n - 1);

            // Spring width distribution: selected segment expands slightly (+14% weight)
            float totalWeight = 0f;
            for (int i = 0; i < n; i++) {
                float sel = Math.max(0f, 1f - Math.abs(i - animatedIndex));
                weights[i] = 1f + 0.14f * sel;
                totalWeight += weights[i];
            }

            float availW = w - totalGaps;
            float x = 0f;
            float fullR = h / 2f;
            float innerR = AndroidUtilities.dp(8f);

            for (int i = 0; i < n; i++) {
                float segW = availW * (weights[i] / totalWeight);
                float sel = Math.max(0f, Math.min(1f, 1f - Math.abs(i - animatedIndex)));
                boolean pressed = (i == pressedIndex);

                float baseL = (i == 0) ? fullR : innerR;
                float baseR = (i == n - 1) ? fullR : innerR;
                float activeR = pressed ? Math.max(innerR, fullR * 0.72f) : fullR;
                float tl = AndroidUtilities.lerp(baseL, activeR, sel);
                float tr = AndroidUtilities.lerp(baseR, activeR, sel);

                radii[0] = radii[1] = tl;
                radii[2] = radii[3] = tr;
                radii[4] = radii[5] = tr;
                radii[6] = radii[7] = tl;

                segRect.set(x, pressed ? AndroidUtilities.dp(1f) : 0f, x + segW, h - (pressed ? AndroidUtilities.dp(1f) : 0f));
                segPath.rewind();
                segPath.addRoundRect(segRect, radii, Path.Direction.CW);

                int unselBg = m3 ? pal.secondaryContainer : 0x24FFFFFF;
                int selBg = m3 ? pal.buttonGroupSelected : TelegyouTheme.accent();
                int unselFg = m3 ? pal.onSecondaryContainer : 0xE6FFFFFF;
                int selFg = m3 ? pal.onButtonGroupSelected : TelegyouTheme.onAccent();

                fillPaint.setStyle(Paint.Style.FILL);
                fillPaint.setColor(ColorUtils.blendARGB(unselBg, selBg, sel));
                canvas.drawPath(segPath, fillPaint);

                int fg = ColorUtils.blendARGB(unselFg, selFg, sel);
                textPaint.setColor(fg);
                String lbl = labels[i] != null ? labels[i] : "";
                float tw = textPaint.measureText(lbl);

                String iconSvg = (icons != null && i < icons.length && icons[i] != null) ? icons[i] : (sel > 0.55f ? SVG_CHECK : null);
                Path ic = iconSvg != null ? svgPath(iconSvg) : null;
                float icSize = ic != null ? AndroidUtilities.dp(17) : 0f;
                float icGap = ic != null ? AndroidUtilities.dp(5) : 0f;
                float contentW = tw + icSize + icGap;
                float startX = segRect.centerX() - contentW / 2f;

                if (ic != null) {
                    float s = icSize / 24f;
                    iconMatrix.reset();
                    iconMatrix.setScale(s, s);
                    iconMatrix.postTranslate(startX, segRect.centerY() - icSize / 2f);
                    iconPathTmp.rewind();
                    ic.transform(iconMatrix, iconPathTmp);
                    fillPaint.setColor(fg);
                    canvas.drawPath(iconPathTmp, fillPaint);
                    startX += icSize + icGap;
                }

                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float baseline = segRect.centerY() - (fm.ascent + fm.descent) / 2f;
                canvas.drawText(lbl, startX, baseline, textPaint);

                x += segW + gap;
            }
        }
    }

    // =========================================================================
    // Complete Figma M3 Expressive Slider Engine (Nodes 51:354, 51:29, 51:34, 80:406)
    // =========================================================================

    private static final Paint POPUP_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF POPUP_RECT = new RectF();
    private static final Paint COMP_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint COMP_STROKE = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final TextPaint SLIDER_TEXT = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF COMP_RECT = new RectF();
    private static final Path COMP_PATH = new Path();
    private static final float[] COMP_RADII = new float[8];

    /** Backwards-compatible 6-arg entry point. */
    public static boolean drawM3Slider(Canvas canvas, float left, float right, float centerY, float thumbCenterX, boolean pressed) {
        return drawM3SliderFull(canvas, AndroidUtilities.dp(44), left, right, centerY, thumbCenterX, pressed, false, 0f, -1f, 0, null);
    }

    /**
     * Full Figma Material 3 Expressive Slider renderer:
     * - Size S (viewHeight >= 40dp): 24dp track, 44dp handle, 8dp outer / 2dp inner corners
     * - Size XS (compact < 40dp): 16dp track, 30dp handle, 6dp outer / 2dp inner corners
     * - 4dp handle width (narrows to 2.2dp on press), 6dp gap (7dp on press)
     * - Primary active track, SecondaryContainer inactive track, Buffered sub-segment
     * - Centered / twoSided split-track support
     * - Discrete 4dp tick dots & 4dp end stop indicator dot (Figma 80:406)
     * - Floating inverseSurface value pill on press when valueLabel is supplied (Figma 51:34)
     */
    public static boolean drawM3SliderFull(Canvas canvas, int viewHeight, float left, float right, float centerY,
                                           float thumbCenterX, boolean pressed, boolean twoSided,
                                           float bufferedProgress, float minProgress, int stepsCount, String valueLabel) {
        if (!design() || canvas == null || right <= left + AndroidUtilities.dp(14)) {
            return false;
        }
        Palette pal = palette();
        boolean compact = viewHeight > 0 && viewHeight < AndroidUtilities.dp(40);
        float halfTrackH = AndroidUtilities.dp(compact ? 7.5f : 11.5f); // ~15dp XS / ~23dp S track height
        float outerR = AndroidUtilities.dp(compact ? 6f : 8f);
        float innerR = AndroidUtilities.dp(2f);
        float gap = AndroidUtilities.dp(pressed ? 7f : 6f);
        float handleHalfW = AndroidUtilities.dp(pressed ? 1.2f : 2.0f); // 4dp default -> 2.4dp pressed
        float maxHandleHalfH = viewHeight > 0 ? Math.max(halfTrackH + AndroidUtilities.dp(3), viewHeight / 2f - AndroidUtilities.dp(2)) : AndroidUtilities.dp(22f);
        float handleHalfH = Math.min(maxHandleHalfH, AndroidUtilities.dp(compact ? 15f : 21f));

        float tx = Math.max(left, Math.min(right, thumbCenterX));
        COMP_PAINT.setStyle(Paint.Style.FILL);

        if (twoSided) {
            float midX = (left + right) * 0.5f;
            float activeL = Math.min(midX, tx - (tx > midX ? 0f : 0f));
            float activeR = Math.max(midX, tx);

            // Left inactive segment
            float leftEnd = Math.min(midX, tx - gap);
            if (leftEnd > left + AndroidUtilities.dp(2)) {
                drawSplitSegment(canvas, left, leftEnd, centerY, halfTrackH, outerR, innerR, pal.secondaryContainer);
                if (leftEnd - left > AndroidUtilities.dp(10)) {
                    COMP_PAINT.setColor(pal.primary);
                    canvas.drawCircle(left + AndroidUtilities.dp(6f), centerY, AndroidUtilities.dp(2f), COMP_PAINT);
                }
            }
            // Active segment between center and handle (respecting handle gap)
            if (tx >= midX) {
                float actR = tx - gap;
                if (actR > midX + AndroidUtilities.dp(1.5f)) {
                    drawSplitSegment(canvas, midX, actR, centerY, halfTrackH, innerR, innerR, pal.primary);
                }
            } else {
                float actL = tx + gap;
                if (midX > actL + AndroidUtilities.dp(1.5f)) {
                    drawSplitSegment(canvas, actL, midX, centerY, halfTrackH, innerR, innerR, pal.primary);
                }
            }
            // Right inactive segment
            float rightStart = Math.max(midX, tx + gap);
            if (right > rightStart + AndroidUtilities.dp(2)) {
                drawSplitSegment(canvas, rightStart, right, centerY, halfTrackH, innerR, outerR, pal.secondaryContainer);
                if (right - rightStart > AndroidUtilities.dp(10)) {
                    COMP_PAINT.setColor(pal.primary);
                    canvas.drawCircle(right - AndroidUtilities.dp(6f), centerY, AndroidUtilities.dp(2f), COMP_PAINT);
                }
            }
        } else {
            // Standard / Buffered / Discrete split track
            float actRight = tx - gap;
            if (actRight > left + AndroidUtilities.dp(2)) {
                if (minProgress > 0f) {
                    float minX = left + minProgress * (right - left);
                    if (minX > left + AndroidUtilities.dp(2)) {
                        drawSplitSegment(canvas, left, Math.min(minX, actRight), centerY, halfTrackH, outerR, innerR,
                                ColorUtils.setAlphaComponent(pal.primary, 135));
                    }
                    if (actRight > minX + AndroidUtilities.dp(2)) {
                        drawSplitSegment(canvas, Math.max(left, minX), actRight, centerY, halfTrackH,
                                minX <= left + AndroidUtilities.dp(2) ? outerR : innerR, innerR, pal.primary);
                    }
                } else {
                    drawSplitSegment(canvas, left, actRight, centerY, halfTrackH, outerR, innerR, pal.primary);
                }
            }

            float inLeft = tx + gap;
            if (right > inLeft + AndroidUtilities.dp(2)) {
                drawSplitSegment(canvas, inLeft, right, centerY, halfTrackH, innerR, outerR, pal.secondaryContainer);
                if (bufferedProgress > 0f) {
                    float bufRight = Math.min(right, left + bufferedProgress * (right - left));
                    if (bufRight > inLeft + AndroidUtilities.dp(3)) {
                        int bufCol = ColorUtils.blendARGB(pal.secondaryContainer, pal.primary, 0.24f);
                        drawSplitSegment(canvas, inLeft, bufRight, centerY, halfTrackH, innerR,
                                bufRight >= right - AndroidUtilities.dp(2) ? outerR : innerR, bufCol);
                    }
                }
                // Figma 4dp end stop indicator dot
                if (stepsCount <= 1 && right - inLeft > AndroidUtilities.dp(12)) {
                    COMP_PAINT.setColor(pal.primary);
                    canvas.drawCircle(right - AndroidUtilities.dp(6f), centerY, AndroidUtilities.dp(2f), COMP_PAINT);
                }
            }

            // Figma Discrete Slider (80:406): 4dp step dots across active & inactive tracks
            if (stepsCount > 1 && stepsCount <= 25) {
                float dotR = AndroidUtilities.dp(2f);
                float span = right - left - AndroidUtilities.dp(12f);
                float dotStart = left + AndroidUtilities.dp(6f);
                for (int i = 0; i < stepsCount; i++) {
                    float dx = dotStart + (span * i) / (stepsCount - 1f);
                    if (Math.abs(dx - tx) < gap + dotR) {
                        continue; // inside handle gap
                    }
                    COMP_PAINT.setColor(dx < tx ? pal.onPrimary : pal.onSecondaryContainer);
                    canvas.drawCircle(dx, centerY, dotR, COMP_PAINT);
                }
            }
        }

        // Figma vertical pill handle (4dp wide, 2dp corner radius)
        COMP_RECT.set(tx - handleHalfW, centerY - handleHalfH, tx + handleHalfW, centerY + handleHalfH);
        COMP_PAINT.setColor(pal.primary);
        float hr = AndroidUtilities.dp(2f);
        canvas.drawRoundRect(COMP_RECT, hr, hr, COMP_PAINT);

        // Figma Value Indicator pill (51:34) when pressed & label supplied
        if (pressed && !TextUtils.isEmpty(valueLabel)) {
            drawSliderValuePill(canvas, tx, centerY - handleHalfH - AndroidUtilities.dp(6f), valueLabel, pal);
        }
        return true;
    }

    private static void drawSplitSegment(Canvas canvas, float l, float r, float cy, float halfH, float leftR, float rightR, int color) {
        COMP_RECT.set(l, cy - halfH, r, cy + halfH);
        float maxR = Math.min(halfH, (r - l) * 0.5f);
        float lr = Math.min(leftR, maxR);
        float rr = Math.min(rightR, maxR);
        COMP_RADII[0] = COMP_RADII[1] = lr;
        COMP_RADII[2] = COMP_RADII[3] = rr;
        COMP_RADII[4] = COMP_RADII[5] = rr;
        COMP_RADII[6] = COMP_RADII[7] = lr;
        COMP_PATH.rewind();
        COMP_PATH.addRoundRect(COMP_RECT, COMP_RADII, Path.Direction.CW);
        COMP_PAINT.setStyle(Paint.Style.FILL);
        COMP_PAINT.setColor(color);
        canvas.drawPath(COMP_PATH, COMP_PAINT);
    }

    private static void drawSliderValuePill(Canvas canvas, float cx, float bottomY, String text, Palette pal) {
        SLIDER_TEXT.setTextSize(AndroidUtilities.dp(13));
        SLIDER_TEXT.setTypeface(AndroidUtilities.bold());
        SLIDER_TEXT.setColor(pal.inverseOnSurface);
        float tw = SLIDER_TEXT.measureText(text);
        float pw = Math.max(AndroidUtilities.dp(44), tw + AndroidUtilities.dp(20));
        float ph = AndroidUtilities.dp(34);
        float pl = cx - pw * 0.5f;
        float pt = bottomY - ph;
        COMP_RECT.set(pl, pt, pl + pw, bottomY);
        COMP_PAINT.setStyle(Paint.Style.FILL);
        COMP_PAINT.setColor(pal.inverseSurface);
        canvas.drawRoundRect(COMP_RECT, ph * 0.5f, ph * 0.5f, COMP_PAINT);
        Paint.FontMetrics fm = SLIDER_TEXT.getFontMetrics();
        float baseline = COMP_RECT.centerY() - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(text, COMP_RECT.centerX() - tw * 0.5f, baseline, SLIDER_TEXT);
    }

    /**
     * Renders Telegram's SlideChooseView as a genuine Figma M3 Expressive Discrete Slider (80:406)
     * with option labels above and 4dp step dots inside the split track.
     */
    public static boolean drawM3SlideChoose(View view, Canvas canvas, String[] optionsStr, int[] optionsSizes,
                                            Drawable[] leftDrawables, TextPaint textPaint,
                                            float selectedIndexAnimated, float movingAnimated, int minIndex) {
        if (!design() || canvas == null || view == null || optionsStr == null || optionsStr.length == 0) {
            return false;
        }
        Palette pal = palette();
        int count = optionsStr.length;
        int w = view.getMeasuredWidth();
        int h = view.getMeasuredHeight();
        float side = AndroidUtilities.dp(22);
        float left = side;
        float right = w - side;
        if (right <= left + AndroidUtilities.dp(16)) {
            return false;
        }
        float cy = h / 2f + AndroidUtilities.dp(12);
        float progress = count > 1 ? Math.max(0f, Math.min(1f, selectedIndexAnimated / (count - 1f))) : 1f;
        float tx = left + progress * (right - left);
        float minProg = (minIndex != Integer.MIN_VALUE && minIndex > 0 && count > 1) ? (minIndex / (float) (count - 1)) : -1f;

        // Draw option labels above the M3 discrete slider track
        for (int a = 0; a < count; a++) {
            float cx = count > 1 ? left + (right - left) * (a / (float) (count - 1)) : (left + right) * 0.5f;
            float t = Math.max(0f, 1f - Math.abs(a - selectedIndexAnimated));
            int size = (optionsSizes != null && a < optionsSizes.length) ? optionsSizes[a] : (int) Math.ceil(textPaint.measureText(optionsStr[a]));
            String text = optionsStr[a];
            textPaint.setColor(ColorUtils.blendARGB(pal.onSurfaceVariant, pal.primaryReadable, t));

            if (leftDrawables != null && a < leftDrawables.length && leftDrawables[a] != null) {
                canvas.save();
                if (a == 0) {
                    canvas.translate(AndroidUtilities.dp(12), AndroidUtilities.dp(11.5f));
                } else if (a == count - 1) {
                    canvas.translate(w - size - AndroidUtilities.dp(32), AndroidUtilities.dp(11.5f));
                } else {
                    canvas.translate(cx - size / 2f - AndroidUtilities.dp(10), AndroidUtilities.dp(11.5f));
                }
                leftDrawables[a].setColorFilter(textPaint.getColor(), PorterDuff.Mode.MULTIPLY);
                leftDrawables[a].draw(canvas);
                canvas.restore();
                canvas.save();
                canvas.translate((leftDrawables[a].getIntrinsicWidth() / 2f) - AndroidUtilities.dp(a == 0 ? 3 : 2), 0);
            }

            float labelY = AndroidUtilities.dp(24);
            if (a == 0) {
                canvas.drawText(text, AndroidUtilities.dp(22), labelY, textPaint);
            } else if (a == count - 1) {
                canvas.drawText(text, w - size - AndroidUtilities.dp(22), labelY, textPaint);
            } else {
                canvas.drawText(text, cx - size / 2f, labelY, textPaint);
            }

            if (leftDrawables != null && a < leftDrawables.length && leftDrawables[a] != null) {
                canvas.restore();
            }
        }

        boolean pressed = movingAnimated > 0.15f;
        drawM3SliderFull(canvas, AndroidUtilities.dp(36), left, right, cy, tx, pressed, false, 0f, minProg, count, null);
        return true;
    }

    /**
     * Styles ActionBarMenuSlider (playback speed, tone, volume popup sliders) as an M3 Expressive split-track slider.
     */
    public static boolean drawM3MenuSliderBg(Canvas canvas, RectF bounds, float value, float roundRadiusDp) {
        if (!design() || canvas == null || bounds == null) {
            return false;
        }
        Palette pal = palette();
        float v = Math.max(0f, Math.min(1f, value));
        float cy = bounds.centerY();
        float halfH = bounds.height() * 0.5f;
        float outerR = Math.min(halfH, AndroidUtilities.dp(Math.max(12f, roundRadiusDp)));
        float innerR = AndroidUtilities.dp(3f);
        float gap = AndroidUtilities.dp(5f);
        float tx = bounds.left + v * bounds.width();

        if (tx - gap > bounds.left + AndroidUtilities.dp(2)) {
            drawSplitSegment(canvas, bounds.left, Math.min(bounds.right, tx - gap), cy, halfH, outerR, innerR, pal.primary);
        }
        if (bounds.right > tx + gap + AndroidUtilities.dp(2)) {
            drawSplitSegment(canvas, Math.max(bounds.left, tx + gap), bounds.right, cy, halfH, innerR, outerR, pal.secondaryContainer);
        }
        // Handle bar inside gap
        float hw = AndroidUtilities.dp(2f);
        float clampedTx = Math.max(bounds.left + hw, Math.min(bounds.right - hw, tx));
        COMP_RECT.set(clampedTx - hw, bounds.top - AndroidUtilities.dp(2), clampedTx + hw, bounds.bottom + AndroidUtilities.dp(2));
        COMP_PAINT.setStyle(Paint.Style.FILL);
        COMP_PAINT.setColor(pal.primary);
        canvas.drawRoundRect(COMP_RECT, hw, hw, COMP_PAINT);
        return true;
    }

    /**
     * Standalone native M3 Expressive Slider widget (replaces android.widget.SeekBar across all Telegyou mod screens).
     */
    public static final class M3SliderView extends View {
        public interface OnValueChange {
            void onChanged(int value, boolean fromUser);
        }

        public interface ValueFormatter {
            String format(int value);
        }

        private int min = 0;
        private int max = 100;
        private int value = 50;
        private int discreteSteps = 0;
        private float animatedProgress = 0.5f;
        private boolean dragging;
        private OnValueChange listener;
        private ValueFormatter formatter;

        public M3SliderView(Context context, int min, int max, int initialValue, int discreteSteps,
                            ValueFormatter formatter, OnValueChange listener) {
            super(context);
            if ( getParent() instanceof ViewGroup ) {
                ((ViewGroup) getParent()).setClipChildren(false);
            }
            this.min = min;
            this.max = Math.max(min + 1, max);
            this.value = Math.max(min, Math.min(this.max, initialValue));
            this.discreteSteps = discreteSteps;
            this.formatter = formatter;
            this.listener = listener;
            this.animatedProgress = (this.value - this.min) / (float) (this.max - this.min);
            setClickable(true);
        }

        public int getValue() {
            return value;
        }

        public void setValue(int v, boolean notify) {
            int clamped = Math.max(min, Math.min(max, v));
            if (clamped != value) {
                value = clamped;
                animatedProgress = (value - min) / (float) (max - min);
                if (notify && listener != null) {
                    listener.onChanged(value, false);
                }
                invalidate();
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (getParent() instanceof ViewGroup) {
                ((ViewGroup) getParent()).setClipChildren(false);
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), AndroidUtilities.dp(52));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            float pad = AndroidUtilities.dp(14);
            float left = pad;
            float right = getWidth() - pad;
            if (right <= left) return false;

            if (action == MotionEvent.ACTION_DOWN) {
                dragging = true;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                updateFromTouch(event.getX(), left, right);
                invalidate();
                return true;
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (dragging) {
                    updateFromTouch(event.getX(), left, right);
                    invalidate();
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (dragging) {
                    if (action == MotionEvent.ACTION_UP) {
                        updateFromTouch(event.getX(), left, right);
                    }
                    dragging = false;
                    invalidate();
                    return true;
                }
            }
            return super.onTouchEvent(event);
        }

        private void updateFromTouch(float x, float left, float right) {
            float rawP = Math.max(0f, Math.min(1f, (x - left) / (right - left)));
            int nextVal = Math.round(min + rawP * (max - min));
            animatedProgress = discreteSteps > 1 ? (nextVal - min) / (float) (max - min) : rawP;
            if (nextVal != value) {
                value = nextVal;
                try {
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                } catch (Throwable ignored) {
                }
                if (listener != null) {
                    listener.onChanged(value, true);
                }
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float pad = AndroidUtilities.dp(14);
            float left = pad;
            float right = getWidth() - pad;
            float cy = getHeight() / 2f;
            float tx = left + animatedProgress * (right - left);
            String label = formatter != null ? formatter.format(value) : String.valueOf(value);

            boolean wasDesign = design();
            if (wasDesign) {
                drawM3SliderFull(canvas, getHeight(), left, right, cy, tx, dragging, false, 0f, -1f, discreteSteps, label);
            } else {
                //Even in Glassmorphism mode, use Figma M3 Slider geometry tinted with TelegyouTheme.accent()!
                int acc = TelegyouTheme.accent();
                int inact = 0x33FFFFFF;
                float halfH = AndroidUtilities.dp(10f);
                float gap = AndroidUtilities.dp(dragging ? 7f : 6f);
                if (tx - gap > left + AndroidUtilities.dp(2)) {
                    drawSplitSegment(canvas, left, tx - gap, cy, halfH, AndroidUtilities.dp(8f), AndroidUtilities.dp(2f), acc);
                }
                if (right > tx + gap + AndroidUtilities.dp(2)) {
                    drawSplitSegment(canvas, tx + gap, right, cy, halfH, AndroidUtilities.dp(2f), AndroidUtilities.dp(8f), inact);
                    COMP_PAINT.setColor(acc);
                    canvas.drawCircle(right - AndroidUtilities.dp(6f), cy, AndroidUtilities.dp(2f), COMP_PAINT);
                }
                float hw = AndroidUtilities.dp(dragging ? 1.2f : 2f);
                float hh = AndroidUtilities.dp(20f);
                COMP_RECT.set(tx - hw, cy - hh, tx + hw, cy + hh);
                COMP_PAINT.setColor(acc);
                canvas.drawRoundRect(COMP_RECT, hw, hw, COMP_PAINT);
                if (dragging && !TextUtils.isEmpty(label)) {
                    drawSliderValuePill(canvas, tx, cy - hh - AndroidUtilities.dp(6f), label, palette(true));
                }
            }
        }
    }

    // =========================================================================
    // M3 Expressive Dialogs, Sheets, FABs, Switches, Checkboxes, Radios, Welcome & Fields
    // =========================================================================

    public static boolean drawPopupBackground(Canvas canvas, Rect bounds, Rect paddings) {
        if (canvas == null || bounds == null || !design()) {
            return false;
        }
        int l = bounds.left + (paddings != null ? paddings.left : 0);
        int t = bounds.top + (paddings != null ? paddings.top : 0);
        int r = bounds.right - (paddings != null ? paddings.right : 0);
        int b = bounds.bottom - (paddings != null ? paddings.bottom : 0);
        if (r <= l || b <= t) {
            return true;
        }
        POPUP_RECT.set(l, t, r, b);
        float rad = AndroidUtilities.dp(24);
        POPUP_PAINT.setStyle(Paint.Style.FILL);
        POPUP_PAINT.setColor(surfaceContainerHigh());
        POPUP_PAINT.setShadowLayer(AndroidUtilities.dp(8), 0, AndroidUtilities.dp(3), 0x29000000);
        canvas.drawRoundRect(POPUP_RECT, rad, rad, POPUP_PAINT);
        POPUP_PAINT.clearShadowLayer();
        return true;
    }

    public static void stylePopup(View popupLayout) {
    }

    public static void styleDialog(View dialogRoot) {
        styleDialog(dialogRoot, AndroidUtilities.dp(8));
    }

    public static void styleDialog(View dialogRoot, int insetPx) {
        if (dialogRoot == null || !design()) {
            return;
        }
        try {
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(surfaceContainerHigh());
            gd.setCornerRadius(AndroidUtilities.dp(28));
            dialogRoot.setBackground(insetPx > 0
                    ? new InsetDrawable(gd, insetPx, insetPx, insetPx, insetPx)
                    : gd);
        } catch (Throwable ignored) {
        }
    }

    public static void styleSheet(View sheetRoot) {
        styleSheet(sheetRoot, 0, 0);
    }

    public static void styleSheet(View sheetRoot, int padLeft, int padTop) {
        if (sheetRoot == null || !design()) {
            return;
        }
        try {
            final float r = AndroidUtilities.dp(28);
            final Palette pal = palette();
            Drawable sheetBg = new Drawable() {
                private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final Paint handle = new Paint(Paint.ANTI_ALIAS_FLAG);
                private final RectF rf = new RectF();
                private final Path p = new Path();
                private final float[] rads = new float[]{r, r, r, r, 0, 0, 0, 0};

                @Override
                public void draw(Canvas canvas) {
                    Rect b = getBounds();
                    rf.set(b.left + padLeft, b.top + padTop, b.right - padLeft, b.bottom);
                    if (rf.width() <= 0 || rf.height() <= 0) return;
                    p.rewind();
                    p.addRoundRect(rf, rads, Path.Direction.CW);
                    fill.setColor(pal.surfaceContainerHigh);
                    canvas.drawPath(p, fill);
                    // Figma M3 BottomSheet 32x4dp drag handle pill
                    float hw = AndroidUtilities.dp(32);
                    float hh = AndroidUtilities.dp(4);
                    float hx = rf.centerX() - hw * 0.5f;
                    float hy = rf.top + AndroidUtilities.dp(10);
                    handle.setColor(ColorUtils.setAlphaComponent(pal.onSurfaceVariant, 102));
                    canvas.drawRoundRect(hx, hy, hx + hw, hy + hh, hh * 0.5f, hh * 0.5f, handle);
                }

                @Override
                public void setAlpha(int alpha) {
                }

                @Override
                public void setColorFilter(android.graphics.ColorFilter colorFilter) {
                }

                @Override
                public int getOpacity() {
                    return PixelFormat.TRANSLUCENT;
                }
            };
            sheetRoot.setBackground(sheetBg);
        } catch (Throwable ignored) {
        }
    }

    public static int fabSizeDp() {
        return design() ? 56 : 48;
    }

    public static Drawable createFabBackground(View fab, int sizePx, int color, int pressedColor) {
        if (!design()) {
            if (fab != null) {
                fab.setOutlineProvider(org.telegram.messenger.utils.ViewOutlineProviderImpl.BOUNDS_OVAL);
            }
            return Theme.createSimpleSelectorCircleDrawable(sizePx, color, pressedColor);
        }
        final int rad = AndroidUtilities.dp(16);
        if (fab != null) {
            fab.setClipToOutline(true);
            fab.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), rad);
                }
            });
            fab.setElevation(AndroidUtilities.dp(6));
        }
        return Theme.createSimpleSelectorRoundRectDrawable(rad, color, pressedColor);
    }

    public static void styleFab(View fab) {
        if (fab == null || !design()) {
            return;
        }
        try {
            final int rad = AndroidUtilities.dp(16);
            fab.setClipToOutline(true);
            fab.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), rad);
                }
            });
            fab.setElevation(AndroidUtilities.dp(6));
            if (fab instanceof org.telegram.ui.Components.FragmentFloatingButton) {
                ((org.telegram.ui.Components.FragmentFloatingButton) fab).updateColors();
            }
        } catch (Throwable ignored) {
        }
    }

    /** Figma M3 Switch (32:108): 52x32dp pill, 16dp off thumb -> 24dp on thumb (28dp pressed) + crisp checkmark. */
    public static boolean drawM3Switch(View switchView, Canvas canvas, int viewW, int viewH, float progress, boolean isDark) {
        if (!design() || canvas == null) {
            return false;
        }
        if (switchView != null && switchView.getParent() instanceof ViewGroup) {
            ((ViewGroup) switchView.getParent()).setClipChildren(false);
        }
        Palette pal = palette(isDark);
        float p = Math.max(0f, Math.min(1f, progress));
        float tw = Math.min(viewW > 0 ? viewW : AndroidUtilities.dp(52), AndroidUtilities.dp(50));
        float th = Math.min(viewH > 0 ? viewH : AndroidUtilities.dp(32), AndroidUtilities.dp(30));
        if (tw < AndroidUtilities.dp(44)) {
            tw = AndroidUtilities.dp(48);
            th = AndroidUtilities.dp(28);
        }
        float left = (viewW - tw) / 2f;
        float top = (viewH - th) / 2f;
        float right = left + tw;
        float bottom = top + th;
        float rad = th / 2f;

        COMP_RECT.set(left, top, right, bottom);
        COMP_PAINT.setStyle(Paint.Style.FILL);
        COMP_PAINT.setColor(ColorUtils.blendARGB(pal.surfaceContainerHighest, pal.primary, p));
        canvas.drawRoundRect(COMP_RECT, rad, rad, COMP_PAINT);

        if (p < 0.99f) {
            float sw = AndroidUtilities.dp(2f);
            COMP_RECT.set(left + sw / 2f, top + sw / 2f, right - sw / 2f, bottom - sw / 2f);
            COMP_STROKE.setStyle(Paint.Style.STROKE);
            COMP_STROKE.setStrokeWidth(sw);
            COMP_STROKE.setColor(ColorUtils.setAlphaComponent(pal.outline, Math.round(230 * (1f - p))));
            canvas.drawRoundRect(COMP_RECT, rad - sw / 2f, rad - sw / 2f, COMP_STROKE);
        }

        boolean pressed = switchView != null && switchView.isPressed();
        float baseThumbR = AndroidUtilities.dp(7.5f + 3.8f * p);
        float thumbR = pressed ? baseThumbR + AndroidUtilities.dp(1.5f) : baseThumbR;
        float cx = (left + rad) + p * (tw - th);
        float cy = top + rad;
        COMP_PAINT.setColor(ColorUtils.blendARGB(pal.outline, pal.onPrimary, p));
        canvas.drawCircle(cx, cy, thumbR, COMP_PAINT);

        if (p > 0.25f) {
            float ck = (p - 0.25f) / 0.75f;
            float s = AndroidUtilities.dp(4.4f) * ck;
            COMP_STROKE.setStyle(Paint.Style.STROKE);
            COMP_STROKE.setStrokeCap(Paint.Cap.ROUND);
            COMP_STROKE.setStrokeJoin(Paint.Join.ROUND);
            COMP_STROKE.setStrokeWidth(AndroidUtilities.dp(2.0f));
            COMP_STROKE.setColor(ColorUtils.setAlphaComponent(pal.primary, Math.round(255 * ck)));
            COMP_PATH.rewind();
            COMP_PATH.moveTo(cx - s * 0.95f, cy + s * 0.05f);
            COMP_PATH.lineTo(cx - s * 0.20f, cy + s * 0.78f);
            COMP_PATH.lineTo(cx + s * 1.05f, cy - s * 0.68f);
            canvas.drawPath(COMP_PATH, COMP_STROKE);
        }
        return true;
    }

    /** Figma M3 Checkbox (18x18dp rounded 4dp box, 2dp outline stroke -> solid primary + crisp checkmark). */
    public static boolean drawM3CheckBoxSquare(Canvas canvas, int w, int h, float progress, boolean disabled, boolean isDark) {
        if (!design() || canvas == null) {
            return false;
        }
        Palette pal = palette(isDark);
        float p = Math.max(0f, Math.min(1f, progress));
        float box = AndroidUtilities.dp(18);
        float left = (w - box) * 0.5f;
        float top = (h - box) * 0.5f;
        float rad = AndroidUtilities.dp(4.5f);

        int activeCol = disabled ? ColorUtils.setAlphaComponent(pal.onSurface, 97) : pal.primary;
        int strokeCol = disabled ? ColorUtils.setAlphaComponent(pal.onSurface, 97) : pal.outline;

        if (p < 0.99f) {
            float sw = AndroidUtilities.dp(2f);
            COMP_RECT.set(left + sw * 0.5f, top + sw * 0.5f, left + box - sw * 0.5f, top + box - sw * 0.5f);
            COMP_STROKE.setStyle(Paint.Style.STROKE);
            COMP_STROKE.setStrokeWidth(sw);
            COMP_STROKE.setColor(strokeCol);
            canvas.drawRoundRect(COMP_RECT, rad, rad, COMP_STROKE);
        }
        if (p > 0.01f) {
            float scale = p < 0.5f ? (p * 2f) : 1f;
            float cx = left + box * 0.5f;
            float cy = top + box * 0.5f;
            float half = box * 0.5f * scale;
            COMP_RECT.set(cx - half, cy - half, cx + half, cy + half);
            COMP_PAINT.setStyle(Paint.Style.FILL);
            COMP_PAINT.setColor(activeCol);
            canvas.drawRoundRect(COMP_RECT, rad * scale, rad * scale, COMP_PAINT);

            if (p > 0.45f) {
                float ck = (p - 0.45f) / 0.55f;
                float s = AndroidUtilities.dp(4.2f) * ck;
                COMP_STROKE.setStyle(Paint.Style.STROKE);
                COMP_STROKE.setStrokeCap(Paint.Cap.ROUND);
                COMP_STROKE.setStrokeJoin(Paint.Join.ROUND);
                COMP_STROKE.setStrokeWidth(AndroidUtilities.dp(2f));
                COMP_STROKE.setColor(disabled ? pal.surface : pal.onPrimary);
                COMP_PATH.rewind();
                COMP_PATH.moveTo(cx - s * 0.95f, cy + s * 0.05f);
                COMP_PATH.lineTo(cx - s * 0.20f, cy + s * 0.78f);
                COMP_PATH.lineTo(cx + s * 1.05f, cy - s * 0.68f);
                canvas.drawPath(COMP_PATH, COMP_STROKE);
            }
        }
        return true;
    }

    /** Figma M3 RadioButton (20dp outer ring 2dp stroke + 10dp inner dot). */
    public static boolean drawM3RadioButton(Canvas canvas, int w, int h, int sizePx, float progress, Drawable icon, boolean isDark) {
        if (!design() || canvas == null || icon != null) {
            return false;
        }
        Palette pal = palette(isDark);
        float p = Math.max(0f, Math.min(1f, progress));
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float outerR = (sizePx > 0 ? sizePx : AndroidUtilities.dp(20)) * 0.5f - AndroidUtilities.dp(1f);
        int col = ColorUtils.blendARGB(pal.outline, pal.primary, p);

        COMP_STROKE.setStyle(Paint.Style.STROKE);
        COMP_STROKE.setStrokeWidth(AndroidUtilities.dp(2f));
        COMP_STROKE.setColor(col);
        canvas.drawCircle(cx, cy, outerR, COMP_STROKE);

        if (p > 0.02f) {
            COMP_PAINT.setStyle(Paint.Style.FILL);
            COMP_PAINT.setColor(pal.primary);
            canvas.drawCircle(cx, cy, outerR * 0.52f * p, COMP_PAINT);
        }
        return true;
    }

    /** Figma M3 pill pager indicator for Welcome screen (IntroActivity BottomPagesView). */
    public static boolean drawM3BottomPages(Canvas canvas, View host, int pagesCount, int currentPage, int scrollPosition, float progress) {
        if (!design() || canvas == null || host == null || pagesCount <= 0) {
            return false;
        }
        Palette pal = palette();
        float dotSize = AndroidUtilities.dp(6f);
        float activeExtra = AndroidUtilities.dp(12f);
        float gap = AndroidUtilities.dp(5f);
        float totalW = pagesCount * dotSize + activeExtra + (pagesCount - 1) * gap;
        float startX = (host.getWidth() - totalW) * 0.5f;
        float cy = host.getHeight() * 0.5f;

        float activePos = (progress != 0f) ? (scrollPosition + progress) : currentPage;
        float x = startX;
        COMP_PAINT.setStyle(Paint.Style.FILL);
        for (int i = 0; i < pagesCount; i++) {
            float sel = Math.max(0f, Math.min(1f, 1f - Math.abs(i - activePos)));
            float w = dotSize + activeExtra * sel;
            COMP_RECT.set(x, cy - dotSize * 0.5f, x + w, cy + dotSize * 0.5f);
            COMP_PAINT.setColor(ColorUtils.blendARGB(pal.secondaryContainer, pal.primary, sel));
            canvas.drawRoundRect(COMP_RECT, dotSize * 0.5f, dotSize * 0.5f, COMP_PAINT);
            x += w + gap;
        }
        return true;
    }

    /** Decorative Figma 12-Sided Cookie (node 107:11) backdrop view for Welcome screen & Mod Hero. */
    public static View createCookie12Backdrop(Context context, final float sizeDp) {
        return new View(context) {
            private final Path cookiePath = new Path();
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private int lastW, lastH;

            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int s = AndroidUtilities.dp(sizeDp);
                setMeasuredDimension(s, s);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                if (!design()) return;
                int w = getWidth(), h = getHeight();
                if (w <= 0 || h <= 0) return;
                if (w != lastW || h != lastH) {
                    lastW = w;
                    lastH = h;
                    buildCookie12Path(cookiePath, w * 0.5f, h * 0.5f, Math.min(w, h) * 0.48f);
                }
                Palette pal = palette();
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(ColorUtils.setAlphaComponent(pal.primaryContainer, pal.isDark ? 160 : 210));
                canvas.drawPath(cookiePath, paint);
            }
        };
    }

    /** Поле поиска в виде капсулы M3 Expressive (Hinted search bar). */
    public static Drawable createSearchBackground(boolean isDark, ImageView searchIcon, ImageView closeIcon) {
        if (!design()) {
            return null;
        }
        Palette pal = palette(isDark);
        if (searchIcon != null) {
            searchIcon.setColorFilter(pal.primaryReadable, PorterDuff.Mode.SRC_IN);
        }
        if (closeIcon != null) {
            closeIcon.setColorFilter(pal.onSurfaceVariant, PorterDuff.Mode.SRC_IN);
        }
        return Theme.createRoundRectDrawable(AndroidUtilities.dp(28), pal.surfaceContainerHigh);
    }

    /** Экран PIN-кода / пароля в стиле M3 Expressive. */
    public static void stylePasscodeView(View bgFrame, TextView titleView, TextView subtitleView) {
        if (!design()) {
            return;
        }
        try {
            Palette pal = palette();
            if (bgFrame != null) {
                bgFrame.setBackgroundColor(pal.surfaceContainerLow);
            }
            if (titleView != null) {
                titleView.setTextColor(pal.onSurface);
            }
            if (subtitleView != null) {
                subtitleView.setTextColor(pal.onSurfaceVariant);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean stylePasscodeButton(ViewGroup btn, int index) {
        if (!design() || btn == null) {
            return false;
        }
        try {
            Palette pal = palette();
            boolean isAction = index >= 10;
            int bgCol = isAction ? pal.primaryContainer : (pal.isDark ? pal.surfaceContainerHigh : pal.surface);
            int fgCol = isAction ? pal.primaryReadable : pal.onSurface;
            int subCol = pal.onSurfaceVariant;
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(bgCol);
            btn.setBackground(gd);
            for (int i = 0; i < btn.getChildCount(); i++) {
                View ch = btn.getChildAt(i);
                if (ch instanceof TextView) {
                    TextView tv = (TextView) ch;
                    tv.setTextColor(tv.getTextSize() > AndroidUtilities.dp(16) ? fgCol : subCol);
                } else if (ch instanceof ImageView) {
                    ((ImageView) ch).setColorFilter(fgCol, PorterDuff.Mode.SRC_IN);
                }
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void styleButton(View btn, boolean filled) {
        if (btn == null || !design()) {
            return;
        }
        try {
            Palette pal = palette();
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(filled ? pal.primary : pal.secondaryContainer);
            gd.setCornerRadius(AndroidUtilities.dp(999));
            btn.setBackground(gd);
        } catch (Throwable ignored) {
        }
    }

    public static void styleIntroButton(GradientDrawable bg, TextView btn) {
        if (!design()) {
            return;
        }
        try {
            Palette pal = palette();
            if (bg != null) {
                bg.setColor(pal.primary);
                bg.setCornerRadius(AndroidUtilities.dp(999));
            }
            if (btn != null) {
                btn.setTextColor(pal.onPrimary);
                btn.setMinHeight(AndroidUtilities.dp(54));
            }
        } catch (Throwable ignored) {
        }
    }

    public static void styleIntroLanguagePill(TextView langBtn) {
        if (!design() || langBtn == null) {
            return;
        }
        try {
            Palette pal = palette();
            langBtn.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(6), AndroidUtilities.dp(18), AndroidUtilities.dp(6));
            langBtn.setTextColor(pal.onSecondaryContainer);
            langBtn.setTypeface(AndroidUtilities.bold());
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(pal.secondaryContainer);
            gd.setCornerRadius(AndroidUtilities.dp(999));
            langBtn.setBackground(gd);
        } catch (Throwable ignored) {
        }
    }

    public static void drawSectionStroke(Canvas canvas, RectF rect, float topRadius, float bottomRadius, float alpha) {
        // Pure M3 Expressive tonal surfaces without harsh borders.
    }

    public static void attachUniversalList(final RecyclerView rlv) {
        if (rlv == null) {
            return;
        }
        String cls = rlv.getClass().getSimpleName();
        if ("DialogsRecyclerView".equals(cls)) {
            return;
        }
        rlv.addItemDecoration(new UniversalCards());
    }

    /** Zero-allocation Cards override: complete drawing pass without nulling neighbors prematurely. */
    private static final class DialogCardsHelper {
        static void draw(Canvas c, RecyclerView parent, View[] scratch, int n,
                         Paint paint, Paint bar, RectF rect, Path path, float[] radii,
                         Cards owner) {
            int g = Math.max(1, AndroidUtilities.dp(GAP));
            float R = AndroidUtilities.dp(RADIUS), r = AndroidUtilities.dp(INNER);
            int slop = AndroidUtilities.dp(4);
            Palette pal = palette();
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < n; i++) {
                View v = scratch[i];
                if (!(v instanceof DialogCell) || v.getVisibility() != View.VISIBLE) {
                    continue;
                }
                float ty = v.getTranslationY();
                boolean prev = i > 0 && (scratch[i - 1] instanceof DialogCell) && scratch[i - 1].getVisibility() == View.VISIBLE
                        && Math.abs(scratch[i - 1].getBottom() + scratch[i - 1].getTranslationY() - (v.getTop() + ty)) < slop;
                boolean next = i < n - 1 && (scratch[i + 1] instanceof DialogCell) && scratch[i + 1].getVisibility() == View.VISIBLE
                        && Math.abs(scratch[i + 1].getTop() + scratch[i + 1].getTranslationY() - (v.getBottom() + ty)) < slop;
                int pos = prev && next ? POS_MID : prev ? POS_BOTTOM : next ? POS_TOP : POS_SINGLE;
                owner.setClip(v, pos);
                float top = prev ? r : R, bot = next ? r : R;
                radii[0] = radii[1] = radii[2] = radii[3] = top;
                radii[4] = radii[5] = radii[6] = radii[7] = bot;
                rect.set(v.getLeft(), v.getTop() + ty + g, v.getRight(), v.getBottom() + ty - g);
                path.rewind();
                path.addRoundRect(rect, radii, Path.Direction.CW);
                DialogCell dc = (DialogCell) v;
                boolean unread = dc.getHasUnread() && !dc.getIsMuted();
                paint.setColor(unread ? pal.cardUnread : dc.getIsPinned() ? pal.cardPinned : pal.card);
                paint.setAlpha((int) (255 * v.getAlpha()));
                c.drawPath(path, paint);
                if (unread) {
                    bar.setColor(pal.primary);
                    bar.setAlpha((int) (255 * v.getAlpha()));
                    float cy = rect.centerY();
                    float bh = AndroidUtilities.dp(16);
                    c.drawRoundRect(rect.left + AndroidUtilities.dp(3.5f), cy - bh, rect.left + AndroidUtilities.dp(7f), cy + bh, AndroidUtilities.dp(2), AndroidUtilities.dp(2), bar);
                }
            }
            for (int i = 0; i < n; i++) {
                scratch[i] = null;
            }
        }
    }

    private static final class UniversalCards extends RecyclerView.ItemDecoration {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();
        private final float[] radii = new float[8];
        private View[] scratch = new View[32];

        private static boolean shouldDecorate(RecyclerView parent) {
            if (!design() || parent == null) {
                return false;
            }
            if (parent instanceof org.telegram.ui.Components.RecyclerListView
                    && ((org.telegram.ui.Components.RecyclerListView) parent).hasSections()) {
                return false;
            }
            RecyclerView.LayoutManager lm = parent.getLayoutManager();
            return lm instanceof LinearLayoutManager
                    && ((LinearLayoutManager) lm).getOrientation() == RecyclerView.VERTICAL;
        }

        private static boolean isCardCell(View v) {
            if (v == null || v.getVisibility() != View.VISIBLE) {
                return false;
            }
            Object cached = v.getTag(TAG_CARD_KIND);
            if (cached instanceof Boolean) {
                return (Boolean) cached;
            }
            String n = v.getClass().getSimpleName();
            boolean match = n.contains("SettingsCell") || n.contains("CheckCell") || n.contains("TextCell")
                    || n.contains("SettingCell") || n.contains("NotificationsCheckCell")
                    || n.contains("DrawerActionCell") || n.contains("UserCell")
                    || n.contains("AccountSelectCell") || n.contains("RadioCell")
                    || n.contains("SlideIntChooseView") || n.contains("SlideChooseView");
            v.setTag(TAG_CARD_KIND, match ? Boolean.TRUE : Boolean.FALSE);
            return match;
        }

        @Override
        public void getItemOffsets(Rect out, View view, RecyclerView parent, RecyclerView.State state) {
            if (shouldDecorate(parent) && isCardCell(view)) {
                int s = AndroidUtilities.dp(12);
                out.set(s, 0, s, 0);
            } else {
                out.set(0, 0, 0, 0);
            }
        }

        @Override
        public void onDraw(Canvas c, RecyclerView parent, RecyclerView.State state) {
            if (!shouldDecorate(parent)) {
                return;
            }
            int n = parent.getChildCount();
            if (n == 0) {
                return;
            }
            if (scratch.length < n) {
                scratch = new View[Math.max(n, scratch.length * 2)];
            }
            for (int i = 0; i < n; i++) {
                scratch[i] = parent.getChildAt(i);
            }
            sortViewsByY(scratch, n);

            int g = Math.max(1, AndroidUtilities.dp(1.0f));
            float R = AndroidUtilities.dp(20f), r = AndroidUtilities.dp(4f);
            int slop = AndroidUtilities.dp(4);
            int fillCol = palette().card;
            paint.setStyle(Paint.Style.FILL);
            for (int i = 0; i < n; i++) {
                View v = scratch[i];
                if (!isCardCell(v)) {
                    continue;
                }
                float ty = v.getTranslationY();
                boolean prev = i > 0 && isCardCell(scratch[i - 1])
                        && Math.abs(scratch[i - 1].getBottom() + scratch[i - 1].getTranslationY() - (v.getTop() + ty)) < slop;
                boolean next = i < n - 1 && isCardCell(scratch[i + 1])
                        && Math.abs(scratch[i + 1].getTop() + scratch[i + 1].getTranslationY() - (v.getBottom() + ty)) < slop;
                float top = prev ? r : R, bot = next ? r : R;
                radii[0] = radii[1] = radii[2] = radii[3] = top;
                radii[4] = radii[5] = radii[6] = radii[7] = bot;
                rect.set(v.getLeft(), v.getTop() + ty + g, v.getRight(), v.getBottom() + ty - g);
                path.rewind();
                path.addRoundRect(rect, radii, Path.Direction.CW);
                paint.setColor(fillCol);
                paint.setAlpha((int) (255 * v.getAlpha()));
                c.drawPath(path, paint);
            }
            for (int i = 0; i < n; i++) {
                scratch[i] = null;
            }
        }
    }
}
