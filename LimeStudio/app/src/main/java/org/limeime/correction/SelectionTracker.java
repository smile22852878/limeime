package org.limeime.correction;

import java.util.ArrayList;
import java.util.List;

/**
 * 自訂版：記錄目前這一句的選字（最多 MAX_RECORDS 個）。
 * 遇到句尾標點後，下一次選字會從新的一句開始。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class SelectionTracker {
    public static final int MAX_RECORDS = 20;
    /** 同組候選字最多看幾個（候選字列一頁的量）。 */
    public static final int MAX_ALTERNATIVES = 9;
    private static final String SENTENCE_END = "，。！？；：、,.!?;:…\n";

    private final List<SelectionRecord> mRecords = new ArrayList<>();

    public synchronized void add(String word, List<String> candidates) {
        if (word == null || word.isEmpty()) return;
        if (!mRecords.isEmpty() && isSentenceEnd(mRecords.get(mRecords.size() - 1).word)) {
            mRecords.clear();
        }
        List<String> alternatives = new ArrayList<>();
        if (candidates != null) {
            for (String c : candidates) {
                if (c == null || c.isEmpty() || c.equals(word) || alternatives.contains(c)) continue;
                alternatives.add(c);
                if (alternatives.size() >= MAX_ALTERNATIVES) break;
            }
        }
        mRecords.add(new SelectionRecord(word, alternatives));
        while (mRecords.size() > MAX_RECORDS) mRecords.remove(0);
    }

    /** 改字後更新紀錄：原本的字變成候選之一。 */
    public synchronized void replace(int index, String newWord) {
        if (index < 0 || index >= mRecords.size()) return;
        SelectionRecord old = mRecords.get(index);
        List<String> alternatives = new ArrayList<>();
        alternatives.add(old.word);
        for (String a : old.alternatives) if (!a.equals(newWord)) alternatives.add(a);
        mRecords.set(index, new SelectionRecord(newWord, alternatives));
    }

    public synchronized void reset() {
        mRecords.clear();
    }

    public synchronized List<SelectionRecord> records() {
        return new ArrayList<>(mRecords);
    }

    /** 依紀錄，游標前面應該是這些字。 */
    public synchronized String expectedText() {
        return join(mRecords, 0);
    }

    public static boolean isSentenceEnd(String word) {
        return word != null && !word.isEmpty()
                && SENTENCE_END.indexOf(word.charAt(word.length() - 1)) >= 0;
    }

    static String join(List<SelectionRecord> records, int from) {
        StringBuilder sb = new StringBuilder();
        for (int i = Math.max(0, from); i < records.size(); i++) sb.append(records.get(i).word);
        return sb.toString();
    }
}
