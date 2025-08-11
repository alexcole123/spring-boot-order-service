package com.alex.orderservice.config;

import com.alex.orderservice.model.Product;
import com.alex.orderservice.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BasicDataLoader implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize basic product catalog for validation, check if database is empty
        if (productRepository.count() == 0) {
            // Add some sample products
            productRepository.save(new Product("LAPTOP001", "Gaming Laptop", "High performance gaming laptop"));
            productRepository.save(new Product("MOUSE001", "Wireless Mouse", "Cool wireless mouse"));
            productRepository.save(new Product("KEYBOARD001", "Mechanical Keyboard", "RGB mechanical keyboard"));
            productRepository.save(new Product("MONITOR001", "8K Monitor", "32 inch 8K monitor"));
            productRepository.save(new Product("HEADSET001", "Gaming Headset", "headset for gaming with surround sound"));
            
            System.out.println("Basic product catalog initialized for validation");
        }
    }
}