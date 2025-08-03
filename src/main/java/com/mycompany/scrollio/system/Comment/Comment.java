package com.mycompany.scrollio.system.Comment;

import com.mycompany.scrollio.system.User.User;
import jakarta.json.bind.annotation.JsonbProperty;
import java.time.LocalDateTime;

public class Comment {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("user_id")
    private Long userId;
    
    @JsonbProperty("video_id")
    private Long videoId;
    
    @JsonbProperty("parent_comment_id")
    private Long parentCommentId;
    
    @JsonbProperty("content")
    private String content;
    
    @JsonbProperty("like_count")
    private Integer likeCount;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updated_at")
    private LocalDateTime updatedAt;
    
    // Additional fields for API responses
    @JsonbProperty("user")
    private User user;
    
    @JsonbProperty("replies")
    private java.util.List<Comment> replies;

    // Default constructor
    public Comment() {
        this.likeCount = 0;
    }

    // Constructor with required fields
    public Comment(Long userId, Long videoId, String content) {
        this();
        this.userId = userId;
        this.videoId = videoId;
        this.content = content;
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

    public Long getParentCommentId() {
        return parentCommentId;
    }

    public void setParentCommentId(Long parentCommentId) {
        this.parentCommentId = parentCommentId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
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

    public java.util.List<Comment> getReplies() {
        return replies;
    }

    public void setReplies(java.util.List<Comment> replies) {
        this.replies = replies;
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", userId=" + userId +
                ", videoId=" + videoId +
                ", content='" + content + '\'' +
                ", likeCount=" + likeCount +
                ", parentCommentId=" + parentCommentId +
                '}';
    }
} 