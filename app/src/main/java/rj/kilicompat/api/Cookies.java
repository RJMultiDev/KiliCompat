package rj.kilicompat.api;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Cookie 仓库，基于 SharedPreferences
 * 设计参考 BiliTerminal util/Cookies.java
 */
public final class Cookies {

    public static final String PREF = "kilicompat_cookies";
    public static final String KEY_DATA = "cookies_data";

    public static final String SESSDATA = "SESSDATA";
    public static final String BILI_JCT = "bili_jct";
    public static final String DEDE_USER_ID = "DedeUserID";
    public static final String DEDE_USER_ID__CKMD5 = "DedeUserID__ckMd5";
    public static final String SID = "sid";
    public static final String BUVID3 = "buvid3";

    private final SharedPreferences prefs;
    private Map<String, String> map;

    public Cookies(Context ctx) {
        this.prefs = ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
        this.map = load();
    }

    private Map<String, String> load() {
        String raw = prefs.getString(KEY_DATA, "");
        Map<String, String> m = new HashMap<>();
        if (TextUtils.isEmpty(raw)) return m;
        for (String s : raw.split("; ")) {
            int idx = s.indexOf('=');
            if (idx > 0) m.put(s.substring(0, idx), s.substring(idx + 1));
        }
        return m;
    }

    private void save() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : map.entrySet()) {
            if (sb.length() > 0) sb.append("; ");
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        prefs.edit().putString(KEY_DATA, sb.toString()).apply();
    }

    public synchronized Map<String, String> getAll() {
        return new HashMap<>(map);
    }

    public synchronized String get(String key) {
        return map.get(key);
    }

    public synchronized String get(String key, String def) {
        String v = map.get(key);
        return v == null ? def : v;
    }

    public synchronized void put(String key, String value) {
        if (value == null) return;
        map.put(key, value);
        save();
    }

    public synchronized void putAll(Map<String, String> cookies) {
        if (cookies == null) return;
        map.putAll(cookies);
        save();
    }

    public synchronized void remove(String key) {
        map.remove(key);
        save();
    }

    public synchronized void clear() {
        map.clear();
        save();
    }

    public synchronized boolean isEmpty() {
        return map.isEmpty();
    }

    public boolean isLogin() {
        return !TextUtils.isEmpty(get(SESSDATA));
    }

    public long getMid() {
        String v = get(DEDE_USER_ID);
        if (TextUtils.isEmpty(v)) return 0L;
        try { return Long.parseLong(v); } catch (Exception e) { return 0L; }
    }
}
