package com.example.proxnet.dto;

public class UserSummaryResponse {
    private String name;
    private String profileImageUrl;

    public UserSummaryResponse() {}

    public UserSummaryResponse(String name, String profileImageUrl) {
        this.name = name;
        this.profileImageUrl = profileImageUrl;
    }

    // Getters e Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
}