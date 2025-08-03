package com.mycompany.scrollio.system.Notification;

import com.mycompany.scrollio.system.Notification.NotificationDAO;
import com.mycompany.scrollio.system.User.UserDAO;
import com.mycompany.scrollio.system.Notification.Notification;
import com.mycompany.scrollio.system.User.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationDAO notificationDAO;
    private final UserDAO userDAO;

    public NotificationService() {
        this.notificationDAO = new NotificationDAO();
        this.userDAO = new UserDAO();
    }

    // Create notification
    public Long createNotification(Long userId, Long fromUserId, String notificationType, 
                                 String title, String message, Long relatedVideoId, Long relatedCommentId) throws SQLException {
        // Validate inputs
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (fromUserId == null) {
            throw new IllegalArgumentException("From user ID cannot be null");
        }
        if (notificationType == null || notificationType.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification type cannot be empty");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }

        // Validate notification type
        if (!isValidNotificationType(notificationType)) {
            throw new IllegalArgumentException("Invalid notification type: " + notificationType);
        }

        // Check if users exist
        User user = userDAO.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }

        User fromUser = userDAO.getUserById(fromUserId);
        if (fromUser == null) {
            throw new IllegalArgumentException("From user not found with ID: " + fromUserId);
        }

        // Don't create notification if user is notifying themselves
        if (userId.equals(fromUserId)) {
            logger.info("Skipping self-notification for user: {}", userId);
            return null;
        }

        // Create notification
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setFromUserId(fromUserId);
        notification.setNotificationType(notificationType.toUpperCase());
        notification.setTitle(title.trim());
        notification.setMessage(message.trim());
        notification.setRelatedVideoId(relatedVideoId);
        notification.setRelatedCommentId(relatedCommentId);
        notification.setIsRead(false);

        Long notificationId = notificationDAO.createNotification(notification);
        logger.info("Created notification ID: {} for user: {} from user: {}", notificationId, userId, fromUserId);
        return notificationId;
    }

    // Get notification by ID
    public Notification getNotificationById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Notification ID cannot be null");
        }

        Notification notification = notificationDAO.getNotificationById(id);
        if (notification == null) {
            logger.warn("Notification not found with ID: {}", id);
        }
        return notification;
    }

    // Get notifications for user
    public List<Notification> getNotificationsForUser(Long userId, int limit, int offset, boolean unreadOnly) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return notificationDAO.getNotificationsForUser(userId, limit, offset, unreadOnly);
    }

    // Mark notification as read
    public boolean markNotificationAsRead(Long notificationId) throws SQLException {
        if (notificationId == null) {
            throw new IllegalArgumentException("Notification ID cannot be null");
        }

        boolean marked = notificationDAO.markNotificationAsRead(notificationId);
        if (marked) {
            logger.info("Marked notification as read: {}", notificationId);
        }
        return marked;
    }

    // Mark all notifications as read for user
    public boolean markAllNotificationsAsRead(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        boolean marked = notificationDAO.markAllNotificationsAsRead(userId);
        if (marked) {
            logger.info("Marked all notifications as read for user: {}", userId);
        }
        return marked;
    }

    // Delete notification
    public boolean deleteNotification(Long notificationId) throws SQLException {
        if (notificationId == null) {
            throw new IllegalArgumentException("Notification ID cannot be null");
        }

        boolean deleted = notificationDAO.deleteNotification(notificationId);
        if (deleted) {
            logger.info("Deleted notification: {}", notificationId);
        }
        return deleted;
    }

    // Get unread notification count for user
    public int getUnreadNotificationCount(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        return notificationDAO.getUnreadNotificationCount(userId);
    }

    // Get notifications by type
    public List<Notification> getNotificationsByType(Long userId, String notificationType, int limit, int offset) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (notificationType == null || notificationType.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification type cannot be empty");
        }

        if (!isValidNotificationType(notificationType)) {
            throw new IllegalArgumentException("Invalid notification type: " + notificationType);
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;

        return notificationDAO.getNotificationsByType(userId, notificationType.toUpperCase(), limit, offset);
    }

    // Create follow notification
    public Long createFollowNotification(Long userId, Long fromUserId) throws SQLException {
        if (userId == null || fromUserId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        User fromUser = userDAO.getUserById(fromUserId);
        if (fromUser == null) {
            throw new IllegalArgumentException("From user not found");
        }

        String title = "New Follower";
        String message = fromUser.getDisplayName() != null ? 
                       fromUser.getDisplayName() + " started following you" :
                       fromUser.getUsername() + " started following you";

        return createNotification(userId, fromUserId, "FOLLOW", title, message, null, null);
    }

    // Create like notification
    public Long createLikeNotification(Long userId, Long fromUserId, Long videoId) throws SQLException {
        if (userId == null || fromUserId == null || videoId == null) {
            throw new IllegalArgumentException("User IDs and video ID cannot be null");
        }

        User fromUser = userDAO.getUserById(fromUserId);
        if (fromUser == null) {
            throw new IllegalArgumentException("From user not found");
        }

        String title = "New Like";
        String message = fromUser.getDisplayName() != null ? 
                       fromUser.getDisplayName() + " liked your video" :
                       fromUser.getUsername() + " liked your video";

        return createNotification(userId, fromUserId, "LIKE", title, message, videoId, null);
    }

    // Create comment notification
    public Long createCommentNotification(Long userId, Long fromUserId, Long videoId, Long commentId) throws SQLException {
        if (userId == null || fromUserId == null || videoId == null || commentId == null) {
            throw new IllegalArgumentException("User IDs, video ID, and comment ID cannot be null");
        }

        User fromUser = userDAO.getUserById(fromUserId);
        if (fromUser == null) {
            throw new IllegalArgumentException("From user not found");
        }

        String title = "New Comment";
        String message = fromUser.getDisplayName() != null ? 
                       fromUser.getDisplayName() + " commented on your video" :
                       fromUser.getUsername() + " commented on your video";

        return createNotification(userId, fromUserId, "COMMENT", title, message, videoId, commentId);
    }

    // Create mention notification
    public Long createMentionNotification(Long userId, Long fromUserId, Long videoId, Long commentId) throws SQLException {
        if (userId == null || fromUserId == null) {
            throw new IllegalArgumentException("User IDs cannot be null");
        }

        User fromUser = userDAO.getUserById(fromUserId);
        if (fromUser == null) {
            throw new IllegalArgumentException("From user not found");
        }

        String title = "Mentioned You";
        String message = fromUser.getDisplayName() != null ? 
                       fromUser.getDisplayName() + " mentioned you in a comment" :
                       fromUser.getUsername() + " mentioned you in a comment";

        return createNotification(userId, fromUserId, "MENTION", title, message, videoId, commentId);
    }

    // Clean up old notifications
    public boolean cleanupOldNotifications(int daysOld) throws SQLException {
        if (daysOld <= 0) {
            throw new IllegalArgumentException("Days old must be positive");
        }

        boolean cleaned = notificationDAO.deleteOldNotifications(daysOld);
        if (cleaned) {
            logger.info("Cleaned up notifications older than {} days", daysOld);
        }
        return cleaned;
    }

    // Get notification statistics
    public Map<String, Object> getNotificationStatistics(Long userId) throws SQLException {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        Map<String, Object> stats = new HashMap<>();
        
        stats.put("total_notifications", notificationDAO.getNotificationsForUser(userId, Integer.MAX_VALUE, 0, false).size());
        stats.put("unread_count", getUnreadNotificationCount(userId));
        stats.put("follow_notifications", notificationDAO.getNotificationsByType(userId, "FOLLOW", Integer.MAX_VALUE, 0).size());
        stats.put("like_notifications", notificationDAO.getNotificationsByType(userId, "LIKE", Integer.MAX_VALUE, 0).size());
        stats.put("comment_notifications", notificationDAO.getNotificationsByType(userId, "COMMENT", Integer.MAX_VALUE, 0).size());
        stats.put("mention_notifications", notificationDAO.getNotificationsByType(userId, "MENTION", Integer.MAX_VALUE, 0).size());

        return stats;
    }

    // Validate notification type
    private boolean isValidNotificationType(String notificationType) {
        if (notificationType == null) return false;
        
        String[] validTypes = {
            "FOLLOW",
            "LIKE",
            "COMMENT",
            "MENTION",
            "VIDEO_APPROVED",
            "VIDEO_REJECTED",
            "SYSTEM"
        };
        
        for (String validType : validTypes) {
            if (validType.equalsIgnoreCase(notificationType)) {
                return true;
            }
        }
        return false;
    }

    // Process notification settings
    public boolean shouldSendNotification(Long userId, String notificationType) throws SQLException {
        // This could check user notification settings
        // For now, return true for all notifications
        return true;
    }

    // Batch create notifications
    public void createBatchNotifications(List<Notification> notifications) throws SQLException {
        for (Notification notification : notifications) {
            try {
                createNotification(
                    notification.getUserId(),
                    notification.getFromUserId(),
                    notification.getNotificationType(),
                    notification.getTitle(),
                    notification.getMessage(),
                    notification.getRelatedVideoId(),
                    notification.getRelatedCommentId()
                );
            } catch (Exception e) {
                logger.error("Failed to create notification: {}", notification, e);
            }
        }
    }
} 