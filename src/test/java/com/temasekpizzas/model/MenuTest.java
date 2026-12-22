package com.temasekpizzas.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MenuTest {

    private Category mains;
    private Category pizza;
    private Category vegetarianPizza;
    private Category desserts;
    private Product margherita;
    private Product carbonara;
    private Product chocolateLavaCake;
    private Menu menu;

    @BeforeEach
    void setUp() {
        mains = new Category(1, "Mains");
        pizza = new Category(2, "Pizza", mains);
        Category pasta = new Category(3, "Pasta", mains);
        vegetarianPizza = new Category(4, "Vegetarian Pizza", pizza);
        desserts = new Category(5, "Desserts");

        margherita = new Product(1, "Margherita Pizza", "Tomato and Mozzarella",
                new BigDecimal("12.90"), null, vegetarianPizza);
        carbonara = new Product(2, "Carbonara", "Creamy Pasta",
                new BigDecimal("13.90"), null, pasta);
        chocolateLavaCake = new Product(3, "Chocolate Lava Cake", "Warm Chocolate Cake",
                new BigDecimal("6.90"), null, desserts);

        menu = new Menu();
        menu.addProduct(margherita);
        menu.addProduct(carbonara);
        menu.addProduct(chocolateLavaCake);
    }

    @Test
    void testAddAndRetrieveProducts() {
        assertEquals(3, menu.getAllProducts().size());
        assertSame(margherita, menu.getProductById(1));
        assertNull(menu.getProductById(99));
    }

    @Test
    void testRecursiveCategoryFiltering() {
        assertEquals(2, menu.getProductsByCategory(mains).size());
        assertEquals(1, menu.getProductsByCategory(pizza).size());
        assertEquals(1, menu.getProductsByCategory(desserts).size());
        assertSame(mains, vegetarianPizza.getRootCategory());
    }

    @Test
    void testRejectNullCategory() {
        assertThrows(IllegalArgumentException.class, () -> menu.getProductsByCategory(null));
    }

    @Test
    void testSearchProducts() {
        assertEquals(1, menu.searchProducts("PIZZA").size());
        assertTrue(menu.searchProducts("Burger").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> menu.searchProducts(null));
    }

    @Test
    void testRejectInvalidAdditions() {
        assertThrows(IllegalArgumentException.class, () -> menu.addProduct(margherita));
        assertThrows(IllegalArgumentException.class, () -> menu.addProduct(null));
        assertEquals(3, menu.getAllProducts().size());
    }

    @Test
    void testEditProduct() {
        menu.editProduct(1, "Premium Margherita Pizza", "Extra Cheese",
                new BigDecimal("15.90"), null, vegetarianPizza);

        assertEquals("Premium Margherita Pizza", margherita.getName());
        assertEquals(new BigDecimal("15.90"), margherita.getBasePrice());
        assertEquals("Extra Cheese", margherita.getDescription());
        assertSame(vegetarianPizza, margherita.getCategory());
    }

    @Test
    void testPreserveProductAfterInvalidEdit() {
        menu.editProduct(1, "Premium Margherita Pizza", "Extra Cheese",
                new BigDecimal("15.90"), null, vegetarianPizza);

        assertThrows(IllegalArgumentException.class, () -> menu.editProduct(
                1, "Invalid", "Invalid", new BigDecimal("-1.00"), null, vegetarianPizza));

        assertEquals("Premium Margherita Pizza", margherita.getName());
        assertEquals(new BigDecimal("15.90"), margherita.getBasePrice());
        assertEquals("Extra Cheese", margherita.getDescription());
    }

    @Test
    void testRejectEditOfNonExistentProduct() {
        assertThrows(IllegalArgumentException.class, () -> menu.editProduct(
                99, "Invalid", "Invalid", new BigDecimal("15.90"), null, null));
        assertNull(menu.getProductById(99));
    }

    @Test
    void testIncompleteProductIsSkippedByFilteringAndSearch() {
        Product incomplete = new Product(4, null, "", new BigDecimal("1.00"), null, null);
        menu.addProduct(incomplete);

        assertEquals(2, menu.getProductsByCategory(mains).size());
        assertEquals(1, menu.searchProducts("PIZZA").size());
    }

    @Test
    void testRemoveProduct() {
        menu.removeProduct(2);

        assertNull(menu.getProductById(2));
        assertEquals(2, menu.getAllProducts().size());
    }
}
