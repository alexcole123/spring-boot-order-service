package com.alex.orderservice.model;

public enum OrderStatus {  
    NEW("New"),
    PAID("Paid"),           
    CANCELLED("Cancelled");
    
    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canBePaid() {
        return this == NEW;
    }

    public boolean canBeCancelled() {
        return this == NEW;
    }
}