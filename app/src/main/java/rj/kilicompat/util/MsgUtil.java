package rj.kilicompat.util;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

/**
 * 消息/提示工具
 * 设计参考 BiliTerminal util/MsgUtil.java
 */
public final class MsgUtil {

    private MsgUtil() {}

    public static void toast(Context ctx, String msg) {
        ToolsUtil.toast(ctx, msg);
    }

    public static void toastLong(Context ctx, String msg) {
        ToolsUtil.toastLong(ctx, msg);
    }

    public static void copyToClipboard(Context ctx, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("kilicompat", text));
                toast(ctx, "已复制");
            }
        } catch (Exception e) {
            toast(ctx, "复制失败");
        }
    }
}
