package rj.kilicompat.activity.base;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

import rj.kilicompat.KiliCompatApp;
import rj.kilicompat.R;
import rj.kilicompat.util.CenterThreadPool;
import rj.kilicompat.util.Logu;
import rj.kilicompat.util.RequestParamUtil;

/**
 * 基类 Activity
 * 逻辑参考 KiliKili ui/activity/base/BaseActivity.kt 的 preheatCookies
 *  - 启动时预热 B 站风控/统计所需 cookies
 *  - 状态栏处理
 */
public class InstanceActivity extends android.support.v4.app.FragmentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusBarColor(getResources().getColor(R.color.status_bar));
        preheatCookies();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Logu.d(Logu.TAG, getClass().getSimpleName() + ".onResume");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    /** 预热 B 站风控/统计 cookies（KiliKili 同款） */
    private void preheatCookies() {
        CenterThreadPool.run(new Runnable() {
            @Override public void run() {
                try {
                    if (KiliCompatApp.cookies != null
                            && KiliCompatApp.cookies.get(rj.kilicompat.api.Cookies.BUVID3) == null) {
                        rj.kilicompat.api.RequestParamApi.Buvids bv =
                                KiliCompatApp.requestParamApi.requestBuvids().data;
                        if (bv != null) {
                            KiliCompatApp.cookies.put(rj.kilicompat.api.Cookies.BUVID3, bv.buvid3);
                        }
                    }
                    if (KiliCompatApp.cookies != null
                            && KiliCompatApp.cookies.get("b_lsid") == null) {
                        KiliCompatApp.cookies.put("b_lsid", RequestParamUtil.genBlsid());
                    }
                    if (KiliCompatApp.cookies != null
                            && KiliCompatApp.cookies.get("_uuid") == null) {
                        KiliCompatApp.cookies.put("_uuid", RequestParamUtil.genUuidInfoc());
                    }
                    if (KiliCompatApp.cookies != null
                            && KiliCompatApp.cookies.get("b_nut") == null) {
                        KiliCompatApp.cookies.put("b_nut", RequestParamUtil.genBnut());
                    }
                } catch (Throwable t) {
                    Logu.e(Logu.TAG, "preheatCookies partial fail", t);
                }
            }
        });
    }

    public void setStatusBarColor(int color) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                Window window = getWindow();
                window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                window.setStatusBarColor(color);
            } catch (Throwable t) {
                // ignore
            }
        }
    }

    public void setOnClick(int id, View.OnClickListener l) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(l);
    }

    @SuppressWarnings("unchecked")
    public <T extends View> T findView(int id) {
        return (T) findViewById(id);
    }

    public void setText(int id, CharSequence text) {
        View v = findViewById(id);
        if (v == null) return;
        if (v instanceof android.widget.TextView) {
            ((android.widget.TextView) v).setText(text);
        }
    }
}
