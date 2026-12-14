package com.retractiq.app.ui.cases;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.retractiq.app.R;
import com.retractiq.app.logic.FollowUpMath;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.ui.common.DateText;
import com.retractiq.app.ui.common.Motion;
import com.retractiq.app.ui.common.Postmark;

import java.util.ArrayList;
import java.util.List;

/**
 * Shows cases in a RecyclerView (Lab 7): model = CaseRecord, Adapter = this class,
 * ViewHolder = CaseViewHolder. The same adapter is used on Home, Cases and Owner detail.
 */
public class CaseAdapter extends RecyclerView.Adapter<CaseAdapter.CaseViewHolder> {

    /** What happens when a row is tapped or long-pressed; the screen decides. */
    public interface OnCaseClick {
        void onClick(CaseRecord record);
    }

    private final List<CaseRecord> items = new ArrayList<>();
    private final OnCaseClick onClick;
    private final OnCaseClick onLongClick;

    public CaseAdapter(OnCaseClick onClick, OnCaseClick onLongClick) {
        this.onClick = onClick;
        this.onLongClick = onLongClick;
    }

    /** Replaces the whole list, e.g. after a search or a live update from Firestore. */
    public void setItems(List<CaseRecord> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_case, parent, false);
        return new CaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CaseViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class CaseViewHolder extends RecyclerView.ViewHolder {

        private final View ring, dueRing;
        private final TextView ringText, owner, meta, age, asin;

        CaseViewHolder(@NonNull View itemView) {
            super(itemView);
            ring = itemView.findViewById(R.id.caseRing);
            dueRing = itemView.findViewById(R.id.caseDueRing);
            ringText = itemView.findViewById(R.id.caseRingText);
            owner = itemView.findViewById(R.id.caseOwner);
            meta = itemView.findViewById(R.id.caseMeta);
            age = itemView.findViewById(R.id.caseAge);
            asin = itemView.findViewById(R.id.caseAsin);
            Motion.pressable(itemView);
        }

        void bind(CaseRecord record) {
            CaseStatus status = record.getStatusEnum();
            int color = ContextCompat.getColor(itemView.getContext(), status.getColorRes());
            boolean due = FollowUpMath.isDue(record);

            Postmark.ring(ring, color, 1.5f);
            ringText.setTextColor(color);
            ringText.setText(initialOf(status));
            dueRing.setVisibility(due ? View.VISIBLE : View.INVISIBLE);

            owner.setText(record.getOwnerName());
            String store = record.getStoreName() == null ? "" : " ·\u2002" + record.getStoreName();
            meta.setText(due
                    ? "Day " + FollowUpMath.reachedDay(record.getDaysSinceRequest()) + " follow-up due" + store
                    : status.getLabel() + store);

            age.setText(DateText.age(record.getAgeDays()));
            age.setTextColor(ContextCompat.getColor(itemView.getContext(),
                    due ? R.color.due_amber : R.color.ink));
            List<String> asins = record.getAsinList();
            asin.setText(asins.isEmpty() ? "" : asins.get(0) + (asins.size() > 1 ? " +" + (asins.size() - 1) : ""));

            itemView.setContentDescription(record.getOwnerName() + ", " + status.getLabel()
                    + ", " + record.getAgeDays() + " days old" + (due ? ", follow-up due" : ""));
            itemView.setOnClickListener(v -> onClick.onClick(record));
            itemView.setOnLongClickListener(v -> {
                if (onLongClick == null) return false;
                onLongClick.onClick(record);
                return true;
            });
        }

        /** One letter inside the ring: N, S, R, A, T, C, X or ? */
        private String initialOf(CaseStatus status) {
            switch (status) {
                case NEW: return "N";
                case REQUEST_SENT: return "S";
                case REPLIED: return "R";
                case AGREED: return "A";
                case RETRACTION_SENT: return "T";
                case CLEARED: return "✓";
                case REFUSED: return "X";
                default: return "?";
            }
        }
    }
}
