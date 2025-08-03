package com.mycompany.scrollio.system.Video;

import com.mycompany.scrollio.system.User.User;
import jakarta.json.bind.annotation.JsonbProperty;
import java.time.LocalDateTime;
import java.util.List;

public class Video {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("user_id")
    private Long userId;
    
    @JsonbProperty("title")
    private String title;
    
    @JsonbProperty("description")
    private String description;
    
    @JsonbProperty("video_url")
    private String videoUrl;
    
    @JsonbProperty("thumbnail_url")
    private String thumbnailUrl;
    
    @JsonbProperty("audio_url")
    private String audioUrl;
    
    @JsonbProperty("duration_seconds")
    private Integer durationSeconds;
    
    @JsonbProperty("view_count")
    private Integer viewCount;
    
    @JsonbProperty("like_count")
    private Integer likeCount;
    
    @JsonbProperty("comment_count")
    private Integer commentCount;
    
    @JsonbProperty("share_count")
    private Integer shareCount;
    
    @JsonbProperty("is_public")
    private Boolean isPublic;
    
    @JsonbProperty("is_processed")
    private Boolean isProcessed;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updated_at")
    private LocalDateTime updatedAt;
    
    // Additional fields for API responses
    @JsonbProperty("user")
    private User user;
    
    @JsonbProperty("tags")
    private List<String> tags;
    
    @JsonbProperty("is_liked_by_current_user")
    private Boolean isLikedByCurrentUser;

    // Default constructor
    public Video() {
        this.viewCount = 0;
        this.likeCount = 0;
        this.commentCount = 0;
        this.shareCount = 0;
        this.isPublic = true;
        this.isProcessed = false;
        this.isLikedByCurrentUser = false;
    }

    // Constructor with required fields
    public Video(Long userId, String videoUrl) {
        this();
        this.userId = userId;
        this.videoUrl = videoUrl;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getShareCount() {
        return shareCount;
    }

    public void setShareCount(Integer shareCount) {
        this.shareCount = shareCount;
    }

    public Boolean getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    public Boolean getIsProcessed() {
        return isProcessed;
    }

    public void setIsProcessed(Boolean isProcessed) {
        this.isProcessed = isProcessed;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Boolean getIsLikedByCurrentUser() {
        return isLikedByCurrentUser;
    }

    public void setIsLikedByCurrentUser(Boolean isLikedByCurrentUser) {
        this.isLikedByCurrentUser = isLikedByCurrentUser;
    }

    @Override
    public String toString() {
        return "Video{" +
                "id=" + id +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", videoUrl='" + videoUrl + '\'' +
                ", viewCount=" + viewCount +
                ", likeCount=" + likeCount +
                ", commentCount=" + commentCount +
                ", isPublic=" + isPublic +
                ", isProcessed=" + isProcessed +
                '}';
    }

    public void setStatus(String string) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setStatus'");
    }
} 