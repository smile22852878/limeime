package org.limeime.candidate;

/**
 * 自訂版：候選字列工具按鈕（表情、剪貼簿、語音）的圓形底樣式（參考三星鍵盤）。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class ToolbarButtonStyle {
    /** 圓形底 = 列背景往文字顏色混合 12%：淺色主題變淺灰、深色主題變深灰。 */
    static final float CIRCLE_BLEND = 0.12f;

    private ToolbarButtonStyle() {}

    public static int circleColor(int barBackground, int iconColor) {
        int r = blend((barBackground >> 16) & 0xFF, (iconColor >> 16) & 0xFF);
        int g = blend((barBackground >> 8) & 0xFF, (iconColor >> 8) & 0xFF);
        int b = blend(barBackground & 0xFF, iconColor & 0xFF);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** 選中的按鈕：圓形底改用圖示顏色（反白）。 */
    public static int selectedCircleColor(int barBackground, int iconColor) {
        return 0xFF000000 | (iconColor & 0x00FFFFFF);
    }

    /** 選中的按鈕：圖示改用背景顏色，並且不透明。 */
    public static int selectedIconColor(int barBackground, int iconColor) {
        return 0xFF000000 | (barBackground & 0x00FFFFFF);
    }

    /** 圓的直徑：按鈕較短邊扣掉兩側留白。 */
    public static int circleDiameter(int width, int height, int margin) {
        return Math.max(0, Math.min(width, height) - 2 * margin);
    }

    private static int blend(int from, int to) {
        return Math.round(from + (to - from) * CIRCLE_BLEND);
    }
}
