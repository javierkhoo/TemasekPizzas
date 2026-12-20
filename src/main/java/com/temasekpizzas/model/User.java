package com.temasekpizzas.model;

public abstract class User {
    private final int id;
    private String name;
    private String email;
    private String passwordHash;
    private String phoneNumber;

    protected User(int id, String name, String email, String passwordHash, String phoneNumber) {
        if(id <= 0) {
            throw new IllegalArgumentException("ID must be a positive integer!");
        }

        this.id = id;
        setName(name);
        setEmail(email);
        setPasswordHash(passwordHash);
        setPhoneNumber(phoneNumber);
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public final void setName(String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid Name!");
        }
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public final void setEmail(String email) {
        if(email == null || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("Invalid Email!");
        }
        this.email = email;
    }

    public String getPasswordHash() {
        return this.passwordHash;
    }

    public final void setPasswordHash(String passwordHash) {
        if(passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Invalid Password Hash!");
        }
        this.passwordHash = passwordHash;
    }

    public String getPhoneNumber() {
        return this.phoneNumber;
    }

    public final void setPhoneNumber(String phoneNumber) {
        if(phoneNumber == null || !phoneNumber.matches("[0-9]{8}")) {
            throw new IllegalArgumentException("Invalid Phone Number!");
        }
        this.phoneNumber = phoneNumber;
    }

    public abstract Role getRole();
}