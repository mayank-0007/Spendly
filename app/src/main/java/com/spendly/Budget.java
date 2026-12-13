package com.spendly;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "budget")
public class Budget {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int categoryId; // 0 = overall, else specific category
    private long monthlyLimitPaise;
    private long spentPaise;
    private Date monthStart;
    private Date monthEnd;

    public Budget() {
        this.id = 0;
        this.categoryId = 0;
        this.monthlyLimitPaise = 0;
        this.spentPaise = 0;
        this.monthStart = new Date();
        this.monthEnd = new Date();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public long getMonthlyLimitPaise() { return monthlyLimitPaise; }
    public void setMonthlyLimitPaise(long monthlyLimitPaise) { this.monthlyLimitPaise = monthlyLimitPaise; }

    public long getSpentPaise() { return spentPaise; }
    public void setSpentPaise(long spentPaise) { this.spentPaise = spentPaise; }

    public Date getMonthStart() { return monthStart; }
    public void setMonthStart(Date monthStart) { this.monthStart = monthStart; }
    public void setMonthStart(long monthStartMillis) { this.monthStart = new Date(monthStartMillis); }

    public Date getMonthEnd() { return monthEnd; }
    public void setMonthEnd(Date monthEnd) { this.monthEnd = monthEnd; }
    public void setMonthEnd(long monthEndMillis) { this.monthEnd = new Date(monthEndMillis); }

    public long getRemainingPaise() { return monthlyLimitPaise - spentPaise; }

    public double getPercentageUsed() {
        if (monthlyLimitPaise <= 0) return 0;
        return (double) spentPaise / monthlyLimitPaise * 100.0;
    }

    public boolean isOverBudget() { return monthlyLimitPaise > 0 && spentPaise > monthlyLimitPaise; }

    public boolean isNearThreshold() {
        return monthlyLimitPaise > 0 && !isOverBudget() && getPercentageUsed() >= 80.0;
    }

    @Override
    public String toString() {
        return "Budget{id=" + id + ", categoryId=" + categoryId + ", limit=" + monthlyLimitPaise +
                ", spent=" + spentPaise + "}";
    }
}
