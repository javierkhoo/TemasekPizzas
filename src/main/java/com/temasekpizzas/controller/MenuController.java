package com.temasekpizzas.controller;

import com.temasekpizzas.model.Category;
import com.temasekpizzas.model.Menu;
import com.temasekpizzas.model.Product;

import java.util.*;

public class MenuController {
    private final Menu menu;

    public MenuController(Menu menu) {
        if(menu == null) {
            throw new IllegalArgumentException("Menu CANNOT Be Null!");
        }
        this.menu = menu;
    }

    public List<Product> getVisibleProducts(Category category, String searchText) {
        List<Product> result;

        if(category == null) {
            result = menu.getAllProducts();
        } else {
            result = menu.getProductsByCategory(category);
        }

        if(searchText != null && !searchText.isBlank()) {
            Set<Product> matchSearchText = new HashSet<>(
                    menu.searchProducts(searchText.strip())
            );

            result.retainAll(matchSearchText);
        }

        result.sort(Comparator.comparingInt(Product::getId));

        return result;
    }
}