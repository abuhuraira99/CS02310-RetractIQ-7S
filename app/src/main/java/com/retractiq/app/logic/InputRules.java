package com.retractiq.app.logic;

import java.util.regex.Pattern;

/**
 * Validation checks used by the Sign Up, Login and Case forms.
 * Kept free of Android classes so the JUnit tests can run on the computer.
 */
public final class InputRules {

    // name@domain.tld, the same simple pattern most sign-up forms use
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Amazon ASINs are 10 characters, letters and digits, e.g. B0C1234567
    private static final Pattern ASIN = Pattern.compile("^[A-Z0-9]{10}$");

    private InputRules() {
    }

    public static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isEmail(String s) {
        return !isEmpty(s) && EMAIL.matcher(s.trim()).matches();
    }

    /** Firebase needs at least 6 characters; we also ask for one digit. */
    public static boolean isStrongPassword(String s) {
        return s != null && s.length() >= 6 && s.matches(".*\\d.*");
    }

    /** 0 to 4: how strong a password looks, for the strength bar on Sign Up. */
    public static int passwordScore(String s) {
        if (s == null || s.isEmpty()) return 0;
        int score = 0;
        if (s.length() >= 6) score++;
        if (s.length() >= 10) score++;
        if (s.matches(".*\\d.*") && s.matches(".*[A-Za-z].*")) score++;
        if (s.matches(".*[^A-Za-z0-9].*") || s.matches(".*[A-Z].*")) score++;
        return score;
    }

    /** Every comma or space separated ASIN must be 10 letters/digits. */
    public static boolean areValidAsins(String text) {
        if (isEmpty(text)) return false;
        for (String part : text.toUpperCase().split("[,\\s]+")) {
            if (part.isEmpty()) continue;
            if (!ASIN.matcher(part).matches()) return false;
        }
        return true;
    }

    /** Amazon complaint IDs are numbers; we accept 6 to 15 digits. */
    public static boolean isComplaintId(String s) {
        return !isEmpty(s) && s.trim().matches("^\\d{6,15}$");
    }
}
