package com.temasekpizzas.repository;

import com.temasekpizzas.model.Customer;
import com.temasekpizzas.model.Staff;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {
    private UserRepository repository;
    private Customer customer;
    private Staff staff;

    @BeforeEach
    void setUp() {
        repository = new UserRepository();
        customer = new Customer(1, "Tony Stark", "tonystark@example.com",
                "test-hash-1", "90008000");
        staff = new Staff(2, "Bruce Banner", "brucebanner@example.com",
                "test-hash-2", "80009000");
    }

    private void addSampleUsers() {
        repository.addUser(customer);
        repository.addUser(staff);
    }

    @Test
    void testInitiallyEmpty() {
        assertTrue(repository.getAllUsers().isEmpty());
    }

    @Test
    void testAddAndRetrieveUsers() {
        addSampleUsers();
        assertEquals(2, repository.getAllUsers().size());
        assertSame(customer, repository.getUserById(1));
        assertSame(customer, repository.getUserByEmail("tonystark@example.com"));
        assertSame(staff, repository.getUserById(2));
        assertSame(staff, repository.getUserByEmail("bruceBaNner@example.com"));
    }

    @Test
    void testUnknownUsers() {
        addSampleUsers();
        assertNull(repository.getUserById(99));
        assertNull(repository.getUserByEmail("steverogers@example.com"));
    }

    @Test
    void testInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> repository.addUser(null));
        assertThrows(IllegalArgumentException.class, () -> repository.getUserByEmail(null));
        assertThrows(IllegalArgumentException.class, () -> repository.getUserByEmail("    "));
    }

    @Test
    void testRejectDuplicateIdAndEmailsPreserveRepository() {
        addSampleUsers();
        Customer duplicateId = new Customer(1, "Steve Rogers", "steverogers@example.com",
                "test-hash-3", "91112222");
        Customer duplicateEmail = new Customer(3, "Steve Rogers", "tonystark@example.com",
                "test-hash-3", "91112222");
        Customer duplicateEmailDifferentCase = new Customer(4, "Steve Rogers", "TONYSTARK@example.com",
                "test-hash-4", "91112222");

        assertThrows(IllegalArgumentException.class, () -> repository.addUser(duplicateId));
        assertThrows(IllegalArgumentException.class, () -> repository.addUser(duplicateEmail));
        assertThrows(IllegalArgumentException.class, () -> repository.addUser(duplicateEmailDifferentCase));

        assertEquals(2, repository.getAllUsers().size());
        assertSame(customer, repository.getUserById(1));
        assertSame(staff, repository.getUserById(2));
    }
}
