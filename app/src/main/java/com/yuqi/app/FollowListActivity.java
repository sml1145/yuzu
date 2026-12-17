package com.yuqi.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

/** 关注 / 粉丝列表，点击进入该用户主页。 */
public class FollowListActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String username = getIntent().getStringExtra("username");
        boolean followers = getIntent().getBooleanExtra("followers", false);

        FrameLayout root = new FrameLayout(this);
        root.addView(new PatternBackgroundView(this),
                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        root.addView(col, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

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
        title.setText(followers ? "粉丝" : "关注");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        bar.addView(title);
        col.addView(bar);

        ListView list = new ListView(this);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setBackgroundColor(Color.TRANSPARENT);
        list.setCacheColorHint(0);
        col.addView(list, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        UserAdapter adapter = new UserAdapter(this, uname -> {
            Intent i = new Intent(this, UserProfileActivity.class);
            i.putExtra("username", uname);
            startActivity(i);
        });
        list.setAdapter(adapter);

        setContentView(root);

        new Thread(() -> {
            try {
                org.json.JSONArray arr = followers
                        ? CloudApi.getFollowerList(username)
                        : CloudApi.getFollowingList(username);
                runOnUiThread(() -> adapter.setItems(arr));
            } catch (Exception ignored) {
            }
        }).start();
    }
}
