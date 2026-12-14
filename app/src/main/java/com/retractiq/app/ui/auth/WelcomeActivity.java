package com.retractiq.app.ui.auth;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.retractiq.app.R;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.ui.common.Motion;
import com.retractiq.app.ui.common.Postmark;

import java.util.ArrayList;
import java.util.List;

/**
 * Shown once, on the very first launch. Three sample receipts float in a stack to show what
 * the app does; the buttons lead to Sign Up or Login.
 */
public class WelcomeActivity extends AppCompatActivity {

    private final List<ObjectAnimator> drifts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        View back = findViewById(R.id.receiptBack);
        View middle = findViewById(R.id.receiptMiddle);
        View front = findViewById(R.id.receiptFront);

        // Sample receipts (illustration only, not real data)
        fillReceipt(back, "Lumen Home Goods", "Request sent ·\u2002day 3", "CMP 7731 0042 18",
                R.color.status_sent, "DAY", "03", "11 DEC");
        fillReceipt(middle, "Northwind Brands", "Agreed ·\u2002send steps", "CMP 6620 1187 45",
                R.color.status_agreed, "DAY", "09", "12 DEC");
        fillReceipt(front, "Acme Books LLC", "Retraction cleared", "CMP 8812 3456 70",
                R.color.status_cleared, "SIGNED", "OK", "14 DEC");

        // Depth without blur: the receipts behind are dimmer and turned slightly
        back.setAlpha(0.35f);
        back.setRotation(-6f);
        middle.setAlpha(0.6f);
        middle.setRotation(4f);
        front.setRotation(-2f);

        drift(back, 0);
        drift(middle, 700);
        drift(front, 1400);

        // The front receipt's postmark is stamped once the screen has settled
        Motion.stamp(front.findViewById(R.id.demoPostmark), -10f);

        TextView title = findViewById(R.id.welcomeTitle);
        TextView body = findViewById(R.id.welcomeBody);
        MaterialButton start = findViewById(R.id.btnGetStarted);
        MaterialButton login = findViewById(R.id.btnHaveAccount);
        Motion.riseIn(title, body, start, login);

        start.setOnClickListener(v -> open(SignUpActivity.class));
        login.setOnClickListener(v -> open(LoginActivity.class));
    }

    private void fillReceipt(View card, String owner, String meta, String code, int colorRes,
                             String top, String big, String bottom) {
        ((TextView) card.findViewById(R.id.demoOwner)).setText(owner);
        ((TextView) card.findViewById(R.id.demoMeta)).setText(meta);
        ((TextView) card.findViewById(R.id.demoCode)).setText(code);
        Postmark.bind(card.findViewById(R.id.demoPostmark), ContextCompat.getColor(this, colorRes),
                top, big, bottom);
    }

    /** Each receipt floats up and down by 6dp, forever, slightly out of step with the others. */
    private void drift(View view, long delay) {
        float d = 6 * getResources().getDisplayMetrics().density;
        ObjectAnimator a = ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, -d, d);
        a.setDuration(4000);
        a.setStartDelay(delay);
        a.setRepeatCount(ValueAnimator.INFINITE);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        a.start();
        drifts.add(a);
    }

    private void open(Class<?> screen) {
        new SessionPrefs(this).setSeenWelcome(true);
        startActivity(new Intent(this, screen));
        overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        // Stop the endless animations so the screen can be freed
        for (ObjectAnimator a : drifts) a.cancel();
        super.onDestroy();
    }
}
