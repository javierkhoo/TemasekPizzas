package com.temasekpizzas.model;

public class Category {
    private final int id;
    private String name;
    private Category parent;

    public Category(int id, String name, Category parent) {
        if(id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer!");
        }

        this.id = id;
        this.name = name;
        this.parent = parent;
    }

    public Category(int id, String name) {
        this(id, name, null);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getParent() {
        return parent;
    }

    public void setParent(Category parent) {
        this.parent = parent;
    }
}