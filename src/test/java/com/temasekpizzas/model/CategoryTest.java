package com.temasekpizzas.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CategoryTest {

    @Test
    void testRootCategory() {
        Category mains = new Category(1, "Mains");

        assertEquals(1, mains.getId());
        assertEquals("Mains", mains.getName());
        assertNull(mains.getParent());
        assertSame(mains, mains.getRootCategory());
    }

    @Test
    void testCategoryHierarchy() {
        Category mains = new Category(1, "Mains");
        Category pizza = new Category(2, "Pizza", mains);
        Category vegetarianPizza = new Category(3, "Vegetarian Pizza", pizza);

        assertSame(mains, pizza.getParent());
        assertSame(mains, pizza.getRootCategory());
        assertSame(mains, vegetarianPizza.getRootCategory());
        assertTrue(pizza.isWithin(mains));
        assertTrue(vegetarianPizza.isWithin(pizza));
        assertFalse(mains.isWithin(pizza));
    }

    @Test
    void testInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> new Category(-1, "Pizza"));
        assertThrows(IllegalArgumentException.class, () -> new Category(0, "Pizza"));
    }

    @Test
    void testPreventCategoryCycleAndPreserveHierarchy() {
        Category mains = new Category(1, "Mains");
        Category pizza = new Category(2, "Pizza", mains);
        Category vegetarianPizza = new Category(3, "Vegetarian Pizza", pizza);

        assertThrows(IllegalArgumentException.class, () -> mains.setParent(vegetarianPizza));
        assertNull(mains.getParent());
        assertSame(mains, vegetarianPizza.getRootCategory());
    }
}
