package com.temasekpizzas.model;

import java.math.BigDecimal;

public class CartItem {
    private final int id;
    private final Product product;
    private int quantity;

    public CartItem(int id, Product product, int quantity) {
        if(id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer!");
        }
        if(product == null) {
            throw new IllegalArgumentException("Invalid Product!");
        }

        this.id = id;
        this.product = product;
        setQuantity(quantity);
    }

    public int getId() {
        return this.id;
    }

    public Product getProduct() {
        return this.product;
    }

    public int getQuantity() {
        return this.quantity;
    }

    public void setQuantity(int quantity) {
        if(quantity <= 0) {
            throw new IllegalArgumentException("Invalid Quantity!");
        }
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        BigDecimal quantity = BigDecimal.valueOf(this.quantity);
        BigDecimal basePrice = this.product.getBasePrice();

        return basePrice.multiply(quantity);
    }
}