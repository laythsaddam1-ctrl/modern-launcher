package com.noor.tv;

import android.content.Context;
import android.graphics.*;
import android.view.View;

import java.util.Random;

/** Hand-drawn background: sky by time of day, mosque skyline, Ramadan lanterns. */
public class SkyView extends View {
    public static final int DAWN = 0, DAY = 1, DUSK = 2, NIGHT = 3;
    private static final int[][] SKY = {
        {0xFF1B2A4A, 0xFFC9806B}, {0xFF1F5F8F, 0xFF8CC3D9},
        {0xFF2B2350, 0xFFD98A52}, {0xFF050B18, 0xFF142C47}};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int phase = NIGHT;
    private boolean ramadan;

    public SkyView(Context c) { super(c); }

    public void set(int newPhase, boolean isRamadan) {
        if (newPhase == phase && isRamadan == ramadan) return;
        phase = newPhase;
        ramadan = isRamadan;
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        paint.setShader(new LinearGradient(0, 0, 0, h, SKY[phase][0], SKY[phase][1], Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
        if (phase == NIGHT || phase == DAWN) {
            Random r = new Random(7);
            paint.setColor(0x99FFFFFF);
            for (int i = 0; i < 90; i++) c.drawCircle(r.nextFloat() * w, r.nextFloat() * h * 0.6f, h * 0.0015f + r.nextFloat() * h * 0.0015f, paint);
        }
        paint.setColor(phase == DAY ? 0x66FFF3C4 : 0x66F4F1DE);
        c.drawCircle(w * 0.3f, h * 0.17f, h * 0.05f, paint);

        paint.setColor(0x80030A14);
        float base = h * 0.82f;
        c.drawRect(0, base, w, h, paint);
        dome(c, w * 0.20f, base, h * 0.13f);
        dome(c, w * 0.31f, base, h * 0.07f);
        dome(c, w * 0.10f, base, h * 0.07f);
        minaret(c, w * 0.045f, base, h * 0.40f, h);
        minaret(c, w * 0.365f, base, h * 0.33f, h);

        if (ramadan) {
            for (int i = 0; i < 6; i++) lantern(c, w * (0.36f + i * 0.06f), h * (0.07f + (i % 2) * 0.04f), h * 0.02f);
        }
    }

    private void dome(Canvas c, float x, float base, float r) {
        c.drawRect(x - r, base - r * 0.6f, x + r, base, paint);
        Path p = new Path();
        p.moveTo(x - r, base - r * 0.6f);
        p.cubicTo(x - r, base - r * 1.5f, x - r * 0.2f, base - r * 1.5f, x, base - r * 2f);
        p.cubicTo(x + r * 0.2f, base - r * 1.5f, x + r, base - r * 1.5f, x + r, base - r * 0.6f);
        p.close();
        c.drawPath(p, paint);
    }

    private void minaret(Canvas c, float x, float base, float height, float h) {
        float half = h * 0.012f;
        c.drawRect(x - half, base - height, x + half, base, paint);
        c.drawRect(x - half * 2, base - height * 0.75f, x + half * 2, base - height * 0.72f, paint);
        Path p = new Path();
        p.moveTo(x - half * 1.6f, base - height);
        p.lineTo(x, base - height - h * 0.06f);
        p.lineTo(x + half * 1.6f, base - height);
        p.close();
        c.drawPath(p, paint);
    }

    private void lantern(Canvas c, float x, float y, float s) {
        paint.setColor(0x88F2C76B);
        c.drawRect(x - 1, 0, x + 1, y, paint);
        paint.setColor(0xDDF2C76B);
        Path p = new Path();
        p.moveTo(x, y);
        p.lineTo(x + s, y + s);
        p.lineTo(x + s * 0.7f, y + s * 2.6f);
        p.lineTo(x - s * 0.7f, y + s * 2.6f);
        p.lineTo(x - s, y + s);
        p.close();
        c.drawPath(p, paint);
    }
}
