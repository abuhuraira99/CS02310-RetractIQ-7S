package com.retractiq.app.ui.common;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.retractiq.app.R;

/**
 * The dashed tear line of a receipt. A small custom View: onDraw paints one horizontal line
 * through the middle with a dash pattern (5dp dash, 5dp gap).
 */
public class PerforationView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public PerforationView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        float d = getResources().getDisplayMetrics().density;
        paint.setColor(ContextCompat.getColor(context, R.color.perforation));
        paint.setStrokeWidth(2 * d);
        paint.setStyle(Paint.Style.STROKE);
        paint.setPathEffect(new DashPathEffect(new float[]{5 * d, 5 * d}, 0));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float y = getHeight() / 2f;
        canvas.drawLine(0, y, getWidth(), y, paint);
    }
}
