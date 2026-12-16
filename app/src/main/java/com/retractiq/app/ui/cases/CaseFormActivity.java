package com.retractiq.app.ui.cases;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.retractiq.app.R;
import com.retractiq.app.data.CaseRepository;
import com.retractiq.app.data.OwnerDirectory;
import com.retractiq.app.data.TimelineLog;
import com.retractiq.app.logic.InputRules;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.RightsOwner;
import com.retractiq.app.model.TimelineEvent;
import com.retractiq.app.ui.common.Motion;

/**
 * One screen for both CREATE and UPDATE.
 *
 * - Opened with no extras: an empty form, saving adds a new Firestore document.
 * - Opened with EXTRA_CASE_ID: the edit screen. Every field arrives pre-filled through the
 *   Intent (getStringExtra, Lab 8) and saving overwrites the existing document.
 */
public class CaseFormActivity extends AppCompatActivity {

    public static final String EXTRA_CASE_ID = "case_id";
    public static final String EXTRA_COMPLAINT_ID = "complaint_id";
    public static final String EXTRA_ASINS = "asins";
    public static final String EXTRA_TYPE = "type";
    public static final String EXTRA_OWNER = "owner";
    public static final String EXTRA_OWNER_EMAIL = "owner_email";
    public static final String EXTRA_STORE = "store";
    public static final String EXTRA_NOTES = "notes";
    public static final String EXTRA_STATUS = "status";
    public static final String EXTRA_CREATED = "created_at";
    public static final String EXTRA_REQUEST_SENT = "request_sent_at";
    public static final String EXTRA_CLOSED = "closed_at";

    private static final String[] TYPES = {"Trademark", "Copyright", "Counterfeit", "Patent"};

    private TextInputLayout layoutComplaintId, layoutAsins, layoutType, layoutOwner,
            layoutOwnerEmail, layoutStore;
    private TextInputEditText inputComplaintId, inputAsins, inputOwner, inputOwnerEmail,
            inputStore, inputNotes;
    private MaterialAutoCompleteTextView inputType;
    private View ownerHint, ownerHintRing;
    private TextView ownerHintText;
    private MaterialButton btnSave;

    private String editingId; // null when adding a new case
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable pendingLookup;

    /** Builds the Intent that opens this screen as an edit screen, pre-filled with a case. */
    public static Intent editIntent(android.content.Context context, CaseRecord c) {
        Intent i = new Intent(context, CaseFormActivity.class);
        i.putExtra(EXTRA_CASE_ID, c.getId());
        i.putExtra(EXTRA_COMPLAINT_ID, c.getComplaintId());
        i.putExtra(EXTRA_ASINS, c.getAsins());
        i.putExtra(EXTRA_TYPE, c.getType());
        i.putExtra(EXTRA_OWNER, c.getOwnerName());
        i.putExtra(EXTRA_OWNER_EMAIL, c.getOwnerEmail());
        i.putExtra(EXTRA_STORE, c.getStoreName());
        i.putExtra(EXTRA_NOTES, c.getNotes());
        i.putExtra(EXTRA_STATUS, c.getStatus());
        i.putExtra(EXTRA_CREATED, c.getCreatedAt());
        i.putExtra(EXTRA_REQUEST_SENT, c.getRequestSentAt());
        i.putExtra(EXTRA_CLOSED, c.getClosedAt());
        return i;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_case_form);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        layoutComplaintId = findViewById(R.id.layoutComplaintId);
        layoutAsins = findViewById(R.id.layoutAsins);
        layoutType = findViewById(R.id.layoutType);
        layoutOwner = findViewById(R.id.layoutOwner);
        layoutOwnerEmail = findViewById(R.id.layoutOwnerEmail);
        layoutStore = findViewById(R.id.layoutStore);
        inputComplaintId = findViewById(R.id.inputComplaintId);
        inputAsins = findViewById(R.id.inputAsins);
        inputType = findViewById(R.id.inputType);
        inputOwner = findViewById(R.id.inputOwner);
        inputOwnerEmail = findViewById(R.id.inputOwnerEmail);
        inputStore = findViewById(R.id.inputStore);
        inputNotes = findViewById(R.id.inputNotes);
        ownerHint = findViewById(R.id.ownerHint);
        ownerHintRing = findViewById(R.id.ownerHintRing);
        ownerHintText = findViewById(R.id.ownerHintText);
        btnSave = findViewById(R.id.btnSave);

        // Dropdown of complaint types
        inputType.setAdapter(new ArrayAdapter<>(this, R.layout.item_dropdown, TYPES));
        inputType.setText(TYPES[0], false);

        editingId = getIntent().getStringExtra(EXTRA_CASE_ID);
        if (editingId != null) prefillFromIntent();

        clearOnType(inputComplaintId, layoutComplaintId);
        clearOnType(inputAsins, layoutAsins);
        clearOnType(inputOwnerEmail, layoutOwnerEmail);
        clearOnType(inputStore, layoutStore);
        inputOwner.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                layoutOwner.setError(null);
                lookUpOwnerSoon(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        btnSave.setOnClickListener(v -> save());
        Motion.riseIn(findViewById(R.id.formTitle), findViewById(R.id.formSub),
                findViewById(R.id.groupComplaint), findViewById(R.id.groupOwner),
                findViewById(R.id.groupNotes));
    }

