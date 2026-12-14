package com.retractiq.app.ui.common;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;

import com.retractiq.app.R;
import com.retractiq.app.model.CaseStatus;

/**
 * Builds the six-step progress line of the case detail screen in code:
 * ring - line - ring - line - ... - ring.
 *
 * Passed steps are filled receipt green, the current step is a larger ring in the status
 * colour, future steps are hollow hairline rings. The lines fill one after another.
 */
public final class Stepper {

    private Stepper() {
    }

    public static void build(LinearLayout row, CaseStatus status) {
        Context ctx = row.getContext();
        row.removeAllViews();
        row.setGravity(Gravity.CENTER_VERTICAL);
        float d = ctx.getResources().getDisplayMetrics().density;

        int current = status.getStep();
        // A refused or unanswered case stopped after "Request sent" or "Replied"
        if (current < 0) current = status == CaseStatus.REFUSED ? 2 : 1;
        boolean sideExit = status.getStep() < 0;

        int green = ContextCompat.getColor(ctx, R.color.receipt_green);
        int hair = ContextCompat.getColor(ctx, R.color.perforation);
        int statusColor = ContextCompat.getColor(ctx, status.getColorRes());

        for (int i = 0; i < 6; i++) {
            boolean done = i < current || (i == current && status == CaseStatus.CLEARED);
            boolean isCurrent = i == current && status != CaseStatus.CLEARED;

            View node = new View(ctx);
            int size = (int) ((isCurrent ? 18 : 11) * d);
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            if (done) {
                shape.setColor(green);
            } else if (isCurrent) {
                shape.setColor(ContextCompat.getColor(ctx, R.color.stock_card));
                shape.setStroke((int) (3 * d), statusColor);
            } else {
                shape.setStroke((int) (1.5f * d), hair);
            }
            node.setBackground(shape);
            row.addView(node, new LinearLayout.LayoutParams(size, size));

            if (i < 5) {
                View line = new View(ctx);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, (int) (2 * d), 1f);
                lp.leftMargin = (int) (4 * d);
                lp.rightMargin = (int) (4 * d);
                line.setBackgroundColor(i < current ? green : hair);
                if (sideExit && i >= current) line.setAlpha(0.35f);
                row.addView(line, lp);

                // Passed lines draw themselves from left to right, one after another
                if (i < current) {
                    line.setPivotX(0f);
                    line.setScaleX(0f);
                    line.animate().scaleX(1f).setStartDelay(200L + i * 90L).setDuration(280)
                            .setInterpolator(Motion.SETTLE).start();
                }
            }
            if (isCurrent) {
                node.setScaleX(0.4f);
                node.setScaleY(0.4f);
                node.animate().scaleX(1f).scaleY(1f).setStartDelay(200L + current * 90L)
                        .setDuration(380).setInterpolator(new android.view.animation.OvershootInterpolator(2f)).start();
            }
        }
    }

    /** "Step 4 of 6 ·\u2002Agreed" style caption under the line. */
    public static String caption(CaseStatus status) {
        if (status == CaseStatus.REFUSED) return "Stopped ·\u2002refused by owner";
        if (status == CaseStatus.NO_REPLY) return "Stopped ·\u2002no reply after day 14";
        if (status == CaseStatus.CLEARED) return "All 6 steps done ·\u2002cleared";
        return "Step " + (status.getStep() + 1) + " of 6 ·\u2002" + status.getLabel();
    }

    /** Tints a ring view with a colour. */
    public static void tint(View ring, int color) {
        ring.setBackgroundTintList(ColorStateList.valueOf(color));
    }
}
