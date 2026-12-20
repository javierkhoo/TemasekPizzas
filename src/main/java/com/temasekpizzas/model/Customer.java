package com.temasekpizzas.model;

public class Customer extends User {
    private String address;
    private String postalCode;
    private final Cart cart;

    public Customer(int id, String name, String email,
                    String passwordHash, String phoneNumber, String address,
                    String postalCode) {

        super(id, name, email, passwordHash, phoneNumber);

        setAddress(address);
        setPostalCode(postalCode);
        this.cart = new Cart(id);
    }

    public Customer(int id, String name, String email,
                    String passwordHash, String phoneNumber) {

        this(id, name, email, passwordHash, phoneNumber, null, null);
    }

    public String getAddress() {
        return this.address;
    }

    public final void setAddress(String address) {
        if(address != null && address.isBlank()) {
            throw new IllegalArgumentException("Invalid Address!");
        }
        this.address = address;
    }

    public String getPostalCode() {
        return this.postalCode;
    }

    public final void setPostalCode(String postalCode) {
        if(postalCode != null && !postalCode.matches("[0-9]{6}")) {
            throw new IllegalArgumentException("Invalid Postal Code!");
        }
        this.postalCode = postalCode;
    }

    public Cart getCart() {
        return this.cart;
    }

    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }
}