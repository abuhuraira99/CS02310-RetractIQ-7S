package com.retractiq.app.ui.owners;

import android.content.res.ColorStateList;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.retractiq.app.R;
import com.retractiq.app.ui.common.Tags;
import com.retractiq.app.model.RightsOwner;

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

    /** Green ink for owners who usually retract, ochre for mixed, red for hard ones. */
    public static int rateColorRes(int rate) {
        if (rate >= 60) return R.color.status_cleared;
        if (rate >= 30) return R.color.status_replied;
        return R.color.status_refused;
    }

    /** Monogram picture from an online avatar service (Lab 4, Glide). */
    public static void loadMonogram(ImageView view, String name) {
        String url = "https://ui-avatars.com/api/?size=96&bold=true&background=E2E3DC&color=141513&name="
                + Uri.encode(name == null ? "?" : name);
        Glide.with(view).load(url).placeholder(R.drawable.bg_monogram).into(view);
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
        }

        void bind(RightsOwner owner) {
            int r = owner.getRetractionRate();
            name.setText(owner.getDisplayName());
            sub.setText(owner.getCases() + " cases ·\u2002about " + Math.round(owner.getAverageReplyDays()) + " days to close");

            // "58%" set like a shelf price, with a small raised percent sign
            rate.setText(Tags.price(String.valueOf(r), "%"));
            of.setText(owner.getRetracted() + " of " + owner.getCases());

            // The rate bar fills r parts out of 100
            LinearLayout.LayoutParams bar = (LinearLayout.LayoutParams) ring.getLayoutParams();
            bar.weight = Math.max(r, 1);
            ring.setLayoutParams(bar);

            loadMonogram(monogram, owner.getDisplayName());
            itemView.setContentDescription(owner.getDisplayName() + ", " + r + " percent retracted, "
                    + owner.getCases() + " cases");
            itemView.setOnClickListener(v -> onClick.onClick(owner));
        }
    }
}
