package rj.kilicompat.api;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import rj.kilicompat.model.ApiResult;
import rj.kilicompat.model.VideoCard;
import rj.kilicompat.util.JsonUtil;
import rj.kilicompat.util.Logu;

/**
 * 推荐/热门/入站必刷
 * 端点参考 KiliKili IRecommendApi
 */
public class RecommendApi extends BaseApi {

    public RecommendApi(Cookies cookies) {
        super(cookies);
    }

    /** 推荐 feed。freshType 3 默认。 */
    public ApiResult<List<VideoCard>> getRecommend(int freshType, int pageSize) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("web_location", "1430650");
        params.put("feed_version", "V8");
        params.put("homepage_ver", "1");
        params.put("screen", "1100-2056");
        params.put("seo_info", "");
        params.put("fresh_type", String.valueOf(freshType));
        params.put("uniq_id", "");
        params.put("ps", String.valueOf(pageSize));
        params.put("fresh_idx", "1");
        params.put("fresh_idx_1h", "1");
        params.put("brush", "1");

        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/wbi/index/top/feed/rcmd", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<List<VideoCard>> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<List<VideoCard>>() {
            @Override public List<VideoCard> parse(JSONObject obj) {
                List<VideoCard> list = new ArrayList<>();
                if (obj == null) return list;
                JSONArray items = JsonUtil.optArr(obj, "item");
                if (items == null) return list;
                for (int i = 0; i < items.length(); i++) {
                    VideoCard v = parseCard(items.optJSONObject(i));
                    if (v != null) list.add(v);
                }
                return list;
            }
            @Override public List<VideoCard> parseArray(JSONArray arr) { return new ArrayList<>(); }
        });
    }

    /** 热门 */
    public ApiResult<List<VideoCard>> getPopular(int page, int pageSize) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("pn", String.valueOf(page));
        params.put("ps", String.valueOf(pageSize));
        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/popular", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<List<VideoCard>> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<List<VideoCard>>() {
            @Override public List<VideoCard> parse(JSONObject obj) {
                List<VideoCard> list = new ArrayList<>();
                if (obj == null) return list;
                JSONArray items = JsonUtil.optArr(obj, "list");
                if (items == null) return list;
                for (int i = 0; i < items.length(); i++) {
                    VideoCard v = VideoCard.parse(items.optJSONObject(i));
                    if (v != null) list.add(v);
                }
                return list;
            }
            @Override public List<VideoCard> parseArray(JSONArray arr) { return new ArrayList<>(); }
        });
    }

    /** 排行榜（KiliKili IRankingApi.getRanking，需 WBI 签名） */
    public ApiResult<List<VideoCard>> getRanking(int rid, String type) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("rid", String.valueOf(rid));
        params.put("type", type);
        params.put("web_location", "333.934");
        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/ranking/v2", params);
        String key = WbiUtil.getMixinKey();
        if (!key.isEmpty()) url = WbiUtil.signUrl(url, key);
        Logu.d(Logu.TAG, "Ranking URL: " + url);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        Logu.d(Logu.TAG, "Ranking resp: code=" + resp.code + " bodyLen=" + (resp.body == null ? 0 : resp.body.length));
        if (resp.code != 200) {
            ApiResult<List<VideoCard>> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<List<VideoCard>>() {
            @Override public List<VideoCard> parse(JSONObject obj) {
                List<VideoCard> list = new ArrayList<>();
                if (obj == null) return list;
                JSONArray items = JsonUtil.optArr(obj, "list");
                if (items == null) return list;
                for (int i = 0; i < items.length(); i++) {
                    VideoCard v = VideoCard.parse(items.optJSONObject(i));
                    if (v != null) list.add(v);
                }
                return list;
            }
            @Override public List<VideoCard> parseArray(JSONArray arr) { return new ArrayList<>(); }
        });
    }

    /** 入站必刷 */
    public ApiResult<List<VideoCard>> getPrecious(int page, int pageSize) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("page", String.valueOf(page));
        params.put("page_size", String.valueOf(pageSize));
        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/popular/precious", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<List<VideoCard>> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<List<VideoCard>>() {
            @Override public List<VideoCard> parse(JSONObject obj) {
                List<VideoCard> list = new ArrayList<>();
                if (obj == null) return list;
                JSONArray items = JsonUtil.optArr(obj, "list");
                if (items == null) return list;
                for (int i = 0; i < items.length(); i++) {
                    VideoCard v = VideoCard.parse(items.optJSONObject(i));
                    if (v != null) list.add(v);
                }
                return list;
            }
            @Override public List<VideoCard> parseArray(JSONArray arr) { return new ArrayList<>(); }
        });
    }

    private static VideoCard parseCard(JSONObject o) {
        if (o == null) return null;
        VideoCard v = VideoCard.parse(o);
        if (v == null) return null;
        // 卡片中可能嵌入 bvid
        if (v.bvid == null || v.bvid.isEmpty()) v.bvid = JsonUtil.optString(o, "bvid");
        if (v.pic == null || v.pic.isEmpty()) v.pic = JsonUtil.optString(o, "pic");
        return v;
    }
}
