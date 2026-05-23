package com.example.proxnet.domain.post;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "posts")
public class Post {

    /**
     * Entidade `Post` representa uma publicação no feed social.
     * 
     * Campos principais:
     * - id: chave primária gerada automaticamente (Long)
     * - userId: ID do usuário que criou o post (obrigatório, Long)
     * - description: texto/conteúdo do post (opcional, até 2000 caracteres)
     * - imageUrl: URL da imagem anexada ao post (opcional, armazenada no Firebase Storage)
     * - createdAt: timestamp de criação (Instant, usado para ordenação do feed)
     * 
     * Observações:
     * - Posts são ordenados por createdAt (mais recentes primeiro) no feed
     * - imageUrl é gerada automaticamente ao usar o endpoint /create-with-image
     * - Um post pode ter apenas texto, apenas imagem, ou ambos
     */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(length = 2000)
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "created_at")
    private Instant createdAt;

    public Post() {}

    public Post(Long id, Long userId, String description, String imageUrl, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.description = description;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
