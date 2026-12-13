package com.spendly;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "category")
public class Category {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private int resId; // resource drawable or color id for the category
    private String type; // "income" or "expense"

    public Category() {
        this.id = 0;
        this.name = "General";
        this.resId = 0;
        this.type = "expense";
    }

    @Ignore
    public Category(String name, int resId, String type) {
        this.id = 0;
        this.name = name;
        this.resId = resId;
        this.type = type;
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
