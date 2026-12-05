package org.limeime.keyboard;

/**
 * 自訂版：表情符號面板改為上下滑動（類似 Gboard）。
 * 每個分類依序往下排，每一列由左到右放 columns 個，滿了換行。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class EmojiGridPolicy {

    private EmojiGridPolicy() {}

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
