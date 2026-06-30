package rj.kilicompat.activity.settings.login;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import rj.kilicompat.KiliCompatApp;
import rj.kilicompat.R;
import rj.kilicompat.activity.base.BaseActivity;
import rj.kilicompat.api.LoginApi;
import rj.kilicompat.util.CenterThreadPool;
import rj.kilicompat.util.Logu;
import rj.kilicompat.util.MsgUtil;

/**
 * 二维码登录（无 ZXing：直接显示 URL，提供"浏览器打开"和"复制"按钮）
 */
public class LoginActivity extends BaseActivity {

    private TextView tvUrl;
    private TextView tvTip;
    private String currentUrl;
    private String qrcodeKey;
    private Handler handler;
    private Runnable pollRunnable;
    private boolean running;
    private boolean uiBuilt;

    @Override
    protected int getLayoutRes() {
        return R.layout.activity_login;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        handler = new Handler(Looper.getMainLooper());
    }

    @Override
    protected void loadOnStart() {
        if (uiBuilt) return;
        uiBuilt = true;
        buildUi();
        refreshQr();
    }

    private void buildUi() {
        contentContainer.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 24, 32, 32);

        TextView title = new TextView(this);
        title.setTextSize(20);
        title.setTextColor(0xFF181818);
        title.setPadding(0, 8, 0, 12);
        title.setText("扫码登录 B 站");
        root.addView(title);

        TextView tip = new TextView(this);
        tip.setTextSize(13);
        tip.setTextColor(0xFF666666);
        tip.setPadding(0, 0, 0, 16);
        tip.setText(getString(R.string.qr_login_tip));
        root.addView(tip);

        // 二维码占位
        TextView qrFake = new TextView(this);
        qrFake.setBackgroundColor(0xFFF5F5F5);
        qrFake.setTextSize(13);
        qrFake.setTextColor(0xFF333333);
        qrFake.setPadding(24, 80, 24, 80);
        qrFake.setGravity(Gravity.CENTER);
        qrFake.setText("点击下方「浏览器打开」扫码登录");
        root.addView(qrFake);

        // 完整 URL 显示
        tvUrl = new TextView(this);
        tvUrl.setTextSize(12);
        tvUrl.setTextColor(0xFF0066CC);
        tvUrl.setPadding(0, 16, 0, 16);
        tvUrl.setTextIsSelectable(true);
        tvUrl.setText("生成中…");
        root.addView(tvUrl);

        tvTip = new TextView(this);
        tvTip.setTextSize(14);
        tvTip.setTextColor(0xFF999999);
        tvTip.setPadding(0, 0, 0, 16);
        tvTip.setText(getString(R.string.qr_refresh));
        root.addView(tvTip);

        // 浏览器打开按钮
        TextView btnOpen = new TextView(this);
        btnOpen.setTextSize(15);
        btnOpen.setTextColor(0xFFFFFFFF);
        btnOpen.setBackgroundColor(0xFF00AEEC);
        btnOpen.setGravity(Gravity.CENTER);
        btnOpen.setPadding(0, 24, 0, 24);
        btnOpen.setText("浏览器打开");
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bLp.bottomMargin = 16;
        btnOpen.setLayoutParams(bLp);
        btnOpen.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (TextUtils.isEmpty(currentUrl)) {
                    MsgUtil.toast(LoginActivity.this, "URL 尚未生成");
                    return;
                }
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) {
                    MsgUtil.toast(LoginActivity.this, "无浏览器");
                }
            }
        });
        root.addView(btnOpen);

        // 复制按钮
        TextView btnCopy = new TextView(this);
        btnCopy.setTextSize(15);
        btnCopy.setTextColor(0xFFFFFFFF);
        btnCopy.setBackgroundColor(0xFFFB7299);
        btnCopy.setGravity(Gravity.CENTER);
        btnCopy.setPadding(0, 24, 0, 24);
        btnCopy.setText("复制 URL");
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cLp.bottomMargin = 16;
        btnCopy.setLayoutParams(cLp);
        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (TextUtils.isEmpty(currentUrl)) return;
                MsgUtil.copyToClipboard(LoginActivity.this, currentUrl);
            }
        });
        root.addView(btnCopy);

        // 刷新按钮
        TextView btnRefresh = new TextView(this);
        btnRefresh.setTextSize(15);
        btnRefresh.setTextColor(0xFF00AEEC);
        btnRefresh.setBackgroundColor(0xFFFFFFFF);
        btnRefresh.setGravity(Gravity.CENTER);
        btnRefresh.setPadding(0, 24, 0, 24);
        btnRefresh.setText("刷新登录码");
        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { refreshQr(); }
        });
        root.addView(btnRefresh);

        contentContainer.addView(root);
    }

    private void refreshQr() {
        if (tvTip == null) return;
        tvTip.setText(getString(R.string.qr_refresh));
        CenterThreadPool.run(new Runnable() {
            @Override public void run() {
                try {
                    final LoginApi.QrResult r = KiliCompatApp.loginApi.generateQrCode();
                    handler.post(new Runnable() {
                        @Override public void run() {
                            if (r == null || TextUtils.isEmpty(r.url)) {
                                tvTip.setText("生成失败");
                                return;
                            }
                            qrcodeKey = r.qrcodeKey;
                            currentUrl = r.url;
                            tvUrl.setText(r.url);
                            tvTip.setText("请使用哔哩哔哩扫码");
                        }
                    });
                    startPoll();
                } catch (Exception e) {
                    Logu.e(Logu.TAG, "refreshQr", e);
                    handler.post(new Runnable() {
                        @Override public void run() { tvTip.setText("生成失败: " + e.getMessage()); }
                    });
                }
            }
        });
    }

    private void startPoll() {
        if (running) return;
        running = true;
        pollRunnable = new Runnable() {
            @Override public void run() {
                if (!running) return;
                if (TextUtils.isEmpty(qrcodeKey)) return;
                CenterThreadPool.run(new Runnable() {
                    @Override public void run() {
                        try {
                            final LoginApi.PollResult r = KiliCompatApp.loginApi.poll(qrcodeKey);
                            handler.post(new Runnable() {
                                @Override public void run() {
                                    if (!running) return;
                                    if (r.code == LoginApi.QR_OK) {
                                        running = false;
                                        tvTip.setText(getString(R.string.qr_success));
                                        try { KiliCompatApp.loginApi.refreshNav(); } catch (Exception ignored) {}
                                        MsgUtil.toast(LoginActivity.this, "登录成功");
                                        finish();
                                    } else if (r.code == LoginApi.QR_NOT_SCANNED) {
                                        tvTip.setText("等待扫码");
                                    } else if (r.code == LoginApi.QR_SCANNED_NOT_CONFIRM) {
                                        tvTip.setText(getString(R.string.qr_scanned));
                                    } else if (r.code == LoginApi.QR_EXPIRED) {
                                        tvTip.setText(getString(R.string.qr_expired));
                                        running = false;
                                    } else {
                                        tvTip.setText("轮询中… " + r.message);
                                    }
                                    if (running) handler.postDelayed(pollRunnable, 1500);
                                }
                            });
                        } catch (Exception e) {
                            Logu.e(Logu.TAG, "poll", e);
                            if (running) handler.postDelayed(pollRunnable, 3000);
                        }
                    }
                });
            }
        };
        handler.postDelayed(pollRunnable, 1500);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        running = false;
        if (handler != null && pollRunnable != null) handler.removeCallbacks(pollRunnable);
    }
}
