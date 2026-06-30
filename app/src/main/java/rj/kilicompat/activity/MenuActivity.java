package rj.kilicompat.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import rj.kilicompat.R;
import rj.kilicompat.activity.base.InstanceActivity;

/**
 * 主菜单页
 * 设计参考 BiliTerminal activity/MenuActivity.java
 */
public class MenuActivity extends InstanceActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        // Toolbar back button: return to SplashActivity
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MenuActivity.this, SplashActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish();
            }
        });

        // Toolbar splash icon: same as back
        findViewById(R.id.btn_splash).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MenuActivity.this, SplashActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
                finish();
            }
        });

        setOnClick(R.id.btn_recommend, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MenuActivity.this, rj.kilicompat.activity.video.RecommendActivity.class)); }
        });
        setOnClick(R.id.btn_popular, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MenuActivity.this, rj.kilicompat.activity.video.PopularActivity.class)); }
        });
        setOnClick(R.id.btn_ranking, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MenuActivity.this, rj.kilicompat.activity.video.RankingActivity.class)); }
        });
        setOnClick(R.id.btn_precious, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MenuActivity.this, rj.kilicompat.activity.video.PreciousActivity.class)); }
        });
        setOnClick(R.id.btn_search, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MenuActivity.this, rj.kilicompat.activity.search.SearchActivity.class)); }
        });
        setOnClick(R.id.btn_user, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MenuActivity.this, rj.kilicompat.activity.user.UserInfoActivity.class)); }
        });
        setOnClick(R.id.btn_history, new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MenuActivity.this, rj.kilicompat.activity.user.HistoryActivity.class)); }
        });
    }

    @Override
    public void onBackPressed() {
        // Go back to splash instead of exiting
        Intent i = new Intent(this, SplashActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }
}
