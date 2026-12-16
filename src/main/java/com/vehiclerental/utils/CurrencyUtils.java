package com.vehiclerental.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class CurrencyUtils {

    private static final DecimalFormat INTEGER_FORMAT;
    private static final DecimalFormat DECIMAL_FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        INTEGER_FORMAT = new DecimalFormat("#,##0", symbols);
        DECIMAL_FORMAT = new DecimalFormat("#,##0.00", symbols);
    }

    private CurrencyUtils() {
    }

    public static String formatPKR(double amount) {
        return "PKR " + INTEGER_FORMAT.format(Math.round(amount));
    }

    public static String formatPKRWithDecimals(double amount) {
        return "PKR " + DECIMAL_FORMAT.format(amount);
    }

    public static String formatDailyRate(double dailyRate) {
        return "PKR " + INTEGER_FORMAT.format(Math.round(dailyRate)) + " / day";
    }
}