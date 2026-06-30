package rj.kilicompat.util;

import android.content.Context;
import android.util.TypedValue;
import android.widget.Toast;

/**
 * 通用工具方法
 * 设计参考 BiliTerminal util/ToolsUtil.java
 */
public final class ToolsUtil {

    private ToolsUtil() {}

    public static int dp2px(Context ctx, float dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                ctx.getResources().getDisplayMetrics());
    }

    public static int sp2px(Context ctx, float sp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp,
                ctx.getResources().getDisplayMetrics());
    }

    public static int px2dp(Context ctx, int px) {
        return (int) (px / ctx.getResources().getDisplayMetrics().density);
    }

    public static String formatCount(long count) {
        if (count < 1000) return String.valueOf(count);
        if (count < 10000) return String.format("%.1fk", count / 1000.0);
        if (count < 100_000_000) return String.format("%.1f万", count / 10000.0);
        return String.format("%.1f亿", count / 100_000_000.0);
    }

    public static String formatDuration(int sec) {
        if (sec < 0) sec = 0;
        int h = sec / 3600;
        int m = (sec % 3600) / 60;
        int s = sec % 60;
        if (h > 0) return String.format("%d:%02d:%02d", h, m, s);
        return String.format("%d:%02d", m, s);
    }

    public static String formatPubdate(long ts) {
        if (ts <= 0) return "";
        long diff = (System.currentTimeMillis() / 1000) - ts;
        if (diff < 60) return "刚刚";
        if (diff < 3600) return (diff / 60) + "分钟前";
        if (diff < 86400) return (diff / 3600) + "小时前";
        if (diff < 30L * 86400) return (diff / 86400) + "天前";
        return formatYmd(ts * 1000);
    }

    public static String formatYmd(long millis) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.setTimeInMillis(millis);
        return String.format("%04d-%02d-%02d",
                c.get(java.util.Calendar.YEAR),
                c.get(java.util.Calendar.MONTH) + 1,
                c.get(java.util.Calendar.DAY_OF_MONTH));
    }

    public static String md5Hex(String s) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] b = md.digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) {
                sb.append(String.format("%02x", x & 0xFF));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public static String urlEncode(String s) {
        try { return java.net.URLEncoder.encode(s, "UTF-8"); }
        catch (Exception e) { return s; }
    }

    public static String urlDecode(String s) {
        try { return java.net.URLDecoder.decode(s, "UTF-8"); }
        catch (Exception e) { return s; }
    }

    public static boolean isEmpty(String s) {
        return s == null || s.length() == 0;
    }

    public static void toast(Context ctx, String msg) {
        if (ctx == null || msg == null) return;
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }

    public static void toastLong(Context ctx, String msg) {
        if (ctx == null || msg == null) return;
        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show();
    }
}
