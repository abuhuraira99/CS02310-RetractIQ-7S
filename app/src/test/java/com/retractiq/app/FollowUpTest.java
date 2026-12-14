package com.retractiq.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.retractiq.app.logic.FollowUpMath;
import com.retractiq.app.logic.NextAction;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** The follow-up plan and the Home tab's "next action" choice. */
public class FollowUpTest {

    private static CaseRecord caseWith(CaseStatus status, int daysAgoCreated, int daysAgoRequest) {
        CaseRecord c = new CaseRecord("123456789", "B0C1234567", "Trademark",
                "Owner " + status, "a@b.com", "Store", "");
        long now = System.currentTimeMillis();
        c.setStatus(status.name());
        c.setCreatedAt(now - TimeUnit.DAYS.toMillis(daysAgoCreated) - 1000);
        if (daysAgoRequest >= 0) {
            c.setRequestSentAt(now - TimeUnit.DAYS.toMillis(daysAgoRequest) - 1000);
        }
        return c;
    }

    @Test
    public void reachedDayFollowsThePlan() {
        assertEquals(0, FollowUpMath.reachedDay(2));
        assertEquals(3, FollowUpMath.reachedDay(3));
        assertEquals(7, FollowUpMath.reachedDay(9));
        assertEquals(14, FollowUpMath.reachedDay(30));
    }

    @Test
    public void daysToNextFollowUp() {
        assertEquals(3, FollowUpMath.daysToNext(0));
        assertEquals(2, FollowUpMath.daysToNext(5));
        assertEquals(-1, FollowUpMath.daysToNext(15));
    }

    @Test
    public void dueOnlyWhenWaitingThreeDaysOrMore() {
        assertTrue(FollowUpMath.isDue(caseWith(CaseStatus.REQUEST_SENT, 5, 4)));
        assertFalse(FollowUpMath.isDue(caseWith(CaseStatus.REQUEST_SENT, 2, 1)));
        assertFalse(FollowUpMath.isDue(caseWith(CaseStatus.AGREED, 10, 9)));
    }

    @Test
    public void statsOverAList() {
        List<CaseRecord> list = new ArrayList<>();
        list.add(caseWith(CaseStatus.REQUEST_SENT, 12, 10));
        list.add(caseWith(CaseStatus.NEW, 1, -1));
        list.add(caseWith(CaseStatus.CLEARED, 20, 18));
        list.add(caseWith(CaseStatus.REFUSED, 30, 25));
        assertEquals(2, FollowUpMath.openCases(list).size());
        assertEquals(1, FollowUpMath.countDue(list));
        assertEquals(12, FollowUpMath.oldestOpenAge(list));
        assertEquals(50, FollowUpMath.retractionRate(list));
    }

    @Test
    public void nextActionPrefersDueFollowUps() {
        List<CaseRecord> list = new ArrayList<>();
        list.add(caseWith(CaseStatus.NEW, 1, -1));
        CaseRecord due = caseWith(CaseStatus.REQUEST_SENT, 9, 8);
        list.add(due);
        NextAction action = NextAction.pick(list);
        assertEquals(due, action.getRecord());
        assertEquals("DAY 7 FOLLOW-UP", action.getKicker());
    }

    @Test
    public void nextActionFallsBackToNewCaseThenAllClear() {
        List<CaseRecord> list = new ArrayList<>();
        list.add(caseWith(CaseStatus.NEW, 2, -1));
        assertEquals("FIRST REQUEST", NextAction.pick(list).getKicker());
        assertTrue(NextAction.pick(new ArrayList<>()).isEmpty());
    }
}
