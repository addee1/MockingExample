package com.example.shop;

import java.util.HashMap;
import java.util.Map;
public class ShoppingCart {
    //private double totalPrice = 0.0;
    private final Map<String, Item> items = new HashMap<>();
    private double discount = 0.0;

    public void addItem(String name, double price) {
        items.putIfAbsent(name, new Item(price, 0));
        items.get(name).quantity++;
    }

    public double getTotalPrice(){
        double total = items.values().stream()
                .mapToDouble(item -> item.price * item.quantity)
                .sum();
        return total * (1 - discount);
    }

    public void updateQuantity(String name, int quantity) {
        if (!items.containsKey(name)){
            return;
        }
        if (quantity <= 0) {
            items.remove(name);
            return;
        }

        items.get(name).quantity = quantity;

    }

    public void applyDiscount(double discount){
        if (discount < 0 || discount > 1) {
            return;
        }
        this.discount = discount;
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
