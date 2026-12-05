# API 說明

本自訂版**沒有新增任何網路 API 端點**，也沒有呼叫外部伺服器。以下列出新增或使用的程式內部介面。

## 新增的程式介面

### `org.limeime.keyboard.KeyboardLongPressPolicy`
| 方法 | 輸入 | 輸出 | 說明 |
|---|---|---|---|
| `actionFor(int primaryCode)` | 長按代碼 | `ACTION_NONE` / `ACTION_SYSTEM_IME_PICKER` / `ACTION_LIME_MENU` | 決定長按某顆鍵要開哪個畫面 |

長按代碼：`KEY_DONE_LONGPRESS = -100`（鍵盤圖示）、`KEY_SPACE_LONGPRESS = -102`（空白鍵），與 `LIMEKeyboardView.KEYCODE_OPTIONS`、`KEYCODE_SPACE_LONGPRESS` 相同。

### `org.limeime.keyboard.ClassicMenuPolicy`
| 方法 | 說明 |
|---|---|
| `items(boolean hasSplitOption)` | 回傳舊版選單項目順序 |
| `hasSplitOption(boolean isNumpad)` | 目前鍵盤是否顯示「分離鍵盤」 |
| `splitActive(...)` | 目前是否為分離狀態（決定顯示「分離鍵盤」或「合併鍵盤」） |
| `nextPortraitMode(int)` / `nextTabletSplit(int, boolean)` | 按下「分離鍵盤」後的新狀態 |

## 使用的 Android 系統介面
| 介面 | 用途 |
|---|---|
| `InputMethodManager.showInputMethodPicker()` | 顯示系統輸入法選擇（圖 1） |

### `org.limeime.keyboard.CustomKeyboardTheme`（純邏輯）
| 方法 | 說明 |
|---|---|
| `keyFillColor()` / `pressedKeyFillColor()` | 按鍵平常／按下時的填色 |
| `usesDarkBase()` | 是否使用深色底 |
| `signature()` | 設定簽章，用來判斷是否需要重建鍵盤 |
| `parseColor(String, int)` / `isValidColor(String)` / `toHex(int)` | 色碼轉換 |
| `centerCropSource(int,int,int,int)` | 背景圖置中裁切範圍 |
| `sampleSize(int,int,int)` | 匯入圖片時的縮小倍數 |

### `org.limeime.global.CustomThemeStore`（Android）
| 方法 | 說明 |
|---|---|
| `load(Context)` | 讀取目前自訂主題設定 |
| `saveColor(Context, String, int)` | 儲存顏色 |
| `importBackgroundImage(Context, Uri)` | 匯入背景圖（背景執行緒呼叫） |
| `clearBackgroundImage(Context)` | 移除背景圖 |
| `loadBackgroundImage(Context)` | 讀取已存的背景圖 |

### 使用的 Android 系統介面（補充）
| 介面 | 用途 |
|---|---|
| `ActivityResultContracts.PickVisualMedia` | 系統照片選擇器，選背景圖 |
| `ContentResolver.openInputStream(Uri)` | 讀取使用者選的照片 |
