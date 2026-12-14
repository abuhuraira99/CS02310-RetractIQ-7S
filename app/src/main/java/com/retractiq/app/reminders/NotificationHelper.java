package com.retractiq.app.reminders;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.retractiq.app.R;
import com.retractiq.app.ui.cases.CaseDetailActivity;

/**
 * Builds the "time to follow up" notification. Tapping it opens the case detail screen with
 * the case id passed through the Intent, exactly like tapping the case in the list.
 */
public final class NotificationHelper {

    public static final String CHANNEL_ID = "follow_ups";

    private NotificationHelper() {
    }

    /** Android 8+ needs a channel before any notification can be shown. Safe to call twice. */
    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                "Follow-up reminders", NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription("Day 3, 7 and 14 reminders to follow up with a rights owner");
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);
    }

    public static void showFollowUp(Context context, String caseId, String ownerName, int day) {
        // On Android 13+ the user must have allowed notifications (asked on the Home tab)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        createChannel(context);

        Intent open = new Intent(context, CaseDetailActivity.class);
        open.putExtra(CaseDetailActivity.EXTRA_CASE_ID, caseId);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap = PendingIntent.getActivity(context, caseId.hashCode() + day, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.teal_500))
                .setContentTitle("Day " + day + " follow-up: " + ownerName)
                .setContentText("No retraction yet. Tap to send a polite follow-up.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(tap)
                .setAutoCancel(true);

        try {
            NotificationManagerCompat.from(context).notify(caseId.hashCode() + day, builder.build());
        } catch (SecurityException e) {
            // Permission was taken away while the reminder was waiting; nothing to show.
        }
    }
}
