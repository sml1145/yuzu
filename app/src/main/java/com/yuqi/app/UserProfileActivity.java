package com.yuqi.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/** 作者主页：头像 / 用户名 / 关注·粉丝数 / 关注与私信按钮 + 该作者全部作品。 */
public class UserProfileActivity extends Activity {

    private String username;
    private String viewer;
    private TextView tvFollowers, tvFollowing, btnFollow, plannerBadge;
    private FrameLayout headerBox;
    private boolean isFollowing = false;
    private WorkAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        username = getIntent().getStringExtra("username");
        viewer = Session.username(this);
        if (username == null || username.isEmpty()) {
            finish();
            return;
        }

        FrameLayout root = new FrameLayout(this);
        root.addView(new PatternBackgroundView(this),
                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        root.addView(col, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        col.addView(buildTopBar());

        headerBox = new FrameLayout(this);
        col.addView(headerBox, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        ListView list = new ListView(this);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setBackgroundColor(Color.TRANSPARENT);
        list.setCacheColorHint(0);
        adapter = new WorkAdapter(this, new org.json.JSONArray(), false,
                w -> Ui.viewFullImage(this, w.optLong("id")));
        list.setAdapter(adapter);
        col.addView(list, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);

        buildHeader(null, 0, 0, false, false);
        load();
    }

    private LinearLayout buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(Ui.dp(this, 16), Ui.dp(this, 18), Ui.dp(this, 20), Ui.dp(this, 10));
        bar.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(this);
        back.setText("‹ 返回");
        back.setTextColor(Color.WHITE);
        back.setTextSize(16);
        back.setPadding(0, Ui.dp(this, 4), Ui.dp(this, 20), Ui.dp(this, 4));
        back.setOnClickListener(v -> finish());
        bar.addView(back);

        TextView title = new TextView(this);
        title.setText("作者主页");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        bar.addView(title);
        return bar;
    }

    private void buildHeader(String avatarB64, int followers, int following, boolean planner, boolean followed) {
        headerBox.removeAllViews();
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        header.setPadding(Ui.dp(this, 24), Ui.dp(this, 8), Ui.dp(this, 24), Ui.dp(this, 16));

        header.addView(Ui.avatar(this, username, avatarB64, 92));

        TextView name = new TextView(this);
        name.setText(username);
        name.setTextColor(Color.WHITE);
        name.setTextSize(22);
        name.setTypeface(null, Typeface.BOLD);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, Ui.dp(this, 12), 0, 0);
        header.addView(name);

        plannerBadge = new TextView(this);
        plannerBadge.setText("策划");
        plannerBadge.setTextColor(0xFFF5C56B);
        plannerBadge.setTextSize(13);
        plannerBadge.setGravity(Gravity.CENTER);
        plannerBadge.setVisibility(planner ? View.VISIBLE : View.GONE);
        header.addView(plannerBadge);

        // 关注 / 粉丝数
        LinearLayout counts = new LinearLayout(this);
        counts.setOrientation(LinearLayout.HORIZONTAL);
        counts.setGravity(Gravity.CENTER);
        counts.setPadding(0, Ui.dp(this, 10), 0, 0);

        tvFollowing = makeCount(following + " 关注", v -> openFollowList(false));
        tvFollowers = makeCount(followers + " 粉丝", v -> openFollowList(true));
        counts.addView(tvFollowing);
        counts.addView(tvFollowers);
        header.addView(counts);

        // 关注 / 私信按钮（仅非本人）
        if (!username.equals(viewer)) {
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.CENTER);
            actions.setPadding(0, Ui.dp(this, 14), 0, 0);

            btnFollow = new TextView(this);
            btnFollow.setText(followed ? "已关注" : "关注");
            btnFollow.setTextColor(followed ? 0xFF9B9BC0 : Color.WHITE);
            btnFollow.setTextSize(15);
            btnFollow.setTypeface(null, Typeface.BOLD);
            btnFollow.setGravity(Gravity.CENTER);
            btnFollow.setPadding(Ui.dp(this, 30), Ui.dp(this, 11), Ui.dp(this, 30), Ui.dp(this, 11));
            btnFollow.setBackgroundResource(followed ? R.drawable.bg_panel : R.drawable.bg_button);
            btnFollow.setOnClickListener(v -> doToggleFollow());
            actions.addView(btnFollow);

            TextView dm = new TextView(this);
            dm.setText("私信");
            dm.setTextColor(Color.WHITE);
            dm.setTextSize(15);
            dm.setTypeface(null, Typeface.BOLD);
            dm.setGravity(Gravity.CENTER);
            dm.setPadding(Ui.dp(this, 30), Ui.dp(this, 11), Ui.dp(this, 30), Ui.dp(this, 11));
            dm.setBackgroundResource(R.drawable.bg_button);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            dlp.leftMargin = Ui.dp(this, 16);
            dm.setLayoutParams(dlp);
            dm.setOnClickListener(v -> openChat());
            actions.addView(dm);

            header.addView(actions);
        }

        headerBox.addView(header, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));
    }

    private TextView makeCount(String text, View.OnClickListener listener) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(0xFFD8A7FF);
        t.setTextSize(15);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(Ui.dp(this, 16), Ui.dp(this, 6), Ui.dp(this, 16), Ui.dp(this, 6));
        t.setOnClickListener(listener);
        return t;
    }

    private void openFollowList(boolean followers) {
        Intent i = new Intent(this, FollowListActivity.class);
        i.putExtra("username", username);
        i.putExtra("followers", followers);
        startActivity(i);
    }

    private void openChat() {
        Intent i = new Intent(this, ChatActivity.class);
        i.putExtra("username", username);
        startActivity(i);
    }

    private void doToggleFollow() {
        new Thread(() -> {
            try {
                org.json.JSONObject r = CloudApi.toggleFollow(viewer, username);
                runOnUiThread(() -> {
                    if (r.optBoolean("success")) {
                        isFollowing = r.optBoolean("following");
                        int fc = r.optInt("follower_count");
                        if (btnFollow != null) {
                            btnFollow.setText(isFollowing ? "已关注" : "关注");
                            btnFollow.setTextColor(isFollowing ? 0xFF9B9BC0 : Color.WHITE);
                            btnFollow.setBackgroundResource(isFollowing ? R.drawable.bg_panel : R.drawable.bg_button);
                        }
                        if (tvFollowers != null) tvFollowers.setText(fc + " 粉丝");
                    } else {
                        Ui.toast(this, r.optString("error", "操作失败"));
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Ui.toast(this, "网络异常"));
            }
        }).start();
    }

    private void load() {
        new Thread(() -> {
            try {
                org.json.JSONObject p = CloudApi.getUserProfile(viewer, username);
                org.json.JSONArray works = CloudApi.getUserWorks(username);
                final String avatar = p.optString("avatar", "");
                final int fc = p.optInt("follower_count");
                final int gc = p.optInt("following_count");
                final boolean planner = p.optBoolean("is_planner");
                final boolean followed = p.optBoolean("is_following");
                runOnUiThread(() -> {
                    isFollowing = followed;
                    buildHeader(avatar, fc, gc, planner, followed);
                    adapter.setItems(works);
                });
            } catch (Exception ignored) {
                runOnUiThread(() -> Ui.toast(this, "加载失败"));
            }
        }).start();
    }
}
