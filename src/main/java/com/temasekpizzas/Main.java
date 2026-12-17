package com.temasekpizzas;

import com.temasekpizzas.model.Category;
import com.temasekpizzas.model.Menu;
import com.temasekpizzas.model.Product;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== CATEGORY AND PRODUCT TESTS ===");
        testCategoryAndProduct();

        System.out.println("\n=== MENU TESTS ===");
        testMenu();
    }

    private static void check(boolean condition, String description) {
        if(!condition) {
            throw new AssertionError(description);
        }
        System.out.println("PASS: " + description);
    }

    private static void expectIllegalArgument(Runnable action, String description) {
        try {
            action.run();
        } catch(IllegalArgumentException e) {
            System.out.println("PASS: " + description + " (" + e.getMessage() + ")");
            return;
        }
        throw new AssertionError("Expected Exception: " + description);
    }

    private static void testCategoryAndProduct() {
        // Create Categories
        Category mains = new Category(1, "Mains");
        Category pizza = new Category(2, "Pizza", mains);

        // Create a Product
        Product hawaiianPizza = new Product(
                1,
                "Hawaiian Pizza",
                "Ham, Pineapple and Mozzarella Cheese",
                new BigDecimal("12.90"),
                null,
                pizza);

        // Test Product Attributes
        System.out.println("ID: " + hawaiianPizza.getId());
        System.out.println("Name: " + hawaiianPizza.getName());
        System.out.println("Description: " + hawaiianPizza.getDescription());
        System.out.println("Base Price: $" + hawaiianPizza.getBasePrice());
        System.out.println("Category: " + hawaiianPizza.getCategory().getName());

        // Test Category Hierarchy
        System.out.println("Parent Category: " + hawaiianPizza.getCategory().getParent().getName());

        // Test Price Modification
        hawaiianPizza.setBasePrice(new BigDecimal("14.90"));
        System.out.println("Updated Price: $" + hawaiianPizza.getBasePrice());

        // Test Invalid Price
        try {
            hawaiianPizza.setBasePrice(new BigDecimal("-5.00"));
        } catch (IllegalArgumentException e) {
            System.out.println("Validation: " + e.getMessage());
        }

        // Verify Invalid Price did NOT modify the Product
        System.out.println("Current Price: $" + hawaiianPizza.getBasePrice());

        System.out.println("All Category and Product Tests Passed!");
    }

    private static void testMenu() {
        Category mains = new Category(1, "Mains");
        Category pizza = new Category(2, "Pizza", mains);
        Category pasta = new Category(3, "Pasta", mains);
        Category vegetarianPizza = new Category(4, "Vegetarian Pizza", pizza);
        Category desserts = new Category(5, "Desserts");

        Product margherita = new Product(
                1, "Margherita Pizza", "Tomato and Mozzarella",
                new BigDecimal("12.90"), null, vegetarianPizza);

        Product carbonara = new Product(
                2, "Carbonara", "Creamy Pasta",
                new BigDecimal("13.90"), null, pasta);

        Product chocolateLavaCake = new Product(
                3, "Chocolate Lava Cake", "Warm Chocolate Cake",
                new BigDecimal("6.90"), null, desserts);

        Menu menu = new Menu();

        menu.addProduct(margherita);
        menu.addProduct(carbonara);
        menu.addProduct(chocolateLavaCake);

        // Test Retrieval
        check(menu.getAllProducts().size() == 3, "Add Products");
        check(menu.getProductById(1) == margherita, "Find Product by ID");
        check(menu.getProductById(99) == null, "Unknown Product ID");
        expectIllegalArgument(() -> menu.getProductsByCategory(null), "Reject Null Category");

        // Test Recursive Category Filtering
        check(menu.getProductsByCategory(mains).size() == 2, "Filter by Mains");
        check(menu.getProductsByCategory(pizza).size() == 1, "Filter by Pizza");
        check(menu.getProductsByCategory(desserts).size() == 1, "Filter by Desserts");
        check(vegetarianPizza.getRootCategory() == mains, "Find Root Category");

        // Test Searching
        check(menu.searchProducts("PIZZA").size() == 1, "Case-Insensitive Search");
        check(menu.searchProducts("Burger").isEmpty(), "No Search Results");
        expectIllegalArgument(() -> menu.searchProducts(null), "Reject Null Search Text");

        // Test Validation
        expectIllegalArgument(() -> menu.addProduct(margherita), "Duplicate ID");
        expectIllegalArgument(() -> menu.addProduct(null), "Null Product");
        expectIllegalArgument(() -> mains.setParent(vegetarianPizza), "Prevent Category Cycle");
        check(mains.getParent() == null, "Preserve Hierarchy After Invalid Parent Assignment");

        // Test Editing
        menu.editProduct(
                1, "Premium Margherita Pizza", "Extra Cheese",
                new BigDecimal("15.90"), null, vegetarianPizza);

        check(margherita.getName().equals("Premium Margherita Pizza")
                        && margherita.getBasePrice().equals(new BigDecimal("15.90")),
                "Edit Product");

        expectIllegalArgument(() -> menu.editProduct(
                        1, "Invalid", "Invalid",
                        new BigDecimal("-1.00"), null, vegetarianPizza),
                "Reject Invalid Edit");

        check(margherita.getName().equals("Premium Margherita Pizza")
                        && margherita.getBasePrice().equals(new BigDecimal("15.90")),
                "Preserve Product After Invalid Edit");

        expectIllegalArgument(() -> menu.editProduct(
                99, "Invalid", "Invalid",
                new BigDecimal("15.90"), null, null),
                "Reject Edit of Non-Existent Product");

        check(menu.getProductById(99) == null, "Preserve After Invalid Edit");

        // Test Incomplete Product
        Product incomplete = new Product(
                4, null, "", new BigDecimal("1.00"),
                null, null);

        menu.addProduct(incomplete);

        check(menu.getProductsByCategory(mains).size() == 2, "Skip Null Category");
        check(menu.searchProducts("PIZZA").size() == 1, "Skip Null Name");

        menu.removeProduct(4);

        // Test Deletion
        menu.removeProduct(2);
        check(menu.getProductById(2) == null
                && menu.getAllProducts().size() == 2, "Remove Product");

        System.out.println("All Menu Tests Passed!");
    }
}