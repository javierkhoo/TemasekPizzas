package com.temasekpizzas.controller;

import com.temasekpizzas.model.Category;
import com.temasekpizzas.model.Menu;
import com.temasekpizzas.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MenuControllerTest {
    private final Category mains = new Category(1, "Mains");
    private final Category pizza = new Category(2, "Pizza", mains);
    private final Category beverages = new Category(3, "Beverages");
    private final Category desserts = new Category(4, "Desserts");

    private final Product hawaiian = new Product(2, "Hawaiian Pizza", "",
            new BigDecimal("14.90"), null, pizza);
    private final Product cocoa = new Product(17, "Hot Chocolate", "",
            new BigDecimal("4.50"), null, beverages);
    private final Product cake = new Product(33, "Chocolate Lava Cake", "",
            new BigDecimal("6.90"), null, desserts);

    private Menu menu;
    private MenuController controller;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        menu.addProduct(cake);
        menu.addProduct(cocoa);
        menu.addProduct(hawaiian);

        controller = new MenuController(menu);
    }

    @Test
    void testRejectNullMenu() {
        assertThrows(IllegalArgumentException.class, () -> new MenuController(null));
    }

    @Test
    void testShowAllInIdOrder() {
        assertEquals(List.of(hawaiian, cocoa, cake), controller.getVisibleProducts(null, ""));
    }

    @Test
    void testParentCategoryIncludesChildProducts() {
        assertEquals(List.of(hawaiian), controller.getVisibleProducts(mains, null));
    }

    @Test
    void testSearchIgnoresCaseAndSurroundingSpaces() {
        assertEquals(List.of(cocoa, cake), controller.getVisibleProducts(null, "  cHoCoLaTe  "));
    }

    @Test
    void testCombineCategoryAndSearch() {
        assertEquals(List.of(cocoa), controller.getVisibleProducts(beverages, "chocolate"));
        assertEquals(List.of(cake), controller.getVisibleProducts(desserts, "chocolate"));
        assertTrue(controller.getVisibleProducts(mains, "chocolate").isEmpty());
    }

    @Test
    void testClearingSearchRestoresCategory() {
        assertTrue(controller.getVisibleProducts(beverages, "pizza").isEmpty());
        assertEquals(List.of(cocoa), controller.getVisibleProducts(beverages, "  "));
        assertEquals(3, menu.getAllProducts().size());
    }

    @Test
    void testControllerUsesCurrentMenu() {
        menu.removeProduct(cocoa.getId());
        assertEquals(List.of(cake), controller.getVisibleProducts(null, "chocolate"));
    }
}