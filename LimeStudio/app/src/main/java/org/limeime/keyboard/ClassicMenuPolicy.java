package org.limeime.keyboard;

/**
 * 自訂版：舊版樣式 LIME 選單的項目與「分離鍵盤」切換規則。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class ClassicMenuPolicy {
    // 數值與 LIMEService 的 ACTION_* 相同，方便對照。
    public static final int ITEM_SETTINGS = 0;
    public static final int ITEM_REVERSE_LOOKUP = 1;
    public static final int ITEM_HAN_CONVERT = 2;
    public static final int ITEM_LIME_IM_PICKER = 3;
    public static final int ITEM_SYSTEM_IM_PICKER = 4;
    public static final int ITEM_SPLIT_KEYBOARD = 5;
    public static final int ITEM_VOICE_INPUT = 6;

    // 平板分離鍵盤三段狀態（與 split_keyboard 設定值相同）
    private static final int TABLET_SPLIT_OFF = 0;
    private static final int TABLET_SPLIT_ON = 1;
    private static final int TABLET_SPLIT_LANDSCAPE_ONLY = 2;

    private ClassicMenuPolicy() {}

    /** 舊版選單項目順序。 */
    public static int[] items(boolean hasSplitOption) {
        if (hasSplitOption) {
            return new int[]{ITEM_SETTINGS, ITEM_REVERSE_LOOKUP, ITEM_HAN_CONVERT, ITEM_LIME_IM_PICKER,
                    ITEM_SYSTEM_IM_PICKER, ITEM_SPLIT_KEYBOARD, ITEM_VOICE_INPUT};
        }
        return new int[]{ITEM_SETTINGS, ITEM_REVERSE_LOOKUP, ITEM_HAN_CONVERT, ITEM_LIME_IM_PICKER,
                ITEM_SYSTEM_IM_PICKER, ITEM_VOICE_INPUT};
    }

    /** 數字鍵盤不會分離，所以不顯示「分離鍵盤」。 */
    public static boolean hasSplitOption(boolean isNumpadKeyboard) {
        return !isNumpadKeyboard;
    }

    /** 目前是否為分離狀態；true 時選單顯示「合併鍵盤」。 */
    public static boolean splitActive(boolean isTablet, boolean isLandscape,
                                      int phonePortraitMode, boolean phoneLandscapeSplit,
                                      int tabletSplitMode) {
        if (isTablet) {
            return PhoneKeyboardModePolicy.tabletSplitActive(isLandscape, true, tabletSplitMode);
        }
        return PhoneKeyboardModePolicy.phoneSplitActive(isLandscape, true,
                phonePortraitMode, phoneLandscapeSplit);
    }

    /** 手機直向：標準 ↔ 分離；單手模式按下後變成分離。 */
    public static int nextPortraitMode(int currentMode) {
        return currentMode == PhoneKeyboardModePolicy.PORTRAIT_SPLIT
                ? PhoneKeyboardModePolicy.PORTRAIT_STANDARD
                : PhoneKeyboardModePolicy.PORTRAIT_SPLIT;
    }

    /** 平板：沿用舊版三段切換邏輯。 */
    public static int nextTabletSplit(int currentMode, boolean isLandscape) {
        if (currentMode == TABLET_SPLIT_OFF) {
            return isLandscape ? TABLET_SPLIT_LANDSCAPE_ONLY : TABLET_SPLIT_ON;
        }
        if (currentMode == TABLET_SPLIT_ON) {
            return isLandscape ? TABLET_SPLIT_OFF : TABLET_SPLIT_LANDSCAPE_ONLY;
        }
        return isLandscape ? TABLET_SPLIT_OFF : TABLET_SPLIT_ON;
    }
}
