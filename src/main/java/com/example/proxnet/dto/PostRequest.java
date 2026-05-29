package com.example.proxnet.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PostRequest {

    // DTO para criação de posts. Contém o ID do usuário autor e
    // conteúdo opcional (descrição e imagem).

    @NotNull
    @JsonAlias({"user_id"})
    private Long userId;

    @Size(max = 2000)
    private String description;

    @Size(max = 2000)
    private String imageUrl;

    public PostRequest() {}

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
}
