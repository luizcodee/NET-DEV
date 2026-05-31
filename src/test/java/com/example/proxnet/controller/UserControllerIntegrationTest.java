package com.example.proxnet.controller;

import com.example.proxnet.domain.user.User;
import com.example.proxnet.dto.CreateUserRequest;
import com.example.proxnet.dto.LoginRequest;
import com.example.proxnet.repository.jpa.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para UserController.
 * Utiliza @SpringBootTest para carregar o contexto completo da aplicação.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Deve registrar novo usuário via API")
    void shouldRegisterNewUserViaAPI() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Integration Test User");
        request.setEmail("integration@test.com");
        request.setPassword("senha123");
        request.setBio("Test bio");
        request.setStack("Java");
        request.setPosition("Developer");

        // When & Then
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.name").value("Integration Test User"))
                .andExpect(jsonPath("$.email").value("integration@test.com"))
                .andExpect(jsonPath("$.message").value("Usuário criado com sucesso"));
    }

    @Test
    @DisplayName("Deve retornar conflito ao registrar email duplicado via API")
    void shouldReturnConflictWhenRegisteringDuplicateEmail() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Test User");
        request.setEmail("duplicate@test.com");
        request.setPassword("senha123");

        // Primeiro registro
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // When & Then - Segundo registro com mesmo email
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().string("Email já cadastrado"));
    }

    @Test
    @DisplayName("Deve fazer login com sucesso via API")
    void shouldLoginSuccessfullyViaAPI() throws Exception {
        // Given - Registrar usuário primeiro
        CreateUserRequest registerRequest = new CreateUserRequest();
        registerRequest.setName("Login Test User");
        registerRequest.setEmail("login@test.com");
        registerRequest.setPassword("senha123");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // When & Then - Fazer login
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("login@test.com");
        loginRequest.setPassword("senha123");

        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.email").value("login@test.com"))
                .andExpect(jsonPath("$.message").value("Login realizado com sucesso"));
    }

    @Test
    @DisplayName("Deve retornar unauthorized para credenciais inválidas")
    void shouldReturnUnauthorizedForInvalidCredentials() throws Exception {
        // Given
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("nonexistent@test.com");
        loginRequest.setPassword("wrongpassword");

        // When & Then
        mockMvc.perform(post("/api/users/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Email ou senha inválidos"));
    }

    @Test
    @DisplayName("Deve buscar usuário por ID via API")
    void shouldGetUserByIdViaAPI() throws Exception {
        // Given - Criar usuário
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Get User Test");
        request.setEmail("getuser@test.com");
        request.setPassword("senha123");

        String response = mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long userId = objectMapper.readTree(response).get("userId").asLong();

        // When & Then - Buscar usuário
        mockMvc.perform(get("/api/users/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("Get User Test"))
                .andExpect(jsonPath("$.email").value("getuser@test.com"));
    }

    @Test
    @DisplayName("Deve retornar not found para usuário inexistente")
    void shouldReturnNotFoundForNonExistentUser() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/users/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve atualizar perfil do usuário via API")
    void shouldUpdateUserProfileViaAPI() throws Exception {
        // Given - Criar usuário
        CreateUserRequest createRequest = new CreateUserRequest();
        createRequest.setName("Update Test User");
        createRequest.setEmail("update@test.com");
        createRequest.setPassword("senha123");

        String createResponse = mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long userId = objectMapper.readTree(createResponse).get("userId").asLong();

        // When & Then - Atualizar perfil
        String updateJson = "{\"bio\":\"Updated bio\",\"stack\":\"Java, Spring\",\"position\":\"Senior Developer\"}";

        mockMvc.perform(put("/api/users/" + userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Updated bio"))
                .andExpect(jsonPath("$.stack").value("Java, Spring"))
                .andExpect(jsonPath("$.position").value("Senior Developer"));
    }

    @Test
    @DisplayName("Deve validar email inválido no registro")
    void shouldValidateInvalidEmailOnRegister() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Test User");
        request.setEmail("invalid-email");
        request.setPassword("senha123");

        // When & Then
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve validar senha curta no registro")
    void shouldValidateShortPasswordOnRegister() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest();
        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("123");

        // When & Then
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve validar campos obrigatórios no registro")
    void shouldValidateRequiredFieldsOnRegister() throws Exception {
        // Given
        String emptyRequest = "{}";

        // When & Then
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(emptyRequest))
                .andExpect(status().isBadRequest());
    }
}
