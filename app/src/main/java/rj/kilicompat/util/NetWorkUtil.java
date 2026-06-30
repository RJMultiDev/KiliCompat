package rj.kilicompat.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

/**
 * 网络工具
 * 设计参考 BiliTerminal util/NetWorkUtil.java
 */
public final class NetWorkUtil {

    public static final int TYPE_WIFI = 1;
    public static final int TYPE_MOBILE = 2;
    public static final int TYPE_NONE = 0;

    private NetWorkUtil() {}

    public static boolean isConnected(Context ctx) {
        return getNetType(ctx) != TYPE_NONE;
    }

    public static int getNetType(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return TYPE_NONE;
            NetworkInfo info = cm.getActiveNetworkInfo();
            if (info == null || !info.isConnected()) return TYPE_NONE;
            int type = info.getType();
            if (type == ConnectivityManager.TYPE_WIFI) return TYPE_WIFI;
            if (type == ConnectivityManager.TYPE_MOBILE) return TYPE_MOBILE;
            return TYPE_WIFI;
        } catch (Exception e) {
            return TYPE_NONE;
        }
    }
}
