package com.retractiq.app.ui.owners;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.retractiq.app.R;
import com.retractiq.app.data.OwnerDirectory;
import com.retractiq.app.model.RightsOwner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Owners tab: the shared rights-owner directory. Firestore pushes every change straight to
 * this list with addSnapshotListener (Lab 10), so when another user closes a case the
 * numbers change here without refreshing. Search and sort run on the downloaded list.
 */
public class OwnersFragment extends Fragment {

    private final List<RightsOwner> allOwners = new ArrayList<>();
    private OwnerAdapter adapter;
    private RecyclerView recycler;
    private EditText search;
    private ChipGroup sortChips;
    private TextView dirOwners, dirCases, dirRate;
    private View emptyView;
    private ListenerRegistration listener;
    private ObjectAnimator pulse;
    private boolean animatedOnce = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_owners, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        recycler = view.findViewById(R.id.recyclerOwners);
        search = view.findViewById(R.id.searchInput);
        sortChips = view.findViewById(R.id.ownerSort);
        dirOwners = view.findViewById(R.id.dirOwners);
        dirCases = view.findViewById(R.id.dirCases);
        dirRate = view.findViewById(R.id.dirRate);
        emptyView = view.findViewById(R.id.ownersEmpty);
        View clear = view.findViewById(R.id.searchClear);

        search.setHint(R.string.search_owners);
        adapter = new OwnerAdapter(this::openOwner);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                clear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                apply();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        clear.setOnClickListener(v -> search.setText(""));
        sortChips.setOnCheckedStateChangeListener((g, ids) -> apply());

        // The "LIVE" dot breathes while the snapshot listener is connected
        pulse = ObjectAnimator.ofFloat(view.findViewById(R.id.liveDot), View.ALPHA, 1f, 0.3f);
        pulse.setDuration(1100);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.start();

        OwnerDirectory directory = new OwnerDirectory();
        directory.seedIfEmpty(); // a fresh project still shows sample owners
        listener = directory.listenTop((snapshot, error) -> {
            if (!isAdded()) return;
            if (error != null) {
                Toast.makeText(requireContext(), "Directory unavailable offline", Toast.LENGTH_SHORT).show();
                return;
            }
            allOwners.clear();
            if (snapshot != null) {
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    try {
                        RightsOwner o = OwnerDirectory.fromSnapshot(doc);
                        if (o != null && o.getDisplayName() != null) allOwners.add(o);
                    } catch (RuntimeException e) {
                        // skip a malformed document instead of crashing the tab
                    }
                }
            }
            updateTally();
            apply();
        });
    }

    private void updateTally() {
        long cases = 0;
        long retracted = 0;
        for (RightsOwner o : allOwners) {
            cases += o.getCases();
            retracted += o.getRetracted();
        }
        dirOwners.setText(String.valueOf(allOwners.size()));
        dirCases.setText(String.valueOf(cases));
        dirRate.setText((cases == 0 ? 0 : Math.round(retracted * 100f / cases)) + "%");
    }

    private void apply() {
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<RightsOwner> shown = new ArrayList<>();
        for (RightsOwner o : allOwners) {
            if (q.isEmpty() || o.getDisplayName().toLowerCase(Locale.ROOT).contains(q)) shown.add(o);
        }
        int sort = sortChips.getCheckedChipId();
        if (sort == R.id.sortRate) {
            Collections.sort(shown, (a, b) -> Integer.compare(b.getRetractionRate(), a.getRetractionRate()));
        } else if (sort == R.id.sortName) {
            Collections.sort(shown, (a, b) -> a.getDisplayName().compareToIgnoreCase(b.getDisplayName()));
        } else {
            Collections.sort(shown, (a, b) -> Long.compare(b.getCases(), a.getCases()));
        }
        adapter.setOwners(shown);

        emptyView.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
        if (shown.isEmpty()) {
            ((TextView) emptyView.findViewById(R.id.emptyTitle)).setText(q.isEmpty() ? "Directory is empty" : "No owner called that");
            ((TextView) emptyView.findViewById(R.id.emptyBody)).setText(q.isEmpty()
                    ? "Owners appear here when cases close."
                    : "Nobody has reported \"" + q + "\" yet. Your case will add them.");
            MaterialButton b = emptyView.findViewById(R.id.emptyButton);
            b.setText(R.string.clear_filters);
            b.setOnClickListener(v -> search.setText(""));
        }
        if (!animatedOnce && !shown.isEmpty()) {
            recycler.scheduleLayoutAnimation();
            animatedOnce = true;
        }
    }

    private void openOwner(RightsOwner owner) {
        Intent intent = new Intent(requireContext(), OwnerDetailActivity.class);
        intent.putExtra(OwnerDetailActivity.EXTRA_OWNER_NAME, owner.getDisplayName());
        startActivity(intent);
        requireActivity().overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (pulse != null) pulse.cancel();
        if (listener != null) listener.remove();
    }
}
