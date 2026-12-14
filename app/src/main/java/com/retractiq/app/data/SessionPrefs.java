package com.retractiq.app.data;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Small settings that belong to this phone, saved with SharedPreferences (Lab 8).
 *
 * One file ("retractiq_prefs") is used everywhere, so a value written on the Profile tab is
 * read back by the email screen and the reminder scheduler. Passwords are never stored here.
 */
public class SessionPrefs {

    private static final String FILE = "retractiq_prefs";

    private static final String KEY_LAST_EMAIL = "last_email";
    private static final String KEY_REMEMBER = "remember_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_SIGNATURE = "signature";
    private static final String KEY_REMINDERS = "reminders_on";
    private static final String KEY_DEMO_MODE = "demo_mode";
    private static final String KEY_SORT = "case_sort";
    private static final String KEY_SEEN_WELCOME = "seen_welcome";
    private static final String KEY_LAST_LOGIN = "last_login_at";

    public static final String SORT_NEWEST = "newest";
    public static final String SORT_OLDEST = "oldest";
    public static final String SORT_OWNER = "owner";

    private final SharedPreferences prefs;

    public SessionPrefs(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    // ----- login screen -----

    public void saveLogin(String email, boolean remember) {
        prefs.edit()
                .putString(KEY_LAST_EMAIL, remember ? email : "")
                .putBoolean(KEY_REMEMBER, remember)
                .putLong(KEY_LAST_LOGIN, System.currentTimeMillis())
                .apply();
    }

    public String getLastEmail() {
        return prefs.getString(KEY_LAST_EMAIL, "");
    }

    public boolean isRememberOn() {
        return prefs.getBoolean(KEY_REMEMBER, true);
    }

    public long getLastLoginAt() {
        return prefs.getLong(KEY_LAST_LOGIN, 0);
    }

    // ----- profile cache, so the Home greeting shows instantly -----

    public void setUserName(String name) {
        prefs.edit().putString(KEY_USER_NAME, name).apply();
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    // ----- settings on the Profile tab -----

    public void setSignature(String signature) {
        prefs.edit().putString(KEY_SIGNATURE, signature).apply();
    }

    public String getSignature() {
        return prefs.getString(KEY_SIGNATURE, "");
    }

    public void setRemindersOn(boolean on) {
        prefs.edit().putBoolean(KEY_REMINDERS, on).apply();
    }

    public boolean isRemindersOn() {
        return prefs.getBoolean(KEY_REMINDERS, true);
    }

    /** Demo mode turns "days" into "minutes" so reminders can fire during the presentation. */
    public void setDemoMode(boolean on) {
        prefs.edit().putBoolean(KEY_DEMO_MODE, on).apply();
    }

    public boolean isDemoMode() {
        return prefs.getBoolean(KEY_DEMO_MODE, false);
    }

    public void setSort(String sort) {
        prefs.edit().putString(KEY_SORT, sort).apply();
    }

    public String getSort() {
        return prefs.getString(KEY_SORT, SORT_NEWEST);
    }

    public void setSeenWelcome(boolean seen) {
        prefs.edit().putBoolean(KEY_SEEN_WELCOME, seen).apply();
    }

    public boolean hasSeenWelcome() {
        return prefs.getBoolean(KEY_SEEN_WELCOME, false);
    }

    /** Called on logout and account delete: forget everything except the welcome flag. */
    public void clearSession() {
        boolean seen = hasSeenWelcome();
        String email = isRememberOn() ? getLastEmail() : "";
        prefs.edit().clear()
                .putBoolean(KEY_SEEN_WELCOME, seen)
                .putString(KEY_LAST_EMAIL, email)
                .apply();
    }
}
