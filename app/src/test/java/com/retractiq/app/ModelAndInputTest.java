package com.retractiq.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.retractiq.app.logic.InputRules;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.RightsOwner;

import org.junit.Test;

import java.util.concurrent.TimeUnit;

/** Model calculations and the validation rules behind the forms. */
public class ModelAndInputTest {

    @Test
    public void newCaseStartsAsNewWithTimestamps() {
        CaseRecord c = new CaseRecord("123456789", "B0C1234567", "Trademark",
                "Acme", "legal@acme.com", "Store", "");
        assertEquals(CaseStatus.NEW, c.getStatusEnum());
        assertTrue(c.getCreatedAt() > 0);
        assertEquals(-1, c.getDaysSinceRequest());
    }

    @Test
    public void ageIsCountedInWholeDays() {
        CaseRecord c = new CaseRecord();
        c.setCreatedAt(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(5) - 1000);
        assertEquals(5, c.getAgeDays());
    }

    @Test
    public void asinTextIsSplitIntoAList() {
        CaseRecord c = new CaseRecord();
        c.setAsins("b0c1234567, B0D7654321  B0E0000001");
        assertEquals(3, c.getAsinList().size());
        assertEquals("B0C1234567", c.getAsinList().get(0));
    }

    @Test
    public void retractionRateAndAverage() {
        RightsOwner owner = new RightsOwner("Acme", 12, 7, 48);
        assertEquals(58, owner.getRetractionRate());
        assertEquals(4.0, owner.getAverageReplyDays(), 0.001);
        assertEquals("Mixed", owner.getBehaviourLabel());
        assertEquals(0, new RightsOwner("Empty", 0, 0, 0).getRetractionRate());
    }

    @Test
    public void emailValidation() {
        assertTrue(InputRules.isEmail("seller@store.com"));
        assertFalse(InputRules.isEmail("seller@store"));
        assertFalse(InputRules.isEmail(""));
    }

    @Test
    public void passwordNeedsSixCharactersAndADigit() {
        assertTrue(InputRules.isStrongPassword("retract1"));
        assertFalse(InputRules.isStrongPassword("abcdef"));
        assertFalse(InputRules.isStrongPassword("ab1"));
        assertEquals(0, InputRules.passwordScore(""));
        assertTrue(InputRules.passwordScore("Retract!2026x") >= 3);
    }

    @Test
    public void asinAndComplaintIdFormats() {
        assertTrue(InputRules.areValidAsins("B0C1234567, B0D7654321"));
        assertFalse(InputRules.areValidAsins("B0C123"));
        assertTrue(InputRules.isComplaintId("8812345670"));
        assertFalse(InputRules.isComplaintId("AB12"));
    }
}
