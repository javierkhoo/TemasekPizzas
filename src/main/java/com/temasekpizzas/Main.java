package com.temasekpizzas;

import com.temasekpizzas.model.Category;
import com.temasekpizzas.model.Product;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        // Create Categories
        Category mains = new Category(1, "Mains");
        Category pizza = new Category(2, "Pizza", mains);

        // Create a Product
        Product hawaiianPizza = new Product(
                1,
                "Hawaiian Pizza",
                "Ham, Pineapple and Mozzarella Cheese",
                new BigDecimal("12.90"),
                null,
                pizza);

        // Test Product Attributes
        System.out.println("ID: " + hawaiianPizza.getId());
        System.out.println("Name: " + hawaiianPizza.getName());
        System.out.println("Description: " + hawaiianPizza.getDescription());
        System.out.println("Base Price: $" + hawaiianPizza.getBasePrice());
        System.out.println("Category: " + hawaiianPizza.getCategory().getName());

        // Test Category Hierarchy
        System.out.println("Parent Category: " + hawaiianPizza.getCategory().getParent().getName());

        // Test Price Modification
        hawaiianPizza.setBasePrice(new BigDecimal("14.90"));
        System.out.println("Updated Price: $" + hawaiianPizza.getBasePrice());

        // Test Invalid Price
        try {
            hawaiianPizza.setBasePrice(new BigDecimal("-5.00"));
        } catch (IllegalArgumentException e) {
            System.out.println("Validation: " + e.getMessage());
        }

        // Verify Invalid Price did NOT modify the Product
        System.out.println("Current Price: $" + hawaiianPizza.getBasePrice());
    }
}