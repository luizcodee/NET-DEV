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
     * Campos principais:
     * - id: chave primária gerada automaticamente
     * - name: nome do usuário (obrigatório)
     * - bio: biografia/descrição (até 1000 caracteres)
     * - stack: stack de tecnologias (ex: "Java, Spring, React")
     * - position: cargo/posição (ex: "Desenvolvedor")
     * - uuidBluetooth: UUID do dispositivo Bluetooth (mapeado para coluna uuid_bluetooth)
     * - profileImageUrl: URL da imagem de perfil (armazenada no Firebase Storage)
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
