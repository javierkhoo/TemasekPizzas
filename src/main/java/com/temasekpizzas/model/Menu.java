package com.temasekpizzas.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Menu {
    private final Map<Integer, Product> products; // productId -> Product

    public Menu() {
        this.products = new HashMap<>();
    }

    public List<Product> getAllProducts() {
        List<Product> result = new ArrayList<>();

        for(Product product : products.values()) {
            result.add(product);
        }

        return result;
    }

    public Product getProductById(int id) {
        return products.get(id);
    }

    public List<Product> getProductsByCategory(Category category) {
        List<Product> result = new ArrayList<>();

        if(category == null) {
            throw new IllegalArgumentException("Invalid Category!");
        }

        for(Product product : products.values()) {
            Category productCategory = product.getCategory();

            if(productCategory != null && productCategory.isWithin(category)) {
                result.add(product);
            }
        }

        return result;
    }

    public void addProduct(Product product) {
        if(product == null) {
            throw new IllegalArgumentException("Invalid Product!");
        }
        if(products.containsKey(product.getId())) {
            throw new IllegalArgumentException("Duplicated Product ID!");
        }

        products.put(product.getId(), product);
    }

    public void removeProduct(int id) {
        products.remove(id);
    }

    public void editProduct(int id, String name, String description,
                            BigDecimal basePrice, String imagePath, Category category) {

        Product product = getProductById(id);

        if(product == null) {
            throw new IllegalArgumentException("Product Not Found!");
        }

        product.setBasePrice(basePrice); // avoid partially completed updates
        product.setName(name);
        product.setDescription(description);
        product.setImagePath(imagePath);
        product.setCategory(category);
    }

    public List<Product> searchProducts(String text) {
        if(text == null) {
            throw new IllegalArgumentException("Invalid Search Text!");
        }

        List<Product> result = new ArrayList<>();
        String keyword = text.toLowerCase();

        for(Product product : products.values()) {
            String name = product.getName();

            if(name != null && name.toLowerCase().contains(keyword)) {
                result.add(product);
            }
        }

        return result;
    }
}