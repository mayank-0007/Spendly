package com.spendly;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface SavingsGoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SavingsGoal savingsGoal);

    @Query("DELETE FROM savings_goal WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM savings_goal")
    void deleteAll();

    @Query("SELECT * FROM savings_goal ORDER BY createdAt DESC, id DESC")
    List<SavingsGoal> getAllGoals();

    @Query("SELECT * FROM savings_goal WHERE id = :id")
    SavingsGoal getGoalById(int id);

    @Query("UPDATE savings_goal SET name = :name, target_amount_paise = :targetAmount, current_amount_paise = :currentAmount, deadline = :deadline, is_active = :isActive WHERE id = :id")
    void updateGoal(int id, String name, long targetAmount, long currentAmount, long deadline, boolean isActive);

    @Query("SELECT * FROM savings_goal WHERE is_active = 1 ORDER BY createdAt DESC")
    List<SavingsGoal> getActiveGoals();

    @Query("SELECT COALESCE(SUM(current_amount_paise), 0) FROM savings_goal WHERE is_active = 1")
    long getTotalCurrentAmount();

    @Query("SELECT COALESCE(SUM(target_amount_paise), 0) FROM savings_goal WHERE is_active = 1")
    long getTotalTargetAmount();
}
