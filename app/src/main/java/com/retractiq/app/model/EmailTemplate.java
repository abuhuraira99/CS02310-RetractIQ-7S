package com.retractiq.app.model;

/**
 * A ready-made email with placeholders such as {owner} and {complaintId}.
 * TemplateFiller swaps the placeholders for the real case details.
 */
public class EmailTemplate {

    public static final String FIRST_REQUEST = "FIRST_REQUEST";
    public static final String FOLLOW_UP = "FOLLOW_UP";
    public static final String HOW_TO_SUBMIT = "HOW_TO_SUBMIT";
    public static final String THANK_YOU = "THANK_YOU";

    private final String kind;
    private final String name;
    private final String when;      // short hint, e.g. "Day 0, first contact"
    private final String subject;
    private final String body;

    public EmailTemplate(String kind, String name, String when, String subject, String body) {
        this.kind = kind;
        this.name = name;
        this.when = when;
        this.subject = subject;
        this.body = body;
    }

    public String getKind() { return kind; }
    public String getName() { return name; }
    public String getWhen() { return when; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
}
