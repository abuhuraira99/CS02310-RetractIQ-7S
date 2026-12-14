package com.retractiq.app.logic;

/**
 * Replaces the placeholders of an email template with the real values of a case.
 *
 * It works on plain Strings so it can be unit tested without Android. Empty or missing values
 * become a short dash instead of leaving "{owner}" or "null" in the email.
 */
public final class TemplateFiller {

    private TemplateFiller() {
    }

    public static String fill(String text, String complaintId, String asins, String type,
                              String owner, String store, String sender, int days) {
        if (text == null) return "";
        return text
                .replace("{complaintId}", safe(complaintId))
                .replace("{asins}", safe(asins))
                .replace("{type}", safe(type).toLowerCase())
                .replace("{owner}", safe(owner))
                .replace("{store}", safe(store))
                .replace("{sender}", safe(sender))
                .replace("{days}", String.valueOf(Math.max(days, 0)));
    }

    private static String safe(String value) {
        return (value == null || value.trim().isEmpty()) ? "-" : value.trim();
    }
}
