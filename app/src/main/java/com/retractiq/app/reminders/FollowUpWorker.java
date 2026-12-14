package com.retractiq.app.reminders;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/**
 * Runs in the background when a follow-up reminder is due and shows the notification.
 * WorkManager keeps the job even if the app is closed or the phone restarts.
 */
public class FollowUpWorker extends Worker {

    public FollowUpWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        String caseId = getInputData().getString(FollowUpScheduler.KEY_CASE_ID);
        String owner = getInputData().getString(FollowUpScheduler.KEY_OWNER);
        int day = getInputData().getInt(FollowUpScheduler.KEY_DAY, 0);
        if (caseId == null) return Result.failure();

        NotificationHelper.showFollowUp(getApplicationContext(), caseId,
                owner == null ? "rights owner" : owner, day);
        return Result.success();
    }
}
