package com.yuqi.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** 个人主页：居中头像(可上传) + 用户名 + 关注/粉丝数 + 我的收藏 + 解锁策划/审核 + 底部策划卡片 + 私信气泡。 */
public class ProfilePage extends FrameLayout {

    public static final int REQ_AVATAR_PERMISSION = 2003;
    public static final int REQ_PICK_AVATAR = 2004;

    private final Activity activity;
    private final FrameLayout avatarBox;
    private final TextView usernameView;
    private final TextView plannerBadge;
    private final TextView tvFollowing, tvFollowers;
    private final LinearLayout unlockSection;
    private final EditText etCode;
    private final TextView btnReview;
    private final LinearLayout plannerCard;

    public ProfilePage(Activity a) {
        super(a);
        this.activity = a;

        addView(new PatternBackgroundView(a), new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        ScrollView scroll = new ScrollView(a);
        scroll.setFillViewport(true);
        addView(scroll, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(30), dp(24), dp(30));
        scroll.addView(root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        // 顶栏：标题 + 右上角私信气泡
        LinearLayout top = new LinearLayout(a);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(a);
        title.setText("我的");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        top.addView(title, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView bubble = Ui.roundBadge(a, "✉", 0xFF7A5BD0, 44);
        bubble.setOnClickListener(v -> activity.startActivity(new Intent(activity, MessagesActivity.class)));
        top.addView(bubble);
        root.addView(top);

        // 头像（居中，可点击上传）
        LinearLayout avatarWrap = new LinearLayout(a);
        avatarWrap.setOrientation(LinearLayout.VERTICAL);
        avatarWrap.setGravity(Gravity.CENTER_HORIZONTAL);
        avatarWrap.setPadding(0, dp(18), 0, 0);
        avatarBox = new FrameLayout(a);
        avatarBox.setOnClickListener(v -> onClickAvatar());
        avatarWrap.addView(avatarBox, new LinearLayout.LayoutParams(dp(96), dp(96)));
        root.addView(avatarWrap);

        // 用户名
        usernameView = new TextView(a);
        usernameView.setText("");
        usernameView.setTextColor(Color.WHITE);
        usernameView.setTextSize(22);
        usernameView.setTypeface(null, Typeface.BOLD);
        usernameView.setGravity(Gravity.CENTER);
        usernameView.setPadding(0, dp(12), 0, 0);
        root.addView(usernameView);

        plannerBadge = new TextView(a);
        plannerBadge.setText("策划身份");
        plannerBadge.setTextColor(0xFFF5C56B);
        plannerBadge.setTextSize(13);
        plannerBadge.setGravity(Gravity.CENTER);
        plannerBadge.setVisibility(View.GONE);
        root.addView(plannerBadge);

        // 关注 / 粉丝数
        LinearLayout counts = new LinearLayout(a);
        counts.setOrientation(LinearLayout.HORIZONTAL);
        counts.setGravity(Gravity.CENTER);
        counts.setPadding(0, dp(10), 0, dp(6));
        tvFollowing = makeCount("0 关注", v -> openFollowList(false));
        tvFollowers = makeCount("0 粉丝", v -> openFollowList(true));
        counts.addView(tvFollowing);
        counts.addView(tvFollowers);
        root.addView(counts);

        // 我的收藏
        root.addView(makeBtn("我的收藏", v -> activity.startActivity(new Intent(activity, FavoritesActivity.class))));

        // 解锁策划
        unlockSection = new LinearLayout(a);
        unlockSection.setOrientation(LinearLayout.VERTICAL);
        unlockSection.setPadding(0, dp(6), 0, 0);
        TextView hint = new TextView(a);
        hint.setText("输入代码解锁策划身份");
        hint.setTextColor(0xFF9B9BC0);
        hint.setTextSize(13);
        unlockSection.addView(hint);
        etCode = new EditText(a);
        etCode.setHint("解锁代码");
        etCode.setTextColor(Color.WHITE);
        etCode.setHintTextColor(0x77FFFFFF);
        etCode.setSingleLine(true);
        etCode.setBackgroundResource(R.drawable.bg_input);
        etCode.setPadding(dp(18), 0, dp(18), 0);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(50));
        elp.topMargin = dp(8);
        unlockSection.addView(etCode, elp);
        unlockSection.addView(makeBtn("解锁策划", v -> doUnlock()));
        root.addView(unlockSection);

        // 作品审核（策划专属）
        btnReview = makeBtn("作品审核", v -> activity.startActivity(new Intent(activity, ReviewActivity.class)));
        btnReview.setVisibility(View.GONE);
        root.addView(btnReview);

        // 退出登录
        root.addView(makeDangerBtn("退出登录", v -> {
            Session.clear(activity);
            Intent i = new Intent(activity, LoginActivity.class);
            activity.startActivity(i);
            activity.finish();
        }));

        // 底部策划卡片
        plannerCard = new LinearLayout(a);
        plannerCard.setOrientation(LinearLayout.VERTICAL);
        plannerCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(dp(16));
        cardBg.setColor(0xCC1A1A30);
        plannerCard.setBackground(cardBg);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        clp.topMargin = dp(22);
        plannerCard.setLayoutParams(clp);
        root.addView(plannerCard);
    }

    private TextView makeCount(String text, View.OnClickListener l) {
        TextView t = new TextView(activity);
        t.setText(text);
        t.setTextColor(0xFFD8A7FF);
        t.setTextSize(15);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(dp(16), dp(6), dp(16), dp(6));
        t.setOnClickListener(l);
        return t;
    }

    private TextView makeBtn(String text, View.OnClickListener l) {
        TextView b = new TextView(activity);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(16);
        b.setTypeface(null, Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackgroundResource(R.drawable.bg_button);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(52));
        lp.topMargin = dp(14);
        b.setLayoutParams(lp);
        b.setOnClickListener(l);
        return b;
    }

    private TextView makeDangerBtn(String text, View.OnClickListener l) {
        TextView b = new TextView(activity);
        b.setText(text);
        b.setTextColor(0xFFFFB0B0);
        b.setTextSize(15);
        b.setGravity(Gravity.CENTER);
        b.setBackgroundResource(R.drawable.bg_panel);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(50));
        lp.topMargin = dp(18);
        b.setLayoutParams(lp);
        b.setOnClickListener(l);
        return b;
    }

    private void openFollowList(boolean followers) {
        String me = Session.username(getContext());
        if (me == null) return;
        Intent i = new Intent(activity, FollowListActivity.class);
        i.putExtra("username", me);
        i.putExtra("followers", followers);
        activity.startActivity(i);
    }

    /** 进入/切换到此页时刷新。 */
    public void onShow() {
        String u = Session.username(getContext());
        usernameView.setText(u == null ? "" : u);
        boolean planner = Session.isPlanner(getContext());
        plannerBadge.setVisibility(planner ? View.VISIBLE : View.GONE);
        unlockSection.setVisibility(planner ? View.GONE : View.VISIBLE);
        btnReview.setVisibility(planner ? View.VISIBLE : View.GONE);
        loadProfile();
        loadPlannerCard();
    }

    private void loadProfile() {
        String me = Session.username(getContext());
        if (me == null) return;
        new Thread(() -> {
            try {
                org.json.JSONObject p = CloudApi.getUserProfile(me, me);
                final String avatar = p.optString("avatar", "");
                final int fc = p.optInt("follower_count");
                final int gc = p.optInt("following_count");
                activity.runOnUiThread(() -> {
                    setAvatar(avatar);
                    tvFollowers.setText(fc + " 粉丝");
                    tvFollowing.setText(gc + " 关注");
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void setAvatar(String b64) {
        avatarBox.removeAllViews();
        avatarBox.addView(Ui.avatar(getContext(), Session.username(getContext()), b64, 96),
                new FrameLayout.LayoutParams(dp(96), dp(96)));
    }

    private void loadPlannerCard() {
        String me = Session.username(getContext());
        new Thread(() -> {
            try {
                org.json.JSONObject p = CloudApi.getPlanner(me);
                if (!p.optBoolean("success")) return;
                final String uname = p.optString("username", "");
                final String avatar = p.optString("avatar", "");
                final boolean followed = p.optBoolean("is_following");
                activity.runOnUiThread(() -> buildPlannerCard(uname, avatar, followed));
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void buildPlannerCard(String uname, String avatar, boolean followed) {
        plannerCard.removeAllViews();
        String me = Session.username(getContext());

        // 标题
        TextView label = new TextView(activity);
        label.setText("官方策划");
        label.setTextColor(0xFF9B9BC0);
        label.setTextSize(12);
        plannerCard.addView(label);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, 0);

        View av = Ui.avatar(activity, uname, avatar, 46);
        row.addView(av);

        LinearLayout mid = new LinearLayout(activity);
        mid.setOrientation(LinearLayout.VERTICAL);
        mid.setPadding(dp(12), 0, dp(8), 0);
        TextView nm = new TextView(activity);
        nm.setText(uname);
        nm.setTextColor(Color.WHITE);
        nm.setTextSize(16);
        nm.setTypeface(null, Typeface.BOLD);
        mid.addView(nm);
        TextView note = new TextView(activity);
        note.setText("定制玉足可以关注并私信策划，有bug也可以向策划反馈");
        note.setTextColor(0xFF9B9BC0);
        note.setTextSize(12);
        mid.addView(note);
        row.addView(mid, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        if (uname.equals(me)) return; // 本人是策划则不显示操作按钮

        TextView follow = new TextView(activity);
        follow.setText(followed ? "已关注" : "关注");
        follow.setTextColor(followed ? 0xFF9B9BC0 : Color.WHITE);
        follow.setTextSize(13);
        follow.setTypeface(null, Typeface.BOLD);
        follow.setGravity(Gravity.CENTER);
        follow.setPadding(dp(14), dp(8), dp(14), dp(8));
        follow.setBackgroundResource(followed ? R.drawable.bg_panel : R.drawable.bg_button);
        follow.setOnClickListener(v -> toggleFollowPlanner(uname, follow));
        row.addView(follow);

        TextView dm = new TextView(activity);
        dm.setText("私信");
        dm.setTextColor(Color.WHITE);
        dm.setTextSize(13);
        dm.setTypeface(null, Typeface.BOLD);
        dm.setGravity(Gravity.CENTER);
        dm.setPadding(dp(14), dp(8), dp(14), dp(8));
        dm.setBackgroundResource(R.drawable.bg_button);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        dlp.leftMargin = dp(10);
        dm.setLayoutParams(dlp);
        dm.setOnClickListener(v -> {
            Intent i = new Intent(activity, ChatActivity.class);
            i.putExtra("username", uname);
            activity.startActivity(i);
        });
        row.addView(dm);

        plannerCard.addView(row);
    }

    private void toggleFollowPlanner(String uname, TextView follow) {
        String me = Session.username(getContext());
        new Thread(() -> {
            try {
                org.json.JSONObject r = CloudApi.toggleFollow(me, uname);
                activity.runOnUiThread(() -> {
                    if (r.optBoolean("success")) {
                        boolean following = r.optBoolean("following");
                        follow.setText(following ? "已关注" : "关注");
                        follow.setTextColor(following ? 0xFF9B9BC0 : Color.WHITE);
                        follow.setBackgroundResource(following ? R.drawable.bg_panel : R.drawable.bg_button);
                    }
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    // ---- 头像上传 ----

    private void onClickAvatar() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (activity.checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                activity.requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQ_AVATAR_PERMISSION);
                return;
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            if (activity.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                activity.requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQ_AVATAR_PERMISSION);
                return;
            }
        }
        launchAvatarPicker();
    }

    private void launchAvatarPicker() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            activity.startActivityForResult(i, REQ_PICK_AVATAR);
        } catch (Exception e) {
            Ui.toast(activity, "无法打开相册");
        }
    }

    public void onPermissionResult(int requestCode, int[] grantResults) {
        if (requestCode == REQ_AVATAR_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchAvatarPicker();
            } else {
                Ui.toast(activity, "需要相册权限才能设置头像");
            }
        }
    }

    public void onImagePicked(Intent data) {
        if (data == null || data.getData() == null) return;
        Uri uri = data.getData();
        Ui.toast(activity, "正在上传头像…");
        String me = Session.username(getContext());
        new Thread(() -> {
            try {
                java.io.InputStream in = getContext().getContentResolver().openInputStream(uri);
                byte[] raw = ImageUtil.readAll(in);
                in.close();
                Bitmap bmp = ImageUtil.decodeSampled(raw, 512);
                if (bmp == null) {
                    activity.runOnUiThread(() -> Ui.toast(activity, "无法读取图片"));
                    return;
                }
                Bitmap scaled = ImageUtil.scaleToMax(bmp, 256);
                String b64 = ImageUtil.encode(scaled, 72);
                CloudApi.updateAvatar(me, b64);
                activity.runOnUiThread(() -> {
                    Ui.toast(activity, "头像已更新");
                    setAvatar(b64);
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> Ui.toast(activity, "上传失败，请重试"));
            }
        }).start();
    }

    private void doUnlock() {
        String code = etCode.getText().toString().trim();
        if (code.isEmpty()) {
            Ui.toast(activity, "请输入解锁代码");
            return;
        }
        new Thread(() -> {
            try {
                org.json.JSONObject r = CloudApi.unlockPlanner(Session.username(getContext()), code);
                activity.runOnUiThread(() -> {
                    if (r.optBoolean("success")) {
                        Session.setPlanner(activity, true);
                        Ui.toast(activity, "策划身份已解锁");
                        onShow();
                    } else {
                        Ui.toast(activity, r.optString("error", "解锁失败"));
                    }
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> Ui.toast(activity, "网络异常"));
            }
        }).start();
    }

    private int dp(int v) {
        return Ui.dp(getContext(), v);
    }
}
