package com.retractiq.app.model;

import com.retractiq.app.R;

/**
 * Every stage an IP complaint can be in, from the day it is logged to the day it closes.
 *
 * The happy path is NEW -> REQUEST_SENT -> REPLIED -> AGREED -> RETRACTION_SENT -> CLEARED.
 * REFUSED and NO_REPLY are the two side exits where the seller has to appeal instead.
 *
 * Each constant carries the text shown on screen, its colour, and its position on the
 * six-step progress bar of the case detail screen.
 */
public enum CaseStatus {

    NEW("New", R.color.status_new, 0),
    REQUEST_SENT("Request sent", R.color.status_sent, 1),
    REPLIED("Replied", R.color.status_replied, 2),
    AGREED("Agreed", R.color.status_agreed, 3),
    RETRACTION_SENT("Retraction sent", R.color.status_submitted, 4),
    CLEARED("Cleared", R.color.status_cleared, 5),
    REFUSED("Refused", R.color.status_refused, -1),
    NO_REPLY("No reply", R.color.status_noreply, -1);

    private final String label;
    private final int colorRes;
    private final int step;

    CaseStatus(String label, int colorRes, int step) {
        this.label = label;
        this.colorRes = colorRes;
        this.step = step;
    }

    public String getLabel() {
        return label;
    }

    public int getColorRes() {
        return colorRes;
    }

    /** Position on the progress stepper (0 to 5), or -1 for the two side exits. */
    public int getStep() {
        return step;
    }

    /** A case is closed once it is cleared, refused or has had no reply. */
    public boolean isClosed() {
        return this == CLEARED || this == REFUSED || this == NO_REPLY;
    }

    /**
     * Converts the text stored in Firestore back into an enum value.
     * Unknown or missing text falls back to NEW instead of crashing.
     */
    public static CaseStatus fromName(String name) {
        if (name == null) return NEW;
        try {
            return CaseStatus.valueOf(name);
        } catch (IllegalArgumentException e) {
            return NEW;
        }
    }
}
