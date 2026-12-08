package org.limeime.clipboard;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.PersistableBundle;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 自訂版：剪貼簿紀錄的監聽與存檔。
 * 只存在 App 私有空間（filesDir/clipboard_history.json），不上傳、不分享。
 * 不記錄：驗證碼、系統標示為敏感的內容（例如密碼管理器複製的密碼）。
 */
public final class ClipboardStore {
    private static final String TAG = "ClipboardStore";
    private static final String FILE_NAME = ClipboardHistory.FILE_NAME;
    /** Android 13 起，複製敏感內容時會帶這個旗標。 */
    private static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";

    private static ClipboardStore sInstance;

    private final Context mAppContext;
    private final ClipboardHistory mHistory = new ClipboardHistory();
    private final ExecutorService mIo = Executors.newSingleThreadExecutor();
    private ClipboardManager mClipboard;
    private boolean mLoaded = false;
    private final ClipboardManager.OnPrimaryClipChangedListener mListener = this::onClipChanged;

    public static synchronized ClipboardStore get(Context context) {
        if (sInstance == null) sInstance = new ClipboardStore(context.getApplicationContext());
        return sInstance;
    }

    private ClipboardStore(Context appContext) {
        mAppContext = appContext;
    }

    /** 開始記錄（輸入法服務啟動時呼叫）。 */
    public void startListening() {
        ensureLoaded();
        if (mClipboard == null) {
            mClipboard = (ClipboardManager) mAppContext.getSystemService(Context.CLIPBOARD_SERVICE);
            if (mClipboard != null) mClipboard.addPrimaryClipChangedListener(mListener);
        }
    }

    /** 停止記錄（輸入法服務結束時呼叫）。 */
    public void stopListening() {
        if (mClipboard != null) {
            mClipboard.removePrimaryClipChangedListener(mListener);
            mClipboard = null;
        }
    }

    public List<ClipboardHistory.Item> items() {
        ensureLoaded();
        return mHistory.items();
    }

    public void setPinned(String text, boolean pinned) {
        mHistory.setPinned(text, pinned);
        saveAsync();
    }

    public void remove(String text) {
        if (mHistory.remove(text)) saveAsync();
    }

    public void clearUnpinned() {
        mHistory.clearUnpinned();
        saveAsync();
    }

    private void onClipChanged() {
        try {
            ClipData clip = mClipboard == null ? null : mClipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) return;
            if (isSensitive(clip.getDescription())) return;
            CharSequence text = clip.getItemAt(0).getText();   // 只取文字，不讀取圖片或檔案
            if (text == null) return;
            String value = text.toString();
            if (ClipboardClassifier.isVerificationCode(value)) return;
            if (mHistory.add(value, System.currentTimeMillis())) saveAsync();
        } catch (SecurityException | IllegalStateException e) {
            // 不是目前使用中的輸入法時，系統不允許讀取剪貼簿。
            Log.w(TAG, "clipboard not readable now", e);
        }
    }

    private static boolean isSensitive(ClipDescription description) {
        if (description == null) return false;
        PersistableBundle extras = description.getExtras();
        return extras != null && extras.getBoolean(EXTRA_IS_SENSITIVE, false);
    }

    /** 從備份還原檔案後呼叫：丟掉記憶體中的紀錄，改讀新的檔案。 */
    public synchronized void reloadFromDisk() {
        mHistory.clearAll();
        mLoaded = false;
        ensureLoaded();
    }

    private synchronized void ensureLoaded() {
        if (mLoaded) return;
        mLoaded = true;
        File file = new File(mAppContext.getFilesDir(), FILE_NAME);
        if (!file.exists()) return;
        try (InputStream in = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            int read = 0;
            while (read < data.length) {
                int n = in.read(data, read, data.length - read);
                if (n < 0) break;
                read += n;
            }
            JSONArray array = new JSONArray(new String(data, 0, read, StandardCharsets.UTF_8));
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                mHistory.restore(new ClipboardHistory.Item(
                        o.getString("t"), o.optBoolean("p", false), o.optLong("ts", 0L)));
            }
        } catch (IOException | JSONException e) {
            Log.w(TAG, "load failed", e);
        }
    }

    private void saveAsync() {
        final List<ClipboardHistory.Item> snapshot = mHistory.items();
        mIo.execute(() -> save(snapshot));
    }

    private void save(List<ClipboardHistory.Item> items) {
        try {
            JSONArray array = new JSONArray();
            for (ClipboardHistory.Item item : items) {
                JSONObject o = new JSONObject();
                o.put("t", item.text);
                o.put("p", item.pinned);
                o.put("ts", item.time);
                array.put(o);
            }
            File dir = mAppContext.getFilesDir();
            File tmp = new File(dir, FILE_NAME + ".tmp");
            try (OutputStream out = new FileOutputStream(tmp)) {
                out.write(array.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (!tmp.renameTo(new File(dir, FILE_NAME))) Log.w(TAG, "rename failed");
        } catch (IOException | JSONException e) {
            Log.w(TAG, "save failed", e);
        }
    }
}
