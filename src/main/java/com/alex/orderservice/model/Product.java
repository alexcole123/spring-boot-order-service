package com.alex.orderservice.model;
import jakarta.persistence.*;

@Entity
@Table(name = "product") 
public class Product {
    @Id
    private String productId;  
    
    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private String description;

    public Product() {}

    public Product(String productId, String productName, String description) {
        this.productId = productId;
        this.productName = productName;
        this.description = description;
    }

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}