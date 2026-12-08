package org.limeime.global;

import org.limeime.clipboard.ClipboardHistory;
import org.limeime.keyboard.CustomKeyboardTheme;

/**
 * 自訂版：備份／還原額外包含的內容（剪貼簿、自訂主題）。
 * 還原時只接受清單裡的檔名，避免備份檔把檔案寫到其他位置。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class CustomBackupPolicy {
    /** 要備份的檔案（相對於 App 私有空間 filesDir）。 */
    public static final String[] FILES = {
            ClipboardHistory.FILE_NAME,
            CustomKeyboardTheme.BACKGROUND_IMAGE_PATH,
    };

    /** 存成整數的設定（還原時要用整數寫回，不能變成文字）。 */
    public static final String[] INT_PREF_KEYS = {
            CustomKeyboardTheme.PREF_BACKGROUND_COLOR,
            CustomKeyboardTheme.PREF_KEY_COLOR,
            CustomKeyboardTheme.PREF_TEXT_COLOR,
            CustomKeyboardTheme.PREF_KEY_ALPHA,
    };

    /** 存成長整數的設定。 */
    public static final String[] LONG_PREF_KEYS = {
            CustomKeyboardTheme.PREF_BACKGROUND_IMAGE_VERSION,
    };

    private CustomBackupPolicy() {}

    /** 檔案在備份 zip 裡的名稱，例如 "files/clipboard_history.json"。 */
    public static String zipEntryName(String filesDirRelative, String file) {
        return trimSlashes(filesDirRelative) + "/" + file;
    }

    /**
     * 備份檔裡的項目要還原到 filesDir 的哪個位置；不是清單裡的檔案就回傳 null（略過）。
     */
    public static String restoreTarget(String normalizedEntryName, String filesDirRelative) {
        if (normalizedEntryName == null) return null;
        for (String file : FILES) {
            if (normalizedEntryName.equals(zipEntryName(filesDirRelative, file))) return file;
        }
        return null;
    }

    private static String trimSlashes(String path) {
        String p = path == null ? "" : path;
        while (p.startsWith("/")) p = p.substring(1);
        while (p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return p;
    }
}
