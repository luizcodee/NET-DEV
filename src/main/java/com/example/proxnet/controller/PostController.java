package com.example.proxnet.controller;

import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;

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
    
    @PostMapping("/create-with-image")
    public ResponseEntity<Post> createPostWithImage(
            @RequestParam("userId") Long userId,
            @RequestParam("description") String description,
            @RequestParam("image") MultipartFile image) {
        
        try {
            // 1. Upload da imagem para Firebase Storage
            String imageUrl = firebaseStorageService.uploadImage(image, "posts");
            
            // 2. Criar post no MySQL com a URL da imagem
            Post p = new Post();
            p.setUserId(userId);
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
    public ResponseEntity<Page<Post>> feed(Pageable pageable) {
        Pageable pg = pageable;
        if (pageable.getSort().isUnsorted()) {
            pg = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("createdAt").descending());
        }
        Page<Post> posts = postRepository.findAll(pg);
        return ResponseEntity.ok(posts);
    }
}
