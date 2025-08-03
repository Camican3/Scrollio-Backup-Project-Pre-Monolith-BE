package com.mycompany.scrollio.system.Message;

import com.mycompany.scrollio.DBConfig;
import com.mycompany.scrollio.system.Message.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO {
    private static final Logger logger = LoggerFactory.getLogger(MessageDAO.class);

    // Create new message
    public Long createMessage(Message message) throws  SQLException {
        String sql = "INSERT INTO messages (sender_id, receiver_id, message_text, message_type, is_read) " +
                    "VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, message.getSenderId());
            stmt.setLong(2, message.getReceiverId());
            stmt.setString(3, message.getMessageText());
            stmt.setString(4, message.getMessageType() != null ? message.getMessageType() : "TEXT");
            stmt.setBoolean(5, message.getIsRead() != null ? message.getIsRead() : false);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating message failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long messageId = generatedKeys.getLong(1);
                    logger.info("Created message with ID: {} from user: {} to user: {}", 
                              messageId, message.getSenderId(), message.getReceiverId());
                    return messageId;
                } else {
                    throw new SQLException("Creating message failed, no ID obtained.");
                }
            }
        }
    }

    // Get message by ID
    public Message getMessageById(Long id) throws  SQLException {
        String sql = "SELECT m.*, " +
                    "s.username as sender_username, s.display_name as sender_display_name, s.profile_picture_url as sender_profile_picture_url, " +
                    "r.username as receiver_username, r.display_name as receiver_display_name, r.profile_picture_url as receiver_profile_picture_url " +
                    "FROM messages m " +
                    "JOIN users s ON m.sender_id = s.id " +
                    "JOIN users r ON m.receiver_id = r.id " +
                    "WHERE m.id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMessage(rs);
                }
            }
        }
        return null;
    }

    // Get conversation between two users
    public List<Message> getConversation(Long userId1, Long userId2, int limit, int offset) throws  SQLException {
        String sql = "SELECT m.*, " +
                    "s.username as sender_username, s.display_name as sender_display_name, s.profile_picture_url as sender_profile_picture_url, " +
                    "r.username as receiver_username, r.display_name as receiver_display_name, r.profile_picture_url as receiver_profile_picture_url " +
                    "FROM messages m " +
                    "JOIN users s ON m.sender_id = s.id " +
                    "JOIN users r ON m.receiver_id = r.id " +
                    "WHERE (m.sender_id = ? AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = ?) " +
                    "ORDER BY m.created_at ASC LIMIT ? OFFSET ?";
        
        List<Message> messages = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId1);
            stmt.setLong(2, userId2);
            stmt.setLong(3, userId2);
            stmt.setLong(4, userId1);
            stmt.setInt(5, limit);
            stmt.setInt(6, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapResultSetToMessage(rs));
                }
            }
        }
        return messages;
    }

    // Get user's conversations (inbox)
    public List<Message> getUserConversations(Long userId, int limit, int offset) throws  SQLException {
        String sql = "SELECT DISTINCT m.*, " +
                    "s.username as sender_username, s.display_name as sender_display_name, s.profile_picture_url as sender_profile_picture_url, " +
                    "r.username as receiver_username, r.display_name as receiver_display_name, r.profile_picture_url as receiver_profile_picture_url " +
                    "FROM messages m " +
                    "JOIN users s ON m.sender_id = s.id " +
                    "JOIN users r ON m.receiver_id = r.id " +
                    "WHERE m.id IN (SELECT MAX(id) FROM messages " +
                    "WHERE sender_id = ? OR receiver_id = ? " +
                    "GROUP BY CASE WHEN sender_id = ? THEN receiver_id ELSE sender_id END) " +
                    "ORDER BY m.created_at DESC LIMIT ? OFFSET ?";
        
        List<Message> conversations = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, userId);
            stmt.setLong(3, userId);
            stmt.setInt(4, limit);
            stmt.setInt(5, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    conversations.add(mapResultSetToMessage(rs));
                }
            }
        }
        return conversations;
    }

    // Mark message as read
    public boolean markMessageAsRead(Long messageId) throws  SQLException {
        String sql = "UPDATE messages SET is_read = true, read_at = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            LocalDateTime now = LocalDateTime.now();
            stmt.setTimestamp(1, Timestamp.valueOf(now));
            stmt.setTimestamp(2, Timestamp.valueOf(now));
            stmt.setLong(3, messageId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Marked message ID: {} as read", messageId);
            return affectedRows > 0;
        }
    }

    // Mark all messages as read in conversation
    public boolean markConversationAsRead(Long userId1, Long userId2) throws  SQLException {
        String sql = "UPDATE messages SET is_read = true, read_at = ?, updated_at = ? " +
                    "WHERE receiver_id = ? AND sender_id = ? AND is_read = false";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            LocalDateTime now = LocalDateTime.now();
            stmt.setTimestamp(1, Timestamp.valueOf(now));
            stmt.setTimestamp(2, Timestamp.valueOf(now));
            stmt.setLong(3, userId1);
            stmt.setLong(4, userId2);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Marked conversation as read between users: {} and {}, affected rows: {}", userId1, userId2, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get unread message count for user
    public int getUnreadMessageCount(Long userId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_id = ? AND is_read = false";
        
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

    // Delete message
    public boolean deleteMessage(Long messageId, Long userId) throws  SQLException {
        String sql = "DELETE FROM messages WHERE id = ? AND (sender_id = ? OR receiver_id = ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, messageId);
            stmt.setLong(2, userId);
            stmt.setLong(3, userId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted message ID: {} by user: {}, affected rows: {}", messageId, userId, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get recent messages for user
    public List<Message> getRecentMessages(Long userId, int limit) throws  SQLException {
        String sql = "SELECT m.*, " +
                    "s.username as sender_username, s.display_name as sender_display_name, s.profile_picture_url as sender_profile_picture_url, " +
                    "r.username as receiver_username, r.display_name as receiver_display_name, r.profile_picture_url as receiver_profile_picture_url " +
                    "FROM messages m " +
                    "JOIN users s ON m.sender_id = s.id " +
                    "JOIN users r ON m.receiver_id = r.id " +
                    "WHERE m.sender_id = ? OR m.receiver_id = ? " +
                    "ORDER BY m.created_at DESC LIMIT ?";
        
        List<Message> messages = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, userId);
            stmt.setInt(3, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapResultSetToMessage(rs));
                }
            }
        }
        return messages;
    }

    private Message mapResultSetToMessage(ResultSet rs) throws SQLException {
        Message message = new Message();
        message.setId(rs.getLong("id"));
        message.setSenderId(rs.getLong("sender_id"));
        message.setReceiverId(rs.getLong("receiver_id"));
        message.setMessageText(rs.getString("message_text"));
        message.setMessageType(rs.getString("message_type"));
        message.setIsRead(rs.getBoolean("is_read"));
        
        Timestamp readAt = rs.getTimestamp("read_at");
        if (readAt != null) {
            message.setReadAt(readAt.toLocalDateTime());
        }
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            message.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            message.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        // Additional display fields
        message.setSenderUsername(rs.getString("sender_username"));
        message.setSenderDisplayName(rs.getString("sender_display_name"));
        message.setSenderProfilePictureUrl(rs.getString("sender_profile_picture_url"));
        message.setReceiverUsername(rs.getString("receiver_username"));
        message.setReceiverDisplayName(rs.getString("receiver_display_name"));
        message.setReceiverProfilePictureUrl(rs.getString("receiver_profile_picture_url"));
        
        return message;
    }
} 