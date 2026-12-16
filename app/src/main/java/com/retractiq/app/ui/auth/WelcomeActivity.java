package com.retractiq.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.retractiq.app.R;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.ui.common.Motion;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.ui.common.Tags;


/**
 * Shown once, on the very first launch. Three sample shelf labels sit in a stack to show what
 * the app does; the buttons lead to Sign Up or Login.
 */
public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        View back = findViewById(R.id.receiptBack);
        View middle = findViewById(R.id.receiptMiddle);
        View front = findViewById(R.id.receiptFront);

        // Sample shelf labels (illustration only, not real data)
        fillLabel(back, "Lumen Home Goods", "day 3 follow-up", "CMP 7731004218",
                CaseStatus.REQUEST_SENT, 3);
        fillLabel(middle, "Northwind Brands", "send the steps", "CMP 6620118745",
                CaseStatus.AGREED, 9);
        fillLabel(front, "Acme Books LLC", "retraction cleared", "CMP 8812345670",
                CaseStatus.CLEARED, 14);

        // The labels sit on the shelf a little out of line, the way real ones do
        back.setRotation(-3f);
        middle.setRotation(2f);
        front.setRotation(-1f);
        Motion.riseIn(back, middle, front);
        Motion.dropTag(front.findViewById(R.id.demoTag));

        TextView title = findViewById(R.id.welcomeTitle);
        TextView body = findViewById(R.id.welcomeBody);
        MaterialButton start = findViewById(R.id.btnGetStarted);
        MaterialButton login = findViewById(R.id.btnHaveAccount);
        Motion.riseIn(title, body, start, login);

        start.setOnClickListener(v -> open(SignUpActivity.class));
        login.setOnClickListener(v -> open(LoginActivity.class));
    }

    private void fillLabel(View label, String owner, String meta, String code,
                           CaseStatus status, int days) {
        ((TextView) label.findViewById(R.id.demoOwner)).setText(owner);
        ((TextView) label.findViewById(R.id.demoMeta)).setText(meta);
        ((TextView) label.findViewById(R.id.demoCode)).setText(code);
        ((TextView) label.findViewById(R.id.demoPrice)).setText(Tags.agePrice(days));
        Tags.bindStack(label.findViewById(R.id.demoTag), status);
    }

    private void open(Class<?> screen) {
        new SessionPrefs(this).setSeenWelcome(true);
        startActivity(new Intent(this, screen));
        overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
        finish();
    }

}
