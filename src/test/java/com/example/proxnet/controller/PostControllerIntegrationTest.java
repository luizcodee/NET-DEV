package com.example.proxnet.controller;

import com.example.proxnet.domain.post.Post;
import com.example.proxnet.dto.PostRequest;
import com.example.proxnet.repository.jpa.PostRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para PostController.
 * Utiliza @SpringBootTest para carregar o contexto completo da aplicação.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PostControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PostRepository postRepository;

    @MockBean
    private com.example.proxnet.service.FirebaseStorageService firebaseStorageService;

    @BeforeEach
    void setUp() throws Exception {
        postRepository.deleteAll();
        when(firebaseStorageService.uploadImage(any(), eq("posts")))
                .thenReturn("https://firebase.storage/post-image.jpg");
    }

    @Test
    @DisplayName("Deve criar post apenas com texto via API")
    void shouldCreatePostWithTextOnlyViaAPI() throws Exception {
        // Given
        PostRequest request = new PostRequest();
        request.setUserId(1L);
        request.setDescription("Integration test post");

        // When & Then
        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.description").value("Integration test post"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("Deve criar post com imagem usando campo 'file' no formulário")
    void shouldCreatePostWithImageUsingFileFieldName() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "post.jpg",
                "image/jpeg",
                "fake image content".getBytes()
        );

        mockMvc.perform(multipart("/api/posts/create-with-image")
                .file(file)
                .param("userId", "1")
                .param("description", "Test post com file"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.description").value("Test post com file"))
                .andExpect(jsonPath("$.imageUrl").isNotEmpty());
    }

    @Test
    @DisplayName("Deve listar posts com paginação via API")
    void shouldListPostsWithPaginationViaAPI() throws Exception {
        // Given - Criar alguns posts
        for (int i = 1; i <= 5; i++) {
            PostRequest request = new PostRequest();
            request.setUserId(1L);
            request.setDescription("Post " + i);

            mockMvc.perform(post("/api/posts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // When & Then - Listar posts
        mockMvc.perform(get("/api/posts")
                .param("page", "0")
                .param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.pageable.pageNumber").value(0))
                .andExpect(jsonPath("$.pageable.pageSize").value(3));
    }

    @Test
    @DisplayName("Deve retornar posts ordenados por data de criação")
    void shouldReturnPostsOrderedByCreatedAt() throws Exception {
        // Given - Criar posts
        PostRequest request1 = new PostRequest();
        request1.setUserId(1L);
        request1.setDescription("First post");

        PostRequest request2 = new PostRequest();
        request2.setUserId(1L);
        request2.setDescription("Second post");

        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        Thread.sleep(100); // Garantir timestamps diferentes

        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isCreated());

        // When & Then - Verificar ordenação
        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].description").value("Second post"))
                .andExpect(jsonPath("$.content[1].description").value("First post"));
    }

    @Test
    @DisplayName("Deve retornar página vazia quando não há posts")
    void shouldReturnEmptyPageWhenNoPosts() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    @DisplayName("Deve criar post com descrição vazia")
    void shouldCreatePostWithEmptyDescription() throws Exception {
        // Given
        PostRequest request = new PostRequest();
        request.setUserId(1L);
        request.setDescription("");

        // When & Then
        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value(""));
    }

    @Test
    @DisplayName("Deve validar userId obrigatório")
    void shouldValidateRequiredUserId() throws Exception {
        // Given
        String requestWithoutUserId = "{\"description\":\"Test post\"}";

        // When & Then
        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestWithoutUserId))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve aceitar diferentes tamanhos de página")
    void shouldAcceptDifferentPageSizes() throws Exception {
        // Given - Criar 10 posts
        for (int i = 1; i <= 10; i++) {
            PostRequest request = new PostRequest();
            request.setUserId(1L);
            request.setDescription("Post " + i);

            mockMvc.perform(post("/api/posts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // When & Then - Testar diferentes tamanhos
        mockMvc.perform(get("/api/posts")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)));

        mockMvc.perform(get("/api/posts")
                .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)));
    }

    @Test
    @DisplayName("Deve navegar entre páginas")
    void shouldNavigateBetweenPages() throws Exception {
        // Given - Criar 5 posts
        for (int i = 1; i <= 5; i++) {
            PostRequest request = new PostRequest();
            request.setUserId(1L);
            request.setDescription("Post " + i);

            mockMvc.perform(post("/api/posts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // When & Then - Página 0
        mockMvc.perform(get("/api/posts")
                .param("page", "0")
                .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(0));

        // Página 1
        mockMvc.perform(get("/api/posts")
                .param("page", "1")
                .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(1));

        // Página 2
        mockMvc.perform(get("/api/posts")
                .param("page", "2")
                .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(2));
    }
}
