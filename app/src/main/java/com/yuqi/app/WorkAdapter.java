package com.yuqi.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

/** 作品列表适配器（排行榜 / 我的收藏 / 我的作品）。 */
public class WorkAdapter extends BaseAdapter {

    public interface ClickListener {
        void onClick(JSONObject work);
    }

    private final Context ctx;
    private JSONArray items = new JSONArray();
    private final ClickListener listener;
    private final boolean showStatus;
    private ClickListener deleteListener;

    public WorkAdapter(Context c, JSONArray items, boolean showStatus, ClickListener l) {
        this.ctx = c;
        this.items = items;
        this.showStatus = showStatus;
        this.listener = l;
    }

    public void setItems(JSONArray a) {
        this.items = a == null ? new JSONArray() : a;
        notifyDataSetChanged();
    }

    /** 设置删除回调后，每行会多出一个「删除」按钮。 */
    public void setDeleteListener(ClickListener l) {
        this.deleteListener = l;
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
        JSONObject w = items.optJSONObject(i);
        int d = Ui.dp(ctx, 1);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setPadding(14 * d, 10 * d, 14 * d, 10 * d);
        root.setGravity(Gravity.CENTER_VERTICAL);

        ImageView iv = new ImageView(ctx);
        int side = 74 * d;
        iv.setLayoutParams(new LinearLayout.LayoutParams(side, side));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setBackgroundColor(0xFF2A2A4A);
        Bitmap thumb = ImageUtil.decode(w.optString("thumb_base64"));
        iv.setImageBitmap(thumb);
        root.addView(iv);

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(12 * d, 0, 8 * d, 0);

        TextView title = new TextView(ctx);
        title.setText(w.optString("title", "无题"));
        title.setTextColor(Color.WHITE);
        title.setTextSize(16);
        title.setTypeface(null, Typeface.BOLD);
        col.addView(title);

        String status = w.optString("status", "");
        String statusTxt = "";
        int statusColor = 0xFF9B9BC0;
        if (showStatus) {
            if ("approved".equals(status)) {
                statusTxt = "已通过";
                statusColor = 0xFF5BD6A7;
            } else if ("pending".equals(status)) {
                statusTxt = "待审核";
                statusColor = 0xFFF5C56B;
            } else {
                statusTxt = "已拒绝";
                statusColor = 0xFFFF8A8A;
            }
        }
        TextView sub = new TextView(ctx);
        sub.setText("@" + w.optString("username", "") + (showStatus ? "  ·  " + statusTxt : ""));
        sub.setTextColor(statusColor);
        sub.setTextSize(13);
        col.addView(sub);
        root.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView count = new TextView(ctx);
        count.setText("♥ " + w.optInt("favorite_count", 0));
        count.setTextColor(0xFFFF4D6D);
        count.setTextSize(15);
        count.setTypeface(null, Typeface.BOLD);
        root.addView(count);

        if (deleteListener != null) {
            TextView del = new TextView(ctx);
            del.setText("删除");
            del.setTextColor(0xFFFF8A8A);
            del.setTextSize(13);
            del.setTypeface(null, Typeface.BOLD);
            del.setPadding(10 * d, 8 * d, 10 * d, 8 * d);
            del.setBackgroundResource(R.drawable.bg_panel);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            dlp.leftMargin = 10 * d;
            del.setLayoutParams(dlp);
            final JSONObject delWork = w;
            del.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onClick(delWork);
            });
            root.addView(del);
        }

        final JSONObject work = w;
        root.setOnClickListener(v -> {
            if (listener != null) listener.onClick(work);
        });
        return root;
    }
}
