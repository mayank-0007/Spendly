package com.spendly;

import java.util.List;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

public interface UserProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserProfile userProfile);

    @Query("SELECT * FROM user_profile WHERE id = 1")
    UserProfile getUserProfile();

    @Query("UPDATE user_profile SET name = :name, monthly_income = :monthlyIncome, theme_preference = :themePreference WHERE id = 1")
    void updateUserProfile(String name, double monthlyIncome, int themePreference);
}