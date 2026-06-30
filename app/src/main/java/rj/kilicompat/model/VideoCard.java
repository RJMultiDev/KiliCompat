package rj.kilicompat.model;

import org.json.JSONException;
import org.json.JSONObject;

import rj.kilicompat.util.JsonUtil;

/**
 * 视频卡片（推荐/热门/搜索通用）
 * 字段名对齐 KiliKili VideoInfo / recommend item
 */
public class VideoCard {
    public long aid;
    public String bvid;
    public long cid;
    public int tid;
    public int duration;          // 秒
    public String pic;            // 封面
    public String title;
    public long pubDate;          // 秒
    public String desc;
    public String dynamic;
    public long viewAt;           // 历史记录：观看时间（秒时间戳）
    public int progress;          // 历史记录：已观看秒数

    public Owner owner = new Owner();
    public Stat stat = new Stat();
    public String gotoAv;

    public static class Owner {
        public long mid;
        public String name;
        public String face;
    }

    public static class Stat {
        public int view;
        public int danmaku;
        public int reply;
        public int favorite;
        public int coin;
        public int share;
        public int like;
    }

    public String getBvidOrAv() {
        return bvid != null && bvid.length() > 0 ? bvid : ("av" + aid);
    }

    public String getCover() {
        if (pic == null) return "";
        if (pic.startsWith("//")) return "https:" + pic;
        if (pic.startsWith("http://")) return "https://" + pic.substring(7);
        return pic;
    }

    public static VideoCard parse(JSONObject o) {
        if (o == null) return null;
        VideoCard v = new VideoCard();
        v.aid = JsonUtil.optLong(o, "aid");
        if (v.aid == 0) v.aid = JsonUtil.optLong(o, "id");
        if (v.aid == 0) {
            // Bilibili history API uses "oid" (string) for video ID
            String oid = JsonUtil.optString(o, "oid");
            if (oid != null && oid.length() > 0) {
                try { v.aid = Long.parseLong(oid); }
                catch (NumberFormatException ignored) {}
            }
        }
        v.bvid = JsonUtil.optString(o, "bvid");
        v.cid = JsonUtil.optLong(o, "cid");
        v.tid = JsonUtil.optInt(o, "tid");
        v.duration = JsonUtil.optInt(o, "duration");
        v.pic = JsonUtil.optString(o, "pic");
        if (v.pic.isEmpty()) v.pic = JsonUtil.optString(o, "cover");
        v.title = JsonUtil.optString(o, "title");
        v.pubDate = JsonUtil.optLong(o, "pubdate");
        if (v.pubDate == 0) v.pubDate = JsonUtil.optLong(o, "pub_date");
        v.desc = JsonUtil.optString(o, "desc");
        v.dynamic = JsonUtil.optString(o, "dynamic");
        v.gotoAv = JsonUtil.optString(o, "goto");

        JSONObject owner = JsonUtil.optObj(o, "owner");
        if (owner == null) owner = JsonUtil.optObj(o, "author");
        if (owner != null) {
            v.owner.mid = JsonUtil.optLong(owner, "mid");
            v.owner.name = JsonUtil.optString(owner, "name");
            v.owner.face = JsonUtil.optString(owner, "face");
        }

        JSONObject stat = JsonUtil.optObj(o, "stat");
        if (stat != null) {
            v.stat.view = JsonUtil.optInt(stat, "view");
            v.stat.danmaku = JsonUtil.optInt(stat, "danmaku");
            v.stat.reply = JsonUtil.optInt(stat, "reply");
            v.stat.favorite = JsonUtil.optInt(stat, "favorite");
            v.stat.coin = JsonUtil.optInt(stat, "coin");
            v.stat.share = JsonUtil.optInt(stat, "share");
            v.stat.like = JsonUtil.optInt(stat, "like");
        }
        return v;
    }
}