    /** UPDATE: the edit screen opens filled with the case's current values. */
    private void prefillFromIntent() {
        Intent i = getIntent();
        ((TextView) findViewById(R.id.formTitle)).setText(R.string.form_edit_title);
        ((TextView) findViewById(R.id.formSub)).setText("Change what was wrong and save.");
        btnSave.setText(R.string.save_changes);
        inputComplaintId.setText(i.getStringExtra(EXTRA_COMPLAINT_ID));
        inputAsins.setText(i.getStringExtra(EXTRA_ASINS));
        String type = i.getStringExtra(EXTRA_TYPE);
        if (type != null) inputType.setText(type, false);
        inputOwner.setText(i.getStringExtra(EXTRA_OWNER));
        inputOwnerEmail.setText(i.getStringExtra(EXTRA_OWNER_EMAIL));
        inputStore.setText(i.getStringExtra(EXTRA_STORE));
        inputNotes.setText(i.getStringExtra(EXTRA_NOTES));
    }

    /** Waits until the user stops typing for 350 ms, then asks the shared directory. */
    private void lookUpOwnerSoon(String name) {
        if (pendingLookup != null) handler.removeCallbacks(pendingLookup);
        if (name.trim().length() < 3) {
            ownerHint.setVisibility(View.GONE);
            return;
        }
        pendingLookup = () -> new OwnerDirectory().get(name).addOnSuccessListener(doc -> {
            if (isFinishing()) return;
            RightsOwner owner = doc.exists() ? OwnerDirectory.fromSnapshot(doc) : null;
            showOwnerHint(owner);
        });
        handler.postDelayed(pendingLookup, 350);
    }

    private void showOwnerHint(RightsOwner owner) {
        int colorRes;
        if (owner == null || owner.getCases() == 0) {
            ownerHintText.setText("New to the directory. Your outcome will be the first.");
            colorRes = R.color.ink_3;
        } else {
            int rate = owner.getRetractionRate();
            ownerHintText.setText(owner.getCases() + " cases ·\u2002" + rate + "% retracted ·\u2002~"
                    + Math.round(owner.getAverageReplyDays()) + " days");
            colorRes = rate >= 60 ? R.color.status_cleared : rate >= 30 ? R.color.status_replied : R.color.status_refused;
        }
        com.retractiq.app.ui.common.Tags.marker(ownerHintRing, ContextCompat.getColor(this, colorRes), true);
        if (ownerHint.getVisibility() != View.VISIBLE) {
            ownerHint.setVisibility(View.VISIBLE);
            ownerHint.setAlpha(0f);
            ownerHint.setTranslationY(-8f);
            ownerHint.animate().alpha(1f).translationY(0f).setDuration(220).start();
        }
    }

    private boolean validate() {
        boolean ok = true;
        View firstError = null;
        if (!InputRules.isComplaintId(text(inputComplaintId))) {
            layoutComplaintId.setError("Complaint IDs are 6 to 15 digits");
            firstError = layoutComplaintId;
            ok = false;
        }
        if (!InputRules.areValidAsins(text(inputAsins))) {
            layoutAsins.setError("Each ASIN is 10 letters or digits, e.g. B0C1234567");
            if (firstError == null) firstError = layoutAsins;
            ok = false;
        }
        if (text(inputOwner).length() < 2) {
            layoutOwner.setError("Who filed the complaint?");
            if (firstError == null) firstError = layoutOwner;
            ok = false;
        }
        if (!InputRules.isEmail(text(inputOwnerEmail))) {
            layoutOwnerEmail.setError("The request is sent to this address");
            if (firstError == null) firstError = layoutOwnerEmail;
            ok = false;
        }
        if (text(inputStore).isEmpty()) {
            layoutStore.setError("Which of your stores is affected?");
            if (firstError == null) firstError = layoutStore;
            ok = false;
        }
        if (firstError != null) {
            Motion.shake(firstError);
            firstError.requestFocus();
            Toast.makeText(this, "Please fix the highlighted fields", Toast.LENGTH_SHORT).show();
        }
        return ok;
    }

    private void save() {
        if (!validate()) return;
        CaseRecord record = new CaseRecord(text(inputComplaintId), text(inputAsins).toUpperCase(),
                inputType.getText().toString(), text(inputOwner), text(inputOwnerEmail),
                text(inputStore), text(inputNotes));
        btnSave.setEnabled(false);

        CaseRepository repo = new CaseRepository();
        if (editingId == null) {
            // CREATE
            repo.add(record)
                    .addOnSuccessListener(doc -> {
                        new TimelineLog().add(doc.getId(), new TimelineEvent(CaseStatus.NEW.name(),
                                "Case logged", record.getType() + " complaint from " + record.getOwnerName()));
                        Toast.makeText(this, "Case saved", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnSave.setEnabled(true);
                        Toast.makeText(this, "Could not save: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } else {
            // UPDATE: keep the status and dates the case already had
            Intent i = getIntent();
            record.setId(editingId);
            record.setStatus(i.getStringExtra(EXTRA_STATUS));
            record.setCreatedAt(i.getLongExtra(EXTRA_CREATED, record.getCreatedAt()));
            record.setRequestSentAt(i.getLongExtra(EXTRA_REQUEST_SENT, 0));
            record.setClosedAt(i.getLongExtra(EXTRA_CLOSED, 0));
            repo.update(record)
                    .addOnSuccessListener(v -> {
                        new TimelineLog().add(editingId, new TimelineEvent(record.getStatus(),
                                "Details edited", "Case details were updated"));
                        Toast.makeText(this, "Changes saved", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        btnSave.setEnabled(true);
                        Toast.makeText(this, "Could not update: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.screen_back_in, R.anim.screen_back_out);
    }

    private static String text(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private static void clearOnType(TextInputEditText field, TextInputLayout layout) {
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { layout.setError(null); }
            @Override public void afterTextChanged(Editable s) { }
        });
    }
}
