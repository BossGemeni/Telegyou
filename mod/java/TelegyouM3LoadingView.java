package org.telegram.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import org.telegram.messenger.TelegyouExpressive;

/** Small M3 Expressive geometry morph; intentionally not a circular progress indicator. */
public final class TelegyouM3LoadingView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF bounds = new RectF();
    private ValueAnimator animator;
    private float phase;
    private float rotation;

    public TelegyouM3LoadingView(Context context) {
        super(context);
        setContentDescription("Загрузка");
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(TelegyouExpressive.palette().primary);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animator == null) {
            animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(1650);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new AccelerateDecelerateInterpolator());
            animator.addUpdateListener(value -> {
                phase = (Float) value.getAnimatedValue();
                rotation = phase * 360f;
                invalidate();
            });
        }
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight()) * 0.78f;
        if (size <= 0) return;
        float cx = getWidth() * 0.5f;
        float cy = getHeight() * 0.5f;
        float radius = size * 0.5f;
        float morph = (float) (0.5 - 0.5 * Math.cos(phase * Math.PI * 2));
        int color = TelegyouExpressive.palette().primary;
        paint.setColor(color);
        paint.setAlpha(225);
        path.rewind();
        // Twelve smooth lobes ease between a compact circle and the M3 12-sided cookie.
        final int steps = 96;
        for (int i = 0; i <= steps; i++) {
            double a = i * Math.PI * 2 / steps;
            double rotated = a + Math.toRadians(rotation);
            float cookie = (float) (0.885 + 0.115 * Math.cos(12 * a));
            float r = radius * (1f - morph + morph * cookie);
            float x = cx + r * (float) Math.cos(rotated);
            float y = cy + r * (float) Math.sin(rotated);
            if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
        }
        path.close();
        canvas.drawPath(path, paint);
        paint.setAlpha(255);
    }
}
