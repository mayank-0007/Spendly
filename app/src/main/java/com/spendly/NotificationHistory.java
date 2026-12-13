package com.spendly;

import java.util.Date;

public class NotificationHistory {
    private int id;
    private String title;
    private String message;
    private int type; // 0 = budget, 1 = overspending, 2 = bill, 3 = savings
    private long timestamp;
    private boolean isRead;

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
        return java.text.DateFormat.getDateTimeInstance().format(new java.util.Date(timestamp));
    }

    @Override
    public String toString() {
        return "NotificationHistory{id=" + id + ", title='" + title + "', type=" + type +
                ", read=" + isRead + "}";
    }
}