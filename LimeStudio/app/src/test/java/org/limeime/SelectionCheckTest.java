package org.limeime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.limeime.correction.SelectionChecker;
import org.limeime.correction.SelectionRecord;
import org.limeime.correction.SelectionTracker;
import org.limeime.correction.TextFix;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 打完一句後檢查「是不是選錯字」。 */
public class SelectionCheckTest {

    /** 假的關聯詞分數表：兩個字常一起出現的程度。 */
    private static SelectionChecker.PairScorer scores(Object... pairsAndScores) {
        final Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < pairsAndScores.length; i += 2) {
            map.put((String) pairsAndScores[i], (Integer) pairsAndScores[i + 1]);
        }
        return (prev, next) -> {
            Integer s = map.get(prev + next);
            return s == null ? 0 : s;
        };
    }

    private static SelectionRecord rec(String word, String... alternatives) {
        return new SelectionRecord(word, Arrays.asList(alternatives));
    }

    private static final Set<String> NONE = Collections.emptySet();

    // ---- 使用者的例子：想打「哈」卻選成「貫」 ----

    @Test
    public void suggestsHaWhenGuanWasPickedInsideHaha() {
        List<SelectionRecord> sentence = Arrays.asList(
                rec("哈", "貫"), rec("貫", "哈"), rec("哈", "貫"));
        SelectionChecker.Suggestion s = SelectionChecker.check(
                sentence, scores("哈哈", 50), NONE);
        assertNotNull(s);
        assertEquals(1, s.index);
        assertEquals("貫", s.from);
        assertEquals("哈", s.to);
    }

    @Test
    public void noSuggestionWhenChoiceAlreadyFits() {
        List<SelectionRecord> sentence = Arrays.asList(rec("哈", "貫"), rec("哈", "貫"));
        assertNull(SelectionChecker.check(sentence, scores("哈哈", 50), NONE));
    }

    // ---- 要「明顯」比較好才提醒，避免一直跳出來 ----

    @Test
    public void noSuggestionWhenAlternativeIsOnlySlightlyBetter() {
        List<SelectionRecord> sentence = Arrays.asList(rec("我"), rec("在", "再"));
        // 「我在」10、「我再」20：只好一點點，不提醒
        assertNull(SelectionChecker.check(sentence, scores("我在", 10, "我再", 20), NONE));
    }

    @Test
    public void suggestsWhenAlternativeIsClearlyBetter() {
        List<SelectionRecord> sentence = Arrays.asList(rec("我"), rec("在", "再"));
        SelectionChecker.Suggestion s = SelectionChecker.check(
                sentence, scores("我在", 5, "我再", 40), NONE);
        assertNotNull(s);
        assertEquals("再", s.to);
    }

    @Test
    public void ignoresTinyEvidence() {
        // 分數太低（只出現 1 次）不夠當證據
        List<SelectionRecord> sentence = Arrays.asList(rec("我"), rec("在", "再"));
        assertNull(SelectionChecker.check(sentence, scores("我再", 1), NONE));
    }

    @Test
    public void picksTheBiggestImprovementWhenSeveralAreWrong() {
        // 「貫哈天汽」：第 0 個應是「哈」（哈哈 20），第 3 個應是「氣」（天氣 60）
        // 一次只提醒一個，先提醒改善最多的「汽→氣」
        List<SelectionRecord> sentence = Arrays.asList(
                rec("貫", "哈"), rec("哈"), rec("天"), rec("汽", "氣"));
        SelectionChecker.Suggestion s = SelectionChecker.check(sentence,
                scores("哈哈", 20, "天氣", 60), NONE);
        assertNotNull(s);
        assertEquals(3, s.index);
        assertEquals("氣", s.to);
    }

    @Test
    public void dismissedSuggestionIsNotShownAgain() {
        List<SelectionRecord> sentence = Arrays.asList(rec("哈"), rec("貫", "哈"));
        Set<String> dismissed = new HashSet<>(Collections.singletonList(
                SelectionChecker.dismissKey("貫", "哈")));
        assertNull(SelectionChecker.check(sentence, scores("哈哈", 50), dismissed));
    }

    @Test
    public void wordsWithoutAlternativesAreOnlyContext() {
        // 片語或標點沒有其他候選字，只當前後文，不會被建議修改
        List<SelectionRecord> sentence = Arrays.asList(rec("哈"), rec("！"));
        assertNull(SelectionChecker.check(sentence, scores("哈！", 0), NONE));
    }

    @Test
    public void singleCharacterWithNoNeighboursIsNotChecked() {
        assertNull(SelectionChecker.check(
                Collections.singletonList(rec("貫", "哈")), scores("哈哈", 50), NONE));
    }

    // ---- 記錄最近一句 ----

    @Test
    public void trackerKeepsCurrentSentenceOnly() {
        SelectionTracker t = new SelectionTracker();
        t.add("今", Collections.<String>emptyList());
        t.add("天", Collections.<String>emptyList());
        t.add("。", Collections.<String>emptyList());
        t.add("哈", Collections.<String>emptyList());
        assertEquals("哈", t.expectedText());
    }

    @Test
    public void trackerKeepsAtMostTwentyRecords() {
        SelectionTracker t = new SelectionTracker();
        for (int i = 0; i < 25; i++) t.add("字", Collections.<String>emptyList());
        assertEquals(SelectionTracker.MAX_RECORDS, t.records().size());
    }

    @Test
    public void trackerAlternativesExcludeTheChosenWordAndDuplicates() {
        SelectionTracker t = new SelectionTracker();
        t.add("貫", Arrays.asList("貫", "哈", "哈", "", "嗨"));
        assertEquals(Arrays.asList("哈", "嗨"), t.records().get(0).alternatives);
    }

    @Test
    public void sentenceEndDetection() {
        assertTrue(SelectionTracker.isSentenceEnd("。"));
        assertTrue(SelectionTracker.isSentenceEnd("？"));
        assertTrue(SelectionTracker.isSentenceEnd("!"));
        assertTrue(SelectionTracker.isSentenceEnd("，"));
        assertFalse(SelectionTracker.isSentenceEnd("哈"));
    }

    // ---- 實際改字：只在畫面上的字跟記錄一致時才改 ----

    @Test
    public void fixReplacesFromWrongCharacterToCursor() {
        List<SelectionRecord> sentence = Arrays.asList(rec("哈"), rec("貫", "哈"), rec("哈"));
        TextFix fix = TextFix.compute("朋友說：哈貫哈", sentence, 1, "哈");
        assertNotNull(fix);
        assertEquals(2, fix.deleteCount);        // 刪掉「貫哈」
        assertEquals("哈哈", fix.replacement);    // 改打「哈哈」
    }

    @Test
    public void fixRefusesWhenTextNoLongerMatches() {
        // 使用者已經自己改過或移動游標：不能亂改
        List<SelectionRecord> sentence = Arrays.asList(rec("哈"), rec("貫", "哈"), rec("哈"));
        assertNull(TextFix.compute("哈貫哈了", sentence, 1, "哈"));
        assertNull(TextFix.compute(null, sentence, 1, "哈"));
        assertNull(TextFix.compute("哈貫哈", sentence, 5, "哈"));
    }
}
