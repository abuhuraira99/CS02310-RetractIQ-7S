package com.retractiq.app.ui.common;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;
import android.widget.TextView;

/**
 * The few animations the whole app shares, written with ViewPropertyAnimator and
 * ValueAnimator so each one is a couple of readable lines.
 *
 * All motion uses one curve, "emphasized decelerate": fast at the start, gentle at the end,
 * which is what makes things feel like they settle into place instead of sliding.
 */
public final class Motion {

    /** Material 3 "emphasized decelerate" curve. */
    public static final PathInterpolator SETTLE = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);

    private Motion() {
    }

    /** Views rise 12dp and fade in one after another (a stagger of 50 ms). */
    public static void riseIn(View... views) {
        float rise = 12 * views[0].getResources().getDisplayMetrics().density;
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            if (v == null) continue;
            v.setAlpha(0f);
            v.setTranslationY(rise);
            v.animate().alpha(1f).translationY(0f)
                    .setStartDelay(60L + i * 50L)
                    .setDuration(420)
                    .setInterpolator(SETTLE)
                    .start();
        }
    }

    /** A number counts up from 0, e.g. 0 -> 58 with an optional suffix such as "%". */
    public static void countUp(TextView view, int target, String suffix) {
        ValueAnimator animator = ValueAnimator.ofInt(0, target);
        animator.setDuration(900);
        animator.setInterpolator(SETTLE);
        animator.addUpdateListener(a -> view.setText(a.getAnimatedValue() + suffix));
        animator.start();
    }

    /** A short sideways shake for a field with an error. */
    public static void shake(View view) {
        float d = 8 * view.getResources().getDisplayMetrics().density;
        view.animate().translationX(d).setDuration(50).withEndAction(() ->
                view.animate().translationX(-d).setDuration(70).withEndAction(() ->
                        view.animate().translationX(d / 2).setDuration(60).withEndAction(() ->
                                view.animate().translationX(0).setDuration(60).start())
                                .start()).start()).start();
    }

    /**
     * The signature move: a new status tag drops onto the stack from just above, a little
     * turned, and settles square. Used when a case changes status and when a screen first
     * shows its tag.
     */
    public static void dropTag(View view) {
        float d = view.getResources().getDisplayMetrics().density;
        view.setPivotX(0f);
        view.setPivotY(0f);
        view.setTranslationY(-16 * d);
        view.setRotation(-6f);
        view.setAlpha(0f);
        view.animate().translationY(0f).rotation(0f).alpha(1f)
                .setStartDelay(180)
                .setDuration(440)
                .setInterpolator(SETTLE)
                .start();
    }

    /** Pressed cards and buttons shrink slightly and spring back, like iOS. */
    @SuppressLint("ClickableViewAccessibility")
    public static void pressable(View view) {
        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.985f).scaleY(0.985f).setDuration(90).start();
            } else if (event.getAction() == MotionEvent.ACTION_UP
                    || event.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(220).setInterpolator(SETTLE).start();
            }
            return false; // let the normal click listener run as well
        });
    }
}
