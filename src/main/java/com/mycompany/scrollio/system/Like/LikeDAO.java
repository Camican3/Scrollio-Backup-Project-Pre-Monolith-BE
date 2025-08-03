package com.mycompany.scrollio.system.Like;

import com.mycompany.scrollio.DBConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LikeDAO {
    private static final Logger logger = LoggerFactory.getLogger(LikeDAO.class);

    // Create new like
    public Long createLike(Long userId, Long videoId) throws  SQLException {
        String sql = "INSERT INTO likes (user_id, video_id) VALUES (?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, videoId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating like failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long likeId = generatedKeys.getLong(1);
                    logger.info("Created like with ID: {} for user: {} and video: {}", likeId, userId, videoId);
                    return likeId;
                } else {
                    throw new SQLException("Creating like failed, no ID obtained.");
                }
            }
        }
    }

    // Delete like
    public boolean deleteLike(Long userId, Long videoId) throws  SQLException {
        String sql = "DELETE FROM likes WHERE user_id = ? AND video_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, videoId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted like for user: {} and video: {}, affected rows: {}", userId, videoId, affectedRows);
            return affectedRows > 0;
        }
    }

    // Check if user liked video
    public boolean isLikedByUser(Long userId, Long videoId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM likes WHERE user_id = ? AND video_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, videoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Get likes for a video
    public List<Map<String, Object>> getLikesForVideo(Long videoId, int limit, int offset) throws  SQLException {
        String sql = "SELECT l.*, u.username, u.display_name, u.profile_picture_url " +
                    "FROM likes l " +
                    "JOIN users u ON l.user_id = u.id " +
                    "WHERE l.video_id = ? " +
                    "ORDER BY l.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Map<String, Object>> likes = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> like = new HashMap<>();
                    like.put("id", rs.getLong("id"));
                    like.put("user_id", rs.getLong("user_id"));
                    like.put("video_id", rs.getLong("video_id"));
                    like.put("username", rs.getString("username"));
                    like.put("display_name", rs.getString("display_name"));
                    like.put("profile_picture_url", rs.getString("profile_picture_url"));
                    
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        like.put("created_at", createdAt.toLocalDateTime());
                    }
                    
                    likes.add(like);
                }
            }
        }
        return likes;
    }

    // Get likes by user
    public List<Map<String, Object>> getLikesByUser(Long userId, int limit, int offset) throws  SQLException {
        String sql = "SELECT l.*, v.title, v.thumbnail_url, v.view_count, v.like_count " +
                    "FROM likes l " +
                    "JOIN videos v ON l.video_id = v.id " +
                    "WHERE l.user_id = ? " +
                    "ORDER BY l.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<Map<String, Object>> likes = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> like = new HashMap<>();
                    like.put("id", rs.getLong("id"));
                    like.put("user_id", rs.getLong("user_id"));
                    like.put("video_id", rs.getLong("video_id"));
                    like.put("video_title", rs.getString("title"));
                    like.put("thumbnail_url", rs.getString("thumbnail_url"));
                    like.put("view_count", rs.getInt("view_count"));
                    like.put("like_count", rs.getInt("like_count"));
                    
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        like.put("created_at", createdAt.toLocalDateTime());
                    }
                    
                    likes.add(like);
                }
            }
        }
        return likes;
    }

    // Get like count for video
    public int getLikeCountForVideo(Long videoId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM likes WHERE video_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // Get like count by user
    public int getLikeCountByUser(Long userId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM likes WHERE user_id = ?";
        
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
} 