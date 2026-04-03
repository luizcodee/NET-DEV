package com.example.proxnet.controller;

import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.proxnet.domain.post.Post;
import com.example.proxnet.dto.PostRequest;
import com.example.proxnet.repository.jpa.PostRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostRepository postRepository;

    public PostController(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @PostMapping
    public ResponseEntity<Post> createPost(@Valid @RequestBody PostRequest request) {
        // Cria um post simples: vincula `userId`, adiciona descrição e imagem
        // e grava o timestamp de criação (`createdAt`).
        Post p = new Post();
        p.setUserId(request.getUserId());
        p.setDescription(request.getDescription());
        p.setImageUrl(request.getImageUrl());
        p.setCreatedAt(Instant.now());
        Post saved = postRepository.save(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<Page<Post>> feed(Pageable pageable) {
        // Garantir ordenação padrão por `createdAt` desc caso o cliente
        // não informe sort no `Pageable`.
        Pageable pg = pageable;
        if (pageable.getSort().isUnsorted()) {
            pg = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("createdAt").descending());
        }
        Page<Post> posts = postRepository.findAll(pg);
        return ResponseEntity.ok(posts);
    }
}
