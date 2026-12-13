package com.spendly;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface SavingsContributionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(SavingsContribution savingsContribution);

    @Query("DELETE FROM savings_contribution WHERE goalId = :goalId")
    void deleteByGoalId(int goalId);

    @Query("DELETE FROM savings_contribution")
    void deleteAll();

    @Query("SELECT * FROM savings_contribution WHERE goalId = :goalId ORDER BY date DESC")
    List<SavingsContribution> getContributionsByGoal(int goalId);

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM savings_contribution WHERE goalId = :goalId")
    long getTotalContributedByGoal(int goalId);

    @Query("SELECT * FROM savings_contribution ORDER BY date DESC")
    List<SavingsContribution> getAllContributions();

    @Query("UPDATE savings_contribution SET amountPaise = :amountPaise WHERE id = :id")
    void updateContribution(int id, long amountPaise);
}
