package org.limeime;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.limeime.keyboard.EmojiGridPolicy;

public class EmojiGridPolicyTest {

    // 最近使用頁：8 欄 × 4 列

    @Test
    public void recentPageFillsLeftToRightThenWraps() {
        // 第 0～7 個在第一列，第 8 個換到第二列第一格
        assertArrayEquals(new int[]{0, 0}, EmojiGridPolicy.cell(0, 16, true, 8, 4));
        assertArrayEquals(new int[]{0, 7}, EmojiGridPolicy.cell(7, 16, true, 8, 4));
        assertArrayEquals(new int[]{1, 0}, EmojiGridPolicy.cell(8, 16, true, 8, 4));
        assertArrayEquals(new int[]{1, 7}, EmojiGridPolicy.cell(15, 16, true, 8, 4));
    }

    @Test
    public void recentPageWithSixteenEmojisUsesAllEightColumns() {
        // 原本的問題：16 個只佔左邊 4 欄
        int maxColumn = 0;
        for (int i = 0; i < 16; i++) {
            maxColumn = Math.max(maxColumn, EmojiGridPolicy.cell(i, 16, true, 8, 4)[1]);
        }
        assertEquals(7, maxColumn);
    }

    @Test
    public void recentPageColumnCountIsPageWidth() {
        assertEquals(8, EmojiGridPolicy.columns(16, true, 8, 4));
        assertEquals(8, EmojiGridPolicy.columns(3, true, 8, 4));
    }

    @Test
    public void recentPageOverflowScrollsSideways() {
        // 超過一頁（32 個）時改回由上往下，讓多出的往右捲動，不會被截掉
        assertEquals(10, EmojiGridPolicy.columns(40, true, 8, 4));
        assertArrayEquals(new int[]{1, 0}, EmojiGridPolicy.cell(1, 40, true, 8, 4));
        assertArrayEquals(new int[]{3, 9}, EmojiGridPolicy.cell(39, 40, true, 8, 4));
    }

    // 其他分類頁：維持原本「由上往下、再往右」

    @Test
    public void categoryPageKeepsTopToBottomOrder() {
        assertArrayEquals(new int[]{0, 0}, EmojiGridPolicy.cell(0, 20, false, 8, 4));
        assertArrayEquals(new int[]{1, 0}, EmojiGridPolicy.cell(1, 20, false, 8, 4));
        assertArrayEquals(new int[]{0, 1}, EmojiGridPolicy.cell(4, 20, false, 8, 4));
        assertEquals(5, EmojiGridPolicy.columns(20, false, 8, 4));
    }

    @Test
    public void emptyPageStillHasOneColumn() {
        assertEquals(1, EmojiGridPolicy.columns(0, false, 8, 4));
        assertEquals(8, EmojiGridPolicy.columns(0, true, 8, 4));
    }
}
