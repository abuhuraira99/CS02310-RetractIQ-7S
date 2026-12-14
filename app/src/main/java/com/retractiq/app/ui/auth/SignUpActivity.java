package com.retractiq.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.retractiq.app.R;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.data.UserRepository;
import com.retractiq.app.logic.InputRules;
import com.retractiq.app.model.UserProfile;
import com.retractiq.app.ui.common.Motion;

/**
 * Sign Up (Labs 5 and 11).
 *
 * After validation, Firebase Auth creates the account and the profile is written to
 * Firestore at users/{uid} (the "C" of profile CRUD). The user is then signed out and sent
 * back to Login with the email passed through the Intent (putExtra), so they sign in once
 * with the password they just chose.
 */
public class SignUpActivity extends AppCompatActivity {

    private TextInputLayout layoutName, layoutCompany, layoutEmail, layoutPassword, layoutConfirm;
    private TextInputEditText inputName, inputCompany, inputEmail, inputPassword, inputConfirm;
    private MaterialButtonToggleGroup toggleRole;
    private MaterialButton btnCreate;
    private CircularProgressIndicator progress;
    private TextView errorBanner;
    private View[] strength;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        layoutName = findViewById(R.id.layoutName);
        layoutCompany = findViewById(R.id.layoutCompany);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirm = findViewById(R.id.layoutConfirm);
        inputName = findViewById(R.id.inputName);
        inputCompany = findViewById(R.id.inputCompany);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        inputConfirm = findViewById(R.id.inputConfirm);
        toggleRole = findViewById(R.id.toggleRole);
        btnCreate = findViewById(R.id.btnCreate);
        progress = findViewById(R.id.signUpProgress);
        errorBanner = findViewById(R.id.signUpError);
        strength = new View[]{findViewById(R.id.strength1), findViewById(R.id.strength2),
                findViewById(R.id.strength3), findViewById(R.id.strength4)};

        LoginActivity.clearErrorWhileTyping(inputName, layoutName);
        LoginActivity.clearErrorWhileTyping(inputEmail, layoutEmail);
        LoginActivity.clearErrorWhileTyping(inputConfirm, layoutConfirm);
        LoginActivity.clearErrorWhileTyping(inputCompany, layoutCompany);

        inputPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                layoutPassword.setError(null);
                showStrength(InputRules.passwordScore(s.toString()));
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnCreate.setOnClickListener(v -> attemptSignUp());

        Motion.riseIn(findViewById(R.id.signUpTitle), findViewById(R.id.signUpSub), toggleRole,
                layoutName, layoutCompany, layoutEmail, layoutPassword);
    }

    /** Colours the four segments: red, amber, green, bright green. */
    private void showStrength(int score) {
        int[] colors = {R.color.error, R.color.due_amber, R.color.receipt_green_deep, R.color.receipt_green};
        for (int i = 0; i < strength.length; i++) {
            boolean on = i < score;
            int color = ContextCompat.getColor(this, on ? colors[Math.max(score - 1, 0)] : R.color.hairline);
            strength[i].setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
            if (on) {
                strength[i].setPivotX(0f);
                strength[i].setScaleX(0.3f);
                strength[i].animate().scaleX(1f).setDuration(180).start();
            }
        }
    }

    private boolean validate(String name, String company, String email, String password, String confirm) {
        boolean ok = true;
        if (name.length() < 2) {
            layoutName.setError("Enter your full name");
            Motion.shake(layoutName);
            ok = false;
        }
        if (company.isEmpty()) {
            layoutCompany.setError("Used in your email signature");
            Motion.shake(layoutCompany);
            ok = false;
        }
        if (!InputRules.isEmail(email)) {
            layoutEmail.setError("Enter a valid email, e.g. you@store.com");
            Motion.shake(layoutEmail);
            ok = false;
        }
        if (!InputRules.isStrongPassword(password)) {
            layoutPassword.setError("Use 6 or more characters with at least one number");
            Motion.shake(layoutPassword);
            ok = false;
        }
        if (!password.equals(confirm)) {
            layoutConfirm.setError("Passwords do not match");
            Motion.shake(layoutConfirm);
            ok = false;
        }
        return ok;
    }

    private void attemptSignUp() {
        String name = text(inputName);
        String company = text(inputCompany);
        String email = text(inputEmail);
        String password = inputPassword.getText() == null ? "" : inputPassword.getText().toString();
        String confirm = inputConfirm.getText() == null ? "" : inputConfirm.getText().toString();
        String role = toggleRole.getCheckedButtonId() == R.id.btnRoleAgency ? "Agency" : "Reseller";
        errorBanner.setVisibility(View.GONE);

        if (!validate(name, company, email, password, confirm)) return;

        setLoading(true);
        FirebaseAuth auth = FirebaseAuth.getInstance();
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        setLoading(false);
                        return;
                    }
                    UserProfile profile = new UserProfile(name, email, company, role);
                    new UserRepository().create(user.getUid(), profile)
                            .addOnCompleteListener(task -> {
                                SessionPrefs prefs = new SessionPrefs(this);
                                prefs.setSignature(name + "\n" + company);
                                auth.signOut();
                                Toast.makeText(this, "Account created. Please sign in.", Toast.LENGTH_LONG).show();
                                Intent login = new Intent(this, LoginActivity.class);
                                login.putExtra(LoginActivity.EXTRA_EMAIL, email);
                                login.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(login);
                                finish();
                            });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    if (e instanceof FirebaseAuthUserCollisionException) {
                        layoutEmail.setError("An account with this email already exists");
                        Motion.shake(layoutEmail);
                    } else {
                        showError("Could not create the account. Check your internet and try again.");
                    }
                    Toast.makeText(this, "Sign up failed", Toast.LENGTH_SHORT).show();
                });
    }

    private void setLoading(boolean loading) {
        btnCreate.setEnabled(!loading);
        btnCreate.setText(loading ? "" : getString(R.string.create_account));
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void showError(String message) {
        errorBanner.setText(message);
        errorBanner.setVisibility(View.VISIBLE);
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }
}
