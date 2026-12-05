package org.limeime.keyboard;

/**
 * 自訂版：決定長按某顆鍵要開哪個畫面。
 * <ul>
 *   <li>鍵盤圖示長按 → Android 系統輸入法選擇</li>
 *   <li>空白鍵長按 → LIME 選單（舊版樣式）</li>
 * </ul>
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class KeyboardLongPressPolicy {
    /** 與 LIMEKeyboardView.KEYCODE_OPTIONS 相同：鍵盤圖示鍵長按。 */
    public static final int KEY_DONE_LONGPRESS = -100;
    /** 與 LIMEKeyboardView.KEYCODE_SPACE_LONGPRESS 相同：空白鍵長按。 */
    public static final int KEY_SPACE_LONGPRESS = -102;

    public static final int ACTION_NONE = 0;
    public static final int ACTION_SYSTEM_IME_PICKER = 1;
    public static final int ACTION_LIME_MENU = 2;

    private KeyboardLongPressPolicy() {}

    public static int actionFor(int primaryCode) {
        if (primaryCode == KEY_DONE_LONGPRESS) return ACTION_SYSTEM_IME_PICKER;
        if (primaryCode == KEY_SPACE_LONGPRESS) return ACTION_LIME_MENU;
        return ACTION_NONE;
    }
}
