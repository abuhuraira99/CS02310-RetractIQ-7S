package com.retractiq.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.retractiq.app.logic.StatusRules;
import com.retractiq.app.model.CaseStatus;

import org.junit.Test;

import java.util.List;

/** Checks the case status flow: allowed moves pass, shortcuts and moves out of final states fail. */
public class StatusRulesTest {

    @Test
    public void newCaseCanOnlyMoveToRequestSent() {
        assertTrue(StatusRules.canMove(CaseStatus.NEW, CaseStatus.REQUEST_SENT));
        assertFalse(StatusRules.canMove(CaseStatus.NEW, CaseStatus.CLEARED));
        assertFalse(StatusRules.canMove(CaseStatus.NEW, CaseStatus.AGREED));
        assertEquals(1, StatusRules.nextOptions(CaseStatus.NEW).size());
    }

    @Test
    public void happyPathIsAllowedStepByStep() {
        assertTrue(StatusRules.canMove(CaseStatus.REQUEST_SENT, CaseStatus.REPLIED));
        assertTrue(StatusRules.canMove(CaseStatus.REPLIED, CaseStatus.AGREED));
        assertTrue(StatusRules.canMove(CaseStatus.AGREED, CaseStatus.RETRACTION_SENT));
        assertTrue(StatusRules.canMove(CaseStatus.RETRACTION_SENT, CaseStatus.CLEARED));
    }

    @Test
    public void retractionNotLoggedCanGoBackToAgreed() {
        assertTrue(StatusRules.canMove(CaseStatus.RETRACTION_SENT, CaseStatus.AGREED));
    }

    @Test
    public void finalStatusesHaveNoNextStep() {
        assertTrue(StatusRules.nextOptions(CaseStatus.CLEARED).isEmpty());
        assertTrue(StatusRules.nextOptions(CaseStatus.REFUSED).isEmpty());
        assertFalse(StatusRules.canMove(CaseStatus.CLEARED, CaseStatus.NEW));
    }

    @Test
    public void nextOptionsReturnsACopy() {
        List<CaseStatus> options = StatusRules.nextOptions(CaseStatus.REQUEST_SENT);
        options.clear();
        assertEquals(3, StatusRules.nextOptions(CaseStatus.REQUEST_SENT).size());
    }

    @Test
    public void unknownStatusTextFallsBackToNew() {
        assertEquals(CaseStatus.NEW, CaseStatus.fromName("SOMETHING_ELSE"));
        assertEquals(CaseStatus.NEW, CaseStatus.fromName(null));
        assertEquals(CaseStatus.AGREED, CaseStatus.fromName("AGREED"));
    }

    @Test
    public void closedStatusesAreDetected() {
        assertTrue(CaseStatus.CLEARED.isClosed());
        assertTrue(CaseStatus.REFUSED.isClosed());
        assertTrue(CaseStatus.NO_REPLY.isClosed());
        assertFalse(CaseStatus.AGREED.isClosed());
    }
}
