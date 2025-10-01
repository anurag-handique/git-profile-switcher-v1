package com.gitprofilemanager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a Git profile with user credentials and metadata
 */
public class GitProfile {
    
    private String id;
    private String name;
    private String email;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime lastUsed;
    private boolean isDefault;
    
    @JsonCreator
    public GitProfile(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("email") String email,
            @JsonProperty("description") String description,
            @JsonProperty("createdAt") LocalDateTime createdAt,
            @JsonProperty("lastUsed") LocalDateTime lastUsed,
            @JsonProperty("isDefault") boolean isDefault) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.description = description;
        this.createdAt = createdAt;
        this.lastUsed = lastUsed;
        this.isDefault = isDefault;
    }
    
    public GitProfile(String name, String email) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.description = "";
        this.createdAt = LocalDateTime.now();
        this.lastUsed = null;
        this.isDefault = false;
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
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
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getLastUsed() {
        return lastUsed;
    }
    
    public void setLastUsed(LocalDateTime lastUsed) {
        this.lastUsed = lastUsed;
    }
    
    public boolean isDefault() {
        return isDefault;
    }
    
    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }
    
    /**
     * Updates the last used timestamp
     */
    public void markAsUsed() {
        this.lastUsed = LocalDateTime.now();
    }
    
    /**
     * Returns a display name for the profile
     */
    @JsonIgnore
    public String getDisplayName() {
        return String.format("%s (%s)", name, email);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GitProfile that = (GitProfile) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "GitProfile{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                ", lastUsed=" + lastUsed +
                ", isDefault=" + isDefault +
                '}';
    }
}
