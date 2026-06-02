package com.example.proxnet.controller;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.proxnet.domain.post.Post;
import com.example.proxnet.dto.PostRequest;
import com.example.proxnet.repository.jpa.PostRepository;
import com.example.proxnet.service.FirebaseStorageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostRepository postRepository;
    private final FirebaseStorageService firebaseStorageService;

    public PostController(PostRepository postRepository, FirebaseStorageService firebaseStorageService) {
        this.postRepository = postRepository;
        this.firebaseStorageService = firebaseStorageService;
    }

    @Transactional
    @PostMapping
    public ResponseEntity<Post> createPost(@Valid @RequestBody PostRequest request) {
        Post p = new Post();
        p.setUserId(request.getUserId());
        p.setDescription(request.getDescription());
        p.setImageUrl(request.getImageUrl());
        p.setCreatedAt(Instant.now());
        Post saved = postRepository.save(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Transactional
    @PostMapping("/create-with-image")
    public ResponseEntity<Post> createPostWithImage(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "user_id", required = false) Long userIdSnake,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "file", required = false) MultipartFile file) {

        Long effectiveUserId = userId != null ? userId : userIdSnake;
        if (effectiveUserId == null) {
            return ResponseEntity.badRequest().build();
        }

        MultipartFile uploadedImage = image != null ? image : file;

        try {
            String imageUrl = null;
            if (uploadedImage != null && !uploadedImage.isEmpty()) {
                imageUrl = firebaseStorageService.uploadImage(uploadedImage, "posts");
            }

            Post p = new Post();
            p.setUserId(effectiveUserId);
            p.setDescription(description);
            p.setImageUrl(imageUrl);
            p.setCreatedAt(Instant.now());

            Post saved = postRepository.save(p);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<Page<Map<String, Object>>> feed(Pageable pageable) {
        Pageable pg = pageable;
        if (pageable.getSort().isUnsorted()) {
            if (pageable.isPaged()) {
                pg = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("createdAt").descending());
            } else {
                pg = PageRequest.of(0, 20, Sort.by("createdAt").descending());
            }
        }

        Page<Post> posts = postRepository.findAll(pg);

        Page<Map<String, Object>> responsePage = posts.map(post -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", post.getId());
            map.put("userId", post.getUserId());
            map.put("description", post.getDescription());
            map.put("imageUrl", post.getImageUrl());
            map.put("createdAt", post.getCreatedAt());

            if (post.getUser() != null) {
                map.put("user", post.getUser().getName());

                String fotoUrl = post.getUser().getProfileImageUrl();
                map.put("profileImageUrl", fotoUrl);
                map.put("userProfileImageUrl", fotoUrl);
                map.put("profileImage", fotoUrl);
                map.put("userImage", fotoUrl);
                map.put("avatar", fotoUrl);
                map.put("avatarUrl", fotoUrl);
            } else {
                map.put("user", "Usuário " + post.getUserId());
                map.put("profileImageUrl", null);
                map.put("userProfileImageUrl", null);
                map.put("profileImage", null);
                map.put("userImage", null);
                map.put("avatar", null);
                map.put("avatarUrl", null);
            }
            return map;
        });

        return ResponseEntity.ok(responsePage);
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        if (!postRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Post post = postRepository.findById(id).get();
        if (post.getImageUrl() != null) {
            try {
                firebaseStorageService.deleteImage(post.getImageUrl());
            } catch (Exception e) {
                // ignora erro no storage
            }
        }
        postRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}