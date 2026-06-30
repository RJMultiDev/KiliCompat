package rj.kilicompat.model;

import org.json.JSONObject;

import rj.kilicompat.util.JsonUtil;

/** 推荐结果包装 */
public class ApiResult<T> {
    public int code;
    public String message;
    public T data;
    public long timestamp;

    public boolean isSuccess() {
        return code == 0;
    }

    public static <T> ApiResult<T> parse(String body, Parser<T> parser) {
        ApiResult<T> r = new ApiResult<>();
        if (body == null || body.isEmpty()) {
            r.code = -1;
            r.message = "empty body";
            return r;
        }
        try {
            JSONObject root = new JSONObject(body);
            r.code = JsonUtil.optInt(root, "code", -1);
            r.message = JsonUtil.optString(root, "message");
            r.timestamp = JsonUtil.optLong(root, "timestamp");
            Object dataObj = root.opt("data");
            if (dataObj instanceof JSONObject) {
                r.data = parser.parse((JSONObject) dataObj);
            } else if (dataObj instanceof org.json.JSONArray) {
                r.data = parser.parseArray((org.json.JSONArray) dataObj);
            }
        } catch (Exception e) {
            r.code = -1;
            r.message = "parse error: " + e.getMessage();
        }
        return r;
    }

    public interface Parser<T> {
        T parse(JSONObject obj);
        T parseArray(org.json.JSONArray arr);
    }
}
