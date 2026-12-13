package com.spendly;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

@Dao
public interface UserProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserProfile userProfile);

    @Query("SELECT * FROM user_profile WHERE id = 1")
    UserProfile getUserProfile();

    @Query("UPDATE user_profile SET name = :name, monthly_income = :monthlyIncomePaise, theme_preference = :themePreference WHERE id = 1")
    void updateUserProfile(String name, long monthlyIncomePaise, int themePreference);

    @Query("DELETE FROM user_profile")
    void deleteAll();
}
