package com.spendly;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Utility methods for precision-safe Indian Rupee (INR) formatting and paise conversion.
 */
public final class CurrencyUtils {

    private static final Locale INDIA_LOCALE = new Locale("en", "IN");

    private CurrencyUtils() {}

    /**
     * Formats an amount in paise as Indian Rupees (e.g., ₹1,25,000 or ₹1,250.50).
     */
    public static String formatPaise(long amountPaise) {
        boolean negative = amountPaise < 0;
        long absPaise = Math.abs(amountPaise);
        long rupees = absPaise / 100;
        long paise = absPaise % 100;

        String formattedNumber = formatIndianNumber(rupees);
        String prefix = negative ? "-₹" : "₹";
        if (paise == 0) {
            return prefix + formattedNumber;
        } else {
            return prefix + formattedNumber + String.format(Locale.US, ".%02d", paise);
        }
    }

    /**
     * Formats an integer rupee value using the Indian numbering system (lakhs/crores).
     */
    private static String formatIndianNumber(long number) {
        if (number < 1000) {
            return String.valueOf(number);
        }
        String str = String.valueOf(number);
        int len = str.length();
        String lastThree = str.substring(len - 3);
        String remaining = str.substring(0, len - 3);
        StringBuilder sb = new StringBuilder();
        int remLen = remaining.length();
        for (int i = 0; i < remLen; i++) {
            sb.append(remaining.charAt(i));
            int posFromRight = remLen - 1 - i;
            if (posFromRight > 0 && posFromRight % 2 == 0) {
                sb.append(',');
            }
        }
        sb.append(',').append(lastThree);
        return sb.toString();
    }

    /**
     * Parses a user-entered rupee string (e.g., "1250.50" or "500") into integer paise.
     * Throws NumberFormatException if invalid or negative.
     */
    public static long parseRupeesToPaise(String input) {
        if (input == null) {
            throw new NumberFormatException("Empty amount");
        }
        String cleaned = input.trim().replace(",", "").replace("₹", "").trim();
        if (cleaned.isEmpty()) {
            throw new NumberFormatException("Empty amount");
        }
        double value = Double.parseDouble(cleaned);
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0) {
            throw new NumberFormatException("Invalid amount");
        }
        return Math.round(value * 100.0);
    }

    /**
     * Formats paise as plain decimal string for EditText fields (e.g., "500" or "500.50").
     */
    public static String formatPaiseForInput(long amountPaise) {
        long absPaise = Math.abs(amountPaise);
        if (absPaise % 100 == 0) {
            return String.valueOf(absPaise / 100);
        }
        DecimalFormat df = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(absPaise / 100.0);
    }
}
