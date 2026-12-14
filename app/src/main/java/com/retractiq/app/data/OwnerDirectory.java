package com.retractiq.app.data;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;
import com.retractiq.app.logic.OwnerKey;
import com.retractiq.app.model.RightsOwner;

import java.util.HashMap;
import java.util.Map;

/**
 * The shared rights-owner directory in Firestore: owners/{key}.
 *
 * When any user closes a case, the owner's counters go up by one with FieldValue.increment,
 * so two phones closing cases at the same moment never overwrite each other. Every phone
 * listens with addSnapshotListener, so the numbers change live on all of them.
 */
public class OwnerDirectory {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private CollectionReference owners() {
        return db.collection("owners");
    }

    /** Live list, most reported owners first (a Firestore sort query). */
    public ListenerRegistration listenTop(EventListener<QuerySnapshot> listener) {
        return owners().orderBy("cases", Query.Direction.DESCENDING)
                .limit(100)
                .addSnapshotListener(listener);
    }

    /** Live stats of a single owner (owner detail screen). */
    public ListenerRegistration listenOne(String ownerName, EventListener<DocumentSnapshot> l) {
        return owners().document(OwnerKey.from(ownerName)).addSnapshotListener(l);
    }

    /** One-time read, used for the hint under the owner field of the case form. */
    public Task<DocumentSnapshot> get(String ownerName) {
        return owners().document(OwnerKey.from(ownerName)).get();
    }

    /**
     * Adds one closed case to the owner's numbers. Only the public owner name and counts are
     * sent: never the seller's name, ASINs, complaint IDs or email addresses.
     */
    public Task<Void> recordOutcome(String ownerName, boolean retracted, int daysToClose) {
        Map<String, Object> update = new HashMap<>();
        update.put("displayName", ownerName.trim());
        update.put("cases", FieldValue.increment(1));
        update.put("retracted", FieldValue.increment(retracted ? 1 : 0));
        update.put("replyDaysTotal", FieldValue.increment(Math.max(daysToClose, 0)));
        update.put("updatedAt", System.currentTimeMillis());
        return owners().document(OwnerKey.from(ownerName)).set(update, SetOptions.merge());
    }

    /** Turns a Firestore document into a RightsOwner and keeps its key. */
    public static RightsOwner fromSnapshot(DocumentSnapshot doc) {
        RightsOwner owner = doc.toObject(RightsOwner.class);
        if (owner != null) owner.setKey(doc.getId());
        return owner;
    }

    /**
     * A brand-new directory has no data, which makes the first demo look empty. If the
     * collection is empty, write a few sample owners in one batch. The demo script and the
     * report both say these numbers are sample data.
     */
    public void seedIfEmpty() {
        owners().limit(1).get().addOnSuccessListener(snapshot -> {
            if (!snapshot.isEmpty()) return;
            WriteBatch batch = db.batch();
            addSample(batch, new RightsOwner("Acme Books LLC", 12, 7, 46));
            addSample(batch, new RightsOwner("Northwind Brands", 18, 13, 61));
            addSample(batch, new RightsOwner("Lumen Home Goods", 9, 2, 88));
            addSample(batch, new RightsOwner("Vertex Sports Co", 15, 9, 70));
            addSample(batch, new RightsOwner("Bluefin Kitchen", 6, 5, 17));
            addSample(batch, new RightsOwner("Orbit Toys Inc", 11, 3, 104));
            addSample(batch, new RightsOwner("Kestrel Audio", 7, 4, 31));
            addSample(batch, new RightsOwner("Harbor Pet Supply", 5, 1, 58));
            batch.commit();
        });
    }

    private void addSample(WriteBatch batch, RightsOwner owner) {
        batch.set(owners().document(OwnerKey.from(owner.getDisplayName())), owner);
    }
}
