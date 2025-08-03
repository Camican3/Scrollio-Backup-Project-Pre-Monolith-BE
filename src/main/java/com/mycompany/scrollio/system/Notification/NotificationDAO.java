package com.mycompany.scrollio.system.Notification;

import com.mycompany.scrollio.DBConfig;
import com.mycompany.scrollio.system.Notification.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    private static final Logger logger = LoggerFactory.getLogger(NotificationDAO.class);

    // Create new notification
    public Long createNotification(Notification notification) throws  SQLException {
        String sql = "INSERT INTO notifications (user_id, from_user_id, notification_type, title, message, " +
                    "related_video_id, related_comment_id, is_read) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, notification.getUserId());
            stmt.setLong(2, notification.getFromUserId());
            stmt.setString(3, notification.getNotificationType());
            stmt.setString(4, notification.getTitle());
            stmt.setString(5, notification.getMessage());
            stmt.setObject(6, notification.getRelatedVideoId());
            stmt.setObject(7, notification.getRelatedCommentId());
            stmt.setBoolean(8, notification.getIsRead() != null ? notification.getIsRead() : false);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating notification failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long notificationId = generatedKeys.getLong(1);
                    logger.info("Created notification with ID: {} for user: {} from user: {}", 
                              notificationId, notification.getUserId(), notification.getFromUserId());
                    return notificationId;
                } else {
                    throw new SQLException("Creating notification failed, no ID obtained.");
                }
            }
        }
    }

    // Get notification by ID
    public Notification getNotificationById(Long id) throws  SQLException {
        String sql = "SELECT n.*, u.username as from_username, u.display_name as from_display_name, " +
                    "u.profile_picture_url as from_profile_picture_url, v.title as video_title, " +
                    "v.thumbnail_url as video_thumbnail_url " +
                    "FROM notifications n " +
                    "JOIN users u ON n.from_user_id = u.id " +
                    "LEFT JOIN videos v ON n.related_video_id = v.id " +
                    "WHERE n.id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToNotification(rs);
                }
            }
        }
        return null;
    }

    // Get notifications for user
    public List<Notification> getNotificationsForUser(Long userId, int limit, int offset, boolean unreadOnly) throws  SQLException {
        String sql = "SELECT n.*, u.username as from_username, u.display_name as from_display_name, " +
                    "u.profile_picture_url as from_profile_picture_url, v.title as video_title, " +
                    "v.thumbnail_url as video_thumbnail_url " +
                    "FROM notifications n " +
                    "JOIN users u ON n.from_user_id = u.id " +
                    "LEFT JOIN videos v ON n.related_video_id = v.id " +
                    "WHERE n.user_id = ? " +
                    (unreadOnly ? "AND n.is_read = false " : "") +
                    "ORDER BY n.created_at DESC LIMIT ? OFFSET ?";
        
        List<Notification> notifications = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapResultSetToNotification(rs));
                }
            }
        }
        return notifications;
    }

    // Mark notification as read
    public boolean markNotificationAsRead(Long notificationId) throws  SQLException {
        String sql = "UPDATE notifications SET is_read = true, updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(2, notificationId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Marked notification ID: {} as read", notificationId);
            return affectedRows > 0;
        }
    }

    // Mark all notifications as read for user
    public boolean markAllNotificationsAsRead(Long userId) throws  SQLException {
        String sql = "UPDATE notifications SET is_read = true, updated_at = ? WHERE user_id = ? AND is_read = false";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(2, userId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Marked all notifications as read for user: {}, affected rows: {}", userId, affectedRows);
            return affectedRows > 0;
        }
    }

    // Delete notification
    public boolean deleteNotification(Long notificationId) throws  SQLException {
        String sql = "DELETE FROM notifications WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, notificationId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted notification ID: {}, affected rows: {}", notificationId, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get unread notification count for user
    public int getUnreadNotificationCount(Long userId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = false";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Get notifications by type
    public List<Notification> getNotificationsByType(Long userId, String notificationType, int limit, int offset) throws  SQLException {
        String sql = "SELECT n.*, u.username as from_username, u.display_name as from_display_name, " +
                    "u.profile_picture_url as from_profile_picture_url, v.title as video_title, " +
                    "v.thumbnail_url as video_thumbnail_url " +
                    "FROM notifications n " +
                    "JOIN users u ON n.from_user_id = u.id " +
                    "LEFT JOIN videos v ON n.related_video_id = v.id " +
                    "WHERE n.user_id = ? AND n.notification_type = ? " +
                    "ORDER BY n.created_at DESC LIMIT ? OFFSET ?";
        
        List<Notification> notifications = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setString(2, notificationType);
            stmt.setInt(3, limit);
            stmt.setInt(4, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapResultSetToNotification(rs));
                }
            }
        }
        return notifications;
    }

    // Create follow notification
    public Long createFollowNotification(Long userId, Long fromUserId) throws  SQLException {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setFromUserId(fromUserId);
        notification.setNotificationType("FOLLOW");
        notification.setTitle("New Follower");
        notification.setMessage("started following you");
        
        return createNotification(notification);
    }

    // Create like notification
    public Long createLikeNotification(Long userId, Long fromUserId, Long videoId) throws  SQLException {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setFromUserId(fromUserId);
        notification.setNotificationType("LIKE");
        notification.setTitle("New Like");
        notification.setMessage("liked your video");
        notification.setRelatedVideoId(videoId);
        
        return createNotification(notification);
    }

    // Create comment notification
    public Long createCommentNotification(Long userId, Long fromUserId, Long videoId, Long commentId) throws  SQLException {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setFromUserId(fromUserId);
        notification.setNotificationType("COMMENT");
        notification.setTitle("New Comment");
        notification.setMessage("commented on your video");
        notification.setRelatedVideoId(videoId);
        notification.setRelatedCommentId(commentId);
        
        return createNotification(notification);
    }

    // Create mention notification
    public Long createMentionNotification(Long userId, Long fromUserId, Long videoId, Long commentId) throws  SQLException {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setFromUserId(fromUserId);
        notification.setNotificationType("MENTION");
        notification.setTitle("Mentioned You");
        notification.setMessage("mentioned you in a comment");
        notification.setRelatedVideoId(videoId);
        notification.setRelatedCommentId(commentId);
        
        return createNotification(notification);
    }

    // Delete old notifications (cleanup)
    public boolean deleteOldNotifications(int daysOld) throws  SQLException {
        String sql = "DELETE FROM notifications WHERE created_at < ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
            stmt.setTimestamp(1, Timestamp.valueOf(cutoffDate));
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted {} old notifications (older than {} days)", affectedRows, daysOld);
            return affectedRows > 0;
        }
    }

    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getLong("id"));
        notification.setUserId(rs.getLong("user_id"));
        notification.setFromUserId(rs.getLong("from_user_id"));
        notification.setNotificationType(rs.getString("notification_type"));
        notification.setTitle(rs.getString("title"));
        notification.setMessage(rs.getString("message"));
        
        Long relatedVideoId = rs.getLong("related_video_id");
        if (!rs.wasNull()) {
            notification.setRelatedVideoId(relatedVideoId);
        }
        
        Long relatedCommentId = rs.getLong("related_comment_id");
        if (!rs.wasNull()) {
            notification.setRelatedCommentId(relatedCommentId);
        }
        
        notification.setIsRead(rs.getBoolean("is_read"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            notification.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            notification.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        // Additional display fields
        notification.setFromUsername(rs.getString("from_username"));
        notification.setFromDisplayName(rs.getString("from_display_name"));
        notification.setFromProfilePictureUrl(rs.getString("from_profile_picture_url"));
        notification.setVideoTitle(rs.getString("video_title"));
        notification.setVideoThumbnailUrl(rs.getString("video_thumbnail_url"));
        
        return notification;
    }
} 