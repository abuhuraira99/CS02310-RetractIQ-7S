package com.retractiq.app.ui.profile;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.retractiq.app.R;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.data.UserRepository;
import com.retractiq.app.ui.common.Motion;

import java.util.HashMap;
import java.util.Map;

/** UPDATE of the user's profile in Firestore. Values arrive with getStringExtra (Lab 8). */
public class EditProfileActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_COMPANY = "company";
    public static final String EXTRA_ROLE = "role";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        TextInputLayout layoutName = findViewById(R.id.layoutEditName);
        TextInputLayout layoutCompany = findViewById(R.id.layoutEditCompany);
        TextInputEditText inputName = findViewById(R.id.inputEditName);
        TextInputEditText inputCompany = findViewById(R.id.inputEditCompany);
        MaterialButtonToggleGroup role = findViewById(R.id.editRole);
        MaterialButton save = findViewById(R.id.btnSaveProfile);

        inputName.setText(getIntent().getStringExtra(EXTRA_NAME));
        inputCompany.setText(getIntent().getStringExtra(EXTRA_COMPANY));
        role.check("Agency".equals(getIntent().getStringExtra(EXTRA_ROLE))
                ? R.id.editRoleAgency : R.id.editRoleReseller);

        save.setOnClickListener(v -> {
            String name = inputName.getText() == null ? "" : inputName.getText().toString().trim();
            String company = inputCompany.getText() == null ? "" : inputCompany.getText().toString().trim();
            layoutName.setError(null);
            layoutCompany.setError(null);
            if (name.length() < 2) {
                layoutName.setError("Enter your full name");
                Motion.shake(layoutName);
                return;
            }
            if (company.isEmpty()) {
                layoutCompany.setError("Enter your store or agency name");
                Motion.shake(layoutCompany);
                return;
            }
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user == null) return;

            Map<String, Object> fields = new HashMap<>();
            fields.put("fullName", name);
            fields.put("company", company);
            fields.put("role", role.getCheckedButtonId() == R.id.editRoleAgency ? "Agency" : "Reseller");

            save.setEnabled(false);
            new UserRepository().update(user.getUid(), fields)
                    .addOnSuccessListener(x -> {
                        new SessionPrefs(this).setUserName(name);
                        Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        save.setEnabled(true);
                        Toast.makeText(this, "Could not update: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });

        Motion.riseIn(findViewById(R.id.editTitle), role, layoutName, layoutCompany);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.screen_back_in, R.anim.screen_back_out);
    }
}
