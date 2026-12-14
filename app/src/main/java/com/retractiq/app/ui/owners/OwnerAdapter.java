package com.retractiq.app.ui.owners;

import android.content.res.ColorStateList;
import android.net.Uri;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.retractiq.app.R;
import com.retractiq.app.model.RightsOwner;
import com.retractiq.app.ui.common.Motion;

import java.util.ArrayList;
import java.util.List;

/** RecyclerView adapter for the shared rights-owner directory (Lab 7). */
public class OwnerAdapter extends RecyclerView.Adapter<OwnerAdapter.OwnerHolder> {

    public interface OnOwnerClick {
        void onClick(RightsOwner owner);
    }

    private final List<RightsOwner> owners = new ArrayList<>();
    private final OnOwnerClick onClick;

    public OwnerAdapter(OnOwnerClick onClick) {
        this.onClick = onClick;
    }

    public void setOwners(List<RightsOwner> list) {
        owners.clear();
        owners.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OwnerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OwnerHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_owner, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull OwnerHolder holder, int position) {
        holder.bind(owners.get(position));
    }

    @Override
    public int getItemCount() {
        return owners.size();
    }

    /** Green for owners who usually retract, amber for mixed, red for hard ones. */
    public static int rateColorRes(int rate) {
        if (rate >= 60) return R.color.status_cleared;
        if (rate >= 30) return R.color.due_amber;
        return R.color.status_new;
    }

    /** Monogram picture from an online avatar service (Lab 4, Glide). */
    public static void loadMonogram(ImageView view, String name) {
        String url = "https://ui-avatars.com/api/?size=96&bold=true&background=18221D&color=E9EFE9&name="
                + Uri.encode(name == null ? "?" : name);
        Glide.with(view).load(url).placeholder(R.drawable.bg_avatar).circleCrop().into(view);
    }

    class OwnerHolder extends RecyclerView.ViewHolder {
        private final ImageView monogram;
        private final TextView name, sub, rate, of;
        private final View ring;

        OwnerHolder(@NonNull View itemView) {
            super(itemView);
            monogram = itemView.findViewById(R.id.ownerMonogram);
            name = itemView.findViewById(R.id.ownerName);
            sub = itemView.findViewById(R.id.ownerSub);
            rate = itemView.findViewById(R.id.ownerRate);
            of = itemView.findViewById(R.id.ownerOf);
            ring = itemView.findViewById(R.id.ownerRateRing);
            Motion.pressable(itemView);
        }

        void bind(RightsOwner owner) {
            int r = owner.getRetractionRate();
            name.setText(owner.getDisplayName());
            sub.setText(owner.getCases() + " CASES ·\u2002~" + Math.round(owner.getAverageReplyDays()) + "D TO CLOSE");

            // "58%" with a smaller percent sign
            SpannableString text = new SpannableString(r + "%");
            text.setSpan(new RelativeSizeSpan(0.7f), text.length() - 1, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            rate.setText(text);
            of.setText(owner.getRetracted() + " of " + owner.getCases());
            com.retractiq.app.ui.common.Postmark.ring(ring,
                    ContextCompat.getColor(itemView.getContext(), rateColorRes(r)), 1.5f);

            loadMonogram(monogram, owner.getDisplayName());
            itemView.setContentDescription(owner.getDisplayName() + ", " + r + " percent retracted, "
                    + owner.getCases() + " cases");
            itemView.setOnClickListener(v -> onClick.onClick(owner));
        }
    }
}
