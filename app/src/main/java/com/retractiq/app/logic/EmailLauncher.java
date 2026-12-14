package com.retractiq.app.logic;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/**
 * Opens the user's own email app (usually Gmail) with the message already written.
 *
 * ACTION_SENDTO with a "mailto:" address is an implicit Intent that only email apps answer.
 * The user checks the draft and presses Send themselves, so the app needs no email server,
 * no password and no extra permission.
 */
public final class EmailLauncher {

    private EmailLauncher() {
    }

    /** @return true if an email app was opened. */
    public static boolean open(Context context, String to, String subject, String body) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{to});
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);
        try {
            context.startActivity(Intent.createChooser(intent, "Send with"));
            return true;
        } catch (ActivityNotFoundException e) {
            // An emulator without Gmail has no email app at all
            Toast.makeText(context, "No email app found on this device", Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
