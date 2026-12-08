package org.limeime.clipboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 自訂版：剪貼簿紀錄（只在記憶體中，存檔由 ClipboardStore 處理）。
 * <ul>
 *   <li>最新複製的排最前面；同樣的文字再複製一次會移到最前面，不重複。</li>
 *   <li>釘選的排在最上面，不會被自動刪除，也不算在 50 筆上限內。</li>
 *   <li>未釘選的最多 MAX_UNPINNED 筆，超過就刪最舊的。</li>
 * </ul>
 * 純 Java，不依賴 Android，可直接做單元測試。
 */
public final class ClipboardHistory {
    public static final int MAX_UNPINNED = 50;
    /** 存檔名稱（App 私有空間 filesDir 內），備份還原也用這個名稱。 */
    public static final String FILE_NAME = "clipboard_history.json";
    /** filter() 用：不篩選。 */
    public static final int ALL = -1;

    public static final class Item {
        public final String text;
        public final boolean pinned;
        /** 最後一次複製的時間（毫秒）。 */
        public final long time;

        public Item(String text, boolean pinned, long time) {
            this.text = text;
            this.pinned = pinned;
            this.time = time;
        }
    }

    private final List<Item> mItems = new ArrayList<>();

    /** 新增一筆複製的文字；空白內容不記。回傳是否有記下。 */
    public synchronized boolean add(String text, long now) {
        if (text == null || text.trim().isEmpty()) return false;
        int index = indexOf(text);
        boolean pinned = false;
        if (index >= 0) {
            pinned = mItems.get(index).pinned;
            mItems.remove(index);
        }
        mItems.add(new Item(text, pinned, now));
        trimUnpinned();
        return true;
    }

    /** 從存檔還原一筆（不改時間）。 */
    public synchronized void restore(Item item) {
        if (item == null || item.text == null || item.text.trim().isEmpty()) return;
        int index = indexOf(item.text);
        if (index >= 0) mItems.remove(index);
        mItems.add(item);
        trimUnpinned();
    }

    /** 顯示順序：釘選的（新到舊），再來未釘選的（新到舊）。 */
    public synchronized List<Item> items() {
        List<Item> sorted = new ArrayList<>(mItems);
        Collections.sort(sorted, (a, b) -> {
            if (a.pinned != b.pinned) return a.pinned ? -1 : 1;
            return Long.compare(b.time, a.time);
        });
        return sorted;
    }

    /** 依分類篩選（ClipboardClassifier.PHONE / URL / EMAIL，或 ALL），保持原順序。 */
    public static List<Item> filter(List<Item> items, int category) {
        if (category == ALL) return new ArrayList<>(items);
        List<Item> result = new ArrayList<>();
        for (Item item : items) {
            if (ClipboardClassifier.category(item.text) == category) result.add(item);
        }
        return result;
    }

    public synchronized void setPinned(String text, boolean pinned) {
        int index = indexOf(text);
        if (index < 0) return;
        Item old = mItems.get(index);
        mItems.set(index, new Item(old.text, pinned, old.time));
        trimUnpinned();
    }

    public synchronized boolean remove(String text) {
        int index = indexOf(text);
        if (index < 0) return false;
        mItems.remove(index);
        return true;
    }

    /** 全部清空（包含釘選的），從備份還原前使用。 */
    public synchronized void clearAll() {
        mItems.clear();
    }

    /** 清除所有未釘選的項目。 */
    public synchronized void clearUnpinned() {
        for (int i = mItems.size() - 1; i >= 0; i--) {
            if (!mItems.get(i).pinned) mItems.remove(i);
        }
    }

    private int indexOf(String text) {
        for (int i = 0; i < mItems.size(); i++) {
            if (mItems.get(i).text.equals(text)) return i;
        }
        return -1;
    }

    private void trimUnpinned() {
        int unpinned = 0;
        for (Item item : mItems) if (!item.pinned) unpinned++;
        while (unpinned > MAX_UNPINNED) {
            int oldest = -1;
            for (int i = 0; i < mItems.size(); i++) {
                Item item = mItems.get(i);
                if (!item.pinned && (oldest < 0 || item.time < mItems.get(oldest).time)) oldest = i;
            }
            mItems.remove(oldest);
            unpinned--;
        }
    }
}
