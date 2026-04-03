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

import org.springframework.security.core.context.SecurityContextHolder;

import com.example.proxnet.dto.CreateUserRequest;

import com.example.proxnet.domain.user.User;
import com.example.proxnet.dto.UserUpdateRequest;
import com.example.proxnet.repository.jpa.UserRepository;

import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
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
}
