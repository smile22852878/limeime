package org.limeime.correction;

import java.util.List;

/**
 * 自訂版：計算怎麼改字——從錯字刪到游標，再打上改好的內容。
 * 只有在游標前的文字跟紀錄完全一致時才改，避免改到使用者已經動過的地方。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class TextFix {
    /** 從游標往前刪幾個字元。 */
    public final int deleteCount;
    /** 刪掉後要打上的內容。 */
    public final String replacement;

    TextFix(int deleteCount, String replacement) {
        this.deleteCount = deleteCount;
        this.replacement = replacement;
    }

    public static TextFix compute(CharSequence textBeforeCursor, List<SelectionRecord> records,
                                  int index, String newWord) {
        if (textBeforeCursor == null || records == null || newWord == null) return null;
        if (index < 0 || index >= records.size()) return null;
        String expected = SelectionTracker.join(records, 0);
        if (expected.isEmpty() || !textBeforeCursor.toString().endsWith(expected)) return null;
        String oldTail = SelectionTracker.join(records, index);
        String newTail = newWord + SelectionTracker.join(records, index + 1);
        return new TextFix(oldTail.length(), newTail);
    }
}
