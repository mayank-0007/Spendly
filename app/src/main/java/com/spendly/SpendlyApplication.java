package com.spendly;

import android.app.Application;

public class SpendlyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SpendlyDatabase.getInstance(this);
    }

    public static SpendlyDatabase getDatabase() {
        throw new IllegalStateException("Use SpendlyDatabase.getInstance(context) instead");
    }
}
