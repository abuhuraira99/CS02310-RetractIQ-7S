package com.retractiq.app.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.retractiq.app.model.TimelineEvent;

/**
 * The activity log of each case, kept in the Firebase Realtime Database (Lab 9).
 *
 * Path: timeline/{uid}/{caseId}/{pushId}. push() makes a unique, time-ordered key, so new
 * events never replace old ones. The detail screen listens with a ValueEventListener and
 * redraws the timeline whenever an event is added.
 */
public class TimelineLog {

    private DatabaseReference caseRef(String caseId) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = user != null ? user.getUid() : "signed-out";
        return FirebaseDatabase.getInstance().getReference("timeline").child(uid).child(caseId);
    }

    /** Adds one event at the end of the case's log. */
    public Task<Void> add(String caseId, TimelineEvent event) {
        return caseRef(caseId).push().setValue(event);
    }

    /**
     * All events of a case, oldest first. The screen keeps this Query, calls
     * addValueEventListener on it in onCreate and removeEventListener on the same object in
     * onDestroy, so no listener is left running after the screen closes.
     */
    public Query eventsQuery(String caseId) {
        return caseRef(caseId).orderByChild("timestamp");
    }

    /** Removes the whole log when its case is deleted. */
    public Task<Void> deleteAll(String caseId) {
        return caseRef(caseId).removeValue();
    }
}
