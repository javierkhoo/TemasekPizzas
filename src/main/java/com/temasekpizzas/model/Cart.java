package com.temasekpizzas.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    private final int id;
    private final Map<Integer, CartItem> items; // cartItemId -> CartItem
    // private final Customer customer;

    public Cart(int id) {
        if(id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer!");
        }

        this.id = id;
        this.items = new HashMap<>();
    }

    public int getId() {
        return this.id;
    }

    public List<CartItem> getAllCartItems() {
        List<CartItem> result = new ArrayList<>();

        for(CartItem cartItem : items.values()) {
            result.add(cartItem);
        }

        return result;
    }

    public CartItem getCartItemById(int id) {
        return items.get(id);
    }

    public void addCartItem(CartItem cartItem) {
        if(cartItem == null) {
            throw new IllegalArgumentException("Invalid CartItem!");
        }
        if(items.containsKey(cartItem.getId())) {
            throw new IllegalArgumentException("Duplicated CartItem ID!");
        }

        items.put(cartItem.getId(), cartItem);
    }

    public void removeCartItem(int id) {
        items.remove(id);
    }

    public BigDecimal getCartTotal() {
        BigDecimal result = BigDecimal.ZERO;

        for(CartItem cartItem : items.values()) {
            result = result.add(cartItem.getSubtotal());
        }

        return result;
    }

    public int getTotalQuantity() {
        int result = 0;

        for(CartItem cartItem : items.values()) {
            result += cartItem.getQuantity();
        }

        return result;
    }

    public void updateQuantity(int id, int quantity) {
        CartItem cartItem = getCartItemById(id);

        if(cartItem == null) {
            throw new IllegalArgumentException("CartItem Not Found!");
        }

        if(quantity == 0) {
            removeCartItem(id);
        } else {
            cartItem.setQuantity(quantity);
        }
    }

    public void emptyCart() {
        items.clear();
    }

    public boolean isCartEmpty() {
        return items.isEmpty();
    }
}