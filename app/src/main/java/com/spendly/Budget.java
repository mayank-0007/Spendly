package com.spendly;

import java.util.Date;

public class Budget {
    private int id;
    private int categoryId; // 0 = overall, else specific category
    private long monthlyLimitPaise;
    private long spentPaise;
    private java.util.Date monthStart;
    private java.util.Date monthEnd;

    public Budget() {
        this.id = 0;
        this.categoryId = 0;
        this.monthlyLimitPaise = 0;
        this.spentPaise = 0;
        this.monthStart = new java.util.Date();
        this.monthEnd = new java.util.Date();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public long getMonthlyLimitPaise() { return monthlyLimitPaise; }
    public void setMonthlyLimitPaise(long monthlyLimitPaise) { this.monthlyLimitPaise = monthlyLimitPaise; }

    public long getSpentPaise() { return spentPaise; }
    public void setSpentPaise(long spentPaise) { this.spentPaise = spentPaise; }

    public java.util.Date getMonthStart() { return monthStart; }
    public void setMonthStart(java.util.Date monthStart) { this.monthStart = monthStart; }

    public java.util.Date getMonthEnd() { return monthEnd; }
    public void setMonthEnd(java.util.Date monthEnd) { this.monthEnd = monthEnd; }

    public long getRemainingPaise() { return monthlyLimitPaise - spentPaise; }

    public double getPercentageUsed() {
        if (monthlyLimitPaise == 0) return 0;
        return (double) spentPaise / monthlyLimitPaise * 100;
    }

    public boolean isOverBudget() { return spentPaise > monthlyLimitPaise; }

    @Override
    public String toString() {
        return "Budget{id=" + id + ", categoryId=" + categoryId + ", limit=" + monthlyLimitPaise +
                ", spent=" + spentPaise + "}";
    }
}