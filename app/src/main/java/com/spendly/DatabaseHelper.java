package com.spendly;

import java.util.List;
import androidx.room.Room;

public class DatabaseHelper {
    private static SpendlyDatabase database;

    public static void init(Context context) {
        database = Room.databaseBuilder(context.getApplicationContext(),
                SpendlyDatabase.class, "spendly-db").build();
    }

    public static SpendlyDatabase getDatabase() {
        return database;
    }
}