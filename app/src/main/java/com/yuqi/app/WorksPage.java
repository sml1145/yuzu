package com.yuqi.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** 作品页：上传作品（相册权限）+ 我的作品列表（含审核状态）。 */
public class WorksPage extends FrameLayout {

    public static final int REQ_PERMISSION = 2001;
    public static final int REQ_PICK_IMAGE = 2002;

    private final Activity activity;
    private final ListView list;
    private final WorkAdapter adapter;
    private final TextView empty;

    public WorksPage(Activity a) {
        super(a);
        this.activity = a;

        addView(new PatternBackgroundView(a), new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        addView(root, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        LinearLayout top = new LinearLayout(a);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setPadding(dp(20), dp(18), dp(20), dp(8));
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView t = new TextView(a);
        t.setText("作品");
        t.setTextColor(Color.WHITE);
        t.setTextSize(22);
        t.setTypeface(null, Typeface.BOLD);
        top.addView(t, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));

        TextView upload = new TextView(a);
        upload.setText("上传作品");
        upload.setTextColor(Color.WHITE);
        upload.setTextSize(15);
        upload.setTypeface(null, Typeface.BOLD);
        upload.setPadding(dp(16), dp(9), dp(16), dp(9));
        upload.setBackgroundResource(R.drawable.bg_button);
        upload.setOnClickListener(v -> onClickUpload());
        top.addView(upload);
        root.addView(top);

        FrameLayout listWrap = new FrameLayout(a);
        empty = new TextView(a);
        empty.setText("还没有作品，点击右上角上传");
        empty.setTextColor(0xFF9B9BC0);
        empty.setTextSize(14);
        FrameLayout.LayoutParams elp = new FrameLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        elp.gravity = Gravity.CENTER;
        listWrap.addView(empty, elp);

        list = new ListView(a);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setBackgroundColor(Color.TRANSPARENT);
        list.setCacheColorHint(0);
        list.setEmptyView(empty);
        listWrap.addView(list, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        root.addView(listWrap, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));

        adapter = new WorkAdapter(a, new org.json.JSONArray(), true, w -> Ui.viewFullImage(activity, w.optLong("id")));
        adapter.setDeleteListener(this::confirmDelete);
        list.setAdapter(adapter);
    }

    public void onShow() {
        refresh();
    }

    private void refresh() {
        new Thread(() -> {
            try {
                org.json.JSONArray arr = CloudApi.getMyWorks(Session.username(getContext()));
                activity.runOnUiThread(() -> adapter.setItems(arr));
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void confirmDelete(org.json.JSONObject w) {
        long id = w.optLong("id");
        String title = w.optString("title", "该作品");
        new android.app.AlertDialog.Builder(activity)
                .setTitle("删除作品")
                .setMessage("确定删除「" + title + "」吗？删除后不可恢复。")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (d, which) -> doDelete(id))
                .show();
    }

    private void doDelete(long id) {
        Ui.toast(activity, "正在删除…");
        new Thread(() -> {
            try {
                org.json.JSONObject r = CloudApi.deleteWork(Session.username(getContext()), id);
                activity.runOnUiThread(() -> {
                    if (r.optBoolean("success")) {
                        Ui.toast(activity, "已删除");
                        refresh();
                    } else {
                        Ui.toast(activity, r.optString("error", "删除失败"));
                    }
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> Ui.toast(activity, "删除失败，请重试"));
            }
        }).start();
    }

    private void onClickUpload() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (activity.checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                activity.requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQ_PERMISSION);
                return;
            }
        } else if (Build.VERSION.SDK_INT >= 23) {
            if (activity.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                activity.requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQ_PERMISSION);
                return;
            }
        }
        launchPicker();
    }

    private void launchPicker() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        try {
            activity.startActivityForResult(i, REQ_PICK_IMAGE);
        } catch (Exception e) {
            Ui.toast(activity, "无法打开相册");
        }
    }

    public void onPermissionResult(int requestCode, int[] grantResults) {
        if (requestCode == REQ_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchPicker();
            } else {
                Ui.toast(activity, "需要相册权限才能上传");
            }
        }
    }

    public void onImagePicked(Intent data) {
        if (data == null || data.getData() == null) return;
        Uri uri = data.getData();
        Ui.toast(activity, "正在上传…");
        new Thread(() -> {
            try {
                java.io.InputStream in = getContext().getContentResolver().openInputStream(uri);
                byte[] raw = ImageUtil.readAll(in);
                in.close();
                Bitmap full = ImageUtil.decodeSampled(raw, 1280);
                Bitmap thumb = ImageUtil.decodeSampled(raw, 320);
                if (full == null) {
                    activity.runOnUiThread(() -> Ui.toast(activity, "无法读取图片"));
                    return;
                }
                String fullB64 = ImageUtil.encode(full, 82);
                String thumbB64 = ImageUtil.encode(thumb, 70);
                String title = "作品 " + new SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(new Date());
                CloudApi.uploadWork(Session.username(getContext()), title, fullB64, thumbB64);
                activity.runOnUiThread(() -> {
                    Ui.toast(activity, "已提交，等待策划审核");
                    refresh();
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> Ui.toast(activity, "上传失败，请重试"));
            }
        }).start();
    }

    private int dp(int v) {
        return Ui.dp(getContext(), v);
    }
}
