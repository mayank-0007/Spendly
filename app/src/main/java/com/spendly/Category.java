package com.spendly;

public class Category {
    private int id;
    private String name;
    private int resId; // resource drawable id for the category icon/color
    private String type; // "income" or "expense"

    public Category() {
        this.id = 0;
        this.name = "General";
        this.resId = 0;
        this.type = "expense";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getResId() { return resId; }
    public void setResId(int resId) { this.resId = resId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() {
        return "Category{id=" + id + ", name='" + name + "'}";
    }
}