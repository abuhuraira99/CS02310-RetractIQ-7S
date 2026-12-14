package com.retractiq.app.ui.home;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.retractiq.app.R;
import com.retractiq.app.data.CaseRepository;
import com.retractiq.app.data.SessionPrefs;
import com.retractiq.app.logic.FollowUpMath;
import com.retractiq.app.logic.NextAction;
import com.retractiq.app.model.CaseRecord;
import com.retractiq.app.ui.cases.CaseAdapter;
import com.retractiq.app.ui.cases.CaseDetailActivity;
import com.retractiq.app.ui.cases.CaseFormActivity;
import com.retractiq.app.ui.cases.TemplatePickerActivity;
import com.retractiq.app.ui.common.DateText;
import com.retractiq.app.ui.common.Motion;
import com.retractiq.app.ui.common.Postmark;
import com.retractiq.app.ui.main.MainActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * Home tab: a headline that names what is due, the most urgent case as a receipt stub, a
 * tally of open / due / oldest / rate, and the most recent cases.
 *
 * Data comes live from Firestore (addSnapshotListener, Lab 10). The text is worked out again
 * in onResume (Lab 4 lifecycle) because "due today" changes as time passes.
 */
public class HomeFragment extends Fragment {

    private TextView headline, sub, nextOwner, nextMeta, nextTracking;
    private TextView tallyOpen, tallyDue, tallyOldest, tallyRate, emptyRecent;
    private View nextCard, nextPeek, nextPostmark;
    private MaterialButton nextAction, nextOpen;
    private CaseAdapter recentAdapter;

    private final List<CaseRecord> allCases = new ArrayList<>();
    private ListenerRegistration listener;
    private boolean firstLoad = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        headline = view.findViewById(R.id.homeHeadline);
        sub = view.findViewById(R.id.homeSub);
        nextCard = view.findViewById(R.id.nextCard);
        nextPeek = view.findViewById(R.id.nextPeek);
        nextOwner = view.findViewById(R.id.nextOwner);
        nextMeta = view.findViewById(R.id.nextMeta);
        nextTracking = view.findViewById(R.id.nextTracking);
        nextPostmark = view.findViewById(R.id.nextPostmark);
        nextAction = view.findViewById(R.id.nextAction);
        nextOpen = view.findViewById(R.id.nextOpen);
        tallyOpen = view.findViewById(R.id.tallyOpen);
        tallyDue = view.findViewById(R.id.tallyDue);
        tallyOldest = view.findViewById(R.id.tallyOldest);
        tallyRate = view.findViewById(R.id.tallyRate);
        emptyRecent = view.findViewById(R.id.homeEmptyRecent);

        RecyclerView recycler = view.findViewById(R.id.recyclerRecent);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recentAdapter = new CaseAdapter(this::openCase, null);
        recycler.setAdapter(recentAdapter);

        loadAvatar(view.findViewById(R.id.homeAvatar));
        view.findViewById(R.id.homeAvatar).setOnClickListener(v -> switchTab(R.id.nav_profile));
        view.findViewById(R.id.btnSeeAll).setOnClickListener(v -> switchTab(R.id.nav_cases));
        Motion.pressable(nextCard);

        Motion.riseIn(headline, sub, view.findViewById(R.id.nextWrap), view.findViewById(R.id.tally));

