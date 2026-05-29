package com.example.proxnet.controller;

import com.example.proxnet.domain.user.User;
import com.example.proxnet.dto.CreateUserRequest;
import com.example.proxnet.dto.LoginRequest;
import com.example.proxnet.dto.LoginResponse;
import com.example.proxnet.dto.UserUpdateRequest;
import com.example.proxnet.repository.jpa.UserRepository;
import com.example.proxnet.service.FirebaseStorageService;
import com.example.proxnet.service.PasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para UserController.
 * Utiliza Mockito para isolar as dependências.
 */
@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private FirebaseStorageService storageService;

    @Mock
    private PasswordService passwordService;

    @InjectMocks
    private UserController userController;

    private User testUser;
    private CreateUserRequest createUserRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setPasswordHash("$2a$10$hashedPassword");
        testUser.setBio("Test bio");
        testUser.setStack("Java");
        testUser.setPosition("Developer");

        createUserRequest = new CreateUserRequest();
        createUserRequest.setName("Test User");
        createUserRequest.setEmail("test@example.com");
        createUserRequest.setPassword("senha123");
        createUserRequest.setBio("Test bio");
        createUserRequest.setStack("Java");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("senha123");
    }

    @Test
    @DisplayName("Deve registrar novo usuário com sucesso")
    void shouldRegisterNewUserSuccessfully() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordService.hashPassword(anyString())).thenReturn("$2a$10$hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        ResponseEntity<?> response = userController.register(createUserRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof LoginResponse);
        
        verify(userRepository).findByEmail("test@example.com");
        verify(passwordService).hashPassword("senha123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve retornar conflito ao registrar email duplicado")
    void shouldReturnConflictWhenEmailAlreadyExists() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        // When
        ResponseEntity<?> response = userController.register(createUserRequest);

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Email já cadastrado", response.getBody());
        
        verify(userRepository).findByEmail("test@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve fazer login com sucesso")
    void shouldLoginSuccessfully() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordService.verifyPassword(anyString(), anyString())).thenReturn(true);

        // When
        ResponseEntity<?> response = userController.login(loginRequest);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof LoginResponse);
        
        verify(userRepository).findByEmail("test@example.com");
        verify(passwordService).verifyPassword("senha123", "$2a$10$hashedPassword");
    }

    @Test
    @DisplayName("Deve retornar unauthorized para email não encontrado")
    void shouldReturnUnauthorizedWhenEmailNotFound() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // When
        ResponseEntity<?> response = userController.login(loginRequest);

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Email ou senha inválidos", response.getBody());
        
        verify(userRepository).findByEmail("test@example.com");
        verify(passwordService, never()).verifyPassword(anyString(), anyString());
    }

    @Test
    @DisplayName("Deve retornar unauthorized para senha incorreta")
    void shouldReturnUnauthorizedWhenPasswordIsIncorrect() {
        // Given
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(passwordService.verifyPassword(anyString(), anyString())).thenReturn(false);

        // When
        ResponseEntity<?> response = userController.login(loginRequest);

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Email ou senha inválidos", response.getBody());
        
        verify(passwordService).verifyPassword("senha123", "$2a$10$hashedPassword");
    }

    @Test
    @DisplayName("Deve buscar usuário por ID com sucesso")
    void shouldGetUserByIdSuccessfully() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        ResponseEntity<User> response = userController.getUser(1L);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test User", response.getBody().getName());
        
        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve retornar not found quando usuário não existe")
    void shouldReturnNotFoundWhenUserDoesNotExist() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<User> response = userController.getUser(999L);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        
        verify(userRepository).findById(999L);
    }

    @Test
    @DisplayName("Deve atualizar perfil do usuário com sucesso")
    void shouldUpdateUserProfileSuccessfully() {
        // Given
        UserUpdateRequest updateRequest = new UserUpdateRequest();
        updateRequest.setBio("Updated bio");
        updateRequest.setStack("Java, Spring");
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        ResponseEntity<User> response = userController.updateProfile(1L, updateRequest);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        
        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve fazer upload de imagem de perfil com sucesso")
    void shouldUploadProfileImageSuccessfully() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "test.jpg", 
            "image/jpeg", 
            "test image content".getBytes()
        );
        
        String imageUrl = "https://firebase.storage/test.jpg";
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(storageService.uploadImage(any(), anyString())).thenReturn(imageUrl);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        ResponseEntity<?> response = userController.uploadProfileImage(1L, file, null);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        verify(userRepository).findById(1L);
        verify(storageService).uploadImage(file, "profile-images");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve aceitar upload de imagem de perfil usando o campo 'image'")
    void shouldUploadProfileImageWithImageField() throws Exception {
        // Given
        MockMultipartFile image = new MockMultipartFile(
            "image",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );

        String imageUrl = "https://firebase.storage/test.jpg";

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(storageService.uploadImage(any(), anyString())).thenReturn(imageUrl);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        ResponseEntity<?> response = userController.uploadProfileImage(1L, null, image);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        verify(userRepository).findById(1L);
        verify(storageService).uploadImage(image, "profile-images");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve deletar imagem antiga ao fazer novo upload")
    void shouldDeleteOldImageWhenUploadingNew() throws Exception {
        // Given
        testUser.setProfileImageUrl("https://firebase.storage/old.jpg");
        
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "new.jpg", 
            "image/jpeg", 
            "new image content".getBytes()
        );
        
        String newImageUrl = "https://firebase.storage/new.jpg";
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(storageService.uploadImage(any(), anyString())).thenReturn(newImageUrl);
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        ResponseEntity<?> response = userController.uploadProfileImage(1L, file, null);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        verify(storageService).deleteImage("https://firebase.storage/old.jpg");
        verify(storageService).uploadImage(file, "profile-images");
    }

    @Test
    @DisplayName("Deve retornar not found ao fazer upload para usuário inexistente")
    void shouldReturnNotFoundWhenUploadingForNonExistentUser() throws Exception {
        // Given
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "test.jpg", 
            "image/jpeg", 
            "test image content".getBytes()
        );
        
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        ResponseEntity<?> response = userController.uploadProfileImage(999L, file, null);

        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        
        verify(userRepository).findById(999L);
        verify(storageService, never()).uploadImage(any(), anyString());
    }
}
