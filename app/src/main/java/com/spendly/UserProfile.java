package com.spendly;

public class UserProfile {
    private int id;
    private String name;
    private double monthlyIncome; // stored as paise (long equivalent)
    private int themePreference; // 0 = default, 1 = dark, 2 = light
    private java.util.Date createdAt;

    public UserProfile() {
        this.id = 1;
        this.name = "User";
        this.monthlyIncome = 0;
        this.themePreference = 0;
        this.createdAt = new java.util.Date();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getMonthlyIncomePaise() { return (long) monthlyIncome * 100; }
    public void setMonthlyIncomePaise(long paise) { this.monthlyIncome = paise / 100.0; }

    public int getThemePreference() { return themePreference; }
    public void setThemePreference(int themePreference) { this.themePreference = themePreference; }

    public java.util.Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.util.Date createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "UserProfile{id=" + id + ", name='" + name + "', monthlyIncome=" + monthlyIncome + "}";
    }
}