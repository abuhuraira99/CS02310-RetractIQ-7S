package com.retractiq.app.model;

/**
 * One line of a case's activity log, stored in the Firebase Realtime Database at
 * timeline/{uid}/{caseId}/{pushId}. Every status change and every email adds an event.
 */
public class TimelineEvent {

    private String status;    // CaseStatus name at the time of the event
    private String title;     // short line, e.g. "Request sent"
    private String note;      // optional detail, e.g. "Template: First request"
    private long timestamp;   // epoch millis

    /** Empty constructor required by the Realtime Database. */
    public TimelineEvent() {
    }

    public TimelineEvent(String status, String title, String note) {
        this.status = status;
        this.title = title;
        this.note = note;
        this.timestamp = System.currentTimeMillis();
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
