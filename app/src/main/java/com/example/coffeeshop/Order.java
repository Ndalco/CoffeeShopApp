package com.example.coffeeshop;

import java.util.HashMap;
import java.util.Map;

public class Order {
    public String name;
    public int quantity;
    public int totalPrice;
    public Map<String, Boolean> toppings;
    public long timestamp;

    public Order() {
        // Default constructor required for calls to DataSnapshot.getValue(Order.class)
    }

    public Order(String name, int quantity, int totalPrice, Map<String, Boolean> toppings) {
        this.name = name;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.toppings = toppings;
        this.timestamp = System.currentTimeMillis();
    }
}