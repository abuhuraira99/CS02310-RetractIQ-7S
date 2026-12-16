package com.retractiq.app.ui.cases;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.retractiq.app.R;
import com.retractiq.app.data.CaseRepository;
import com.retractiq.app.data.OwnerDirectory;
import com.retractiq.app.data.TimelineLog;
import com.retractiq.app.logic.CaseActions;
import com.retractiq.app.logic.StatusRules;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.RightsOwner;
import com.retractiq.app.model.TimelineEvent;
import com.retractiq.app.reminders.FollowUpScheduler;
import com.retractiq.app.ui.common.DateText;
import com.retractiq.app.ui.common.Motion;
import com.retractiq.app.ui.common.Tags;
import com.retractiq.app.logic.FollowUpMath;
import com.google.android.material.button.MaterialButton;
import com.retractiq.app.ui.common.Stepper;
import com.retractiq.app.ui.owners.OwnerDetailActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Detail of one case. The case id arrives through the Intent (Lab 8); the case is read from
 * Firestore in onResume (Lab 4 lifecycle), so it is fresh again after coming back from the
 * edit screen. The timeline is read live from the Realtime Database (Lab 9).
 *
 * From here the user can write an email, move the case to an allowed next status,
 * edit it (UPDATE) or delete it after confirming (DELETE).
 */
