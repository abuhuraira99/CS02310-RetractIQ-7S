package com.retractiq.app.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.retractiq.app.model.UserProfile;

import java.util.Map;

/**
 * Full CRUD on the user's profile document in Firestore: users/{uid} (Lab 11).
 * Create on Sign Up, read on the Profile tab, update on Edit Profile, delete with the account.
 */
public class UserRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private DocumentReference doc(String uid) {
        return db.collection("users").document(uid);
    }

    public Task<Void> create(String uid, UserProfile profile) {
        return doc(uid).set(profile);
    }

    public Task<DocumentSnapshot> get(String uid) {
        return doc(uid).get();
    }

    public Task<Void> update(String uid, Map<String, Object> fields) {
        return doc(uid).update(fields);
    }

    public Task<Void> delete(String uid) {
        return doc(uid).delete();
    }
}
