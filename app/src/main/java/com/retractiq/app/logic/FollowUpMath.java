package com.retractiq.app.logic;

import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.reminders.FollowUpScheduler;

import java.util.ArrayList;
import java.util.List;

/**
 * Works out where a case stands against the day 3 / 7 / 14 follow-up plan.
 * Pure Java, so the rules are covered by JUnit tests.
 */
public final class FollowUpMath {

    private FollowUpMath() {
    }

    /** A follow-up is due once the request has waited 3 days and the owner has not answered. */
    public static boolean isDue(CaseRecord c) {
        return c.getStatusEnum() == CaseStatus.REQUEST_SENT && c.getDaysSinceRequest() >= 3;
    }

    /**
     * The follow-up day we have reached: 3, 7 or 14, or 0 if day 3 has not come yet.
     * Example: 9 days after the request we are past day 7, so this returns 7.
     */
    public static int reachedDay(int daysSinceRequest) {
        int reached = 0;
        for (int day : FollowUpScheduler.FOLLOW_UP_DAYS) {
            if (daysSinceRequest >= day) reached = day;
        }
        return reached;
    }

    /** Days until the next planned follow-up, or -1 when day 14 has already passed. */
    public static int daysToNext(int daysSinceRequest) {
        for (int day : FollowUpScheduler.FOLLOW_UP_DAYS) {
            if (daysSinceRequest < day) return day - daysSinceRequest;
        }
        return -1;
    }

    /** How many of the given cases need a follow-up today. */
    public static int countDue(List<CaseRecord> cases) {
        int count = 0;
        for (CaseRecord c : cases) {
            if (isDue(c)) count++;
        }
        return count;
    }

    /** Only the cases that are still open. */
    public static List<CaseRecord> openCases(List<CaseRecord> cases) {
        List<CaseRecord> open = new ArrayList<>();
        for (CaseRecord c : cases) {
            if (!c.getStatusEnum().isClosed()) open.add(c);
        }
        return open;
    }

    /** Age in days of the oldest open case, 0 if there are none. */
    public static int oldestOpenAge(List<CaseRecord> cases) {
        int oldest = 0;
        for (CaseRecord c : openCases(cases)) {
            oldest = Math.max(oldest, c.getAgeDays());
        }
        return oldest;
    }

    /** The user's own retraction rate: cleared cases out of all closed cases, as 0-100. */
    public static int retractionRate(List<CaseRecord> cases) {
        int closed = 0;
        int cleared = 0;
        for (CaseRecord c : cases) {
            if (c.getStatusEnum().isClosed()) {
                closed++;
                if (c.getStatusEnum() == CaseStatus.CLEARED) cleared++;
            }
        }
        return closed == 0 ? 0 : Math.round(cleared * 100f / closed);
    }
}
