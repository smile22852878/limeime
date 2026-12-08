package org.limeime.correction;

import java.util.Collections;
import java.util.List;

/** 自訂版：選字檢查用，一次選字的紀錄：選了哪個字，當時同組還有哪些候選字。 */
public final class SelectionRecord {
    public final String word;
    /** 同一組候選字裡的其他字（不含選中的字）；片語或標點為空。 */
    public final List<String> alternatives;

    public SelectionRecord(String word, List<String> alternatives) {
        this.word = word;
        this.alternatives = alternatives == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(alternatives);
    }
}
