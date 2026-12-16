package com.retractiq.app.ui.common;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import androidx.core.content.ContextCompat;

import com.retractiq.app.R;
import com.retractiq.app.model.CaseStatus;

/**
 * Builds the six-step progress rule of the case detail screen in code: six square segments
 * in a row, like the divisions on a shelf ruler.
 *
 * Passed steps are solid ink, the current step is filled in its status ink, future steps are
 * light rule. A refused or unanswered case stops where it ended and the rest stays empty.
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

        int ink = ContextCompat.getColor(ctx, R.color.ink);
        int empty = ContextCompat.getColor(ctx, R.color.rule);
        int statusColor = ContextCompat.getColor(ctx, status.getColorRes());

        for (int i = 0; i < 6; i++) {
            boolean done = i < current || (i == current && status == CaseStatus.CLEARED);
            boolean isCurrent = i == current && status != CaseStatus.CLEARED;

            View segment = new View(ctx);
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(1 * d);
            shape.setColor(done ? (status == CaseStatus.CLEARED ? statusColor : ink)
                    : isCurrent ? statusColor : empty);
            segment.setBackground(shape);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, (int) (6 * d), 1f);
            if (i > 0) lp.leftMargin = (int) (3 * d);
            row.addView(segment, lp);

            // Filled segments draw themselves from left to right, one after another
            if (done || isCurrent) {
                segment.setPivotX(0f);
                segment.setScaleX(0f);
                segment.animate().scaleX(1f).setStartDelay(160L + i * 70L).setDuration(260)
                        .setInterpolator(Motion.SETTLE).start();
            }
        }
    }

    /** "Step 4 of 6 · Agreed" style caption under the rule. */
    public static String caption(CaseStatus status) {
        if (status == CaseStatus.REFUSED) return "Stopped · refused by the rights owner";
        if (status == CaseStatus.NO_REPLY) return "Stopped · no reply after day 14";
        if (status == CaseStatus.CLEARED) return "All 6 steps done · cleared";
        return "Step " + (status.getStep() + 1) + " of 6 · " + status.getLabel();
    }
}
