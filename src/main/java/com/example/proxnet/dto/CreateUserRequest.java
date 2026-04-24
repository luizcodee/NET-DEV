package com.example.proxnet.dto;

import jakarta.validation.constraints.Size;

public class CreateUserRequest {

    // DTO para criação/atualização inicial de um usuário.
    // Observação: não contém `firebaseUid` — este valor vem do token
    // de autenticação e é vinculado ao usuário no backend.

    @Size(max = 255)
    private String name;

    @Size(max = 1000)
    private String bio;

    @Size(max = 255)
    private String stack;

    @Size(max = 255)
    private String position;

    @Size(max = 255)
    private String uuidBluetooth;

    @Size(max = 2000)
    private String profileImageUrl;

    public CreateUserRequest() {}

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
