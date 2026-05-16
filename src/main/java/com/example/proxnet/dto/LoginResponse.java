package com.example.proxnet.dto;

import com.example.proxnet.domain.user.User;

public class LoginResponse {

    private Long userId;
    private String name;
    private String email;
    private String bio;
    private String stack;
    private String position;
    private String uuidBluetooth;
    private String profileImageUrl;
    private String message;

    public LoginResponse() {}

    public LoginResponse(User user, String message) {
        this.userId = user.getId();
        this.name = user.getName();
        this.email = user.getEmail();
        this.bio = user.getBio();
        this.stack = user.getStack();
        this.position = user.getPosition();
        this.uuidBluetooth = user.getUuidBluetooth();
        this.profileImageUrl = user.getProfileImageUrl();
        this.message = message;
    }

    // Getters e Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
