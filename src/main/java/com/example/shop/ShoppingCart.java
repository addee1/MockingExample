package com.example.shop;

public class ShoppingCart {
    private double totalPrice = 0.0;

    public void addItem(String name, double price) {
        totalPrice += price;
    }

    public double getTotalPrice(){
        return totalPrice;
    }
}
