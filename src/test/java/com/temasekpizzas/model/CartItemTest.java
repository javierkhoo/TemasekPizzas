package com.temasekpizzas.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CartItemTest {

    private Product margherita;

    @BeforeEach
    void setUp() {
        Category pizza = new Category(1, "Pizza");
        margherita = new Product(1, "Margherita Pizza", "Tomato and Mozzarella",
                new BigDecimal("12.90"), null, pizza);
    }

    @Test
    void testCartItemAttributes() {
        CartItem item = new CartItem(1, margherita, 2);

        assertEquals(1, item.getId());
        assertSame(margherita, item.getProduct());
        assertEquals(2, item.getQuantity());
    }

    @Test
    void testSubtotal() {
        CartItem item = new CartItem(1, margherita, 2);

        assertEquals(0, item.getSubtotal().compareTo(new BigDecimal("25.80")));
    }

    @Test
    void testInvalidCartItemId() {
        assertThrows(IllegalArgumentException.class, () -> new CartItem(0, margherita, 2));
    }

    @Test
    void testNullProduct() {
        assertThrows(IllegalArgumentException.class, () -> new CartItem(3, null, 2));
    }

    @Test
    void testInvalidQuantity() {
        assertThrows(IllegalArgumentException.class, () -> new CartItem(3, margherita, 0));
        assertThrows(IllegalArgumentException.class, () -> new CartItem(3, margherita, -1));
    }
}
