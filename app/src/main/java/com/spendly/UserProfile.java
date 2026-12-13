package com.spendly;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "user_profile")
public class UserProfile {
    @PrimaryKey
    private int id;

    private String name;

    @ColumnInfo(name = "monthly_income")
    private long monthlyIncomePaise;

    @ColumnInfo(name = "theme_preference")
    private int themePreference; // 0 = default, 1 = dark, 2 = light

    @ColumnInfo(name = "created_at")
    private Date createdAt;

    public UserProfile() {
        this.id = 1;
        this.name = "User";
        this.monthlyIncomePaise = 0;
        this.themePreference = 0;
        this.createdAt = new Date();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getMonthlyIncomePaise() { return monthlyIncomePaise; }
    public void setMonthlyIncomePaise(long paise) { this.monthlyIncomePaise = paise; }

    public double getMonthlyIncome() { return monthlyIncomePaise / 100.0; }

    public int getThemePreference() { return themePreference; }
    public void setThemePreference(int themePreference) { this.themePreference = themePreference; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "UserProfile{id=" + id + ", name='" + name + "', monthlyIncomePaise=" + monthlyIncomePaise + "}";
    }
}
