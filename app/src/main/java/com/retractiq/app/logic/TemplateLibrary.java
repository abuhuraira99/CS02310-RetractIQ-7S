package com.retractiq.app.logic;

import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.EmailTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * The four built-in email templates. Each one is polite and factual: no threats, no false
 * claims. The words in curly brackets are filled in by TemplateFiller.
 */
public final class TemplateLibrary {

    private TemplateLibrary() {
    }

    public static List<EmailTemplate> all() {
        List<EmailTemplate> list = new ArrayList<>();

        list.add(new EmailTemplate(EmailTemplate.FIRST_REQUEST,
                "First request", "Day 0 ·\u2002first contact",
                "Retraction request - Amazon complaint {complaintId}",
                "Dear {owner} team,\n\n"
                        + "We received Amazon complaint {complaintId} ({type}) for ASIN {asins} "
                        + "on our store {store}.\n\n"
                        + "Our units are genuine and were bought from an authorised source. "
                        + "We are happy to share invoices if that helps. If you agree the "
                        + "complaint was filed in error, could you please send a retraction to "
                        + "Amazon?\n\n"
                        + "Thank you for your time.\n\n{sender}"));

        list.add(new EmailTemplate(EmailTemplate.FOLLOW_UP,
                "Follow-up", "Day 3, 7 or 14 ·\u2002gentle nudge",
                "Following up - Amazon complaint {complaintId}",
                "Dear {owner} team,\n\n"
                        + "I am following up on my earlier message about Amazon complaint "
                        + "{complaintId} for ASIN {asins} on {store}. It has been {days} days "
                        + "and the listing is still blocked.\n\n"
                        + "If you need any documents from us, please let me know and I will "
                        + "send them the same day.\n\n"
                        + "Kind regards,\n{sender}"));

        list.add(new EmailTemplate(EmailTemplate.HOW_TO_SUBMIT,
                "How to submit", "After the owner agrees",
                "How to submit the retraction - complaint {complaintId}",
                "Dear {owner} team,\n\n"
                        + "Thank you for agreeing to retract complaint {complaintId}. Amazon "
                        + "only accepts a retraction that comes directly from the rights owner, "
                        + "so please:\n\n"
                        + "1. Email notice-retraction@amazon.com from the address you used for "
                        + "the complaint, or use the retraction tool in Brand Registry.\n"
                        + "2. Include the complaint ID {complaintId} and ASIN {asins}.\n"
                        + "3. State that the complaint was made in error.\n\n"
                        + "Many thanks again,\n{sender}"));

        list.add(new EmailTemplate(EmailTemplate.THANK_YOU,
                "Thank you", "Once the case is cleared",
                "Thank you - complaint {complaintId} is resolved",
                "Dear {owner} team,\n\n"
                        + "Amazon has now cleared complaint {complaintId} on {store}. Thank you "
                        + "for your quick help.\n\n"
                        + "Best regards,\n{sender}"));

        return list;
    }

    /** The template that best fits where the case is right now. */
    public static String suggestedKind(CaseStatus status) {
        switch (status) {
            case NEW:
                return EmailTemplate.FIRST_REQUEST;
            case REQUEST_SENT:
            case NO_REPLY:
            case REPLIED:
                return EmailTemplate.FOLLOW_UP;
            case AGREED:
            case RETRACTION_SENT:
                return EmailTemplate.HOW_TO_SUBMIT;
            default:
                return EmailTemplate.THANK_YOU;
        }
    }
}
