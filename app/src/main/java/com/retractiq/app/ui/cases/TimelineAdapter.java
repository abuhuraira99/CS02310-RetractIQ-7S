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
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.model.TimelineEvent;
import com.retractiq.app.ui.common.DateText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Draws a case's activity log, newest at the top. The rail between two events gets longer
 * the more days passed between them, so a long silence from the rights owner is visible.
 */
public class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.EventHolder> {

    private final List<TimelineEvent> events = new ArrayList<>();

    public void setEvents(List<TimelineEvent> newEvents) {
        events.clear();
        events.addAll(newEvents);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_timeline, parent, false);
        return new EventHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull EventHolder holder, int position) {
        TimelineEvent event = events.get(position);
        // The event below this one in the list happened earlier
        TimelineEvent older = position + 1 < events.size() ? events.get(position + 1) : null;
        holder.bind(event, older, position == events.size() - 1);
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventHolder extends RecyclerView.ViewHolder {
        private final TextView date, time, title, note;
        private final View ring, rail, gap;

        EventHolder(@NonNull View itemView) {
            super(itemView);
            date = itemView.findViewById(R.id.tlDate);
            time = itemView.findViewById(R.id.tlTime);
            title = itemView.findViewById(R.id.tlTitle);
            note = itemView.findViewById(R.id.tlNote);
            ring = itemView.findViewById(R.id.tlRing);
            rail = itemView.findViewById(R.id.tlRail);
            gap = itemView.findViewById(R.id.tlGap);
        }

        void bind(TimelineEvent event, TimelineEvent older, boolean last) {
            date.setText(DateText.dayMonth(event.getTimestamp()));
            time.setText(DateText.time(event.getTimestamp()));
            title.setText(event.getTitle());
            note.setText(event.getNote());
            note.setVisibility(event.getNote() == null || event.getNote().isEmpty() ? View.GONE : View.VISIBLE);

            int color = ContextCompat.getColor(itemView.getContext(),
                    CaseStatus.fromName(event.getStatus()).getColorRes());
            // The newest event is a filled mark, older ones are outlined
            com.retractiq.app.ui.common.Tags.marker(ring, color, getBindingAdapterPosition() == 0);
            rail.setVisibility(last ? View.INVISIBLE : View.VISIBLE);

            // 22dp minimum, plus 8dp for every day of waiting, up to 150dp
            float density = itemView.getResources().getDisplayMetrics().density;
            long days = older == null ? 0
                    : TimeUnit.MILLISECONDS.toDays(event.getTimestamp() - older.getTimestamp());
            int heightDp = (int) Math.min(150, 22 + days * 8);
            ViewGroup.LayoutParams params = gap.getLayoutParams();
            params.height = (int) (heightDp * density);
            gap.setLayoutParams(params);
        }
    }
}
