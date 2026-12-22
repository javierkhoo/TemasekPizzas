package com.temasekpizzas.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer(1, "Tony Stark", "tonystark@example.com",
                "test-hash-1", "90008000");
    }

    @Test
    void testInheritedAttributesAndRole() {
        assertEquals(1, customer.getId());
        assertEquals("Tony Stark", customer.getName());
        assertEquals("tonystark@example.com", customer.getEmail());
        assertEquals("test-hash-1", customer.getPasswordHash());
        assertEquals("90008000", customer.getPhoneNumber());
        assertEquals(Role.CUSTOMER, customer.getRole());
    }

    @Test
    void testInitialOptionalAttributesAndCart() {
        assertNull(customer.getAddress());
        assertNull(customer.getPostalCode());
        assertNotNull(customer.getCart());
        assertEquals(customer.getId(), customer.getCart().getId());
        assertTrue(customer.getCart().isCartEmpty());
    }

    @Test
    void testUpdateAndRemoveDeliveryDetails() {
        customer.setAddress("50 Nanyang Avenue");
        customer.setPostalCode("639798");
        assertEquals("50 Nanyang Avenue", customer.getAddress());
        assertEquals("639798", customer.getPostalCode());

        customer.setAddress(null);
        customer.setPostalCode(null);
        assertNull(customer.getAddress());
        assertNull(customer.getPostalCode());
    }

    @Test
    void testConstructorWithDeliveryDetails() {
        Customer anotherCustomer = new Customer(3, "Peter Parker", "peterparker@example.com",
                "test-hash-3", "91112222", "50 Nanyang Avenue", "639798");
        assertEquals("50 Nanyang Avenue", anotherCustomer.getAddress());
        assertEquals("639798", anotherCustomer.getPostalCode());
    }

    @Test
    void testInvalidId() {
        assertThrows(IllegalArgumentException.class, () ->
                new Customer(-1, "Tony Stark", "tonystark@example.com",
                        "test-hash-1", "90008000"));
    }

    @Test
    void testInvalidNamePreservesState() {
        assertThrows(IllegalArgumentException.class, () -> customer.setName(null));
        assertThrows(IllegalArgumentException.class, () -> customer.setName("   "));
        assertEquals("Tony Stark", customer.getName());
    }

    @Test
    void testInvalidEmailPreservesState() {
        assertThrows(IllegalArgumentException.class, () -> customer.setEmail("tonystarkexample.com"));
        assertThrows(IllegalArgumentException.class, () -> customer.setEmail(null));
        assertEquals("tonystark@example.com", customer.getEmail());
    }

    @Test
    void testInvalidPhoneNumberPreservesState() {
        assertThrows(IllegalArgumentException.class, () -> customer.setPhoneNumber("900080007000"));
        assertThrows(IllegalArgumentException.class, () -> customer.setPhoneNumber(null));
        assertEquals("90008000", customer.getPhoneNumber());
    }

    @Test
    void testInvalidPasswordHashPreservesState() {
        assertThrows(IllegalArgumentException.class, () -> customer.setPasswordHash("       "));
        assertThrows(IllegalArgumentException.class, () -> customer.setPasswordHash(null));
        assertEquals("test-hash-1", customer.getPasswordHash());
    }

    @Test
    void testInvalidDeliveryDetailsPreserveState() {
        customer.setAddress("50 Nanyang Avenue");
        customer.setPostalCode("639798");
        assertThrows(IllegalArgumentException.class, () -> customer.setAddress("   "));
        assertThrows(IllegalArgumentException.class, () -> customer.setPostalCode("12345"));
        assertEquals("50 Nanyang Avenue", customer.getAddress());
        assertEquals("639798", customer.getPostalCode());
    }
}
