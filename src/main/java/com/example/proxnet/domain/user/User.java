package com.example.proxnet.domain.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    /**
     * Entidade `User` representa um usuário da aplicação.
     * 
     * Campos principais:
     * - id: chave primária gerada automaticamente (Long)
     * - name: nome completo do usuário (obrigatório, String)
     * - email: email único para login (obrigatório, String, unique)
     * - passwordHash: senha criptografada com BCrypt (obrigatório, String)
     * - bio: biografia/descrição do usuário (opcional, até 1000 caracteres)
     * - stack: tecnologias que o usuário domina (opcional, ex: "Java, Spring, React")
     * - position: cargo/posição profissional (opcional, ex: "Desenvolvedor Backend")
     * - uuidBluetooth: identificador do dispositivo BLE (opcional, usado pelo ESP32)
     * - profileImageUrl: URL da foto de perfil armazenada no Firebase Storage (opcional)
     * 
     * Observações:
     * - A senha NUNCA é retornada nas respostas da API (apenas o hash é armazenado)
     * - O email é usado para login e deve ser único no sistema
     * - profileImageUrl é gerado automaticamente após upload via endpoint específico
     */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(length = 1000)
    private String bio;

    private String stack;

    // cargo
    private String position;

    @Column(name = "uuid_bluetooth")
    private String uuidBluetooth;



    @Column(name = "profile_image_url")
    private String profileImageUrl;

    public User() {}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getStack() {
        return stack;
    }

    public void setStack(String stack) {
        this.stack = stack;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getUuidBluetooth() {
        return uuidBluetooth;
    }

    public void setUuidBluetooth(String uuidBluetooth) {
        this.uuidBluetooth = uuidBluetooth;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
}
