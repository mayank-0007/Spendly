package com.spendly;

import java.util.List;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

public interface SavingsContributionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SavingsContribution savingsContribution);

    @Query("DELETE FROM savings_contribution WHERE goalId = :goalId")
    void deleteByGoalId(int goalId);

    @Query("SELECT * FROM savings_contribution WHERE goalId = :goalId ORDER BY date DESC")
    List<SavingsContribution> getContributionsByGoal(int goalId);

    @Query("SELECT SUM(amountPaise) FROM savings_contribution WHERE goalId = :goalId")
    Long getTotalContributedByGoal(int goalId);

    @Query("SELECT * FROM savings_contribution ORDER BY date DESC")
    List<SavingsContribution> getAllContributions();

    @Query("UPDATE savings_contribution SET amountPaise = :amountPaise WHERE id = :id")
    void updateContribution(int id, long amountPaise);
}