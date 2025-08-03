package com.mycompany.scrollio.system.VideoTag;

import com.mycompany.scrollio.DBConfig;
import com.mycompany.scrollio.system.VideoTag.VideoTag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class VideoTagDAO {
    private static final Logger logger = LoggerFactory.getLogger(VideoTagDAO.class);

    // Create video-tag relationship
    public Long createVideoTag(Long videoId, Long tagId) throws  SQLException {
        String sql = "INSERT INTO video_tags (video_id, tag_id) VALUES (?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setLong(1, videoId);
            stmt.setLong(2, tagId);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating video-tag relationship failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long videoTagId = generatedKeys.getLong(1);
                    logger.info("Created video-tag relationship with ID: {} for video: {} and tag: {}", videoTagId, videoId, tagId);
                    return videoTagId;
                } else {
                    throw new SQLException("Creating video-tag relationship failed, no ID obtained.");
                }
            }
        }
    }

    // Delete video-tag relationship
    public boolean deleteVideoTag(Long videoId, Long tagId) throws  SQLException {
        String sql = "DELETE FROM video_tags WHERE video_id = ? AND tag_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            stmt.setLong(2, tagId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted video-tag relationship for video: {} and tag: {}, affected rows: {}", videoId, tagId, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get all tags for a video
    public List<VideoTag> getTagsForVideo(Long videoId) throws  SQLException {
        String sql = "SELECT vt.*, t.name as tag_name FROM video_tags vt " +
                    "JOIN tags t ON vt.tag_id = t.id " +
                    "WHERE vt.video_id = ? " +
                    "ORDER BY t.name ASC";
        
        List<VideoTag> videoTags = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    videoTags.add(mapResultSetToVideoTag(rs));
                }
            }
        }
        return videoTags;
    }

    // Get all videos for a tag
    public List<VideoTag> getVideosForTag(Long tagId, int limit, int offset) throws  SQLException {
        String sql = "SELECT vt.*, v.title as video_title FROM video_tags vt " +
                    "JOIN videos v ON vt.video_id = v.id " +
                    "WHERE vt.tag_id = ? " +
                    "ORDER BY vt.created_at DESC " +
                    "LIMIT ? OFFSET ?";
        
        List<VideoTag> videoTags = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, tagId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    videoTags.add(mapResultSetToVideoTag(rs));
                }
            }
        }
        return videoTags;
    }

    // Check if video-tag relationship exists
    public boolean videoTagExists(Long videoId, Long tagId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM video_tags WHERE video_id = ? AND tag_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            stmt.setLong(2, tagId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    // Add multiple tags to a video
    public boolean addTagsToVideo(Long videoId, List<Long> tagIds) throws  SQLException {
        String sql = "INSERT INTO video_tags (video_id, tag_id) VALUES (?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            try {
                for (Long tagId : tagIds) {
                    stmt.setLong(1, videoId);
                    stmt.setLong(2, tagId);
                    stmt.addBatch();
                }
                
                int[] results = stmt.executeBatch();
                conn.commit();
                
                logger.info("Added {} tags to video: {}", tagIds.size(), videoId);
                return true;
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Remove all tags from a video
    public boolean removeAllTagsFromVideo(Long videoId) throws  SQLException {
        String sql = "DELETE FROM video_tags WHERE video_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Removed all tags from video: {}, affected rows: {}", videoId, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get popular tags (most used)
    public List<VideoTag> getPopularTags(int limit) throws  SQLException {
        String sql = "SELECT vt.tag_id, t.name as tag_name, COUNT(*) as usage_count " +
                    "FROM video_tags vt " +
                    "JOIN tags t ON vt.tag_id = t.id " +
                    "GROUP BY vt.tag_id, t.name " +
                    "ORDER BY usage_count DESC " +
                    "LIMIT ?";
        
        List<VideoTag> popularTags = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    VideoTag videoTag = new VideoTag();
                    videoTag.setTagId(rs.getLong("tag_id"));
                    videoTag.setTagName(rs.getString("tag_name"));
                    popularTags.add(videoTag);
                }
            }
        }
        return popularTags;
    }

    // Get recent tags
    public List<VideoTag> getRecentTags(int limit) throws  SQLException {
        String sql = "SELECT vt.tag_id, t.name as tag_name, vt.created_at " +
                    "FROM video_tags vt " +
                    "JOIN tags t ON vt.tag_id = t.id " +
                    "ORDER BY vt.created_at DESC " +
                    "LIMIT ?";
        
        List<VideoTag> recentTags = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    VideoTag videoTag = new VideoTag();
                    videoTag.setTagId(rs.getLong("tag_id"));
                    videoTag.setTagName(rs.getString("tag_name"));
                    
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        videoTag.setCreatedAt(createdAt.toLocalDateTime());
                    }
                    
                    recentTags.add(videoTag);
                }
            }
        }
        return recentTags;
    }

    // Get tag suggestions based on partial name
    public List<VideoTag> getTagSuggestions(String partialName, int limit) throws  SQLException {
        String sql = "SELECT DISTINCT t.id as tag_id, t.name as tag_name " +
                    "FROM tags t " +
                    "WHERE t.name LIKE ? " +
                    "ORDER BY t.video_count DESC, t.name ASC " +
                    "LIMIT ?";
        
        List<VideoTag> suggestions = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, partialName + "%");
            stmt.setInt(2, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    VideoTag videoTag = new VideoTag();
                    videoTag.setTagId(rs.getLong("tag_id"));
                    videoTag.setTagName(rs.getString("tag_name"));
                    suggestions.add(videoTag);
                }
            }
        }
        return suggestions;
    }

    private VideoTag mapResultSetToVideoTag(ResultSet rs) throws  SQLException {
        VideoTag videoTag = new VideoTag();
        videoTag.setId(rs.getLong("id"));
        videoTag.setVideoId(rs.getLong("video_id"));
        videoTag.setTagId(rs.getLong("tag_id"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            videoTag.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        // Additional display fields
        if (rs.getMetaData().getColumnCount() > 3) {
            try {
                videoTag.setTagName(rs.getString("tag_name"));
            } catch (SQLException e) {
                // Column doesn't exist, ignore
            }
            
            try {
                videoTag.setVideoTitle(rs.getString("video_title"));
            } catch (SQLException e) {
                // Column doesn't exist, ignore
            }
        }
        
        return videoTag;
    }

    public boolean removeTagsFromVideo(Long videoId, List<Long> tagIds) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'removeTagsFromVideo'");
    }

    public List<Long> getTagIdsForVideo(Long videoId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTagIdsForVideo'");
    }

    public List<Long> getVideoIdsForTag(Long tagId, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getVideoIdsForTag'");
    }

    public Optional<VideoTag> getVideoTagById(Long id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getVideoTagById'");
    }

    public Optional<VideoTag> getVideoTag(Long videoId, Long tagId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getVideoTag'");
    }

    public boolean videoHasTag(Long videoId, Long tagId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'videoHasTag'");
    }

    public int getTagCountForVideo(Long videoId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTagCountForVideo'");
    }

    public int getVideoCountForTag(Long tagId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getVideoCountForTag'");
    }

    public List<Long> getPopularTagIds(int limit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPopularTagIds'");
    }

    public List<Long> getRecentTagIds(int limit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRecentTagIds'");
    }

    public List<Long> getTrendingVideoIdsByTags(List<Long> tagIds, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTrendingVideoIdsByTags'");
    }

    public List<Long> getRelatedVideoIdsByTags(Long videoId, int limit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getRelatedVideoIdsByTags'");
    }

    public boolean deleteAllVideoTagsForVideo(Long videoId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteAllVideoTagsForVideo'");
    }

    public boolean deleteAllVideoTagsForTag(Long tagId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteAllVideoTagsForTag'");
    }

    public List<VideoTag> getVideoTagActivityFeed(int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getVideoTagActivityFeed'");
    }

    public List<Long> searchVideoIdsByTags(List<String> tagNames, int limit, int offset) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'searchVideoIdsByTags'");
    }

    public List<Map<String, Object>> getTagCombinations(int limit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getTagCombinations'");
    }
} 