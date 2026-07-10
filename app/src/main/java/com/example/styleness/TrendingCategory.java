package com.example.styleness;

public class TrendingCategory {
    private String name;
    private int iconResId;

    public TrendingCategory(String name, int iconResId) {
        this.name = name;
        this.iconResId = iconResId;
    }

    public String getName() { return name; }
    public int getIconResId() { return iconResId; }
}