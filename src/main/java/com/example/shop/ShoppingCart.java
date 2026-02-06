package com.example.shop;

import java.util.HashMap;
import java.util.Map;
public class ShoppingCart {
    //private double totalPrice = 0.0;
    private final Map<String, Item> items = new HashMap<>();

    public void addItem(String name, double price) {
        items.putIfAbsent(name, new Item(price, 0));
        items.get(name).quantity++;
    }

    public double getTotalPrice(){
        return items.values().stream()
                .mapToDouble(item -> item.price * item.quantity)
                .sum();
    }

    public void updateQuantity(String name, int quantity) {
        if (items.containsKey(name)) {
            items.get(name).quantity = quantity;
        }
    }

    public void removeItem(String name) {
        items.remove(name);
    }


    private static class Item {
        double price;
        int quantity;

        Item(double price, int quantity) {
            this.price = price;
            this.quantity = quantity;
        }
    }
}
