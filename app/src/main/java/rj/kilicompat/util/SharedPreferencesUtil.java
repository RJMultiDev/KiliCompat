package rj.kilicompat.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

/**
 * SharedPreferences 包装，自动 fallback 到 PreferenceManager 默认
 * 设计参考 BiliTerminal util/SharedPreferencesUtil.java
 */
public final class SharedPreferencesUtil {
    public static final String PREF_NAME = "kilicompat";

    public static SharedPreferences get(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static String getString(Context ctx, String key, String def) {
        return get(ctx).getString(key, def);
    }

    public static int getInt(Context ctx, String key, int def) {
        return get(ctx).getInt(key, def);
    }

    public static long getLong(Context ctx, String key, long def) {
        return get(ctx).getLong(key, def);
    }

    public static boolean getBoolean(Context ctx, String key, boolean def) {
        return get(ctx).getBoolean(key, def);
    }

    public static float getFloat(Context ctx, String key, float def) {
        return get(ctx).getFloat(key, def);
    }

    public static void put(Context ctx, String key, Object value) {
        SharedPreferences.Editor e = get(ctx).edit();
        if (value instanceof String) e.putString(key, (String) value);
        else if (value instanceof Integer) e.putInt(key, (Integer) value);
        else if (value instanceof Long) e.putLong(key, (Long) value);
        else if (value instanceof Boolean) e.putBoolean(key, (Boolean) value);
        else if (value instanceof Float) e.putFloat(key, (Float) value);
        else e.apply();
        e.apply();
    }

    public static void remove(Context ctx, String key) {
        get(ctx).edit().remove(key).apply();
    }

    public static void clear(Context ctx) {
        get(ctx).edit().clear().apply();
    }

    public static boolean contains(Context ctx, String key) {
        return get(ctx).contains(key);
    }

    public static String[] getStringArray(Context ctx, String key) {
        String s = getString(ctx, key, "");
        if (s == null || s.isEmpty()) return new String[0];
        return s.split("");
    }

    public static void putStringArray(Context ctx, String key, String[] arr) {
        put(ctx, key, join(arr, ""));
    }

    private static String join(String[] arr, String sep) {
        if (arr == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(sep);
            sb.append(arr[i]);
        }
        return sb.toString();
    }
}
