package com.retractiq.app.logic;

import java.util.Locale;

/**
 * Turns a rights owner's name into the id of its document in the shared directory.
 *
 * "Acme Books, LLC", "acme books llc" and "ACME BOOKS LLC" all become "acmebooksllc", so every
 * user who types the same owner adds to the same statistics.
 */
public final class OwnerKey {

    private OwnerKey() {
    }

    public static String from(String ownerName) {
        if (ownerName == null) return "";
        return ownerName.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
