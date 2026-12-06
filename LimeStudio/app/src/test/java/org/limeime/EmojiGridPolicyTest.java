package org.limeime;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.limeime.keyboard.EmojiGridPolicy;

/** 表情面板改為上下滑動：每一頁都由左到右、滿 8 個換行。 */
public class EmojiGridPolicyTest {

    @Test
    public void fillsLeftToRightThenWraps() {
        assertArrayEquals(new int[]{0, 0}, EmojiGridPolicy.cell(0, 8));
        assertArrayEquals(new int[]{0, 7}, EmojiGridPolicy.cell(7, 8));
        assertArrayEquals(new int[]{1, 0}, EmojiGridPolicy.cell(8, 8));
        assertArrayEquals(new int[]{3, 7}, EmojiGridPolicy.cell(31, 8));
    }

    @Test
    public void rowsGrowDownwardWithCount() {
        assertEquals(0, EmojiGridPolicy.rows(0, 8));
        assertEquals(1, EmojiGridPolicy.rows(1, 8));
        assertEquals(1, EmojiGridPolicy.rows(8, 8));
        assertEquals(2, EmojiGridPolicy.rows(9, 8));
        assertEquals(4, EmojiGridPolicy.rows(32, 8));
        assertEquals(25, EmojiGridPolicy.rows(200, 8));
    }

    @Test
    public void everyCellStaysInsideTheColumns() {
        for (int i = 0; i < 200; i++) {
            int[] cell = EmojiGridPolicy.cell(i, 8);
            assertEquals(true, cell[1] >= 0 && cell[1] < 8);
            assertEquals(true, cell[0] < EmojiGridPolicy.rows(200, 8));
        }
    }

    @Test
    public void sectionHeightIsRowsTimesRowHeight() {
        assertEquals(0, EmojiGridPolicy.sectionHeight(0, 8, 52));
        assertEquals(52, EmojiGridPolicy.sectionHeight(5, 8, 52));
        assertEquals(208, EmojiGridPolicy.sectionHeight(32, 8, 52));
    }

    @Test
    public void categoryForScrollPicksLastStartedSection() {
        int[] starts = {0, 208, 600, 1000};
        assertEquals(0, EmojiGridPolicy.categoryAt(0, starts));
        assertEquals(0, EmojiGridPolicy.categoryAt(206, starts));
        assertEquals(1, EmojiGridPolicy.categoryAt(207, starts));   // 1px 容差
        assertEquals(2, EmojiGridPolicy.categoryAt(800, starts));
        assertEquals(3, EmojiGridPolicy.categoryAt(5000, starts));
        assertEquals(0, EmojiGridPolicy.categoryAt(100, new int[0]));
    }

    @Test
    public void invalidColumnCountIsTreatedAsOne() {
        assertEquals(3, EmojiGridPolicy.rows(3, 0));
        assertArrayEquals(new int[]{2, 0}, EmojiGridPolicy.cell(2, 0));
    }

    // 比例參考三星鍵盤：列高 ≈ 欄寬 × 0.75、表情字級 ≈ 欄寬 × 0.47

    @Test
    public void rowHeightFollowsSamsungRatio() {
        assertEquals(75, EmojiGridPolicy.rowHeight(100, 1.0f));
        assertEquals(36, EmojiGridPolicy.rowHeight(48, 1.0f));
    }

    @Test
    public void glyphSizeFollowsSamsungRatio() {
        assertEquals(47, EmojiGridPolicy.glyphTextSize(100, 1.0f));
        assertEquals(23, EmojiGridPolicy.glyphTextSize(48, 1.0f));
    }

    @Test
    public void rowIsShorterThanColumnAndGlyphFitsInRow() {
        for (int w = 30; w <= 200; w++) {
            int row = EmojiGridPolicy.rowHeight(w, 1.0f);
            int glyph = EmojiGridPolicy.glyphTextSize(w, 1.0f);
            assertEquals(true, row < w);
            assertEquals(true, glyph < row);
        }
    }

    @Test
    public void keyboardSizeSettingScalesWithinLimits() {
        assertEquals(90, EmojiGridPolicy.rowHeight(100, 1.2f));
        assertEquals(60, EmojiGridPolicy.rowHeight(100, 0.8f));
        // 超出 0.8～1.2 的設定值會被限制
        assertEquals(90, EmojiGridPolicy.rowHeight(100, 3.0f));
        assertEquals(60, EmojiGridPolicy.rowHeight(100, 0.1f));
    }

    // 面板高度固定：只顯示 6 列，其餘往下滑（修正面板撐滿整個螢幕）

    @Test
    public void viewportShowsSixRows() {
        assertEquals(6, EmojiGridPolicy.VISIBLE_ROWS);
        assertEquals(210, EmojiGridPolicy.viewportHeight(35));
    }

    @Test
    public void viewportDoesNotGrowWithEmojiCount() {
        // 不論有幾個表情，可見高度都一樣
        int rowHeight = 35;
        assertEquals(EmojiGridPolicy.viewportHeight(rowHeight),
                EmojiGridPolicy.viewportHeight(rowHeight));
        assertEquals(true, EmojiGridPolicy.viewportHeight(rowHeight)
                < EmojiGridPolicy.sectionHeight(200, 8, rowHeight));
    }

    // 分類列：10 個分類平均分配寬度，一排放得下，不用左右滑

    @Test
    public void categoryTabsShareAvailableWidth() {
        assertEquals(32, EmojiGridPolicy.categoryTabWidth(320, 10, 28));
        assertEquals(36, EmojiGridPolicy.categoryTabWidth(365, 10, 28));
    }

    @Test
    public void categoryTabsNeverNarrowerThanMinimum() {
        assertEquals(28, EmojiGridPolicy.categoryTabWidth(200, 10, 28));
        assertEquals(28, EmojiGridPolicy.categoryTabWidth(320, 0, 28));
    }
}
