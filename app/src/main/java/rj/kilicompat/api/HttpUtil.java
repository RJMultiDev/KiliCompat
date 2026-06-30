package rj.kilicompat.api;

import android.text.TextUtils;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import rj.kilicompat.util.Logu;

/**
 * 手写 HTTP 工具，基于 HttpURLConnection
 * 模拟 BiliTerminal api/HttpUtil.java 的设计
 */
public final class HttpUtil {

    public static final String UA_PC = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36";
    public static final String UA_BILI = "Mozilla/5.0 BiliDroid/2.0.1 (bbcallen@gmail.com) " +
            "os/android model/android_hd mobi_app/android_hd build/2001100 channel/master " +
            "innerVer/2001100 osVer/15 network/2";

    public static final String REFERER = "https://www.bilibili.com";
    public static final String ORIGIN = "https://www.bilibili.com";

    public static final int TIMEOUT_CONNECT = 15000;
    public static final int TIMEOUT_READ = 20000;

    private static boolean trustAllInitialized = false;

    private HttpUtil() {}

    public static Response get(String url) throws IOException {
        return get(url, new HashMap<String, String>(), null);
    }

    public static Response get(String url, Map<String, String> headers) throws IOException {
        return get(url, headers, null);
    }

    public static Response get(String url, Map<String, String> headers, Map<String, String> cookies) throws IOException {
        return request("GET", url, null, headers, cookies);
    }

    public static Response post(String url, String body) throws IOException {
        return post(url, body, new HashMap<String, String>(), null);
    }

    public static Response post(String url, String body, Map<String, String> headers, Map<String, String> cookies) throws IOException {
        return request("POST", url, body, headers, cookies);
    }

    public static Response request(String method, String url, String body,
                                    Map<String, String> headers, Map<String, String> cookies) throws IOException {
        if (!trustAllInitialized) {
            trustAllHosts();
            trustAllInitialized = true;
        }
        URL u = new URL(url);
        HttpURLConnection conn = (HttpURLConnection) u.openConnection();
        if (conn instanceof HttpsURLConnection) {
            try {
                ((HttpsURLConnection) conn).setSSLSocketFactory(trustAllContext().getSocketFactory());
            } catch (Exception ex) {
                // trustAll failed; continue
            }
        }
        conn.setRequestMethod(method);
        conn.setConnectTimeout(TIMEOUT_CONNECT);
        conn.setReadTimeout(TIMEOUT_READ);
        conn.setInstanceFollowRedirects(true);
        conn.setUseCaches(false);
        conn.setDoInput(true);
        conn.setRequestProperty("User-Agent", UA_PC);
        conn.setRequestProperty("Accept", "application/json, text/plain, */*");
        conn.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9");
        conn.setRequestProperty("Accept-Encoding", "gzip, deflate");
        conn.setRequestProperty("Referer", REFERER);
        conn.setRequestProperty("Origin", ORIGIN);

        if (headers != null) {
            Iterator<Map.Entry<String, String>> it = headers.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, String> e = it.next();
                if (e.getValue() != null) {
                    conn.setRequestProperty(e.getKey(), e.getValue());
                }
            }
        }
        if (cookies != null && !cookies.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            Iterator<Map.Entry<String, String>> it = cookies.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<String, String> e = it.next();
                if (e.getValue() == null) continue;
                if (sb.length() > 0) sb.append("; ");
                sb.append(e.getKey()).append('=').append(e.getValue());
            }
            if (sb.length() > 0) conn.setRequestProperty("Cookie", sb.toString());
        }

        if (!TextUtils.isEmpty(body)) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            byte[] data = body.getBytes("UTF-8");
            OutputStream os = conn.getOutputStream();
            try {
                os.write(data);
                os.flush();
            } finally {
                os.close();
            }
        }

        int code = conn.getResponseCode();
        InputStream is;
        if (code >= 400) {
            is = conn.getErrorStream();
        } else {
            is = conn.getInputStream();
        }
        String encoding = conn.getContentEncoding();
        InputStream wrapped = is;
        if (wrapped != null) {
            if ("gzip".equalsIgnoreCase(encoding)) {
                wrapped = new GZIPInputStream(wrapped);
            } else if ("deflate".equalsIgnoreCase(encoding)) {
                wrapped = new InflaterInputStream(wrapped);
            }
        }
        byte[] bytes = readAll(wrapped);
        Map<String, List<String>> respHeaders = conn.getHeaderFields();
        Map<String, String> setCookies = new HashMap<>();
        List<String> setCookieList = respHeaders.get("Set-Cookie");
        if (setCookieList != null) {
            for (String c : setCookieList) {
                int semi = c.indexOf(';');
                String kv = (semi >= 0 ? c.substring(0, semi) : c);
                int eq = kv.indexOf('=');
                if (eq > 0) {
                    setCookies.put(kv.substring(0, eq), kv.substring(eq + 1));
                }
            }
        }
        conn.disconnect();
        return new Response(code, bytes, setCookies);
    }

    public static byte[] readAll(InputStream is) throws IOException {
        if (is == null) return new byte[0];
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        try {
            while ((n = is.read(buf)) >= 0) {
                baos.write(buf, 0, n);
            }
        } finally {
            try { is.close(); } catch (Exception ignored) {}
        }
        return baos.toByteArray();
    }

    public static String readAsString(InputStream is) throws IOException {
        return new String(readAll(is), "UTF-8");
    }

    public static String buildQuery(Map<String, ?> params) {
        if (params == null || params.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        Iterator<? extends Map.Entry<String, ?>> it = params.entrySet().iterator();
        try {
            while (it.hasNext()) {
                Map.Entry<String, ?> e = it.next();
                if (e.getValue() == null) continue;
                if (sb.length() > 0) sb.append('&');
                sb.append(URLEncoder.encode(e.getKey(), "UTF-8"));
                sb.append('=');
                sb.append(URLEncoder.encode(String.valueOf(e.getValue()), "UTF-8"));
            }
        } catch (Exception e) {
            return sb.toString();
        }
        return sb.toString();
    }

    public static String buildUrl(String base, Map<String, ?> params) {
        String q = buildQuery(params);
        if (q.isEmpty()) return base;
        if (base.contains("?")) return base + "&" + q;
        return base + "?" + q;
    }

    private static void trustAllHosts() {
        try {
            SSLContext sc = trustAllContext();
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier((hostname, session) -> true);
        } catch (Exception e) {
            Logu.e(Logu.TAG, "trustAllHosts failed", e);
        }
    }

    private static SSLContext trustAllContext() throws Exception {
        TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    @Override public java.security.cert.X509Certificate[] getAcceptedIssuers() { return new java.security.cert.X509Certificate[0]; }
                    @Override public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) {}
                    @Override public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) {}
                }
        };
        SSLContext sc = SSLContext.getInstance("TLS");
        sc.init(null, trustAllCerts, new java.security.SecureRandom());
        return sc;
    }

    public static class Response {
        public final int code;
        public final byte[] body;
        public final Map<String, String> setCookies;

        public Response(int code, byte[] body, Map<String, String> setCookies) {
            this.code = code;
            this.body = body == null ? new byte[0] : body;
            this.setCookies = setCookies == null ? new HashMap<String, String>() : setCookies;
        }

        public String bodyAsString() {
            try { return new String(body, "UTF-8"); }
            catch (Exception e) { return ""; }
        }
    }
}
