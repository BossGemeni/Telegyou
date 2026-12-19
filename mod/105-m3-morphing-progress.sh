#!/bin/bash
# Replace indeterminate radial loaders with an M3 12-sided geometric morph when M3 mode is enabled.
set -e
python3 - <<'PY'
from pathlib import Path

p = Path("TMessagesProj/src/main/java/org/telegram/ui/Components/RadialProgressView.java")
s = p.read_text(encoding="utf-8")

if "telegyou:m3-morph-loader-import" not in s:
    anchor = "import android.graphics.Paint;\n"
    if s.count(anchor) != 1:
        raise SystemExit("105: RadialProgressView Paint import anchor is not unique")
    s = s.replace(anchor, anchor + "import android.graphics.Path; // telegyou:m3-morph-loader-import\n", 1)

if "telegyou:m3-morph-loader-fields" not in s:
    anchor = "    private final Theme.ResourcesProvider resourcesProvider;\n"
    fields = anchor + "    private final Path telegyouMorphPath = new Path(); // telegyou:m3-morph-loader-fields\n    private final Paint telegyouMorphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);\n    private float telegyouMorphPhase;\n"
    if s.count(anchor) != 1:
        raise SystemExit("105: RadialProgressView field anchor is not unique")
    s = s.replace(anchor, fields, 1)

if "telegyouMorphPhase = (telegyouMorphPhase" not in s:
    anchor = "    private void updateAnimation(long dt) {\n        radOffset += 360 * dt / rotationTime;\n"
    replacement = "    private void updateAnimation(long dt) {\n        telegyouMorphPhase = (telegyouMorphPhase + dt / 1650f) % 1f;\n        radOffset += 360 * dt / rotationTime;\n"
    if s.count(anchor) != 1:
        raise SystemExit("105: RadialProgressView animation anchor is not unique")
    s = s.replace(anchor, replacement, 1)

old_draw_arc = """        cicleRect.set(x, y, x + size, y + size);
        canvas.drawArc(cicleRect, radOffset, drawingCircleLenght = currentCircleLength, false, progressPaint);
        updateAnimation();"""
new_draw_arc = """        cicleRect.set(x, y, x + size, y + size);
        drawingCircleLenght = currentCircleLength;
        if (org.telegram.messenger.TelegyouExpressive.design() && noProgress) {
            drawTelegyouMorph(canvas, cicleRect.centerX(), cicleRect.centerY());
        } else {
            canvas.drawArc(cicleRect, radOffset, drawingCircleLenght, false, progressPaint);
        }
        updateAnimation();"""
if "telegyou:m3-morph-loader-view" not in s:
    if s.count(old_draw_arc) != 1:
        raise SystemExit("105: RadialProgressView onDraw arc anchor is not unique")
    s = s.replace(old_draw_arc, new_draw_arc.replace("        drawingCircleLenght = currentCircleLength;", "        drawingCircleLenght = currentCircleLength; // telegyou:m3-morph-loader-view"), 1)

old_direct_draw = """        cicleRect.set(cx - size / 2f, cy - size / 2f, cx + size / 2f, cy +  size / 2f);
        canvas.drawArc(cicleRect, radOffset, drawingCircleLenght = currentCircleLength, false, progressPaint);
        updateAnimation();"""
new_direct_draw = """        cicleRect.set(cx - size / 2f, cy - size / 2f, cx + size / 2f, cy + size / 2f);
        drawingCircleLenght = currentCircleLength;
        if (org.telegram.messenger.TelegyouExpressive.design() && noProgress) {
            drawTelegyouMorph(canvas, cx, cy);
        } else {
            canvas.drawArc(cicleRect, radOffset, drawingCircleLenght, false, progressPaint);
        }
        updateAnimation();"""
if "telegyou:m3-morph-loader-direct" not in s:
    if s.count(old_direct_draw) != 1:
        raise SystemExit("105: RadialProgressView draw(Canvas,cx,cy) arc anchor is not unique")
    s = s.replace(old_direct_draw, new_direct_draw.replace("        drawingCircleLenght = currentCircleLength;", "        drawingCircleLenght = currentCircleLength; // telegyou:m3-morph-loader-direct"), 1)

