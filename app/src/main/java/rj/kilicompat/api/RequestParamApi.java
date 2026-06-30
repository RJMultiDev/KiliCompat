package rj.kilicompat.api;

import org.json.JSONObject;

import java.io.IOException;

import rj.kilicompat.model.ApiResult;
import rj.kilicompat.util.JsonUtil;
import rj.kilicompat.util.Logu;
import rj.kilicompat.util.RequestParamUtil;

/**
 * B 站风控/统计相关参数预热
 * 端点参考 KiliKili IRequestParamApi
 */
public class RequestParamApi extends BaseApi {

    public static class BiliTicket {
        public String ticket;
        public long createTime;
    }

    public RequestParamApi(Cookies cookies) {
        super(cookies);
    }

    /** buvid3/4 */
    public ApiResult<Buvids> requestBuvids() throws IOException {
        String url = HOST_API + "/x/frontend/finger/spi";
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<Buvids> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<Buvids>() {
            @Override public Buvids parse(JSONObject obj) {
                if (obj == null) return null;
                Buvids b = new Buvids();
                b.buvid3 = JsonUtil.optString(obj, "b_3");
                b.buvid4 = JsonUtil.optString(obj, "b_4");
                return b;
            }
            @Override public Buvids parseArray(org.json.JSONArray arr) { return null; }
        });
    }

    public static class Buvids {
        public String buvid3;
        public String buvid4;
    }

    /** bili_ticket（web 风控） */
    public ApiResult<BiliTicket> genWebTicket() throws IOException {
        long ts = System.currentTimeMillis() / 1000;
        String hexsign = RequestParamUtil.hmacSha256Hex("XgwSnGZ1p", "ts" + ts);
        String url = HOST_API + "/bapis/bilibili.api.ticket.v1.Ticket/GenWebTicket"
                + "?key_id=ec02"
                + "&hexsign=" + hexsign
                + "&context%5Bts%5D=" + ts;
        HttpUtil.Response resp = doPost(url, "");
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<BiliTicket> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<BiliTicket>() {
            @Override public BiliTicket parse(JSONObject obj) {
                if (obj == null) return null;
                BiliTicket t = new BiliTicket();
                t.ticket = JsonUtil.optString(obj, "ticket");
                t.createTime = JsonUtil.optLong(obj, "created_at");
                return t;
            }
            @Override public BiliTicket parseArray(org.json.JSONArray arr) { return null; }
        });
    }
}
