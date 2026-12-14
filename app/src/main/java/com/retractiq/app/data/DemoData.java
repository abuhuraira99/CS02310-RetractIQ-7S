package com.retractiq.app.data;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.TimelineEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Adds six sample cases with past dates, so the demo can show ages, due follow-ups and a
 * long timeline without waiting days. Every sample case is marked "Sample case" in its notes.
 * Only used from the Demo mode section of the Profile tab.
 */
public class DemoData {

    private static final long DAY = TimeUnit.DAYS.toMillis(1);

    private final CaseRepository cases = new CaseRepository();
    private final TimelineLog timeline = new TimelineLog();

    public Task<Void> addSampleCases() {
        List<Task<?>> writes = new ArrayList<>();
        writes.add(add("8812345670", "B0C1234567, B0D7654321", "Trademark", "Acme Books LLC",
                "brand@acmebooks.example", "PageTurner Books", CaseStatus.REQUEST_SENT, 9, 8));
        writes.add(add("7731004218", "B07XJ8C8F5", "Copyright", "Northwind Brands",
                "legal@northwind.example", "PageTurner Books", CaseStatus.AGREED, 12, 11));
        writes.add(add("6620118745", "B09K3LM2QZ", "Trademark", "Lumen Home Goods",
                "ip@lumenhome.example", "Corner Shelf", CaseStatus.REQUEST_SENT, 5, 4));
        writes.add(add("5519870332", "B08PQRS123", "Counterfeit", "Vertex Sports Co",
                "brandprotection@vertex.example", "Corner Shelf", CaseStatus.NEW, 1, -1));
        writes.add(add("4408761190", "B06TUV4567", "Trademark", "Bluefin Kitchen",
                "hello@bluefin.example", "PageTurner Books", CaseStatus.CLEARED, 21, 20));
        writes.add(add("3307650087", "B05WXY7890", "Patent", "Orbit Toys Inc",
                "legal@orbittoys.example", "Corner Shelf", CaseStatus.REFUSED, 30, 28));
        return Tasks.whenAll(writes);
    }

    private Task<?> add(String complaintId, String asins, String type, String owner, String email,
                        String store, CaseStatus status, int daysAgo, int requestDaysAgo) {
        long now = System.currentTimeMillis();
        CaseRecord c = new CaseRecord(complaintId, asins, type, owner, email, store, "Sample case for the demo.");
        c.setStatus(status.name());
        c.setCreatedAt(now - daysAgo * DAY);
        c.setUpdatedAt(now - Math.max(0, requestDaysAgo - 2) * DAY);
        if (requestDaysAgo >= 0) c.setRequestSentAt(now - requestDaysAgo * DAY);
        if (status.isClosed()) c.setClosedAt(now - 1 * DAY);

        return cases.add(c).addOnSuccessListener(doc -> {
            String id = doc.getId();
            log(id, CaseStatus.NEW, "Case logged", type + " complaint from " + owner, now - daysAgo * DAY);
            if (requestDaysAgo >= 0) {
                log(id, CaseStatus.REQUEST_SENT, "Request sent", "Template: First request", now - requestDaysAgo * DAY);
            }
            if (status == CaseStatus.AGREED || status == CaseStatus.CLEARED) {
                log(id, CaseStatus.REPLIED, "Replied", "Owner asked for an invoice", now - (requestDaysAgo - 4) * DAY);
                log(id, CaseStatus.AGREED, "Agreed", "Send the 'How to submit' template next", now - (requestDaysAgo - 6) * DAY);
            }
            if (status == CaseStatus.CLEARED) {
                log(id, CaseStatus.RETRACTION_SENT, "Retraction sent", "Check Account Health in about 3 days", now - 6 * DAY);
                log(id, CaseStatus.CLEARED, "Cleared", "Outcome added to the shared directory", now - DAY);
            }
            if (status == CaseStatus.REFUSED) {
                log(id, CaseStatus.REPLIED, "Replied", "Owner asked us to stop selling", now - 20 * DAY);
                log(id, CaseStatus.REFUSED, "Refused", "Consider a Plan of Action or appeal", now - DAY);
            }
        });
    }

    private void log(String caseId, CaseStatus status, String title, String note, long when) {
        TimelineEvent e = new TimelineEvent(status.name(), title, note);
        e.setTimestamp(when);
        timeline.add(caseId, e);
    }
}
