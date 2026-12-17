package com.yuqi.app;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

/** 作品审核（策划专属）：通过 / 拒绝待审核作品。 */
public class ReviewActivity extends Activity {

    private ListView list;
    private ReviewAdapter adapter;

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
        title.setText("作品审核");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        bar.addView(title);
        col.addView(bar);

        TextView empty = new TextView(this);
        empty.setText("暂无待审核作品");
        empty.setTextColor(0xFF9B9BC0);
        empty.setTextSize(14);
        empty.setGravity(Gravity.CENTER);

        FrameLayout wrap = new FrameLayout(this);
        wrap.addView(empty, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        list = new ListView(this);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setBackgroundColor(Color.TRANSPARENT);
        list.setCacheColorHint(0);
        list.setEmptyView(empty);
        wrap.addView(list, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        col.addView(wrap, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);

        adapter = new ReviewAdapter();
        list.setAdapter(adapter);
        load();
    }

    private void load() {
        new Thread(() -> {
            try {
                JSONArray arr = CloudApi.getPendingWorks();
                runOnUiThread(() -> adapter.setItems(arr));
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void review(long id, boolean approve) {
        new Thread(() -> {
            try {
                JSONObject r = CloudApi.reviewWork(Session.username(this), id, approve);
                runOnUiThread(() -> {
                    Ui.toast(this, r.optBoolean("success") ? (approve ? "已通过" : "已拒绝") : r.optString("error", "操作失败"));
                    load();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Ui.toast(this, "操作失败"));
            }
        }).start();
    }

    private class ReviewAdapter extends BaseAdapter {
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
            JSONObject w = items.optJSONObject(i);
            int d = Ui.dp(ReviewActivity.this, 1);

            LinearLayout row = new LinearLayout(ReviewActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(14 * d, 10 * d, 14 * d, 10 * d);
            row.setGravity(Gravity.CENTER_VERTICAL);

            ImageView iv = new ImageView(ReviewActivity.this);
            int side = 70 * d;
            iv.setLayoutParams(new LinearLayout.LayoutParams(side, side));
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setBackgroundColor(0xFF2A2A4A);
            Bitmap thumb = ImageUtil.decode(w.optString("thumb_base64"));
            iv.setImageBitmap(thumb);
            iv.setOnClickListener(v -> Ui.viewFullImage(ReviewActivity.this, w.optLong("id")));
            row.addView(iv);

            LinearLayout mid = new LinearLayout(ReviewActivity.this);
            mid.setOrientation(LinearLayout.VERTICAL);
            mid.setPadding(12 * d, 0, 8 * d, 0);
            TextView t = new TextView(ReviewActivity.this);
            t.setText(w.optString("title", "无题"));
            t.setTextColor(Color.WHITE);
            t.setTextSize(15);
            t.setTypeface(null, Typeface.BOLD);
            mid.addView(t);
            TextView s = new TextView(ReviewActivity.this);
            s.setText("@" + w.optString("username", ""));
            s.setTextColor(0xFF9B9BC0);
            s.setTextSize(12);
            mid.addView(s);

            LinearLayout btns = new LinearLayout(ReviewActivity.this);
            btns.setOrientation(LinearLayout.HORIZONTAL);
            btns.setGravity(Gravity.CENTER_VERTICAL);

            TextView ok = new TextView(ReviewActivity.this);
            ok.setText("通过");
            ok.setTextColor(0xFF5BD6A7);
            ok.setTextSize(14);
            ok.setTypeface(null, Typeface.BOLD);
            ok.setPadding(14 * d, 8 * d, 14 * d, 8 * d);
            ok.setBackgroundResource(R.drawable.bg_panel);
            ok.setOnClickListener(v -> review(w.optLong("id"), true));
            btns.addView(ok);

            TextView no = new TextView(ReviewActivity.this);
            no.setText("拒绝");
            no.setTextColor(0xFFFF8A8A);
            no.setTextSize(14);
            no.setTypeface(null, Typeface.BOLD);
            no.setPadding(14 * d, 8 * d, 14 * d, 8 * d);
            no.setBackgroundResource(R.drawable.bg_panel);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            nlp.leftMargin = 8 * d;
            no.setOnClickListener(v -> review(w.optLong("id"), false));
            btns.addView(no, nlp);

            row.addView(mid, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(btns);
            return row;
        }
    }
}
