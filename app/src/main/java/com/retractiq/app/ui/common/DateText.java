package com.retractiq.app.ui.common;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Small date formats used across the screens. */
public final class DateText {

    private DateText() {
    }

    /** "14 DEC" for compact labels and the timeline. */
    public static String dayMonth(long millis) {
        return new SimpleDateFormat("dd MMM", Locale.US).format(new Date(millis)).toUpperCase(Locale.US);
    }

    /** "11 Dec" */
    public static String shortDate(long millis) {
        return new SimpleDateFormat("d MMM", Locale.US).format(new Date(millis));
    }

    /** "14 Dec 2026" */
    public static String fullDate(long millis) {
        return new SimpleDateFormat("d MMM yyyy", Locale.US).format(new Date(millis));
    }

    /** "14:05" */
    public static String time(long millis) {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date(millis));
    }

    /** "Sunday 14 Dec" for the Home greeting. */
    public static String today() {
        return new SimpleDateFormat("EEEE d MMM", Locale.US).format(new Date());
    }

    /** "Good morning" / "Good afternoon" / "Good evening" by the phone's clock. */
    public static String greeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }

    /** "3d" style age, "today" for 0. */
    public static String age(int days) {
        return days <= 0 ? "today" : days + "d";
    }
}
