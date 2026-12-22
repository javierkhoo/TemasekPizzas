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
        setParent(parent);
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
        // Prevent Cyclic Relationships
        if(parent != null && parent.isWithin(this)) {
            throw new IllegalArgumentException("Category CANNOT have itself or its descendant as parent!");
        }
        this.parent = parent;
    }

    // isWithin(target) determines if the current category is the target itself or one of its descendants (children).
    public boolean isWithin(Category target) {
        // Invalid Category
        if(target == null) return false;

        // Base Cases
        if(this.id == target.getId()) return true;
        if(this.parent == null) return false;

        return this.parent.isWithin(target);
    }

    public Category getRootCategory() {
        if(this.parent == null) return this;
        return this.parent.getRootCategory();
    }
}