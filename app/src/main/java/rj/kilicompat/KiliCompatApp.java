package rj.kilicompat;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.text.TextUtils;

import rj.kilicompat.api.Cookies;
import rj.kilicompat.api.HistoryApi;
import rj.kilicompat.api.LoginApi;
import rj.kilicompat.api.RecommendApi;
import rj.kilicompat.api.RequestParamApi;
import rj.kilicompat.api.SearchApi;
import rj.kilicompat.api.UserInfoApi;
import rj.kilicompat.api.VideoInfoApi;
import rj.kilicompat.util.Logu;
import rj.kilicompat.util.SharedPreferencesUtil;

/**
 * 全局 Application
 * 设计参考 BiliTerminal BiliTerminal.java
 */
public class KiliCompatApp extends Application {

    @SuppressLint("StaticFieldLeak")
    public static Context context;
    public static Cookies cookies;

    public static RecommendApi recommendApi;
    public static VideoInfoApi videoInfoApi;
    public static UserInfoApi userInfoApi;
    public static SearchApi searchApi;
    public static LoginApi loginApi;
    public static HistoryApi historyApi;
    public static RequestParamApi requestParamApi;

    @Override
    public void onCreate() {
        super.onCreate();
        if (context == null) {
            context = getApplicationContext();
            initApis();
            ErrorCatch.getInstance().init(context);
            Logu.LOGD_ENABLED = SharedPreferencesUtil.getBoolean(context, "dev_logd", true);
            Logu.LOGV_ENABLED = SharedPreferencesUtil.getBoolean(context, "dev_logv", false);
        }
    }

    private void initApis() {
        cookies = new Cookies(context);
        recommendApi = new RecommendApi(cookies);
        videoInfoApi = new VideoInfoApi(cookies);
        userInfoApi = new UserInfoApi(cookies);
        searchApi = new SearchApi(cookies);
        loginApi = new LoginApi(cookies);
        historyApi = new HistoryApi(cookies);
        requestParamApi = new RequestParamApi(cookies);
    }

    public static void resetCookies() {
        if (cookies != null) cookies.clear();
    }

    public static boolean isLogin() {
        return cookies != null && !TextUtils.isEmpty(cookies.get(Cookies.SESSDATA));
    }
}
