package com.yuqi.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import java.util.Random;

/**
 * 动态花纹背景：深蓝到紫的渐变 + 流动的半透明波浪 + 星光闪烁。
 * 每个页面都铺一层此背景，达到「动态花纹」效果。
 */
public class PatternBackgroundView extends View {
    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sparklePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gradPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random(42);
    private long start = System.currentTimeMillis();
    private boolean running = true;
    private float[] sparkX, sparkY, sparkR, sparkPhase;

    public PatternBackgroundView(Context c) {
        this(c, null);
    }

    public PatternBackgroundView(Context c, AttributeSet attrs) {
        this(c, attrs, 0);
    }

    public PatternBackgroundView(Context c, AttributeSet attrs, int defStyleAttr) {
        super(c, attrs, defStyleAttr);
        wavePaint.setStyle(Paint.Style.STROKE);
        wavePaint.setStrokeWidth(2.5f);
        int n = 26;
        sparkX = new float[n];
        sparkY = new float[n];
        sparkR = new float[n];
        sparkPhase = new float[n];
        for (int i = 0; i < n; i++) {
            sparkX[i] = rnd.nextFloat();
            sparkY[i] = rnd.nextFloat();
            sparkR[i] = 2f + rnd.nextFloat() * 3.5f;
            sparkPhase[i] = rnd.nextFloat() * 6.28f;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float t = (System.currentTimeMillis() - start) / 1000f;

        // 基础渐变
        if (gradPaint.getShader() == null) {
            gradPaint.setShader(new LinearGradient(0, 0, 0, h,
                    new int[]{0xFF1A1030, 0xFF241545, 0xFF0E1030},
                    new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP));
        }
        canvas.drawRect(0, 0, w, h, gradPaint);

        // 流动波浪（几组不同相位/颜色的半透明曲线）
        float[][] cols = {
                {0x40, 0xD8A7FF}, {0x30, 0x7B5BD6}, {0x26, 0xF5C56B}, {0x30, 0x5BD6C5}
        };
        for (int k = 0; k < cols.length; k++) {
            int alpha = (int) cols[k][0];
            int color = (int) cols[k][1];
            float speed = 0.35f + k * 0.12f;
            float baseY = h * (0.15f + k * 0.22f);
            float amp = h * 0.05f;
            float freq = 0.006f + k * 0.0015f;
            wavePaint.setColor((alpha << 24) | color);
            Path path = new Path();
            float firstX = -20;
            float firstY = baseY + (float) Math.sin(t * speed + k) * amp;
            path.moveTo(firstX, firstY);
            for (int x = 0; x <= w + 20; x += 12) {
                float y = baseY + (float) Math.sin(x * freq + t * speed + k * 1.3f) * amp;
                path.lineTo(x, y);
            }
            canvas.drawPath(path, wavePaint);
        }

        // 星光闪烁
        for (int i = 0; i < sparkX.length; i++) {
            float cx = sparkX[i] * w;
            float cy = sparkY[i] * h;
            float tw = 0.4f + 0.6f * (0.5f + 0.5f * (float) Math.sin(t * 1.6f + sparkPhase[i]));
            sparklePaint.setColor((int) (255 * tw) << 24 | 0xFFFFFF);
            float r = sparkR[i];
            canvas.drawCircle(cx, cy, r, sparklePaint);
        }

        if (running) postInvalidateOnAnimation();
    }

    public void stop() {
        running = false;
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        running = false;
    }
}
