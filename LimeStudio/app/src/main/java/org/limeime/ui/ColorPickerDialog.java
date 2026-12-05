package org.limeime.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import org.limeime.R;
import org.limeime.keyboard.CustomKeyboardTheme;

/**
 * 自訂版：簡單的顏色選擇視窗。上方是預覽，中間是常用色塊，下方可直接輸入色碼。
 */
public final class ColorPickerDialog {

    public interface OnColorPicked {
        void onColorPicked(int color);
    }

    private static final int[] PRESETS = {
            0xFFFFFFFF, 0xFFE3E5E8, 0xFFBDBDBD, 0xFF757575, 0xFF424242, 0xFF202124, 0xFF000000,
            0xFFFFCDD2, 0xFFF44336, 0xFFB71C1C, 0xFFFFE0B2, 0xFFFF9800, 0xFFE65100, 0xFFFFF59D,
            0xFFFFEB3B, 0xFFC8E6C9, 0xFF4CAF50, 0xFF1B5E20, 0xFFB3E5FC, 0xFF2196F3, 0xFF0D47A1,
            0xFFE1BEE7, 0xFF9C27B0, 0xFF4A148C, 0xFFF8BBD0, 0xFFE91E63, 0xFFD7CCC8, 0xFF795548,
    };
    private static final int COLUMNS = 7;

    private ColorPickerDialog() {}

    public static void show(Context context, CharSequence title, int initialColor,
                            OnColorPicked listener) {
        final float density = context.getResources().getDisplayMetrics().density;
        final int pad = Math.round(20 * density);
        final int swatchSize = Math.round(32 * density);
        final int swatchMargin = Math.round(4 * density);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad / 2, pad, 0);

        final View preview = new View(context);
        preview.setBackground(swatch(initialColor, density, 8f));
        root.addView(preview, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.round(40 * density)));

        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(COLUMNS);
        LinearLayout.LayoutParams gridLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        gridLp.gravity = Gravity.CENTER_HORIZONTAL;
        gridLp.topMargin = Math.round(12 * density);
        root.addView(grid, gridLp);

        final EditText hex = new EditText(context);
        hex.setSingleLine(true);
        hex.setHint(R.string.custom_theme_color_hex_hint);
        hex.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9)});
        hex.setText(CustomKeyboardTheme.toHex(initialColor));
        LinearLayout.LayoutParams hexLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hexLp.topMargin = Math.round(8 * density);
        root.addView(hex, hexLp);

        for (final int color : PRESETS) {
            View cell = new View(context);
            cell.setBackground(swatch(color, density, swatchSize / 2f / density));
            cell.setOnClickListener(v -> hex.setText(CustomKeyboardTheme.toHex(color)));
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = swatchSize;
            lp.height = swatchSize;
            lp.setMargins(swatchMargin, swatchMargin, swatchMargin, swatchMargin);
            grid.addView(cell, lp);
        }

        hex.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (CustomKeyboardTheme.isValidColor(s.toString())) {
                    preview.setBackground(swatch(
                            CustomKeyboardTheme.parseColor(s.toString(), 0), density, 8f));
                }
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(root)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, null)
                .create();
        // 自己處理「確定」，格式錯誤時不關閉視窗。
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String text = hex.getText().toString();
                    if (!CustomKeyboardTheme.isValidColor(text)) {
                        Toast.makeText(context, R.string.custom_theme_color_invalid,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    listener.onColorPicked(CustomKeyboardTheme.parseColor(text, 0));
                    dialog.dismiss();
                }));
        dialog.show();
    }

    /** 帶細框的色塊，白色或透明色塊也看得到邊界。 */
    static GradientDrawable swatch(int color, float density, float cornerDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(cornerDp * density);
        d.setStroke(Math.max(1, Math.round(density)), 0x33000000);
        return d;
    }
}
