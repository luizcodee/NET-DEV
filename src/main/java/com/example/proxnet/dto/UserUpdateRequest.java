package com.example.proxnet.dto;

import jakarta.validation.constraints.Size;

public class UserUpdateRequest {

    // DTO usado para atualizar campos mutáveis do perfil do usuário.
    // Campos nulos significam "não alterar".

    @Size(max = 1000)
    private String bio;

    @Size(max = 255)
    private String stack;

    @Size(max = 255)
    private String position;

    @Size(max = 255)
    private String uuidBluetooth;

    public UserUpdateRequest() {}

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
}
