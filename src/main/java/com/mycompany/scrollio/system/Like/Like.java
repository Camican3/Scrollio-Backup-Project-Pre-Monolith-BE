package com.mycompany.scrollio.system.Like;

import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.json.bind.annotation.JsonbTransient;

import java.time.LocalDateTime;

public class Like {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("user_id")
    private Long userId;
    
    @JsonbProperty("video_id")
    private Long videoId;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updated_at")
    private LocalDateTime updatedAt;
    
    // Additional fields for UI display
    @JsonbProperty("user_username")
    private String userUsername;
    
    @JsonbProperty("user_display_name")
    private String userDisplayName;
    
    @JsonbProperty("user_profile_picture_url")
    private String userProfilePictureUrl;

    // Default constructor
    public Like() {}

    // Constructor with required fields
    public Like(Long userId, Long videoId) {
        this.userId = userId;
        this.videoId = videoId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor with all fields
    public Like(Long id, Long userId, Long videoId, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.videoId = videoId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUserUsername() {
        return userUsername;
    }

    public void setUserUsername(String userUsername) {
        this.userUsername = userUsername;
    }

    public String getUserDisplayName() {
        return userDisplayName;
    }

    public void setUserDisplayName(String userDisplayName) {
        this.userDisplayName = userDisplayName;
    }

    public String getUserProfilePictureUrl() {
        return userProfilePictureUrl;
    }

    public void setUserProfilePictureUrl(String userProfilePictureUrl) {
        this.userProfilePictureUrl = userProfilePictureUrl;
    }

    @Override
    public String toString() {
        return "Like{" +
                "id=" + id +
                ", userId=" + userId +
                ", videoId=" + videoId +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", userUsername='" + userUsername + '\'' +
                ", userDisplayName='" + userDisplayName + '\'' +
                ", userProfilePictureUrl='" + userProfilePictureUrl + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Like like = (Like) o;
        return userId.equals(like.userId) && videoId.equals(like.videoId);
    }

    @Override
    public int hashCode() {
        return userId.hashCode() * 31 + videoId.hashCode();
    }
} 