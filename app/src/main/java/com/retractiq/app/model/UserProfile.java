package com.retractiq.app.model;

/**
 * The signed-in user's profile, stored in Firestore at users/{uid}.
 * Created on sign up, read on the Profile tab, updated on Edit Profile and deleted
 * together with the account.
 */
public class UserProfile {

    private String fullName;
    private String email;
    private String company;    // agency or store brand, used in email signatures
    private String role;       // "Reseller" or "Agency"
    private long createdAt;

    /** Empty constructor required by Firestore. */
    public UserProfile() {
    }

    public UserProfile(String fullName, String email, String company, String role) {
        this.fullName = fullName;
        this.email = email;
        this.company = company;
        this.role = role;
        this.createdAt = System.currentTimeMillis();
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
