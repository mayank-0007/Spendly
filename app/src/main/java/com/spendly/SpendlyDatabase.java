package com.spendly;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {
        UserProfile.class,
        Transaction.class,
        Category.class,
        Budget.class,
        SavingsGoal.class,
        SavingsContribution.class,
        RecurringBill.class,
        NotificationHistory.class
}, version = 15, exportSchema = false)
@TypeConverters({DateConverter.class})
public abstract class SpendlyDatabase extends RoomDatabase {

    private static volatile SpendlyDatabase INSTANCE;

    public abstract UserProfileDao userProfileDao();
    public abstract TransactionDao transactionDao();
    public abstract CategoryDao categoryDao();
    public abstract BudgetDao budgetDao();
    public abstract SavingsGoalDao savingsGoalDao();
    public abstract SavingsContributionDao savingsContributionDao();
    public abstract RecurringBillDao recurringBillDao();
    public abstract NotificationHistoryDao notificationHistoryDao();

    public static SpendlyDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (SpendlyDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            SpendlyDatabase.class, "spendly-db")
                            .allowMainThreadQueries()
                            .fallbackToDestructiveMigration()
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    // Default categories and profile are ensured lazily by Repository
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public static void destroyInstance() {
        if (INSTANCE != null && INSTANCE.isOpen()) {
            INSTANCE.close();
        }
        INSTANCE = null;
    }
}
