package com.retractiq.app.ui.cases;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.retractiq.app.R;
import com.retractiq.app.data.CaseRepository;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.data.TimelineLog;
import com.retractiq.app.logic.FollowUpMath;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.model.CaseStatus;
import com.retractiq.app.reminders.FollowUpScheduler;
import com.retractiq.app.ui.main.MainActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Cases tab: the full list of the user's cases (READ of CRUD), with search, a status filter
 * and a sort order (Lab 12 query / filter). The list stays live through a Firestore
 * snapshot listener (Lab 10); the filter and sort run on an ArrayList in memory.
 */
public class CasesFragment extends Fragment {

    private final List<CaseRecord> allCases = new ArrayList<>();
    private CaseAdapter adapter;
    private RecyclerView recycler;
    private TextView countText;
    private View emptyView;
    private ChipGroup chips;
    private EditText search;
    private ExtendedFloatingActionButton fab;
    private SessionPrefs prefs;
    private ListenerRegistration listener;
    private boolean animatedOnce = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cases, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        prefs = new SessionPrefs(requireContext());
        recycler = view.findViewById(R.id.recyclerCases);
        countText = view.findViewById(R.id.casesCount);
        emptyView = view.findViewById(R.id.casesEmpty);
        chips = view.findViewById(R.id.chipsStatus);
        search = view.findViewById(R.id.searchInput);
        fab = view.findViewById(R.id.fabAdd);
        View clear = view.findViewById(R.id.searchClear);

