package com.mycompany.scrollio.system.Message;

import jakarta.json.bind.annotation.JsonbProperty;

import java.time.LocalDateTime;

public class Message {
    @JsonbProperty("id")
    private Long id;
    
    @JsonbProperty("sender_id")
    private Long senderId;
    
    @JsonbProperty("receiver_id")
    private Long receiverId;
    
    @JsonbProperty("message_text")
    private String messageText;
    
    @JsonbProperty("message_type")
    private String messageType;
    
    @JsonbProperty("is_read")
    private Boolean isRead;
    
    @JsonbProperty("read_at")
    private LocalDateTime readAt;
    
    @JsonbProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonbProperty("updated_at")
    private LocalDateTime updatedAt;
    
    // Additional fields for UI display
    @JsonbProperty("sender_username")
    private String senderUsername;
    
    @JsonbProperty("sender_display_name")
    private String senderDisplayName;
    
    @JsonbProperty("sender_profile_picture_url")
    private String senderProfilePictureUrl;
    
    @JsonbProperty("receiver_username")
    private String receiverUsername;
    
    @JsonbProperty("receiver_display_name")
    private String receiverDisplayName;
    
    @JsonbProperty("receiver_profile_picture_url")
    private String receiverProfilePictureUrl;

    // Default constructor
    public Message() {}

    // Constructor with required fields
    public Message(Long senderId, Long receiverId, String messageText) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.messageText = messageText;
        this.messageType = "TEXT";
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor with all fields
    public Message(Long id, Long senderId, Long receiverId, String messageText, String messageType,
                   Boolean isRead, LocalDateTime readAt, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.messageText = messageText;
        this.messageType = messageType;
        this.isRead = isRead;
        this.readAt = readAt;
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

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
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

    public String getSenderUsername() {
        return senderUsername;
    }

    public void setSenderUsername(String senderUsername) {
        this.senderUsername = senderUsername;
    }

    public String getSenderDisplayName() {
        return senderDisplayName;
    }

    public void setSenderDisplayName(String senderDisplayName) {
        this.senderDisplayName = senderDisplayName;
    }

    public String getSenderProfilePictureUrl() {
        return senderProfilePictureUrl;
    }

    public void setSenderProfilePictureUrl(String senderProfilePictureUrl) {
        this.senderProfilePictureUrl = senderProfilePictureUrl;
    }

    public String getReceiverUsername() {
        return receiverUsername;
    }

    public void setReceiverUsername(String receiverUsername) {
        this.receiverUsername = receiverUsername;
    }

    public String getReceiverDisplayName() {
        return receiverDisplayName;
    }

    public void setReceiverDisplayName(String receiverDisplayName) {
        this.receiverDisplayName = receiverDisplayName;
    }

    public String getReceiverProfilePictureUrl() {
        return receiverProfilePictureUrl;
    }

    public void setReceiverProfilePictureUrl(String receiverProfilePictureUrl) {
        this.receiverProfilePictureUrl = receiverProfilePictureUrl;
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", senderId=" + senderId +
                ", receiverId=" + receiverId +
                ", messageText='" + messageText + '\'' +
                ", messageType='" + messageType + '\'' +
                ", isRead=" + isRead +
                ", readAt=" + readAt +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", senderUsername='" + senderUsername + '\'' +
                ", senderDisplayName='" + senderDisplayName + '\'' +
                ", senderProfilePictureUrl='" + senderProfilePictureUrl + '\'' +
                ", receiverUsername='" + receiverUsername + '\'' +
                ", receiverDisplayName='" + receiverDisplayName + '\'' +
                ", receiverProfilePictureUrl='" + receiverProfilePictureUrl + '\'' +
                '}';
    }
} 