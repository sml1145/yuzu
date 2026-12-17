package com.yuqi.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 登录 / 注册（注册含图片验证码）。已登录用户不会进入本页（开屏直接分流）。 */
public class LoginActivity extends Activity {

    private EditText etUsername, etPassword, etCaptcha;
    private ImageView ivCaptcha;
    private LinearLayout captchaSection;
    private Button btnLogin;
    private TextView tvToggle, tvStatus, tvTitle;

    private boolean registerMode = false;
    private String captchaCode = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        etCaptcha = findViewById(R.id.et_captcha);
        ivCaptcha = findViewById(R.id.iv_captcha);
        captchaSection = findViewById(R.id.captcha_section);
        btnLogin = findViewById(R.id.btn_login);
        tvToggle = findViewById(R.id.tv_toggle);
        tvStatus = findViewById(R.id.tv_status);
        tvTitle = findViewById(R.id.login_title);

        refreshCaptcha();

        ivCaptcha.setOnClickListener(v -> refreshCaptcha());
        tvToggle.setOnClickListener(v -> switchMode());
        btnLogin.setOnClickListener(v -> submit());
    }

    private void refreshCaptcha() {
        CaptchaGenerator.Captcha c = CaptchaGenerator.generate();
        captchaCode = c.code;
        ivCaptcha.setImageBitmap(c.image);
        etCaptcha.setText("");
    }

    private void switchMode() {
        registerMode = !registerMode;
        if (registerMode) {
            tvTitle.setText("注册新账号");
            btnLogin.setText("注册");
            tvToggle.setText("已有账号？点击登录");
            captchaSection.setVisibility(View.VISIBLE);
        } else {
            tvTitle.setText("登录账号");
            btnLogin.setText("登录");
            tvToggle.setText("没有账号？点击注册");
            captchaSection.setVisibility(View.GONE);
        }
        tvStatus.setText("");
    }

    private void submit() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            tvStatus.setText("请填写用户名和密码");
            return;
        }
        if (registerMode) {
            String cap = etCaptcha.getText().toString().trim();
            if (cap.isEmpty() || !cap.equalsIgnoreCase(captchaCode)) {
                tvStatus.setText("图片验证码错误");
                refreshCaptcha();
                return;
            }
            doRegister(username, password);
        } else {
            doLogin(username, password);
        }
    }

    private void doRegister(String username, String password) {
        if (!isChineseOnly(username)) {
            tvStatus.setText("用户名只能使用中文");
            return;
        }
        if (username.length() < 2 || username.length() > 10) {
            tvStatus.setText("用户名需为 2-10 个中文字符");
            return;
        }
        if (password.length() < 4) {
            tvStatus.setText("密码至少 4 位");
            return;
        }
        setBusy(true);
        new Thread(() -> {
            try {
                String salt = Crypto.randomSalt();
                String hash = Crypto.sha256(salt + password);
                org.json.JSONObject r = CloudApi.register(username, hash, salt);
                runOnUiThread(() -> {
                    setBusy(false);
                    if (r.optBoolean("success")) {
                        Session.save(this, username, false);
                        Toast.makeText(this, "注册成功", Toast.LENGTH_SHORT).show();
                        enterMain();
                    } else {
                        tvStatus.setText(r.optString("error", "注册失败"));
                        refreshCaptcha();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setBusy(false);
                    tvStatus.setText("网络异常，请重试");
                });
            }
        }).start();
    }

    private void doLogin(String username, String password) {
        setBusy(true);
        new Thread(() -> {
            try {
                org.json.JSONObject saltResp = CloudApi.getSalt(username);
                if (!saltResp.optBoolean("success")) {
                    runOnUiThread(() -> {
                        setBusy(false);
                        tvStatus.setText("用户名或密码错误");
                    });
                    return;
                }
                String salt = saltResp.optString("salt");
                String hash = Crypto.sha256(salt + password);
                org.json.JSONObject r = CloudApi.login(username, hash);
                runOnUiThread(() -> {
                    setBusy(false);
                    if (r.optBoolean("success")) {
                        Session.save(this, username, r.optBoolean("is_planner"));
                        enterMain();
                    } else {
                        tvStatus.setText("用户名或密码错误");
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    setBusy(false);
                    tvStatus.setText("网络异常，请重试");
                });
            }
        }).start();
    }

    private void setBusy(boolean b) {
        btnLogin.setEnabled(!b);
        btnLogin.setText(b ? "处理中…" : (registerMode ? "注册" : "登录"));
    }

    /** 判断字符串是否全为中文（含中文标点则拒绝）。 */
    private boolean isChineseOnly(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '\u4e00' || c > '\u9fa5') return false;
        }
        return true;
    }

    private void enterMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
