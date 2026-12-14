package com.retractiq.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.retractiq.app.logic.OwnerKey;
import com.retractiq.app.logic.TemplateFiller;
import com.retractiq.app.logic.TemplateLibrary;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.EmailTemplate;

import org.junit.Test;

/** Email template placeholders and the owner-name normalisation used by the shared directory. */
public class TemplateAndKeyTest {

    @Test
    public void everyPlaceholderIsReplaced() {
        String text = "{owner}|{complaintId}|{asins}|{type}|{store}|{sender}|{days}";
        String out = TemplateFiller.fill(text, "123456789", "B0C1234567", "Trademark",
                "Acme Books LLC", "PageTurner", "Abu", 7);
        assertEquals("Acme Books LLC|123456789|B0C1234567|trademark|PageTurner|Abu|7", out);
    }

    @Test
    public void missingValuesBecomeADash() {
        String out = TemplateFiller.fill("Hi {owner}, from {sender}", null, null, null, "", null, null, 0);
        assertEquals("Hi -, from -", out);
    }

    @Test
    public void filledTemplatesHaveNoBracesLeft() {
        for (EmailTemplate t : TemplateLibrary.all()) {
            String body = TemplateFiller.fill(t.getBody(), "1", "B0C1234567", "Copyright",
                    "Owner", "Store", "Me", 3);
            assertFalse(t.getName(), body.contains("{"));
        }
    }

    @Test
    public void suggestedTemplateFollowsTheStatus() {
        assertEquals(EmailTemplate.FIRST_REQUEST, TemplateLibrary.suggestedKind(CaseStatus.NEW));
        assertEquals(EmailTemplate.FOLLOW_UP, TemplateLibrary.suggestedKind(CaseStatus.REQUEST_SENT));
        assertEquals(EmailTemplate.HOW_TO_SUBMIT, TemplateLibrary.suggestedKind(CaseStatus.AGREED));
        assertEquals(EmailTemplate.THANK_YOU, TemplateLibrary.suggestedKind(CaseStatus.CLEARED));
    }

    @Test
    public void ownerKeyIgnoresCaseSpacesAndPunctuation() {
        assertEquals("acmebooksllc", OwnerKey.from("Acme Books, LLC"));
        assertEquals(OwnerKey.from("ACME BOOKS LLC"), OwnerKey.from("  acme books llc "));
        assertTrue(OwnerKey.from(null).isEmpty());
    }
}
