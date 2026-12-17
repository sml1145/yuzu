package com.yuqi.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

/** 用户列表适配器（关注 / 粉丝列表）：头像 + 用户名 + 策划标记。 */
public class UserAdapter extends BaseAdapter {

    public interface ClickListener {
        void onClick(String username);
    }

    private final Context ctx;
    private JSONArray items = new JSONArray();
    private final ClickListener listener;

    public UserAdapter(Context c, ClickListener l) {
        this.ctx = c;
        this.listener = l;
    }

    public void setItems(JSONArray a) {
        this.items = a == null ? new JSONArray() : a;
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
        JSONObject u = items.optJSONObject(i);
        String uname = u.optString("username", "");
        int d = Ui.dp(ctx, 1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(16 * d, 10 * d, 16 * d, 10 * d);
        root.setGravity(Gravity.CENTER_VERTICAL);

        root.addView(Ui.avatar(ctx, uname, u.optString("avatar", ""), 46));

        TextView name = new TextView(ctx);
        name.setText(uname);
        name.setTextColor(Color.WHITE);
        name.setTextSize(16);
        name.setTypeface(null, Typeface.BOLD);
        name.setPadding(14 * d, 0, 0, 0);
        root.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (u.optBoolean("is_planner", false)) {
            TextView badge = new TextView(ctx);
            badge.setText("策划");
            badge.setTextColor(0xFFF5C56B);
            badge.setTextSize(12);
            badge.setPadding(10 * d, 4 * d, 10 * d, 4 * d);
            badge.setBackgroundResource(R.drawable.bg_panel);
            root.addView(badge);
        }

        root.setOnClickListener(v -> {
            if (listener != null) listener.onClick(uname);
        });
        return root;
    }
}
