package org.example.foodapp;

import org.example.foodapp.model.Menu;
import org.example.foodapp.model.FoodItem;

import java.util.List;

// singleton
public class AppData {
    private List<Menu> menus;
    private String password;

    public AppData(List<Menu> menus, String password) {
        this.menus = menus;
        this.password = password;
    }

    public List<Menu> getMenus() {
        return menus;
    }

    public String getPassword() {
        return password;
    }

    public synchronized void resetCounts() {
        for (Menu menu : menus) {
            for (FoodItem item : menu.getItems()) {
                item.resetCount();
            }
        }
    }

    public FoodItem findItem(String dayName, String foodName) {
        for (Menu menu : menus) {
            if (menu.getDay().equals(dayName)) {
                for (FoodItem item : menu.getItems()) {
                    if (item.getName().equals(foodName)) {
                        return item;
                    }
                }
            }
        }
        return null;
    }
}