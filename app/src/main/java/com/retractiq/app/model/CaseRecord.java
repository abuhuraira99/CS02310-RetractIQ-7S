package com.retractiq.app.model;

import com.google.firebase.firestore.Exclude;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * The main entity of the app: one intellectual-property complaint that a seller is trying to
 * get retracted. Stored in Firestore at users/{uid}/cases/{id}.
 *
 * Firestore needs an empty constructor plus a getter and setter for every field so it can
 * turn a document into an object (toObject) and back. Getters marked @Exclude are worked out
 * from other fields and are never written to the database.
 */
public class CaseRecord {

    private static final long DAY_MS = TimeUnit.DAYS.toMillis(1);

    private String id;            // Firestore document id (not stored inside the document)
    private String complaintId;   // Amazon complaint ID, e.g. 1234567890
    private String asins;         // one or more ASINs, comma separated
    private String type;          // Trademark, Copyright, Counterfeit or Patent
    private String ownerName;     // rights owner who filed the complaint
    private String ownerEmail;    // where the retraction request is sent
    private String storeName;     // seller's store the complaint is on
    private String notes;         // free text
    private String status;        // CaseStatus name, e.g. "REQUEST_SENT"
    private long createdAt;       // when the case was logged (epoch millis)
    private long updatedAt;       // last change
    private long requestSentAt;   // when the first request was sent, 0 if not yet
    private long closedAt;        // when it was cleared or refused, 0 if still open

    /** Empty constructor required by Firestore. */
    public CaseRecord() {
    }

    public CaseRecord(String complaintId, String asins, String type, String ownerName,
                      String ownerEmail, String storeName, String notes) {
        this.complaintId = complaintId;
        this.asins = asins;
        this.type = type;
        this.ownerName = ownerName;
        this.ownerEmail = ownerEmail;
        this.storeName = storeName;
        this.notes = notes;
        this.status = CaseStatus.NEW.name();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;
    }

    // ---------- worked-out values (not saved) ----------

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    @Exclude
    public CaseStatus getStatusEnum() {
        return CaseStatus.fromName(status);
    }

    /** How many whole days the case has been open (or was open, if closed). */
    @Exclude
    public int getAgeDays() {
        long end = closedAt > 0 ? closedAt : System.currentTimeMillis();
        return (int) Math.max(0, (end - createdAt) / DAY_MS);
    }

    /** Days since the request was sent, or -1 if no request has gone out yet. */
    @Exclude
    public int getDaysSinceRequest() {
        if (requestSentAt <= 0) return -1;
        return (int) Math.max(0, (System.currentTimeMillis() - requestSentAt) / DAY_MS);
    }

    /** The ASINs as a list, with empty entries removed. */
    @Exclude
    public List<String> getAsinList() {
        List<String> list = new ArrayList<>();
        if (asins == null) return list;
        for (String part : asins.split("[,\\s]+")) {
            if (!part.trim().isEmpty()) list.add(part.trim().toUpperCase());
        }
        return list;
    }

    // ---------- getters and setters (saved to Firestore) ----------

    public String getComplaintId() { return complaintId; }
    public void setComplaintId(String complaintId) { this.complaintId = complaintId; }

    public String getAsins() { return asins; }
    public void setAsins(String asins) { this.asins = asins; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public long getRequestSentAt() { return requestSentAt; }
    public void setRequestSentAt(long requestSentAt) { this.requestSentAt = requestSentAt; }

    public long getClosedAt() { return closedAt; }
    public void setClosedAt(long closedAt) { this.closedAt = closedAt; }
}
