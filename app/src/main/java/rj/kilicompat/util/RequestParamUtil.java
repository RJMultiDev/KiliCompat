package rj.kilicompat.util;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Random;

/**
 * 预热参数生成
 * 逻辑参考 KiliKili BiliWebApi RequestParamUtil
 */
public final class RequestParamUtil {

    private static final String[] MP = {
            "1", "2", "3", "4", "5", "6", "7", "8", "9",
            "A", "B", "C", "D", "E", "F", "10"
    };
    private static final int[] PCK = { 8, 4, 4, 4, 12 };
    private static final String CHARSET = "0123456789ABCDEF";

    private RequestParamUtil() {}

    public static String genBlsid() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            sb.append(CHARSET.charAt(random.nextInt(CHARSET.length())));
        }
        long ts = System.currentTimeMillis();
        return sb.toString() + "_" + Long.toHexString(ts).toUpperCase(Locale.getDefault());
    }

    public static String genUuidInfoc() {
        long t = System.currentTimeMillis() % 100000;
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int len : PCK) {
            for (int i = 0; i < len; i++) {
                sb.append(MP[random.nextInt(16)]);
            }
            sb.append("-");
        }
        sb.deleteCharAt(sb.length() - 1);
        sb.append(String.format(Locale.getDefault(), "%05d", t)).append("infoc");
        return sb.toString();
    }

    public static String genBnut() {
        return String.valueOf(System.currentTimeMillis() / 1000);
    }

    public static String hmacSha256Hex(String key, String message) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            javax.crypto.spec.SecretKeySpec spec =
                    new javax.crypto.spec.SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256");
            mac.init(spec);
            byte[] bytes = mac.doFinal(message.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                String s = Integer.toHexString(0xff & b);
                if (s.length() == 1) hex.append('0');
                hex.append(s);
            }
            return hex.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
