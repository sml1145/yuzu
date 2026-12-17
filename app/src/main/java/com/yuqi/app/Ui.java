package com.yuqi.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

/** 通用 UI 辅助。 */
public class Ui {
    public static void toast(Context c, String m) {
        Toast.makeText(c, m, Toast.LENGTH_SHORT).show();
    }

    public static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** 全屏展示一张已解码的图片。 */
    public static void showImage(Activity a, Bitmap bmp, String title) {
        if (bmp == null) return;
        Dialog d = new Dialog(a, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        ImageView iv = new ImageView(a);
        iv.setImageBitmap(bmp);
        iv.setBackgroundColor(Color.BLACK);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setOnClickListener(v -> d.dismiss());
        d.setContentView(iv);
        d.show();
    }

    /** 按作品 id 拉取全图并全屏展示。 */
    public static void viewFullImage(Activity a, long workId) {
        new Thread(() -> {
            try {
                JSONObject w = CloudApi.getWorkFull(workId);
                Bitmap b = ImageUtil.decode(w.optString("image_base64"));
                a.runOnUiThread(() -> {
                    if (b != null) showImage(a, b, w.optString("title", ""));
                    else toast(a, "图片加载失败");
                });
            } catch (Exception e) {
                a.runOnUiThread(() -> toast(a, "图片加载失败"));
            }
        }).start();
    }

    /** 圆形头像控件：有图显示圆形头像，无图显示首字符占位。 */
    public static View avatar(Context c, String username, String b64, int sizeDp) {
        int px = dp(c, sizeDp);
        FrameLayout box = new FrameLayout(c);

        Bitmap b = ImageUtil.decode(b64);
        ImageView iv = new ImageView(c);
        iv.setLayoutParams(new FrameLayout.LayoutParams(px, px));
        if (b != null) {
            iv.setImageBitmap(ImageUtil.circleCrop(b));
        } else {
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(0xFF7A5BD0);
            iv.setImageDrawable(gd);
        }
        box.addView(iv);

        if (b == null) {
            String ch = (username == null || username.isEmpty()) ? "?" : username.substring(0, 1);
            TextView t = new TextView(c);
            t.setText(ch);
            t.setTextColor(Color.WHITE);
            t.setTextSize(sizeDp * 0.42f);
            t.setGravity(Gravity.CENTER);
            t.setTypeface(null, Typeface.BOLD);
            box.addView(t, new FrameLayout.LayoutParams(px, px));
        }
        return box;
    }

    /** 圆形纯色图标（用于私信气泡等）。 */
    public static TextView roundBadge(Context c, String text, int color, int sizeDp) {
        int px = dp(c, sizeDp);
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(sizeDp * 0.5f);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(null, Typeface.BOLD);
        t.setMinWidth(px);
        t.setMinHeight(px);
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(color);
        t.setBackground(gd);
        return t;
    }
}
