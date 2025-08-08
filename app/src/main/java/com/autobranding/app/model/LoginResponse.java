package com.autobranding.app.model;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    
    @SerializedName("user")
    private User user;
    
    @SerializedName("token")
    private String token;

    @SerializedName("expires_at")
    private String expiresAt;
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }

    public String getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    public String getFullToken() {
        return token;
    }
} 