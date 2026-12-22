package com.temasekpizzas.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {

    private Cart cart;
    private Product margherita;
    private CartItem item1;
    private CartItem item2;

    @BeforeEach
    void setUp() {
        Category pizza = new Category(1, "Pizza");
        Category desserts = new Category(2, "Desserts");

        margherita = new Product(1, "Margherita Pizza", "Tomato and Mozzarella",
                new BigDecimal("12.90"), null, pizza);
        Product chocolateLavaCake = new Product(2, "Chocolate Lava Cake", "Warm Chocolate Cake",
                new BigDecimal("6.90"), null, desserts);

        item1 = new CartItem(1, margherita, 2);
        item2 = new CartItem(2, chocolateLavaCake, 3);
        cart = new Cart(1);
    }

    private void addSampleItems() {
        cart.addCartItem(item1);
        cart.addCartItem(item2);
    }

    @Test
    void testCartInitiallyEmpty() {
        assertTrue(cart.isCartEmpty());
        assertEquals(0, cart.getTotalQuantity());
        assertEquals(0, cart.getCartTotal().compareTo(BigDecimal.ZERO));
    }

    @Test
    void testAddCartItemsAndCalculateTotals() {
        addSampleItems();

        assertFalse(cart.isCartEmpty());
        assertEquals(2, cart.getAllCartItems().size());
        assertEquals(5, cart.getTotalQuantity());
        assertEquals(0, cart.getCartTotal().compareTo(new BigDecimal("46.50")));
    }

    @Test
    void testRetrieveCartItem() {
        addSampleItems();

        assertSame(item1, cart.getCartItemById(1));
        assertNull(cart.getCartItemById(99));
    }

    @Test
    void testRejectInvalidCartId() {
        assertThrows(IllegalArgumentException.class, () -> new Cart(0));
    }

    @Test
    void testRejectInvalidAdditionsAndPreserveCart() {
        addSampleItems();

        assertThrows(IllegalArgumentException.class, () -> cart.addCartItem(null));
        assertThrows(IllegalArgumentException.class,
                () -> cart.addCartItem(new CartItem(1, margherita, 1)));
        assertEquals(2, cart.getAllCartItems().size());
        assertSame(item1, cart.getCartItemById(1));
    }

    @Test
    void testUpdateQuantity() {
        addSampleItems();
        cart.updateQuantity(1, 1);

        assertEquals(1, item1.getQuantity());
        assertEquals(4, cart.getTotalQuantity());
        assertEquals(0, cart.getCartTotal().compareTo(new BigDecimal("33.60")));
    }

    @Test
    void testRejectNegativeQuantityAndPreserveState() {
        addSampleItems();
        cart.updateQuantity(1, 1);

        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(1, -1));
        assertEquals(1, item1.getQuantity());
        assertEquals(0, cart.getCartTotal().compareTo(new BigDecimal("33.60")));
    }

    @Test
    void testRejectQuantityUpdateOfUnknownCartItem() {
        addSampleItems();

        assertThrows(IllegalArgumentException.class, () -> cart.updateQuantity(99, 2));
    }

    @Test
    void testRemoveCartItemWhenQuantityReachesZero() {
        addSampleItems();
        cart.updateQuantity(1, 0);

        assertNull(cart.getCartItemById(1));
        assertEquals(0, cart.getCartTotal().compareTo(new BigDecimal("20.70")));
    }

    @Test
    void testRemoveRemainingCartItem() {
        addSampleItems();
        cart.updateQuantity(1, 0);
        cart.removeCartItem(2);

        assertTrue(cart.isCartEmpty());
        assertEquals(0, cart.getCartTotal().compareTo(BigDecimal.ZERO));
    }

    @Test
    void testEmptyCart() {
        addSampleItems();
        cart.emptyCart();

        assertTrue(cart.isCartEmpty());
        assertEquals(0, cart.getTotalQuantity());
        assertEquals(0, cart.getCartTotal().compareTo(BigDecimal.ZERO));
    }
}
