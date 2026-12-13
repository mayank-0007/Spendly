package com.spendly;

import android.content.Context;

public class DatabaseHelper {
    private static SpendlyDatabase database;

    public static void init(Context context) {
        database = SpendlyDatabase.getInstance(context);
    }

    public static SpendlyDatabase getDatabase() {
        return database;
    }
}
