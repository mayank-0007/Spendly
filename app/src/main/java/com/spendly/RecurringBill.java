package com.spendly;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Calendar;
import java.util.Date;

@Entity(tableName = "recurring_bill")
public class RecurringBill {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private long amountPaise;
    private int type; // 0 = bill, 1 = subscription
    private int frequency; // 0 = weekly, 1 = monthly, 2 = yearly
    private long dueDate; // timestamp in milliseconds
    private int paymentMethod; // 0 = Cash, 1 = UPI, 2 = Debit Card, 3 = Credit Card, 4 = Bank Transfer
    private boolean isPaid;
    private Date createdAt;

    // Frequencies
    public static final int FREQUENCY_WEEKLY = 0;
    public static final int FREQUENCY_MONTHLY = 1;
    public static final int FREQUENCY_YEARLY = 2;

    // Types
    public static final int TYPE_BILL = 0;
    public static final int TYPE_SUBSCRIPTION = 1;

    public RecurringBill() {
        this.id = 0;
        this.title = "";
        this.amountPaise = 0;
        this.type = TYPE_BILL;
        this.frequency = FREQUENCY_MONTHLY;
        this.dueDate = new Date().getTime();
        this.paymentMethod = Transaction.PAYMENT_CASH;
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

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public static int getFrequencyLabelResId(int frequency) {
        switch (frequency) {
            case FREQUENCY_WEEKLY: return R.string.frequency_weekly;
            case FREQUENCY_MONTHLY: return R.string.frequency_monthly;
            case FREQUENCY_YEARLY: return R.string.frequency_yearly;
            default: return R.string.frequency_unknown;
        }
    }

    public String getFrequencyText() {
        switch (frequency) {
            case FREQUENCY_WEEKLY: return "Weekly";
            case FREQUENCY_MONTHLY: return "Monthly";
            case FREQUENCY_YEARLY: return "Yearly";
            default: return "Unknown";
        }
    }

    public String getTypeText() {
        return type == TYPE_SUBSCRIPTION ? "Subscription" : "Bill";
    }

    public long getNextDueDateMillis() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dueDate > 0 ? dueDate : System.currentTimeMillis());
        switch (frequency) {
            case FREQUENCY_WEEKLY:
                cal.add(Calendar.WEEK_OF_YEAR, 1);
                break;
            case FREQUENCY_YEARLY:
                cal.add(Calendar.YEAR, 1);
                break;
            case FREQUENCY_MONTHLY:
            default:
                cal.add(Calendar.MONTH, 1);
                break;
        }
        return cal.getTimeInMillis();
    }

    public String getAmountFormatted() {
        return CurrencyUtils.formatPaise(amountPaise);
    }

    @Override
    public String toString() {
        return "RecurringBill{id=" + id + ", title='" + title + "', amount=" + getAmountFormatted() +
                ", frequency=" + getFrequencyText() + ", paid=" + isPaid + "}";
    }
}
