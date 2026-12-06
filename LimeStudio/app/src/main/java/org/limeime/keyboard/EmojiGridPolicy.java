package org.limeime.keyboard;

/**
 * 自訂版：表情符號面板改為上下滑動（類似 Gboard）。
 * 每個分類依序往下排，每一列由左到右放 columns 個，滿了換行。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class EmojiGridPolicy {

    /** 列高 ÷ 欄寬，量自三星鍵盤表情面板（約 78px ÷ 104px）。 */
    static final float ROW_HEIGHT_RATIO = 0.75f;
    /** 表情字級 ÷ 欄寬，量自三星鍵盤（表情約佔欄寬 55%，字級約 47%）。 */
    static final float GLYPH_SIZE_RATIO = 0.47f;

    /** 一次看得到幾列（同三星鍵盤），其餘往下滑。 */
    public static final int VISIBLE_ROWS = 6;

    private EmojiGridPolicy() {}

    /** 分類列每個分類按鈕的寬度：平均分配可用寬度，但不小於 minWidth。 */
    public static int categoryTabWidth(int availableWidth, int count, int minWidth) {
        if (count <= 0) return minWidth;
        return Math.max(minWidth, availableWidth / count);
    }

    /** 表情區固定高度：VISIBLE_ROWS 列。避免面板隨表情數量撐高到整個螢幕。 */
    public static int viewportHeight(int rowHeight) {
        return rowHeight * VISIBLE_ROWS;
    }

    /** 每列高度（像素），依欄寬與「鍵盤大小」設定（限制在 0.8～1.2）。 */
    public static int rowHeight(int columnWidth, float keyboardSizeScale) {
        return Math.round(columnWidth * ROW_HEIGHT_RATIO * clampScale(keyboardSizeScale));
    }

    /** 表情字級（像素）。 */
    public static int glyphTextSize(int columnWidth, float keyboardSizeScale) {
        return Math.round(columnWidth * GLYPH_SIZE_RATIO * clampScale(keyboardSizeScale));
    }

    private static float clampScale(float scale) {
        return Math.max(0.8f, Math.min(1.2f, scale));
    }

    /** count 個表情需要幾列。 */
    public static int rows(int count, int columns) {
        int safeColumns = Math.max(1, columns);
        return (Math.max(0, count) + safeColumns - 1) / safeColumns;
    }

    /** 第 index 個表情的位置 {列, 欄}。 */
    public static int[] cell(int index, int columns) {
        int safeColumns = Math.max(1, columns);
        return new int[]{index / safeColumns, index % safeColumns};
    }

    /** 一個分類區塊的高度（像素）。rowHeight 已含上下間距。 */
    public static int sectionHeight(int count, int columns, int rowHeight) {
        return rows(count, columns) * rowHeight;
    }

    /**
     * 目前捲動位置屬於哪個分類（用來亮起下方分類按鈕）。
     * @param sectionStarts 每個分類區塊開始的位置，由小到大
     */
    public static int categoryAt(int scrollY, int[] sectionStarts) {
        int active = 0;
        if (sectionStarts == null) return active;
        for (int i = 0; i < sectionStarts.length; i++) {
            if (sectionStarts[i] <= scrollY + 1) {
                active = i;
            } else {
                break;
            }
        }
        return active;
    }
}
