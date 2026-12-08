package org.limeime.correction;

import java.util.List;
import java.util.Set;

/**
 * 自訂版：打完一句後，檢查有沒有「選錯字」。
 * 對每個有其他候選字的單字，比較「前一字＋這字」「這字＋後一字」的常用分數，
 * 若同組候選字裡有明顯更常用的，就建議修改。一次只回傳改善最多的一個。
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class SelectionChecker {
    /** 候選字分數至少要這麼高，才算有證據。 */
    static final int MIN_SCORE = 3;
    /** 候選字分數要是原本的幾倍，才算「明顯」比較好。 */
    static final int RATIO = 3;

    /** 兩個字（或詞）連在一起的常用分數；查不到回傳 0。 */
    public interface PairScorer {
        int score(String prev, String next);
    }

    public static final class Suggestion {
        public final int index;
        public final String from;
        public final String to;

        Suggestion(int index, String from, String to) {
            this.index = index;
            this.from = from;
            this.to = to;
        }
    }

    private SelectionChecker() {}

    /** 使用者按「✕」後，同樣的建議不再出現。 */
    public static String dismissKey(String from, String to) {
        return from + "→" + to;
    }

    public static Suggestion check(List<SelectionRecord> records, PairScorer scorer, Set<String> dismissed) {
        if (records == null || scorer == null) return null;
        Suggestion best = null;
        int bestGain = 0;
        for (int i = 0; i < records.size(); i++) {
            SelectionRecord rec = records.get(i);
            if (rec.alternatives.isEmpty() || rec.word.length() != 1) continue;
            String prev = i > 0 ? lastChar(records.get(i - 1).word) : null;
            String next = i < records.size() - 1 ? firstChar(records.get(i + 1).word) : null;
            if (prev == null && next == null) continue;

            int chosen = contextScore(scorer, prev, rec.word, next);
            for (String alt : rec.alternatives) {
                if (alt.length() != 1) continue;
                if (dismissed != null && dismissed.contains(dismissKey(rec.word, alt))) continue;
                int score = contextScore(scorer, prev, alt, next);
                if (score < MIN_SCORE || score < RATIO * chosen) continue;
                int gain = score - chosen;
                if (gain > bestGain) {
                    bestGain = gain;
                    best = new Suggestion(i, rec.word, alt);
                }
            }
        }
        return best;
    }

    private static int contextScore(PairScorer scorer, String prev, String word, String next) {
        int score = 0;
        if (prev != null) score += Math.max(0, scorer.score(prev, word));
        if (next != null) score += Math.max(0, scorer.score(word, next));
        return score;
    }

    private static String lastChar(String s) {
        if (s == null || s.isEmpty()) return null;
        int start = s.offsetByCodePoints(s.length(), -1);
        return s.substring(start);
    }

    private static String firstChar(String s) {
        if (s == null || s.isEmpty()) return null;
        return s.substring(0, s.offsetByCodePoints(0, 1));
    }
}
