package com.temasekpizzas.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    @Test
    void testRuntimePolymorphism() {
        List<User> users = List.of(
                new Customer(1, "Tony Stark", "tonystark@example.com",
                        "test-hash-1", "90008000"),
                new Staff(2, "Bruce Banner", "brucebanner@example.com",
                        "test-hash-2", "80009000")
        );

        assertEquals(Role.CUSTOMER, users.get(0).getRole());
        assertEquals(Role.STAFF, users.get(1).getRole());
    }
}
