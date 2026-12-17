package com.yuqi.app;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

/** 聊天页：与指定用户私信，支持回复。 */
public class ChatActivity extends Activity {

    private String peer;
    private String me;
    private MsgAdapter adapter;
    private EditText etInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        peer = getIntent().getStringExtra("username");
        me = Session.username(this);
        if (peer == null || peer.isEmpty()) {
            finish();
            return;
        }

        FrameLayout root = new FrameLayout(this);
        root.addView(new PatternBackgroundView(this),
                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        root.addView(col, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // 顶栏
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
        title.setText(peer);
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        bar.addView(title);
        col.addView(bar);

        // 消息列表
        ListView list = new ListView(this);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setBackgroundColor(Color.TRANSPARENT);
        list.setCacheColorHint(0);
        list.setStackFromBottom(true);
        col.addView(list, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        adapter = new MsgAdapter();
        list.setAdapter(adapter);

        // 输入栏
        LinearLayout input = new LinearLayout(this);
        input.setOrientation(LinearLayout.HORIZONTAL);
        input.setGravity(Gravity.CENTER_VERTICAL);
        input.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 12));

        etInput = new EditText(this);
        etInput.setHint("输入私信内容…");
        etInput.setTextColor(Color.WHITE);
        etInput.setHintTextColor(0x77FFFFFF);
        etInput.setSingleLine(true);
        etInput.setBackgroundResource(R.drawable.bg_input);
        etInput.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), 0);
        input.addView(etInput, new LinearLayout.LayoutParams(0, Ui.dp(this, 48), 1f));

        TextView send = new TextView(this);
        send.setText("发送");
        send.setTextColor(Color.WHITE);
        send.setTextSize(15);
        send.setTypeface(null, Typeface.BOLD);
        send.setGravity(Gravity.CENTER);
        send.setPadding(Ui.dp(this, 18), 0, Ui.dp(this, 18), 0);
        send.setBackgroundResource(R.drawable.bg_button);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, Ui.dp(this, 48));
        slp.leftMargin = Ui.dp(this, 10);
        send.setLayoutParams(slp);
        send.setOnClickListener(v -> doSend());
        input.addView(send);

        col.addView(input);

        setContentView(root);
        load();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) load();
    }

    private void load() {
        new Thread(() -> {
            try {
                CloudApi.markRead(me, peer);
                JSONArray arr = CloudApi.getMessagesBetween(me, peer);
                runOnUiThread(() -> adapter.setItems(arr));
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void doSend() {
        String content = etInput.getText().toString().trim();
        if (content.isEmpty()) {
            Ui.toast(this, "请输入内容");
            return;
        }
        etInput.setText("");
        new Thread(() -> {
            try {
                CloudApi.sendMessage(me, peer, content);
                JSONArray arr = CloudApi.getMessagesBetween(me, peer);
                runOnUiThread(() -> adapter.setItems(arr));
            } catch (Exception e) {
                runOnUiThread(() -> Ui.toast(this, "发送失败"));
            }
        }).start();
    }

    private class MsgAdapter extends BaseAdapter {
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
            JSONObject m = items.optJSONObject(i);
            String sender = m.optString("sender", "");
            String content = m.optString("content", "");
            boolean mine = sender.equals(me);
            int d = Ui.dp(ChatActivity.this, 1);

            LinearLayout row = new LinearLayout(ChatActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(14 * d, 6 * d, 14 * d, 6 * d);
            row.setGravity(mine ? Gravity.END : Gravity.START);

            TextView bubble = new TextView(ChatActivity.this);
            bubble.setText(content);
            bubble.setTextColor(Color.WHITE);
            bubble.setTextSize(15);
            bubble.setPadding(14 * d, 10 * d, 14 * d, 10 * d);
            android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
            gd.setCornerRadius(16 * d);
            gd.setColor(mine ? 0xFF7A5BD0 : 0xFF3A3A5A);
            bubble.setBackground(gd);
            bubble.setMaxWidth(Ui.dp(ChatActivity.this, 260));
            row.addView(bubble);

            return row;
        }
    }
}
