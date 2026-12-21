package com.temasekpizzas.service;

import com.temasekpizzas.model.Customer;
import com.temasekpizzas.model.User;
import com.temasekpizzas.repository.UserRepository;
import com.temasekpizzas.security.PasswordHasher;

import java.util.List;

public class AuthenticationService {
    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        if(userRepository == null) {
            throw new IllegalArgumentException("Invalid User Repository!");
        }
        this.userRepository = userRepository;
    }

    public Customer registerCustomer(String name, String email, String password, String phoneNumber) {
        // Validate Password
        validatePassword(password);

        // Check for Duplicate Email
        if(userRepository.getUserByEmail(email) != null) {
            throw new IllegalArgumentException("Email Already Registered!");
        }

        int id = generateUserId();
        String passwordHash = PasswordHasher.hashPassword(password);

        Customer customer = new Customer(id, name, email, passwordHash, phoneNumber);

        userRepository.addUser(customer);

        return customer;
    }

    public User login(String email, String password) {
        if(email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid Email and/or Password!");
        }

        User user = userRepository.getUserByEmail(email);

        if(user == null) {
            return null;
        }

        return (PasswordHasher.verifyPassword(password, user.getPasswordHash())) ? user : null;
    }

    private int generateUserId() {
        List<User> users = userRepository.getAllUsers();

        int maxId = 0;
        for(User user : users) {
            maxId = Math.max(maxId, user.getId());
        }

        return maxId + 1;
    }

    private void validatePassword(String password) {
        if(password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid Password!");
        }

        int length = password.codePointCount(0, password.length());

        if(length < 15 || length > 128) {
            throw new IllegalArgumentException("Password MUST contain between 15-128 characters!");
        }
    }
}