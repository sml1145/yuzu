package com.yuqi.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;

import java.util.Random;

/** 生成注册用的图片验证码（4 位，含干扰线/噪点/旋转）。 */
public class CaptchaGenerator {

    public static class Captcha {
        public final String code;
        public final Bitmap image;

        Captcha(String c, Bitmap b) {
            code = c;
            image = b;
        }
    }

    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public static Captcha generate() {
        Random rnd = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            code.append(CHARS.charAt(rnd.nextInt(CHARS.length())));
        }
        int w = 300, h = 110;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 渐变底
        int[][] g = {{0xFF2A2050}, {0xFF3A2A6A}};
        Paint bg = new Paint();
        bg.setColor(0xFF241A45);
        c.drawRect(0, 0, w, h, bg);

        // 干扰线
        for (int i = 0; i < 6; i++) {
            p.setColor(0x55FFFFFF);
            p.setStrokeWidth(1.5f + rnd.nextFloat());
            c.drawLine(rnd.nextInt(w), rnd.nextInt(h), rnd.nextInt(w), rnd.nextInt(h), p);
        }
        // 噪点
        for (int i = 0; i < 90; i++) {
            p.setColor(0x66FFFFFF);
            c.drawCircle(rnd.nextInt(w), rnd.nextInt(h), 1.2f, p);
        }

        // 字符
        float charW = w / 5f;
        for (int i = 0; i < 4; i++) {
            float cx = charW * (i + 1);
            float cy = h / 2f + rnd.nextFloat() * 14 - 7;
            float angle = (rnd.nextFloat() - 0.5f) * 40f;
            int color = Color.HSVToColor(new float[]{rnd.nextFloat() * 360f, 0.45f, 0.95f});
            p.setColor(color);
            p.setTextSize(52 + rnd.nextFloat() * 10);
            p.setFakeBoldText(true);
            p.setTextAlign(Paint.Align.CENTER);
            c.save();
            c.rotate(angle, cx, cy);
            c.drawText(String.valueOf(code.charAt(i)), cx, cy, p);
            c.restore();
        }
        return new Captcha(code.toString(), bmp);
    }
}
