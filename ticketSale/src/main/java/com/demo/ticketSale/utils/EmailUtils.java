package com.demo.ticketSale.utils;

import java.util.Locale;

public final class EmailUtils {

    private EmailUtils() {
    }

    // Le email si confrontano sempre in minuscolo e senza spazi ai bordi
    public static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}