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
import rj.kilicompat.util.ToolsUtil;

/**
 * 搜索 API
 * 端点参考 KiliKili ISearchApi
 */
public class SearchApi extends BaseApi {

    public static class SearchResult {
        public int page;
        public int pagesize;
        public int numResults;
        public int numPages;
        public List<VideoCard> videoList = new ArrayList<>();
    }

    public SearchApi(Cookies cookies) {
        super(cookies);
    }

    public ApiResult<SearchResult> searchVideos(String keyword, int page) throws IOException {
        Map<String, String> params = new HashMap<>();
        params.put("keyword", keyword);
        params.put("search_type", "video");
        params.put("page", String.valueOf(page));
        String url = HttpUtil.buildUrl(HOST_API + "/x/web-interface/wbi/search/type", params);
        HttpUtil.Response resp = doGet(url);
        mergeCookies(resp);
        if (resp.code != 200) {
            ApiResult<SearchResult> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        return ApiResult.parse(resp.bodyAsString(), new ApiResult.Parser<SearchResult>() {
            @Override public SearchResult parse(JSONObject obj) {
                SearchResult sr = new SearchResult();
                if (obj == null) return sr;
                sr.page = JsonUtil.optInt(obj, "page");
                sr.pagesize = JsonUtil.optInt(obj, "pagesize");
                sr.numResults = JsonUtil.optInt(obj, "numResults");
                sr.numPages = JsonUtil.optInt(obj, "numPages");
                JSONArray result = JsonUtil.optArr(obj, "result");
                if (result == null) return sr;
                for (int i = 0; i < result.length(); i++) {
                    VideoCard v = VideoCard.parse(result.optJSONObject(i));
                    if (v != null) sr.videoList.add(v);
                }
                return sr;
            }
            @Override public SearchResult parseArray(JSONArray arr) { return new SearchResult(); }
        });
    }

    public ApiResult<List<String>> getSuggestions(String term) throws IOException {
        String url = HOST_SUGGEST + "/main/suggest?term=" + ToolsUtil.urlEncode(term);
        Map<String, String> headers = new HashMap<>();
        headers.put("User-Agent", HttpUtil.UA_PC);
        headers.put("Referer", "https://search.bilibili.com/");
        HttpUtil.Response resp = HttpUtil.get(url, headers, cookiesAsMap());
        if (resp.code != 200) {
            ApiResult<List<String>> r = new ApiResult<>();
            r.code = resp.code;
            r.message = "http " + resp.code;
            return r;
        }
        ApiResult<List<String>> result = new ApiResult<>();
        try {
            JSONObject root = new JSONObject(resp.bodyAsString());
            result.code = 0;
            List<String> tags = new ArrayList<>();
            JSONObject tagObj = JsonUtil.optObj(root, "tag");
            if (tagObj != null) {
                JSONArray arr = tagObj.names();
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        String key = arr.optString(i);
                        Object o = tagObj.opt(key);
                        if (o instanceof JSONObject) {
                            tags.add(((JSONObject) o).optString("value", key));
                        } else {
                            tags.add(key);
                        }
                    }
                }
            }
            result.data = tags;
        } catch (Exception e) {
            result.code = -1;
            result.message = e.getMessage();
        }
        return result;
    }
}
