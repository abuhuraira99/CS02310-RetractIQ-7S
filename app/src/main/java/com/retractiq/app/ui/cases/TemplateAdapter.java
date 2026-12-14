package com.retractiq.app.ui.cases;

import android.animation.ValueAnimator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.retractiq.app.R;
import com.retractiq.app.model.EmailTemplate;

import java.util.List;

/** List of the four email templates; the chosen one gets a receipt-green outline. */
public class TemplateAdapter extends RecyclerView.Adapter<TemplateAdapter.Holder> {

    public interface OnPick {
        void onPick(int position);
    }

    private final List<EmailTemplate> templates;
    private final String suggestedKind;
    private final OnPick onPick;
    private int selected;

    public TemplateAdapter(List<EmailTemplate> templates, String suggestedKind, int selected, OnPick onPick) {
        this.templates = templates;
        this.suggestedKind = suggestedKind;
        this.selected = selected;
        this.onPick = onPick;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_template, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        EmailTemplate t = templates.get(position);
        holder.name.setText(t.getName());
        holder.when.setText(t.getWhen());
        holder.suggested.setVisibility(t.getKind().equals(suggestedKind) ? View.VISIBLE : View.GONE);

        boolean isSelected = position == selected;
        float d = holder.itemView.getResources().getDisplayMetrics().density;
        holder.card.setStrokeWidth((int) ((isSelected ? 1.5f : 1f) * d));
        int from = holder.card.getStrokeColor();
        int to = ContextCompat.getColor(holder.itemView.getContext(),
                isSelected ? R.color.receipt_green : R.color.hairline);
        // The outline colour fades from hairline to green (160 ms) instead of snapping
        ValueAnimator fade = ValueAnimator.ofArgb(from, to);
        fade.setDuration(160);
        fade.addUpdateListener(a -> holder.card.setStrokeColor((int) a.getAnimatedValue()));
        fade.start();

        holder.itemView.setOnClickListener(v -> {
            int old = selected;
            selected = holder.getBindingAdapterPosition();
            notifyItemChanged(old);
            notifyItemChanged(selected);
            onPick.onPick(selected);
        });
    }

    @Override
    public int getItemCount() {
        return templates.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView name, when, suggested;

        Holder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.templateCard);
            name = itemView.findViewById(R.id.templateName);
            when = itemView.findViewById(R.id.templateWhen);
            suggested = itemView.findViewById(R.id.templateSuggested);
        }
    }
}