public class CaseDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CASE_ID = "case_id";
    public static final String EXTRA_OWNER = "owner_name";

    private String caseId;
    private CaseRecord record;
    private boolean firstShow = true;

    private View scroll, loading, postmark, notesTitle;
    private TextView owner, meta, statusText, complaintId, stepCaption, ownerStats, notes, timelineEmpty;
    private ChipGroup asinChips, actionChips;
    private LinearLayout stepRow;
    private TimelineAdapter timelineAdapter;

    private Query timelineQuery;
    private ValueEventListener timelineListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_case_detail);

        caseId = getIntent().getStringExtra(EXTRA_CASE_ID);
        if (caseId == null) {
            Toast.makeText(this, "Case not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_case_detail);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (record == null) return true;
            if (item.getItemId() == R.id.action_edit) {
                startActivity(CaseFormActivity.editIntent(this, record));
                overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
            } else if (item.getItemId() == R.id.action_delete) {
                confirmDelete();
            }
            return true;
        });
        // The owner name passed from the list shows in the bar while the case loads
        String ownerFromList = getIntent().getStringExtra(EXTRA_OWNER);
        toolbar.setTitle(ownerFromList == null ? "Case" : ownerFromList);

        scroll = findViewById(R.id.detailScroll);
        loading = findViewById(R.id.detailLoading);
        postmark = findViewById(R.id.detailPostmark);
        owner = findViewById(R.id.detailOwner);
        meta = findViewById(R.id.detailMeta);
        statusText = findViewById(R.id.detailStatus);
        complaintId = findViewById(R.id.detailComplaintId);
        stepRow = findViewById(R.id.stepRow);
        stepCaption = findViewById(R.id.stepCaption);
        asinChips = findViewById(R.id.detailAsins);
        actionChips = findViewById(R.id.actionChips);
        ownerStats = findViewById(R.id.ownerStats);
        notes = findViewById(R.id.detailNotes);
        notesTitle = findViewById(R.id.notesTitle);
        timelineEmpty = findViewById(R.id.timelineEmpty);

        RecyclerView timeline = findViewById(R.id.recyclerTimeline);
        timeline.setLayoutManager(new LinearLayoutManager(this));
        timelineAdapter = new TimelineAdapter();
        timeline.setAdapter(timelineAdapter);

        findViewById(R.id.btnWriteEmail).setOnClickListener(v -> {
            if (record == null) return;
            Intent i = new Intent(this, TemplatePickerActivity.class);
            TemplatePickerActivity.putCase(i, record);
            startActivity(i);
            overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
        });
        findViewById(R.id.btnCopyId).setOnClickListener(v -> copyComplaintId());
        findViewById(R.id.ownerRow).setOnClickListener(v -> {
            if (record == null) return;
            Intent i = new Intent(this, OwnerDetailActivity.class);
            i.putExtra(OwnerDetailActivity.EXTRA_OWNER_NAME, record.getOwnerName());
            startActivity(i);
            overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
        });

        listenToTimeline();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCase(); // fresh data every time the screen comes back (e.g. after editing)
    }

    private void loadCase() {
        new CaseRepository().get(caseId)
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        Toast.makeText(this, "This case was deleted", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    try {
                        record = CaseRepository.fromSnapshot(doc);
                        render();
                    } catch (RuntimeException e) {
                        Toast.makeText(this, "This case could not be read", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Could not load the case", Toast.LENGTH_SHORT).show());
    }

    private void render() {
        loading.setVisibility(View.GONE);
        if (scroll.getVisibility() != View.VISIBLE) {
            scroll.setVisibility(View.VISIBLE);
            Motion.riseIn(findViewById(R.id.detailCard), findViewById(R.id.btnWriteEmail),
                    findViewById(R.id.actionChips), findViewById(R.id.ownerRow));
        }

        CaseStatus status = record.getStatusEnum();
        ((MaterialToolbar) findViewById(R.id.toolbar)).setTitle("Case");
        owner.setText(record.getOwnerName());
        meta.setText(record.getType() + " ·\u2002" + record.getStoreName());
        long changed = record.getUpdatedAt() > 0 ? record.getUpdatedAt() : record.getCreatedAt();
        statusText.setText("updated " + DateText.shortDate(changed));
        complaintId.setText("CMP " + record.getComplaintId());
        Tags.bindStack(postmark, status);
        Tags.bindPrice(findViewById(R.id.detailPrice), "", Tags.agePrice(record.getAgeDays()), "");
        // The signature move: the new status tag drops onto the stack
        if (firstShow) Motion.dropTag(postmark.findViewById(R.id.tagFront));
        firstShow = false;

        // The main action is label yellow only while a follow-up is due
        MaterialButton write = findViewById(R.id.btnWriteEmail);
        boolean due = FollowUpMath.isDue(record);
        write.setText(due ? "Send day " + FollowUpMath.reachedDay(record.getDaysSinceRequest())
                + " follow-up" : getString(R.string.write_email));
        write.setBackgroundTintList(androidx.core.content.ContextCompat.getColorStateList(this,
                due ? R.color.btn_signal_bg : R.color.btn_primary_bg));
        int writeText = getColor(due ? R.color.ink : R.color.label);
        write.setTextColor(writeText);
        write.setIconTint(android.content.res.ColorStateList.valueOf(writeText));

        // Facts the header does not already show: dates of the two key events and what comes next
        ((TextView) findViewById(R.id.stubFiled)).setText(DateText.shortDate(record.getCreatedAt()));
        ((TextView) findViewById(R.id.stubAge)).setText(record.getRequestSentAt() > 0
                ? DateText.shortDate(record.getRequestSentAt()) : "Not yet");
        ((TextView) findViewById(R.id.stubAsins)).setText(nextFollowUp(record));
        ((TextView) findViewById(R.id.stubType)).setText(record.getAsinList().size() == 1
                ? "1 ASIN" : record.getAsinList().size() + " ASINs");

        Stepper.build(stepRow, status);
        stepCaption.setText(Stepper.caption(status));

        asinChips.removeAllViews();
        for (String asin : record.getAsinList()) {
            Chip chip = new Chip(this);
            chip.setText(asin);
            chip.setCheckable(false);
            chip.setClickable(false);
            chip.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(this, R.font.redhat_mono_regular));
            chip.setChipBackgroundColorResource(R.color.label_field);
            chip.setChipStrokeColorResource(R.color.rule_strong);
            chip.setTextColor(getColor(R.color.ink));
            asinChips.addView(chip);
        }

        boolean hasNotes = record.getNotes() != null && !record.getNotes().trim().isEmpty();
        notes.setText(hasNotes ? record.getNotes() : "");
        notes.setVisibility(hasNotes ? View.VISIBLE : View.GONE);
        notesTitle.setVisibility(hasNotes ? View.VISIBLE : View.GONE);

        buildActions(status);
        loadOwnerStats();
    }

    /** "Due now", "In 2 days", "None left" or a dash when no follow-up applies. */
    private static String nextFollowUp(CaseRecord record) {
        if (record.getStatusEnum() != CaseStatus.REQUEST_SENT) return "-";
        if (FollowUpMath.isDue(record)) return "Due now";
        int next = FollowUpMath.daysToNext(record.getDaysSinceRequest());
        if (next < 0) return "None left";
        return next == 1 ? "Tomorrow" : "In " + next + " days";
    }

    /** One chip per allowed next status (from StatusRules). */
    private void buildActions(CaseStatus status) {
        actionChips.removeAllViews();
        List<CaseStatus> next = StatusRules.nextOptions(status);
        findViewById(R.id.moveTitle).setVisibility(next.isEmpty() ? View.GONE : View.VISIBLE);
        for (CaseStatus to : next) {
            Chip chip = new Chip(this);
            chip.setText(StatusRules.actionLabel(to));
            chip.setCheckable(false);
            chip.setChipBackgroundColorResource(R.color.label);
            chip.setChipStrokeColorResource(R.color.rule_strong);
            chip.setTextColor(getColor(R.color.ink));
            chip.setChipMinHeight(44 * getResources().getDisplayMetrics().density);
            // A small square in the status ink the case will move to
            chip.setChipIconVisible(true);
            chip.setChipIconResource(R.drawable.mark_square);
            chip.setChipIconTint(android.content.res.ColorStateList.valueOf(getColor(to.getColorRes())));
            chip.setChipIconSize(10 * getResources().getDisplayMetrics().density);
            chip.setIconStartPadding(6 * getResources().getDisplayMetrics().density);
            chip.setOnClickListener(v -> confirmMove(to));
            actionChips.addView(chip);
        }
    }

    private void confirmMove(CaseStatus to) {
        String body = to.isClosed()
                ? "This closes the case and adds its outcome to the shared rights-owner directory."
                : "The case moves to \"" + to.getLabel() + "\".";
        new MaterialAlertDialogBuilder(this)
                .setTitle(StatusRules.actionLabel(to) + "?")
                .setMessage(body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton("Confirm", (d, w) -> moveTo(to))
                .show();
    }

    private void moveTo(CaseStatus to) {
        Task<Void> task = new CaseActions(this).changeStatus(record, to);
        if (task == null) {
            Toast.makeText(this, "That move is not allowed", Toast.LENGTH_SHORT).show();
            return;
        }
        // Show the new status straight away; the new tag drops onto the stack (the signature move)
        record.setUpdatedAt(System.currentTimeMillis());
        firstShow = true;
        render();
        postmark.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        task.addOnSuccessListener(v -> Toast.makeText(this, "Moved to " + to.getLabel(), Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Could not update: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void loadOwnerStats() {
        ImageView avatar = findViewById(R.id.ownerAvatar);
        // Lab 4: online image with Glide (a monogram for the owner)
        String url = "https://ui-avatars.com/api/?size=96&bold=true&background=E2E3DC&color=141513&name="
                + Uri.encode(record.getOwnerName());
        Glide.with(this).load(url).placeholder(R.drawable.bg_monogram).into(avatar);

        new OwnerDirectory().get(record.getOwnerName()).addOnSuccessListener(doc -> {
            RightsOwner o = doc.exists() ? OwnerDirectory.fromSnapshot(doc) : null;
            if (o == null || o.getCases() == 0) {
                ownerStats.setText("No shared history yet");
            } else {
                ownerStats.setText(o.getCases() + " cases ·\u2002" + o.getRetractionRate() + "% retracted ·\u2002about "
                        + Math.round(o.getAverageReplyDays()) + " days");
            }
        });
    }

    /** Live timeline from the Realtime Database, newest event first. */
    private void listenToTimeline() {
        timelineQuery = new TimelineLog().eventsQuery(caseId);
        timelineListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<TimelineEvent> events = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    TimelineEvent e = child.getValue(TimelineEvent.class);
                    if (e != null) events.add(e);
                }
                Collections.reverse(events);
                timelineAdapter.setEvents(events);
                timelineEmpty.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                timelineEmpty.setText("Timeline unavailable offline");
                timelineEmpty.setVisibility(View.VISIBLE);
            }
        };
        timelineQuery.addValueEventListener(timelineListener);
    }

    private void copyComplaintId() {
        if (record == null) return;
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Complaint ID", record.getComplaintId()));
        Toast.makeText(this, "Complaint ID copied", Toast.LENGTH_SHORT).show();
    }

    /** DELETE, only after the user confirms in an AlertDialog. */
    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this, R.style.ThemeOverlay_Shelf_Dialog_Destructive)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_body)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    FollowUpScheduler.cancel(this, caseId);
                    new TimelineLog().deleteAll(caseId);
                    new CaseRepository().delete(caseId)
                            .addOnSuccessListener(v -> {
                                Toast.makeText(this, "Case deleted", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> Toast.makeText(this,
                                    "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                })
                .show();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.screen_back_in, R.anim.screen_back_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timelineQuery != null && timelineListener != null) {
            timelineQuery.removeEventListener(timelineListener);
        }
    }
}
