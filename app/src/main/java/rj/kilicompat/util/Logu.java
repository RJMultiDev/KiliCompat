package rj.kilicompat.util;

import android.util.Log;

/**
 * 日志工具，支持运行时开关
 * 设计参考 BiliTerminal util/Logu.java
 */
public final class Logu {
    public static final String TAG = "KiliCompat";

    public static boolean LOGV_ENABLED = false;
    public static boolean LOGD_ENABLED = true;
    public static boolean LOGI_ENABLED = true;
    public static boolean LOGW_ENABLED = true;
    public static boolean LOGE_ENABLED = true;

    private Logu() {}

    public static void v(String tag, String msg) {
        if (LOGV_ENABLED) Log.v(tag, msg);
    }

    public static void d(String tag, String msg) {
        if (LOGD_ENABLED) Log.d(tag, msg);
    }

    public static void i(String tag, String msg) {
        if (LOGI_ENABLED) Log.i(tag, msg);
    }

    public static void w(String tag, String msg) {
        if (LOGW_ENABLED) Log.w(tag, msg);
    }

    public static void e(String tag, String msg) {
        if (LOGE_ENABLED) Log.e(tag, msg);
    }

    public static void e(String tag, String msg, Throwable tr) {
        if (LOGE_ENABLED) Log.e(tag, msg, tr);
    }
}
