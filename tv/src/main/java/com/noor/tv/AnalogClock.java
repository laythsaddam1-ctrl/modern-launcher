package com.noor.tv;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Gold-rimmed analog clock with Arabic numerals. */
public class AnalogClock extends View {
    private static final String[] NUMBERS = {"١٢", "١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "١٠", "١١"};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int hour, minute, second;

    public AnalogClock(Context c) { super(c); }

    public void set(int h, int m, int s) {
        hour = h;
        minute = m;
        second = s;
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float x = getWidth() / 2f, y = getHeight() / 2f, r = Math.min(x, y) * 0.95f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x99050B18);
        c.drawCircle(x, y, r, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xFFF2C76B);
        paint.setStrokeWidth(r * 0.035f);
        c.drawCircle(x, y, r, paint);
        paint.setStrokeWidth(r * 0.008f);
        c.drawCircle(x, y, r * 0.92f, paint);

        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 60; i++) {
            if (i % 5 == 0) continue;
            double a = Math.toRadians(i * 6);
            c.drawCircle(x + (float) Math.sin(a) * r * 0.86f, y - (float) Math.cos(a) * r * 0.86f, r * 0.007f, paint);
        }
        paint.setTextSize(r * 0.13f);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(Color.WHITE);
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(i * 30);
            c.drawText(NUMBERS[i], x + (float) Math.sin(a) * r * 0.76f,
                    y - (float) Math.cos(a) * r * 0.76f - (paint.ascent() + paint.descent()) / 2, paint);
        }
        hand(c, x, y, (hour % 12) * 30 + minute * 0.5f, r * 0.45f, r * 0.05f, Color.WHITE);
        hand(c, x, y, minute * 6 + second * 0.1f, r * 0.66f, r * 0.032f, Color.WHITE);
        hand(c, x, y, second * 6, r * 0.72f, r * 0.012f, 0xFFF2C76B);
        paint.setColor(0xFFF2C76B);
        c.drawCircle(x, y, r * 0.05f, paint);
    }

    private void hand(Canvas c, float x, float y, float degrees, float length, float width, int color) {
        double a = Math.toRadians(degrees);
        paint.setColor(color);
        paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(x, y, x + (float) Math.sin(a) * length, y - (float) Math.cos(a) * length, paint);
    }
}
