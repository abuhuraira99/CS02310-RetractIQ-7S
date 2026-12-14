package com.retractiq.app.reminders;

import android.content.Context;

import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.retractiq.app.data.SessionPrefs;

import java.util.concurrent.TimeUnit;

/**
 * Plans the day 3, 7 and 14 follow-up reminders for a case and cancels them again.
 *
 * Every reminder of a case gets the tag "case-{id}". When the owner replies (or the case is
 * deleted) one call to cancelAllWorkByTag removes all three at once.
 */
public final class FollowUpScheduler {

    public static final int[] FOLLOW_UP_DAYS = {3, 7, 14};

    static final String KEY_CASE_ID = "caseId";
    static final String KEY_OWNER = "owner";
    static final String KEY_DAY = "day";

    private FollowUpScheduler() {
    }

    private static String tag(String caseId) {
        return "case-" + caseId;
    }

    public static void schedule(Context context, String caseId, String ownerName) {
        SessionPrefs prefs = new SessionPrefs(context);
        if (!prefs.isRemindersOn()) return;

        // Demo mode: day 3 fires after 3 minutes, so it can be shown live in class
        TimeUnit unit = prefs.isDemoMode() ? TimeUnit.MINUTES : TimeUnit.DAYS;

        cancel(context, caseId); // never schedule the same case twice
        for (int day : FOLLOW_UP_DAYS) {
            Data input = new Data.Builder()
                    .putString(KEY_CASE_ID, caseId)
                    .putString(KEY_OWNER, ownerName)
                    .putInt(KEY_DAY, day)
                    .build();
            OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(FollowUpWorker.class)
                    .setInitialDelay(day, unit)
                    .setInputData(input)
                    .addTag(tag(caseId))
                    .build();
            WorkManager.getInstance(context).enqueue(request);
        }
    }

    public static void cancel(Context context, String caseId) {
        WorkManager.getInstance(context).cancelAllWorkByTag(tag(caseId));
    }
}
