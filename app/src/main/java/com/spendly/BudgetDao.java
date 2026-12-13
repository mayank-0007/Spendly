package com.spendly;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Budget budget);

    @Query("DELETE FROM budget WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM budget")
    void deleteAll();

    @Query("SELECT * FROM budget WHERE categoryId = 0 LIMIT 1")
    Budget getOverallBudget();

    @Query("SELECT * FROM budget WHERE categoryId = :categoryId LIMIT 1")
    Budget getBudgetByCategory(int categoryId);

    @Query("SELECT * FROM budget WHERE monthStart <= :endDate AND monthEnd >= :startDate")
    List<Budget> getBudgetsInRange(long startDate, long endDate);

    @Query("SELECT * FROM budget ORDER BY categoryId ASC")
    List<Budget> getAllBudgets();

    @Query("UPDATE budget SET spentPaise = :spentPaise, monthlyLimitPaise = :monthlyLimitPaise WHERE id = :id")
    void updateBudget(int id, long spentPaise, long monthlyLimitPaise);
}
