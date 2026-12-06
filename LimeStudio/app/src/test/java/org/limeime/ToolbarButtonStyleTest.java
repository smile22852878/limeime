package org.limeime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;
import org.limeime.candidate.ToolbarButtonStyle;

public class ToolbarButtonStyleTest {

    @Test
    public void lightBarGetsSlightlyDarkerCircle() {
        // 白底黑字：圓形底是淺灰
        int circle = ToolbarButtonStyle.circleColor(0xFFFFFFFF, 0xFF000000);
        assertEquals(0xFFE0E0E0, circle);
    }

    @Test
    public void darkBarGetsSlightlyLighterCircle() {
        // 黑底白字：圓形底是深灰
        int circle = ToolbarButtonStyle.circleColor(0xFF000000, 0xFFFFFFFF);
        assertEquals(0xFF1F1F1F, circle);
    }

    @Test
    public void circleIsOpaqueAndDiffersFromBackground() {
        int bg = 0x80FFEEDD;   // 半透明背景也要得到不透明的圓
        int circle = ToolbarButtonStyle.circleColor(bg, 0xFF202124);
        assertEquals(0xFF, circle >>> 24);
        assertNotEquals(bg | 0xFF000000, circle);
    }

    @Test
    public void circleDiameterLeavesMargin() {
        // 圓的直徑 = 較短邊 - 上下留白，不小於 0
        assertEquals(36, ToolbarButtonStyle.circleDiameter(60, 44, 4));
        assertEquals(0, ToolbarButtonStyle.circleDiameter(4, 4, 4));
    }

    @Test
    public void selectedButtonInvertsColors() {
        // 選中：圓形底用圖示顏色，圖示改用背景顏色（同三星「目前所在頁」）
        assertEquals(0xFF202124, ToolbarButtonStyle.selectedCircleColor(0xFFFFFFFF, 0xFF202124));
        assertEquals(0xFFFFFFFF, ToolbarButtonStyle.selectedIconColor(0xFFFFFFFF, 0xFF202124));
        // 背景半透明時，選中的圖示顏色仍要不透明
        assertEquals(0xFF, ToolbarButtonStyle.selectedIconColor(0x40E9EAEC, 0xFF202124) >>> 24);
    }
}
