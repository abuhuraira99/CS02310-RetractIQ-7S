package com.retractiq.app.ui.common;

import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.retractiq.app.R;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;

/**
 * Fills in a postmark (layout/view_postmark.xml): sets its three lines of text, tints both
 * rings with the status colour and scales the text to the size the postmark was drawn at.
 *
 * Status colour appears only here and in the small ring marks of the lists, so colour on
 * screen always means "this is a status".
 */
public final class Postmark {

    private Postmark() {
    }

    public static void bind(View root, int color, String top, String big, String bottom) {
        TextView topText = root.findViewById(R.id.pmTop);
        TextView bigText = root.findViewById(R.id.pmBig);
        TextView bottomText = root.findViewById(R.id.pmBottom);

        topText.setText(top);
        bigText.setText(big);
        bottomText.setText(bottom);
        topText.setTextColor(color);
        bigText.setTextColor(color);
        bottomText.setTextColor(color);

        ring(root.findViewById(R.id.pmOuter), color, 2f);
        // The inner hairline ring sits 5dp inside the outer one, at 60% strength
        float d = root.getResources().getDisplayMetrics().density;
        GradientDrawable inner = new GradientDrawable();
        inner.setShape(GradientDrawable.OVAL);
        inner.setStroke((int) Math.max(1, d), (color & 0x00FFFFFF) | 0x99000000);
        int inset = (int) (5 * d);
        root.findViewById(R.id.pmInner).setBackground(new InsetDrawable(inner, inset));

        // Text grows with the ring: the big line is 28% of the diameter
        int size = root.getLayoutParams() != null ? root.getLayoutParams().width : 0;
        if (size > 0) {
            bigText.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * (big.length() > 3 ? 0.21f : 0.28f));
            topText.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * 0.11f);
            bottomText.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * 0.11f);
        }
        root.setContentDescription(top + " " + big + " " + bottom);
    }

    /** Status postmark for a case: "DAY / 07 / 14 DEC" in the colour of its status. */
    public static void bindCase(View root, CaseRecord record) {
        CaseStatus status = record.getStatusEnum();
        int color = ContextCompat.getColor(root.getContext(), status.getColorRes());
        String big = String.format(java.util.Locale.US, "%02d", Math.min(record.getAgeDays(), 99));
        long stamped = record.getUpdatedAt() > 0 ? record.getUpdatedAt() : record.getCreatedAt();
        bind(root, color, "DAY", big, DateText.dayMonth(stamped));
    }

    /**
     * Draws a hollow ring of the given colour as the view's background.
     * (Tinting a stroke-only shape from XML would fill it in, so the ring is built here.)
     */
    public static void ring(View view, int color, float strokeDp) {
        float d = view.getResources().getDisplayMetrics().density;
        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setStroke(Math.round(strokeDp * d), color);
        view.setBackground(ring);
    }

    /** Colour of a status, for ring marks and text. */
    public static int colorOf(View anyView, CaseStatus status) {
        return ContextCompat.getColor(anyView.getContext(), status.getColorRes());
    }
}
