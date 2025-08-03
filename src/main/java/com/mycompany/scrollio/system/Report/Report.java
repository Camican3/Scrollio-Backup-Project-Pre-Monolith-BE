package com.mycompany.scrollio.system.Report;

import jakarta.json.bind.annotation.JsonbProperty;

import java.time.LocalDateTime;

public class Report {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("reporter_id")
    private Long reporterId;
    
    @JsonbProperty("video_id")
    private Long videoId;
    
    @JsonbProperty("report_type")
    private String reportType;
    
    @JsonbProperty("reason")
    private String reason;
    
    @JsonbProperty("description")
    private String description;
    
    @JsonbProperty("status")
    private String status;
    
    @JsonbProperty("moderator_id")
    private Long moderatorId;
    
    @JsonbProperty("moderator_notes")
    private String moderatorNotes;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updated_at")
    private LocalDateTime updatedAt;
    
    @JsonbProperty("resolved_at")
    private LocalDateTime resolvedAt;
    
    // Additional fields for UI display
    @JsonbProperty("reporter_username")
    private String reporterUsername;
    
    @JsonbProperty("video_title")
    private String videoTitle;
    
    @JsonbProperty("moderator_username")
    private String moderatorUsername;

    // Default constructor
    public Report() {}

    // Constructor with required fields
    public Report(Long reporterId, Long videoId, String reportType, String reason) {
        this.reporterId = reporterId;
        this.videoId = videoId;
        this.reportType = reportType;
        this.reason = reason;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor with all fields
    public Report(Long id, Long reporterId, Long videoId, String reportType, String reason, 
                  String description, String status, Long moderatorId, String moderatorNotes,
                  LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime resolvedAt) {
        this.id = id;
        this.reporterId = reporterId;
        this.videoId = videoId;
        this.reportType = reportType;
        this.reason = reason;
        this.description = description;
        this.status = status;
        this.moderatorId = moderatorId;
        this.moderatorNotes = moderatorNotes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReporterId() {
        return reporterId;
    }

    public void setReporterId(Long reporterId) {
        this.reporterId = reporterId;
    }

    public Long getVideoId() {
        return videoId;
    }

    public void setVideoId(Long videoId) {
        this.videoId = videoId;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getModeratorId() {
        return moderatorId;
    }

    public void setModeratorId(Long moderatorId) {
        this.moderatorId = moderatorId;
    }

    public String getModeratorNotes() {
        return moderatorNotes;
    }

    public void setModeratorNotes(String moderatorNotes) {
        this.moderatorNotes = moderatorNotes;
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

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public String getReporterUsername() {
        return reporterUsername;
    }

    public void setReporterUsername(String reporterUsername) {
        this.reporterUsername = reporterUsername;
    }

    public String getVideoTitle() {
        return videoTitle;
    }

    public void setVideoTitle(String videoTitle) {
        this.videoTitle = videoTitle;
    }

    public String getModeratorUsername() {
        return moderatorUsername;
    }

    public void setModeratorUsername(String moderatorUsername) {
        this.moderatorUsername = moderatorUsername;
    }

    @Override
    public String toString() {
        return "Report{" +
                "id=" + id +
                ", reporterId=" + reporterId +
                ", videoId=" + videoId +
                ", reportType='" + reportType + '\'' +
                ", reason='" + reason + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                ", moderatorId=" + moderatorId +
                ", moderatorNotes='" + moderatorNotes + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", resolvedAt=" + resolvedAt +
                ", reporterUsername='" + reporterUsername + '\'' +
                ", videoTitle='" + videoTitle + '\'' +
                ", moderatorUsername='" + moderatorUsername + '\'' +
                '}';
    }
} 