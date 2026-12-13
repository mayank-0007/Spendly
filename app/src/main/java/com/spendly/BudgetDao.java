package com.spendly;

import java.util.List;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

public interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Budget budget);

    @Query("DELETE FROM budget WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM budget WHERE categoryId = 0")
    Budget getOverallBudget();

    @Query("SELECT * FROM budget WHERE categoryId = :categoryId")
    Budget getBudgetByCategory(int categoryId);

    @Query("SELECT * FROM budget WHERE monthStart <= :endDate AND monthEnd >= :startDate")
    List<Budget> getBudgetsInRange(long startDate, long endDate);

    @Query("SELECT * FROM budget ORDER BY categoryId")
    List<Budget> getAllBudgets();

    @Query("UPDATE budget SET spentPaise = :spentPaise, monthlyLimitPaise = :monthlyLimitPaise WHERE id = :id")
    void updateBudget(int id, long spentPaise, long monthlyLimitPaise);
}