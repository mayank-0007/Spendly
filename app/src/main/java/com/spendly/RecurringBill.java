package com.spendly;

import java.util.Date;

public class RecurringBill {
    private int id;
    private String title;
    private long amountPaise;
    private int type; // 0 = bill, 1 = subscription
    private int frequency; // 0 = weekly, 1 = monthly, 2 = yearly
    private long dueDate; // timestamp in milliseconds
    private int paymentMethod; // 0 = Cash, 1 = UPI, 2 = Debit Card, 3 = Credit Card, 4 = Bank Transfer
    private boolean isPaid;
    private java.util.Date createdAt;

    // Frequencies
    public static final FREQUENCY_WEEKLY = 0;
    public static final FREQUENCY_MONTHLY = 1;
    public static final FREQUENCY_YEARLY = 2;

    // Types
    public static final TYPE_BILL = 0;
    public static final TYPE_SUBSCRIPTION = 1;

    public RecurringBill() {
        this.id = 0;
        this.title = "";
        this.amountPaise = 0;
        this.type = TYPE_BILL;
        this.frequency = FREQUENCY_MONTHLY;
        this.dueDate = new Date().getTime();
        this.paymentMethod = PAYMENT_CASH;
        this.isPaid = false;
        this.createdAt = new Date();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public long getAmountPaise() { return amountPaise; }
    public void setAmountPaise(long amountPaise) { this.amountPaise = amountPaise; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public int getFrequency() { return frequency; }
    public void setFrequency(int frequency) { this.frequency = frequency; }

    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }

    public int getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(int paymentMethod) { this.paymentMethod = paymentMethod; }

    public boolean isPaid() { return isPaid; }
    public void setPaid(boolean paid) { isPaid = paid; }

    public java.util.Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.util.Date createdAt) { this.createdAt = createdAt; }

    public static int getFrequencyLabelResId(int frequency) {
        switch (frequency) {
            case 0: return android.R.string weekly;
            case 1: return android.R.string monthly;
            case 2: return android.R.string yearly;
            default: return 0;
        }
    }

    public String getFrequencyText() {
        switch (frequency) {
            case 0: return "Weekly";
            case 1: return "Monthly";
            case 2: return "Yearly";
            default: return "Unknown";
        }
    }

    public String getAmountFormatted() {
        if (amountPaise % 100 == 0) {
            return "₹" + (amountPaise / 100);
        } else {
            return "₹" + String.format("%.2f", amountPaise / 100.0);
        }
    }

    @Override
    public String toString() {
        return "RecurringBill{id=" + id + ", title='" + title + "', amount=" + getAmountFormatted() +
                ", frequency=" + getFrequencyText() + ", paid=" + isPaid + "}";
    }
}