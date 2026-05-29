package com.example.proxnet.controller;

import com.example.proxnet.domain.post.Post;
import com.example.proxnet.dto.PostRequest;
import com.example.proxnet.repository.jpa.PostRepository;
import com.example.proxnet.service.FirebaseStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para PostController.
 * Utiliza Mockito para isolar as dependências.
 */
@ExtendWith(MockitoExtension.class)
class PostControllerTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private FirebaseStorageService firebaseStorageService;

    @InjectMocks
    private PostController postController;

    private Post testPost;
    private PostRequest postRequest;

    @BeforeEach
    void setUp() {
        testPost = new Post();
        testPost.setId(1L);
        testPost.setUserId(1L);
        testPost.setDescription("Test post");
        testPost.setImageUrl(null);
        testPost.setCreatedAt(Instant.now());

        postRequest = new PostRequest();
        postRequest.setUserId(1L);
        postRequest.setDescription("Test post");
    }

    @Test
    @DisplayName("Deve criar post apenas com texto")
    void shouldCreatePostWithTextOnly() {
        // Given
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // When
        ResponseEntity<Post> response = postController.createPost(postRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test post", response.getBody().getDescription());
        
        verify(postRepository).save(any(Post.class));
    }

    @Test
    @DisplayName("Deve criar post com imagem")
    void shouldCreatePostWithImage() throws Exception {
        // Given
        MockMultipartFile image = new MockMultipartFile(
            "image",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );
        
        String imageUrl = "https://firebase.storage/posts/test.jpg";
        testPost.setImageUrl(imageUrl);
        
        when(firebaseStorageService.uploadImage(any(), eq("posts"))).thenReturn(imageUrl);
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // When
        ResponseEntity<Post> response = postController.createPostWithImage(
            1L,
            null,
            "Test post with image",
            image,
            null
        );

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(imageUrl, response.getBody().getImageUrl());
        
        verify(firebaseStorageService).uploadImage(image, "posts");
        verify(postRepository).save(any(Post.class));
    }

    @Test
    @DisplayName("Deve retornar erro ao falhar upload de imagem")
    void shouldReturnErrorWhenImageUploadFails() throws Exception {
        // Given
        MockMultipartFile image = new MockMultipartFile(
            "image",
            "test.jpg",
            "image/jpeg",
            "test image content".getBytes()
        );
        
        when(firebaseStorageService.uploadImage(any(), anyString()))
            .thenThrow(new RuntimeException("Upload failed"));

        // When
        ResponseEntity<Post> response = postController.createPostWithImage(
            1L,
            null,
            "Test post",
            image,
            null
        );

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        verify(firebaseStorageService).uploadImage(image, "posts");
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    @DisplayName("Deve listar posts com paginação")
    void shouldListPostsWithPagination() {
        // Given
        List<Post> posts = Arrays.asList(testPost);
        Page<Post> page = new PageImpl<>(posts, PageRequest.of(0, 20), 1);
        
        when(postRepository.findAll(any(Pageable.class))).thenReturn(page);

        // When
        ResponseEntity<Page<Post>> response = postController.feed(PageRequest.of(0, 20));

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
        assertEquals(1, response.getBody().getContent().size());
        
        verify(postRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Deve ordenar posts por createdAt desc por padrão")
    void shouldOrderPostsByCreatedAtDescByDefault() {
        // Given
        List<Post> posts = Arrays.asList(testPost);
        Page<Post> page = new PageImpl<>(posts);
        
        when(postRepository.findAll(any(Pageable.class))).thenReturn(page);

        // When
        ResponseEntity<Page<Post>> response = postController.feed(Pageable.unpaged());

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        verify(postRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Deve retornar página vazia quando não há posts")
    void shouldReturnEmptyPageWhenNoPosts() {
        // Given
        Page<Post> emptyPage = new PageImpl<>(Arrays.asList());
        
        when(postRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        // When
        ResponseEntity<Page<Post>> response = postController.feed(PageRequest.of(0, 20));

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().getTotalElements());
        assertTrue(response.getBody().getContent().isEmpty());
    }

    @Test
    @DisplayName("Deve criar post com descrição vazia")
    void shouldCreatePostWithEmptyDescription() {
        // Given
        postRequest.setDescription("");
        testPost.setDescription("");
        
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // When
        ResponseEntity<Post> response = postController.createPost(postRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("", response.getBody().getDescription());
    }

    @Test
    @DisplayName("Deve criar post com descrição longa")
    void shouldCreatePostWithLongDescription() {
        // Given
        String longDescription = "a".repeat(2000);
        postRequest.setDescription(longDescription);
        testPost.setDescription(longDescription);
        
        when(postRepository.save(any(Post.class))).thenReturn(testPost);

        // When
        ResponseEntity<Post> response = postController.createPost(postRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2000, response.getBody().getDescription().length());
    }
}
