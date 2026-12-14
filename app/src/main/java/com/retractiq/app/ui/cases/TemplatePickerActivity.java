package com.retractiq.app.ui.cases;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.retractiq.app.R;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.logic.CaseActions;
import com.retractiq.app.logic.EmailLauncher;
import com.retractiq.app.logic.StatusRules;
import com.retractiq.app.logic.TemplateFiller;
import com.retractiq.app.logic.TemplateLibrary;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.EmailTemplate;
import com.retractiq.app.ui.common.Motion;

import java.util.List;

/**
 * Choose one of the four email templates, see it filled with the case's details, and open
 * the user's own email app with everything written (implicit Intent ACTION_SENDTO).
 *
 * The case arrives through Intent extras (putExtra / getStringExtra, Labs 5 and 8).
 */
public class TemplatePickerActivity extends AppCompatActivity {

    private static final String X_ID = "case_id";
    private static final String X_CMP = "complaint_id";
    private static final String X_ASINS = "asins";
    private static final String X_TYPE = "type";
    private static final String X_OWNER = "owner";
    private static final String X_EMAIL = "owner_email";
    private static final String X_STORE = "store";
    private static final String X_STATUS = "status";
    private static final String X_SENT = "request_sent_at";
    private static final String X_CREATED = "created_at";

    private List<EmailTemplate> templates;
    private int selected;
    private CaseRecord record;
    private TextView previewSubject, previewBody;

    /** Packs the case into the Intent that opens this screen. */
    public static void putCase(Intent i, CaseRecord c) {
        i.putExtra(X_ID, c.getId());
        i.putExtra(X_CMP, c.getComplaintId());
        i.putExtra(X_ASINS, c.getAsins());
        i.putExtra(X_TYPE, c.getType());
        i.putExtra(X_OWNER, c.getOwnerName());
        i.putExtra(X_EMAIL, c.getOwnerEmail());
        i.putExtra(X_STORE, c.getStoreName());
        i.putExtra(X_STATUS, c.getStatus());
        i.putExtra(X_SENT, c.getRequestSentAt());
        i.putExtra(X_CREATED, c.getCreatedAt());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_template_picker);

        // Rebuild the case from the Intent extras
        Intent in = getIntent();
        record = new CaseRecord(in.getStringExtra(X_CMP), in.getStringExtra(X_ASINS),
                in.getStringExtra(X_TYPE), in.getStringExtra(X_OWNER), in.getStringExtra(X_EMAIL),
                in.getStringExtra(X_STORE), "");
        record.setId(in.getStringExtra(X_ID));
        record.setStatus(in.getStringExtra(X_STATUS));
        record.setRequestSentAt(in.getLongExtra(X_SENT, 0));
        record.setCreatedAt(in.getLongExtra(X_CREATED, System.currentTimeMillis()));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.pickerTo)).setText("TO  " + record.getOwnerEmail());
        previewSubject = findViewById(R.id.previewSubject);
        previewBody = findViewById(R.id.previewBody);

        templates = TemplateLibrary.all();
        String suggested = TemplateLibrary.suggestedKind(record.getStatusEnum());
        selected = 0;
        for (int i = 0; i < templates.size(); i++) {
            if (templates.get(i).getKind().equals(suggested)) selected = i;
        }

        RecyclerView list = findViewById(R.id.recyclerTemplates);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(new TemplateAdapter(templates, suggested, selected, position -> {
            selected = position;
            showPreview(true);
        }));
        showPreview(false);

        findViewById(R.id.btnOpenGmail).setOnClickListener(v -> sendEmail());
        Motion.riseIn(findViewById(R.id.pickerTitle), list, findViewById(R.id.previewCard));
    }

    private int days() {
        int d = record.getDaysSinceRequest();
        return d < 0 ? record.getAgeDays() : d;
    }

    private String signature() {
        String sig = new SessionPrefs(this).getSignature();
        return sig.isEmpty() ? "RetractIQ user" : sig;
    }

    private String filled(String text) {
        return TemplateFiller.fill(text, record.getComplaintId(), record.getAsins(), record.getType(),
                record.getOwnerName(), record.getStoreName(), signature(), days());
    }

    /** Shows the filled email, with the case's own values drawn as mono tokens. */
    private void showPreview(boolean animate) {
        EmailTemplate t = templates.get(selected);
        Runnable fill = () -> {
            previewSubject.setText(filled(t.getSubject()));
            previewBody.setText(highlight(filled(t.getBody())));
        };
        if (!animate) {
            fill.run();
            return;
        }
        // Cross-fade the preview (180 ms) when another template is picked
        previewBody.animate().alpha(0f).setDuration(90).withEndAction(() -> {
            fill.run();
            previewBody.animate().alpha(1f).setDuration(180).start();
        }).start();
    }

    private CharSequence highlight(String body) {
        SpannableStringBuilder sb = new SpannableStringBuilder(body);
        String[] values = {record.getComplaintId(), record.getAsins(), record.getOwnerName(), record.getStoreName()};
        Typeface mono = ResourcesCompat.getFont(this, R.font.overpass_mono_semibold);
        int bg = ContextCompat.getColor(this, R.color.stock_raised);
        int fg = ContextCompat.getColor(this, R.color.receipt_green);
        for (String value : values) {
            if (value == null || value.trim().isEmpty()) continue;
            int start = body.indexOf(value.trim());
            while (start >= 0) {
                int end = start + value.trim().length();
                sb.setSpan(new BackgroundColorSpan(bg), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new ForegroundColorSpan(fg), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                if (mono != null && android.os.Build.VERSION.SDK_INT >= 28) {
                    sb.setSpan(new android.text.style.TypefaceSpan(mono), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                start = body.indexOf(value.trim(), end);
            }
        }
        return sb;
    }

    private void sendEmail() {
        EmailTemplate t = templates.get(selected);
        boolean opened = EmailLauncher.open(this, record.getOwnerEmail(),
                filled(t.getSubject()), filled(t.getBody()));
        if (!opened || record.getId() == null) return;

        CaseActions actions = new CaseActions(this);
        actions.logEmail(record, t.getName());
        Toast.makeText(this, "Draft opened in your email app", Toast.LENGTH_SHORT).show();

        // After the first request, offer to move the case forward so reminders start
        if (record.getStatusEnum() == CaseStatus.NEW
                && StatusRules.canMove(CaseStatus.NEW, CaseStatus.REQUEST_SENT)) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Did you send it?")
                    .setMessage("Mark the case as \"Request sent\" and plan follow-ups for day 3, 7 and 14.")
                    .setNegativeButton("Not yet", null)
                    .setPositiveButton("Mark sent", (d, w) -> {
                        actions.changeStatus(record, CaseStatus.REQUEST_SENT);
                        Toast.makeText(this, "Follow-ups planned", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .show();
        }
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.screen_back_in, R.anim.screen_back_out);
    }
}
