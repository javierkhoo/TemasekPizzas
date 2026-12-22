package com.temasekpizzas.service;

import com.temasekpizzas.model.Customer;
import com.temasekpizzas.model.Staff;
import com.temasekpizzas.repository.UserRepository;
import com.temasekpizzas.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {
    private static final String PASSWORD = "PizzaLover3000!2026";
    private static final String EMAIL = "tonystark@example.com";
    private static final String STAFF_PASSWORD = "StaffPassword2026!";

    private UserRepository repository;
    private AuthenticationService authService;

    @BeforeEach
    void setUp() {
        repository = new UserRepository();
        authService = new AuthenticationService(repository);
    }

    private Customer registerSampleCustomer() {
        return authService.registerCustomer("Tony Stark", EMAIL, PASSWORD, "90008000");
    }

    private Staff addSampleStaff() {
        Staff staff = new Staff(100, "Bruce Banner", "brucebanner@example.com",
                PasswordHasher.hashPassword(STAFF_PASSWORD), "80009000");
        repository.addUser(staff);
        return staff;
    }

    @Test
    void testCustomerRegistrationAndLogin() {
        Customer customer = registerSampleCustomer();
        assertEquals(1, customer.getId());
        assertSame(customer, repository.getUserById(1));
        assertNotEquals(PASSWORD, customer.getPasswordHash());
        assertSame(customer, authService.login(EMAIL, PASSWORD));
    }

    @Test
    void testStaffLogin() {
        Staff staff = addSampleStaff();
        assertSame(staff, authService.login("brucebanner@example.com", STAFF_PASSWORD));
    }

    @Test
    void testPasswordLengthBoundariesAndIdGeneration() {
        registerSampleCustomer();
        addSampleStaff();
        String minimumPassword = "a".repeat(15);
        String maximumPassword = "a".repeat(128);

        Customer customer2 = authService.registerCustomer("Steve Rogers",
                "steverogers@example.com", minimumPassword, "91112222");
        Customer customer3 = authService.registerCustomer("Peter Parker",
                "peterparker@example.com", maximumPassword, "92223333");

        assertEquals(101, customer2.getId());
        assertEquals(102, customer3.getId());
        assertSame(customer2, authService.login(customer2.getEmail(), minimumPassword));
        assertSame(customer3, authService.login(customer3.getEmail(), maximumPassword));
    }

    @Test
    void testFailedRegistrationsPreserveRepository() {
        Customer customer = registerSampleCustomer();
        Staff staff = addSampleStaff();
        authService.registerCustomer("Steve Rogers", "steverogers@example.com", "a".repeat(15), "91112222");
        authService.registerCustomer("Peter Parker", "peterparker@example.com", "a".repeat(128), "92223333");

        assertThrows(IllegalArgumentException.class, () -> authService.registerCustomer(
                "Thor", "thor@example.com", "a".repeat(14), "93334444"));
        assertThrows(IllegalArgumentException.class, () -> authService.registerCustomer(
                "Thor", "thor@example.com", "a".repeat(129), "93334444"));
        assertThrows(IllegalArgumentException.class, () -> authService.registerCustomer(
                "Thor", EMAIL, PASSWORD, "93334444"));
        assertThrows(IllegalArgumentException.class, () -> authService.registerCustomer(
                "Thor", "TONYSTARK@example.com", PASSWORD, "93334444"));
        assertThrows(IllegalArgumentException.class, () -> authService.registerCustomer(
                "Thor", "thor@example.com", null, "93334444"));
        assertThrows(IllegalArgumentException.class, () -> authService.registerCustomer(
                "Thor", "thor@example.com", "   ", "93334444"));

        assertEquals(4, repository.getAllUsers().size());
        assertSame(customer, repository.getUserById(1));
        assertSame(staff, repository.getUserById(100));
    }

    @Test
    void testLoginFailuresAndCaseSensitivity() {
        Customer customer = registerSampleCustomer();

        assertNull(authService.login(EMAIL, "WrongPassword"));
        assertNull(authService.login("unknown@example.com", PASSWORD));
        assertSame(customer, authService.login("TONYSTARK@example.com", PASSWORD));
        assertNull(authService.login(EMAIL, "pizzalover3000!2026"));
    }

    @Test
    void testInvalidLoginInput() {
        assertThrows(IllegalArgumentException.class, () -> authService.login(null, PASSWORD));
        assertThrows(IllegalArgumentException.class, () -> authService.login("   ", PASSWORD));
        assertThrows(IllegalArgumentException.class, () -> authService.login(EMAIL, null));
        assertThrows(IllegalArgumentException.class, () -> authService.login(EMAIL, "   "));
    }

    @Test
    void testRejectNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> new AuthenticationService(null));
    }
}