if "private void drawTelegyouMorph" not in s:
    anchor = "    public boolean isCircle() {"
    method = """    /** Dynamic M3 Expressive cookie-to-circle morph used only for indeterminate loading. */
    private void drawTelegyouMorph(Canvas canvas, float cx, float cy) {
        final int steps = 96;
        final float radius = Math.max(1f, size * 0.43f);
        final float morph = (float) (0.5 - 0.5 * Math.cos(telegyouMorphPhase * Math.PI * 2));
        final float rotation = radOffset + telegyouMorphPhase * 360f;
        telegyouMorphPath.rewind();
        for (int i = 0; i <= steps; i++) {
            double a = i * Math.PI * 2 / steps;
            float cookie = (float) (0.885 + 0.115 * Math.cos(12 * a));
            float r = radius * (1f - morph + morph * cookie);
            double angle = a + Math.toRadians(rotation);
            float px = cx + r * (float) Math.cos(angle);
            float py = cy + r * (float) Math.sin(angle);
            if (i == 0) telegyouMorphPath.moveTo(px, py); else telegyouMorphPath.lineTo(px, py);
        }
        telegyouMorphPath.close();
        telegyouMorphPaint.setStyle(Paint.Style.FILL);
        telegyouMorphPaint.setColor(org.telegram.messenger.TelegyouExpressive.palette().primary);
        telegyouMorphPaint.setAlpha(progressPaint.getAlpha());
        canvas.drawPath(telegyouMorphPath, telegyouMorphPaint);
    }

"""
    if s.count(anchor) != 1:
        raise SystemExit("105: RadialProgressView isCircle anchor is not unique")
    s = s.replace(anchor, method + anchor, 1)

p.write_text(s, encoding="utf-8")
# Telegram's reusable CircularProgressDrawable feeds many async actions and cells; morph it too.
circular = Path("TMessagesProj/src/main/java/org/telegram/ui/Components/CircularProgressDrawable.java")
cs = circular.read_text(encoding="utf-8")
if "telegyou:m3-circular-morph-import" not in cs:
    anchor = "import org.telegram.messenger.AndroidUtilities;\n"
    if cs.count(anchor) != 1:
        raise SystemExit("105: CircularProgressDrawable import anchor is not unique")
    cs = cs.replace(anchor, anchor + "import org.telegram.messenger.TelegyouExpressive; // telegyou:m3-circular-morph-import\n", 1)
if "telegyou:m3-circular-morph-fields" not in cs:
    anchor = "    private final RectF bounds = new RectF();\n"
    fields = anchor + "    private final android.graphics.Path telegyouMorphPath = new android.graphics.Path(); // telegyou:m3-circular-morph-fields\n    private final Paint telegyouMorphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);\n"
    if cs.count(anchor) != 1:
        raise SystemExit("105: CircularProgressDrawable field anchor is not unique")
    cs = cs.replace(anchor, fields, 1)
old = """        updateSegment();
        canvas.drawArc(
            bounds,
            angleOffset + segment[0],
            segment[1] - segment[0],
            false,
            paint
        );
        invalidateSelf();"""
new = """        updateSegment();
        if (TelegyouExpressive.design()) {
            drawTelegyouMorph(canvas);
        } else {
            canvas.drawArc(
                bounds,
                angleOffset + segment[0],
                segment[1] - segment[0],
                false,
                paint
            );
        }
        invalidateSelf();"""
if "telegyou:m3-circular-morph-draw" not in cs:
    if cs.count(old) != 1:
        raise SystemExit("105: CircularProgressDrawable draw anchor is not unique")
    cs = cs.replace(old, new.replace("        if (TelegyouExpressive.design()) {", "        if (TelegyouExpressive.design()) { // telegyou:m3-circular-morph-draw"), 1)
if "private void drawTelegyouMorph(Canvas canvas)" not in cs:
    anchor = "    public void reset() {"
    method = """    private void drawTelegyouMorph(Canvas canvas) {
        final int steps = 72;
        final float cx = bounds.centerX();
        final float cy = bounds.centerY();
        final float radius = Math.min(bounds.width(), bounds.height()) * 0.48f;
        final float phase = (SystemClock.elapsedRealtime() - start) / 1650f;
        final float morph = (float) (0.5 - 0.5 * Math.cos(phase * Math.PI * 2));
        telegyouMorphPath.rewind();
        for (int i = 0; i <= steps; i++) {
            double a = i * Math.PI * 2 / steps;
            float cookie = (float) (0.885 + 0.115 * Math.cos(12 * a));
            float r = radius * (1f - morph + morph * cookie);
            double angle = a + Math.toRadians(angleOffset + phase * 360f);
            float x = cx + r * (float) Math.cos(angle);
            float y = cy + r * (float) Math.sin(angle);
            if (i == 0) telegyouMorphPath.moveTo(x, y); else telegyouMorphPath.lineTo(x, y);
        }
        telegyouMorphPath.close();
        telegyouMorphPaint.setStyle(Paint.Style.FILL);
        telegyouMorphPaint.setColor(paint.getColor());
        telegyouMorphPaint.setAlpha(paint.getAlpha());
        canvas.drawPath(telegyouMorphPath, telegyouMorphPaint);
    }

"""
    if cs.count(anchor) != 1:
        raise SystemExit("105: CircularProgressDrawable reset anchor is not unique")
    cs = cs.replace(anchor, method + anchor, 1)
circular.write_text(cs, encoding="utf-8")
print("105: M3 Expressive geometric morph installed for indeterminate progress")
PY
