package com.retractiq.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.retractiq.app.R;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.data.UserRepository;
import com.retractiq.app.logic.InputRules;
import com.retractiq.app.model.UserProfile;
import com.retractiq.app.ui.common.Motion;
import com.retractiq.app.ui.main.MainActivity;

/**
 * Login with Firebase Authentication (Lab 11).
 *
 * - Fields are checked before anything is sent (Lab 5 validation).
 * - An email coming back from Sign Up arrives with getStringExtra and is filled in (Lab 5).
 * - "Remember my email" is saved with SharedPreferences (Lab 8).
 */
public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "registered_email";

    private TextInputLayout layoutEmail, layoutPassword;
    private TextInputEditText inputEmail, inputPassword;
    private MaterialCheckBox checkRemember;
    private MaterialButton btnLogin;
    private CircularProgressIndicator progress;
    private TextView errorBanner;

    private FirebaseAuth auth;
    private SessionPrefs prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        prefs = new SessionPrefs(this);

        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        checkRemember = findViewById(R.id.checkRemember);
        btnLogin = findViewById(R.id.btnLogin);
        progress = findViewById(R.id.loginProgress);
        errorBanner = findViewById(R.id.loginError);

        // Email from Sign Up (Intent extra) wins; otherwise the remembered one
        String fromSignUp = getIntent().getStringExtra(EXTRA_EMAIL);
        if (fromSignUp != null && !fromSignUp.isEmpty()) {
            inputEmail.setText(fromSignUp);
            inputPassword.requestFocus();
        } else if (prefs.isRememberOn()) {
            inputEmail.setText(prefs.getLastEmail());
        }
        checkRemember.setChecked(prefs.isRememberOn());

        clearErrorWhileTyping(inputEmail, layoutEmail);
        clearErrorWhileTyping(inputPassword, layoutPassword);

        btnLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.btnForgot).setOnClickListener(v -> sendReset());
        findViewById(R.id.btnGoSignUp).setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
            overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
        });

        Motion.riseIn(findViewById(R.id.loginTitle), findViewById(R.id.loginSub),
                layoutEmail, layoutPassword, btnLogin);
    }

    private void attemptLogin() {
        String email = text(inputEmail);
        String password = text(inputPassword);
        errorBanner.setVisibility(View.GONE);

        boolean ok = true;
        if (!InputRules.isEmail(email)) {
            layoutEmail.setError(email.isEmpty() ? "Enter your email" : "That email does not look right");
            Motion.shake(layoutEmail);
            ok = false;
        }
        if (password.isEmpty()) {
            layoutPassword.setError("Enter your password");
            Motion.shake(layoutPassword);
            ok = false;
        }
        if (!ok) return;

        setLoading(true);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    prefs.saveLogin(email, checkRemember.isChecked());
                    loadNameThenOpenHome(result.getUser());
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    showError("Email or password is wrong, or there is no internet. Check both and try again.");
                });
    }

    /** Reads the user's name from Firestore so the Home greeting can use it. */
    private void loadNameThenOpenHome(FirebaseUser user) {
        if (user == null) {
            setLoading(false);
            return;
        }
        new UserRepository().get(user.getUid())
                .addOnCompleteListener(task -> {
                    try {
                        if (task.isSuccessful() && task.getResult() != null) {
                            UserProfile profile = task.getResult().toObject(UserProfile.class);
                            if (profile != null) {
                                prefs.setUserName(profile.getFullName());
                                // A phone that has no signature yet gets one from the profile
                                if (prefs.getSignature().isEmpty()) {
                                    prefs.setSignature(profile.getFullName() + "\n" + profile.getCompany());
                                }
                            }
                        }
                    } catch (RuntimeException e) {
                        // A broken profile document should not block the login
                    }
                    Toast.makeText(this, "Signed in", Toast.LENGTH_SHORT).show();
                    Intent home = new Intent(this, MainActivity.class);
                    home.putExtra(MainActivity.EXTRA_USER_EMAIL, user.getEmail());
                    home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(home);
                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                });
    }

    private void sendReset() {
        String email = text(inputEmail);
        if (!InputRules.isEmail(email)) {
            layoutEmail.setError("Type your email first, then tap Forgot password");
            Motion.shake(layoutEmail);
            return;
        }
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> Toast.makeText(this,
                        "Reset link sent to " + email, Toast.LENGTH_LONG).show())
                .addOnFailureListener(e -> showError("Could not send the reset email. Check the address."));
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? "" : getString(R.string.sign_in));
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showError(String message) {
        errorBanner.setText(message);
        errorBanner.setVisibility(View.VISIBLE);
        errorBanner.setAlpha(0f);
        errorBanner.setTranslationY(-12f);
        errorBanner.animate().alpha(1f).translationY(0f).setDuration(240).start();
        Toast.makeText(this, "Sign in failed", Toast.LENGTH_SHORT).show();
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    /** Removes a field's red error as soon as the user edits it. */
    static void clearErrorWhileTyping(TextInputEditText field, TextInputLayout layout) {
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                layout.setError(null);
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }
}
