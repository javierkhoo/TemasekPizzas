package com.temasekpizzas.repository;

import com.temasekpizzas.model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserRepository {
    private final Map<Integer, User> users; // userId -> User

    public UserRepository() {
        this.users = new HashMap<>();
    }

    public List<User> getAllUsers() {
        List<User> result = new ArrayList<>();

        for(User user : users.values()) {
            result.add(user);
        }

        return result;
    }

    public User getUserById(int id) {
        return this.users.get(id);
    }

    public User getUserByEmail(String email) {
        if(email == null || email.isBlank()) {
            throw new IllegalArgumentException("Invalid Email!");
        }

        for(User user : users.values()) {
            if(user.getEmail().equalsIgnoreCase(email)) return user;
        }
        return null;
    }

    public void addUser(User user) {
        if(user == null) {
            throw new IllegalArgumentException("Invalid User!");
        }
        if(users.containsKey(user.getId())) {
            throw new IllegalArgumentException("Duplicate ID!");
        }
        if(getUserByEmail(user.getEmail()) != null) {
            throw new IllegalArgumentException("Duplicate Email!");
        }

        this.users.put(user.getId(), user);
    }
}