        // Live list of this user's cases; every change in Firestore redraws the tab
        listener = new CaseRepository().listenAll((snapshot, error) -> {
            if (!isAdded()) return;
            if (error != null) {
                Toast.makeText(requireContext(), "Could not load cases. Check your internet.",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            allCases.clear();
            if (snapshot != null) {
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    CaseRecord record = CaseRepository.fromSnapshot(doc);
                    if (record != null) allCases.add(record);
                }
            }
            render();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Time has passed since the tab was last on screen: recompute "due today"
        if (!allCases.isEmpty()) render();
    }

    private void render() {
        String name = new SessionPrefs(requireContext()).getUserName();
        String first = name.isEmpty() ? "" : ", " + name.split(" ")[0];
        int due = FollowUpMath.countDue(allCases);
        List<CaseRecord> open = FollowUpMath.openCases(allCases);

        if (allCases.isEmpty()) {
            headline.setText("Nothing filed yet" + first + ".");
        } else if (due == 0) {
            headline.setText("No follow-ups\ndue today.");
        } else if (due == 1) {
            headline.setText("One follow-up\nis due today.");
        } else {
            headline.setText(numberWord(due) + " follow-ups\nare due today.");
        }
        sub.setText(DateText.today() + " ·\u2002" + open.size() + " open "
                + (open.size() == 1 ? "case" : "cases"));

        renderNext(NextAction.pick(allCases), due);
        renderTally(open.size(), due);

        List<CaseRecord> recent = allCases.subList(0, Math.min(5, allCases.size()));
        recentAdapter.setItems(new ArrayList<>(recent));
        emptyRecent.setVisibility(allCases.isEmpty() ? View.VISIBLE : View.GONE);
        firstLoad = false;
    }

    private void renderNext(NextAction action, int due) {
        nextAction.setText(action.getButton());
        if (action.isEmpty()) {
            nextOwner.setText("All clear");
            nextMeta.setText("Log a complaint the moment Amazon flags a listing.");
            nextTracking.setText("NO OPEN RECEIPTS");
            nextOpen.setVisibility(View.GONE);
            nextPeek.setVisibility(View.GONE);
            Postmark.bind(nextPostmark, ContextCompat.getColor(requireContext(), R.color.perforation),
                    "READY", "--", DateText.dayMonth(System.currentTimeMillis()));
            nextAction.setOnClickListener(v -> startActivity(new Intent(requireContext(), CaseFormActivity.class)));
            nextCard.setOnClickListener(null);
            return;
        }

        CaseRecord record = action.getRecord();
        nextOwner.setText(record.getOwnerName());
        nextMeta.setText(action.getKicker().charAt(0) + action.getKicker().substring(1).toLowerCase()
                + " ·\u2002" + record.getType() + " ·\u2002" + record.getStoreName());
        List<String> asins = record.getAsinList();
        nextTracking.setText("CMP " + record.getComplaintId()
                + (asins.isEmpty() ? "" : "   " + asins.get(0)));
        Postmark.bindCase(nextPostmark, record);
        nextOpen.setVisibility(View.VISIBLE);
        nextPeek.setVisibility(due > 1 ? View.VISIBLE : View.GONE);

        if (firstLoad) Motion.stamp(nextPostmark, -10f);

        nextOpen.setOnClickListener(v -> openCase(record));
        nextCard.setOnClickListener(v -> openCase(record));
        nextAction.setOnClickListener(v -> {
            // Follow-ups and requests go straight to the email templates
            if (action.getButton().startsWith("Send")) {
                Intent i = new Intent(requireContext(), TemplatePickerActivity.class);
                TemplatePickerActivity.putCase(i, record);
                startActivity(i);
            } else {
                openCase(record);
            }
        });
    }

    private void renderTally(int open, int due) {
        int oldest = FollowUpMath.oldestOpenAge(allCases);
        int rate = FollowUpMath.retractionRate(allCases);
        if (firstLoad) {
            Motion.countUp(tallyOpen, open, "");
            Motion.countUp(tallyDue, due, "");
            Motion.countUp(tallyOldest, oldest, "d");
            Motion.countUp(tallyRate, rate, "%");
        } else {
            tallyOpen.setText(String.valueOf(open));
            tallyDue.setText(String.valueOf(due));
            tallyOldest.setText(oldest + "d");
            tallyRate.setText(rate + "%");
        }
        // Colour only means something: amber when follow-ups are waiting
        tallyDue.setTextColor(ContextCompat.getColor(requireContext(),
                due > 0 ? R.color.due_amber : R.color.ink));
    }

    /** Lab 4: an online image loaded with Glide, with a local placeholder while it loads. */
    private void loadAvatar(ImageView avatar) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String name = new SessionPrefs(requireContext()).getUserName();
        if (name.isEmpty() && user != null && user.getEmail() != null) name = user.getEmail();
        String url = "https://ui-avatars.com/api/?size=128&bold=true&background=18221D&color=3DDC97&name="
                + Uri.encode(name.isEmpty() ? "R" : name);
        Glide.with(this).load(url).placeholder(R.drawable.ic_person).error(R.drawable.ic_person)
                .circleCrop().into(avatar);
    }

    private void openCase(CaseRecord record) {
        Intent intent = new Intent(requireContext(), CaseDetailActivity.class);
        intent.putExtra(CaseDetailActivity.EXTRA_CASE_ID, record.getId());
        intent.putExtra(CaseDetailActivity.EXTRA_OWNER, record.getOwnerName());
        startActivity(intent);
        requireActivity().overridePendingTransition(R.anim.screen_in, R.anim.screen_out);
    }

    private void switchTab(int menuId) {
        if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).selectTab(menuId);
    }

    private static String numberWord(int n) {
        String[] words = {"Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine"};
        return n < words.length ? words[n] : String.valueOf(n);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Stop listening when the tab is replaced, so no update reaches a dead screen
        if (listener != null) listener.remove();
    }
}
