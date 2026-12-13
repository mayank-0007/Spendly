package com.spendly;

import java.util.Date;

public class SavingsContribution {
    private int id;
    private int goalId;
    private long amountPaise;
    private java.util.Date date;
    private String notes;

    public SavingsContribution() {
        this.id = 0;
        this.goalId = 0;
        this.amountPaise = 0;
        this.date = new java.util.Date();
        this.notes = "";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGoalId() { return goalId; }
    public void setGoalId(int goalId) { this.goalId = goalId; }

    public long getAmountPaise() { return amountPaise; }
    public void setAmountPaise(long amountPaise) { this.amountPaise = amountPaise; }

    public java.util.Date getDate() { return date; }
    public void setDate(java.util.Date date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getAmountFormatted() {
        if (amountPaise % 100 == 0) {
            return "₹" + (amountPaise / 100);
        } else {
            return "₹" + String.format("%.2f", amountPaise / 100.0);
        }
    }

    @Override
    public String toString() {
        return "SavingsContribution{id=" + id + ", goalId=" + goalId + ", amount=" + getAmountFormatted() + "}";
    }
}