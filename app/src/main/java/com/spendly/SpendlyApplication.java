package com.spendly;

import android.app.Application;
import androidx.room.Room;

public class SpendlyApplication extends Application {
    private static SpendlyDatabase database;

    @Override
    public void onCreate() {
        super.onCreate();
        database = Room.databaseBuilder(getApplicationContext(),
                SpendlyDatabase.class, "spendly-db").build();
    }

    public static SpendlyDatabase getDatabase() {
        return database;
    }
}