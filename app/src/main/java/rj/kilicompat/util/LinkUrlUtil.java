package rj.kilicompat.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * B 站 URL/分享文本解析
 * 设计参考 BiliTerminal util/LinkUrlUtil.java
 */
public final class LinkUrlUtil {

    public static final int TYPE_NONE = 0;
    public static final int TYPE_VIDEO_AV = 1;
    public static final int TYPE_VIDEO_BV = 2;
    public static final int TYPE_VIDEO_SS = 3;
    public static final int TYPE_VIDEO_EP = 4;
    public static final int TYPE_LIVE = 5;
    public static final int TYPE_ARTICLE_CV = 6;
    public static final int TYPE_USER = 7;
    public static final int TYPE_DYNAMIC = 8;

    public static final Pattern P_AV = Pattern.compile("(?i)av(\\d+)");
    public static final Pattern P_BV = Pattern.compile("(?i)(BV[0-9A-Za-z]{10})");
    public static final Pattern P_SS = Pattern.compile("(?i)ss(\\d+)");
    public static final Pattern P_EP = Pattern.compile("(?i)ep(\\d+)");
    public static final Pattern P_CV = Pattern.compile("(?i)cv(\\d+)");
    public static final Pattern P_MID = Pattern.compile("(?i)(?:space\\?|/)(uid|mid)=(\\d+)");
    public static final Pattern P_DYN = Pattern.compile("(?i)dynamic\\?id=(\\d+)");
    public static final Pattern P_DYN2 = Pattern.compile("(?i)t\\.bilibili\\.com/(\\d+)");
    public static final Pattern P_LIVE = Pattern.compile("(?i)live\\.bilibili\\.com/(\\d+)");

    public static class LinkInfo {
        public int type;
        public long aid;
        public String bvid;
        public long seasonId;
        public long epId;
        public long mid;
        public long cvid;
        public long dynamicId;
        public long roomId;

        public boolean isVideo() {
            return type == TYPE_VIDEO_AV || type == TYPE_VIDEO_BV
                    || type == TYPE_VIDEO_SS || type == TYPE_VIDEO_EP;
        }
    }

    private LinkUrlUtil() {}

    public static LinkInfo parse(String text) {
        if (text == null) return null;
        LinkInfo info = new LinkInfo();
        Matcher m;

        m = P_BV.matcher(text);
        if (m.find()) {
            info.type = TYPE_VIDEO_BV;
            info.bvid = m.group(1);
            return info;
        }
        m = P_AV.matcher(text);
        if (m.find()) {
            info.type = TYPE_VIDEO_AV;
            try { info.aid = Long.parseLong(m.group(1)); } catch (Exception ignored) {}
            return info;
        }
        m = P_EP.matcher(text);
        if (m.find()) {
            info.type = TYPE_VIDEO_EP;
            try { info.epId = Long.parseLong(m.group(1)); } catch (Exception ignored) {}
            return info;
        }
        m = P_SS.matcher(text);
        if (m.find()) {
            info.type = TYPE_VIDEO_SS;
            try { info.seasonId = Long.parseLong(m.group(1)); } catch (Exception ignored) {}
            return info;
        }
        m = P_CV.matcher(text);
        if (m.find()) {
            info.type = TYPE_ARTICLE_CV;
            try { info.cvid = Long.parseLong(m.group(1)); } catch (Exception ignored) {}
            return info;
        }
        m = P_DYN.matcher(text);
        if (m.find()) {
            info.type = TYPE_DYNAMIC;
            try { info.dynamicId = Long.parseLong(m.group(1)); } catch (Exception ignored) {}
            return info;
        }
        m = P_DYN2.matcher(text);
        if (m.find()) {
            info.type = TYPE_DYNAMIC;
            try { info.dynamicId = Long.parseLong(m.group(1)); } catch (Exception ignored) {}
            return info;
        }
        m = P_LIVE.matcher(text);
        if (m.find()) {
            info.type = TYPE_LIVE;
            try { info.roomId = Long.parseLong(m.group(1)); } catch (Exception ignored) {}
            return info;
        }
        m = P_MID.matcher(text);
        if (m.find()) {
            info.type = TYPE_USER;
            try { info.mid = Long.parseLong(m.group(2)); } catch (Exception ignored) {}
            return info;
        }
        return null;
    }
}
