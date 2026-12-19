package org.telegram.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.net.Uri;

import androidx.core.content.FileProvider;

import org.telegram.messenger.TelegyouStreak;
import org.telegram.messenger.TelegyouTheme;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Builds a shareable, device-generated streak image. No network or message text is accessed. */
public final class TelegyouStreakShareCard {
    private static final int WIDTH = 1080;
    private static final int HEIGHT = 1350;

    private TelegyouStreakShareCard() { }

    public static boolean share(Context context, TelegyouStreak.Entry entry, TelegyouStreak.Stats stats, int[] daily) {
        if (context == null || entry == null) return false;
        Bitmap bitmap = null;
        try {
            bitmap = render(entry, stats, daily);
            File directory = new File(new File(context.getFilesDir(), "cache"), "telegyou_share");
            if (!directory.exists() && !directory.mkdirs()) return false;
            File image = new File(directory, "streak_" + Math.abs(entry.dialogId) + ".png");
            try (FileOutputStream out = new FileOutputStream(image)) {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) return false;
                out.flush();
            }
            Uri uri = FileProvider.getUriForFile(context,
                    context.getPackageName() + ".provider", image);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("image/png");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_TEXT, "Стрик: " + entry.days + " дней. Статистика обработана локально на устройстве.");
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(Intent.createChooser(send, "Поделиться карточкой стрика"));
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
        }
    }

    private static Bitmap render(TelegyouStreak.Entry entry, TelegyouStreak.Stats stats, int[] daily) {
        Bitmap bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        RectF card = new RectF(42, 42, WIDTH - 42, HEIGHT - 42);
        int accent = TelegyouTheme.accent();
        paint.setShader(new LinearGradient(0, 0, WIDTH, HEIGHT, new int[]{0xFF171522, 0xFF29213B, 0xFF171522}, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(card, 64, 64, paint);
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3);
        paint.setColor(0x3FFFFFFF);
        canvas.drawRoundRect(card, 64, 64, paint);
        paint.setStyle(Paint.Style.FILL);

        paint.setColor(0x22FFFFFF);
        canvas.drawCircle(875, 180, 245, paint);
        paint.setColor(accent);
        canvas.drawCircle(140, 1200, 210, paint);
        paint.setColor(0x18111218);
        canvas.drawCircle(140, 1200, 210, paint);

        String name = entry.name == null || entry.name.trim().isEmpty() ? "Мой чат" : entry.name.trim();
        paint.setColor(0xB8FFFFFF);
        paint.setTextSize(36);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        canvas.drawText("TELEGYOU  ·  STREAK", 104, 142, paint);

        drawPlane(canvas, accent, 540, 325, 1.0f, paint);
        paint.setColor(Color.WHITE);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.NORMAL));
        paint.setTextSize(128);
        canvas.drawText(String.valueOf(Math.max(0, entry.days)), WIDTH / 2f, 575, paint);
        paint.setTextSize(44);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        canvas.drawText(dayLabel(entry.days) + " вместе", WIDTH / 2f, 640, paint);
        paint.setTextSize(42);
        canvas.drawText(ellipsize(name, paint, WIDTH - 180), WIDTH / 2f, 725, paint);

        paint.setTextAlign(Paint.Align.LEFT);
        paint.setColor(0x99FFFFFF);
        paint.setTextSize(29);
        canvas.drawText("НАЧАЛО СЕРИИ", 112, 836, paint);
        paint.setColor(Color.WHITE);
        paint.setTextSize(38);
        String started = entry.startTime > 0
                ? new SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(new Date(entry.startTime)) : "—";
        canvas.drawText(started, 112, 890, paint);

        paint.setColor(0x99FFFFFF);
        paint.setTextSize(29);
        canvas.drawText("СООБЩЕНИЙ", 112, 990, paint);
        canvas.drawText("ОТВЕТОВ", 560, 990, paint);
        paint.setColor(Color.WHITE);
        paint.setTextSize(54);
        canvas.drawText(String.valueOf(stats == null ? entry.totalMsgs : stats.totalMsgs), 112, 1056, paint);
        canvas.drawText(String.valueOf(stats == null ? 0 : stats.replies), 560, 1056, paint);

        drawBars(canvas, daily, accent, paint);
        paint.setColor(0xB8FFFFFF);
        paint.setTextSize(25);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Локальная статистика · текст переписки не анализируется", WIDTH / 2f, 1240, paint);
        paint.setColor(0x70FFFFFF);
        paint.setTextSize(24);
        canvas.drawText("telegyou", WIDTH / 2f, 1290, paint);
        return bitmap;
    }

    private static String dayLabel(int days) {
        int lastTwo = days % 100;
        int last = days % 10;
        if (lastTwo >= 11 && lastTwo <= 14) return "дней";
        if (last == 1) return "день";
        if (last >= 2 && last <= 4) return "дня";
        return "дней";
    }

    private static String ellipsize(String value, Paint paint, float maxWidth) {
        if (paint.measureText(value) <= maxWidth) return value;
        String suffix = "…";
        int end = value.length();
        while (end > 1 && paint.measureText(value, 0, end) + paint.measureText(suffix) > maxWidth) end--;
        return value.substring(0, end) + suffix;
    }

    private static void drawPlane(Canvas canvas, int color, float cx, float cy, float scale, Paint paint) {
        Path path = new Path();
        path.moveTo(cx + 130 * scale, cy - 90 * scale);
        path.lineTo(cx - 145 * scale, cy - 5 * scale);
        path.lineTo(cx - 44 * scale, cy + 33 * scale);
        path.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        canvas.drawPath(path, paint);
        path.reset();
        path.moveTo(cx + 130 * scale, cy - 90 * scale);
        path.lineTo(cx - 44 * scale, cy + 33 * scale);
        path.lineTo(cx + 17 * scale, cy + 84 * scale);
        path.close();
        paint.setColor(0xFFE7DFFF);
        canvas.drawPath(path, paint);
        path.reset();
        path.moveTo(cx - 44 * scale, cy + 33 * scale);
        path.lineTo(cx - 7 * scale, cy + 127 * scale);
        path.lineTo(cx + 17 * scale, cy + 84 * scale);
        path.close();
        paint.setColor(0xFFBCA8F2);
        canvas.drawPath(path, paint);
    }

    private static void drawBars(Canvas canvas, int[] daily, int accent, Paint paint) {
        if (daily == null || daily.length == 0) return;
        int n = Math.min(14, daily.length);
        int max = 1;
        for (int i = daily.length - n; i < daily.length; i++) max = Math.max(max, daily[i]);
        float left = 560;
        float baseline = 1150;
        float barWidth = 18;
        float gap = 8;
        paint.setColor(0x35FFFFFF);
        canvas.drawRoundRect(new RectF(left, baseline - 94, WIDTH - 112, baseline), 16, 16, paint);
        for (int i = 0; i < n; i++) {
            int value = Math.max(0, daily[daily.length - n + i]);
            float h = Math.max(8, 82f * value / max);
            float x = left + 16 + i * (barWidth + gap);
            paint.setColor(i == n - 1 ? 0xAAFFFFFF : accent);
            canvas.drawRoundRect(new RectF(x, baseline - h - 6, x + barWidth, baseline - 6), 10, 10, paint);
        }
    }
}
