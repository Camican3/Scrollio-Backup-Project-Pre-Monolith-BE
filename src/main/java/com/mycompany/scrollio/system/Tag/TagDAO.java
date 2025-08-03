package com.mycompany.scrollio.system.Tag;

import com.mycompany.scrollio.DBConfig;
import com.mycompany.scrollio.system.Tag.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TagDAO {
    private static final Logger logger = LoggerFactory.getLogger(TagDAO.class);

    // Create new tag
    public Long createTag(Tag tag) throws  SQLException {
        String sql = "INSERT INTO tags (name, description, video_count, is_trending) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, tag.getName());
            stmt.setString(2, tag.getDescription());
            stmt.setInt(3, tag.getVideoCount() != null ? tag.getVideoCount() : 0);
            stmt.setBoolean(4, tag.getIsTrending() != null ? tag.getIsTrending() : false);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating tag failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long tagId = generatedKeys.getLong(1);
                    logger.info("Created tag with ID: {} and name: {}", tagId, tag.getName());
                    return tagId;
                } else {
                    throw new SQLException("Creating tag failed, no ID obtained.");
                }
            }
        }
    }

    // Get tag by ID
    public Tag getTagById(Long id) throws  SQLException {
        String sql = "SELECT * FROM tags WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTag(rs);
                }
            }
        }
        return null;
    }

    // Get tag by name
    public Tag getTagByName(String name) throws  SQLException {
        String sql = "SELECT * FROM tags WHERE name = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTag(rs);
                }
            }
        }
        return null;
    }

    // Update tag
    public boolean updateTag(Tag tag) throws  SQLException {
        String sql = "UPDATE tags SET name = ?, description = ?, video_count = ?, is_trending = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tag.getName());
            stmt.setString(2, tag.getDescription());
            stmt.setInt(3, tag.getVideoCount() != null ? tag.getVideoCount() : 0);
            stmt.setBoolean(4, tag.getIsTrending() != null ? tag.getIsTrending() : false);
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(6, tag.getId());
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated tag with ID: {}, affected rows: {}", tag.getId(), affectedRows);
            return affectedRows > 0;
        }
    }

    // Delete tag
    public boolean deleteTag(Long id) throws  SQLException {
        String sql = "DELETE FROM tags WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, id);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Deleted tag with ID: {}, affected rows: {}", id, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get all tags with pagination
    public List<Tag> getAllTags(int limit, int offset) throws  SQLException {
        String sql = "SELECT * FROM tags ORDER BY video_count DESC, name ASC LIMIT ? OFFSET ?";
        
        List<Tag> tags = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tags.add(mapResultSetToTag(rs));
                }
            }
        }
        return tags;
    }

    // Search tags by name
    public List<Tag> searchTags(String query, int limit, int offset) throws  SQLException {
        String sql = "SELECT * FROM tags WHERE name LIKE ? ORDER BY video_count DESC, name ASC LIMIT ? OFFSET ?";
        
        List<Tag> tags = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + query + "%");
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tags.add(mapResultSetToTag(rs));
                }
            }
        }
        return tags;
    }

    // Get trending tags
    public List<Tag> getTrendingTags(int limit) throws  SQLException {
        String sql = "SELECT * FROM tags WHERE is_trending = true ORDER BY video_count DESC LIMIT ?";
        
        List<Tag> tags = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tags.add(mapResultSetToTag(rs));
                }
            }
        }
        return tags;
    }

    // Get tags for a video
    public List<Tag> getTagsForVideo(Long videoId) throws  SQLException {
        String sql = "SELECT t.* FROM tags t " +
                    "JOIN video_tags vt ON t.id = vt.tag_id " +
                    "WHERE vt.video_id = ? " +
                    "ORDER BY t.name ASC";
        
        List<Tag> tags = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, videoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tags.add(mapResultSetToTag(rs));
                }
            }
        }
        return tags;
    }

    // Get videos for a tag
    public List<Long> getVideoIdsForTag(Long tagId, int limit, int offset) throws  SQLException {
        String sql = "SELECT video_id FROM video_tags WHERE tag_id = ? ORDER BY created_at DESC LIMIT ? OFFSET ?";
        
        List<Long> videoIds = new ArrayList<>();
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, tagId);
            stmt.setInt(2, limit);
            stmt.setInt(3, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    videoIds.add(rs.getLong("video_id"));
                }
            }
        }
        return videoIds;
    }

    // Update tag video count
    public boolean updateTagVideoCount(Long tagId) throws  SQLException {
        String sql = "UPDATE tags SET video_count = (SELECT COUNT(*) FROM video_tags WHERE tag_id = ?), updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, tagId);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, tagId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Updated video count for tag ID: {}, affected rows: {}", tagId, affectedRows);
            return affectedRows > 0;
        }
    }

    // Set tag as trending
    public boolean setTagTrending(Long tagId, boolean isTrending) throws  SQLException {
        String sql = "UPDATE tags SET is_trending = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBoolean(1, isTrending);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, tagId);
            
            int affectedRows = stmt.executeUpdate();
            logger.info("Set tag ID: {} trending status to: {}, affected rows: {}", tagId, isTrending, affectedRows);
            return affectedRows > 0;
        }
    }

    // Get tag statistics
    public int getTagVideoCount(Long tagId) throws  SQLException {
        String sql = "SELECT COUNT(*) FROM video_tags WHERE tag_id = ?";
        
        try (Connection conn = new DBConfig().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, tagId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Tag mapResultSetToTag(ResultSet rs) throws SQLException {
        Tag tag = new Tag();
        tag.setId(rs.getLong("id"));
        tag.setName(rs.getString("name"));
        tag.setDescription(rs.getString("description"));
        tag.setVideoCount(rs.getInt("video_count"));
        tag.setIsTrending(rs.getBoolean("is_trending"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            tag.setCreatedAt(createdAt.toLocalDateTime());
        }
        
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            tag.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return tag;
    }
} 