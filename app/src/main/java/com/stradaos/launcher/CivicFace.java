package com.stradaos.launcher;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Instrumentos de la tarjeta del vehículo y su miniatura en Personalización. */
final class CivicFace extends View implements Obd.Listener {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF rect = new RectF();
    private final boolean pulse, preview, mph, showSpeed;
    private final Bitmap photo;
    private final int ink, muted, accent, track, base;
    private int speed = -1;
    private boolean obd;

    CivicFace(Context ctx, int face, boolean preview, boolean day, boolean mph, boolean showSpeed, Bitmap photo) {
        super(ctx);
        this.preview = preview;
        this.mph = mph;
        this.showSpeed = showSpeed;
        this.photo = photo;
        pulse = face == 1;
        base = pulse ? (day ? 0xfffff3e8 : 0xff211b22) : (day ? 0xffe0f6f1 : 0xff092e32);
        ink = day ? 0xff151f29 : 0xfffafafa;
        muted = day ? 0xff455562 : 0xffbdcbd1;
        accent = pulse ? (day ? 0xffb53609 : 0xffff9254) : (day ? 0xff006859 : 0xff66efd4);
        track = day ? 0x24000000 : 0x30ffffff;
        setContentDescription(pulse ? "Civic Pulso" : "Civic Brisa");
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!preview) Obd.addListener(this);
    }
    @Override protected void onDetachedFromWindow() {
        if (!preview) Obd.removeListener(this);
        super.onDetachedFromWindow();
    }
    @Override public void onObd() { postInvalidate(); }

    void speed(int value, boolean fromObd) {
        if (speed == value && obd == fromObd) return;
        speed = value;
        obd = fromObd;
        invalidate();
    }

    private void label(Canvas c, String text, float x, float y, float size, int color, float width) {
        p.setColor(color);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(size);
        float w = p.measureText(text);
        if (w > width) p.setTextSize(size * width / w);
        c.drawText(text, x, y, p);
    }

    private String value(String key, String example) {
        return preview ? example : ObdBar.value(key);
    }

    private void metric(Canvas c, String title, String key, String example, float x) {
        label(c, title, x, 306, 12, muted, 128);
        label(c, value(key, example), x, 338, 29, ink, 124);
        label(c, ObdBar.unitOf(key), x, 359, 14, accent, 124);
    }

    @Override protected void onDraw(Canvas c) {
        float scale = Math.min(getWidth()/300f, getHeight()/380f);
        if (scale <= 0) return;
        rect.set(0, 0, getWidth(), getHeight());
        p.setColor(base);
        c.drawRoundRect(rect, 18*scale, 18*scale, p);
        c.save();
        c.translate((getWidth()-300*scale)/2, (getHeight()-380*scale)/2);
        c.scale(scale, scale);
        String gear = value("gear", "D4");
        String rpm = value("rpm", "2350");
        float fraction = preview ? .294f : "—".equals(rpm) || !Obd.RPM.has() ? 0 :
            Math.max(0, Math.min(1, Obd.RPM.value / 8000f));
        String number = !showSpeed ? gear : preview ? (mph ? "45" : "72") : speed < 0 ? "—" : String.valueOf(speed);
        String unit = !showSpeed ? "MARCHA EST." : (mph ? "mph" : "km/h") +
            (preview || speed >= 0 ? (preview || obd ? "   OBD" : "   GPS") : "");
        label(c, pulse ? "C I V I C    /    P U L S O" : "C I V I C    /    B R I S A", 150, 28, 14, accent, 250);
        if (pulse) {
            rect.set(33, 53, 267, 287);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(14);
            for (int i = 0; i < 48; i++) {
                p.setColor(i < fraction*48 ? (i >= 39 ? 0xffff5149 : accent) : track);
                c.drawArc(rect, 145+i*5.2f, 4, false, p);
            }
            p.setStyle(Paint.Style.FILL);
            label(c, rpm + " RPM", 150, 111, 17, accent, 160);
            label(c, number, 150, 191, 86, ink, 188);
            label(c, unit, 150, 216, 15, muted, 166);
            if (showSpeed) label(c, "MARCHA EST.   " + gear, 150, 262, 18, accent, 180);
            metric(c, "REFRIGERANTE", "coolant", "89", 75);
        } else {
            if (photo != null && !photo.isRecycled()) {
                float fit = Math.min(148f/photo.getWidth(), 160f/photo.getHeight());
                float w = fit*photo.getWidth(), h = fit*photo.getHeight();
                rect.set(213-w/2, 125-h/2, 213+w/2, 125+h/2);
                p.setColor(Color.WHITE);
                c.drawBitmap(photo, null, rect, p);
            }
            float x = photo == null ? 150 : 74;
            label(c, number, x, 146, 70, ink, 125);
            label(c, unit, x, 173, 14, muted, 124);
            label(c, rpm + " RPM", 78, 231, 16, ink, 130);
            if (showSpeed) label(c, "EST.   " + gear, 226, 231, 17, accent, 108);
            for (int i = 0; i < 32; i++) {
                p.setColor(i < fraction*32 ? accent : track);
                rect.set(23+i*8, 246, 29+i*8, 263);
                c.drawRoundRect(rect, 2, 2, p);
            }
            metric(c, "PROMEDIO", "avg", "13.4", 75);
        }
        p.setColor(track);
        c.drawRect(149, 298, 151, 358, p);
        metric(c, "INSTANTÁNEO", "cons", "15.2", 225);
        c.restore();
    }
}
