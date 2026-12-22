package com.temasekpizzas.data;

import com.temasekpizzas.model.Category;
import com.temasekpizzas.model.Menu;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuSeederTest {

    @Test
    void testMenuCategories() {
        Menu menu = MenuSeeder.createMenu();

        Category pizza = menu.getProductById(1).getCategory();
        Category mains = pizza.getParent();

        assertEquals("Pizza", pizza.getName());
        assertEquals("Mains", mains.getName());

        assertEquals(7, menu.getAllProducts().size());
        assertEquals(2, menu.getProductsByCategory(pizza).size());
        assertEquals(4, menu.getProductsByCategory(mains).size());
    }

    @Test
    void testMenusAreIndependent() {
        Menu first = MenuSeeder.createMenu();
        Menu second = MenuSeeder.createMenu();

        first.removeProduct(1);

        assertNull(first.getProductById(1));
        assertNotNull(second.getProductById(1));
    }
}