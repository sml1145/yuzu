package com.yuqi.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

/** 私信列表：会话列表，点击进入聊天。 */
public class MessagesActivity extends Activity {

    private ConvAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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
        title.setText("私信");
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

        adapter = new ConvAdapter();
        list.setAdapter(adapter);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        String me = Session.username(this);
        new Thread(() -> {
            try {
                JSONArray arr = CloudApi.getConversations(me);
                runOnUiThread(() -> adapter.setItems(arr));
            } catch (Exception ignored) {
            }
        }).start();
    }

    private class ConvAdapter extends BaseAdapter {
        private JSONArray items = new JSONArray();

        void setItems(JSONArray a) {
            items = a == null ? new JSONArray() : a;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.length();
        }

        @Override
        public Object getItem(int i) {
            return items.optJSONObject(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @Override
        public View getView(int i, View convert, ViewGroup parent) {
            JSONObject c = items.optJSONObject(i);
            String uname = c.optString("username", "");
            int d = Ui.dp(MessagesActivity.this, 1);

            LinearLayout root = new LinearLayout(MessagesActivity.this);
            root.setOrientation(LinearLayout.HORIZONTAL);
            root.setPadding(16 * d, 10 * d, 16 * d, 10 * d);
            root.setGravity(Gravity.CENTER_VERTICAL);

            root.addView(Ui.avatar(MessagesActivity.this, uname, c.optString("avatar", ""), 48));

            LinearLayout mid = new LinearLayout(MessagesActivity.this);
            mid.setOrientation(LinearLayout.VERTICAL);
            mid.setPadding(14 * d, 0, 8 * d, 0);
            TextView name = new TextView(MessagesActivity.this);
            name.setText(uname);
            name.setTextColor(Color.WHITE);
            name.setTextSize(16);
            name.setTypeface(null, Typeface.BOLD);
            mid.addView(name);
            TextView last = new TextView(MessagesActivity.this);
            last.setText(c.optString("last_message", ""));
            last.setTextColor(0xFF9B9BC0);
            last.setTextSize(13);
            last.setSingleLine(true);
            mid.addView(last);
            root.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            int unread = c.optInt("unread", 0);
            if (unread > 0) {
                TextView badge = new TextView(MessagesActivity.this);
                badge.setText(String.valueOf(unread));
                badge.setTextColor(Color.WHITE);
                badge.setTextSize(12);
                badge.setTypeface(null, Typeface.BOLD);
                badge.setGravity(Gravity.CENTER);
                android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
                gd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                gd.setColor(0xFFFF4D6D);
                badge.setBackground(gd);
                int side = 22 * d;
                badge.setLayoutParams(new LinearLayout.LayoutParams(side, side));
                root.addView(badge);
            }

            final String target = uname;
            root.setOnClickListener(v -> {
                Intent in = new Intent(MessagesActivity.this, ChatActivity.class);
                in.putExtra("username", target);
                startActivity(in);
            });
            return root;
        }
    }
}
