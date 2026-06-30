package rj.kilicompat.util;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 手写 JSON 工具
 * org.json 已包含在 Android framework，无需额外依赖
 */
public final class JsonUtil {

    private JsonUtil() {}

    public static JSONObject parseObj(String s) throws JSONException {
        if (s == null) return new JSONObject();
        return new JSONObject(s);
    }

    public static JSONArray parseArr(String s) throws JSONException {
        if (s == null) return new JSONArray();
        return new JSONArray(s);
    }

    public static String optString(JSONObject obj, String key) {
        return optString(obj, key, "");
    }

    public static String optString(JSONObject obj, String key, String def) {
        if (obj == null) return def;
        if (!obj.has(key) || obj.isNull(key)) return def;
        try { return obj.getString(key); }
        catch (JSONException e) { return def; }
    }

    public static int optInt(JSONObject obj, String key) {
        return optInt(obj, key, 0);
    }

    public static int optInt(JSONObject obj, String key, int def) {
        if (obj == null) return def;
        if (!obj.has(key) || obj.isNull(key)) return def;
        try { return obj.getInt(key); }
        catch (JSONException e) {
            try { return (int) obj.getLong(key); }
            catch (JSONException ee) {
                try { return (int) obj.getDouble(key); }
                catch (JSONException eee) { return def; }
            }
        }
    }

    public static long optLong(JSONObject obj, String key) {
        return optLong(obj, key, 0L);
    }

    public static long optLong(JSONObject obj, String key, long def) {
        if (obj == null) return def;
        if (!obj.has(key) || obj.isNull(key)) return def;
        try { return obj.getLong(key); }
        catch (JSONException e) {
            try { return (long) obj.getDouble(key); }
            catch (JSONException ee) { return def; }
        }
    }

    public static double optDouble(JSONObject obj, String key) {
        return optDouble(obj, key, 0.0);
    }

    public static double optDouble(JSONObject obj, String key, double def) {
        if (obj == null) return def;
        if (!obj.has(key) || obj.isNull(key)) return def;
        try { return obj.getDouble(key); }
        catch (JSONException e) { return def; }
    }

    public static boolean optBoolean(JSONObject obj, String key) {
        return optBoolean(obj, key, false);
    }

    public static boolean optBoolean(JSONObject obj, String key, boolean def) {
        if (obj == null) return def;
        if (!obj.has(key) || obj.isNull(key)) return def;
        try { return obj.getBoolean(key); }
        catch (JSONException e) { return def; }
    }

    public static JSONObject optObj(JSONObject obj, String key) {
        if (obj == null) return null;
        if (!obj.has(key) || obj.isNull(key)) return null;
        try { return obj.getJSONObject(key); }
        catch (JSONException e) { return null; }
    }

    public static JSONArray optArr(JSONObject obj, String key) {
        if (obj == null) return null;
        if (!obj.has(key) || obj.isNull(key)) return null;
        try { return obj.getJSONArray(key); }
        catch (JSONException e) { return null; }
    }

    public static <T> List<T> toList(JSONArray arr, Converter<T> c) {
        List<T> list = new ArrayList<>();
        if (arr == null) return list;
        for (int i = 0; i < arr.length(); i++) {
            try {
                T t = c.convert(arr.get(i));
                if (t != null) list.add(t);
            } catch (JSONException ignored) {}
        }
        return list;
    }

    public static JSONObject mapToJson(Map<String, ?> map) throws JSONException {
        JSONObject o = new JSONObject();
        if (map == null) return o;
        Iterator<? extends Map.Entry<String, ?>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, ?> e = it.next();
            o.put(e.getKey(), e.getValue());
        }
        return o;
    }

    public interface Converter<T> {
        T convert(Object o) throws JSONException;
    }
}
