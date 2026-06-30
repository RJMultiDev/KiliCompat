package rj.kilicompat.activity.user;

import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import rj.kilicompat.KiliCompatApp;
import rj.kilicompat.R;
import rj.kilicompat.activity.base.BaseActivity;
import rj.kilicompat.activity.settings.login.LoginActivity;
import rj.kilicompat.model.ApiResult;
import rj.kilicompat.model.NavUserInfo;
import rj.kilicompat.util.ImageLoader;
import rj.kilicompat.util.MsgUtil;
import rj.kilicompat.util.ToolsUtil;

public class UserInfoActivity extends BaseActivity {

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_user_info;
    }

    @Override
    protected void loadOnStart() {
        if (!KiliCompatApp.isLogin()) {
            showLoginRequired();
            return;
        }
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                return KiliCompatApp.userInfoApi.getMyInfo();
            }
            @Override public void onSuccess(Object result) {
                ApiResult<NavUserInfo> r = (ApiResult<NavUserInfo>) result;
                if (!r.isSuccess() || r.data == null) {
                    showLoginRequired();
                    return;
                }
                showUser(r.data);
            }
            @Override public void onError(Throwable t) {
                showLoginRequired();
            }
        });
    }

    private void showLoginRequired() {
        hideLoading();
        contentContainer.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(40, 200, 40, 40);

        TextView tv = new TextView(this);
        tv.setTextSize(16);
        tv.setTextColor(0xFF666666);
        tv.setText(getString(R.string.not_logged_in));
        root.addView(tv);

        TextView btn = new TextView(this);
        btn.setTextSize(15);
        btn.setTextColor(0xFFFFFFFF);
        btn.setBackgroundColor(0xFF00AEEC);
        btn.setPadding(40, 20, 40, 20);
        btn.setGravity(Gravity.CENTER);
        btn.setText(getString(R.string.go_login));
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bLp.topMargin = 40;
        btn.setLayoutParams(bLp);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(UserInfoActivity.this, LoginActivity.class));
            }
        });
        root.addView(btn);
        contentContainer.addView(root);
    }

    private void showUser(final NavUserInfo u) {
        hideLoading();
        contentContainer.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFFFFF);

        // ── 头像 + 昵称 + UID ──
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setPadding(24, 32, 24, 16);
        head.setGravity(Gravity.CENTER_VERTICAL);

        ImageView face = new ImageView(this);
        int avatarSize = ToolsUtil.dp2px(this, 64);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(avatarSize, avatarSize);
        face.setScaleType(ImageView.ScaleType.CENTER_CROP);
        face.setBackgroundResource(R.drawable.bg_cover_placeholder);
        head.addView(face, fLp);
        ImageLoader.load(this, face, u.face, R.drawable.ic_face_default);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(20, 0, 0, 0);

        TextView name = new TextView(this);
        name.setTextSize(18);
        name.setTextColor(0xFF181818);
        name.setTypeface(null, Typeface.BOLD);
        name.setText(u.uname == null ? "" : u.uname);
        col.addView(name);

        TextView uid = new TextView(this);
        uid.setTextSize(12);
        uid.setTextColor(0xFF999999);
        uid.setText(String.format("UID: %d", u.mid));
        col.addView(uid);

        head.addView(col);
        root.addView(head);

        // ── 等级行：LV + 硬币 ──
        LinearLayout levelRow = new LinearLayout(this);
        levelRow.setOrientation(LinearLayout.HORIZONTAL);
        levelRow.setPadding(24, 8, 24, 12);

        TextView lv = new TextView(this);
        lv.setTextSize(13);
        lv.setTextColor(0xFF00AEEC);
        lv.setText(String.format("LV.%d", u.level));
        levelRow.addView(lv);

        TextView coin = new TextView(this);
        coin.setTextSize(13);
        coin.setTextColor(0xFF999999);
        coin.setPadding(20, 0, 0, 0);
        coin.setText(String.format("%d 硬币", u.coin));
        levelRow.addView(coin);

        root.addView(levelRow);

        // ── 统计行：关注 / 粉丝 / 动态 ──
        LinearLayout statRow = new LinearLayout(this);
        statRow.setOrientation(LinearLayout.HORIZONTAL);
        statRow.setPadding(24, 0, 24, 12);
        statRow.setGravity(Gravity.CENTER_VERTICAL);

        statRow.addView(makeStatItem(String.format("%d", u.following), "关注"));
        statRow.addView(makeStatItem(String.format("%d", u.follower), "粉丝"));
        statRow.addView(makeStatItem(String.format("%d", u.dynamic), "动态"));

        root.addView(statRow);

        // ── 签名 ──
        TextView sign = new TextView(this);
        sign.setTextSize(13);
        sign.setTextColor(0xFF999999);
        sign.setPadding(24, 4, 24, 8);
        sign.setText(u.sign == null || u.sign.isEmpty()
                ? "这个人很懒，什么都没留下"
                : u.sign);
        root.addView(sign);

        // ── 分隔线 ──
        View divider = new View(this);
        LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        dLp.leftMargin = 24;
        dLp.rightMargin = 24;
        divider.setLayoutParams(dLp);
        divider.setBackgroundColor(0xFFEEEEEE);
        root.addView(divider);

        // ── 退出登录 ──
        TextView logout = new TextView(this);
        logout.setTextSize(15);
        logout.setTextColor(0xFFFB7299);
        logout.setGravity(Gravity.CENTER);
        logout.setPadding(0, 28, 0, 28);
        logout.setText("退出登录");
        logout.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { doLogout(); }
        });
        root.addView(logout);

        contentContainer.addView(root);
    }

    private LinearLayout makeStatItem(String value, String label) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        item.setLayoutParams(lp);

        TextView tvVal = new TextView(this);
        tvVal.setTextSize(17);
        tvVal.setTextColor(0xFF181818);
        tvVal.setGravity(Gravity.CENTER);
        tvVal.setTypeface(null, Typeface.BOLD);
        tvVal.setText(value);
        item.addView(tvVal);

        TextView tvLabel = new TextView(this);
        tvLabel.setTextSize(11);
        tvLabel.setTextColor(0xFF999999);
        tvLabel.setGravity(Gravity.CENTER);
        tvLabel.setText(label);
        item.addView(tvLabel);

        return item;
    }

    private void doLogout() {
        runAsync(new AsyncJob() {
            @Override public Object run() throws Exception {
                KiliCompatApp.loginApi.logout();
                return null;
            }
            @Override public void onSuccess(Object result) {
                KiliCompatApp.resetCookies();
                MsgUtil.toast(UserInfoActivity.this, "已退出");
                finish();
            }
            @Override public void onError(Throwable t) {
                KiliCompatApp.resetCookies();
                MsgUtil.toast(UserInfoActivity.this, "已退出本地");
                finish();
            }
        });
    }
}
