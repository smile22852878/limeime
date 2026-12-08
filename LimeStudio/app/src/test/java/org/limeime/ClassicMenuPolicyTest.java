package org.limeime;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.limeime.keyboard.ClassicMenuPolicy;
import org.limeime.keyboard.PhoneKeyboardModePolicy;

public class ClassicMenuPolicyTest {

    @Test
    public void itemsMatchOldMenuOrder() {
        assertArrayEquals(new int[]{
                ClassicMenuPolicy.ITEM_SETTINGS,
                ClassicMenuPolicy.ITEM_REVERSE_LOOKUP,
                ClassicMenuPolicy.ITEM_HAN_CONVERT,
                ClassicMenuPolicy.ITEM_LIME_IM_PICKER,
                ClassicMenuPolicy.ITEM_SYSTEM_IM_PICKER,
                ClassicMenuPolicy.ITEM_SPLIT_KEYBOARD,
                ClassicMenuPolicy.ITEM_VOICE_INPUT,
        }, ClassicMenuPolicy.items(true));
    }

    @Test
    public void splitItemHiddenWhenNotAvailable() {
        assertArrayEquals(new int[]{
                ClassicMenuPolicy.ITEM_SETTINGS,
                ClassicMenuPolicy.ITEM_REVERSE_LOOKUP,
                ClassicMenuPolicy.ITEM_HAN_CONVERT,
                ClassicMenuPolicy.ITEM_LIME_IM_PICKER,
                ClassicMenuPolicy.ITEM_SYSTEM_IM_PICKER,
                ClassicMenuPolicy.ITEM_VOICE_INPUT,
        }, ClassicMenuPolicy.items(false));
    }

    @Test
    public void reverseLookupComesRightAfterSettings() {
        // 舊版選單的順序：喜好設定、字根反查、簡繁轉換…（無蝦米查拆碼常用）
        assertEquals(ClassicMenuPolicy.ITEM_REVERSE_LOOKUP, ClassicMenuPolicy.items(true)[1]);
        assertEquals(ClassicMenuPolicy.ITEM_REVERSE_LOOKUP, ClassicMenuPolicy.items(false)[1]);
    }

    @Test
    public void numpadKeyboardHasNoSplitOption() {
        assertFalse(ClassicMenuPolicy.hasSplitOption(true));
        assertTrue(ClassicMenuPolicy.hasSplitOption(false));
    }

    @Test
    public void phonePortraitTogglesBetweenStandardAndSplit() {
        assertEquals(PhoneKeyboardModePolicy.PORTRAIT_SPLIT,
                ClassicMenuPolicy.nextPortraitMode(PhoneKeyboardModePolicy.PORTRAIT_STANDARD));
        assertEquals(PhoneKeyboardModePolicy.PORTRAIT_STANDARD,
                ClassicMenuPolicy.nextPortraitMode(PhoneKeyboardModePolicy.PORTRAIT_SPLIT));
    }

    @Test
    public void phonePortraitOneHandBecomesSplit() {
        assertEquals(PhoneKeyboardModePolicy.PORTRAIT_SPLIT,
                ClassicMenuPolicy.nextPortraitMode(PhoneKeyboardModePolicy.PORTRAIT_ONE_HAND_LEFT));
        assertEquals(PhoneKeyboardModePolicy.PORTRAIT_SPLIT,
                ClassicMenuPolicy.nextPortraitMode(PhoneKeyboardModePolicy.PORTRAIT_ONE_HAND_RIGHT));
    }

    @Test
    public void tabletSplitFollowsOldThreeStateLogic() {
        // 0=關閉 1=開啟 2=僅橫向
        assertEquals(1, ClassicMenuPolicy.nextTabletSplit(0, false));
        assertEquals(2, ClassicMenuPolicy.nextTabletSplit(0, true));
        assertEquals(2, ClassicMenuPolicy.nextTabletSplit(1, false));
        assertEquals(0, ClassicMenuPolicy.nextTabletSplit(1, true));
        assertEquals(1, ClassicMenuPolicy.nextTabletSplit(2, false));
        assertEquals(0, ClassicMenuPolicy.nextTabletSplit(2, true));
    }

    @Test
    public void splitActiveDecidesSplitOrMergeLabel() {
        // phone portrait
        assertTrue(ClassicMenuPolicy.splitActive(false, false,
                PhoneKeyboardModePolicy.PORTRAIT_SPLIT, false, 0));
        assertFalse(ClassicMenuPolicy.splitActive(false, false,
                PhoneKeyboardModePolicy.PORTRAIT_STANDARD, true, 0));
        // phone landscape
        assertTrue(ClassicMenuPolicy.splitActive(false, true,
                PhoneKeyboardModePolicy.PORTRAIT_STANDARD, true, 0));
        assertFalse(ClassicMenuPolicy.splitActive(false, true,
                PhoneKeyboardModePolicy.PORTRAIT_SPLIT, false, 0));
        // tablet
        assertTrue(ClassicMenuPolicy.splitActive(true, false, 0, false, 1));
        assertFalse(ClassicMenuPolicy.splitActive(true, false, 0, false, 2));
        assertTrue(ClassicMenuPolicy.splitActive(true, true, 0, false, 2));
    }
}
