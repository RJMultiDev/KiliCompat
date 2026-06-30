package rj.kilicompat.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import rj.kilicompat.api.HttpUtil;

/**
 * 手写图片加载器（内存 LRU + 磁盘缓存 + HttpURLConnection）
 * 设计参考 BiliTerminal util/GlideUtil.java
 */
public final class ImageLoader {

    private static final LruCache<String, Bitmap> MEM = new LruCache<String, Bitmap>(
            (int) (Runtime.getRuntime().maxMemory() / 8)) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getRowBytes() * value.getHeight();
        }
    };

    private static final ConcurrentHashMap<String, Object> TAGS = new ConcurrentHashMap<>();
    private static final ExecutorService POOL = Executors.newFixedThreadPool(3);
    private static final Handler UI = new Handler(Looper.getMainLooper());

    private ImageLoader() {}

    public static void load(Context ctx, ImageView iv, String url, int placeholder) {
        if (iv == null) return;
        iv.setImageResource(placeholder);
        if (TextUtils.isEmpty(url)) return;

        Bitmap cached = MEM.get(url);
        if (cached != null) {
            iv.setImageBitmap(cached);
            return;
        }

        Object tag = TAGS.get(url);
        if (tag == null) {
            tag = new Object();
            TAGS.put(url, tag);
        }
        iv.setTag(tag);

        File cacheFile = diskFile(ctx, url);
        if (cacheFile != null && cacheFile.exists()) {
            Bitmap bmp = decodeFile(cacheFile);
            if (bmp != null) {
                MEM.put(url, bmp);
                if (iv.getTag() == tag) iv.setImageBitmap(bmp);
                return;
            }
        }

        final ImageView view = iv;
        final Object t = tag;
        final String u = url;
        POOL.execute(new Runnable() {
            @Override public void run() {
                Bitmap bmp = download(u, cacheFile);
                if (bmp != null) MEM.put(u, bmp);
                UI.post(new Runnable() {
                    @Override public void run() {
                        if (view.getTag() != t) return;
                        if (bmp != null) view.setImageBitmap(bmp);
                    }
                });
            }
        });
    }

    private static File diskFile(Context ctx, String url) {
        try {
            File dir = new File(ctx.getCacheDir(), "imgs");
            if (!dir.exists()) dir.mkdirs();
            String name = ToolsUtil.md5Hex(url);
            return new File(dir, name + ".jpg");
        } catch (Exception e) {
            return null;
        }
    }

    private static Bitmap download(String url, File out) {
        try {
            URL u = new URL(url);
            HttpURLConnection c = (HttpURLConnection) u.openConnection();
            c.setRequestMethod("GET");
            c.setConnectTimeout(HttpUtil.TIMEOUT_CONNECT);
            c.setReadTimeout(HttpUtil.TIMEOUT_READ);
            c.setRequestProperty("User-Agent", HttpUtil.UA_PC);
            c.setRequestProperty("Referer", HttpUtil.REFERER);
            int code = c.getResponseCode();
            if (code != 200) {
                c.disconnect();
                return null;
            }
            InputStream is = c.getInputStream();
            try {
                if (out != null) {
                    OutputStream os = new FileOutputStream(out);
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = is.read(buf)) >= 0) os.write(buf, 0, n);
                    os.flush();
                    os.close();
                }
            } finally {
                is.close();
            }
            c.disconnect();
            if (out != null && out.exists()) {
                return decodeFile(out);
            }
        } catch (Exception e) {
            Logu.e(Logu.TAG, "img load fail " + url, e);
        }
        return null;
    }

    private static Bitmap decodeFile(File f) {
        try {
            BitmapFactory.Options opt = new BitmapFactory.Options();
            opt.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(f.getAbsolutePath(), opt);
            int max = 1280;
            int sample = 1;
            while (opt.outWidth / sample > max || opt.outHeight / sample > max) sample *= 2;
            BitmapFactory.Options opt2 = new BitmapFactory.Options();
            opt2.inSampleSize = sample;
            opt2.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeFile(f.getAbsolutePath(), opt2);
        } catch (Throwable t) {
            return null;
        }
    }
}
