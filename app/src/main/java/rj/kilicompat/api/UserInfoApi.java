package rj.kilicompat.api;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import rj.kilicompat.model.ApiResult;
import rj.kilicompat.model.NavUserInfo;
import rj.kilicompat.util.JsonUtil;

/**
 * 用户相关 API
 * 端点参考 KiliKili IUserApi
 */
public class UserInfoApi extends BaseApi {

    public static class UserCard {
        public long mid;
        public String name;
        public String face;
        public String sign;
        public int level;
        public int fans;
        public int following;
        public int archiveCount;
        public int articleCount;
        public int likeNum;
        public int officialType;
        public String officialDesc;
        public int vipStatus;
    }

    public UserInfoApi(Cookies cookies) {
        super(cookies);
    }

    /** 导航信息（自身） */
    public ApiResult<NavUserInfo> getMyInfo() throws IOException {
        String url = HOST_API + "/x/web-interface/nav";
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<NavUserInfo> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<NavUserInfo>() {
            @Override public NavUserInfo parse(JSONObject obj) {
                if (obj == null) return null;
                if (!JsonUtil.optBoolean(obj, "isLogin")) return null;
                return NavUserInfo.parse(obj);
            }
            @Override public NavUserInfo parseArray(JSONArray arr) { return null; }
        });
    }

    public ApiResult<UserCard> getCard(long mid) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("mid", String.valueOf(mid));
        params.put("photo", "true");
        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/card", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<UserCard> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<UserCard>() {
            @Override public UserCard parse(JSONObject obj) {
                UserCard u = new UserCard();
                if (obj == null) return u;
                u.mid = JsonUtil.optLong(obj, "mid");
                JSONObject card = JsonUtil.optObj(obj, "card");
                if (card != null) {
                    u.name = JsonUtil.optString(card, "name");
                    u.face = JsonUtil.optString(card, "face");
                    u.sign = JsonUtil.optString(card, "sign");
                    u.fans = JsonUtil.optInt(card, "fans");
                    u.following = JsonUtil.optInt(card, "attention");
                    u.likeNum = JsonUtil.optInt(card, "likes");
                }
                JSONObject archive = JsonUtil.optObj(obj, "archive");
                if (archive != null) {
                    u.archiveCount = JsonUtil.optInt(archive, "count");
                }
                JSONObject article = JsonUtil.optObj(obj, "article");
                if (article != null) {
                    u.articleCount = JsonUtil.optInt(article, "count");
                }
                JSONObject lvl = JsonUtil.optObj(obj, "level_info");
                if (lvl != null) u.level = JsonUtil.optInt(lvl, "current_level");
                JSONObject off = JsonUtil.optObj(obj, "official");
                if (off != null) {
                    u.officialType = JsonUtil.optInt(off, "type");
                    u.officialDesc = JsonUtil.optString(off, "desc");
                }
                JSONObject vip = JsonUtil.optObj(obj, "vip");
                if (vip != null) u.vipStatus = JsonUtil.optInt(vip, "status");
                return u;
            }
            @Override public UserCard parseArray(JSONArray arr) { return new UserCard(); }
        });
    }

    public ApiResult<List<rj.kilicompat.model.VideoCard>> getUserVideos(long mid, int page, int pageSize) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("mid", String.valueOf(mid));
        params.put("pn", String.valueOf(page));
        params.put("ps", String.valueOf(pageSize));
        params.put("order", "pubdate");
        String url = HttpUtil.buildUrl(HOST_API + "/x/space/wbi/arc/search", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<List<rj.kilicompat.model.VideoCard>> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<List<rj.kilicompat.model.VideoCard>>() {
            @Override public List<rj.kilicompat.model.VideoCard> parse(JSONObject obj) {
                List<rj.kilicompat.model.VideoCard> list = new ArrayList<>();
                if (obj == null) return list;
                JSONObject listObj = JsonUtil.optObj(obj, "list");
                if (listObj == null) return list;
                JSONArray vlist = JsonUtil.optArr(listObj, "vlist");
                if (vlist == null) return list;
                for (int i = 0; i < vlist.length(); i++) {
                    rj.kilicompat.model.VideoCard v = rj.kilicompat.model.VideoCard.parse(vlist.optJSONObject(i));
                    if (v != null) list.add(v);
                }
                return list;
            }
            @Override public List<rj.kilicompat.model.VideoCard> parseArray(JSONArray arr) { return new ArrayList<>(); }
        });
    }
}
