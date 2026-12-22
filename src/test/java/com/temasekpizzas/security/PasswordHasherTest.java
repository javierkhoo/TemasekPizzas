package com.temasekpizzas.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    private static final String PASSWORD = "Pizza123!";

    @Test
    void testHashGenerationAndVerification() {
        String hash = PasswordHasher.hashPassword(PASSWORD);
        assertNotNull(hash);
        assertFalse(hash.isBlank());
        assertNotEquals(PASSWORD, hash);
        assertTrue(PasswordHasher.verifyPassword(PASSWORD, hash));
        assertFalse(PasswordHasher.verifyPassword("WrongPassword", hash));
    }

    @Test
    void testRandomSalting() {
        String hash1 = PasswordHasher.hashPassword(PASSWORD);
        String hash2 = PasswordHasher.hashPassword(PASSWORD);
        assertNotEquals(hash1, hash2);
        assertTrue(PasswordHasher.verifyPassword(PASSWORD, hash1));
        assertTrue(PasswordHasher.verifyPassword(PASSWORD, hash2));
    }

    @Test
    void testInvalidHashingInput() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hashPassword(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hashPassword("    "));
    }

    @Test
    void testInvalidVerificationInput() {
        String hash = PasswordHasher.hashPassword(PASSWORD);
        assertFalse(PasswordHasher.verifyPassword(null, hash));
        assertFalse(PasswordHasher.verifyPassword(PASSWORD, null));
        assertFalse(PasswordHasher.verifyPassword("    ", hash));
        assertFalse(PasswordHasher.verifyPassword(PASSWORD, "    "));
    }
}
