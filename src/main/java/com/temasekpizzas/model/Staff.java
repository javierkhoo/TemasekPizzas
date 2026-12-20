package com.temasekpizzas.model;

public class Staff extends User {

    public Staff(int id, String name, String email, String passwordHash, String phoneNumber) {
        super(id, name, email, passwordHash, phoneNumber);
    }

    @Override
    public Role getRole() {
        return Role.STAFF;
    }
}