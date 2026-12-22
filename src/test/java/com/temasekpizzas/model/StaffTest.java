package com.temasekpizzas.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaffTest {
    @Test
    void testInheritedAttributesAndRole() {
        Staff staff = new Staff(2, "Bruce Banner", "brucebanner@example.com",
                "test-hash-2", "80009000");

        assertEquals(2, staff.getId());
        assertEquals("Bruce Banner", staff.getName());
        assertEquals("brucebanner@example.com", staff.getEmail());
        assertEquals("test-hash-2", staff.getPasswordHash());
        assertEquals("80009000", staff.getPhoneNumber());
        assertEquals(Role.STAFF, staff.getRole());
    }

    @Test
    void testInvalidId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Staff(-1, "Bruce Banner", "brucebanner@example.com",
                        "test-hash-2", "80009000"));
    }
}
