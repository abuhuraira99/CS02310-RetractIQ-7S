package com.retractiq.app.ui.common;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.retractiq.app.R;
import com.retractiq.app.model.CaseStatus;

/**
 * Draws the "Shelf Edge" marks used across the app:
 *
 * - a status tag: a small square label with the status word, outlined in its status ink
 *   (Cleared is filled, No reply is dashed);
 * - a tag stack (layout/view_tag_stack.xml): the current tag with the edges of the earlier
 *   ones peeking out behind it, so a case that has moved further shows a thicker stack;
 * - a price: an age or count set like a shelf price, a big number with a small raised unit.
 *
 * Status colour appears only on tags and tag-shaped markers, so colour on screen always
 * means "this is a status".
 */
public final class Tags {

    private Tags() {
    }

    /** The word printed on a tag. */
    public static String word(CaseStatus status) {
        switch (status) {
            case NEW: return "New";
            case REQUEST_SENT: return "Sent";
            case REPLIED: return "Replied";
            case AGREED: return "Agreed";
            case RETRACTION_SENT: return "Submitted";
            case CLEARED: return "Cleared";
            case REFUSED: return "Refused";
            case NO_REPLY: return "No reply";
            default: return "?";
        }
    }

    /** Colour of a status, for tags and markers. */
    public static int colorOf(View anyView, CaseStatus status) {
        return ContextCompat.getColor(anyView.getContext(), status.getColorRes());
    }

    /** Turns a TextView into a single status tag (no stack) for this status. */
    public static void bindTag(TextView tag, CaseStatus status) {
        tag.setBackground(front(tag, status));
        tag.setTextColor(textColor(tag, status));
        tag.setText(word(status));
    }

    /**
     * Fills a tag stack (layout/view_tag_stack.xml). The stack is one LayerDrawable behind the
     * tag's word: up to two earlier tags offset 3dp and 6dp up and to the right, then the current
     * tag in front. One earlier edge shows once the case has moved past its first step, two once
     * it is further along or has closed.
     */
    public static void bindStack(View stack, CaseStatus status) {
        TextView tag = stack.findViewById(R.id.tagFront);
        float d = tag.getResources().getDisplayMetrics().density;
        int depth = depth(status);
        int step = Math.round(3 * d);

        Drawable[] layers = new Drawable[depth + 1];
        for (int i = 0; i < depth; i++) {
            layers[i] = edge(tag);
        }
        layers[depth] = front(tag, status);
        LayerDrawable drawable = new LayerDrawable(layers);
        // The front tag sits in the lower-left corner; each earlier tag is 3dp further up-right
        for (int i = 0; i <= depth; i++) {
            int offset = (depth - i) * step;        // front: 0, edge 1: 3dp, edge 2: 6dp
            drawable.setLayerInset(i, offset, 2 * step - offset, 2 * step - offset, offset);
        }
        tag.setBackground(drawable);
        tag.setTextColor(textColor(tag, status));
        tag.setText(word(status));
        stack.setContentDescription("Status " + status.getLabel());
    }

    /** The current tag: outlined in its status ink, filled for Cleared, dashed for No reply. */
    private static GradientDrawable front(View view, CaseStatus status) {
        int ink = colorOf(view, status);
        float d = view.getResources().getDisplayMetrics().density;
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(2 * d);
        if (status == CaseStatus.CLEARED) {
            shape.setColor(ink);
        } else {
            shape.setColor(ContextCompat.getColor(view.getContext(), R.color.label));
            if (status == CaseStatus.NO_REPLY) {
                shape.setStroke(Math.round(d), ink, 3 * d, 2 * d);   // dashed: it went quiet
            } else {
                shape.setStroke(Math.round(d), ink);
            }
        }
        return shape;
    }

    /** An earlier tag peeking out behind: white with a light rule. */
    private static GradientDrawable edge(View view) {
        float d = view.getResources().getDisplayMetrics().density;
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(2 * d);
        shape.setColor(ContextCompat.getColor(view.getContext(), R.color.label));
        shape.setStroke(Math.round(d), ContextCompat.getColor(view.getContext(), R.color.rule_strong));
        return shape;
    }

    private static int textColor(View view, CaseStatus status) {
        return status == CaseStatus.CLEARED
                ? ContextCompat.getColor(view.getContext(), R.color.label)
                : colorOf(view, status);
    }

    /** How many earlier tags sit under the current one (0, 1 or 2). */
    public static int depth(CaseStatus status) {
        int step = status.getStep();
        if (step < 0) return 2;            // refused or no reply: it got that far
        return Math.min(step, 2);
    }

    /** A small square marker (timeline, owner hint) outlined in a colour. */
    public static void marker(View view, int color, boolean filled) {
        float d = view.getResources().getDisplayMetrics().density;
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(2 * d);
        shape.setStroke(Math.round(1.5f * d), color);
        shape.setColor(filled ? color : ContextCompat.getColor(view.getContext(), R.color.label));
        view.setBackground(shape);
    }

    /** "12" with a small raised "d": an age set like a shelf price. */
    public static CharSequence price(String number, String unit) {
        SpannableString text = new SpannableString(number + unit);
        if (!unit.isEmpty()) {
            text.setSpan(new UnitSpan(0.42f), number.length(), text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return text;
    }

    /** Age in days as a price: "0d" reads as "new" so it is not mistaken for a count. */
    public static CharSequence agePrice(int days) {
        return price(String.valueOf(Math.max(days, 0)), "d");
    }

    /**
     * Fills a price block (layout/view_price.xml): a small label, the big price and a note
     * under it, e.g. "Day" / 5d / "since 11 Dec".
     */
    public static void bindPrice(View root, String label, CharSequence value, String note) {
        TextView labelView = root.findViewById(R.id.priceLabel);
        labelView.setText(label);
        labelView.setVisibility(label.isEmpty() ? View.GONE : View.VISIBLE);
        ((TextView) root.findViewById(R.id.priceValue)).setText(value);
        TextView noteView = root.findViewById(R.id.priceNote);
        noteView.setText(note);
        noteView.setVisibility(note.isEmpty() ? View.GONE : View.VISIBLE);
        root.setContentDescription(label + " " + value + " " + note);
    }

    /**
     * The unit of a price: smaller, and lifted so its top lines up with the top of the digits,
     * the way the cents sit on a shelf label.
     */
    static final class UnitSpan extends MetricAffectingSpan {
        private final float ratio;

        UnitSpan(float ratio) {
            this.ratio = ratio;
        }

        @Override
        public void updateDrawState(@NonNull TextPaint tp) {
            apply(tp);
        }

        @Override
        public void updateMeasureState(@NonNull TextPaint tp) {
            apply(tp);
        }

        private void apply(TextPaint tp) {
            float big = tp.getTextSize();
            tp.setTextSize(big * ratio);
            // Archivo's cap height is about 72% of the size
            tp.baselineShift -= (int) (big * 0.72f * (1f - ratio));
        }
    }
}