        search.setHint(R.string.search_cases);
        adapter = new CaseAdapter(this::openCase, this::confirmDelete);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        // The add button folds into a circle while scrolling down, and the nav bar slides away
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 6) {
                    fab.shrink();
                    setNavVisible(false);
                } else if (dy < -6) {
                    fab.extend();
                    setNavVisible(true);
                }
            }
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                clear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                applyFilters();
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        clear.setOnClickListener(v -> search.setText(""));
        chips.setOnCheckedStateChangeListener((group, ids) -> applyFilters());
        view.findViewById(R.id.btnSort).setOnClickListener(this::showSortMenu);
        fab.setOnClickListener(v -> openForm());

        listener = new CaseRepository().listenAll((snapshot, error) -> {
            if (!isAdded()) return;
            if (error != null) {
                Toast.makeText(requireContext(), "Could not load cases", Toast.LENGTH_SHORT).show();
                return;
            }
            allCases.clear();
            if (snapshot != null) {
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    CaseRecord record = CaseRepository.fromSnapshot(doc);
                    if (record != null) allCases.add(record);
                }
            }
            updateChipCounts();
            applyFilters();
        });
    }

    /** Search + status filter + sort, all on the in-memory list. */
    private void applyFilters() {
        String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        int chipId = chips.getCheckedChipId();
        List<CaseRecord> shown = new ArrayList<>();

        for (CaseRecord c : allCases) {
            if (!matchesChip(c, chipId)) continue;
            if (!query.isEmpty() && !matchesQuery(c, query)) continue;
            shown.add(c);
        }
        sort(shown);
        adapter.setItems(shown);

        String sortLabel = prefs.getSort().equals(SessionPrefs.SORT_OLDEST) ? "oldest first"
                : prefs.getSort().equals(SessionPrefs.SORT_OWNER) ? "owner A-Z" : "newest first";
        countText.setText(shown.size() + (shown.size() == 1 ? " CASE" : " CASES") + " ·\u2002" + sortLabel.toUpperCase(Locale.ROOT));
        showEmpty(shown.isEmpty(), allCases.isEmpty());

        if (!animatedOnce && !shown.isEmpty()) {
            recycler.scheduleLayoutAnimation();
            animatedOnce = true;
        }
    }

    private boolean matchesChip(CaseRecord c, int chipId) {
        CaseStatus s = c.getStatusEnum();
        if (chipId == R.id.chipDue) return FollowUpMath.isDue(c);
        if (chipId == R.id.chipNew) return s == CaseStatus.NEW;
        if (chipId == R.id.chipWaiting) return s == CaseStatus.REQUEST_SENT || s == CaseStatus.REPLIED;
        if (chipId == R.id.chipAgreed) return s == CaseStatus.AGREED || s == CaseStatus.RETRACTION_SENT;
        if (chipId == R.id.chipClosed) return s.isClosed();
        return true; // All
    }

    private boolean matchesQuery(CaseRecord c, String q) {
        return contains(c.getOwnerName(), q) || contains(c.getAsins(), q)
                || contains(c.getComplaintId(), q) || contains(c.getStoreName(), q);
    }

    private static boolean contains(String field, String q) {
        return field != null && field.toLowerCase(Locale.ROOT).contains(q);
    }

    private void sort(List<CaseRecord> list) {
        String sort = prefs.getSort();
        if (SessionPrefs.SORT_OLDEST.equals(sort)) {
            Collections.sort(list, (a, b) -> Long.compare(a.getCreatedAt(), b.getCreatedAt()));
        } else if (SessionPrefs.SORT_OWNER.equals(sort)) {
            Collections.sort(list, (a, b) -> safe(a.getOwnerName()).compareToIgnoreCase(safe(b.getOwnerName())));
        } else {
            Collections.sort(list, (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    /** Each chip shows how many cases it holds, e.g. "Due 3". */
    private void updateChipCounts() {
        int due = 0, fresh = 0, waiting = 0, agreed = 0, closed = 0;
        for (CaseRecord c : allCases) {
            if (matchesChip(c, R.id.chipDue)) due++;
            if (matchesChip(c, R.id.chipNew)) fresh++;
            if (matchesChip(c, R.id.chipWaiting)) waiting++;
            if (matchesChip(c, R.id.chipAgreed)) agreed++;
            if (matchesChip(c, R.id.chipClosed)) closed++;
        }
        label(R.id.chipAll, getString(R.string.filter_all), allCases.size());
        label(R.id.chipDue, getString(R.string.filter_due), due);
        label(R.id.chipNew, getString(R.string.filter_new), fresh);
        label(R.id.chipWaiting, getString(R.string.filter_waiting), waiting);
        label(R.id.chipAgreed, getString(R.string.filter_agreed), agreed);
        label(R.id.chipClosed, getString(R.string.filter_closed), closed);
    }

    private void label(int chipId, String name, int count) {
        Chip chip = chips.findViewById(chipId);
        chip.setText(count > 0 ? name + "  " + count : name);
    }

    private void showEmpty(boolean empty, boolean noCasesAtAll) {
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (!empty) return;
        TextView title = emptyView.findViewById(R.id.emptyTitle);
        TextView body = emptyView.findViewById(R.id.emptyBody);
        MaterialButton button = emptyView.findViewById(R.id.emptyButton);
        if (noCasesAtAll) {
            title.setText(R.string.empty_cases_title);
            body.setText(R.string.empty_cases_body);
            button.setText(R.string.log_first_case);
            button.setOnClickListener(v -> openForm());
        } else {
            title.setText(R.string.empty_filter_title);
            body.setText(R.string.empty_filter_body);
            button.setText(R.string.clear_filters);
            button.setOnClickListener(v -> {
                search.setText("");
                chips.check(R.id.chipAll);
            });
        }
    }

    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.getMenuInflater().inflate(R.menu.menu_sort, menu.getMenu());
        String sort = prefs.getSort();
        int checked = SessionPrefs.SORT_OLDEST.equals(sort) ? R.id.sort_oldest
                : SessionPrefs.SORT_OWNER.equals(sort) ? R.id.sort_owner : R.id.sort_newest;
        menu.getMenu().findItem(checked).setChecked(true);
        menu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            prefs.setSort(id == R.id.sort_oldest ? SessionPrefs.SORT_OLDEST
                    : id == R.id.sort_owner ? SessionPrefs.SORT_OWNER : SessionPrefs.SORT_NEWEST);
            applyFilters(); // the choice is remembered in SharedPreferences
            return true;
        });
        menu.show();
    }

    private void openCase(CaseRecord record) {
        Intent intent = new Intent(requireContext(), CaseDetailActivity.class);
        intent.putExtra(CaseDetailActivity.EXTRA_CASE_ID, record.getId());
        intent.putExtra(CaseDetailActivity.EXTRA_OWNER, record.getOwnerName());
        startActivity(intent);
        requireActivity().overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
    }

    private void openForm() {
        startActivity(new Intent(requireContext(), CaseFormActivity.class));
        requireActivity().overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
    }

    /** Long-press a row: DELETE after confirming in an AlertDialog (Lab 12). */
    private void confirmDelete(CaseRecord record) {
        new MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_Receipt_Dialog_Destructive)
                .setTitle(R.string.delete_title)
                .setMessage(record.getOwnerName() + " ·\u2002CMP " + record.getComplaintId() + "\n\n"
                        + getString(R.string.delete_body))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> deleteCase(record))
                .show();
    }

    private void deleteCase(CaseRecord record) {
        FollowUpScheduler.cancel(requireContext(), record.getId());
        new TimelineLog().deleteAll(record.getId());
        new CaseRepository().delete(record.getId())
                .addOnSuccessListener(v -> {
                    if (isAdded()) Toast.makeText(requireContext(), "Case deleted", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    if (isAdded()) Toast.makeText(requireContext(), "Delete failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setNavVisible(boolean visible) {
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).setNavVisible(visible);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        setNavVisible(true);
        if (listener != null) listener.remove();
    }
}
