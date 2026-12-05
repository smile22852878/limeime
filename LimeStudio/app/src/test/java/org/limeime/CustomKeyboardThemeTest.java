package org.limeime;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.limeime.keyboard.CustomKeyboardTheme;

public class CustomKeyboardThemeTest {

    private static CustomKeyboardTheme theme(int bg, int key, int text, int alpha) {
        return new CustomKeyboardTheme(bg, key, text, alpha, 0L);
    }

    @Test
    public void themeIndexIsAfterExistingSeven() {
        assertEquals(7, CustomKeyboardTheme.THEME_INDEX);
    }

    @Test
    public void keyOpacityIsAppliedToKeyColor() {
        assertEquals(0xFFFFFFFF, theme(0xFF000000, 0xFFFFFFFF, 0xFF000000, 100).keyFillColor());
        assertEquals(0x00FFFFFF, theme(0xFF000000, 0xFFFFFFFF, 0xFF000000, 0).keyFillColor());
        // 50% → 0x80 (rounded)
        assertEquals(0x80123456, theme(0xFF000000, 0xFF123456, 0xFF000000, 50).keyFillColor());
    }

    @Test
    public void keyOpacityIsClamped() {
        assertEquals(100, theme(0, 0, 0, 150).keyAlphaPercent);
        assertEquals(0, theme(0, 0, 0, -5).keyAlphaPercent);
    }

    @Test
    public void pressedColorDiffersFromNormal() {
        CustomKeyboardTheme light = theme(0xFFEEEEEE, 0xFFFFFFFF, 0xFF000000, 100);
        CustomKeyboardTheme dark = theme(0xFF111111, 0xFF333333, 0xFFFFFFFF, 100);
        assertNotEquals(light.keyFillColor(), light.pressedKeyFillColor());
        assertNotEquals(dark.keyFillColor(), dark.pressedKeyFillColor());
        // 按下時至少要看得出來：不透明
        assertEquals(0xFF, light.pressedKeyFillColor() >>> 24);
    }

    @Test
    public void darkBaseIsChosenWhenTextIsLight() {
        assertTrue(theme(0xFF000000, 0xFF333333, 0xFFFFFFFF, 100).usesDarkBase());
        assertFalse(theme(0xFFFFFFFF, 0xFFFFFFFF, 0xFF000000, 100).usesDarkBase());
    }

    @Test
    public void parseColorAcceptsRgbAndArgb() {
        assertEquals(0xFFFF8800, CustomKeyboardTheme.parseColor("#FF8800", 0));
        assertEquals(0x80FF8800, CustomKeyboardTheme.parseColor("#80FF8800", 0));
        assertEquals(0xFFFF8800, CustomKeyboardTheme.parseColor("ff8800", 0));
        assertEquals(0xFFFF8800, CustomKeyboardTheme.parseColor("  #ff8800 ", 0));
    }

    @Test
    public void parseColorFallsBackOnBadInput() {
        assertEquals(7, CustomKeyboardTheme.parseColor(null, 7));
        assertEquals(7, CustomKeyboardTheme.parseColor("", 7));
        assertEquals(7, CustomKeyboardTheme.parseColor("#12345", 7));
        assertEquals(7, CustomKeyboardTheme.parseColor("#GG0000", 7));
    }

    @Test
    public void isValidColorChecksFormatOnly() {
        assertTrue(CustomKeyboardTheme.isValidColor("#FF8800"));
        assertTrue(CustomKeyboardTheme.isValidColor("#00000000"));
        assertTrue(CustomKeyboardTheme.isValidColor("000000"));
        assertFalse(CustomKeyboardTheme.isValidColor("#12345"));
        assertFalse(CustomKeyboardTheme.isValidColor("#GG0000"));
        assertFalse(CustomKeyboardTheme.isValidColor(null));
    }

    @Test
    public void toHexRoundTrips() {
        assertEquals("#FF8800", CustomKeyboardTheme.toHex(0xFFFF8800));
        assertEquals("#80FF8800", CustomKeyboardTheme.toHex(0x80FF8800));
    }

    @Test
    public void centerCropKeepsAspectRatio() {
        // 寬圖放進較窄的區域：裁左右
        assertArrayEquals(new int[]{250, 0, 750, 500},
                CustomKeyboardTheme.centerCropSource(1000, 500, 100, 100));
        // 高圖放進較寬的區域：裁上下
        assertArrayEquals(new int[]{0, 375, 1000, 625},
                CustomKeyboardTheme.centerCropSource(1000, 1000, 400, 100));
        // 比例相同：不裁
        assertArrayEquals(new int[]{0, 0, 800, 400},
                CustomKeyboardTheme.centerCropSource(800, 400, 400, 200));
    }

    @Test
    public void centerCropHandlesZeroSizes() {
        assertArrayEquals(new int[]{0, 0, 0, 0},
                CustomKeyboardTheme.centerCropSource(0, 0, 100, 100));
        assertArrayEquals(new int[]{0, 0, 100, 100},
                CustomKeyboardTheme.centerCropSource(100, 100, 0, 0));
    }

    @Test
    public void sampleSizeShrinksLargeImages() {
        assertEquals(1, CustomKeyboardTheme.sampleSize(1000, 800, 1600));
        assertEquals(2, CustomKeyboardTheme.sampleSize(4000, 3000, 2000));
        assertEquals(4, CustomKeyboardTheme.sampleSize(8000, 6000, 1600));
        assertEquals(1, CustomKeyboardTheme.sampleSize(0, 0, 1600));
    }

    @Test
    public void signatureChangesWhenAnySettingChanges() {
        CustomKeyboardTheme base = new CustomKeyboardTheme(1, 2, 3, 50, 10L);
        assertEquals(base.signature(), new CustomKeyboardTheme(1, 2, 3, 50, 10L).signature());
        assertNotEquals(base.signature(), new CustomKeyboardTheme(9, 2, 3, 50, 10L).signature());
        assertNotEquals(base.signature(), new CustomKeyboardTheme(1, 9, 3, 50, 10L).signature());
        assertNotEquals(base.signature(), new CustomKeyboardTheme(1, 2, 9, 50, 10L).signature());
        assertNotEquals(base.signature(), new CustomKeyboardTheme(1, 2, 3, 51, 10L).signature());
        assertNotEquals(base.signature(), new CustomKeyboardTheme(1, 2, 3, 50, 11L).signature());
    }

    @Test
    public void hasBackgroundImageOnlyWhenVersionSet() {
        assertFalse(new CustomKeyboardTheme(1, 2, 3, 50, 0L).hasBackgroundImage());
        assertTrue(new CustomKeyboardTheme(1, 2, 3, 50, 5L).hasBackgroundImage());
    }
}
