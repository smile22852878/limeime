package org.limeime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.limeime.global.CustomBackupPolicy;

import java.util.Arrays;
import java.util.List;

public class CustomBackupPolicyTest {

    @Test
    public void backsUpClipboardAndThemeImage() {
        List<String> files = Arrays.asList(CustomBackupPolicy.FILES);
        assertTrue(files.contains("clipboard_history.json"));
        assertTrue(files.contains("custom_theme/background.jpg"));
        assertEquals(2, files.size());
    }

    @Test
    public void zipEntryIsUnderFilesFolder() {
        assertEquals("files/clipboard_history.json",
                CustomBackupPolicy.zipEntryName("files", "clipboard_history.json"));
        assertEquals("files/custom_theme/background.jpg",
                CustomBackupPolicy.zipEntryName("/files/", "custom_theme/background.jpg"));
    }

    @Test
    public void restoreAcceptsOnlyKnownFiles() {
        assertEquals("clipboard_history.json",
                CustomBackupPolicy.restoreTarget("files/clipboard_history.json", "files"));
        assertEquals("custom_theme/background.jpg",
                CustomBackupPolicy.restoreTarget("files/custom_theme/background.jpg", "files"));
        assertNull(CustomBackupPolicy.restoreTarget("files/other.txt", "files"));
        assertNull(CustomBackupPolicy.restoreTarget("clipboard_history.json", "files"));
        assertNull(CustomBackupPolicy.restoreTarget(null, "files"));
    }

    @Test
    public void restoreRejectsPathTricks() {
        // 不能用 ../ 或其他資料夾寫到別的地方
        assertNull(CustomBackupPolicy.restoreTarget("files/../shared_prefs/x.xml", "files"));
        assertNull(CustomBackupPolicy.restoreTarget("../files/clipboard_history.json", "files"));
        assertNull(CustomBackupPolicy.restoreTarget("files/custom_theme/../../x", "files"));
    }

    @Test
    public void themeColorsAreRestoredAsIntegersNotText() {
        // 自訂主題的顏色存成整數；若還原成文字，讀取時會當機
        List<String> ints = Arrays.asList(CustomBackupPolicy.INT_PREF_KEYS);
        assertTrue(ints.contains("custom_theme_bg_color"));
        assertTrue(ints.contains("custom_theme_key_color"));
        assertTrue(ints.contains("custom_theme_text_color"));
        assertTrue(ints.contains("custom_theme_key_alpha"));
        assertEquals(Arrays.asList("custom_theme_bg_image_version"),
                Arrays.asList(CustomBackupPolicy.LONG_PREF_KEYS));
    }
}
