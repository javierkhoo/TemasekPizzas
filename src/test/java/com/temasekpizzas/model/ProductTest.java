package com.temasekpizzas.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private Category mains;
    private Category pizza;
    private Product hawaiianPizza;

    @BeforeEach
    void setUp() {
        mains = new Category(1, "Mains");
        pizza = new Category(2, "Pizza", mains);
        hawaiianPizza = new Product(
                1, "Hawaiian Pizza", "Ham, Pineapple and Mozzarella Cheese",
                new BigDecimal("12.90"), null, pizza);
    }

    @Test
    void testProductCreation() {
        assertEquals(1, hawaiianPizza.getId());
        assertEquals("Hawaiian Pizza", hawaiianPizza.getName());
        assertEquals("Ham, Pineapple and Mozzarella Cheese", hawaiianPizza.getDescription());
        assertEquals(0, hawaiianPizza.getBasePrice().compareTo(new BigDecimal("12.90")));
        assertSame(pizza, hawaiianPizza.getCategory());
        assertEquals("Pizza", hawaiianPizza.getCategory().getName());
        assertSame(mains, hawaiianPizza.getCategory().getParent());
        assertEquals("Mains", hawaiianPizza.getCategory().getParent().getName());
        assertNull(hawaiianPizza.getImagePath());
    }

    @Test
    void testPriceUpdate() {
        hawaiianPizza.setBasePrice(new BigDecimal("14.90"));

        assertEquals(0, hawaiianPizza.getBasePrice().compareTo(new BigDecimal("14.90")));
    }

    @Test
    void testInvalidPrice() {
        assertThrows(IllegalArgumentException.class, () -> hawaiianPizza.setBasePrice(null));
        assertThrows(IllegalArgumentException.class,
                () -> hawaiianPizza.setBasePrice(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> hawaiianPizza.setBasePrice(new BigDecimal("-5.00")));
    }

    @Test
    void testPreservePriceAfterInvalidUpdate() {
        hawaiianPizza.setBasePrice(new BigDecimal("14.90"));

        assertThrows(IllegalArgumentException.class,
                () -> hawaiianPizza.setBasePrice(new BigDecimal("-5.00")));
        assertEquals(0, hawaiianPizza.getBasePrice().compareTo(new BigDecimal("14.90")));
    }
}
