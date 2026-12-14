package com.retractiq.app.ui.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.retractiq.app.R;
import com.retractiq.app.data.DemoData;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.data.UserRepository;
import com.retractiq.app.model.UserProfile;
import com.retractiq.app.ui.auth.LoginActivity;
import com.retractiq.app.ui.common.DateText;
import com.retractiq.app.ui.common.Motion;

/**
 * Profile tab.
 * - READ: the profile document from Firestore (users/{uid}), refreshed in onResume.
 * - UPDATE: "Edit profile" opens EditProfileActivity with the values passed by putExtra.
 * - DELETE: removes the profile document and the Firebase Auth account.
 * - Settings (signature, reminders, demo mode) are saved with SharedPreferences (Lab 8).
 * - Logout signs out of Firebase Auth (Lab 11).
 */
public class ProfileFragment extends Fragment {

    private TextView name, email, company, role, since, signature;
    private ImageView avatar;
    private SessionPrefs prefs;
    private UserProfile profile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        prefs = new SessionPrefs(requireContext());
        name = view.findViewById(R.id.profileName);
        email = view.findViewById(R.id.profileEmail);
        company = view.findViewById(R.id.valueCompany);
        role = view.findViewById(R.id.valueRole);
        since = view.findViewById(R.id.valueSince);
        signature = view.findViewById(R.id.valueSignature);
        avatar = view.findViewById(R.id.profileAvatar);

        MaterialSwitch reminders = view.findViewById(R.id.switchReminders);
        MaterialSwitch demo = view.findViewById(R.id.switchDemo);
        reminders.setChecked(prefs.isRemindersOn());
        demo.setChecked(prefs.isDemoMode());
        reminders.setOnCheckedChangeListener((b, on) -> {
            prefs.setRemindersOn(on);
            Toast.makeText(requireContext(), on ? "Reminders on" : "Reminders off", Toast.LENGTH_SHORT).show();
        });
        demo.setOnCheckedChangeListener((b, on) -> {
            prefs.setDemoMode(on);
            Toast.makeText(requireContext(), on
                    ? "Demo mode: new reminders fire after 3, 7 and 14 minutes"
                    : "Demo mode off: reminders use days", Toast.LENGTH_LONG).show();
        });

        view.findViewById(R.id.rowSignature).setOnClickListener(v -> editSignature());
        view.findViewById(R.id.rowSampleCases).setOnClickListener(v -> addSampleCases());
        view.findViewById(R.id.btnEditProfile).setOnClickListener(v -> openEditProfile());
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
        view.findViewById(R.id.btnDeleteAccount).setOnClickListener(v -> confirmDeleteAccount());

        Motion.riseIn(view.findViewById(R.id.profileHeader));
    }

    @Override
    public void onResume() {
        super.onResume();
        signature.setText(prefs.getSignature().isEmpty() ? "Not set" : prefs.getSignature());
        loadProfile(); // fresh after coming back from Edit Profile
    }

    private void loadProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        email.setText(user.getEmail());
        new UserRepository().get(user.getUid())
                .addOnSuccessListener(doc -> {
                    if (!isAdded()) return;
                    try {
                        profile = doc.toObject(UserProfile.class);
                    } catch (RuntimeException e) {
                        profile = null;
                    }
                    if (profile == null) {
                        name.setText(user.getEmail());
                        return;
                    }
                    name.setText(profile.getFullName());
                    company.setText(profile.getCompany());
                    role.setText(profile.getRole());
                    since.setText(profile.getCreatedAt() > 0 ? DateText.fullDate(profile.getCreatedAt()) : "-");
                    prefs.setUserName(profile.getFullName());
                    loadAvatar(profile.getFullName());
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) Toast.makeText(requireContext(), "Profile unavailable offline", Toast.LENGTH_SHORT).show();
                });
    }

    /** Online avatar loaded with Glide (Lab 4), with local images while loading or offline. */
    private void loadAvatar(String fullName) {
        String url = "https://ui-avatars.com/api/?size=256&bold=true&background=18221D&color=3DDC97&name="
                + Uri.encode(fullName);
        Glide.with(this).load(url).placeholder(R.drawable.bg_avatar).error(R.drawable.ic_person)
                .circleCrop().into(avatar);
    }

    /** Demo helper: six sample cases with past dates, so ages and follow-ups show at once. */
    private void addSampleCases() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Add sample cases?")
                .setMessage("Six example cases with past dates are added to your account. Each one is marked as a sample in its notes.")
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton("Add", (d, w) -> new DemoData().addSampleCases()
                        .addOnSuccessListener(x -> {
                            if (isAdded()) Toast.makeText(requireContext(), "Sample cases added", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            if (isAdded()) Toast.makeText(requireContext(), "Could not add samples", Toast.LENGTH_SHORT).show();
                        }))
                .show();
    }

    private void openEditProfile() {
        if (profile == null) {
            Toast.makeText(requireContext(), "Profile is still loading", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(requireContext(), EditProfileActivity.class);
        i.putExtra(EditProfileActivity.EXTRA_NAME, profile.getFullName());
        i.putExtra(EditProfileActivity.EXTRA_COMPANY, profile.getCompany());
        i.putExtra(EditProfileActivity.EXTRA_ROLE, profile.getRole());
        startActivity(i);
        requireActivity().overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
    }

    private void editSignature() {
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_signature, null);
        TextInputEditText input = content.findViewById(R.id.inputSignature);
        input.setText(prefs.getSignature());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.email_signature)
                .setMessage("Added at the end of every email template.")
                .setView(content)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton("Save", (d, w) -> {
                    String value = input.getText() == null ? "" : input.getText().toString().trim();
                    prefs.setSignature(value);
                    signature.setText(value.isEmpty() ? "Not set" : value);
                    Toast.makeText(requireContext(), "Signature saved", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Log out?")
                .setMessage("Your cases stay safe in the cloud. Sign in again to see them.")
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.log_out, (d, w) -> {
                    FirebaseAuth.getInstance().signOut();
                    prefs.clearSession();
                    Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show();
                    goToLogin();
                })
                .show();
    }

    /** DELETE of profile CRUD: the box must be ticked before the button works. */
    private void confirmDeleteAccount() {
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_delete_account, null);
        MaterialCheckBox check = content.findViewById(R.id.checkConfirmDelete);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_Receipt_Dialog_Destructive)
                .setTitle("Delete your account?")
                .setView(content)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> deleteAccount())
                .create();
        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            check.setOnCheckedChangeListener((b, on) ->
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(on));
        });
        dialog.show();
    }

    private void deleteAccount() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        String uid = user.getUid();
        new UserRepository().delete(uid).addOnCompleteListener(t ->
                user.delete()
                        .addOnSuccessListener(v -> {
                            prefs.clearSession();
                            Toast.makeText(requireContext(), "Account deleted", Toast.LENGTH_LONG).show();
                            goToLogin();
                        })
                        .addOnFailureListener(e -> {
                            // Firebase asks for a recent login before deleting an account
                            if (isAdded()) Toast.makeText(requireContext(),
                                    "For safety, log out and sign in again, then delete.", Toast.LENGTH_LONG).show();
                        }));
    }

    private void goToLogin() {
        Intent i = new Intent(requireContext(), LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
