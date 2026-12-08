package org.limeime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.limeime.clipboard.ClipboardHistory;
import org.limeime.clipboard.ClipboardHistory.Item;

import java.util.List;

public class ClipboardHistoryTest {

    private static String texts(List<Item> items) {
        StringBuilder sb = new StringBuilder();
        for (Item item : items) {
            if (sb.length() > 0) sb.append(",");
            sb.append(item.text).append(item.pinned ? "*" : "");
        }
        return sb.toString();
    }

    @Test
    public void newestCopyIsFirst() {
        ClipboardHistory h = new ClipboardHistory();
        h.add("a", 1);
        h.add("b", 2);
        h.add("c", 3);
        assertEquals("c,b,a", texts(h.items()));
    }

    @Test
    public void copyingSameTextAgainMovesItToTopWithoutDuplicate() {
        ClipboardHistory h = new ClipboardHistory();
        h.add("a", 1);
        h.add("b", 2);
        h.add("a", 3);
        assertEquals("a,b", texts(h.items()));
    }

    @Test
    public void blankTextIsIgnored() {
        ClipboardHistory h = new ClipboardHistory();
        assertFalse(h.add(null, 1));
        assertFalse(h.add("", 1));
        assertFalse(h.add("   \n ", 1));
        assertEquals(0, h.items().size());
    }

    @Test
    public void keepsAtMostFiftyUnpinnedDroppingOldest() {
        ClipboardHistory h = new ClipboardHistory();
        for (int i = 1; i <= 55; i++) h.add("t" + i, i);
        List<Item> items = h.items();
        assertEquals(50, items.size());
        assertEquals("t55", items.get(0).text);
        assertEquals("t6", items.get(49).text);
    }

    @Test
    public void pinnedItemsStayOnTopAndAreNotCountedOrDropped() {
        ClipboardHistory h = new ClipboardHistory();
        h.add("keep", 0);
        h.setPinned("keep", true);
        for (int i = 1; i <= 60; i++) h.add("t" + i, i);
        List<Item> items = h.items();
        assertEquals(51, items.size());
        assertEquals("keep*", texts(items.subList(0, 1)));
        assertEquals("t60", items.get(1).text);
    }

    @Test
    public void copyingPinnedTextKeepsItPinned() {
        ClipboardHistory h = new ClipboardHistory();
        h.add("a", 1);
        h.setPinned("a", true);
        h.add("b", 2);
        h.add("a", 3);
        assertEquals("a*,b", texts(h.items()));
    }

    @Test
    public void unpinMovesBackAmongNormalItemsByTime() {
        ClipboardHistory h = new ClipboardHistory();
        h.add("a", 1);
        h.add("b", 2);
        h.setPinned("a", true);
        assertEquals("a*,b", texts(h.items()));
        h.setPinned("a", false);
        assertEquals("b,a", texts(h.items()));
    }

    @Test
    public void removeDeletesOneItem() {
        ClipboardHistory h = new ClipboardHistory();
        h.add("a", 1);
        h.add("b", 2);
        assertTrue(h.remove("a"));
        assertFalse(h.remove("zzz"));
        assertEquals("b", texts(h.items()));
    }

    @Test
    public void clearRemovesOnlyUnpinned() {
        ClipboardHistory h = new ClipboardHistory();
        h.add("a", 1);
        h.add("b", 2);
        h.setPinned("a", true);
        h.clearUnpinned();
        assertEquals("a*", texts(h.items()));
    }

    @Test
    public void restoreFromSavedItemsKeepsOrderRules() {
        ClipboardHistory h = new ClipboardHistory();
        h.restore(new Item("old", false, 1));
        h.restore(new Item("pin", true, 2));
        h.restore(new Item("new", false, 3));
        assertEquals("pin*,new,old", texts(h.items()));
    }

    @Test
    public void filterByCategoryKeepsOrder() {
        ClipboardHistory h = new ClipboardHistory();
        h.add("https://a.com", 1);
        h.add("0912345678", 2);
        h.add("妙妙生日快樂", 3);
        h.add("me@x.com", 4);
        h.add("www.b.tw", 5);
        assertEquals("www.b.tw,me@x.com,妙妙生日快樂,0912345678,https://a.com",
                texts(ClipboardHistory.filter(h.items(), ClipboardHistory.ALL)));
        assertEquals("www.b.tw,https://a.com",
                texts(ClipboardHistory.filter(h.items(), org.limeime.clipboard.ClipboardClassifier.URL)));
        assertEquals("0912345678",
                texts(ClipboardHistory.filter(h.items(), org.limeime.clipboard.ClipboardClassifier.PHONE)));
        assertEquals("me@x.com",
                texts(ClipboardHistory.filter(h.items(), org.limeime.clipboard.ClipboardClassifier.EMAIL)));
    }

    @Test
    public void clearAllRemovesPinnedToo() {
        // 從備份還原時，先清空再讀入備份內容
        ClipboardHistory h = new ClipboardHistory();
        h.add("a", 1);
        h.setPinned("a", true);
        h.add("b", 2);
        h.clearAll();
        assertEquals(0, h.items().size());
    }
}
