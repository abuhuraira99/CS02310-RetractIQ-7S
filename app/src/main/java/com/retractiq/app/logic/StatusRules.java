package com.retractiq.app.logic;

import com.retractiq.app.model.CaseStatus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Decides which status a case may move to next.
 *
 * The rules live in a HashMap: the key is the current status and the value is the list of
 * statuses allowed after it. The detail screen only shows buttons for the allowed moves, so a
 * case can never jump from "New" straight to "Cleared".
 */
public final class StatusRules {

    private static final Map<CaseStatus, List<CaseStatus>> ALLOWED = new HashMap<>();

    static {
        ALLOWED.put(CaseStatus.NEW, Arrays.asList(CaseStatus.REQUEST_SENT));
        ALLOWED.put(CaseStatus.REQUEST_SENT,
                Arrays.asList(CaseStatus.REPLIED, CaseStatus.AGREED, CaseStatus.NO_REPLY));
        ALLOWED.put(CaseStatus.REPLIED, Arrays.asList(CaseStatus.AGREED, CaseStatus.REFUSED));
        ALLOWED.put(CaseStatus.AGREED, Arrays.asList(CaseStatus.RETRACTION_SENT));
        // If Amazon did not log the retraction, the owner has to send it again, so we can go
        // back from RETRACTION_SENT to AGREED.
        ALLOWED.put(CaseStatus.RETRACTION_SENT,
                Arrays.asList(CaseStatus.CLEARED, CaseStatus.AGREED));
        // A case that got no reply can be re-opened if the owner finally answers.
        ALLOWED.put(CaseStatus.NO_REPLY, Arrays.asList(CaseStatus.REPLIED));
        // CLEARED and REFUSED are final: no moves after them.
    }

    private StatusRules() {
        // only static methods
    }

    /** True if a case in {@code from} may move to {@code to}. */
    public static boolean canMove(CaseStatus from, CaseStatus to) {
        List<CaseStatus> next = ALLOWED.get(from);
        return next != null && next.contains(to);
    }

    /** All statuses the case may move to next (empty list for a final status). */
    public static List<CaseStatus> nextOptions(CaseStatus from) {
        List<CaseStatus> next = ALLOWED.get(from);
        return next == null ? new ArrayList<>() : new ArrayList<>(next);
    }

    /** The text on the button that moves a case into {@code to}. */
    public static String actionLabel(CaseStatus to) {
        switch (to) {
            case REQUEST_SENT: return "Mark request sent";
            case REPLIED: return "Owner replied";
            case AGREED: return "Owner agreed";
            case RETRACTION_SENT: return "Retraction sent";
            case CLEARED: return "Cleared";
            case REFUSED: return "Refused";
            case NO_REPLY: return "No reply";
            default: return to.getLabel();
        }
    }
}
