package com.example.proxnet.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.proxnet.dto.CreateUserRequest;
import com.example.proxnet.dto.LoginRequest;
import com.example.proxnet.dto.LoginResponse;
import com.example.proxnet.domain.user.User;
import com.example.proxnet.dto.UserUpdateRequest;
import com.example.proxnet.repository.jpa.UserRepository;
import com.example.proxnet.service.FirebaseStorageService;
import com.example.proxnet.service.PasswordService;

import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final FirebaseStorageService storageService;
    private final PasswordService passwordService;

    public UserController(UserRepository userRepository, FirebaseStorageService storageService, PasswordService passwordService) {
        this.userRepository = userRepository;
        this.storageService = storageService;
        this.passwordService = passwordService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody CreateUserRequest req) {
        // Verifica se email já existe
        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email já cadastrado");
        }

        // Cria novo usuário
        User u = new User();
        u.setName(req.getName());
        u.setEmail(req.getEmail());
        u.setPasswordHash(passwordService.hashPassword(req.getPassword()));
        u.setBio(req.getBio());
        u.setStack(req.getStack());
        u.setPosition(req.getPosition());
        u.setUuidBluetooth(req.getUuidBluetooth());
        u.setProfileImageUrl(req.getProfileImageUrl());

        User saved = userRepository.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(new LoginResponse(saved, "Usuário criado com sucesso"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        Optional<User> opt = userRepository.findByEmail(req.getEmail());
        
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou senha inválidos");
        }

        User user = opt.get();
        
        if (!passwordService.verifyPassword(req.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou senha inválidos");
        }

        return ResponseEntity.ok(new LoginResponse(user, "Login realizado com sucesso"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(opt.get());
    }



    @PutMapping("/{id}")
    public ResponseEntity<User> updateProfile(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest req) {
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        User u = opt.get();
        if (req.getBio() != null) u.setBio(req.getBio());
        if (req.getStack() != null) u.setStack(req.getStack());
        if (req.getPosition() != null) u.setPosition(req.getPosition());
        if (req.getUuidBluetooth() != null) u.setUuidBluetooth(req.getUuidBluetooth());
        User saved = userRepository.save(u);
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/{id}/upload-profile-image")
    public ResponseEntity<?> uploadProfileImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            Optional<User> opt = userRepository.findById(id);
            if (opt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuário não encontrado");
            }

            User user = opt.get();

            // Deleta imagem antiga se existir
            if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                storageService.deleteImage(user.getProfileImageUrl());
            }

            // Faz upload da nova imagem
            String imageUrl = storageService.uploadImage(file, "profile-images");
            user.setProfileImageUrl(imageUrl);
            userRepository.save(user);

            return ResponseEntity.ok().body(new ImageUploadResponse(imageUrl));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao fazer upload: " + e.getMessage());
        }
    }

    // Classe auxiliar para resposta
    static class ImageUploadResponse {
        private String imageUrl;

        public ImageUploadResponse(String imageUrl) {
            this.imageUrl = imageUrl;
        }

        public String getImageUrl() {
            return imageUrl;
        }

        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }
    }
}
