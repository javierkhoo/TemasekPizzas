package com.temasekpizzas.service;

import com.temasekpizzas.model.Customer;
import com.temasekpizzas.repository.UserRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepositoryDependencyInjectionTest {
    @Test
    void testSharedAndIndependentRepositories() {
        UserRepository repo1 = new UserRepository();
        UserRepository repo2 = new UserRepository();

        AuthenticationService auth1 = new AuthenticationService(repo1);
        AuthenticationService auth2 = new AuthenticationService(repo1);
        AuthenticationService auth3 = new AuthenticationService(repo2);

        String password = "PizzaLover3000!2026";
        Customer customer = auth1.registerCustomer("Tony Stark", "tonystark@example.com",
                password, "90008000");

        assertSame(customer, repo1.getUserById(customer.getId()));
        assertSame(customer, auth2.login("tonystark@example.com", password));
        assertTrue(repo2.getAllUsers().isEmpty());
        assertNull(auth3.login("tonystark@example.com", password));
    }
}
