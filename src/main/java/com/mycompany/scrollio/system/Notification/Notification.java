package com.mycompany.scrollio.system.Notification;

import jakarta.json.bind.annotation.JsonbProperty;

import java.time.LocalDateTime;

public class Notification {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("user_id")
    private Long userId;
    
    @JsonbProperty("from_user_id")
    private Long fromUserId;
    
    @JsonbProperty("notification_type")
    private String notificationType;
    
    @JsonbProperty("title")
    private String title;
    
    @JsonbProperty("message")
    private String message;
    
    @JsonbProperty("related_video_id")
    private Long relatedVideoId;
    
    @JsonbProperty("related_comment_id")
    private Long relatedCommentId;
    
    @JsonbProperty("is_read")
    private Boolean isRead;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updated_at")
    private LocalDateTime updatedAt;
    
    // Additional fields for UI display
    @JsonbProperty("from_username")
    private String fromUsername;
    
    @JsonbProperty("from_display_name")
    private String fromDisplayName;
    
    @JsonbProperty("from_profile_picture_url")
    private String fromProfilePictureUrl;
    
    @JsonbProperty("video_title")
    private String videoTitle;
    
    @JsonbProperty("video_thumbnail_url")
    private String videoThumbnailUrl;

    // Default constructor
    public Notification() {}

    // Constructor with required fields
    public Notification(Long userId, Long fromUserId, String notificationType, String title, String message) {
        this.userId = userId;
        this.fromUserId = fromUserId;
        this.notificationType = notificationType;
        this.title = title;
        this.message = message;
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor with all fields
    public Notification(Long id, Long userId, Long fromUserId, String notificationType, String title, 
                       String message, Long relatedVideoId, Long relatedCommentId, Boolean isRead,
                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.fromUserId = fromUserId;
        this.notificationType = notificationType;
        this.title = title;
        this.message = message;
        this.relatedVideoId = relatedVideoId;
        this.relatedCommentId = relatedCommentId;
        this.isRead = isRead;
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

    public Long getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(Long fromUserId) {
        this.fromUserId = fromUserId;
    }

    public String getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(String notificationType) {
        this.notificationType = notificationType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getRelatedVideoId() {
        return relatedVideoId;
    }

    public void setRelatedVideoId(Long relatedVideoId) {
        this.relatedVideoId = relatedVideoId;
    }

    public Long getRelatedCommentId() {
        return relatedCommentId;
    }

    public void setRelatedCommentId(Long relatedCommentId) {
        this.relatedCommentId = relatedCommentId;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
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

    public String getFromUsername() {
        return fromUsername;
    }

    public void setFromUsername(String fromUsername) {
        this.fromUsername = fromUsername;
    }

    public String getFromDisplayName() {
        return fromDisplayName;
    }

    public void setFromDisplayName(String fromDisplayName) {
        this.fromDisplayName = fromDisplayName;
    }

    public String getFromProfilePictureUrl() {
        return fromProfilePictureUrl;
    }

    public void setFromProfilePictureUrl(String fromProfilePictureUrl) {
        this.fromProfilePictureUrl = fromProfilePictureUrl;
    }

    public String getVideoTitle() {
        return videoTitle;
    }

    public void setVideoTitle(String videoTitle) {
        this.videoTitle = videoTitle;
    }

    public String getVideoThumbnailUrl() {
        return videoThumbnailUrl;
    }

    public void setVideoThumbnailUrl(String videoThumbnailUrl) {
        this.videoThumbnailUrl = videoThumbnailUrl;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", userId=" + userId +
                ", fromUserId=" + fromUserId +
                ", notificationType='" + notificationType + '\'' +
                ", title='" + title + '\'' +
                ", message='" + message + '\'' +
                ", relatedVideoId=" + relatedVideoId +
                ", relatedCommentId=" + relatedCommentId +
                ", isRead=" + isRead +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", fromUsername='" + fromUsername + '\'' +
                ", fromDisplayName='" + fromDisplayName + '\'' +
                ", fromProfilePictureUrl='" + fromProfilePictureUrl + '\'' +
                ", videoTitle='" + videoTitle + '\'' +
                ", videoThumbnailUrl='" + videoThumbnailUrl + '\'' +
                '}';
    }
} 