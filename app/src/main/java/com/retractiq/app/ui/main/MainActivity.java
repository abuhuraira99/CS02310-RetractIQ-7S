package com.retractiq.app.ui.main;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.retractiq.app.R;
import com.retractiq.app.ui.cases.CasesFragment;
import com.retractiq.app.ui.home.HomeFragment;
import com.retractiq.app.ui.owners.OwnersFragment;
import com.retractiq.app.ui.profile.ProfileFragment;

/**
 * The main screen after login (Lab 6). A BottomNavigationView with four tabs; each tab is a
 * Fragment placed in the FrameLayout by the FragmentManager.
 */
public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_USER_EMAIL = "user_email";

    private BottomNavigationView bottomNav;

    // Android 13+ asks the user before the app may post follow-up notifications
    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Toast.makeText(this, "Reminders will stay inside the app", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Safety net: nobody reaches this screen without being signed in
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);
        // The root view already keeps content above the system bars, so the floating bar
        // must not add the gesture-bar space a second time.
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> {
            v.setPadding(0, 0, 0, 0);
            return insets;
        });
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment;
            int id = item.getItemId();
            if (id == R.id.nav_cases) {
                fragment = new CasesFragment();
            } else if (id == R.id.nav_owners) {
                fragment = new OwnersFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            } else {
                fragment = new HomeFragment();
            }
            bottomNav.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            loadFragment(fragment);
            return true;
        });
        // Tapping the tab you are already on does nothing (no reload flicker)
        bottomNav.setOnItemReselectedListener(item -> { });

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        // Back from any tab goes to Home first, then leaves the app
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomNav.getSelectedItemId() != R.id.nav_home) {
                    bottomNav.setSelectedItemId(R.id.nav_home);
                } else {
                    finish();
                }
            }
        });

        askForNotifications();
    }

    /** Puts a fragment into the container with a short cross-fade. */
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    /** Lets a fragment switch tabs, e.g. Home's "See all" opens Cases. */
    public void selectTab(int menuId) {
        bottomNav.setSelectedItemId(menuId);
    }

    /** Hides the floating bar while a list scrolls down, shows it again on the way up. */
    public void setNavVisible(boolean visible) {
        View capsule = findViewById(R.id.navCapsule);
        float target = visible ? 0f : capsule.getHeight() + 40 * getResources().getDisplayMetrics().density;
        if (capsule.getTranslationY() == target) return;
        capsule.animate().translationY(target).setDuration(visible ? 300 : 220).start();
    }

    private void askForNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
