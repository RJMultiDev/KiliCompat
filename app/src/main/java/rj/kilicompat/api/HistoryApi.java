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

/** 历史记录。端点参考 KiliKili IHistoryApi */
public class HistoryApi extends BaseApi {

    public HistoryApi(Cookies cookies) {
        super(cookies);
    }

    public ApiResult<List<VideoCard>> getHistory(long viewAt, long max) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("type", "archive");
        if (viewAt > 0) params.put("view_at", String.valueOf(viewAt));
        if (max > 0) params.put("max", String.valueOf(max));
        params.put("business", "");
        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/history/cursor", params);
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
                    JSONObject o = items.optJSONObject(i);
                    if (o == null) continue;
                    JSONObject archive = JsonUtil.optObj(o, "history");
                    if (archive == null) continue;
                    VideoCard v = VideoCard.parse(archive);
                    if (v == null) continue;
                    // Top-level fields: view_at (timestamp), progress (seconds watched)
                    v.viewAt = JsonUtil.optLong(o, "view_at");
                    v.progress = JsonUtil.optInt(o, "progress");
                    list.add(v);
                }
                return list;
            }
            @Override public List<VideoCard> parseArray(JSONArray arr) { return new ArrayList<>(); }
        });
    }
}
