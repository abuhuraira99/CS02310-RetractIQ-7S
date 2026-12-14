package com.retractiq.app.logic;

import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;

import java.util.List;

/**
 * Chooses the single most urgent thing to do, shown on the Home tab's hero card.
 *
 * Priority: a follow-up that is due (longest waiting first), then a new case that still needs
 * its first request, then an agreed case waiting for the "how to submit" email, then a
 * submitted retraction that should be checked in Account Health.
 */
public class NextAction {

    private final CaseRecord record;   // null when there is nothing to do
    private final String kicker;       // short overline, e.g. "DAY 7 FOLLOW-UP"
    private final String button;       // button text, e.g. "Send follow-up"

    private NextAction(CaseRecord record, String kicker, String button) {
        this.record = record;
        this.kicker = kicker;
        this.button = button;
    }

    public CaseRecord getRecord() { return record; }
    public String getKicker() { return kicker; }
    public String getButton() { return button; }

    public boolean isEmpty() {
        return record == null;
    }

    public static NextAction pick(List<CaseRecord> cases) {
        CaseRecord due = null;
        for (CaseRecord c : cases) {
            if (FollowUpMath.isDue(c)
                    && (due == null || c.getDaysSinceRequest() > due.getDaysSinceRequest())) {
                due = c;
            }
        }
        if (due != null) {
            int day = FollowUpMath.reachedDay(due.getDaysSinceRequest());
            return new NextAction(due, "DAY " + day + " FOLLOW-UP", "Send follow-up");
        }

        CaseRecord found = oldestWithStatus(cases, CaseStatus.NEW);
        if (found != null) return new NextAction(found, "FIRST REQUEST", "Send request");

        found = oldestWithStatus(cases, CaseStatus.AGREED);
        if (found != null) return new NextAction(found, "OWNER AGREED", "Send instructions");

        found = oldestWithStatus(cases, CaseStatus.RETRACTION_SENT);
        if (found != null) return new NextAction(found, "CHECK ACCOUNT HEALTH", "Open case");

        found = oldestWithStatus(cases, CaseStatus.REPLIED);
        if (found != null) return new NextAction(found, "OWNER REPLIED", "Open case");

        return new NextAction(null, "ALL CLEAR", "Log a case");
    }

    private static CaseRecord oldestWithStatus(List<CaseRecord> cases, CaseStatus status) {
        CaseRecord oldest = null;
        for (CaseRecord c : cases) {
            if (c.getStatusEnum() == status
                    && (oldest == null || c.getCreatedAt() < oldest.getCreatedAt())) {
                oldest = c;
            }
        }
        return oldest;
    }
}
