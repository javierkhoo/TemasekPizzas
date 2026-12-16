package com.temasekpizzas.model;

import java.math.BigDecimal;

public class Product {
    private final int id;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private String imagePath;
    private Category category;

    public Product(int id, String name, String description, BigDecimal basePrice, String imagePath, Category category) {
        if(id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer!");
        }

        this.id = id;
        this.name = name;
        this.description = description;
        setBasePrice(basePrice);
        this.imagePath = imagePath;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        if(basePrice == null || basePrice.signum() <= 0) {
            throw new IllegalArgumentException("Invalid Product Price!");
        }
        this.basePrice = basePrice;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}