package com.yuqi.app;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Base64;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;

/** 开屏：3 秒动效 + 版本比对 + 自动更新（进度条）+ 登录态分流。 */
public class SplashActivity extends Activity {

    private boolean updating = false;
    private boolean updateCheckDone = false;
    private boolean updateNeeded = false;
    private boolean navigating = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private LinearLayout updatePanel;
    private ProgressBar progress;
    private TextView updateText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        TextView slogan1 = findViewById(R.id.splash_slogan1);
        TextView slogan2 = findViewById(R.id.splash_slogan2);
        View glowLine = findViewById(R.id.splash_glow_line);
        TextView disclaimer = findViewById(R.id.splash_disclaimer);
        updatePanel = findViewById(R.id.update_panel);
        progress = findViewById(R.id.update_progress);
        updateText = findViewById(R.id.update_text);

        // 开屏动效：两行标语依次浮现 + 光带展开 + 呼吸光晕
        slogan1.setAlpha(0f);
        slogan1.setScaleX(0.7f);
        slogan1.setScaleY(0.7f);
        slogan1.setTranslationY(44f);
        slogan2.setAlpha(0f);
        slogan2.setScaleX(0.7f);
        slogan2.setScaleY(0.7f);
        slogan2.setTranslationY(44f);
        glowLine.setAlpha(0f);
        glowLine.setScaleX(0.15f);
        disclaimer.setAlpha(0f);

        slogan1.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setDuration(760).setInterpolator(new DecelerateInterpolator()).start();
        slogan2.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                .setStartDelay(280).setDuration(760).setInterpolator(new DecelerateInterpolator()).start();
        glowLine.animate().alpha(1f).scaleX(1f)
                .setStartDelay(560).setDuration(640).setInterpolator(new DecelerateInterpolator()).start();
        disclaimer.animate().alpha(1f).setStartDelay(1000).setDuration(900).start();

        handler.postDelayed(() -> {
            ObjectAnimator breath = ObjectAnimator.ofFloat(glowLine, "alpha", 1f, 0.3f, 1f);
            breath.setDuration(2000);
            breath.setRepeatCount(ValueAnimator.INFINITE);
            breath.start();
        }, 1700);

        // 开屏即开始比对版本
        checkUpdate();

        handler.postDelayed(this::navigate, 3200);
    }

    private void checkUpdate() {
        new Thread(() -> {
            boolean need = false;
            try {
                String cloud = CloudApi.getCloudVersion();
                String local = BuildConfig.VERSION_NAME;
                need = cloud != null && Crypto.compareVersion(cloud, local) > 0;
            } catch (Exception ignored) {
            }
            final boolean fNeed = need;
            runOnUiThread(() -> {
                updateNeeded = fNeed;
                updateCheckDone = true;
                if (fNeed) startUpdate();
            });
        }).start();
    }

    private void startUpdate() {
        if (updating) return;
        updating = true;
        updatePanel.setVisibility(View.VISIBLE);
        updateText.setText("发现新版本，正在下载…");
        new Thread(() -> {
            try {
                String b64 = CloudApi.downloadApkBase64((done, total) -> {
                    final int pct = total > 0 ? (int) (done * 100 / total) : 0;
                    runOnUiThread(() -> {
                        progress.setProgress(pct);
                        updateText.setText("正在下载更新 " + pct + "%");
                    });
                });
                byte[] apk = Base64.decode(b64, Base64.NO_WRAP);
                File dir = new File(getCacheDir(), "apk");
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, "yuqi.apk");
                FileOutputStream fos = new FileOutputStream(f);
                fos.write(apk);
                fos.close();
                runOnUiThread(() -> installApk(f));
            } catch (Exception e) {
                runOnUiThread(() -> {
                    updateText.setText("更新失败，稍后重试");
                    updating = false;
                    navigate();
                });
            }
        }).start();
    }

    private void installApk(File f) {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "请先允许“安装未知应用”，再重新打开", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "请在设置中允许安装未知应用", Toast.LENGTH_LONG).show();
            }
            updating = false;
            navigate();
            return;
        }
        Uri uri = Uri.parse("content://" + ApkFileProvider.AUTHORITY + "/yuqi.apk");
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            startActivity(i);
        } catch (Exception e) {
            updateText.setText("无法安装，请手动安装");
        }
        updating = false;
        navigate();
    }

    private void navigate() {
        if (navigating) return;
        if (updating) return;
        if (!updateCheckDone) {
            handler.postDelayed(this::navigate, 400);
            return;
        }
        navigating = true;
        Intent i;
        if (Session.isLoggedIn(this)) {
            i = new Intent(this, MainActivity.class);
        } else {
            i = new Intent(this, LoginActivity.class);
        }
        startActivity(i);
        finish();
    }
}
