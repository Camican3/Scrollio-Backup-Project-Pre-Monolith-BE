package com.mycompany.scrollio.system.Follow;

import jakarta.json.bind.annotation.JsonbProperty;

import java.time.LocalDateTime;

public class Follow {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("follower_id")
    private Long followerId;
    
    @JsonbProperty("following_id")
    private Long followingId;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updated_at")
    private LocalDateTime updatedAt;
    
    // Additional fields for UI display
    @JsonbProperty("follower_username")
    private String followerUsername;
    
    @JsonbProperty("follower_display_name")
    private String followerDisplayName;
    
    @JsonbProperty("follower_profile_picture_url")
    private String followerProfilePictureUrl;
    
    @JsonbProperty("following_username")
    private String followingUsername;
    
    @JsonbProperty("following_display_name")
    private String followingDisplayName;
    
    @JsonbProperty("following_profile_picture_url")
    private String followingProfilePictureUrl;

    // Default constructor
    public Follow() {}

    // Constructor with required fields
    public Follow(Long followerId, Long followingId) {
        this.followerId = followerId;
        this.followingId = followingId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor with all fields
    public Follow(Long id, Long followerId, Long followingId, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.followerId = followerId;
        this.followingId = followingId;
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

    public Long getFollowerId() {
        return followerId;
    }

    public void setFollowerId(Long followerId) {
        this.followerId = followerId;
    }

    public Long getFollowingId() {
        return followingId;
    }

    public void setFollowingId(Long followingId) {
        this.followingId = followingId;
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

    public String getFollowerUsername() {
        return followerUsername;
    }

    public void setFollowerUsername(String followerUsername) {
        this.followerUsername = followerUsername;
    }

    public String getFollowerDisplayName() {
        return followerDisplayName;
    }

    public void setFollowerDisplayName(String followerDisplayName) {
        this.followerDisplayName = followerDisplayName;
    }

    public String getFollowerProfilePictureUrl() {
        return followerProfilePictureUrl;
    }

    public void setFollowerProfilePictureUrl(String followerProfilePictureUrl) {
        this.followerProfilePictureUrl = followerProfilePictureUrl;
    }

    public String getFollowingUsername() {
        return followingUsername;
    }

    public void setFollowingUsername(String followingUsername) {
        this.followingUsername = followingUsername;
    }

    public String getFollowingDisplayName() {
        return followingDisplayName;
    }

    public void setFollowingDisplayName(String followingDisplayName) {
        this.followingDisplayName = followingDisplayName;
    }

    public String getFollowingProfilePictureUrl() {
        return followingProfilePictureUrl;
    }

    public void setFollowingProfilePictureUrl(String followingProfilePictureUrl) {
        this.followingProfilePictureUrl = followingProfilePictureUrl;
    }

    @Override
    public String toString() {
        return "Follow{" +
                "id=" + id +
                ", followerId=" + followerId +
                ", followingId=" + followingId +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", followerUsername='" + followerUsername + '\'' +
                ", followerDisplayName='" + followerDisplayName + '\'' +
                ", followerProfilePictureUrl='" + followerProfilePictureUrl + '\'' +
                ", followingUsername='" + followingUsername + '\'' +
                ", followingDisplayName='" + followingDisplayName + '\'' +
                ", followingProfilePictureUrl='" + followingProfilePictureUrl + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Follow follow = (Follow) o;
        return followerId.equals(follow.followerId) && followingId.equals(follow.followingId);
    }

    @Override
    public int hashCode() {
        return followerId.hashCode() * 31 + followingId.hashCode();
    }

    public void setFollowedId(Long followedId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setFollowedId'");
    }
} 