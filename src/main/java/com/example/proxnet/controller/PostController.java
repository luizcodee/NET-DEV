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

    /**
     * Controller responsável por gerenciar posts do feed social.
     * 
     * Endpoints disponíveis:
     * - POST /api/posts - Criar post apenas com texto
     * - POST /api/posts/create-with-image - Criar post com imagem
     * - GET /api/posts - Listar posts (feed paginado)
     * 
     * Observações:
     * - Posts são ordenados por createdAt (mais recentes primeiro)
     * - Imagens são armazenadas no Firebase Storage
     * - Feed é paginado (default: 20 posts por página)
     */

    private final PostRepository postRepository;
    private final FirebaseStorageService firebaseStorageService;

    public PostController(PostRepository postRepository, FirebaseStorageService firebaseStorageService) {
        this.postRepository = postRepository;
        this.firebaseStorageService = firebaseStorageService;
    }

    /**
     * Cria um post apenas com texto (sem imagem).
     * 
     * @param request Dados do post (userId, description, imageUrl)
     * @return Post criado (201 Created)
     * 
     * Observações:
     * - imageUrl pode ser null ou uma URL externa
     * - Para upload de imagem, use /create-with-image
     */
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
    
    /**
     * Cria um post com upload de imagem para Firebase Storage.
     * 
     * @param userId ID do usuário que está criando o post
     * @param description Texto do post
     * @param image Arquivo de imagem (multipart/form-data)
     * @return Post criado com imageUrl (201 Created) ou erro (500)
     * 
     * Observações:
     * - Imagem é armazenada na pasta "posts/" no Firebase Storage
     * - URL da imagem é gerada automaticamente
     * - Formatos suportados: JPEG, PNG, GIF, WebP
     */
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

    /**
     * Lista posts do feed (paginado e ordenado).
     * 
     * @param pageable Parâmetros de paginação (page, size, sort)
     * @return Page<Post> com lista de posts (200 OK)
     * 
     * Parâmetros de query:
     * - page: número da página (default: 0)
     * - size: itens por página (default: 20)
     * - sort: ordenação (default: createdAt,desc)
     * 
     * Exemplo: GET /api/posts?page=0&size=20&sort=createdAt,desc
     */
    @GetMapping
    public ResponseEntity<Page<Post>> feed(Pageable pageable) {
        Pageable pg = pageable;
        if (pageable.getSort().isUnsorted()) {
            if (pageable.isPaged()) {
                pg = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("createdAt").descending());
            } else {
                pg = PageRequest.of(0, 20, Sort.by("createdAt").descending());
            }
        }
        Page<Post> posts = postRepository.findAll(pg);
        return ResponseEntity.ok(posts);
    }
}
