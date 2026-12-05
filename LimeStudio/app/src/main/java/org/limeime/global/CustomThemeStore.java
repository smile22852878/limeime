package org.limeime.global;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Log;

import androidx.preference.PreferenceManager;

import org.limeime.keyboard.CustomKeyboardTheme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 自訂版：「自訂」鍵盤主題的設定讀寫與背景圖存取。
 * 背景圖存在 App 私有空間（filesDir/custom_theme/background.jpg），不需要相簿權限。
 */
public final class CustomThemeStore {
    private static final String TAG = "CustomThemeStore";

    public static final String KEY_BACKGROUND_COLOR = "custom_theme_bg_color";
    public static final String KEY_KEY_COLOR = "custom_theme_key_color";
    public static final String KEY_TEXT_COLOR = "custom_theme_text_color";
    public static final String KEY_KEY_ALPHA = "custom_theme_key_alpha";
    public static final String KEY_BACKGROUND_IMAGE_VERSION = "custom_theme_bg_image_version";

    private static final String IMAGE_DIR = "custom_theme";
    private static final String IMAGE_FILE = "background.jpg";
    private static final int JPEG_QUALITY = 90;

    private CustomThemeStore() {}

    public static CustomKeyboardTheme load(Context context) {
        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(context);
        long imageVersion = sp.getLong(KEY_BACKGROUND_IMAGE_VERSION, 0L);
        if (imageVersion != 0L && !imageFile(context).exists()) {
            imageVersion = 0L;
        }
        return new CustomKeyboardTheme(
                sp.getInt(KEY_BACKGROUND_COLOR, CustomKeyboardTheme.DEFAULT_BACKGROUND_COLOR),
                sp.getInt(KEY_KEY_COLOR, CustomKeyboardTheme.DEFAULT_KEY_COLOR),
                sp.getInt(KEY_TEXT_COLOR, CustomKeyboardTheme.DEFAULT_TEXT_COLOR),
                sp.getInt(KEY_KEY_ALPHA, CustomKeyboardTheme.DEFAULT_KEY_ALPHA_PERCENT),
                imageVersion);
    }

    public static void saveColor(Context context, String key, int color) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putInt(key, color).apply();
    }

    public static int getColor(Context context, String key, int fallback) {
        return PreferenceManager.getDefaultSharedPreferences(context).getInt(key, fallback);
    }

    /**
     * 把使用者選的照片縮小後存成 App 私有檔案。在背景執行緒呼叫。
     * @return 成功與否
     */
    public static boolean importBackgroundImage(Context context, Uri uri) {
        Bitmap bitmap = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in == null) return false;
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false;

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = CustomKeyboardTheme.sampleSize(
                    bounds.outWidth, bounds.outHeight, CustomKeyboardTheme.MAX_BACKGROUND_IMAGE_SIZE);
            try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                if (in == null) return false;
                bitmap = BitmapFactory.decodeStream(in, null, opts);
            }
            if (bitmap == null) return false;

            File dir = new File(context.getFilesDir(), IMAGE_DIR);
            if (!dir.exists() && !dir.mkdirs()) return false;
            File tmp = new File(dir, IMAGE_FILE + ".tmp");
            try (OutputStream out = new FileOutputStream(tmp)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) return false;
            }
            File target = imageFile(context);
            if (!tmp.renameTo(target)) {
                Log.w(TAG, "rename failed");
                return false;
            }
            PreferenceManager.getDefaultSharedPreferences(context).edit()
                    .putLong(KEY_BACKGROUND_IMAGE_VERSION, System.currentTimeMillis())
                    .apply();
            return true;
        } catch (IOException | SecurityException e) {
            Log.w(TAG, "importBackgroundImage failed", e);
            return false;
        } finally {
            if (bitmap != null) bitmap.recycle();
        }
    }

    public static void clearBackgroundImage(Context context) {
        File file = imageFile(context);
        if (file.exists() && !file.delete()) {
            Log.w(TAG, "delete background image failed");
        }
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putLong(KEY_BACKGROUND_IMAGE_VERSION, 0L)
                .apply();
    }

    /** 讀取已存好的背景圖；沒有或失敗時回傳 null。 */
    public static Bitmap loadBackgroundImage(Context context) {
        File file = imageFile(context);
        if (!file.exists()) return null;
        try {
            return BitmapFactory.decodeFile(file.getAbsolutePath());
        } catch (OutOfMemoryError e) {
            Log.w(TAG, "loadBackgroundImage out of memory", e);
            return null;
        }
    }

    private static File imageFile(Context context) {
        return new File(new File(context.getFilesDir(), IMAGE_DIR), IMAGE_FILE);
    }
}
