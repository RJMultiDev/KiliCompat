package rj.kilicompat.model;

import org.json.JSONObject;

import rj.kilicompat.util.JsonUtil;

/** KiliKili NavUserInfo 的简化版 */
public class NavUserInfo {
    public boolean isLogin;
    public long mid;
    public String uname;
    public String face;
    public int level;
    public int vipStatus;
    public int vipType;
    public int officialType; // 0=无 1/2=认证
    public String officialDesc;
    public String sign;
    public long coin;
    public long following;
    public long follower;
    public long dynamic;

    public static NavUserInfo parse(JSONObject o) {
        if (o == null) return null;
        NavUserInfo u = new NavUserInfo();
        u.isLogin = JsonUtil.optBoolean(o, "isLogin");
        u.mid = JsonUtil.optLong(o, "mid");
        u.uname = JsonUtil.optString(o, "uname");
        u.face = JsonUtil.optString(o, "face");
        u.coin = JsonUtil.optDouble(o, "money") >= 0 ? (long) JsonUtil.optDouble(o, "money") : 0;
        u.sign = JsonUtil.optString(o, "sign");
        u.following = JsonUtil.optInt(o, "following");
        u.follower = JsonUtil.optInt(o, "follower");
        u.dynamic = JsonUtil.optInt(o, "dynamic");

        JSONObject lvl = JsonUtil.optObj(o, "level_info");
        if (lvl != null) u.level = JsonUtil.optInt(lvl, "current_level");

        u.vipStatus = JsonUtil.optInt(o, "vipStatus");
        u.vipType = JsonUtil.optInt(o, "vipType");

        JSONObject off = JsonUtil.optObj(o, "official");
        if (off != null) {
            u.officialType = JsonUtil.optInt(off, "type");
            u.officialDesc = JsonUtil.optString(off, "desc");
        }
        return u;
    }
}
