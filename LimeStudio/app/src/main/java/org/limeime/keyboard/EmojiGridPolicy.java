package org.limeime.keyboard;

/**
 * 自訂版：表情符號面板每一格的位置。
 * <ul>
 *   <li>「最近使用」頁且一頁放得下：由左到右、再換行（與 Android 內建鍵盤相同）。</li>
 *   <li>其他分類頁，或最近使用超過一頁：由上到下、再往右，讓內容可以左右捲動。</li>
 * </ul>
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class EmojiGridPolicy {

    private EmojiGridPolicy() {}

    /** 這一頁要幾欄。最近使用頁至少佔滿一頁寬。 */
    public static int columns(int count, boolean recentPage, int pageColumns, int rows) {
        int topToBottomColumns = Math.max(1, (int) Math.ceil((double) count / rows));
        return recentPage ? Math.max(pageColumns, topToBottomColumns) : topToBottomColumns;
    }

    /** 第 index 格的位置 {列, 欄}。 */
    public static int[] cell(int index, int count, boolean recentPage, int pageColumns, int rows) {
        if (recentPage && count <= pageColumns * rows) {
            return new int[]{index / pageColumns, index % pageColumns};
        }
        return new int[]{index % rows, index / rows};
    }
}
