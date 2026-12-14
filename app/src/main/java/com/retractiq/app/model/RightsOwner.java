package com.retractiq.app.model;

import com.google.firebase.firestore.Exclude;

/**
 * One entry of the shared rights-owner directory, stored in Firestore at owners/{key}.
 *
 * Only the owner's public name and counts live here. Seller names, ASINs, complaint IDs and
 * email addresses never leave the phone, so the directory is anonymous.
 */
public class RightsOwner {

    private String key;            // document id, made by OwnerKey.from(name)
    private String displayName;    // e.g. "Acme Books LLC"
    private long cases;            // closed cases reported by all users
    private long retracted;        // how many of those ended in a retraction
    private long replyDaysTotal;   // sum of days-to-close, used for the average
    private long updatedAt;

    /** Empty constructor required by Firestore. */
    public RightsOwner() {
    }

    public RightsOwner(String displayName, long cases, long retracted, long replyDaysTotal) {
        this.displayName = displayName;
        this.cases = cases;
        this.retracted = retracted;
        this.replyDaysTotal = replyDaysTotal;
        this.updatedAt = System.currentTimeMillis();
    }

    /** Retraction rate as a whole percentage (0 to 100). */
    @Exclude
    public int getRetractionRate() {
        if (cases <= 0) return 0;
        return (int) Math.round(retracted * 100.0 / cases);
    }

    /** Average number of days a case with this owner took to close. */
    @Exclude
    public double getAverageReplyDays() {
        if (cases <= 0) return 0;
        return (double) replyDaysTotal / cases;
    }

    /** A short word for how the owner usually behaves, based on the rate. */
    @Exclude
    public String getBehaviourLabel() {
        if (cases == 0) return "No data yet";
        int rate = getRetractionRate();
        if (rate >= 60) return "Cooperative";
        if (rate >= 30) return "Mixed";
        return "Hard to move";
    }

    @Exclude
    public String getKey() { return key; }
    @Exclude
    public void setKey(String key) { this.key = key; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public long getCases() { return cases; }
    public void setCases(long cases) { this.cases = cases; }

    public long getRetracted() { return retracted; }
    public void setRetracted(long retracted) { this.retracted = retracted; }

    public long getReplyDaysTotal() { return replyDaysTotal; }
    public void setReplyDaysTotal(long replyDaysTotal) { this.replyDaysTotal = replyDaysTotal; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
