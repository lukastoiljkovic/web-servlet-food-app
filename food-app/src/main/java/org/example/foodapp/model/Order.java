package org.example.foodapp.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Order {
    private Map<String, String> choices; // dan i naziv jela

    public Order() {
        this.choices = new LinkedHashMap<>();
    }

    public void addChoice(String day, String foodName) {
        choices.put(day, foodName);
    }

    public Map<String, String> getChoices() {
        return choices;
    }
}