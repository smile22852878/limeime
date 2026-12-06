package org.limeime.clipboard;

import java.util.regex.Pattern;

/**
 * 自訂版：判斷剪貼簿文字的分類（電話／網址／Email），以及是否為驗證碼（不記錄）。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class ClipboardClassifier {
    public static final int OTHER = 0;
    public static final int PHONE = 1;
    public static final int URL = 2;
    public static final int EMAIL = 3;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern URL_PATTERN =
            Pattern.compile("^(https?://\\S+|www\\.\\S+\\.\\S+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PHONE_CHARS = Pattern.compile("^\\+?[0-9()\\-\\s]+$");
    private static final int PHONE_MIN_DIGITS = 8;
    private static final int PHONE_MAX_DIGITS = 15;

    /** 只有數字時：驗證碼通常是 4 或 6 碼。 */
    private static final Pattern BARE_CODE = Pattern.compile("^(\\d{4}|\\d{6})$");
    /** 有關鍵字時：文字中含 4～8 碼數字就視為驗證碼簡訊。 */
    private static final Pattern CODE_KEYWORD = Pattern.compile(
            "驗證碼|認證碼|確認碼|一次性密碼|動態密碼|verification code|security code|passcode|\\bOTP\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern CODE_DIGITS = Pattern.compile("(?<!\\d)\\d{4,8}(?!\\d)");

    private ClipboardClassifier() {}

    public static int category(String text) {
        if (text == null) return OTHER;
        String s = text.trim();
        if (s.isEmpty()) return OTHER;
        if (EMAIL_PATTERN.matcher(s).matches()) return EMAIL;
        if (URL_PATTERN.matcher(s).matches()) return URL;
        if (PHONE_CHARS.matcher(s).matches()) {
            int digits = 0;
            for (int i = 0; i < s.length(); i++) {
                if (Character.isDigit(s.charAt(i))) digits++;
            }
            if (digits >= PHONE_MIN_DIGITS && digits <= PHONE_MAX_DIGITS) return PHONE;
        }
        return OTHER;
    }

    public static boolean isVerificationCode(String text) {
        if (text == null) return false;
        String s = text.trim();
        if (BARE_CODE.matcher(s).matches()) return true;
        return CODE_KEYWORD.matcher(s).find() && CODE_DIGITS.matcher(s).find();
    }
}
