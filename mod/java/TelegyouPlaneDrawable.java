package org.telegram.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.TelegyouTheme;

/** Compact looping paper-plane glyph for the profile overflow menu only. */
public final class TelegyouPlaneDrawable extends Drawable implements Runnable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path body = new Path();
    private final Path wing = new Path();
    private final Path tail = new Path();
    private final int color;
    private long startedAt;
    private boolean scheduled;
    private int alpha = 255;

    public TelegyouPlaneDrawable(Context context, int streakDays, boolean broken, boolean ended) {
        int accent = TelegyouTheme.accent();
        color = ended ? 0xFF9AA0AA : broken ? 0xFFFF5C62
                : streakDays < 7 ? 0xFFB8C7D9 : streakDays < 30 ? 0xFF63B3FF
                : streakDays < 100 ? 0xFFFFC857 : accent;
        body.moveTo(94, 9); body.lineTo(8, 43); body.lineTo(39, 56); body.close();
        wing.moveTo(94, 9); wing.lineTo(39, 56); wing.lineTo(64, 69); wing.close();
        tail.moveTo(39, 56); tail.lineTo(53, 91); tail.lineTo(64, 69); tail.close();
        paint.setStyle(Paint.Style.FILL);
        startedAt = SystemClock.uptimeMillis();
        setBounds(0, 0, Math.round(AndroidUtilities.dp(24)), Math.round(AndroidUtilities.dp(24)));
    }

    @Override
    public void draw(Canvas canvas) {
        int save = canvas.save();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        float size = Math.min(getBounds().width(), getBounds().height()) * 0.78f;
        float scale = size / 100f;
        float phase = (SystemClock.uptimeMillis() - startedAt) % 1600L / 1600f;
        float angle = (float) Math.sin(phase * Math.PI * 2) * 13f;
        canvas.translate(cx, cy);
        canvas.rotate(angle);
        canvas.scale(scale, scale);
        canvas.translate(-50, -50);
        paint.setColor(color);
        paint.setAlpha(alpha);
        canvas.drawPath(body, paint);
        paint.setColor(Color.WHITE);
        paint.setAlpha(alpha);
        canvas.drawPath(wing, paint);
        paint.setColor(0xFFD8CCF2);
        paint.setAlpha(alpha);
        canvas.drawPath(tail, paint);
        canvas.restoreToCount(save);
        if (isVisible() && getCallback() != null && !scheduled) {
            scheduled = true;
            scheduleSelf(this, SystemClock.uptimeMillis() + 50L);
        }
    }

    @Override
    public void run() {
        scheduled = false;
        invalidateSelf();
    }

    @Override
    public boolean setVisible(boolean visible, boolean restart) {
        if (!visible) {
            unscheduleSelf(this);
            scheduled = false;
        } else if (restart) {
            startedAt = SystemClock.uptimeMillis();
        }
        return super.setVisible(visible, restart);
    }

    @Override public int getIntrinsicWidth() { return AndroidUtilities.dp(24); }
    @Override public int getIntrinsicHeight() { return AndroidUtilities.dp(24); }
    @Override public void setAlpha(int alpha) { this.alpha = Math.max(0, Math.min(255, alpha)); paint.setAlpha(this.alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
