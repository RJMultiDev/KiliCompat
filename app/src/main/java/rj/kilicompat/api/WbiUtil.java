package rj.kilicompat.api;

import org.json.JSONObject;

import java.io.IOException;
import java.util.Iterator;
import java.util.TreeMap;

import rj.kilicompat.util.Logu;

/**
 * B 站 WBI 风控签名
 * 逻辑参考 KiliKili BiliWebApi WbiUtil
 */
public final class WbiUtil {

    private static final int[] MIXIN_KEY_ENC_TAB = {
            46, 47, 18, 2, 53, 8, 23, 32, 15, 50, 10, 31, 58, 3, 45, 35, 27, 43, 5, 49,
            33, 9, 42, 19, 29, 28, 14, 39, 12, 38, 41, 13, 37, 48, 7, 16, 24, 55, 40,
            61, 26, 17, 0, 1, 60, 51, 30, 4, 22, 25, 54, 21, 56, 59, 6, 63, 57, 62, 11,
            36, 20, 34, 44, 52
    };

    private static volatile String cachedMixinKey = "";
    private static volatile long cachedAt = 0L;

    private WbiUtil() {}

    public static synchronized void invalidate() {
        cachedMixinKey = "";
        cachedAt = 0L;
    }

    /**
     * 签名 URL：追加 wts + w_rid
     */
    public static String signUrl(String url, String mixinKey) {
        if (mixinKey == null || mixinKey.isEmpty()) return url;
        int q = url.indexOf('?');
        String base = q >= 0 ? url.substring(0, q) : url;
        String query = q >= 0 ? url.substring(q + 1) : "";

        String wts = String.valueOf(System.currentTimeMillis() / 1000L);
        String withWts = query.isEmpty() ? ("wts=" + wts) : (query + "&wts=" + wts);

        String sorted = sortUrlParams(withWts);
        String toSign = sorted + mixinKey;
        String wRid = md5(toSign);

        return base + "?" + withWts + "&w_rid=" + wRid;
    }

    public static String getMixinKey() throws IOException {
        long now = System.currentTimeMillis();
        if (!cachedMixinKey.isEmpty() && (now - cachedAt) < 24L * 60 * 60 * 1000L) {
            return cachedMixinKey;
        }
        // 从 nav 拿 wbi_img
        String navUrl = "https://api.bilibili.com/x/web-interface/nav";
        java.util.Map<String, String> headers = new java.util.HashMap<>();
        headers.put("User-Agent", rj.kilicompat.api.HttpUtil.UA_PC);
        headers.put("Referer", rj.kilicompat.api.HttpUtil.REFERER);
        rj.kilicompat.api.HttpUtil.Response resp = rj.kilicompat.api.HttpUtil.get(navUrl, headers, null);
        if (resp.code != 200) {
            Logu.e(Logu.TAG, "getMixinKey nav http " + resp.code);
            return "";
        }
        try {
            JSONObject root = new JSONObject(resp.bodyAsString());
            JSONObject data = root.optJSONObject("data");
            if (data == null) return "";
            JSONObject wbiImg = data.optJSONObject("wbi_img");
            if (wbiImg == null) return "";
            String imgUrl = wbiImg.optString("img_url", "");
            String subUrl = wbiImg.optString("sub_url", "");
            String rawKey = getFileFirstName(getFileNameFromLink(imgUrl))
                    + getFileFirstName(getFileNameFromLink(subUrl));
            String key = getWBIMixinKey(rawKey);
            cachedMixinKey = key;
            cachedAt = now;
            return key;
        } catch (Exception e) {
            Logu.e(Logu.TAG, "getMixinKey parse", e);
            return "";
        }
    }

    private static String getWBIMixinKey(String rawKey) {
        StringBuilder key = new StringBuilder();
        for (int i = 0; i < 32; i++) {
            int idx = MIXIN_KEY_ENC_TAB[i];
            if (idx >= 0 && idx < rawKey.length()) {
                key.append(rawKey.charAt(idx));
            }
        }
        return key.toString();
    }

    private static String getFileNameFromLink(String link) {
        if (link == null) return "fail";
        int length = link.length();
        for (int i = length - 1; i >= 1; i--) {
            if (link.charAt(i) == '/') {
                return link.substring(i + 1);
            }
        }
        return "fail";
    }

    private static String getFileFirstName(String file) {
        if (file == null) return "fail";
        for (int i = 0; i < file.length(); i++) {
            if (file.charAt(i) == '.') {
                return file.substring(0, i);
            }
        }
        return "fail";
    }

    private static String sortUrlParams(String encodedParams) {
        // 按 key 排序（保持编码格式）
        String[] parts = encodedParams.split("&");
        TreeMap<String, String> sorted = new TreeMap<>();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            int eq = p.indexOf('=');
            if (eq >= 0) {
                sorted.put(p.substring(0, eq), p);
            } else {
                sorted.put(p, p);
            }
        }
        StringBuilder sb = new StringBuilder();
        Iterator<java.util.Map.Entry<String, String>> it = sorted.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<String, String> e = it.next();
            if (sb.length() > 0) sb.append('&');
            sb.append(e.getValue());
        }
        return sb.toString();
    }

    private static String md5(String s) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(s.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
