package org.limeime.keyboard;

import java.util.Locale;

/**
 * 自訂版：「自訂」鍵盤主題的設定值與計算。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class CustomKeyboardTheme {
    /** 主題清單中的索引（0–5 為內建主題，6 為跟隨系統）。 */
    public static final int THEME_INDEX = 7;

    // 設定名稱（SharedPreferences），備份還原也用同一組名稱。
    public static final String PREF_BACKGROUND_COLOR = "custom_theme_bg_color";
    public static final String PREF_KEY_COLOR = "custom_theme_key_color";
    public static final String PREF_TEXT_COLOR = "custom_theme_text_color";
    public static final String PREF_KEY_ALPHA = "custom_theme_key_alpha";
    public static final String PREF_BACKGROUND_IMAGE_VERSION = "custom_theme_bg_image_version";
    /** 背景圖在 App 私有空間（filesDir）裡的位置。 */
    public static final String BACKGROUND_IMAGE_PATH = "custom_theme/background.jpg";

    public static final int DEFAULT_BACKGROUND_COLOR = 0xFFE3E5E8;
    public static final int DEFAULT_KEY_COLOR = 0xFFFFFFFF;
    public static final int DEFAULT_TEXT_COLOR = 0xFF202124;
    public static final int DEFAULT_KEY_ALPHA_PERCENT = 85;

    /** 背景圖匯入時，長邊縮到這個尺寸以內，避免佔用太多記憶體。 */
    public static final int MAX_BACKGROUND_IMAGE_SIZE = 1600;

    /** 按下時按鍵顏色往文字顏色混合的比例。 */
    private static final float PRESSED_BLEND = 0.3f;

    public final int backgroundColor;
    public final int keyColor;
    public final int textColor;
    public final int keyAlphaPercent;
    /** 背景圖版本；0 表示沒有背景圖。 */
    public final long backgroundImageVersion;

    public CustomKeyboardTheme(int backgroundColor, int keyColor, int textColor,
                               int keyAlphaPercent, long backgroundImageVersion) {
        this.backgroundColor = backgroundColor;
        this.keyColor = keyColor;
        this.textColor = textColor;
        this.keyAlphaPercent = Math.max(0, Math.min(100, keyAlphaPercent));
        this.backgroundImageVersion = backgroundImageVersion;
    }

    /** 按鍵平常的填色（套用不透明度）。 */
    public int keyFillColor() {
        int alpha = Math.round(255f * keyAlphaPercent / 100f);
        return (keyColor & 0x00FFFFFF) | (alpha << 24);
    }

    /** 按下時的填色：往文字顏色混合，並且不透明，確保看得出按下。 */
    public int pressedKeyFillColor() {
        return 0xFF000000 | blendRgb(keyColor, textColor, PRESSED_BLEND);
    }

    /** 文字是淺色時使用深色底的主題（提示框、預覽等跟著變深色）。 */
    public boolean usesDarkBase() {
        return isLight(textColor);
    }

    public boolean hasBackgroundImage() {
        return backgroundImageVersion != 0L;
    }

    /** 任何設定改變，簽章就會改變；鍵盤據此判斷是否需要重建。 */
    public String signature() {
        return backgroundColor + "/" + keyColor + "/" + textColor + "/"
                + keyAlphaPercent + "/" + backgroundImageVersion;
    }

    /** Rec. 709 亮度 ≥ 0.5 視為淺色（與 LIMEService.isColorLight 相同）。 */
    public static boolean isLight(int color) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        double luma = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0;
        return luma >= 0.5;
    }

    /** 解析 "#RRGGBB" 或 "#AARRGGBB"（# 可省略）；格式錯誤時回傳 fallback。 */
    public static int parseColor(String text, int fallback) {
        String hex = normalizeHex(text);
        return hex == null ? fallback : (int) Long.parseLong(hex, 16);
    }

    /** 是否為合法色碼格式（"#RRGGBB" 或 "#AARRGGBB"）。 */
    public static boolean isValidColor(String text) {
        return normalizeHex(text) != null;
    }

    /** 轉成 8 位十六進位字串；格式錯誤回傳 null。 */
    private static String normalizeHex(String text) {
        if (text == null) return null;
        String hex = text.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() == 6) hex = "FF" + hex;
        if (hex.length() != 8) return null;
        for (int i = 0; i < hex.length(); i++) {
            if (Character.digit(hex.charAt(i), 16) < 0) return null;
        }
        return hex;
    }

    /** 不透明時輸出 "#RRGGBB"，否則 "#AARRGGBB"。 */
    public static String toHex(int color) {
        if ((color >>> 24) == 0xFF) {
            return String.format(Locale.US, "#%06X", color & 0x00FFFFFF);
        }
        return String.format(Locale.US, "#%08X", color);
    }

    /**
     * 以「置中裁切」把圖片放進區域時，要取用的圖片範圍 {left, top, right, bottom}。
     * 圖片不會變形，多出來的部分左右或上下平均裁掉。
     */
    public static int[] centerCropSource(int srcWidth, int srcHeight, int dstWidth, int dstHeight) {
        if (srcWidth <= 0 || srcHeight <= 0) return new int[]{0, 0, 0, 0};
        if (dstWidth <= 0 || dstHeight <= 0) return new int[]{0, 0, srcWidth, srcHeight};
        long srcByDst = (long) srcWidth * dstHeight;
        long dstBySrc = (long) dstWidth * srcHeight;
        if (srcByDst > dstBySrc) {
            int cropWidth = (int) ((long) srcHeight * dstWidth / dstHeight);
            int left = (srcWidth - cropWidth) / 2;
            return new int[]{left, 0, left + cropWidth, srcHeight};
        }
        if (srcByDst < dstBySrc) {
            int cropHeight = (int) ((long) srcWidth * dstHeight / dstWidth);
            int top = (srcHeight - cropHeight) / 2;
            return new int[]{0, top, srcWidth, top + cropHeight};
        }
        return new int[]{0, 0, srcWidth, srcHeight};
    }

    /** 解碼圖片時的縮小倍數（2 的次方），讓長邊不小於 maxSize 的前提下盡量縮小。 */
    public static int sampleSize(int width, int height, int maxSize) {
        int longest = Math.max(width, height);
        int sample = 1;
        while (maxSize > 0 && longest / (sample * 2) >= maxSize) {
            sample *= 2;
        }
        return sample;
    }

    private static int blendRgb(int from, int to, float ratio) {
        int r = blendChannel((from >> 16) & 0xFF, (to >> 16) & 0xFF, ratio);
        int g = blendChannel((from >> 8) & 0xFF, (to >> 8) & 0xFF, ratio);
        int b = blendChannel(from & 0xFF, to & 0xFF, ratio);
        return (r << 16) | (g << 8) | b;
    }

    private static int blendChannel(int from, int to, float ratio) {
        return Math.round(from + (to - from) * ratio);
    }
}
