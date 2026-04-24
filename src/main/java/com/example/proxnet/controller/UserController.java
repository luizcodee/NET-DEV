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

import org.springframework.security.core.context.SecurityContextHolder;

import com.example.proxnet.dto.CreateUserRequest;

import com.example.proxnet.domain.user.User;
import com.example.proxnet.dto.UserUpdateRequest;
import com.example.proxnet.repository.jpa.UserRepository;
import com.example.proxnet.service.FirebaseStorageService;

import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final FirebaseStorageService storageService;

    public UserController(UserRepository userRepository, FirebaseStorageService storageService) {
        this.userRepository = userRepository;
        this.storageService = storageService;
    }

    @PostMapping
    public ResponseEntity<User> createOrGetCurrent(@Valid @RequestBody CreateUserRequest req) {
        // Cria um usuário novo ou retorna o usuário já existente vinculado
        // ao `firebaseUid` do token. Observe que `firebaseUid` vem do
        // principal de autenticação (SecurityContext), não do request.
        Object principal = SecurityContextHolder.getContext().getAuthentication() != null
                ? SecurityContextHolder.getContext().getAuthentication().getPrincipal()
                : null;
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String firebaseUid = principal.toString();

        Optional<User> found = userRepository.findByFirebaseUid(firebaseUid);
        if (found.isPresent()) {
            return ResponseEntity.ok(found.get());
        }

        User u = new User();
        u.setName(req.getName());
        u.setBio(req.getBio());
        u.setStack(req.getStack());
        u.setPosition(req.getPosition());
        u.setUuidBluetooth(req.getUuidBluetooth());
        u.setProfileImageUrl(req.getProfileImageUrl());
        u.setFirebaseUid(firebaseUid);

        User saved = userRepository.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/me")
    public ResponseEntity<User> getCurrent() {
        Object principal = SecurityContextHolder.getContext().getAuthentication() != null
                ? SecurityContextHolder.getContext().getAuthentication().getPrincipal()
                : null;
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String firebaseUid = principal.toString();
        Optional<User> opt = userRepository.findByFirebaseUid(firebaseUid);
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

    @PostMapping("/upload-profile-image")
    public ResponseEntity<?> uploadProfileImage(@RequestParam("file") MultipartFile file) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication() != null
                    ? SecurityContextHolder.getContext().getAuthentication().getPrincipal()
                    : null;
            if (principal == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Não autenticado");
            }
            String firebaseUid = principal.toString();
            Optional<User> opt = userRepository.findByFirebaseUid(firebaseUid);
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
