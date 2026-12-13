package com.spendly;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "notification_history")
public class NotificationHistory {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String title;
    private String message;
    private int type; // 0 = budget, 1 = overspending, 2 = bill, 3 = savings
    private long timestamp;
    private boolean isRead;

    public static final int TYPE_BUDGET = 0;
    public static final int TYPE_OVERSPENDING = 1;
    public static final int TYPE_BILL = 2;
    public static final int TYPE_SAVINGS = 3;

    public NotificationHistory() {
        this.id = 0;
        this.title = "";
        this.message = "";
        this.type = 0;
        this.timestamp = new Date().getTime();
        this.isRead = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public String getTimestampFormatted() {
        return java.text.DateFormat.getDateTimeInstance().format(new Date(timestamp));
    }

    @Override
    public String toString() {
        return "NotificationHistory{id=" + id + ", title='" + title + "', type=" + type +
                ", read=" + isRead + "}";
    }
}
