package com.retractiq.app.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.retractiq.app.model.CaseRecord;

import java.util.Map;

/**
 * Create, read, update and delete for the user's cases in Cloud Firestore (Labs 10 and 12).
 *
 * Every case lives under the signed-in user: users/{uid}/cases/{caseId}. The security rules
 * only let a user touch their own path, so one seller can never see another seller's cases.
 *
 * Each method returns the Firebase Task, and the screen that calls it adds
 * addOnSuccessListener / addOnFailureListener, the same pattern used in the labs.
 */
public class CaseRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private CollectionReference cases() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String uid = user != null ? user.getUid() : "signed-out";
        return db.collection("users").document(uid).collection("cases");
    }

    /** CREATE: Firestore picks a new document id. */
    public Task<DocumentReference> add(CaseRecord record) {
        return cases().add(record);
    }

    /** READ one case by id (used by the detail and edit screens). */
    public Task<DocumentSnapshot> get(String caseId) {
        return cases().document(caseId).get();
    }

    /**
     * READ all cases, newest first, with live updates (addSnapshotListener).
     * The returned registration must be removed in onDestroyView/onDestroy.
     */
    public ListenerRegistration listenAll(EventListener<QuerySnapshot> listener) {
        return cases().orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener(listener);
    }

    /** READ with a filter: the user's own cases against one rights owner. */
    public Task<QuerySnapshot> findByOwner(String ownerName) {
        return cases().whereEqualTo("ownerName", ownerName).get();
    }

    /** UPDATE the whole case after the edit form is saved. */
    public Task<Void> update(CaseRecord record) {
        record.setUpdatedAt(System.currentTimeMillis());
        return cases().document(record.getId()).set(record);
    }

    /** UPDATE only some fields, e.g. the status and its dates. */
    public Task<Void> updateFields(String caseId, Map<String, Object> fields) {
        fields.put("updatedAt", System.currentTimeMillis());
        return cases().document(caseId).update(fields);
    }

    /** DELETE the case. The screen asks for confirmation in an AlertDialog first. */
    public Task<Void> delete(String caseId) {
        return cases().document(caseId).delete();
    }

    /** Turns a Firestore document into a CaseRecord and keeps its id. */
    public static CaseRecord fromSnapshot(DocumentSnapshot doc) {
        CaseRecord record = doc.toObject(CaseRecord.class);
        if (record != null) record.setId(doc.getId());
        return record;
    }
}
