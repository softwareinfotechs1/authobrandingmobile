package com.autobranding.app.model;

import com.google.gson.annotations.SerializedName;

public class SubscriptionResponse {
    
    @SerializedName("is_active")
    private boolean isActive;
    
    @SerializedName("expires_at")
    private String expiresAt;
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public String getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(String expiresAt) {
        this.expiresAt = expiresAt;
    }

} 