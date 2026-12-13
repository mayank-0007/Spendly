package com.spendly;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "savings_goal")
public class SavingsGoal {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;

    @ColumnInfo(name = "target_amount_paise")
    private long targetAmountPaise;

    @ColumnInfo(name = "current_amount_paise")
    private long currentAmountPaise;

    private long deadline; // timestamp in milliseconds
    private Date createdAt;

    @ColumnInfo(name = "is_active")
    private boolean isActive;

    public SavingsGoal() {
        this.id = 0;
        this.name = "New Goal";
        this.targetAmountPaise = 0;
        this.currentAmountPaise = 0;
        this.deadline = 0;
        this.createdAt = new Date();
        this.isActive = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getTargetAmountPaise() { return targetAmountPaise; }
    public void setTargetAmountPaise(long targetAmountPaise) { this.targetAmountPaise = targetAmountPaise; }

    public long getCurrentAmountPaise() { return currentAmountPaise; }
    public void setCurrentAmountPaise(long currentAmountPaise) { this.currentAmountPaise = currentAmountPaise; }

    public long getDeadline() { return deadline; }
    public void setDeadline(long deadline) { this.deadline = deadline; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getRemainingPaise() { return Math.max(0L, targetAmountPaise - currentAmountPaise); }

    public double getCompletionPercentage() {
        if (targetAmountPaise <= 0) return 0;
        return Math.min(100.0, (double) currentAmountPaise / targetAmountPaise * 100.0);
    }

    public boolean isCompleted() { return targetAmountPaise > 0 && currentAmountPaise >= targetAmountPaise; }

    @Override
    public String toString() {
        return "SavingsGoal{id=" + id + ", name='" + name + "', target=" + targetAmountPaise +
                ", current=" + currentAmountPaise + "}";
    }
}
