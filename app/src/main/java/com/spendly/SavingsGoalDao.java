package com.spendly;

import java.util.List;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

public interface SavingsGoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SavingsGoal savingsGoal);

    @Query("DELETE FROM savings_goal WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM savings_goal ORDER BY createdAt DESC")
    List<SavingsGoal> getAllGoals();

    @Query("SELECT * FROM savings_goal WHERE id = :id")
    SavingsGoal getGoalById(int id);

    @Query("UPDATE savings_goal SET name = :name, target_amount_paise = :targetAmount, current_amount_paise = :currentAmount, deadline = :deadline, is_active = :isActive WHERE id = :id")
    void updateGoal(int id, String name, long targetAmount, long currentAmount, long deadline, boolean isActive);

    @Query("SELECT * FROM savings_goal WHERE is_active = 1")
    List<SavingsGoal> getActiveGoals();

    @Query("SELECT SUM(current_amount_paise) FROM savings_goal WHERE is_active = 1")
    Long getTotalCurrentAmount();

    @Query("SELECT SUM(target_amount_paise) FROM savings_goal WHERE is_active = 1")
    Long getTotalTargetAmount();
}