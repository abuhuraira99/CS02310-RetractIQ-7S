package com.retractiq.app.logic;

import android.content.Context;

import com.google.android.gms.tasks.Task;
import com.retractiq.app.data.CaseRepository;
import com.retractiq.app.data.OwnerDirectory;
import com.retractiq.app.data.TimelineLog;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.TimelineEvent;
import com.retractiq.app.reminders.FollowUpScheduler;

import java.util.HashMap;
import java.util.Map;

/**
 * Everything that has to happen when a case moves to a new status, in one place:
 *
 *  1. check the move is allowed (StatusRules)
 *  2. update the case in Firestore (status and its dates)
 *  3. add a line to the timeline in the Realtime Database
 *  4. plan or cancel the follow-up reminders (WorkManager)
 *  5. if the case just closed, add its outcome to the shared owner directory
 */
public class CaseActions {

    private final Context context;
    private final CaseRepository cases = new CaseRepository();
    private final TimelineLog timeline = new TimelineLog();
    private final OwnerDirectory directory = new OwnerDirectory();

    public CaseActions(Context context) {
        this.context = context.getApplicationContext();
    }

    /** Returns the Firestore task, or null if the move is not allowed. */
    public Task<Void> changeStatus(CaseRecord record, CaseStatus to) {
        CaseStatus from = record.getStatusEnum();
        if (!StatusRules.canMove(from, to)) return null;

        long now = System.currentTimeMillis();
        Map<String, Object> fields = new HashMap<>();
        fields.put("status", to.name());
        if (to == CaseStatus.REQUEST_SENT && record.getRequestSentAt() == 0) {
            fields.put("requestSentAt", now);
            record.setRequestSentAt(now);
        }
        if (to.isClosed()) {
            fields.put("closedAt", now);
            record.setClosedAt(now);
        } else if (record.getClosedAt() > 0) {
            fields.put("closedAt", 0L); // re-opened from "No reply"
            record.setClosedAt(0);
        }
        record.setStatus(to.name());

        timeline.add(record.getId(), new TimelineEvent(to.name(), to.getLabel(),
                noteFor(to)));

        // Reminders only make sense while we are waiting for the owner to answer
        if (to == CaseStatus.REQUEST_SENT) {
            FollowUpScheduler.schedule(context, record.getId(), record.getOwnerName());
        } else {
            FollowUpScheduler.cancel(context, record.getId());
        }

        // A closed case feeds the shared directory: cleared counts as retracted
        if (to.isClosed()) {
            directory.recordOutcome(record.getOwnerName(), to == CaseStatus.CLEARED,
                    record.getAgeDays());
        }

        return cases.updateFields(record.getId(), fields);
    }

    /** Logs that an email was opened from a template. */
    public void logEmail(CaseRecord record, String templateName) {
        timeline.add(record.getId(), new TimelineEvent(record.getStatus(),
                "Email drafted", "Template: " + templateName + " to " + record.getOwnerEmail()));
    }

    private String noteFor(CaseStatus to) {
        switch (to) {
            case REQUEST_SENT: return "Follow-ups planned for day 3, 7 and 14";
            case REPLIED: return "Owner answered, reminders stopped";
            case AGREED: return "Send the 'How to submit' template next";
            case RETRACTION_SENT: return "Check Account Health in about 3 days";
            case CLEARED: return "Outcome added to the shared directory";
            case REFUSED: return "Consider a Plan of Action or appeal";
            case NO_REPLY: return "No answer after day 14";
            default: return "";
        }
    }
}
