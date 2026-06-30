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

/**
 * 视频详情
 * 端点参考 KiliKili IVideoApi
 */
public class VideoInfoApi extends BaseApi {

    public static class VideoDetail {
        public VideoCard card;
        public List<Page> pages = new ArrayList<>();
        public String descV2Text;
        public boolean liked;
        public boolean coinGiven;
        public boolean favGiven;
    }

    public static class Page {
        public long cid;
        public int duration;
        public String part;
    }

    public VideoInfoApi(Cookies cookies) {
        super(cookies);
    }

    public ApiResult<VideoDetail> getDetail(long aid, String bvid) throws IOException {
        Map<String, String> params = new HashMap<>();
        if (bvid != null && !bvid.isEmpty()) {
            params.put("bvid", bvid);
        } else {
            params.put("aid", String.valueOf(aid));
        }
        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/view", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<VideoDetail> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<VideoDetail>() {
            @Override public VideoDetail parse(JSONObject obj) {
                VideoDetail d = new VideoDetail();
                if (obj == null) return d;
                d.card = VideoCard.parse(obj);
                JSONArray pages = JsonUtil.optArr(obj, "pages");
                if (pages != null) {
                    for (int i = 0; i < pages.length(); i++) {
                        JSONObject p = pages.optJSONObject(i);
                        if (p == null) continue;
                        Page page = new Page();
                        page.cid = JsonUtil.optLong(p, "cid");
                        page.duration = JsonUtil.optInt(p, "duration");
                        page.part = JsonUtil.optString(p, "part");
                        d.pages.add(page);
                    }
                }
                return d;
            }
            @Override public VideoDetail parseArray(JSONArray arr) { return new VideoDetail(); }
        });
    }

    /** 播放 URL */
    public ApiResult<JSONObject> getPlayUrl(long aid, long cid, int qn) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("avid", String.valueOf(aid));
        params.put("cid", String.valueOf(cid));
        params.put("qn", String.valueOf(qn));
        params.put("fnval", "1");
        params.put("fnver", "0");
        params.put("platform", "pc");
        String url = HttpUtil.buildUrl(HOST_API + "/x/player/wbi/playurl", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<JSONObject> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<JSONObject>() {
            @Override public JSONObject parse(JSONObject obj) { return obj; }
            @Override public JSONObject parseArray(JSONArray arr) { return null; }
        });
    }

    public ApiResult<List<VideoCard>> getRelated(long aid, String bvid) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("aid", String.valueOf(aid));
        if (bvid != null && !bvid.isEmpty()) params.put("bvid", bvid);
        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/archive/related", params);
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
                JSONArray arr = JsonUtil.optArr(obj, "data");
                if (arr == null) return list;
                for (int i = 0; i < arr.length(); i++) {
                    VideoCard v = VideoCard.parse(arr.optJSONObject(i));
                    if (v != null) list.add(v);
                }
                return list;
            }
            @Override public List<VideoCard> parseArray(JSONArray arr) {
                List<VideoCard> list = new ArrayList<>();
                if (arr == null) return list;
                for (int i = 0; i < arr.length(); i++) {
                    VideoCard v = VideoCard.parse(arr.optJSONObject(i));
                    if (v != null) list.add(v);
                }
                return list;
            }
        });
    }

    /** 获取视频标签 */
    public ApiResult<List<String>> getTags(long aid) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("aid", String.valueOf(aid));
        String url = HttpUtil.buildUrl(HOST_API + "/x/tag/archive/tags", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<List<String>> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<List<String>>() {
            @Override public List<String> parse(JSONObject obj) {
                List<String> tags = new ArrayList<>();
                if (obj == null) return tags;
                JSONArray arr = JsonUtil.optArr(obj, "data");
                if (arr == null) return tags;
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject t = arr.optJSONObject(i);
                    if (t != null) {
                        String name = JsonUtil.optString(t, "tag_name");
                        if (!name.isEmpty()) tags.add(name);
                    }
                }
                return tags;
            }
            @Override public List<String> parseArray(JSONArray arr) { return new ArrayList<>(); }
        });
    }
}
