package org.example.foodapp.model;

public class FoodItem {
    private String name;
    private int count;

    public FoodItem(String name) {
        this.name = name;
        this.count = 0;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }

    public synchronized void incrementCount() {
        this.count++;
    }

    public synchronized void resetCount() {
        this.count = 0;
    }
}