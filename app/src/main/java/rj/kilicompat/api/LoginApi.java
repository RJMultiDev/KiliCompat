package rj.kilicompat.api;

import android.text.TextUtils;

import org.json.JSONObject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import rj.kilicompat.util.JsonUtil;
import rj.kilicompat.util.Logu;
import rj.kilicompat.util.ToolsUtil;

/**
 * QR 登录流程
 * 端点参考 KiliKili ILoginApi.requestQrCode / qrCodeLogin
 */
public class LoginApi extends BaseApi {

    public static final int QR_OK = 0;
    public static final int QR_NOT_SCANNED = 86101;   // 未扫码
    public static final int QR_SCANNED_NOT_CONFIRM = 86090; // 已扫码未确认
    public static final int QR_EXPIRED = 86038;      // 二维码已失效
    public static final int QR_CONFIRMED = 0;        // 已确认（登录成功）

    public static class QrResult {
        public String url;        // 二维码内容
        public String qrcodeKey;  // 轮询 key
    }

    public static class PollResult {
        public int code;
        public String message;
        public String cookie;     // 登录成功时返回
        public String refreshToken;
    }

    public LoginApi(Cookies cookies) {
        super(cookies);
    }

    public QrResult generateQrCode() throws IOException {
        String url = HOST_PASSPORT + "/x/passport-login/web/qrcode/generate";
        Map<String, String> h = baseHeaders();
        h.put("User-Agent", HttpUtil.UA_PC);
        HttpUtil.Response resp = HttpUtil.get(url, h, cookiesAsMap());
        mergeCookies(resp);
        if (resp.code != 200) {
            Logu.e(Logu.TAG, "generateQrCode http " + resp.code);
            return null;
        }
        try {
            JSONObject root = new JSONObject(resp.bodyAsString());
            int code = JsonUtil.optInt(root, "code");
            if (code != 0) {
                Logu.e(Logu.TAG, "generateQrCode api code=" + code + " msg=" + JsonUtil.optString(root, "message"));
                return null;
            }
            JSONObject data = JsonUtil.optObj(root, "data");
            if (data == null) return null;
            QrResult r = new QrResult();
            r.url = JsonUtil.optString(data, "url");
            r.qrcodeKey = JsonUtil.optString(data, "qrcode_key");
            return r;
        } catch (Exception e) {
            Logu.e(Logu.TAG, "generateQrCode parse", e);
            return null;
        }
    }

    public PollResult poll(String qrcodeKey) throws IOException {
        String url = HOST_PASSPORT + "/x/passport-login/web/qrcode/poll?qrcode_key=" +
                ToolsUtil.urlEncode(qrcodeKey);
        Map<String, String> h = baseHeaders();
        h.put("User-Agent", HttpUtil.UA_PC);
        HttpUtil.Response resp = HttpUtil.get(url, h, cookiesAsMap());
        mergeCookies(resp);
        PollResult r = new PollResult();
        r.code = -1;
        if (resp.code != 200) {
            r.message = "http " + resp.code;
            return r;
        }
        try {
            JSONObject root = new JSONObject(resp.bodyAsString());
            r.code = JsonUtil.optInt(root, "code");
            r.message = JsonUtil.optString(root, "message");
            JSONObject data = JsonUtil.optObj(root, "data");
            if (data != null) {
                r.cookie = JsonUtil.optString(data, "url");
                r.refreshToken = JsonUtil.optString(data, "refresh_token");
            }
        } catch (Exception e) {
            r.message = e.getMessage();
        }
        return r;
    }

    public boolean logout() throws IOException {
        String csrf = cookies == null ? "" : cookies.get(Cookies.BILI_JCT, "");
        if (TextUtils.isEmpty(csrf)) return false;
        String url = HOST_PASSPORT + "/login/exit/v2";
        Map<String, String> headers = baseHeaders();
        headers.put("Content-Type", "application/x-www-form-urlencoded");
        String body = "biliCSRF=" + ToolsUtil.urlEncode(csrf);
        HttpUtil.Response resp = HttpUtil.post(url, body, headers, cookiesAsMap());
        if (resp.code != 200) return false;
        try {
            JSONObject root = new JSONObject(resp.bodyAsString());
            return JsonUtil.optInt(root, "code") == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** 拉取登录后的 nav 信息（同步 cookie） */
    public void refreshNav() throws IOException {
        String url = HOST_API + "/x/web-interface/nav";
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
    }
}
