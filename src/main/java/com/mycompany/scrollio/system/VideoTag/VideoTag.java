package com.mycompany.scrollio.system.VideoTag;

import jakarta.json.bind.annotation.JsonbProperty;

import java.time.LocalDateTime;

public class VideoTag {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("video_id")
    private Long videoId;
    
    @JsonbProperty("tag_id")
    private Long tagId;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    // Additional fields for UI display
    @JsonbProperty("tag_name")
    private String tagName;
    
    @JsonbProperty("video_title")
    private String videoTitle;

    // Default constructor
    public VideoTag() {}

    // Constructor with required fields
    public VideoTag(Long videoId, Long tagId) {
        this.videoId = videoId;
        this.tagId = tagId;
        this.createdAt = LocalDateTime.now();
    }

    // Constructor with all fields
    public VideoTag(Long id, Long videoId, Long tagId, LocalDateTime createdAt) {
        this.id = id;
        this.videoId = videoId;
        this.tagId = tagId;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getVideoTitle() {
        return videoTitle;
    }

    public void setVideoTitle(String videoTitle) {
        this.videoTitle = videoTitle;
    }

    @Override
    public String toString() {
        return "VideoTag{" +
                "id=" + id +
                ", videoId=" + videoId +
                ", tagId=" + tagId +
                ", createdAt=" + createdAt +
                ", tagName='" + tagName + '\'' +
                ", videoTitle='" + videoTitle + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VideoTag videoTag = (VideoTag) o;
        return videoId.equals(videoTag.videoId) && tagId.equals(videoTag.tagId);
    }

    @Override
    public int hashCode() {
        return videoId.hashCode() * 31 + tagId.hashCode();
    }
} 