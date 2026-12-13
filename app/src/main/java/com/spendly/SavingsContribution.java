package com.spendly;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "savings_contribution")
public class SavingsContribution {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int goalId;
    private long amountPaise;
    private Date date;
    private String notes;

    public SavingsContribution() {
        this.id = 0;
        this.goalId = 0;
        this.amountPaise = 0;
        this.date = new Date();
        this.notes = "";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGoalId() { return goalId; }
    public void setGoalId(int goalId) { this.goalId = goalId; }

    public long getAmountPaise() { return amountPaise; }
    public void setAmountPaise(long amountPaise) { this.amountPaise = amountPaise; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getAmountFormatted() {
        return CurrencyUtils.formatPaise(amountPaise);
    }

    @Override
    public String toString() {
        return "SavingsContribution{id=" + id + ", goalId=" + goalId + ", amount=" + getAmountFormatted() + "}";
    }
}
