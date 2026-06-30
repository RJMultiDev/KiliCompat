package rj.kilicompat.api;

import java.util.HashMap;
import java.util.Map;

/**
 * 手写 API 基类
 * 设计参考 BiliTerminal api/*Api.java
 * 端点参考 KiliKili BiliWebApi IRecommendApi/IVideoApi/IUserApi/ISearchApi/ILoginApi
 */
public class BaseApi {

    public static final String HOST_MAIN = "https://www.bilibili.com";
    public static final String HOST_API = "https://api.bilibili.com";
    public static final String HOST_PASSPORT = "https://passport.bilibili.com";
    public static final String HOST_SPACE = "https://space.bilibili.com";
    public static final String HOST_SUGGEST = "https://s.search.bilibili.com";

    protected final Cookies cookies;

    public BaseApi(Cookies cookies) {
        this.cookies = cookies;
    }

    protected Map<String, String> baseHeaders() {
        Map<String, String> h = new HashMap<>();
        h.put("User-Agent", HttpUtil.UA_PC);
        h.put("Referer", HttpUtil.REFERER);
        h.put("Origin", HttpUtil.ORIGIN);
        h.put("Accept", "application/json, text/plain, */*");
        h.put("Accept-Language", "zh-CN,zh;q=0.9");
        return h;
    }

    protected Map<String, String> cookiesAsMap() {
        return cookies == null ? new HashMap<String, String>() : cookies.getAll();
    }

    protected HttpUtil.Response doGet(String url) throws java.io.IOException {
        return HttpUtil.get(url, baseHeaders(), cookiesAsMap());
    }

    protected HttpUtil.Response doGetWithHeaders(String url, Map<String, String> extraHeaders) throws java.io.IOException {
        Map<String, String> h = baseHeaders();
        if (extraHeaders != null) h.putAll(extraHeaders);
        return HttpUtil.get(url, h, cookiesAsMap());
    }

    protected HttpUtil.Response doPost(String url, String body) throws java.io.IOException {
        return HttpUtil.post(url, body, baseHeaders(), cookiesAsMap());
    }

    /** 合并服务端 Set-Cookie 到 cookies */
    protected void mergeCookies(HttpUtil.Response resp) {
        if (cookies == null) return;
        Map<String, String> set = resp.setCookies;
        if (set == null || set.isEmpty()) return;
        Map<String, String> merged = new HashMap<>(cookies.getAll());
        merged.putAll(set);
        cookies.putAll(merged);
    }
}
