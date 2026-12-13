package com.spendly;

import java.util.Date;

public class Transaction {
    private int id;
    private String title;
    private long amountPaise; // stored in paise for precision
    private int type; // 0 = Income, 1 = Expense
    private int categoryId;
    private long date; // timestamp in milliseconds
    private int paymentMethod; // 0 = Cash, 1 = UPI, 2 = Debit Card, 3 = Credit Card, 4 = Bank Transfer
    private String notes;
    private java.util.Date createdAt;

    // Transaction types
    public static final int TYPE_INCOME = 0;
    public static final int TYPE_EXPENSE = 1;

    // Payment methods
    public static final int PAYMENT_CASH = 0;
    public static final int PAYMENT_UPI = 1;
    public static final int PAYMENT_DEBIT_CARD = 2;
    public static final int PAYMENT_CREDIT_CARD = 3;
    public static final int PAYMENT_BANK_TRANSFER = 4;

    public Transaction() {
        this.id = 0;
        this.title = "";
        this.amountPaise = 0;
        this.type = TYPE_INCOME;
        this.categoryId = 1;
        this.date = new Date().getTime();
        this.paymentMethod = PAYMENT_CASH;
        this.notes = "";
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

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public int getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(int paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public java.util.Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.util.Date createdAt) { this.createdAt = createdAt; }

    public String getAmountFormatted() {
        long absAmount = Math.abs(amountPaise);
        if (absAmount % 100 == 0) {
            return "₹" + (amountPaise / 100);
        } else {
            return "₹" + String.format("%.2f", amountPaise / 100.0);
        }
    }

    public String getAmountWithSignFormatted() {
        if (type == TYPE_INCOME) {
            return "+ " + getAmountFormatted();
        } else {
            return "- " + getAmountFormatted();
        }
    }

    @Override
    public String toString() {
        return "Transaction{id=" + id + ", title='" + title + "', amount=" + getAmountFormatted() +
                ", type=" + (type == TYPE_INCOME ? "Income" : "Expense") + ", categoryId=" + categoryId + "}";
    }
}