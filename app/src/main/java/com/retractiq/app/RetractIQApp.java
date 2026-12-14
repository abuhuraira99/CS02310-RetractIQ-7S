package com.retractiq.app;

import android.app.Application;

import com.retractiq.app.reminders.NotificationHelper;

/**
 * Runs once when the app process starts, before any screen.
 * It only creates the notification channel used by the follow-up reminders.
 *
 * Firestore keeps an offline copy of the data by default, so cases are still on screen after
 * the app is closed and opened again, even without internet.
 */
public class RetractIQApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        NotificationHelper.createChannel(this);
    }
}
