package com.yuqi.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

/** 主界面：底部三页切换（推荐 / 作品 / 我的）。 */
public class MainActivity extends Activity {

    private RecommendPage recommendPage;
    private WorksPage worksPage;
    private ProfilePage profilePage;
    private TextView navRecommend, navWorks, navProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FrameLayout content = findViewById(R.id.content);
        navRecommend = findViewById(R.id.nav_recommend);
        navWorks = findViewById(R.id.nav_works);
        navProfile = findViewById(R.id.nav_profile);

        recommendPage = new RecommendPage(this);
        worksPage = new WorksPage(this);
        profilePage = new ProfilePage(this);

        FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        content.addView(recommendPage, fp);
        content.addView(worksPage, fp);
        content.addView(profilePage, fp);

        navRecommend.setOnClickListener(v -> switchTo(0));
        navWorks.setOnClickListener(v -> switchTo(1));
        navProfile.setOnClickListener(v -> switchTo(2));

        switchTo(0);
    }

    private void switchTo(int i) {
        recommendPage.setVisibility(i == 0 ? View.VISIBLE : View.GONE);
        worksPage.setVisibility(i == 1 ? View.VISIBLE : View.GONE);
        profilePage.setVisibility(i == 2 ? View.VISIBLE : View.GONE);

        setNav(navRecommend, i == 0);
        setNav(navWorks, i == 1);
        setNav(navProfile, i == 2);

        if (i == 0) recommendPage.onShow();
        else if (i == 1) worksPage.onShow();
        else profilePage.onShow();
    }

    private void setNav(TextView t, boolean active) {
        t.setTextColor(active ? 0xFFFFFFFF : 0x66FFFFFF);
        t.setTextSize(active ? 17 : 16);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == WorksPage.REQ_PICK_IMAGE && resultCode == RESULT_OK) {
            worksPage.onImagePicked(data);
        } else if (requestCode == ProfilePage.REQ_PICK_AVATAR && resultCode == RESULT_OK) {
            profilePage.onImagePicked(data);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        worksPage.onPermissionResult(requestCode, grantResults);
        profilePage.onPermissionResult(requestCode, grantResults);
    }
}
