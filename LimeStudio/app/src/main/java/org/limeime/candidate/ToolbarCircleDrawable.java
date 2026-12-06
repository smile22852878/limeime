package org.limeime.candidate;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * 自訂版：工具按鈕的圓形底。不論按鈕長寬比，都畫正圓並置中。
 */
public final class ToolbarCircleDrawable extends Drawable {
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int mMarginPx;

    public ToolbarCircleDrawable(int color, int marginPx) {
        mPaint.setColor(color);
        mMarginPx = marginPx;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        int diameter = ToolbarButtonStyle.circleDiameter(b.width(), b.height(), mMarginPx);
        if (diameter <= 0) return;
        canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), diameter / 2f, mPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        mPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        mPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
