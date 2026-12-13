package com.spendly;

import java.util.Date;

public class SavingsGoal {
    private int id;
    private String name;
    private long targetAmountPaise;
    private long currentAmountPaise;
    private long deadline; // timestamp in milliseconds
    private java.util.Date createdAt;
    private boolean isActive;

    public SavingsGoal() {
        this.id = 0;
        this.name = "New Goal";
        this.targetAmountPaise = 0;
        this.currentAmountPaise = 0;
        this.deadline = 0;
        this.createdAt = new java.util.Date();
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

    public java.util.Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.util.Date createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getRemainingPaise() { return targetAmountPaise - currentAmountPaise; }

    public double getCompletionPercentage() {
        if (targetAmountPaise == 0) return 0;
        return (double) currentAmountPaise / targetAmountPaise * 100;
    }

    public boolean isCompleted() { return currentAmountPaise >= targetAmountPaise; }

    @Override
    public String toString() {
        return "SavingsGoal{id=" + id + ", name='" + name + "', target=" + targetAmountPaise +
                ", current=" + currentAmountPaise + "}";
    }
}