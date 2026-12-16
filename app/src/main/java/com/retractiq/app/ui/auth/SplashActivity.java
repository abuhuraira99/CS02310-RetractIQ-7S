package com.retractiq.app.ui.auth;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.retractiq.app.R;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.ui.main.MainActivity;

/**
 * Splash screen (Lab 5).
 *
 * 1. The yellow tag logo drops onto the shelf with an XML animation loaded by AnimationUtils.
 * 2. The yellow sticker-roll wave rises from the bottom (Lab 4 wave UI).
 * 3. After 2.2 seconds a Handler checks Firebase Auth (Lab 11 auth-state check):
 *    signed in -> Home, first launch -> Welcome, otherwise -> Login.
 */
@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 2200;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable goNext = this::openNextScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView logo = findViewById(R.id.splashLogo);
        TextView name = findViewById(R.id.splashName);
        TextView tagline = findViewById(R.id.splashTagline);
        ImageView wave = findViewById(R.id.splashWave);

        Animation drop = AnimationUtils.loadAnimation(this, R.anim.logo_drop);
        logo.startAnimation(drop);

        Animation rise = AnimationUtils.loadAnimation(this, R.anim.fade_up);
        rise.setStartOffset(260);
        name.startAnimation(rise);

        Animation riseLater = AnimationUtils.loadAnimation(this, R.anim.fade_up);
        riseLater.setStartOffset(400);
        tagline.startAnimation(riseLater);

        // The sticker-roll wave comes up from below and settles
        wave.setTranslationY(120f);
        wave.setAlpha(0f);
        wave.animate().translationY(0f).alpha(1f).setDuration(1100)
                .setInterpolator(com.retractiq.app.ui.common.Motion.SETTLE).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(goNext, SPLASH_DELAY_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // If the user leaves during the splash, do not open the next screen in the background
        handler.removeCallbacks(goNext);
    }

    private void openNextScreen() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        Intent intent;
        if (user != null) {
            intent = new Intent(this, MainActivity.class);
        } else if (!new SessionPrefs(this).hasSeenWelcome()) {
            intent = new Intent(this, WelcomeActivity.class);
        } else {
            intent = new Intent(this, LoginActivity.class);
        }
        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish(); // the splash is never shown again when pressing Back
    }
}
