package com.retractiq.app.ui.owners;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.retractiq.app.R;
import com.retractiq.app.data.CaseRepository;
import com.retractiq.app.data.OwnerDirectory;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.RightsOwner;
import com.retractiq.app.ui.cases.CaseAdapter;
import com.retractiq.app.ui.cases.CaseDetailActivity;
import com.retractiq.app.ui.common.Motion;
import com.retractiq.app.ui.common.Postmark;

import java.util.ArrayList;
import java.util.List;

/**
 * One rights owner. The name comes through the Intent (getStringExtra). The shared numbers
 * are watched live; "Your cases" is a Firestore query with whereEqualTo("ownerName", ...).
 */
public class OwnerDetailActivity extends AppCompatActivity {

    public static final String EXTRA_OWNER_NAME = "owner_name";

    private String ownerName;
    private ListenerRegistration listener;
    private boolean counted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_detail);

        ownerName = getIntent().getStringExtra(EXTRA_OWNER_NAME);
        if (ownerName == null) {
            finish();
            return;
        }
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        ((TextView) findViewById(R.id.ownerTitle)).setText(ownerName);
        OwnerAdapter.loadMonogram(findViewById(R.id.detailMonogram), ownerName);
        Motion.riseIn(findViewById(R.id.ownerCard));

        listener = new OwnerDirectory().listenOne(ownerName, (doc, error) -> {
            if (error != null || doc == null) return;
            showStats(doc);
        });
        loadHistory();
    }

    private void showStats(DocumentSnapshot doc) {
        RightsOwner owner = doc.exists() ? OwnerDirectory.fromSnapshot(doc) : null;
        TextView rate = findViewById(R.id.statRate);
        TextView days = findViewById(R.id.statDays);
        TextView cases = findViewById(R.id.statCases);
        TextView behaviour = findViewById(R.id.ownerBehaviour);
        TextView sentence = findViewById(R.id.statSentence);
        View postmark = findViewById(R.id.ownerPostmark);

        if (owner == null || owner.getCases() == 0) {
            rate.setText("--");
            days.setText("--");
            cases.setText("0");
            behaviour.setText("No data yet");
            sentence.setText("No closed cases have been shared for this owner yet. Close one of yours to add the first.");
            Postmark.bind(postmark, ContextCompat.getColor(this, R.color.perforation), "RATE", "--", "NO DATA");
            return;
        }

        int r = owner.getRetractionRate();
        long avg = Math.round(owner.getAverageReplyDays());
        behaviour.setText(owner.getBehaviourLabel());
        if (!counted) {
            // Numbers count up the first time the screen opens
            Motion.countUp(rate, r, "%");
            Motion.countUp(days, (int) avg, "d");
            Motion.countUp(cases, (int) owner.getCases(), "");
            Motion.stamp(postmark, -8f);
            counted = true;
        } else {
            rate.setText(r + "%");
            days.setText(avg + "d");
            cases.setText(String.valueOf(owner.getCases()));
        }
        sentence.setText(owner.getRetracted() + " of " + owner.getCases()
                + " reported cases ended in a retraction, after about " + avg + " days on average.");
        Postmark.bind(postmark, ContextCompat.getColor(this, OwnerAdapter.rateColorRes(r)),
                "RATE", r + "%", owner.getCases() + " CASES");
    }

    /** The user's own cases against this owner: a filtered Firestore query. */
    private void loadHistory() {
        RecyclerView recycler = findViewById(R.id.recyclerHistory);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        CaseAdapter adapter = new CaseAdapter(record -> {
            Intent i = new Intent(this, CaseDetailActivity.class);
            i.putExtra(CaseDetailActivity.EXTRA_CASE_ID, record.getId());
            i.putExtra(CaseDetailActivity.EXTRA_OWNER, record.getOwnerName());
            startActivity(i);
        }, null);
        recycler.setAdapter(adapter);

        new CaseRepository().findByOwner(ownerName).addOnSuccessListener(snapshot -> {
            List<CaseRecord> list = new ArrayList<>();
            for (DocumentSnapshot doc : snapshot.getDocuments()) {
                CaseRecord c = CaseRepository.fromSnapshot(doc);
                if (c != null) list.add(c);
            }
            adapter.setItems(list);
            findViewById(R.id.historyEmpty).setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.screen_back_in, R.anim.screen_back_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (listener != null) listener.remove();
    }
}
