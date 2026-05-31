package com.example.proxnet.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para PasswordService.
 * Testa a funcionalidade de hash e verificação de senhas usando BCrypt.
 */
class PasswordServiceTest {

    private PasswordService passwordService;

    @BeforeEach
    void setUp() {
        passwordService = new PasswordService();
    }

    @Test
    @DisplayName("Deve hashear senha corretamente")
    void shouldHashPasswordCorrectly() {
        // Given
        String plainPassword = "senha123";

        // When
        String hashedPassword = passwordService.hashPassword(plainPassword);

        // Then
        assertNotNull(hashedPassword);
        assertNotEquals(plainPassword, hashedPassword);
        assertTrue(hashedPassword.startsWith("$2a$"));
    }

    @Test
    @DisplayName("Deve gerar hashes diferentes para a mesma senha")
    void shouldGenerateDifferentHashesForSamePassword() {
        // Given
        String plainPassword = "senha123";

        // When
        String hash1 = passwordService.hashPassword(plainPassword);
        String hash2 = passwordService.hashPassword(plainPassword);

        // Then
        assertNotEquals(hash1, hash2);
    }

    @Test
    @DisplayName("Deve verificar senha correta")
    void shouldVerifyCorrectPassword() {
        // Given
        String plainPassword = "senha123";
        String hashedPassword = passwordService.hashPassword(plainPassword);

        // When
        boolean isValid = passwordService.verifyPassword(plainPassword, hashedPassword);

        // Then
        assertTrue(isValid);
    }

    @Test
    @DisplayName("Deve rejeitar senha incorreta")
    void shouldRejectIncorrectPassword() {
        // Given
        String plainPassword = "senha123";
        String wrongPassword = "senha456";
        String hashedPassword = passwordService.hashPassword(plainPassword);

        // When
        boolean isValid = passwordService.verifyPassword(wrongPassword, hashedPassword);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Deve rejeitar senha vazia")
    void shouldRejectEmptyPassword() {
        // Given
        String plainPassword = "senha123";
        String hashedPassword = passwordService.hashPassword(plainPassword);

        // When
        boolean isValid = passwordService.verifyPassword("", hashedPassword);

        // Then
        assertFalse(isValid);
    }

    @Test
    @DisplayName("Deve hashear senhas longas")
    void shouldHashLongPasswords() {
        // Given
        String longPassword = "a".repeat(100);

        // When
        String hashedPassword = passwordService.hashPassword(longPassword);

        // Then
        assertNotNull(hashedPassword);
        assertTrue(passwordService.verifyPassword(longPassword, hashedPassword));
    }

    @Test
    @DisplayName("Deve hashear senhas com caracteres especiais")
    void shouldHashPasswordsWithSpecialCharacters() {
        // Given
        String specialPassword = "S3nh@!#$%^&*()_+{}[]|:;<>?,./";

        // When
        String hashedPassword = passwordService.hashPassword(specialPassword);

        // Then
        assertNotNull(hashedPassword);
        assertTrue(passwordService.verifyPassword(specialPassword, hashedPassword));
    }
}
