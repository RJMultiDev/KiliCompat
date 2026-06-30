package rj.kilicompat.api;

import android.text.TextUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * B 站 aid/bvid 互转
 * 设计参考 BiliTerminal api/BilibiliIDConverter.java
 * 字符表来自 KiliKili BiliWebApi
 */
public final class BilibiliIDConverter {

    public static final String TABLE = "FcwAPNKTMug3GV5Lj7EJnHpWsx4tb8haYeviqBz6rkCy12mUSDQX9RdoZf";
    public static final long MAX = (1L << 51) - 1;
    public static final long XOR = 23442827791579L;
    public static final long MASK = (1L << 36) - 1;
    public static final long ALPHABET_SIZE = 58L;
    public static final long[] ENCODE_SEQ = { 11, 10, 3, 8, 4, 6 };
    public static final long XOR2 = 8728348608L;

    private BilibiliIDConverter() {}

    public static String av2bv(long aid) {
        byte[] bytes = new byte[] { (byte)'B', (byte)'V', 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        long tmp = (MAX & (aid ^ XOR)) | 1L << 36;
        for (int i = 0; i < 6; i++) {
            int pos = (int) ENCODE_SEQ[i];
            long powExp = (long) pos - ENCODE_SEQ[0] + (long) i;
            long idx = tmp / power(ALPHABET_SIZE, powExp);
            bytes[2 + i] = (byte) TABLE.charAt((int) (idx % ALPHABET_SIZE));
            tmp = idx / (idx < ALPHABET_SIZE ? 1 : ALPHABET_SIZE);
        }
        return new String(bytes);
    }

    public static long bv2av(String bvid) {
        if (TextUtils.isEmpty(bvid) || bvid.length() < 10) return 0;
        String body = bvid.substring(bvid.startsWith("BV") ? 2 : 0);
        long r = 0;
        for (int i = 0; i < body.length(); i++) {
            long idx = TABLE.indexOf(body.charAt(i));
            if (idx < 0) continue;
            r = r * ALPHABET_SIZE + idx;
        }
        return (r & MASK) ^ XOR2;
    }

    private static long power(long base, long exp) {
        long r = 1;
        for (long i = 0; i < exp; i++) r *= base;
        return r;
    }
}
