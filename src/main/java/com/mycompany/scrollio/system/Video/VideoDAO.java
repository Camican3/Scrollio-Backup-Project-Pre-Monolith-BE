package com.mycompany.scrollio.system.Video;

import com.mycompany.scrollio.DBConfig;
import com.mycompany.scrollio.system.Video.Video;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VideoDAO {
    private static final Logger logger = LoggerFactory.getLogger(VideoDAO.class);

    // Create new video
    public Long createVideo(Video video) throws  SQLException {
        String sql = "INSERT INTO videos (user_id, title, description, video_url, thumbnail_url, audio_url, " +
                    "duration_seconds, is_public) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, video.getUserId());
            stmt.setString(2, video.getTitle());
            stmt.setString(3, video.getDescription());
            stmt.setString(4, video.getVideoUrl());
            stmt.setString(5, video.getThumbnailUrl());
            stmt.setString(6, video.getAudioUrl());
            stmt.setInt(7, video.getDurationSeconds());
            stmt.setBoolean(8, video.getIsPublic());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating video failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long videoId = generatedKeys.getLong(1);
                    logger.info("Created video with ID: {}", videoId);
                    return videoId;
                } else {
                    throw new SQLException("Creating video failed, no ID obtained.");
                }
            }
        }
    }

    // Get video by ID
    public Optional<Video> getVideoById(Long id) throws  SQLException {
        String sql = "SELECT * FROM videos WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToVideo(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Get videos by user ID
    public List<Video> getVideosByUserId(Long userId, int limit, int offset) throws  SQLException {
        String sql = "SELECT * FROM videos WHERE user_id = ? AND is_public = true " +
                    "ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<Video> videos = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    videos.add(mapResultSetToVideo(rs));
                }
            }
        }
        return videos;
    }

    // Get feed videos (public videos from all users)
    public List<Video> getFeedVideos(int limit, int offset) throws  SQLException {
        String sql = "SELECT * FROM videos WHERE is_public = true AND is_processed = true " +
                    "ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<Video> videos = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    videos.add(mapResultSetToVideo(rs));
                }
            }
        }
        return videos;
    }

    // Get trending videos (by view count)
    public List<Video> getTrendingVideos(int limit, int offset) throws  SQLException {
        String sql = "SELECT * FROM videos WHERE is_public = true AND is_processed = true " +
                    "ORDER BY view_count DESC, like_count DESC LIMIT ? OFFSET ?";
        List<Video> videos = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    videos.add(mapResultSetToVideo(rs));
                }
            }
        }
        return videos;
    }

    // Update video
    public boolean updateVideo(Video video) throws  SQLException {
        String sql = "UPDATE videos SET title = ?, description = ?, thumbnail_url = ?, audio_url = ?, " +
                    "duration_seconds = ?, is_public = ?, is_processed = ?, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, video.getTitle());
            stmt.setString(2, video.getDescription());
            stmt.setString(3, video.getThumbnailUrl());
            stmt.setString(4, video.getAudioUrl());
            stmt.setInt(5, video.getDurationSeconds());
            stmt.setBoolean(6, video.getIsPublic());
            stmt.setBoolean(7, video.getIsProcessed());
            stmt.setLong(8, video.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated video with ID: {}, affected rows: {}", video.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    // Update video statistics
    public boolean updateVideoStats(Long videoId, int viewCount, int likeCount, int commentCount, int shareCount) throws  SQLException {
        String sql = "UPDATE videos SET view_count = ?, like_count = ?, comment_count = ?, share_count = ?, " +
                    "updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, viewCount);
            stmt.setInt(2, likeCount);
            stmt.setInt(3, commentCount);
            stmt.setInt(4, shareCount);
            stmt.setLong(5, videoId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Increment view count
    public boolean incrementViewCount(Long videoId) throws  SQLException {
        String sql = "UPDATE videos SET view_count = view_count + 1, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Increment like count
    public boolean incrementLikeCount(Long videoId) throws  SQLException {
        String sql = "UPDATE videos SET like_count = like_count + 1, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Decrement like count
    public boolean decrementLikeCount(Long videoId) throws  SQLException {
        String sql = "UPDATE videos SET like_count = GREATEST(like_count - 1, 0), updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Increment comment count
    public boolean incrementCommentCount(Long videoId) throws  SQLException {
        String sql = "UPDATE videos SET comment_count = comment_count + 1, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Decrement comment count
    public boolean decrementCommentCount(Long videoId) throws  SQLException {
        String sql = "UPDATE videos SET comment_count = GREATEST(comment_count - 1, 0), updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Increment share count
    public boolean incrementShareCount(Long videoId) throws  SQLException {
        String sql = "UPDATE videos SET share_count = share_count + 1, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Delete video
    public boolean deleteVideo(Long id) throws  SQLException {
        String sql = "DELETE FROM videos WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted video with ID: {}, affected rows: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    // Search videos
    public List<Video> searchVideos(String searchTerm, int limit, int offset) throws  SQLException {
        String sql = "SELECT * FROM videos WHERE (title LIKE ? OR description LIKE ?) AND is_public = true " +
                    "ORDER BY created_at DESC LIMIT ? OFFSET ?";
        List<Video> videos = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setInt(3, limit);
            stmt.setInt(4, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    videos.add(mapResultSetToVideo(rs));
                }
            }
        }
        return videos;
    }

    // Helper method to map ResultSet to Video object
    private Video mapResultSetToVideo(ResultSet rs) throws SQLException {
        Video video = new Video();
        video.setId(rs.getLong("id"));
        video.setUserId(rs.getLong("user_id"));
        video.setTitle(rs.getString("title"));
        video.setDescription(rs.getString("description"));
        video.setVideoUrl(rs.getString("video_url"));
        video.setThumbnailUrl(rs.getString("thumbnail_url"));
        video.setAudioUrl(rs.getString("audio_url"));
        video.setDurationSeconds(rs.getInt("duration_seconds"));
        video.setViewCount(rs.getInt("view_count"));
        video.setLikeCount(rs.getInt("like_count"));
        video.setCommentCount(rs.getInt("comment_count"));
        video.setShareCount(rs.getInt("share_count"));
        video.setIsPublic(rs.getBoolean("is_public"));
        video.setIsProcessed(rs.getBoolean("is_processed"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            video.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            video.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return video;
    }
} 