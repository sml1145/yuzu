package com.yuqi.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 推荐页：随机推荐未收藏作品 + 左上角作者信息(头像/用户名/关注) + 收藏 + 换一张 + 排行榜。 */
public class RecommendPage extends FrameLayout {

    private final Activity activity;
    private final ImageView image;
    private final TextView loading;
    private final TextView heart;
    private final LinearLayout authorBar;
    private final TextView authorName;
    private final TextView followBtn;
    private final FrameLayout avatarBox;

    private long currentWorkId = -1;
    private boolean favorited = false;
    private int favoriteCount = 0;
    private String currentAuthor = "";
    private boolean isFollowing = false;
    private final java.util.ArrayList<Long> recent = new java.util.ArrayList<>();

    public RecommendPage(Activity a) {
        super(a);
        this.activity = a;

        addView(new PatternBackgroundView(a), new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        addView(root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        // 顶栏
        LinearLayout top = new LinearLayout(a);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setPadding(dp(20), dp(18), dp(20), dp(8));
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView t = new TextView(a);
        t.setText("推荐");
        t.setTextColor(Color.WHITE);
        t.setTextSize(22);
        t.setTypeface(null, Typeface.BOLD);
        top.addView(t, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView rank = new TextView(a);
        rank.setText("排行榜");
        rank.setTextColor(0xFFD8A7FF);
        rank.setTextSize(15);
        rank.setPadding(dp(14), dp(8), dp(14), dp(8));
        rank.setBackgroundResource(R.drawable.bg_panel);
        rank.setOnClickListener(v -> activity.startActivity(new Intent(activity, LeaderboardActivity.class)));
        top.addView(rank);
        root.addView(top);

        // 图片区
        FrameLayout imgArea = new FrameLayout(a);
        image = new ImageView(a);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setBackgroundColor(0xFF0C0C1E);
        imgArea.addView(image, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        loading = new TextView(a);
        loading.setText("加载中…");
        loading.setTextColor(0xFF9B9BC0);
        loading.setTextSize(15);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER;
        imgArea.addView(loading, lp);

        // 左上角：作者头像 + 用户名 + 关注按钮
        authorBar = new LinearLayout(a);
        authorBar.setOrientation(LinearLayout.HORIZONTAL);
        authorBar.setGravity(Gravity.CENTER_VERTICAL);
        authorBar.setPadding(dp(10), dp(6), dp(12), dp(6));
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(dp(24));
        gd.setColor(0xCC1A1A30);
        authorBar.setBackground(gd);
        FrameLayout.LayoutParams alp = new FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        alp.gravity = Gravity.TOP | Gravity.START;
        alp.setMargins(dp(12), dp(12), 0, 0);
        imgArea.addView(authorBar, alp);
        authorBar.setVisibility(View.GONE);

        avatarBox = new FrameLayout(a);
        authorBar.addView(avatarBox);

        authorName = new TextView(a);
        authorName.setText("");
        authorName.setTextColor(Color.WHITE);
        authorName.setTextSize(15);
        authorName.setTypeface(null, Typeface.BOLD);
        authorName.setPadding(dp(10), 0, dp(10), 0);
        authorBar.addView(authorName);

        followBtn = new TextView(a);
        followBtn.setText("关注");
        followBtn.setTextColor(Color.WHITE);
        followBtn.setTextSize(13);
        followBtn.setTypeface(null, Typeface.BOLD);
        followBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        followBtn.setBackgroundResource(R.drawable.bg_button);
        followBtn.setOnClickListener(v -> toggleFollow());
        authorBar.addView(followBtn);

        root.addView(imgArea, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));

        // 底栏
        LinearLayout bottom = new LinearLayout(a);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setPadding(dp(20), dp(12), dp(20), dp(20));
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        heart = new TextView(a);
        heart.setText("♡ 0");
        heart.setTextColor(Color.WHITE);
        heart.setTextSize(17);
        heart.setTypeface(null, Typeface.BOLD);
        heart.setPadding(dp(20), dp(12), dp(20), dp(12));
        heart.setBackgroundResource(R.drawable.bg_heart);
        heart.setOnClickListener(v -> toggleFavorite());
        bottom.addView(heart);

        TextView change = new TextView(a);
        change.setText("换一张");
        change.setTextColor(Color.WHITE);
        change.setTextSize(17);
        change.setTypeface(null, Typeface.BOLD);
        change.setPadding(dp(24), dp(12), dp(24), dp(12));
        change.setBackgroundResource(R.drawable.bg_button);
        change.setOnClickListener(v -> load());
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
        clp.leftMargin = dp(14);
        bottom.addView(change, clp);

        root.addView(bottom);
    }

    /** 进入/切换到此页时刷新。 */
    public void onShow() {
        load();
    }

    private void load() {
        loading.setVisibility(View.VISIBLE);
        currentWorkId = -1;
        favorited = false;
        final String exclude = buildExclude();
        new Thread(() -> {
            try {
                org.json.JSONObject r = CloudApi.randomRecommend(Session.username(getContext()), exclude);
                activity.runOnUiThread(() -> {
                    loading.setVisibility(View.GONE);
                    if (r.optBoolean("success")) {
                        currentWorkId = r.optLong("id");
                        rememberSeen(currentWorkId);
                        favoriteCount = r.optInt("favorite_count");
                        favorited = false;
                        currentAuthor = r.optString("username", "");
                        isFollowing = r.optBoolean("is_following", false);
                        Bitmap b = ImageUtil.decode(r.optString("image_base64"));
                        image.setImageBitmap(b);
                        updateAuthorBar(r.optString("author_avatar", ""));
                        updateHeart();
                    } else {
                        image.setImageBitmap(null);
                        authorBar.setVisibility(View.GONE);
                        currentAuthor = "";
                        Ui.toast(activity, r.optString("error", "暂无推荐"));
                    }
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> {
                    loading.setVisibility(View.GONE);
                    authorBar.setVisibility(View.GONE);
                    Ui.toast(activity, "网络异常，点击换一张重试");
                });
            }
        }).start();
    }

    /** 最近看过的 3 张作品 id，用于「换一张」去重。 */
    private String buildExclude() {
        if (recent.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < recent.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(recent.get(i));
        }
        return sb.toString();
    }

    private void rememberSeen(long id) {
        recent.remove(Long.valueOf(id));
        recent.add(id);
        while (recent.size() > 3) recent.remove(0);
    }

    private void updateAuthorBar(String avatarB64) {
        if (currentAuthor == null || currentAuthor.isEmpty()) {
            authorBar.setVisibility(View.GONE);
            return;
        }
        avatarBox.removeAllViews();
        avatarBox.addView(Ui.avatar(getContext(), currentAuthor, avatarB64, 34),
                new FrameLayout.LayoutParams(dp(34), dp(34)));
        authorName.setText(currentAuthor);
        followBtn.setText(isFollowing ? "已关注" : "关注");
        followBtn.setTextColor(isFollowing ? 0xFF9B9BC0 : Color.WHITE);
        followBtn.setBackgroundResource(isFollowing ? R.drawable.bg_panel : R.drawable.bg_button);
        authorBar.setVisibility(View.VISIBLE);

        avatarBox.setOnClickListener(v -> openAuthor());
        authorName.setOnClickListener(v -> openAuthor());
    }

    private void openAuthor() {
        if (currentAuthor == null || currentAuthor.isEmpty()) return;
        Intent i = new Intent(activity, UserProfileActivity.class);
        i.putExtra("username", currentAuthor);
        activity.startActivity(i);
    }

    private void toggleFollow() {
        if (currentAuthor == null || currentAuthor.isEmpty()) return;
        new Thread(() -> {
            try {
                org.json.JSONObject r = CloudApi.toggleFollow(Session.username(getContext()), currentAuthor);
                activity.runOnUiThread(() -> {
                    if (r.optBoolean("success")) {
                        isFollowing = r.optBoolean("following");
                        followBtn.setText(isFollowing ? "已关注" : "关注");
                        followBtn.setTextColor(isFollowing ? 0xFF9B9BC0 : Color.WHITE);
                        followBtn.setBackgroundResource(isFollowing ? R.drawable.bg_panel : R.drawable.bg_button);
                    } else {
                        Ui.toast(activity, r.optString("error", "操作失败"));
                    }
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> Ui.toast(activity, "网络异常"));
            }
        }).start();
    }

    private void toggleFavorite() {
        if (currentWorkId < 0) return;
        new Thread(() -> {
            try {
                org.json.JSONObject r = CloudApi.toggleFavorite(Session.username(getContext()), currentWorkId);
                activity.runOnUiThread(() -> {
                    if (r.optBoolean("success")) {
                        favorited = r.optBoolean("favorited");
                        favoriteCount = r.optInt("count");
                        updateHeart();
                    }
                });
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void updateHeart() {
        heart.setText((favorited ? "♥ " : "♡ ") + favoriteCount);
        heart.setTextColor(favorited ? 0xFFFF4D6D : Color.WHITE);
    }

    private int dp(int v) {
        return Ui.dp(getContext(), v);
    }
}
