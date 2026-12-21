package com.temasekpizzas.security;

import com.password4j.Argon2Function;
import com.password4j.Hash;
import com.password4j.Password;
import com.password4j.types.Argon2;

public final class PasswordHasher {
    private static final Argon2Function ARGON2 = Argon2Function.getInstance(
            19456, 2, 1, 32, Argon2.ID);

    private PasswordHasher() {

    }

    public static String hashPassword(String password) {
        if(password == null || password.isBlank()) {
            throw new IllegalArgumentException("Invalid Password!");
        }

        Hash hash = Password.hash(password)
                .addRandomSalt(16)
                .with(ARGON2);

        return hash.getResult();
    }

    public static boolean verifyPassword(String password, String storedHash) {
        if(password == null || password.isBlank() || storedHash == null || storedHash.isBlank()) {
            return false;
        }

        Argon2Function function = Argon2Function.getInstanceFromHash(storedHash);

        return Password.check(password, storedHash).with(function);
    }
}