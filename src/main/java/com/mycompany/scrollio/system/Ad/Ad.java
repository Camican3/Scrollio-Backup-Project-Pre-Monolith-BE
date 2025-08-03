package com.mycompany.scrollio.system.Ad;

import jakarta.json.bind.annotation.JsonbProperty;

import java.time.LocalDateTime;

public class Ad {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("advertiser_id")
    private Long advertiserId;
    
    @JsonbProperty("title")
    private String title;
    
    @JsonbProperty("description")
    private String description;
    
    @JsonbProperty("image_url")
    private String imageUrl;
    
    @JsonbProperty("video_url")
    private String videoUrl;
    
    @JsonbProperty("target_url")
    private String targetUrl;
    
    @JsonbProperty("ad_type")
    private String adType;
    
    @JsonbProperty("placement")
    private String placement;
    
    @JsonbProperty("budget")
    private Double budget;
    
    @JsonbProperty("daily_budget")
    private Double dailyBudget;
    
    @JsonbProperty("impression_count")
    private Integer impressionCount;
    
    @JsonbProperty("click_count")
    private Integer clickCount;
    
    @JsonbProperty("status")
    private String status;
    
    @JsonbProperty("start_date")
    private LocalDateTime startDate;
    
    @JsonbProperty("end_date")
    private LocalDateTime endDate;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updated_at")
    private LocalDateTime updatedAt;
    
    // Additional fields for UI display
    @JsonbProperty("advertiser_name")
    private String advertiserName;
    
    @JsonbProperty("advertiser_logo_url")
    private String advertiserLogoUrl;

    // Default constructor
    public Ad() {}

    // Constructor with required fields
    public Ad(Long advertiserId, String title, String description, String adType, String placement) {
        this.advertiserId = advertiserId;
        this.title = title;
        this.description = description;
        this.adType = adType;
        this.placement = placement;
        this.impressionCount = 0;
        this.clickCount = 0;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor with all fields
    public Ad(Long id, Long advertiserId, String title, String description, String imageUrl, 
               String videoUrl, String targetUrl, String adType, String placement, Double budget,
               Double dailyBudget, Integer impressionCount, Integer clickCount, String status,
               LocalDateTime startDate, LocalDateTime endDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.advertiserId = advertiserId;
        this.title = title;
        this.description = description;
        this.imageUrl = imageUrl;
        this.videoUrl = videoUrl;
        this.targetUrl = targetUrl;
        this.adType = adType;
        this.placement = placement;
        this.budget = budget;
        this.dailyBudget = dailyBudget;
        this.impressionCount = impressionCount;
        this.clickCount = clickCount;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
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

    public Long getAdvertiserId() {
        return advertiserId;
    }

    public void setAdvertiserId(Long advertiserId) {
        this.advertiserId = advertiserId;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public String getAdType() {
        return adType;
    }

    public void setAdType(String adType) {
        this.adType = adType;
    }

    public String getPlacement() {
        return placement;
    }

    public void setPlacement(String placement) {
        this.placement = placement;
    }

    public Double getBudget() {
        return budget;
    }

    public void setBudget(Double budget) {
        this.budget = budget;
    }

    public Double getDailyBudget() {
        return dailyBudget;
    }

    public void setDailyBudget(Double dailyBudget) {
        this.dailyBudget = dailyBudget;
    }

    public Integer getImpressionCount() {
        return impressionCount;
    }

    public void setImpressionCount(Integer impressionCount) {
        this.impressionCount = impressionCount;
    }

    public Integer getClickCount() {
        return clickCount;
    }

    public void setClickCount(Integer clickCount) {
        this.clickCount = clickCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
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

    public String getAdvertiserName() {
        return advertiserName;
    }

    public void setAdvertiserName(String advertiserName) {
        this.advertiserName = advertiserName;
    }

    public String getAdvertiserLogoUrl() {
        return advertiserLogoUrl;
    }

    public void setAdvertiserLogoUrl(String advertiserLogoUrl) {
        this.advertiserLogoUrl = advertiserLogoUrl;
    }

    @Override
    public String toString() {
        return "Ad{" +
                "id=" + id +
                ", advertiserId=" + advertiserId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", videoUrl='" + videoUrl + '\'' +
                ", targetUrl='" + targetUrl + '\'' +
                ", adType='" + adType + '\'' +
                ", placement='" + placement + '\'' +
                ", budget=" + budget +
                ", dailyBudget=" + dailyBudget +
                ", impressionCount=" + impressionCount +
                ", clickCount=" + clickCount +
                ", status='" + status + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", advertiserName='" + advertiserName + '\'' +
                ", advertiserLogoUrl='" + advertiserLogoUrl + '\'' +
                '}';
    }

    public Object getImpressions() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getImpressions'");
    }

    public Object getClicks() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getClicks'");
    }

    public Object getSpent() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getSpent'");
    }

    public Object getTargetAudience() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTargetAudience'");
    }
} 