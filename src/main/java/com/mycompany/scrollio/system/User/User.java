package com.mycompany.scrollio.system.User;

import jakarta.json.bind.annotation.JsonbProperty;
import java.time.LocalDateTime;


public class User {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("username")
    private String username;
    
    @JsonbProperty("email")
    private String email;
    
//    @JsonbProperty("passwordHash")
    private String passwordHash;
    
    @JsonbProperty("displayName")
    private String displayName;
    
    @JsonbProperty("bio")
    private String bio;
    
    @JsonbProperty("profilePictureUrl")
    private String profilePictureUrl;
    
    @JsonbProperty("followerCount")
    private Integer followerCount;
    
    @JsonbProperty("followingCount")
    private Integer followingCount;
    
    @JsonbProperty("videoCount")
    private Integer videoCount;
    
    @JsonbProperty("totalLikes")
    private Integer totalLikes;
    
    @JsonbProperty("isVerified")
    private Boolean isVerified;
    
    @JsonbProperty("isPrivate")
    private Boolean isPrivate;
    
    @JsonbProperty("createdAt")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updatedAt")
    private LocalDateTime updatedAt;

    // Default constructor
    public User() {
        this.followerCount = 0;
        this.followingCount = 0;
        this.videoCount = 0;
        this.totalLikes = 0;
        this.isVerified = false;
        this.isPrivate = false;
    }

    // Constructor with required fields
    public User(String username, String email, String passwordHash) {
        this();
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public User(Long id, String username, String email, String passwordHash, String displayName, String bio, String profilePictureUrl, Integer followerCount, Integer followingCount, Integer videoCount, Integer totalLikes, Boolean isVerified, Boolean isPrivate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.bio = bio;
        this.profilePictureUrl = profilePictureUrl;
        this.followerCount = followerCount;
        this.followingCount = followingCount;
        this.videoCount = videoCount;
        this.totalLikes = totalLikes;
        this.isVerified = isVerified;
        this.isPrivate = isPrivate;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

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

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public Integer getFollowerCount() {
        return followerCount;
    }

    public void setFollowerCount(Integer followerCount) {
        this.followerCount = followerCount;
    }

    public Integer getFollowingCount() {
        return followingCount;
    }

    public void setFollowingCount(Integer followingCount) {
        this.followingCount = followingCount;
    }

    public Integer getVideoCount() {
        return videoCount;
    }

    public void setVideoCount(Integer videoCount) {
        this.videoCount = videoCount;
    }

    public Integer getTotalLikes() {
        return totalLikes;
    }

    public void setTotalLikes(Integer totalLikes) {
        this.totalLikes = totalLikes;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public Boolean getIsPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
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
    
    

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", passwordHash='" + passwordHash + '\'' +
                ", displayName='" + displayName + '\'' +
                ", followerCount=" + followerCount +
                ", followingCount=" + followingCount +
                ", videoCount=" + videoCount +
                ", totalLikes=" + totalLikes +
                ", isVerified=" + isVerified +
                ", isPrivate=" + isPrivate +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
} 