package org.example.foodapp.model;

import java.util.List;

public class Menu {
    private String day;
    private List<FoodItem> items;

    public Menu(String dayName, List<FoodItem> items) {
        this.day = dayName;
        this.items = items;
    }

    public String getDay() {
        return day;
    }

    public List<FoodItem> getItems() {
        return items;
    }
}